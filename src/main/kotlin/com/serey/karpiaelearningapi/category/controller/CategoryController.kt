package com.serey.karpiaelearningapi.category.controller

import com.serey.karpiaelearningapi.category.dto.request.CreateCategoryRequest
import com.serey.karpiaelearningapi.category.dto.request.UpdateCategoryRequest
import com.serey.karpiaelearningapi.category.dto.response.CategoryResponse
import com.serey.karpiaelearningapi.category.entity.CategoryEntity
import com.serey.karpiaelearningapi.category.service.CategoryService
import com.serey.karpiaelearningapi.shared.Appconstants
import com.serey.karpiaelearningapi.shared.response.ApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping(Appconstants.MAIN_PATH+"/categories")
class CategoryController(
    private val categoryService: CategoryService
) {
    @GetMapping
    fun getAllCategories(): ResponseEntity<ApiResponse<List<CategoryEntity>>> {
        val categories = categoryService.getAllCategories()

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Categories retrieved successfully",
                    data = categories
                )
            )
    }

    @GetMapping("/{id}")
    fun getCategoryById(
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<CategoryEntity>> {
        val category = categoryService.getCategoryById(id)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Category retrieved successfully",
                    data = category
                )
            )
    }

    @PreAuthorize("hasAuthority('CATEGORY_CREATE')")
    @PostMapping("/create")
    fun createCategory(
        @Valid @RequestBody request: CreateCategoryRequest
    ): ResponseEntity<ApiResponse<CategoryResponse>> {
        val category = categoryService.createCategory(request)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 201,
                    message = "Category created successfully",
                    data = category
                )
            )
    }

    @PreAuthorize("hasAuthority('CATEGORY_UPDATE')")
    @PutMapping("/update/{id}")
    fun updateCategory(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateCategoryRequest
    ): ResponseEntity<ApiResponse<CategoryResponse>> {
        val category = categoryService.updateCategory(id, request)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Category updated successfully",
                    data = category
                )
            )
    }

    @PreAuthorize("hasAuthority('CATEGORY_DELETE')")
    @DeleteMapping("/delete/{id}")
    fun deleteCategory(
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<String>> {
        val category = categoryService.getCategoryById(id)
        categoryService.deleteCategory(id)
        return ResponseEntity
            .status(HttpStatus.NO_CONTENT)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 204,
                    message = "Category ${category?.name} deleted successfully",
                    data = null
                )
            )
    }


}