package com.github.vacxe.googleplaycli.actions.model

import java.nio.file.Path

class DeviceTierConfigsCreateModel(
    val packageName: String,
    val jsonPath: Path,
    val allowUnknownDevices: Boolean,
    requestParameters: String?
) : RequestModel(requestParameters)
