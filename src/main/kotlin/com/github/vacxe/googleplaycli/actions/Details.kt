package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.DetailsPatchModel
import com.github.vacxe.googleplaycli.actions.model.DetailsUpdateModel
import com.github.vacxe.googleplaycli.actions.model.EditModel
import com.google.api.services.androidpublisher.model.AppDetails

interface Details : BaseAction {
    fun detailsGet(model: EditModel): AppDetails =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.details().get(model.packageName, editId).withParameters(model).execute()
        }

    fun detailsPatch(model: DetailsPatchModel): AppDetails {
        val appDetails = AppDetails().apply {
            model.contactEmail?.let { contactEmail = it }
            model.contactPhone?.let { contactPhone = it }
            model.contactWebsite?.let { contactWebsite = it }
            model.defaultLanguage?.let { defaultLanguage = it }
        }
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.details().patch(model.packageName, editId, appDetails).withParameters(model).execute()
        }
    }

    fun detailsUpdate(model: DetailsUpdateModel): AppDetails {
        val appDetails = AppDetails().apply {
            model.contactEmail?.let { contactEmail = it }
            model.contactPhone?.let { contactPhone = it }
            model.contactWebsite?.let { contactWebsite = it }
            model.defaultLanguage?.let { defaultLanguage = it }
        }
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.details().update(model.packageName, editId, appDetails).withParameters(model).execute()
        }
    }
}
