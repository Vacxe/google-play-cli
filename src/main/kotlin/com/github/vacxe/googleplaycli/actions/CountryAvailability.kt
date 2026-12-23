package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.CountryAvailabilityGetModel
import com.google.api.services.androidpublisher.model.TrackCountryAvailability

interface CountryAvailability : BaseAction {
    fun countryAvailabilityGet(model: CountryAvailabilityGetModel): TrackCountryAvailability =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.countryavailability().get(model.packageName, editId, model.track).withParameters(model).execute()
        }
}
