package com.serey.karpiaelearningapi.chapter.service

import com.serey.karpiaelearningapi.chapter.dto.request.CreateChapterRequest
import com.serey.karpiaelearningapi.chapter.dto.request.UpdateChapterRequest
import com.serey.karpiaelearningapi.chapter.dto.response.ChapterResponse

interface ChapterService {
    fun createChapter(courseId: Long, request: CreateChapterRequest): ChapterResponse
    fun getChaptersByCourseId(courseId: Long): List<ChapterResponse>
    fun getChapterById(id: Long): ChapterResponse
    fun updateChapter(id: Long, request: UpdateChapterRequest): ChapterResponse
    fun deleteChapter(id: Long)
}