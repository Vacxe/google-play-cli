package com.github.vacxe.googleplaycli.actions.model

class InappproductsBatchDeleteModel(
    val packageName: String,
    val skus: List<String>,
    val latencyTolerance: String?,
    requestParameters: String?
) : RequestModel(requestParameters)
