package com.example.portfoliobackend.projects

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import java.time.LocalDate

@DataJpaTest
class ProjectRepositoryTest {

    @Autowired
    lateinit var projectRepository: ProjectRepository

    @Test
    fun `findAllByOrderByDateDesc returns empty list when no projects exist`() {
        val result = projectRepository.findAllByOrderByDateDesc()
        assertThat(result).isEmpty()
    }

    @Test
    fun `findAllByOrderByDateDesc returns projects ordered newest date first`() {
        val older = projectRepository.save(project(date = LocalDate.of(2024, 1, 1), title = "Older"))
        val newer = projectRepository.save(project(date = LocalDate.of(2025, 6, 1), title = "Newer"))

        val result = projectRepository.findAllByOrderByDateDesc()

        assertThat(result).hasSize(2)
        assertThat(result[0].id).isEqualTo(newer.id)
        assertThat(result[1].id).isEqualTo(older.id)
    }

    private fun project(date: LocalDate, title: String) = Project(
        title = title,
        date = date,
        description = "A project description",
        githubUrl = "https://github.com/user/repo",
        tags = mutableListOf("kotlin")
    )
}
