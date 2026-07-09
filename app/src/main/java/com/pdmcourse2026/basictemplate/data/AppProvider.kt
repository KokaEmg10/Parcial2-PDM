package com.pdmcourse2026.basictemplate.data

import android.content.Context
import com.pdmcourse2026.basictemplate.data.database.AppDatabase
import com.pdmcourse2026.basictemplate.data.repository.MassVoteRepository
import com.pdmcourse2026.basictemplate.data.repository.MassVoteRepositoryImpl
import com.pdmcourse2026.basictemplate.data.repository.OptionRepository
import com.pdmcourse2026.basictemplate.data.repository.OptionRepositoryImpl
import com.pdmcourse2026.basictemplate.data.repository.QuestionRepository
import com.pdmcourse2026.basictemplate.data.repository.QuestionRepositoryImpl

class AppProvider(context: Context) {

    private val appDatabase = AppDatabase.getDatabase(context)

    private val questionDao = appDatabase.questionDao()
    private val optionDao = appDatabase.optionDao()

    private val questionRepository: QuestionRepository by lazy {
        QuestionRepositoryImpl(questionDao)
    }
    private val optionRepository: OptionRepository by lazy {
        OptionRepositoryImpl(optionDao)
    }
    private val massVoteRepository: MassVoteRepository by lazy {
        MassVoteRepositoryImpl(questionDao, optionDao)
    }

    fun provideQuestionRepository(): QuestionRepository {
        return questionRepository
    }

    fun provideOptionRepository(): OptionRepository {
        return optionRepository
    }

    fun provideMassVoteRepository(): MassVoteRepository {
        return massVoteRepository
    }
}
