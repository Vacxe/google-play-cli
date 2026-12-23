package com.github.vacxe.googleplaycli.actions.model

import java.nio.file.Path

class OrdersReviewRefundModel(
    val packageName: String,
    val orderId: String,
    val jsonPath: Path,
    requestParameters: String?
) : RequestModel(requestParameters)
