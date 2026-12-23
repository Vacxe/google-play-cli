package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.ImagesDeleteAllModel
import com.github.vacxe.googleplaycli.actions.model.ImagesDeleteModel
import com.github.vacxe.googleplaycli.actions.model.ImagesListModel
import com.github.vacxe.googleplaycli.actions.model.ImagesUploadModel
import com.github.vacxe.googleplaycli.core.constants.MediaType
import com.google.api.client.http.FileContent
import com.google.api.services.androidpublisher.model.ImagesDeleteAllResponse
import com.google.api.services.androidpublisher.model.ImagesListResponse
import com.google.api.services.androidpublisher.model.ImagesUploadResponse

interface Images : BaseAction {
    fun imagesList(model: ImagesListModel): ImagesListResponse =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.images()
                .list(model.packageName, editId, model.language, model.imageType)
                .withParameters(model)
                .execute()
        }

    fun imagesDelete(model: ImagesDeleteModel): Void? =
        withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.images()
                .delete(model.packageName, editId, model.language, model.imageType, model.imageId)
                .withParameters(model)
                .execute()
        }

    fun imagesDeleteAll(model: ImagesDeleteAllModel): ImagesDeleteAllResponse =
        withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.images()
                .deleteall(model.packageName, editId, model.language, model.imageType)
                .withParameters(model)
                .execute()
        }

    fun imagesUploadAll(model: ImagesUploadModel): ImagesUploadResponse =
        withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.images()
                .upload(
                    model.packageName,
                    editId,
                    model.language,
                    model.imageType,
                    FileContent(MediaType.MIME_TYPE_PNG, model.image)
                )
                .withParameters(model)
                .execute()
        }
}
