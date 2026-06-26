package com.raveline.gitclonemindera.data.mapper

import com.raveline.gitclonemindera.data.local.entity.RepoEntity
import com.raveline.gitclonemindera.data.remote.dto.RepoDto
import com.raveline.gitclonemindera.domain.model.Repository
import java.time.Instant

fun RepoDto.toEntity(): RepoEntity = RepoEntity(
    id = id,
    name = name,
    fullName = fullName,
    description = description,
    ownerLogin = owner.login,
    ownerAvatarUrl = owner.avatarUrl,
    language = language,
    stars = stargazersCount,
    forks = forksCount,
    watchers = watchersCount,
    openIssues = openIssuesCount,
    updatedAtEpochMillis = updatedAt?.toEpochMilli(),
    htmlUrl = htmlUrl,
)

fun RepoEntity.toDomain(): Repository = Repository(
    id = id,
    name = name,
    fullName = fullName,
    description = description,
    ownerLogin = ownerLogin,
    ownerAvatarUrl = ownerAvatarUrl,
    language = language,
    stars = stars,
    forks = forks,
    watchers = watchers,
    openIssues = openIssues,
    updatedAt = updatedAtEpochMillis?.let(Instant::ofEpochMilli),
    htmlUrl = htmlUrl,
)
