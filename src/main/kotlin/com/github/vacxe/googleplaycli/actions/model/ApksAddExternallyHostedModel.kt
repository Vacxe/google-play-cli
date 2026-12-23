package com.github.vacxe.googleplaycli.actions.model

import java.nio.file.Path

class ApksAddExternallyHostedModel(
    val packageName: String,
    val editId: String?,
    val jsonPath: Path,
    requestParameters: String?
) : RequestModel(requestParameters)
