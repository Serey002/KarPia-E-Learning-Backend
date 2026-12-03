package com.serey.karpiaelearningapi.chapter.controller

import com.serey.karpiaelearningapi.chapter.dto.request.CreateChapterRequest
import com.serey.karpiaelearningapi.chapter.dto.request.UpdateChapterRequest
import com.serey.karpiaelearningapi.chapter.dto.response.ChapterResponse
import com.serey.karpiaelearningapi.chapter.service.ChapterService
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
@RequestMapping(Appconstants.MAIN_PATH)
class ChapterController(
    private val chapterService: ChapterService
) {
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/courses/{courseId}/chapters")
    fun createChapter(
        @PathVariable courseId: Long,
        @Valid @RequestBody request: CreateChapterRequest
    ): ResponseEntity<ApiResponse<ChapterResponse>>{
        val chapter = chapterService.createChapter(courseId, request)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse(
                    success = true,
                    message = "Created chapter successfully",
                    data = chapter
                )
            )
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    @GetMapping("/courses/{courseId}/chapters")
    fun getChaptersByCourseId(
        @PathVariable courseId: Long
    ): ResponseEntity<ApiResponse<List<ChapterResponse>>> {
        val chapters = chapterService.getChaptersByCourseId(courseId)
        return ResponseEntity
            .status(HttpStatus.OK)
        .body(
            ApiResponse(
                success = true,
                message = "Chapters retrieved successfully",
                data = chapters
            )
        )
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    @GetMapping("/chapters/{chapterId}")
    fun getChapterById(
        @PathVariable chapterId: Long
    ): ResponseEntity<ApiResponse<ChapterResponse>> {
        val chapter = chapterService.getChapterById(chapterId)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    message = "Chapter retrieved successfully",
                    data = chapter
                )
            )
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/chapters/update/{chapterId}")
    fun updateChapterById(
        @PathVariable chapterId: Long,
        @Valid @RequestBody request: UpdateChapterRequest
    ): ResponseEntity<ApiResponse<ChapterResponse>> {
        val chapter = chapterService.updateChapter(chapterId, request)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    message = "Chapter updated successfully",
                    data = chapter
                )
            )
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/chapters/delete/{chapterId}")
    fun deleteChapter(
        @PathVariable chapterId: Long,
    ): ResponseEntity<ApiResponse<Nothing>> {
        val chapter = chapterService.deleteChapter(chapterId)
        return ResponseEntity
            .status(HttpStatus.OK)
        .body(
            ApiResponse(
                success = true,
                message = "Chapter deleted successfully",
                data = null
            )
        )
    }
}