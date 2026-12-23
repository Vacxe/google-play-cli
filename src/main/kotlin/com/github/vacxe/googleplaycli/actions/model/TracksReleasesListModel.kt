package com.github.vacxe.googleplaycli.actions.model

class TracksReleasesListModel(
    val packageName: String,
    val track: String,
    requestParameters: String?
) : RequestModel(requestParameters)
