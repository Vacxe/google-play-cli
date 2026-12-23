package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.ApksAddExternallyHostedModel
import com.github.vacxe.googleplaycli.actions.model.ApksUploadModel
import com.github.vacxe.googleplaycli.actions.model.EditModel
import com.github.vacxe.googleplaycli.core.constants.MediaType.MIME_TYPE_APK
import com.google.api.client.http.FileContent
import com.google.api.services.androidpublisher.model.Apk
import com.google.api.services.androidpublisher.model.ApksAddExternallyHostedRequest
import com.google.api.services.androidpublisher.model.ApksAddExternallyHostedResponse
import com.google.api.services.androidpublisher.model.ApksListResponse
import com.google.api.services.androidpublisher.model.ExternallyHostedApk
import java.nio.file.Files

interface Apks : BaseAction {
    fun apksList(model: EditModel): ApksListResponse =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.apks().list(model.packageName, editId).withParameters(model).execute()
        }

    fun apksUpload(model: ApksUploadModel): Apk =
        withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.apks()
                .upload(model.packageName, editId, FileContent(MIME_TYPE_APK, model.apk))
                .withParameters(model)
                .execute()
        }

    fun apksAddExternallyHosted(model: ApksAddExternallyHostedModel): ApksAddExternallyHostedResponse {
        val apk = Files.newInputStream(model.jsonPath).use {
            androidPublisher.jsonFactory.fromInputStream(it, ExternallyHostedApk::class.java)
        }
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.apks()
                .addexternallyhosted(
                    model.packageName,
                    editId,
                    ApksAddExternallyHostedRequest().setExternallyHostedApk(apk)
                )
                .withParameters(model)
                .execute()
        }
    }
}
