package com.serey.karpiaelearningapi.category.service.implementation

import com.serey.karpiaelearningapi.category.dto.request.CreateCategoryRequest
import com.serey.karpiaelearningapi.category.dto.request.UpdateCategoryRequest
import com.serey.karpiaelearningapi.category.dto.response.CategoryResponse
import com.serey.karpiaelearningapi.category.entity.CategoryEntity
import com.serey.karpiaelearningapi.category.repository.CategoryRepository
import com.serey.karpiaelearningapi.category.service.CategoryService
import com.serey.karpiaelearningapi.shared.exception.DuplicateResourceException
import com.serey.karpiaelearningapi.shared.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional


@Service
@Transactional
class CategoryServiceImpl(
    private val categoryRepository: CategoryRepository
): CategoryService {
    override fun getAllCategories(): List<CategoryEntity> {
        return categoryRepository.findAll()
    }

    override fun getCategoryById(id: Long): CategoryEntity? {
        return categoryRepository.findById(id)
            .orElseThrow { ResourceNotFoundException(
                    "Category Not Found"
                )
            }
    }

    override fun createCategory(request: CreateCategoryRequest): CategoryResponse {
        if (categoryRepository.existsByNameIgnoreCase(request.name)) {
            throw DuplicateResourceException(
                "Category name ${request.name} already exists"
            )
        }

        val category = CategoryEntity(
            name = request.name,
            description = request.description,
        )
        return categoryRepository.save(category).toResponse()
    }

    override fun updateCategory(id: Long, request: UpdateCategoryRequest): CategoryResponse {
        val existingCategory = getCategoryById(id)
            ?: throw ResourceNotFoundException(
                "Category Not Found"
            )
        val duplicateName = categoryRepository.findByNameIgnoreCase(request.name)

        if (duplicateName != null && duplicateName.id != id ) {
            throw DuplicateResourceException(
                "Category name ${request.name} already exists"
            )
        }

        existingCategory.name = request.name ?: existingCategory.name
        existingCategory.description = request.description ?: existingCategory.description
        val updatedCategory = categoryRepository.save(existingCategory)
        return updatedCategory.toResponse()
    }

    override fun deleteCategory(id: Long): String {
        val category = getCategoryById(id)
            ?: throw ResourceNotFoundException("Category Not Found")
        categoryRepository.delete(category)

        return "Category ${category?.name} deleted Successfully!"
    }

    private fun CategoryEntity.toResponse(): CategoryResponse {
        return CategoryResponse(
            id = requireNotNull(id),
            name = name,
            description = description,
            createAt = createdAt,
            updateAt = updatedAt,
        )
    }
}