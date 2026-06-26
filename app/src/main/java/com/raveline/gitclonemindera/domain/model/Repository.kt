package com.raveline.gitclonemindera.domain.model

import androidx.compose.runtime.Immutable
import java.time.Instant

@Immutable
data class Repository(
    val id: Long,
    val name: String,
    val fullName: String,
    val description: String?,
    val ownerLogin: String,
    val ownerAvatarUrl: String,
    val language: String?,
    val stars: Int,
    val forks: Int,
    val watchers: Int,
    val openIssues: Int,
    val updatedAt: Instant?,
    val htmlUrl: String,
)
