package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.BundlesUploadModel
import com.github.vacxe.googleplaycli.actions.model.EditModel
import com.github.vacxe.googleplaycli.core.constants.MediaType.MIME_TYPE_STREAM
import com.google.api.client.http.FileContent
import com.google.api.services.androidpublisher.model.Bundle
import com.google.api.services.androidpublisher.model.BundlesListResponse

interface Bundles : BaseAction {
    fun bundlesList(model: EditModel): BundlesListResponse =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.bundles().list(model.packageName, editId).withParameters(model).execute()
        }

    fun bundlesUpload(model: BundlesUploadModel): Bundle =
        withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.bundles()
                .upload(model.packageName, editId, FileContent(MIME_TYPE_STREAM, model.bundle))
                .apply {
                    ackBundleInstallationWarning = model.ackBundleInstallationWarning
                    model.deviceTierConfigId?.let { deviceTierConfigId = it }
                }
                .withParameters(model)
                .execute()
        }
}
