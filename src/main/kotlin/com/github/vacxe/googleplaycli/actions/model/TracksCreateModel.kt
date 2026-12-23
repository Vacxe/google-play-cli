package com.github.vacxe.googleplaycli.actions.model

class TracksCreateModel(
    val packageName: String,
    val editId: String?,
    val track: String,
    val type: String,
    val formFactor: String?,
    requestParameters: String?
) : RequestModel(requestParameters)
