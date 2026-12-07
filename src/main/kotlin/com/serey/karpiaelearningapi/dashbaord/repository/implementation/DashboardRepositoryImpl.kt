package com.serey.karpiaelearningapi.dashbaord.repository.implementation

import com.serey.karpiaelearningapi.dashbaord.dto.response.CourseDistributionResponse
import com.serey.karpiaelearningapi.dashbaord.dto.response.MonthlyStudentGrowthResponse
import com.serey.karpiaelearningapi.dashbaord.repository.DashboardRepository
import jakarta.persistence.EntityManager
import org.springframework.stereotype.Repository

@Repository
class DashboardRepositoryImpl(
    private val entityManager: EntityManager
): DashboardRepository {
    override fun countTotalStudios(): Long {
        return entityManager.createQuery(
            """ SELECT COUNT(s) FROM StudentEntity s""".trimIndent(),
            Long::class.javaObjectType
        ).singleResult
    }

    override fun countTotalCourses(): Long {
        return entityManager.createQuery(
            """SELECT COUNT(c) FROM CourseEntity c""".trimIndent(),
            Long::class.javaObjectType
        ).singleResult
    }

    override fun countTotalCategories(): Long {
        return entityManager.createQuery(
            """SELECT COUNT(c) FROM CategoryEntity c""".trimIndent(),
            Long::class.javaObjectType
        ).singleResult
    }

    override fun getCourseDistribution(): List<CourseDistributionResponse> {
        val query = entityManager.createQuery(
            """
                SELECT new com.serey.karpiaelearningapi.dashbaord.dto.response.CourseDistributionResponse(
                cat.id,
                cat.name,
                COUNT(c)
                )
                FROM CategoryEntity cat LEFT JOIN CourseEntity c ON c.category.id = cat.id
                GROUP BY cat.id, cat.name
                ORDER BY COUNT(c) DESC
            """.trimIndent(),
            CourseDistributionResponse::class.java
        )
        return query.resultList
    }

    override fun getMonthlyStudentGrowth(): List<MonthlyStudentGrowthResponse> {
        val query = entityManager.createNativeQuery(
            """
            SELECT TO_CHAR(created_at, 'YYYY-MM') AS month,
            COUNT(*) AS student_count FROM students
            GROUP BY TO_CHAR(created_at, 'YYYY-MM')
            ORDER BY month ASC
        """.trimIndent()
        )
        return query.resultList.map { row ->
            val result = row as Array<*>
            MonthlyStudentGrowthResponse(
                month = result[0] as String,
                studentCount = (result[1] as Number).toLong(),
            )
        }
    }
}