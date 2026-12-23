package com.github.vacxe.googleplaycli

import com.github.ajalt.clikt.parameters.options.*
import com.github.ajalt.clikt.parameters.types.*
import com.github.vacxe.googleplaycli.actions.model.*
import com.github.vacxe.googleplaycli.core.BaseCommand
import com.github.vacxe.googleplaycli.core.EditCommand
import com.github.vacxe.googleplaycli.core.NonEditCommand
import java.io.File
import java.nio.file.Path

object Commands {
    object Apks {
        class List : EditCommand(
            name = "list",
            actionDescription = "Lists all current APKs for the specified package and edit"
        ) {
            override fun run(api: PlayStoreApi) = api.apksList(EditModel(packageName, editId, parameters))
        }

        class Upload : EditCommand(name = "upload", actionDescription = "Uploads an APK and adds it to the edit") {
            private val apk: File by option("--apk", "-a", help = "Apk file path").file().required()
            override fun run(api: PlayStoreApi) = api.apksUpload(ApksUploadModel(packageName, editId, apk, parameters))
        }

        class AddExternallyHosted : EditCommand(
            name = "add-externally-hosted",
            actionDescription = "Creates a new APK without uploading the APK itself to Google Play, instead hosting the APK at a specified URL. Only available to organizations using Managed Play"
        ) {
            private val jsonPath: Path by option("--file", "-f", help = "ExternallyHostedApk JSON file path")
                .path(mustExist = true, canBeDir = false).required()

            override fun run(api: PlayStoreApi) =
                api.apksAddExternallyHosted(ApksAddExternallyHostedModel(packageName, editId, jsonPath, parameters))
        }
    }

    object Bundles {
        class List : EditCommand(name = "list", actionDescription = "List of all Android App Bundle") {
            override fun run(api: PlayStoreApi) = api.bundlesList(EditModel(packageName, editId, parameters))
        }

        class Upload :
            EditCommand(name = "upload", actionDescription = "Uploads a new Android App Bundle to this edit") {
            private val bundle: File by option("--bundle", "-b", help = "Bundle file path").file().required()
            private val ackBundleInstallationWarning: Boolean by option(
                "--ack-bundle-installation-warning",
                "-a",
                help = "Must be set to true if the bundle installation may trigger a warning on user devices (for example, if installation size may be over a threshold, typically 100 MB)."
            )
                .flag(default = false)

            private val deviceTierConfigId: String? by option(
                "--device-tier-config-id",
                "-t",
                help = "Device tier config (DTC) to be used for generating deliverables (APKs). Contains id of the DTC or \"LATEST\" for last uploaded DTC."
            )

            override fun run(api: PlayStoreApi) = api.bundlesUpload(
                BundlesUploadModel(
                    packageName,
                    editId,
                    bundle,
                    ackBundleInstallationWarning,
                    deviceTierConfigId,
                    parameters
                )
            )
        }
    }

    object Deobfuscationfiles {
        class Upload : EditCommand(
            name = "upload",
            actionDescription = "Uploads the deobfuscation file of the specified APK. If a deobfuscation file already exists, it will be replaced"
        ) {
            private val deobfuscation: File by option("--deobfuscation", "-d", help = "Deobfuscation file path")
                .file()
                .required()

            private val versionCode: Int by option(
                "--version-code",
                "-v",
                help = "The version code Apk/Bundle whose deobfuscation file is being uploaded."
            )
                .int().required()

            private val deobfuscationFileType: String by option(
                "--deobfuscation-file-type",
                "-t",
                help = "Acceptable values are: proguard, nativeCode"
            )
                .choice("proguard", "nativeCode")
                .default("proguard")

            override fun run(api: PlayStoreApi) = api.deobfuscationFilesUpload(
                DeobfuscationfilesUploadModel(
                    packageName,
                    editId,
                    versionCode,
                    deobfuscation,
                    deobfuscationFileType,
                    parameters
                )
            )
        }
    }

    object Details {
        class Get : EditCommand(
            name = "get",
            actionDescription = "Fetches app details for this edit. This includes the default language and developer support contact information"
        ) {
            override fun run(api: PlayStoreApi) = api.detailsGet(EditModel(packageName, editId, parameters))
        }

        class Patch : EditCommand(name = "patch", actionDescription = "Updates app details for this edit") {
            private val contactEmail: String? by option(
                "--contact-email",
                "-e",
                help = "The user-visible support email for this app"
            )
            private val contactPhone: String? by option(
                "--contact-phone",
                help = "The user-visible support telephone number for this app"
            )
            private val contactWebsite: String? by option(
                "--contact-website",
                "-w",
                help = "The user-visible website for this app"
            )
            private val defaultLanguage: String? by option(
                "--default-language",
                "-l",
                help = "Default language code, in BCP 47 format (eg \"en-US\")."
            )

            override fun run(api: PlayStoreApi) = api.detailsPatch(
                DetailsPatchModel(
                    packageName,
                    editId,
                    contactEmail,
                    contactPhone,
                    contactWebsite,
                    defaultLanguage,
                    parameters
                )
            )
        }

        class Update : EditCommand(name = "update", actionDescription = "Updates app details for this edit") {
            private val contactEmail: String? by option(
                "--contact-email",
                "-e",
                help = "The user-visible support email for this app"
            )
            private val contactPhone: String? by option(
                "--contact-phone",
                help = "The user-visible support telephone number for this app"
            )
            private val contactWebsite: String? by option(
                "--contact-website",
                "-w",
                help = "The user-visible website for this app"
            )
            private val defaultLanguage: String? by option(
                "--default-language",
                "-l",
                help = "Default language code, in BCP 47 format (eg \"en-US\")."
            )

            override fun run(api: PlayStoreApi) = api.detailsUpdate(
                DetailsUpdateModel(
                    packageName,
                    editId,
                    contactEmail,
                    contactPhone,
                    contactWebsite,
                    defaultLanguage,
                    parameters
                )
            )
        }
    }

    object DeviceTiersConfigs {
        class Get : NonEditCommand(name = "get", actionDescription = "Returns a particular device tier config") {
            private val deviceTierConfigId: String by option(
                "--device-tier-config-id",
                "-t",
                help = "Id of an existing device tier config"
            )
                .required()

            override fun run(api: PlayStoreApi) = api.deviceTierConfigsGet(
                DeviceTierConfigsGetModel(
                    packageName,
                    deviceTierConfigId.toLong(),
                    parameters
                )
            )
        }

        class List : NonEditCommand(
            name = "list",
            actionDescription = "Returns created device tier configs, ordered by descending creation time"
        ) {
            override fun run(api: PlayStoreApi) =
                api.deviceTierConfigsList(DeviceTierConfigsListModel(packageName, parameters))
        }

        class Create : BaseCommand(name = "create", actionDescription = "Creates a new device tier config for an app") {
            private val jsonPath: Path by option("--file", "-f", help = "DeviceTierConfig JSON file path")
                .path(mustExist = true, canBeDir = false).required()
            private val allowUnknownDevices: Boolean by option(
                "--allow-unknown-devices",
                help = "Whether the service should accept device IDs that are unknown to Play's device catalog"
            ).flag()

            override fun run(api: PlayStoreApi) = api.deviceTierConfigsCreate(
                DeviceTierConfigsCreateModel(packageName, jsonPath, allowUnknownDevices, parameters)
            )
        }
    }

    object Edits {
        class Create : BaseCommand(name = "create", actionDescription = "Create a new edit") {
            override fun run(api: PlayStoreApi) = api.editCreate(DefaultModel(packageName, parameters))
        }

        class Commit : EditCommand(name = "commit", actionDescription = "Commits an app edit, publishing all its changes") {
            override fun run(api: PlayStoreApi) = api.editCommit(
                EditCommitModel(
                    packageName,
                    editId,
                    changesNotSentForReview,
                    parameters
                )
            )
        }

        class Validate : EditCommand(name = "validate", actionDescription = "Validates an app edit without committing it") {
            override fun run(api: PlayStoreApi) = api.editValidate(EditModel(packageName, editId, parameters))
        }

        class Get : BaseCommand(name = "get", actionDescription = "Gets an app edit") {
            private val editId: String by option("--edit-id", "-id", help = "Edit id").required()

            override fun run(api: PlayStoreApi) = api.editGet(EditRequiredModel(packageName, editId, parameters))
        }

        class Delete : BaseCommand(
            name = "delete",
            actionDescription = "Deletes an app edit. Changes made in the edit are discarded"
        ) {
            private val editId: String by option("--edit-id", "-id", help = "Edit id").required()

            override fun run(api: PlayStoreApi) = api.editDelete(EditRequiredModel(packageName, editId, parameters))
        }
    }

    object ExpansionFiles {
        class Get : EditCommand(
            name = "get",
            actionDescription = "Fetches the Expansion File configuration for the APK specified"
        ) {
            private val versionCode: Int by option(
                "--version-code",
                "-v",
                help = "The version code of the Apk/Bundle whose Expansion File configuration is being read or modified"
            ).int().required()
            private val expansionFileType: String by option("--expansion-file-type", "-t", help = "Type of the expansion file").choice("main", "patch")
                .default("main")

            override fun run(api: PlayStoreApi) = api.expansionFilesGet(
                ExpansionFilesGetModel(
                    packageName,
                    editId,
                    versionCode,
                    expansionFileType,
                    parameters
                )
            )
        }

        class Patch : EditCommand(
            name = "patch",
            actionDescription = "Updates the APK's Expansion File configuration to reference another APK's Expansion Files. To add a new Expansion File use the Upload method"
        ) {
            private val versionCode: Int by option(
                "--version-code",
                "-v",
                help = "The version code of the Apk/Bundle whose Expansion File configuration is being read or modified"
            ).int().required()
            private val expansionFileType: String by option("--expansion-file-type", "-t", help = "Type of the expansion file").choice("main", "patch")
                .default("main")
            private val referencesVersion: Int? by option("--references-version", "-r", help = "Version code of another APK whose expansion file this APK should reference").int()
            private val fileSize: Long? by option("--file-size", "-s", help = "Size of the expansion file in bytes").long()

            override fun run(api: PlayStoreApi) = api.expansionFilesPatch(
                ExpansionFilesPatchModel(
                    packageName,
                    editId,
                    versionCode,
                    expansionFileType,
                    referencesVersion,
                    fileSize,
                    parameters
                )
            )
        }

        class Update : EditCommand(
            name = "update",
            actionDescription = "Updates the APK's Expansion File configuration to reference another APK's Expansion Files. To add a new Expansion File use the Upload method"
        ) {
            private val versionCode: Int by option(
                "--version-code",
                "-v",
                help = "The version code of the Apk/Bundle whose Expansion File configuration is being read or modified"
            ).int().required()
            private val expansionFileType: String by option("--expansion-file-type", "-t", help = "Type of the expansion file").choice("main", "patch")
                .default("main")
            private val referencesVersion: Int by option("--references-version", "-r", help = "Version code of another APK whose expansion file this APK should reference").int().default(0)
            private val fileSize: Long by option("--file-size", "-s", help = "Size of the expansion file in bytes").long().default(0L)

            override fun run(api: PlayStoreApi) = api.expansionFilesUpdate(
                ExpansionFilesUpdateModel(
                    packageName,
                    editId,
                    versionCode,
                    expansionFileType,
                    referencesVersion,
                    fileSize,
                    parameters
                )
            )
        }

        class Upload : EditCommand(
            name = "upload",
            actionDescription = "Uploads and attaches a new Expansion File to the APK specified"
        ) {
            private val versionCode: Int by option(
                "--version-code",
                "-v",
                help = "The version code of the Apk/Bundle whose Expansion File configuration is being read or modified"
            ).int().required()
            private val expansionFileType: String by option("--expansion-file-type", "-t", help = "Type of the expansion file").choice("main", "patch")
                .default("main")
            private val expansionFile: File by option("--expansion-file", "-f", help = "Expansion file patch").file()
                .required()

            override fun run(api: PlayStoreApi) = api.expansionFilesUpload(
                ExpansionFilesUploadModel(
                    packageName,
                    editId,
                    versionCode,
                    expansionFileType,
                    expansionFile,
                    parameters
                )
            )
        }
    }

    object Images {
        class List : EditCommand(
            name = "list",
            actionDescription = "Lists all images for the specified language and image type"
        ) {
            private val imageType: String by option("--image-type", "-t", help = "Type of the image")
                .choice(
                    "featureGraphic",
                    "icon",
                    "phoneScreenshots",
                    "promoGraphic",
                    "sevenInchScreenshots",
                    "tenInchScreenshots",
                    "tvBanner",
                    "tvScreenshots",
                    "wearScreenshots"
                ).required()
            val language: String by option(
                "--language",
                "-l",
                help = "The language code (a BCP-47 language tag) of the localized listing whose images you want to list. For example, to select Latin American Spanish, pass \"es-419\"."
            ).required()


            override fun run(api: PlayStoreApi) =
                api.imagesList(ImagesListModel(packageName, editId, imageType, language, parameters))
        }

        class Delete :
            EditCommand(name = "delete", actionDescription = "Deletes the image (specified by id) from the edit") {
            private val imageType: String by option("--image-type", "-t", help = "Type of the image")
                .choice(
                    "featureGraphic",
                    "icon",
                    "phoneScreenshots",
                    "promoGraphic",
                    "sevenInchScreenshots",
                    "tenInchScreenshots",
                    "tvBanner",
                    "tvScreenshots",
                    "wearScreenshots"
                ).required()
            val language: String by option(
                "--language",
                "-l",
                help = "The language code (a BCP-47 language tag) of the localized listing whose images you want to list. For example, to select Latin American Spanish, pass \"es-419\"."
            ).required()
            private val imageId: String by option("--image-id", "-i", help = "Unique identifier of the image").required()

            override fun run(api: PlayStoreApi) =
                api.imagesDelete(ImagesDeleteModel(packageName, editId, imageType, language, imageId, parameters))
        }

        class DeleteAll : EditCommand(
            name = "delete-all",
            actionDescription = "Deletes all images for the specified language and image type"
        ) {
            private val imageType: String by option("--image-type", "-t", help = "Type of the image")
                .choice(
                    "featureGraphic",
                    "icon",
                    "phoneScreenshots",
                    "promoGraphic",
                    "sevenInchScreenshots",
                    "tenInchScreenshots",
                    "tvBanner",
                    "tvScreenshots",
                    "wearScreenshots"
                ).required()
            val language: String by option(
                "--language",
                "-l",
                help = "The language code (a BCP-47 language tag) of the localized listing whose images you want to list. For example, to select Latin American Spanish, pass \"es-419\"."
            ).required()

            override fun run(api: PlayStoreApi) =
                api.imagesDeleteAll(ImagesDeleteAllModel(packageName, editId, imageType, language, parameters))
        }

        class Upload : EditCommand(
            name = "upload",
            actionDescription = "Uploads a new image and adds it to the list of images for the specified language and image type"
        ) {
            private val image: File by option("--image", "-i", help = "Image file path").file().required()
            private val imageType: String by option("--image-type", "-t", help = "Type of the image")
                .choice(
                    "featureGraphic",
                    "icon",
                    "phoneScreenshots",
                    "promoGraphic",
                    "sevenInchScreenshots",
                    "tenInchScreenshots",
                    "tvBanner",
                    "tvScreenshots",
                    "wearScreenshots"
                ).required()
            val language: String by option(
                "--language",
                "-l",
                help = "The language code (a BCP-47 language tag) of the localized listing whose images you want to list. For example, to select Latin American Spanish, pass \"es-419\"."
            ).required()

            override fun run(api: PlayStoreApi) =
                api.imagesUploadAll(ImagesUploadModel(packageName, editId, imageType, language, image, parameters))
        }
    }

    object Listings {
        class DeleteAll :
            EditCommand(name = "deleteAll", actionDescription = "Deletes all localized listings from an edit") {
            override fun run(api: PlayStoreApi) = api.listingsDeleteAll(EditModel(packageName, editId, parameters))
        }

        class List : EditCommand(
            name = "list",
            actionDescription = "Returns all of the localized store listings attached to this edit"
        ) {
            override fun run(api: PlayStoreApi) = api.listingsList(EditModel(packageName, editId, parameters))
        }

        class Get :
            EditCommand(name = "get", actionDescription = "Fetches information about a localized store listing") {
            val language: String by option(
                "--language",
                "-l",
                help = "The language code (a BCP-47 language tag) of the localized listing to read or modify. For example, to select Latin American Spanish, pass \"es-419\"."
            ).required()

            override fun run(api: PlayStoreApi) =
                api.listingsGet(ListingsGetModel(packageName, editId, language, parameters))
        }

        class Delete : EditCommand(
            name = "delete",
            actionDescription = "Deletes the specified localized store listing from an edit"
        ) {
            val language: String by option(
                "--language",
                "-l",
                help = "The language code (a BCP-47 language tag) of the localized listing to read or modify. For example, to select Latin American Spanish, pass \"es-419\"."
            ).required()

            override fun run(api: PlayStoreApi) =
                api.listingsDelete(ListingsDeleteModel(packageName, editId, language, parameters))
        }

        class Update :
            EditCommand(name = "update", actionDescription = "Creates or updates a localized store listing") {
            val language: String by option(
                "--language",
                "-l",
                help = "The language code (a BCP-47 language tag) of the localized listing to read or modify. For example, to select Latin American Spanish, pass \"es-419\"."
            ).required()
            private val fullDescription: String by option(
                "--full-description",
                "-d",
                help = "Full description of the app; this may be up to 4000 characters in length."
            ).default("").validate { it.length <= 4000 }
            private val shortDescription: String by option(
                "--short-description",
                "-s",
                help = "Short description of the app (previously known as promo text); this may be up to 80 characters in length."
            ).default("").validate { it.length <= 80 }
            private val title: String by option("--title", "-t", help = "App's localized title.").default("")
            private val video: String by option(
                "--video-url",
                "-v",
                help = "URL of a promotional YouTube video for the app."
            ).default("")

            override fun run(api: PlayStoreApi) = api.listingsUpdate(
                ListingsUpdateModel(
                    packageName,
                    editId,
                    language,
                    fullDescription,
                    shortDescription,
                    title,
                    video,
                    parameters
                )
            )
        }

        class Patch : EditCommand(name = "patch", actionDescription = "Creates or updates a localized store listing") {
            val language: String by option(
                "--language",
                "-l",
                help = "The language code (a BCP-47 language tag) of the localized listing to read or modify. For example, to select Latin American Spanish, pass \"es-419\"."
            ).required()
            private val fullDescription: String? by option(
                "--full-description",
                "-d",
                help = "Full description of the app; this may be up to 4000 characters in length."
            ).validate { it.length <= 4000 }
            private val shortDescription: String? by option(
                "--short-description",
                "-s",
                help = "Short description of the app (previously known as promo text); this may be up to 80 characters in length."
            ).validate { it.length <= 80 }
            private val title: String? by option("--title", "-t", help = "App's localized title.")
            private val video: String? by option(
                "--video-url",
                "-v",
                help = "URL of a promotional YouTube video for the app."
            )

            override fun run(api: PlayStoreApi) = api.listingsPatch(
                ListingsPatchModel(
                    packageName,
                    editId,
                    language,
                    fullDescription,
                    shortDescription,
                    title,
                    video,
                    parameters
                )
            )
        }
    }

    object Testers {
        class Get : EditCommand(name = "get", actionDescription = "Gets testers for a track") {
            private val track: String by option("--track", "-t", help = "Track name: internal, alpha, beta, production or a custom closed testing track").required()

            override fun run(api: PlayStoreApi) =
                api.testersGet(TestersGetModel(packageName, editId, track, parameters))
        }

        class Update : EditCommand(name = "update", actionDescription = "Replaces the tester groups of a track. Without -g it clears them") {
            private val track: String by option("--track", "-t", help = "Track name: internal, alpha, beta, production or a custom closed testing track").required()
            private val googleGroups: List<String> by option("--google-group", "-g", help = "Google group email of testers. Repeat for several groups").multiple()

            override fun run(api: PlayStoreApi) =
                api.testersUpdate(TestersUpdateModel(packageName, editId, track, googleGroups, parameters))
        }

        class Patch : EditCommand(name = "patch", actionDescription = "Sets tester groups of a track using patch semantics") {
            private val track: String by option("--track", "-t", help = "Track name: internal, alpha, beta, production or a custom closed testing track").required()
            private val googleGroups: List<String> by option(
                "--google-group",
                "-g",
                help = "Google group to set. Repeat for several groups. Use `testers update` to replace or clear groups"
            ).multiple(required = true)
            @Suppress("unused")
            private val googlePlusCommunities: List<String> by option("--google-plus-communities", hidden = true)
                .multiple()
                .deprecated("WARNING: --google-plus-communities is no longer supported by the Play Developer API and is ignored")

            override fun run(api: PlayStoreApi) = api.testersPatch(
                TestersPatchModel(
                    packageName,
                    editId,
                    track,
                    googleGroups,
                    parameters
                )
            )
        }
    }

    object Tracks {
        class List :
            EditCommand(name = "list", actionDescription = "Lists all the track configurations for this edit") {
            override fun run(api: PlayStoreApi) = api.tracksList(EditModel(packageName, editId, parameters))
        }

        class Get : EditCommand(
            name = "get",
            actionDescription = "Fetches the track configuration for the specified track type. Includes the APK version codes that are in this track"
        ) {
            private val track: String by option("--track", "-t", help = "Track name: internal, alpha, beta, production or a custom closed testing track").required()

            override fun run(api: PlayStoreApi) = api.tracksGet(TracksGetModel(packageName, editId, track, parameters))
        }

        abstract class ReleaseCommand(name: String, actionDescription: String) : EditCommand(name, actionDescription) {
            protected val track: String by option("--track", "-t", help = "Track name: internal, alpha, beta, production or a custom closed testing track").required()
            private val versionCodes: kotlin.collections.List<Long> by option(
                "--version-code",
                "-v",
                help = "The version code of the Apk/Bundle which will be promoted to the track. Repeat to include several version codes in the release"
            ).long().multiple(required = true)
            private val userFraction: Double? by option(
                "--user-fraction",
                "-f",
                help = "Fraction of users who are eligible to receive the release. 0 < fraction < 1. To be set, release status must be \"inProgress\" or \"halted\"."
            ).double()
            private val status: String? by option(
                "--status",
                "-s",
                help = "The status of a release"
            ).choice("statusUnspecified", "draft", "inProgress", "halted", "completed")
            private val releaseName: String? by option(
                "--release-name",
                "-n",
                help = "The release name. Not required to be unique. If not set, the name is generated from the APK's versionName"
            )
            private val releaseNotes: kotlin.collections.List<Pair<String, String>> by option(
                "--release-notes",
                "-r",
                help = "Localized release notes in the form <language>=<text>, e.g. \"en-US=Bug fixes\". Repeat for each language"
            ).convert { value ->
                val separator = value.indexOf('=')
                if (separator <= 0) fail("Expected <language>=<text>, got \"$value\"")
                value.substring(0, separator).trim() to value.substring(separator + 1)
            }.multiple().validate { notes ->
                val duplicates = notes.groupBy { it.first }.filterValues { it.size > 1 }.keys
                require(duplicates.isEmpty()) { "Duplicate language: ${duplicates.joinToString()}" }
            }
            private val inAppUpdatePriority: Int? by option(
                "--in-app-update-priority",
                "-u",
                help = "In-app update priority of the release, between 0 and 5. Cannot be changed once the release is rolled out"
            ).int().restrictTo(0..5)

            protected val release: TrackReleaseModel
                get() = TrackReleaseModel(
                    versionCodes = versionCodes,
                    userFraction = userFraction,
                    status = status,
                    name = releaseName,
                    releaseNotes = releaseNotes.toMap(),
                    inAppUpdatePriority = inAppUpdatePriority
                )
        }

        class Patch : ReleaseCommand(
            name = "patch",
            actionDescription = "Updates the track configuration for the specified track type"
        ) {
            override fun run(api: PlayStoreApi) =
                api.tracksPatch(TracksPatchModel(packageName, editId, track, release, parameters))
        }

        class Update : ReleaseCommand(
            name = "update",
            actionDescription = "Updates the track configuration for the specified track type"
        ) {
            override fun run(api: PlayStoreApi) =
                api.tracksUpdate(TracksUpdateModel(packageName, editId, track, release, parameters))
        }

        class Create : EditCommand(
            name = "create",
            actionDescription = "Creates a new track. Only closed testing tracks can be created"
        ) {
            private val track: String by option("--track", "-t", help = "Name of the new track").required()
            private val type: String by option("--type", help = "Type of the new track")
                .choice("CLOSED_TESTING")
                .default("CLOSED_TESTING")
            private val formFactor: String? by option(
                "--form-factor",
                help = "Form factor of the new track. Defaults to the default track (DEFAULT, WEAR, AUTOMOTIVE, ...)"
            )

            override fun run(api: PlayStoreApi) =
                api.tracksCreate(TracksCreateModel(packageName, editId, track, type, formFactor, parameters))
        }

        class ListReleases : BaseCommand(
            name = "list-releases",
            actionDescription = "Returns the list of all releases for a given track (outside of an edit)"
        ) {
            private val track: String by option("--track", "-t", help = "Track name: internal, alpha, beta, production or a custom closed testing track").required()

            override fun run(api: PlayStoreApi) =
                api.tracksReleasesList(TracksReleasesListModel(packageName, track, parameters))
        }
    }

    object Reviews {
        class List : NonEditCommand(
            name = "list",
            actionDescription = "Returns a list of reviews. Only reviews from last week will be returned"
        ) {
            private val maxResults: Long by option("--max-results", "-m", help = "Maximum number of reviews to return").long().default(100L)
            private val startIndex: Long by option("--start-index", "-s", help = "Index of the first review to return").long().default(0L)
            private val translationLanguage: String? by option("--translation-language", "-l", help = "Language code (BCP-47) the review text should be translated to. If not set, the original language is returned")
            private val token: String? by option("--token", "-t", help = "Pagination token from a previous response")

            override fun run(api: PlayStoreApi) = api.reviewsList(
                ReviewsListModel(
                    packageName,
                    maxResults,
                    startIndex,
                    token?.takeIf { it.isNotEmpty() },
                    translationLanguage?.takeIf { it.isNotEmpty() },
                    parameters
                )
            )
        }

        class Get : NonEditCommand(name = "get", actionDescription = "Returns a single review") {
            private val reviewId: String by option("--review-id", "-r", help = "Unique identifier for a review").required()
            private val translationLanguage: String? by option("--translation-language", "-l", help = "Language code (BCP-47) the review text should be translated to. If not set, the original language is returned")

            override fun run(api: PlayStoreApi) = api.reviewsGet(
                ReviewsGetModel(packageName, reviewId, translationLanguage?.takeIf { it.isNotEmpty() }, parameters)
            )
        }

        class Reply :
            NonEditCommand(name = "reply", actionDescription = "Reply to a single review, or update an existing reply") {
            private val reviewId: String by option("--review-id", "-r", help = "Unique identifier for a review").required()
            private val replyText: String by option("--reply-text", "-a", help = "Text of the reply (max 350 characters)").required()

            override fun run(api: PlayStoreApi) =
                api.reviewsReply(ReviewsReplyModel(packageName, reviewId, replyText, parameters))
        }
    }

    object InternalAppSharingArtifacts {
        class UploadApk :
            BaseCommand(name = "upload-apk", actionDescription = "Uploads an APK to internal app sharing") {
            private val apk: File by option("--apk", "-a", help = "Apk file path").file().required()

            override fun run(api: PlayStoreApi) = api.internalAppSharingArtifactsUploadApk(
                InternalAppSharingArtifactsUploadApkModel(
                    packageName,
                    apk,
                    parameters
                )
            )
        }

        class UploadBundle :
            BaseCommand(name = "upload-bundle", actionDescription = "Uploads an app bundle to internal app sharing") {
            private val bundle: File by option("--bundle", "-b", help = "Bundle file path").file().required()

            override fun run(api: PlayStoreApi) = api.internalAppSharingArtifactsUploadBundle(
                InternalAppSharingArtifactsUploadBundleModel(
                    packageName,
                    bundle,
                    parameters
                )
            )
        }
    }

    object CountryAvailability {
        class Get : EditCommand(
            name = "get",
            actionDescription = "Gets country availability for the specified track"
        ) {
            private val track: String by option("--track", "-t", help = "Track name: internal, alpha, beta, production or a custom closed testing track").required()

            override fun run(api: PlayStoreApi) =
                api.countryAvailabilityGet(CountryAvailabilityGetModel(packageName, editId, track, parameters))
        }
    }

    object DataSafety {
        class Update : BaseCommand(
            name = "update",
            actionDescription = "Writes the Safety Labels declaration of an app"
        ) {
            private val csvPath: Path by option(
                "--file",
                "-f",
                help = "Data safety CSV file path, in the format exported from Play Console"
            ).path(mustExist = true, canBeDir = false).required()

            override fun run(api: PlayStoreApi) = api.dataSafetyUpdate(DataSafetyUpdateModel(packageName, csvPath, parameters))
        }
    }

    object Orders {
        class Refund :
            NonEditCommand(name = "refund", actionDescription = "Refund a user's subscription or in-app purchase order") {
            private val orderId: String by option(
                "--order-id",
                "-o",
                help = "The order ID provided to the user when the subscription or in-app order was purchased"
            ).required()
            private val revoke: Boolean by option(
                "--revoke",
                "-l",
                help = "Whether to revoke the purchased item. If set to true, access to the subscription or in-app item will be terminated immediately. If the item is a recurring subscription, all future payments will also be terminated. Consumed in-app items need to be handled by developer's app. (optional)"
            ).flag()

            override fun run(api: PlayStoreApi) =
                api.ordersRefund(OrdersRefundModel(packageName, orderId, revoke, parameters))
        }

        class Get : BaseCommand(name = "get", actionDescription = "Get order details for a single order") {
            private val orderId: String by option("--order-id", "-o", help = "The order ID").required()

            override fun run(api: PlayStoreApi) = api.ordersGet(OrdersGetModel(packageName, orderId, parameters))
        }

        class BatchGet : BaseCommand(name = "batch-get", actionDescription = "Get order details for a list of orders") {
            private val orderIds: kotlin.collections.List<String> by option(
                "--order-id",
                "-o",
                help = "The order ID. Repeat for each order (max 1000)"
            ).multiple(required = true)

            override fun run(api: PlayStoreApi) =
                api.ordersBatchGet(OrdersBatchGetModel(packageName, orderIds, parameters))
        }

        class ReviewRefund : BaseCommand(
            name = "review-refund",
            actionDescription = "Reviews a pending refund request for a subscription or in-app purchase order"
        ) {
            private val orderId: String by option("--order-id", "-o", help = "The order ID").required()
            private val jsonPath: Path by option("--file", "-f", help = "OrdersReviewRefundRequest JSON file path")
                .path(mustExist = true, canBeDir = false).required()

            override fun run(api: PlayStoreApi) =
                api.ordersReviewRefund(OrdersReviewRefundModel(packageName, orderId, jsonPath, parameters))
        }
    }

    object Inappproducts {

        class Delete : BaseCommand(name = "delete", actionDescription = "Delete an in-app product for an app") {
            private val sku: String by option(
                "--sku",
                "-s",
                help = "Unique identifier for the in-app product"
            ).required()

            override fun run(api: PlayStoreApi) =
                api.inAppProductsDelete(InappproductsDeleteModel(packageName, sku, parameters))
        }

        class Get :
            BaseCommand(name = "get", actionDescription = "Returns information about the in-app product specified") {
            private val sku: String by option(
                "--sku",
                "-s",
                help = "Unique identifier for the in-app product"
            ).required()

            override fun run(api: PlayStoreApi) =
                api.inAppProductsGet(InappproductsGetModel(packageName, sku, parameters))
        }

        class Insert : BaseCommand(name = "insert", actionDescription = "Creates a new in-app product for an app") {
            private val jsonPath: Path by option("--file", "-f", help = "Json file path").path(
                mustExist = true,
                canBeDir = false
            ).required()
            private val autoConvertMissingPrices: Boolean by option(
                "--auto-convert-missing-prices", "-a", help = """
                        If true the prices for all regions targeted by the parent app that don't have a price specified for 
                        this in-app product will be auto converted to the target currency based on the default price. 
                        Defaults to false. (optional)
                        """.trimIndent()
            ).flag()

            override fun run(api: PlayStoreApi) = api.inAppProductsInsert(
                InappproductsInsertModel(
                    packageName,
                    jsonPath,
                    autoConvertMissingPrices,
                    parameters
                )
            )
        }

        class List : BaseCommand(
            name = "list",
            actionDescription = "List all the in-app products for an Android app, both subscriptions and managed in-app products"
        ) {
            override fun run(api: PlayStoreApi) = api.inAppProductsList(DefaultModel(packageName, parameters))
        }

        class Patch : BaseCommand(
            name = "patch",
            actionDescription = "Updates the details of an in-app product. This method supports patch semantics"
        ) {
            private val sku: String by option(
                "--sku",
                "-s",
                help = "Unique identifier for the in-app product"
            ).required()
            private val jsonPath: Path by option("--file", "-f", help = "Json file path").path(
                mustExist = true,
                canBeDir = false
            ).required()
            private val autoConvertMissingPrices: Boolean by option(
                "--auto-convert-missing-prices", "-a", help = """
                        If true the prices for all regions targeted by the parent app that don't have a price specified for 
                        this in-app product will be auto converted to the target currency based on the default price. 
                        Defaults to false. (optional)
                        """.trimIndent()
            ).flag()

            override fun run(api: PlayStoreApi) = api.inAppProductsPatch(
                InappproductsPatchModel(
                    packageName,
                    sku,
                    jsonPath,
                    autoConvertMissingPrices,
                    parameters
                )
            )
        }

        class Update : BaseCommand(name = "update", actionDescription = "Updates the details of an in-app product") {
            private val sku: String by option(
                "--sku",
                "-s",
                help = "Unique identifier for the in-app product"
            ).required()
            private val jsonPath: Path by option("--file", "-f", help = "Json file path").path(
                mustExist = true,
                canBeDir = false
            ).required()
            private val autoConvertMissingPrices: Boolean by option(
                "--auto-convert-missing-prices", "-a", help = """
                        If true the prices for all regions targeted by the parent app that don't have a price specified for 
                        this in-app product will be auto converted to the target currency based on the default price. 
                        Defaults to false. (optional)
                        """.trimIndent()
            ).flag()

            override fun run(api: PlayStoreApi) = api.inAppProductsUpdate(
                InappproductsUpdateModel(
                    packageName,
                    sku,
                    jsonPath,
                    autoConvertMissingPrices,
                    parameters
                )
            )
        }

        class BatchGet : BaseCommand(name = "batch-get", actionDescription = "Reads multiple in-app products") {
            private val skus: kotlin.collections.List<String> by option(
                "--sku",
                "-s",
                help = "Unique identifier for the in-app product. Repeat for each product (max 100)"
            ).multiple(required = true)

            override fun run(api: PlayStoreApi) =
                api.inAppProductsBatchGet(InappproductsBatchGetModel(packageName, skus, parameters))
        }

        class BatchUpdate : BaseCommand(
            name = "batch-update",
            actionDescription = "Updates or inserts one or more in-app products"
        ) {
            private val jsonPath: Path by option("--file", "-f", help = "InappproductsBatchUpdateRequest JSON file path")
                .path(mustExist = true, canBeDir = false).required()

            override fun run(api: PlayStoreApi) =
                api.inAppProductsBatchUpdate(InappproductsBatchUpdateModel(packageName, jsonPath, parameters))
        }

        class BatchDelete : BaseCommand(name = "batch-delete", actionDescription = "Deletes in-app products") {
            private val skus: kotlin.collections.List<String> by option(
                "--sku",
                "-s",
                help = "Unique identifier for the in-app product. Repeat for each product (max 100)"
            ).multiple(required = true)
            private val latencyTolerance: String? by option(
                "--latency-tolerance",
                help = "How quickly the deletion should be propagated to Play"
            ).choice(
                "PRODUCT_UPDATE_LATENCY_TOLERANCE_LATENCY_SENSITIVE",
                "PRODUCT_UPDATE_LATENCY_TOLERANCE_LATENCY_TOLERANT"
            )

            override fun run(api: PlayStoreApi) = api.inAppProductsBatchDelete(
                InappproductsBatchDeleteModel(packageName, skus, latencyTolerance, parameters)
            )
        }
    }
}
