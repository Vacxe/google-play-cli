package com.github.vacxe.googleplaycli.core

import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.choice

abstract class EditCommand(name: String, actionDescription: String = "") : BaseCommand(name, actionDescription) {
    val editId: String? by option("--edit-id", "-id", help = "Edit id")

    private val changesNotSentForReviewOption: String by option(
        "--changes-not-sent-for-review",
        "-nr",
        help = "Commit with changesNotSentForReview. Applies to `edit commit` and to the automatic commit done when --edit-id is omitted"
    )
        .choice("true", "false")
        .default("false")

    val changesNotSentForReview: Boolean get() = changesNotSentForReviewOption.toBoolean()

    override val changesNotSentForReviewOnAutoCommit: Boolean get() = changesNotSentForReview
}
