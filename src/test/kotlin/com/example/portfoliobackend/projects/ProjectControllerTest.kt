package com.example.portfoliobackend.projects

import com.example.portfoliobackend.common.error.ProjectNotFoundException
import com.example.portfoliobackend.projects.dto.ProjectCreateRequest
import com.example.portfoliobackend.projects.dto.ProjectResponse
import com.example.portfoliobackend.projects.dto.ProjectUpdateRequest
import com.example.portfoliobackend.config.SecurityConfig
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willThrow
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import tools.jackson.databind.ObjectMapper
import java.time.LocalDate
import java.time.LocalDateTime

@WebMvcTest(ProjectController::class)
@Import(SecurityConfig::class)
class ProjectControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @MockitoBean
    lateinit var projectService: ProjectService

    private val admin = httpBasic("admin", "testpass")

    // ── GET /api/v1/projects ──────────────────────────────────────────────────

    @Test
    fun `GET projects returns 200 with empty list`() {
        given(projectService.getAllProjects()).willReturn(emptyList())

        mockMvc.get("/api/v1/projects")
            .andExpect {
                status { isOk() }
                content { json("[]") }
            }
    }

    @Test
    fun `GET projects returns 200 with project list`() {
        given(projectService.getAllProjects()).willReturn(listOf(sampleResponse()))

        mockMvc.get("/api/v1/projects")
            .andExpect {
                status { isOk() }
                jsonPath("$[0].title") { value("Test Project") }
                jsonPath("$[0].githubUrl") { value("https://github.com/user/repo") }
            }
    }

    @Test
    fun `GET projects is accessible without authentication`() {
        given(projectService.getAllProjects()).willReturn(emptyList())

        mockMvc.get("/api/v1/projects")
            .andExpect { status { isOk() } }
    }

    // ── POST /api/v1/projects ─────────────────────────────────────────────────

    @Test
    fun `POST projects with valid payload returns 201`() {
        given(projectService.createProject(anyArg())).willReturn(sampleResponse())

        mockMvc.post("/api/v1/projects") {
            with(admin)
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(validCreateRequest())
        }.andExpect {
            status { isCreated() }
            jsonPath("$.id") { value(1) }
        }
    }

    @Test
    fun `POST projects without credentials returns 401`() {
        mockMvc.post("/api/v1/projects") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(validCreateRequest())
        }.andExpect {
            status { isUnauthorized() }
        }
    }

    @Test
    fun `POST projects with blank title returns 400 with fieldErrors`() {
        val request = validCreateRequest().copy(title = "")

        mockMvc.post("/api/v1/projects") {
            with(admin)
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.fieldErrors[0].field") { value("title") }
        }
    }

    @Test
    fun `POST projects with invalid github url returns 400`() {
        val request = validCreateRequest().copy(githubUrl = "https://gitlab.com/user/repo")

        mockMvc.post("/api/v1/projects") {
            with(admin)
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.fieldErrors[0].field") { value("githubUrl") }
        }
    }

    // ── PUT /api/v1/projects/{id} ─────────────────────────────────────────────

    @Test
    fun `PUT project returns 200 with updated data`() {
        val updated = sampleResponse().copy(description = "Updated description")
        given(projectService.updateProject(ArgumentMatchers.anyLong(), anyArg())).willReturn(updated)

        mockMvc.put("/api/v1/projects/1") {
            with(admin)
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(ProjectUpdateRequest(description = "Updated description"))
        }.andExpect {
            status { isOk() }
            jsonPath("$.description") { value("Updated description") }
        }
    }

    @Test
    fun `PUT project for non-existent id returns 404`() {
        given(projectService.updateProject(ArgumentMatchers.anyLong(), anyArg())).willThrow(ProjectNotFoundException(99))

        mockMvc.put("/api/v1/projects/99") {
            with(admin)
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(ProjectUpdateRequest(title = "New title"))
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.status") { value(404) }
        }
    }

    @Test
    fun `PUT project without credentials returns 401`() {
        mockMvc.put("/api/v1/projects/1") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(ProjectUpdateRequest(title = "New"))
        }.andExpect {
            status { isUnauthorized() }
        }
    }

    // ── DELETE /api/v1/projects/{id} ──────────────────────────────────────────

    @Test
    fun `DELETE project returns 204`() {
        mockMvc.delete("/api/v1/projects/1") {
            with(admin)
        }.andExpect {
            status { isNoContent() }
        }
    }

    @Test
    fun `DELETE project for non-existent id returns 404`() {
        willThrow(ProjectNotFoundException(99)).given(projectService).deleteProject(ArgumentMatchers.anyLong())

        mockMvc.delete("/api/v1/projects/99") {
            with(admin)
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.status") { value(404) }
        }
    }

    @Test
    fun `DELETE project without credentials returns 401`() {
        mockMvc.delete("/api/v1/projects/1")
            .andExpect { status { isUnauthorized() } }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    @Suppress("UNCHECKED_CAST")
    private fun <T> anyArg(): T = ArgumentMatchers.any<T>() as T

    private fun sampleResponse() = ProjectResponse(
        id = 1L,
        title = "Test Project",
        tags = listOf("kotlin", "spring-boot"),
        date = LocalDate.of(2025, 11, 1),
        description = "A test project.",
        githubUrl = "https://github.com/user/repo",
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )

    private fun validCreateRequest() = ProjectCreateRequest(
        title = "Test Project",
        tags = listOf("kotlin"),
        date = LocalDate.of(2025, 11, 1),
        description = "A test project.",
        githubUrl = "https://github.com/user/repo"
    )
}
