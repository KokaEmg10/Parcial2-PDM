package com.pdmcourse2026.basictemplate.data.domain.repository

import com.pdmcourse2026.basictemplate.data.model.Option

interface RankRepository {
    suspend fun getPlaces(): Result<List<Option>>
    suspend fun castVote(placeId: Int): Result<Boolean>
}