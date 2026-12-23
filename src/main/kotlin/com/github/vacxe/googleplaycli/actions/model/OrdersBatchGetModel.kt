package com.github.vacxe.googleplaycli.actions.model

class OrdersBatchGetModel(
    val packageName: String,
    val orderIds: List<String>,
    requestParameters: String?
) : RequestModel(requestParameters)
