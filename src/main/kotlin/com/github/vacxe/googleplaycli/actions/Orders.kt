package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.OrdersBatchGetModel
import com.github.vacxe.googleplaycli.actions.model.OrdersGetModel
import com.github.vacxe.googleplaycli.actions.model.OrdersRefundModel
import com.github.vacxe.googleplaycli.actions.model.OrdersReviewRefundModel
import com.google.api.services.androidpublisher.model.BatchGetOrdersResponse
import com.google.api.services.androidpublisher.model.Order
import com.google.api.services.androidpublisher.model.OrdersReviewRefundRequest
import java.nio.file.Files

interface Orders : BaseAction {
    fun ordersRefund(model: OrdersRefundModel): Void? =
        androidPublisher.orders()
            .refund(model.packageName, model.orderId)
            .apply { revoke = model.revoke }
            .withParameters(model)
            .execute()

    fun ordersGet(model: OrdersGetModel): Order =
        androidPublisher.orders().get(model.packageName, model.orderId).withParameters(model).execute()

    fun ordersBatchGet(model: OrdersBatchGetModel): BatchGetOrdersResponse =
        androidPublisher.orders()
            .batchget(model.packageName)
            .apply { orderIds = model.orderIds }
            .withParameters(model)
            .execute()

    fun ordersReviewRefund(model: OrdersReviewRefundModel): Void? {
        val request = Files.newInputStream(model.jsonPath).use {
            androidPublisher.jsonFactory.fromInputStream(it, OrdersReviewRefundRequest::class.java)
        }
        return androidPublisher.orders()
            .reviewrefund(model.packageName, model.orderId, request)
            .withParameters(model)
            .execute()
    }
}
