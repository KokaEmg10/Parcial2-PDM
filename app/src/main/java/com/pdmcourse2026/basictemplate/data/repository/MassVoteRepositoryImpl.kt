package com.pdmcourse2026.basictemplate.data.repository

import com.pdmcourse2026.basictemplate.data.api.KtorClient
import com.pdmcourse2026.basictemplate.data.database.dao.OptionDao
import com.pdmcourse2026.basictemplate.data.database.dao.QuestionDao
import com.pdmcourse2026.basictemplate.data.database.entities.OptionEntity
import com.pdmcourse2026.basictemplate.data.database.entities.QuestionEntity
import com.pdmcourse2026.basictemplate.data.database.entities.toModel
import com.pdmcourse2026.basictemplate.data.model.MassVoteRequest
import com.pdmcourse2026.basictemplate.data.model.Question
import com.pdmcourse2026.basictemplate.data.model.VoteItem
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable
data class QuestionDto(
    val id: Int,
    val text: String,
    val options: List<OptionDto>
)

@Serializable
data class OptionDto(
    val id: Int,
    val value: String,
    val votes: Int
)

@Serializable
data class MassVoteResponse(
    val updated: List<UpdatedOptionDto>
)

@Serializable
data class UpdatedOptionDto(
    val id: Int,
    val questionId: Int,
    val votes: Int
)

class MassVoteRepositoryImpl(
    private val questionDao: QuestionDao,
    private val optionDao: OptionDao
) : MassVoteRepository {

    override fun getCuestionario(): Flow<List<Question>> {
        return questionDao.getQuestionsWithOptions().map { list ->
            list.map { it.toModel() }
        }
    }

    override suspend fun syncCuestionario() {
        try {
            val response: List<QuestionDto> = KtorClient.httpClient.get("parcialtres/questions").body()
            
            for (qDto in response) {
                questionDao.insertQuestion(QuestionEntity(id = qDto.id, title = qDto.text))
                for (oDto in qDto.options) {
                    optionDao.insertOption(
                        OptionEntity(
                            id = oDto.id,
                            name = oDto.value,
                            imageUrl = "",
                            questionId = qDto.id,
                            votes = oDto.votes
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun sendVotes(votes: List<VoteItem>): kotlin.Result<Unit> {
        return try {
            val response = KtorClient.httpClient.post("parcialtres/votes") {
                contentType(ContentType.Application.Json)
                setBody(MassVoteRequest(votes))
            }
            if (response.status == HttpStatusCode.OK) {
                val updateData: MassVoteResponse = response.body()
                for (uDto in updateData.updated) {
                    optionDao.updateVotes(uDto.id, uDto.votes)
                }
                kotlin.Result.success(Unit)
            }
else {
                kotlin.Result.failure(Exception("Error al votar: ${response.status}"))
            }
        } catch (e: Exception) {
            kotlin.Result.failure(e)
        }
    }
}
