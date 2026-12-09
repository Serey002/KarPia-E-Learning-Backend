package com.serey.karpiaelearningapi.chapter.repository

import com.serey.karpiaelearningapi.chapter.entity.ChapterEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ChapterRepository: JpaRepository<ChapterEntity, Long> {
    fun findAllByCourseIdOrderByChapterOrderAsc(courseId: Long): List<ChapterEntity>
    fun findTopByCourseIdOrderByChapterOrderDesc(courseId: Long): ChapterEntity?
    fun existsByCourseId(courseId: Long): Boolean
}