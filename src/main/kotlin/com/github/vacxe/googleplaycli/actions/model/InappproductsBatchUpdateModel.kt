package com.github.vacxe.googleplaycli.actions.model

import java.nio.file.Path

class InappproductsBatchUpdateModel(
    val packageName: String,
    val jsonPath: Path,
    requestParameters: String?
) : RequestModel(requestParameters)
