package com.example.portfoliobackend.projects.dto

import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDate

data class ProjectUpdateRequest(
    @field:Size(max = 200, message = "must not exceed 200 characters")
    val title: String? = null,

    val tags: List<String>? = null,

    val date: LocalDate? = null,

    @field:Size(max = 5000, message = "must not exceed 5000 characters")
    val description: String? = null,

    @field:Pattern(
        regexp = "https://github\\.com/.+",
        message = "must start with https://github.com/"
    )
    val githubUrl: String? = null
)
