package com.kadosh.moneymanager.service;

import com.kadosh.moneymanager.dto.CategoryDTO;
import com.kadosh.moneymanager.entity.CategoryEntity;
import com.kadosh.moneymanager.entity.ProfileEntity;
import com.kadosh.moneymanager.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;

    public CategoryService(ProfileService profileService, CategoryRepository categoryRepository) {
        this.profileService = profileService;
        this.categoryRepository = categoryRepository;
    }

    public CategoryDTO saveCategory(CategoryDTO categoryDTO) {
        ProfileEntity profile = profileService.getCurrentProfile();

        if(categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profile.getId())) {
            throw new RuntimeException("Category with name already exists!");
        }

        CategoryEntity newCategory = toEntity(categoryDTO, profile);
        newCategory = categoryRepository.save(newCategory);
        return toDTO(newCategory);
    }

    public List<CategoryDTO> getCategoriesForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<CategoryEntity> categories = categoryRepository.findByProfileId(profile.getId());
        return categories.stream().map(this::toDTO).toList();
    }

    public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String type) {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<CategoryEntity> categories = categoryRepository.findByTypeAndProfileId(type, profile.getId());
        return categories.stream().map(this::toDTO).toList();
    }

    public CategoryDTO updateCategory(Long categoryId, CategoryDTO categoryDTO) {
        ProfileEntity profile = profileService.getCurrentProfile();

        var existingCategory = categoryRepository.findByIdAndProfileId(categoryId, profile.getId())
                .orElseThrow(() -> new RuntimeException("Category not found or not accessible."));

        existingCategory.setName(categoryDTO.getName());
        existingCategory.setType(categoryDTO.getType());
        existingCategory.setIcon(categoryDTO.getIcon());

        existingCategory = categoryRepository.save(existingCategory);
        return toDTO(existingCategory);
    }

    private CategoryEntity toEntity(CategoryDTO categoryDTO, ProfileEntity profile) {
        CategoryEntity category = new CategoryEntity();

        category.setName(categoryDTO.getName());
        category.setIcon(categoryDTO.getIcon());
        category.setProfile(profile);
        category.setType(categoryDTO.getType());

        return category;
    }

    private CategoryDTO toDTO(CategoryEntity entity) {
        CategoryDTO categoryDTO = new CategoryDTO();

        categoryDTO.setId(entity.getId());
        categoryDTO.setProfileId(entity.getProfile() != null ? entity.getProfile().getId() : null);
        categoryDTO.setName(entity.getName());
        categoryDTO.setIcon(entity.getIcon());
        categoryDTO.setCreatedAt(entity.getCreatedAt());
        categoryDTO.setUpdatedAt(entity.getUpdatedAt());
        categoryDTO.setType(entity.getType());

        return categoryDTO;
    }

}