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
    @PreAuthorize("hasAuthority('CHAPTER_CREATE')")
    @PostMapping("/courses/{id}/chapters")
    fun createChapter(
        @PathVariable id: Long,
        @Valid @RequestBody request: CreateChapterRequest
    ): ResponseEntity<ApiResponse<ChapterResponse>>{
        val chapter = chapterService.createChapter(id, request)
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 201,
                    message = "Created chapter successfully",
                    data = chapter
                )
            )
    }

    @PreAuthorize("hasAuthority('CHAPTER_READ')")
    @GetMapping("/courses/{id}/chapters")
    fun getChaptersByCourseId(
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<List<ChapterResponse>>> {
        val chapters = chapterService.getChaptersByCourseId(id)
        return ResponseEntity
            .status(HttpStatus.OK)
        .body(
            ApiResponse(
                success = true,
                statusCode = 200,
                message = "Chapters retrieved successfully",
                data = chapters
            )
        )
    }

    @PreAuthorize("hasAuthority('CHAPTER_READ')")
    @GetMapping("/chapters/{id}")
    fun getChapterById(
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<ChapterResponse>> {
        val chapter = chapterService.getChapterById(id)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Chapter retrieved successfully",
                    data = chapter
                )
            )
    }

    @PreAuthorize("hasAuthority('CHAPTER_UPDATE')")
    @PutMapping("/chapters/update/{id}")
    fun updateChapterById(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateChapterRequest
    ): ResponseEntity<ApiResponse<ChapterResponse>> {
        val chapter = chapterService.updateChapter(id, request)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    success = true,
                    statusCode = 200,
                    message = "Chapter updated successfully",
                    data = chapter
                )
            )
    }

    @PreAuthorize("hasAuthority('CHAPTER_DELETE')")
    @DeleteMapping("/chapters/delete/{id}")
    fun deleteChapter(
        @PathVariable id: Long,
    ): ResponseEntity<ApiResponse<Nothing>> {
        val chapter = chapterService.deleteChapter(id)
        return ResponseEntity
            .status(HttpStatus.NO_CONTENT)
        .body(
            ApiResponse(
                success = true,
                statusCode = 204,
                message = "Chapter deleted successfully",
                data = null
            )
        )
    }
}