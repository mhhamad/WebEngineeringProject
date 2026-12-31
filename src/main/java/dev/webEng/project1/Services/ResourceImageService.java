package dev.webEng.project1.Services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Repositories.ResourceRepository;

/**
 * Resource images: upload (administrators) and download.
 * Only JPEG and PNG files up to 5MB are accepted. The type is checked from the
 * file content (not only from the name or the content type the client sends).
 * The file is stored as resource-{id}.png / resource-{id}.jpg, so a client can never
 * choose the name or the folder of the stored file.
 */
@Service
public class ResourceImageService {

    public static final long MAX_BYTES = 5L * 1024 * 1024;

    private static final String[] EXTENSIONS = {"png", "jpg"};

    private final ResourceRepository resourceRepository;
    private final ResourceAdminService resourceAdminService;
    private final Path uploadDir;

    public ResourceImageService(ResourceRepository resourceRepository,
                                ResourceAdminService resourceAdminService,
                                @Value("${app.upload-dir:uploads/resource-images}") String uploadDir) {
        this.resourceRepository = resourceRepository;
        this.resourceAdminService = resourceAdminService;
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    /** An image read from the disk. */
    public record StoredImage(byte[] bytes, String contentType) {
    }

    @Transactional
    public Resource upload(User actor, Long resourceId, MultipartFile file) {
        Resource resource = resourceAdminService.getResource(actor, resourceId); // 403 / 404

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No image was uploaded");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "The image must not be larger than 5MB");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "The image could not be read");
        }
        String extension = detectExtension(bytes);
        if (extension == null || !matchesDeclaredType(file.getContentType(), extension)) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only JPEG and PNG images are allowed");
        }

        try {
            Files.createDirectories(uploadDir);
            deleteStoredFiles(resourceId); // a new image replaces the old one, whatever its type
            Files.write(uploadDir.resolve(fileName(resourceId, extension)), bytes);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "The image could not be saved");
        }

        resource.setImagePath("/api/resources/" + resourceId + "/image");
        return resourceRepository.save(resource);
    }

    /** Removes the stored image of a resource (used when the resource itself is deleted). */
    public void deleteStoredImage(Long resourceId) {
        try {
            deleteStoredFiles(resourceId);
        } catch (IOException e) {
            // the resource is already gone; a leftover file is harmless
        }
    }

    /** The stored image of a resource, if it has one. The caller checks that the user may see the resource. */
    public Optional<StoredImage> find(Long resourceId) {
        for (String extension : EXTENSIONS) {
            Path file = uploadDir.resolve(fileName(resourceId, extension));
            if (Files.isRegularFile(file)) {
                try {
                    return Optional.of(new StoredImage(Files.readAllBytes(file), contentType(extension)));
                } catch (IOException e) {
                    throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "The image could not be read");
                }
            }
        }
        return Optional.empty();
    }

    // ---------- helpers ----------

    private void deleteStoredFiles(Long resourceId) throws IOException {
        for (String extension : EXTENSIONS) {
            Files.deleteIfExists(uploadDir.resolve(fileName(resourceId, extension)));
        }
    }

    private String fileName(Long resourceId, String extension) {
        return "resource-" + resourceId + "." + extension;
    }

    private String contentType(String extension) {
        return extension.equals("png") ? "image/png" : "image/jpeg";
    }

    private boolean matchesDeclaredType(String declared, String extension) {
        return declared != null && declared.equalsIgnoreCase(contentType(extension));
    }

    /** "png" or "jpg" from the first bytes of the file, null when it is neither. */
    private String detectExtension(byte[] b) {
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 0x50 && b[2] == 0x4E && b[3] == 0x47
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "png";
        }
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        return null;
    }
}
