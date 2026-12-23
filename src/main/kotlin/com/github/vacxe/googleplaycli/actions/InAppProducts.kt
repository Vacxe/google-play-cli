package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.*
import com.google.api.services.androidpublisher.model.InAppProduct
import com.google.api.services.androidpublisher.model.InappproductsBatchDeleteRequest
import com.google.api.services.androidpublisher.model.InappproductsBatchGetResponse
import com.google.api.services.androidpublisher.model.InappproductsBatchUpdateRequest
import com.google.api.services.androidpublisher.model.InappproductsBatchUpdateResponse
import com.google.api.services.androidpublisher.model.InappproductsDeleteRequest
import com.google.api.services.androidpublisher.model.InappproductsListResponse
import java.nio.file.Files
import java.nio.file.Path

interface InAppProducts : BaseAction {

    fun inAppProductsDelete(model: InappproductsDeleteModel): Void? =
        androidPublisher.inappproducts().delete(model.packageName, model.sku).withParameters(model).execute()

    fun inAppProductsGet(model: InappproductsGetModel): InAppProduct =
        androidPublisher.inappproducts().get(model.packageName, model.sku).withParameters(model).execute()

    fun inAppProductsInsert(model: InappproductsInsertModel): InAppProduct =
        androidPublisher.inappproducts()
            .insert(model.packageName, readJson(model.jsonPath, InAppProduct::class.java))
            .setAutoConvertMissingPrices(model.autoConvertMissingPrices)
            .withParameters(model)
            .execute()

    fun inAppProductsList(model: DefaultModel): InappproductsListResponse =
        androidPublisher.inappproducts().list(model.packageName).withParameters(model).execute()

    fun inAppProductsPatch(model: InappproductsPatchModel): InAppProduct =
        androidPublisher.inappproducts()
            .patch(model.packageName, model.sku, readJson(model.jsonPath, InAppProduct::class.java))
            .setAutoConvertMissingPrices(model.autoConvertMissingPrices)
            .withParameters(model)
            .execute()

    fun inAppProductsUpdate(model: InappproductsUpdateModel): InAppProduct =
        androidPublisher.inappproducts()
            .update(model.packageName, model.sku, readJson(model.jsonPath, InAppProduct::class.java))
            .setAutoConvertMissingPrices(model.autoConvertMissingPrices)
            .withParameters(model)
            .execute()

    fun inAppProductsBatchGet(model: InappproductsBatchGetModel): InappproductsBatchGetResponse =
        androidPublisher.inappproducts()
            .batchGet(model.packageName)
            .apply { sku = model.skus }
            .withParameters(model)
            .execute()

    fun inAppProductsBatchUpdate(model: InappproductsBatchUpdateModel): InappproductsBatchUpdateResponse =
        androidPublisher.inappproducts()
            .batchUpdate(model.packageName, readJson(model.jsonPath, InappproductsBatchUpdateRequest::class.java))
            .withParameters(model)
            .execute()

    fun inAppProductsBatchDelete(model: InappproductsBatchDeleteModel): Void? {
        val request = InappproductsBatchDeleteRequest().setRequests(
            model.skus.map { sku ->
                InappproductsDeleteRequest().apply {
                    packageName = model.packageName
                    this.sku = sku
                    model.latencyTolerance?.let { latencyTolerance = it }
                }
            }
        )
        return androidPublisher.inappproducts()
            .batchDelete(model.packageName, request)
            .withParameters(model)
            .execute()
    }

    private fun <T> readJson(path: Path, type: Class<T>): T =
        Files.newInputStream(path).use { androidPublisher.jsonFactory.fromInputStream(it, type) }
}
