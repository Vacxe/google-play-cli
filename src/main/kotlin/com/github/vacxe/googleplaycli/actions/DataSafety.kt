package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.DataSafetyUpdateModel
import com.google.api.services.androidpublisher.model.SafetyLabelsUpdateRequest
import com.google.api.services.androidpublisher.model.SafetyLabelsUpdateResponse

interface DataSafety : BaseAction {
    fun dataSafetyUpdate(model: DataSafetyUpdateModel): SafetyLabelsUpdateResponse =
        androidPublisher.applications()
            .dataSafety(model.packageName, SafetyLabelsUpdateRequest().setSafetyLabels(model.csvPath.toFile().readText()))
            .withParameters(model)
            .execute()
}
