package com.learning.dataclasses

import kotlinx.serialization.Serializable

@Serializable
data class GhContentsLinks (
    val self: String,
    val git: String,
    val html: String
)