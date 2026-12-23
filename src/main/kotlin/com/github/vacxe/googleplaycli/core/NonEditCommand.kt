package com.github.vacxe.googleplaycli.core

import com.github.ajalt.clikt.parameters.options.deprecated
import com.github.ajalt.clikt.parameters.options.option

/**
 * Command for an API that is not scoped to an edit, but historically exposed `--edit-id`.
 * The option is still accepted (hidden) so existing scripts keep working, and a deprecation warning is printed.
 */
abstract class NonEditCommand(name: String, actionDescription: String = "") : BaseCommand(name, actionDescription) {
    @Suppress("unused")
    private val legacyEditId: String? by option("--edit-id", "-id", hidden = true)
        .deprecated("WARNING: --edit-id is ignored by this command and will be removed in a future release")
}
