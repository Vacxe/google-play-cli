package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.TestersGetModel
import com.github.vacxe.googleplaycli.actions.model.TestersPatchModel
import com.github.vacxe.googleplaycli.actions.model.TestersUpdateModel
import com.google.api.services.androidpublisher.model.Testers

interface Testers : BaseAction {
    fun testersGet(model: TestersGetModel): Testers =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.testers().get(model.packageName, editId, model.track).withParameters(model).execute()
        }

    fun testersUpdate(model: TestersUpdateModel): Testers {
        val testers = Testers().apply { googleGroups = model.googleGroups }
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.testers().update(model.packageName, editId, model.track, testers).withParameters(model).execute()
        }
    }

    fun testersPatch(model: TestersPatchModel): Testers {
        val testers = Testers().apply { model.googleGroups?.let { googleGroups = it } }
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.testers().patch(model.packageName, editId, model.track, testers).withParameters(model).execute()
        }
    }
}
