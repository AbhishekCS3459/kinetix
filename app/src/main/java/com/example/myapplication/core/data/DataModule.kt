package com.example.myapplication.core.data

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindDemoScenarioController(
        impl: FakeDemoScenarioController,
    ): DemoScenarioController

    @Binds
    @Singleton
    abstract fun bindMemberRepository(
        impl: FakeMemberRepository,
    ): MemberRepository

    @Binds
    @Singleton
    abstract fun bindWorkoutRepository(
        impl: FakeWorkoutRepository,
    ): WorkoutRepository

    @Binds
    @Singleton
    abstract fun bindDietRepository(
        impl: FakeDietRepository,
    ): DietRepository

    @Binds
    @Singleton
    abstract fun bindProgressRepository(
        impl: FakeProgressRepository,
    ): ProgressRepository

    @Binds
    @Singleton
    abstract fun bindHomeRepository(
        impl: FakeHomeRepository,
    ): HomeRepository
}
