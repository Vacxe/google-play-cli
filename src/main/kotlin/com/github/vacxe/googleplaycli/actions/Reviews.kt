package com.github.vacxe.googleplaycli.actions

import com.github.vacxe.googleplaycli.actions.model.ReviewsGetModel
import com.github.vacxe.googleplaycli.actions.model.ReviewsListModel
import com.github.vacxe.googleplaycli.actions.model.ReviewsReplyModel
import com.google.api.services.androidpublisher.model.Review
import com.google.api.services.androidpublisher.model.ReviewsListResponse
import com.google.api.services.androidpublisher.model.ReviewsReplyRequest
import com.google.api.services.androidpublisher.model.ReviewsReplyResponse

interface Reviews : BaseAction {
    fun reviewsList(model: ReviewsListModel): ReviewsListResponse =
        androidPublisher.reviews()
            .list(model.packageName)
            .apply {
                maxResults = model.maxResults
                startIndex = model.startIndex
                model.token?.let { token = it }
                model.translationLanguage?.let { translationLanguage = it }
            }
            .withParameters(model)
            .execute()

    fun reviewsGet(model: ReviewsGetModel): Review =
        androidPublisher.reviews()
            .get(model.packageName, model.reviewId)
            .apply { model.translationLanguage?.let { translationLanguage = it } }
            .withParameters(model)
            .execute()

    fun reviewsReply(model: ReviewsReplyModel): ReviewsReplyResponse =
        androidPublisher.reviews()
            .reply(model.packageName, model.reviewId, ReviewsReplyRequest().setReplyText(model.replyText))
            .withParameters(model)
            .execute()
}
