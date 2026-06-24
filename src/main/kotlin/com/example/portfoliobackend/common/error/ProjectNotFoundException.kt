package com.example.portfoliobackend.common.error

class ProjectNotFoundException(id: Long) : RuntimeException("Project with id $id not found")
