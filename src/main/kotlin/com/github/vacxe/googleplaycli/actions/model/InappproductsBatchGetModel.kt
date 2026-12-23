package com.github.vacxe.googleplaycli.actions.model

class InappproductsBatchGetModel(
    val packageName: String,
    val skus: List<String>,
    requestParameters: String?
) : RequestModel(requestParameters)
