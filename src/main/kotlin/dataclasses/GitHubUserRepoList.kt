package com.learning.dataclasses

import kotlinx.serialization.Serializable

@Serializable
data class GitHubUserRepoList (
    val id: Long,
    val name: String,
    val html_url: String
)