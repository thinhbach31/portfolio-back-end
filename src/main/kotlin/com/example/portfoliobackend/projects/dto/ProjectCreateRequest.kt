package com.example.portfoliobackend.projects.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDate

data class ProjectCreateRequest(
    @field:NotBlank(message = "must not be blank")
    @field:Size(max = 200, message = "must not exceed 200 characters")
    val title: String,

    @field:NotNull(message = "must not be null")
    val tags: List<String>,

    @field:NotNull(message = "must not be null")
    val date: LocalDate,

    @field:NotBlank(message = "must not be blank")
    @field:Size(max = 5000, message = "must not exceed 5000 characters")
    val description: String,

    @field:NotBlank(message = "must not be blank")
    @field:Pattern(
        regexp = "https://github\\.com/.+",
        message = "must start with https://github.com/"
    )
    val githubUrl: String
)
