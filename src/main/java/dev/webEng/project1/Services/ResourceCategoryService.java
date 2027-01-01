package dev.webEng.project1.Services;

import static dev.webEng.project1.Services.Errors.conflict;
import static dev.webEng.project1.Services.Errors.notFound;
import static dev.webEng.project1.Services.Errors.requireName;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.webEng.project1.Models.ResourceCategory;
import dev.webEng.project1.Repositories.ResourceCategoryRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResourceCategoryService {

    private final ResourceCategoryRepository categoryRepository;

    public List<ResourceCategory> getCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    public ResourceCategory createCategory(String name) {
        name = requireName(name);
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw conflict("Category already exists");
        }
        ResourceCategory category = new ResourceCategory();
        category.setName(name);
        return categoryRepository.save(category);
    }

    @Transactional
    public void updateCategory(Long categoryId, String name) {
        ResourceCategory category = requireCategory(categoryId);
        name = requireName(name);
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, categoryId)) {
            throw conflict("Category already exists");
        }
        category.setName(name);
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        try {
            categoryRepository.delete(requireCategory(categoryId));
            categoryRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw conflict("This category is used by resources and cannot be deleted");
        }
    }

    public ResourceCategory requireCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> notFound("Category", categoryId));
    }
}
