package com.serey.karpiaelearningapi.category.repository

import com.serey.karpiaelearningapi.category.entity.CategoryEntity
import org.springframework.data.jpa.repository.JpaRepository

interface CategoryRepository: JpaRepository<CategoryEntity, Long> {
    fun findByNameIgnoreCase(name: String?): CategoryEntity?
    fun existsByNameIgnoreCase(name: String): Boolean
}