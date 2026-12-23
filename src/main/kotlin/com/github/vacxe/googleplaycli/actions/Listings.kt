package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.*
import com.google.api.services.androidpublisher.model.Listing
import com.google.api.services.androidpublisher.model.ListingsListResponse

interface Listings : BaseAction {
    fun listingsList(model: EditModel): ListingsListResponse =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.listings().list(model.packageName, editId).withParameters(model).execute()
        }

    fun listingsDeleteAll(model: EditModel): Void? =
        withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.listings().deleteall(model.packageName, editId).withParameters(model).execute()
        }

    fun listingsDelete(model: ListingsDeleteModel): Void? =
        withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.listings().delete(model.packageName, editId, model.language).withParameters(model).execute()
        }

    fun listingsGet(model: ListingsGetModel): Listing =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.listings().get(model.packageName, editId, model.language).withParameters(model).execute()
        }

    fun listingsUpdate(model: ListingsUpdateModel): Listing {
        val listing = Listing().apply {
            fullDescription = model.fullDescription
            shortDescription = model.shortDescription
            title = model.title
            video = model.video
        }
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.listings().update(model.packageName, editId, model.language, listing).withParameters(model).execute()
        }
    }

    fun listingsPatch(model: ListingsPatchModel): Listing {
        val listing = Listing().apply {
            model.fullDescription?.let { fullDescription = it }
            model.shortDescription?.let { shortDescription = it }
            model.title?.let { title = it }
            model.video?.let { video = it }
        }
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.listings().patch(model.packageName, editId, model.language, listing).withParameters(model).execute()
        }
    }
}
