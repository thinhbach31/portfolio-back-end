package com.example.portfoliobackend.projects

import com.example.portfoliobackend.projects.dto.ProjectCreateRequest
import com.example.portfoliobackend.projects.dto.ProjectResponse
import com.example.portfoliobackend.projects.dto.ProjectUpdateRequest
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/projects")
class ProjectController(private val projectService: ProjectService) {

    private val log = LoggerFactory.getLogger(ProjectController::class.java)

    @GetMapping
    fun listProjects(): List<ProjectResponse> {
        log.info("GET /api/v1/projects")
        return projectService.getAllProjects()
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createProject(@Valid @RequestBody request: ProjectCreateRequest): ProjectResponse {
        log.info("POST /api/v1/projects title={}", request.title)
        return projectService.createProject(request)
    }

    @PutMapping("/{id}")
    fun updateProject(
        @PathVariable id: Long,
        @Valid @RequestBody request: ProjectUpdateRequest
    ): ProjectResponse {
        log.info("PUT /api/v1/projects/{}", id)
        return projectService.updateProject(id, request)
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteProject(@PathVariable id: Long) {
        log.info("DELETE /api/v1/projects/{}", id)
        projectService.deleteProject(id)
    }
}
