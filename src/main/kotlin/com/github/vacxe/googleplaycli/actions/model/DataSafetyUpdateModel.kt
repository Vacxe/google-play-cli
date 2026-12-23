package com.github.vacxe.googleplaycli.actions.model

import java.nio.file.Path

class DataSafetyUpdateModel(
    val packageName: String,
    val csvPath: Path,
    requestParameters: String?
) : RequestModel(requestParameters)
