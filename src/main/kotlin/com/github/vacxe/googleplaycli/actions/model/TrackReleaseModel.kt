package com.github.vacxe.googleplaycli.actions.model

class TrackReleaseModel(
    val versionCodes: List<Long>,
    val userFraction: Double?,
    val status: String?,
    val name: String? = null,
    val releaseNotes: Map<String, String> = emptyMap(),
    val inAppUpdatePriority: Int? = null
)
