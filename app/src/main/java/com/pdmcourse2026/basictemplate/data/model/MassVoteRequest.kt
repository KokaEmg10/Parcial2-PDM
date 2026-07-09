package com.pdmcourse2026.basictemplate.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MassVoteRequest(
    val votes: List<VoteItem>
)

@Serializable
data class VoteItem(
    val questionId: Int,
    val optionId: Int
)
