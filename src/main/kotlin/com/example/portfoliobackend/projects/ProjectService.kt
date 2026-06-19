package com.example.portfoliobackend.projects

import com.example.portfoliobackend.common.error.ProjectNotFoundException
import com.example.portfoliobackend.projects.dto.ProjectCreateRequest
import com.example.portfoliobackend.projects.dto.ProjectResponse
import com.example.portfoliobackend.projects.dto.ProjectUpdateRequest
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ProjectService(private val projectRepository: ProjectRepository) {

    private val log = LoggerFactory.getLogger(ProjectService::class.java)

    fun getAllProjects(): List<ProjectResponse> =
        projectRepository.findAllByOrderByDateDesc().map(ProjectResponse::from)

    fun createProject(request: ProjectCreateRequest): ProjectResponse {
        val project = Project(
            title = request.title,
            date = request.date,
            description = request.description,
            githubUrl = request.githubUrl,
            tags = request.tags.toMutableList()
        )
        val saved = projectRepository.save(project)
        log.info("Created project id={}", saved.id)
        return ProjectResponse.from(saved)
    }

    fun updateProject(id: Long, request: ProjectUpdateRequest): ProjectResponse {
        val project = projectRepository.findById(id)
            .orElseThrow { ProjectNotFoundException(id) }
        request.title?.let { project.title = it }
        request.tags?.let { project.tags = it.toMutableList() }
        request.date?.let { project.date = it }
        request.description?.let { project.description = it }
        request.githubUrl?.let { project.githubUrl = it }
        val saved = projectRepository.save(project)
        log.info("Updated project id={}", saved.id)
        return ProjectResponse.from(saved)
    }

    fun deleteProject(id: Long) {
        if (!projectRepository.existsById(id)) throw ProjectNotFoundException(id)
        projectRepository.deleteById(id)
        log.info("Deleted project id={}", id)
    }
}
