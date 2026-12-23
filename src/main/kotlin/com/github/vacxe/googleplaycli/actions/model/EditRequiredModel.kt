package com.github.vacxe.googleplaycli.actions.model

class EditRequiredModel(
    val packageName: String,
    val editId: String,
    requestParameters: String?
) : RequestModel(requestParameters)
