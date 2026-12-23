package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.DeobfuscationfilesUploadModel
import com.github.vacxe.googleplaycli.core.constants.MediaType.MIME_TYPE_STREAM
import com.google.api.client.http.FileContent
import com.google.api.services.androidpublisher.model.DeobfuscationFilesUploadResponse

interface DeobfuscationFiles : BaseAction {
    fun deobfuscationFilesUpload(model: DeobfuscationfilesUploadModel): DeobfuscationFilesUploadResponse =
        withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.deobfuscationfiles()
                .upload(
                    model.packageName,
                    editId,
                    model.apkVersionCode,
                    model.deobfuscationFileType,
                    FileContent(MIME_TYPE_STREAM, model.deobfuscation)
                )
                .withParameters(model)
                .execute()
        }
}
