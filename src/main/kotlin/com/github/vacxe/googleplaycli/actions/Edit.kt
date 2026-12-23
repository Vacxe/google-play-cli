package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.DefaultModel
import com.github.vacxe.googleplaycli.actions.model.EditCommitModel
import com.github.vacxe.googleplaycli.actions.model.EditModel
import com.github.vacxe.googleplaycli.actions.model.EditRequiredModel
import com.google.api.services.androidpublisher.model.AppEdit

interface Edit : BaseAction {
    fun editCreate(model: DefaultModel): String =
        androidPublisher.edits().insert(model.packageName, null).withParameters(model).execute().id

    fun editGet(model: EditRequiredModel): AppEdit =
        androidPublisher.edits().get(model.packageName, model.editId).withParameters(model).execute()

    fun editDelete(model: EditRequiredModel): Void? =
        androidPublisher.edits().delete(model.packageName, model.editId).withParameters(model).execute()

    fun editCommit(model: EditCommitModel): AppEdit =
        androidPublisher.edits()
            .commit(model.packageName, model.editId)
            .apply { changesNotSentForReview = model.changesNotSentForReview }
            .withParameters(model)
            .execute()

    fun editValidate(model: EditModel): AppEdit =
        androidPublisher.edits().validate(model.packageName, model.editId).withParameters(model).execute()
}
