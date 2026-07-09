package com.pdmcourse2026.basictemplate.data.repository

import com.pdmcourse2026.basictemplate.data.model.Question
import com.pdmcourse2026.basictemplate.data.model.VoteItem
import kotlinx.coroutines.flow.Flow

interface MassVoteRepository {
    fun getCuestionario(): Flow<List<Question>>
    suspend fun syncCuestionario()
    suspend fun sendVotes(votes: List<VoteItem>): Result<Unit>
}
