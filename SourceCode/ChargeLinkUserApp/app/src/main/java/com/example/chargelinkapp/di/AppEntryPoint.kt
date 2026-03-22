package com.example.chargelinkapp.di

import com.example.chargelinkapp.data.local.UserSessionManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppEntryPoint {
    fun userSessionManager(): UserSessionManager
}

