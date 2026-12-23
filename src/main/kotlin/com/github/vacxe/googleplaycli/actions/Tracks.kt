package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.*
import com.google.api.services.androidpublisher.model.ListReleaseSummariesResponse
import com.google.api.services.androidpublisher.model.LocalizedText
import com.google.api.services.androidpublisher.model.Track
import com.google.api.services.androidpublisher.model.TrackConfig
import com.google.api.services.androidpublisher.model.TrackRelease
import com.google.api.services.androidpublisher.model.TracksListResponse

interface Tracks : BaseAction {
    fun tracksList(model: EditModel): TracksListResponse =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.tracks().list(model.packageName, editId).withParameters(model).execute()
        }

    fun tracksGet(model: TracksGetModel): Track =
        withEdit(model.packageName, model.editId, commitIfCreated = false) { edits, editId ->
            edits.tracks().get(model.packageName, editId, model.track).withParameters(model).execute()
        }

    fun tracksPatch(model: TracksPatchModel): Track {
        val track = Track().setReleases(listOf(model.release.toTrackRelease()))
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.tracks().patch(model.packageName, editId, model.track, track).withParameters(model).execute()
        }
    }

    fun tracksUpdate(model: TracksUpdateModel): Track {
        val track = Track().setReleases(listOf(model.release.toTrackRelease()))
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.tracks().update(model.packageName, editId, model.track, track).withParameters(model).execute()
        }
    }

    fun tracksCreate(model: TracksCreateModel): Track {
        val config = TrackConfig().apply {
            track = model.track
            type = model.type
            model.formFactor?.let { formFactor = it }
        }
        return withEdit(model.packageName, model.editId, commitIfCreated = true) { edits, editId ->
            edits.tracks().create(model.packageName, editId, config).withParameters(model).execute()
        }
    }

    fun tracksReleasesList(model: TracksReleasesListModel): ListReleaseSummariesResponse =
        androidPublisher.applications()
            .tracks()
            .releases()
            .list("applications/${model.packageName}/tracks/${model.track}")
            .withParameters(model)
            .execute()

    private fun TrackReleaseModel.toTrackRelease(): TrackRelease = TrackRelease().also { release ->
        release.versionCodes = versionCodes
        release.userFraction = userFraction
        release.status = status
        name?.let { release.name = it }
        inAppUpdatePriority?.let { release.inAppUpdatePriority = it }
        if (releaseNotes.isNotEmpty()) {
            release.releaseNotes = releaseNotes.map { (language, text) ->
                LocalizedText().setLanguage(language).setText(text)
            }
        }
    }
}
