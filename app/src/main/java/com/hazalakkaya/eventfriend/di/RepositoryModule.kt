package com.hazalakkaya.eventfriend.di

import com.hazalakkaya.eventfriend.core.util.TokenManager
import com.hazalakkaya.eventfriend.data.remote.api.ApiService
import com.hazalakkaya.eventfriend.data.repository.AuthRepositoryImpl
import com.hazalakkaya.eventfriend.data.repository.EventRepositoryImpl
import com.hazalakkaya.eventfriend.data.repository.UserRepositoryImpl
import com.hazalakkaya.eventfriend.domain.repository.AuthRepository
import com.hazalakkaya.eventfriend.domain.repository.EventRepository
import com.hazalakkaya.eventfriend.domain.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        api: ApiService,
        tokenManager: TokenManager
    ): AuthRepository = AuthRepositoryImpl(api, tokenManager)

    @Provides
    @Singleton
    fun provideUserRepository(
        api: ApiService
    ): UserRepository = UserRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideEventRepository(api: ApiService): EventRepository = EventRepositoryImpl(api)
}