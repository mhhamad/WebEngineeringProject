package dev.webEng.project1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.Services.ResourceImageService;

/**
 * Image upload rules. Files are written to target/test-uploads (not to the real upload folder).
 * Resource 1 = Networks Lab (Computer Science), resource 3 = Dev Workstation 1 (Software Engineering).
 */
@SpringBootTest(properties = "app.upload-dir=target/test-uploads")
@ActiveProfiles("local")
@Transactional
class ResourceImageServiceTest {

    private static final byte[] PNG_HEADER = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] JPEG_HEADER = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0};

    @Autowired
    private ResourceImageService service;
    @Autowired
    private UserRepository userRepository;

    private User user(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }

    private byte[] withHeader(byte[] header, int totalSize) {
        byte[] bytes = new byte[totalSize];
        System.arraycopy(header, 0, bytes, 0, header.length);
        return bytes;
    }

    private MockMultipartFile file(String name, String contentType, byte[] bytes) {
        return new MockMultipartFile("file", name, contentType, bytes);
    }

    private HttpStatus statusOf(ResponseStatusException e) {
        return HttpStatus.valueOf(e.getStatusCode().value());
    }

    @Test
    void validPngIsStoredAndCanBeReadBack() {
        Resource r = service.upload(user("admin@test.local"), 1L,
                file("lab.png", "image/png", withHeader(PNG_HEADER, 100)));
        assertEquals("/api/resources/1/image", r.getImagePath());

        ResourceImageService.StoredImage image = service.find(1L).orElseThrow();
        assertEquals("image/png", image.contentType());
        assertEquals(100, image.bytes().length);
    }

    @Test
    void newImageReplacesTheOldOneEvenWithAnotherType() {
        User admin = user("admin@test.local");
        service.upload(admin, 1L, file("a.png", "image/png", withHeader(PNG_HEADER, 50)));
        service.upload(admin, 1L, file("b.jpg", "image/jpeg", withHeader(JPEG_HEADER, 60)));

        ResourceImageService.StoredImage image = service.find(1L).orElseThrow();
        assertEquals("image/jpeg", image.contentType());
        assertEquals(60, image.bytes().length);
    }

    @Test
    void imageOfExactlyFiveMegabytesIsAccepted() {
        int five = (int) ResourceImageService.MAX_BYTES;
        service.upload(user("admin@test.local"), 1L, file("big.png", "image/png", withHeader(PNG_HEADER, five)));
        assertTrue(service.find(1L).isPresent());
    }

    @Test
    void imageLargerThanFiveMegabytesIsRejected() {
        int tooBig = (int) ResourceImageService.MAX_BYTES + 1;
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.upload(user("admin@test.local"), 1L,
                        file("huge.png", "image/png", withHeader(PNG_HEADER, tooBig))));
        assertEquals(HttpStatus.CONTENT_TOO_LARGE, statusOf(e));
    }

    @Test
    void aFileThatIsNotReallyAnImageIsRejected() {
        // the name and the content type say PNG, the content is text
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.upload(user("admin@test.local"), 1L,
                        file("fake.png", "image/png", "<script>alert(1)</script>".getBytes())));
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, statusOf(e));
    }

    @Test
    void otherImageTypesAreRejected() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.upload(user("admin@test.local"), 1L,
                        file("anim.gif", "image/gif", "GIF89a....".getBytes())));
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, statusOf(e));

        // real PNG content but declared as JPEG
        e = assertThrows(ResponseStatusException.class,
                () -> service.upload(user("admin@test.local"), 1L,
                        file("x.jpg", "image/jpeg", withHeader(PNG_HEADER, 20))));
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, statusOf(e));
    }

    @Test
    void emptyFileIsRejected() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.upload(user("admin@test.local"), 1L, file("empty.png", "image/png", new byte[0])));
        assertEquals(HttpStatus.BAD_REQUEST, statusOf(e));
    }

    @Test
    void onlyTheRightAdministratorsCanUpload() {
        byte[] png = withHeader(PNG_HEADER, 30);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.upload(user("student@test.local"), 1L, file("a.png", "image/png", png)));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));

        // the lab admin belongs to Computer Science
        e = assertThrows(ResponseStatusException.class,
                () -> service.upload(user("labadmin@test.local"), 3L, file("a.png", "image/png", png)));
        assertEquals(HttpStatus.FORBIDDEN, statusOf(e));

        Resource ok = service.upload(user("labadmin@test.local"), 1L, file("a.png", "image/png", png));
        assertEquals("/api/resources/1/image", ok.getImagePath());
    }
}
