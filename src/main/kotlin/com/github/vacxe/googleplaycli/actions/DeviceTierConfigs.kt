package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.*
import com.google.api.services.androidpublisher.model.DeviceTierConfig
import com.google.api.services.androidpublisher.model.ListDeviceTierConfigsResponse
import java.nio.file.Files

interface DeviceTierConfigs : BaseAction {
    fun deviceTierConfigsList(model: DeviceTierConfigsListModel): ListDeviceTierConfigsResponse =
        androidPublisher.applications().deviceTierConfigs().list(model.packageName).withParameters(model).execute()

    fun deviceTierConfigsGet(model: DeviceTierConfigsGetModel): DeviceTierConfig =
        androidPublisher.applications()
            .deviceTierConfigs()
            .get(model.packageName, model.deviceTierConfigId)
            .withParameters(model)
            .execute()

    fun deviceTierConfigsCreate(model: DeviceTierConfigsCreateModel): DeviceTierConfig {
        val config = Files.newInputStream(model.jsonPath).use {
            androidPublisher.jsonFactory.fromInputStream(it, DeviceTierConfig::class.java)
        }
        return androidPublisher.applications()
            .deviceTierConfigs()
            .create(model.packageName, config)
            .apply { if (model.allowUnknownDevices) allowUnknownDevices = true }
            .withParameters(model)
            .execute()
    }
}
