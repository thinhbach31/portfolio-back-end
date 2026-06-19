package com.example.portfoliobackend.projects.dto

import com.example.portfoliobackend.projects.Project
import java.time.LocalDate
import java.time.LocalDateTime

data class ProjectResponse(
    val id: Long,
    val title: String,
    val tags: List<String>,
    val date: LocalDate,
    val description: String,
    val githubUrl: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun from(project: Project) = ProjectResponse(
            id = project.id,
            title = project.title,
            tags = project.tags.toList(),
            date = project.date,
            description = project.description,
            githubUrl = project.githubUrl,
            createdAt = project.createdAt,
            updatedAt = project.updatedAt
        )
    }
}
