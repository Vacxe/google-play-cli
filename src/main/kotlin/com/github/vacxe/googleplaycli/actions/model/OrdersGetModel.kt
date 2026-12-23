package com.github.vacxe.googleplaycli.actions.model

class OrdersGetModel(
    val packageName: String,
    val orderId: String,
    requestParameters: String?
) : RequestModel(requestParameters)
