package com.github.vacxe.googleplaycli.actions.model

class TracksUpdateModel(
    val packageName: String,
    val editId: String?,
    val track: String,
    val release: TrackReleaseModel,
    requestParameters: String?
) : RequestModel(requestParameters)
