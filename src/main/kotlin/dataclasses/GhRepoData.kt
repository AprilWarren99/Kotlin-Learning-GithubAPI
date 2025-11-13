package com.learning.dataclasses

import kotlinx.serialization.Serializable

@Serializable
data class GhRepoData (
    val name: String,
    val path: String,
    val sha: String,
    val size: Int,
    val url: String,
    val download_url: String? = null,
    val _links: GhContentsLinks
)