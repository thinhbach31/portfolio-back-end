package com.example.portfoliobackend.projects

import org.springframework.data.jpa.repository.JpaRepository

interface ProjectRepository : JpaRepository<Project, Long> {
    fun findAllByOrderByDateDesc(): List<Project>
}
