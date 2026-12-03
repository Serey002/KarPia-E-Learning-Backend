package com.serey.karpiaelearningapi.chapter.service.implementation

import com.serey.karpiaelearningapi.chapter.dto.request.CreateChapterRequest
import com.serey.karpiaelearningapi.chapter.dto.request.UpdateChapterRequest
import com.serey.karpiaelearningapi.chapter.dto.response.ChapterResponse
import com.serey.karpiaelearningapi.chapter.entity.ChapterEntity
import com.serey.karpiaelearningapi.chapter.repository.ChapterRepository
import com.serey.karpiaelearningapi.chapter.service.ChapterService
import com.serey.karpiaelearningapi.course.repository.CourseRepository
import com.serey.karpiaelearningapi.shared.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ChapterServiceImpl(
    private val chapterRepository: ChapterRepository,
    private val courseRepository: CourseRepository
): ChapterService {
    @Transactional
    override fun createChapter(
        courseId: Long,
        request: CreateChapterRequest
    ): ChapterResponse {
        val course = courseRepository.findById(courseId)
            .orElseThrow {
                ResourceNotFoundException("" +
                        "Course not found")
            }
        val lastChapter = chapterRepository.findTopByCourseIdOrderByChapterOrderDesc(courseId)
        val nextOrder = (lastChapter?.chapterOrder ?: 0) +1

        val chapter = ChapterEntity(
            course = course,
            title = request.title,
            contentUrl = request.contentUrl,
            chapterOrder = nextOrder,
        )
        val savedChapter = chapterRepository.save(chapter)
        return savedChapter.toResponse()
    }

    override fun getChaptersByCourseId(courseId: Long): List<ChapterResponse> {
        if (!courseRepository.existsById(courseId)) {
            throw ResourceNotFoundException(
                "Course not found"
            )
        }

        val chapters = chapterRepository.findAllByCourseIdOrderByChapterOrderAsc(courseId)
        return chapters.map { it.toResponse() }
    }

    override fun getChapterById(id: Long): ChapterResponse {
        val chapter = chapterRepository.findById(id)
            .orElseThrow {
                ResourceNotFoundException(
                    "Chapter not found"
                )
            }

        return chapter.toResponse()
    }

    @Transactional
    override fun updateChapter(id: Long, request: UpdateChapterRequest): ChapterResponse {
        val chapter = chapterRepository.findById(id)
            .orElseThrow {
                ResourceNotFoundException(
                    "Chapter not found"
                )
            }
        chapter.title = request.title?: chapter.title
        chapter.contentUrl = request.contentUrl?: chapter.contentUrl
        chapter.updatedAt = LocalDateTime.now()

        val updatedChapter = chapterRepository.save(chapter)
        return updatedChapter.toResponse()
    }

    @Transactional
    override fun deleteChapter(id: Long) {
        val chapter = chapterRepository.findById(id)
            .orElseThrow {
                ResourceNotFoundException(
                    "Chapter not found"
                )
            }
        chapterRepository.delete(chapter)
    }

    private fun ChapterEntity.toResponse(): ChapterResponse{
        return ChapterResponse(
            id = requireNotNull(id),
            courseId = requireNotNull(course.id),
            title = title,
            contentUrl = contentUrl,
            chapterOrder = chapterOrder,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}