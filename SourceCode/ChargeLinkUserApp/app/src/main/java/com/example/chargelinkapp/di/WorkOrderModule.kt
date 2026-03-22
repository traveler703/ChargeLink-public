package com.example.chargelinkapp.di

import com.example.chargelinkapp.domain.workorder.StationDeviceResolver
import com.example.chargelinkapp.domain.workorder.StubStationDeviceResolver
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkOrderModule {

    @Binds
    abstract fun bindStationDeviceResolver(
        impl: StubStationDeviceResolver
    ): StationDeviceResolver
}

