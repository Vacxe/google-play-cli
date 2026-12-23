package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.RequestModel
import com.google.api.services.androidpublisher.AndroidPublisher
import com.google.api.services.androidpublisher.AndroidPublisherRequest

interface BaseAction {
    val androidPublisher: AndroidPublisher

    /** Applied to the commit of a temporary edit created by [withEdit]. */
    val changesNotSentForReviewOnAutoCommit: Boolean get() = false

    /**
     * Runs [block] inside an edit.
     *
     * If [editId] is provided, the caller owns the edit lifecycle (validate/commit) and it is used as-is.
     * Otherwise a temporary edit is created: when [commitIfCreated] is true it is committed after [block]
     * succeeds (so one-shot write commands take effect), otherwise it is deleted (read-only commands).
     * A temporary edit is also deleted if [block] or the commit fails.
     */
    fun <T> withEdit(
        packageName: String,
        editId: String?,
        commitIfCreated: Boolean,
        block: (edits: AndroidPublisher.Edits, editId: String) -> T
    ): T {
        val edits = androidPublisher.edits()
        if (editId != null) return block(edits, editId)

        val temporaryEditId = edits.insert(packageName, null).execute().id
        try {
            val result = block(edits, temporaryEditId)
            if (commitIfCreated) {
                edits.commit(packageName, temporaryEditId)
                    .setChangesNotSentForReview(changesNotSentForReviewOnAutoCommit)
                    .execute()
            } else {
                deleteTemporaryEdit(edits, packageName, temporaryEditId)
            }
            return result
        } catch (e: Exception) {
            deleteTemporaryEdit(edits, packageName, temporaryEditId)
            throw e
        }
    }

    // Best effort: an abandoned edit expires on its own. Report on stderr so stdout stays parseable.
    private fun deleteTemporaryEdit(edits: AndroidPublisher.Edits, packageName: String, editId: String) {
        runCatching { edits.delete(packageName, editId).execute() }
            .onFailure { System.err.println("Warning: failed to delete temporary edit $editId: ${it.message}") }
    }

    fun <R : AndroidPublisherRequest<*>> R.withParameters(model: RequestModel): R = apply {
        model.parameters.forEach { (key, value) -> set(key, value) }
    }
}
