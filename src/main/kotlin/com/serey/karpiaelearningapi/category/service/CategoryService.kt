package com.serey.karpiaelearningapi.category.service

import com.serey.karpiaelearningapi.category.dto.request.CreateCategoryRequest
import com.serey.karpiaelearningapi.category.dto.request.UpdateCategoryRequest
import com.serey.karpiaelearningapi.category.dto.response.CategoryResponse
import com.serey.karpiaelearningapi.category.entity.CategoryEntity

interface CategoryService {
    fun getAllCategories(): List<CategoryEntity>
    fun getCategoryById(id: Long): CategoryEntity?
    fun createCategory(request: CreateCategoryRequest): CategoryResponse
    fun updateCategory(id: Long, request: UpdateCategoryRequest): CategoryResponse
    fun deleteCategory(id: Long): String
}