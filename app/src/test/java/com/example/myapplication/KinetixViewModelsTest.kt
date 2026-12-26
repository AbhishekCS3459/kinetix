package com.example.myapplication

import com.example.myapplication.core.data.FakeDemoScenarioController
import com.example.myapplication.core.data.FakeDietRepository
import com.example.myapplication.core.data.FakeHomeRepository
import com.example.myapplication.core.data.FakeMemberRepository
import com.example.myapplication.core.data.FakeProgressRepository
import com.example.myapplication.core.data.FakeWorkoutRepository
import com.example.myapplication.core.model.DemoScenario
import com.example.myapplication.core.model.MealSlot
import com.example.myapplication.feature.diet.DietViewModel
import com.example.myapplication.feature.home.HomeViewModel
import com.example.myapplication.feature.onboarding.OnboardingStep
import com.example.myapplication.feature.onboarding.OnboardingViewModel
import com.example.myapplication.feature.profile.ProfileViewModel
import com.example.myapplication.feature.progress.ProgressViewModel
import com.example.myapplication.feature.workout.WorkoutViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KinetixViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onboarding_validatesJoinCodeAndAdvancesSteps() = runTest {
        val scenario = FakeDemoScenarioController()
        val memberRepo = FakeMemberRepository(scenario)
        val vm = OnboardingViewModel(memberRepo, androidx.lifecycle.SavedStateHandle())
        advanceUntilIdle()

        assertEquals(OnboardingStep.WELCOME, vm.uiState.value.step)
        vm.goToNextStep()
        assertEquals(OnboardingStep.JOIN, vm.uiState.value.step)

        vm.updateJoinCode("AB")
        assertEquals(false, vm.uiState.value.isCurrentStepValid)
        vm.goToNextStep()
        assertEquals(OnboardingStep.JOIN, vm.uiState.value.step)

        vm.updateJoinCode("KX-IND-2026")
        assertEquals(true, vm.uiState.value.isCurrentStepValid)
        vm.goToNextStep()
        assertEquals(OnboardingStep.CONFIRM_GYM, vm.uiState.value.step)
    }

    @Test
    fun home_handlesNoWorkoutAndNoTrainerScenarios() = runTest {
        val scenario = FakeDemoScenarioController()
        val vm = HomeViewModel(
            memberRepository = FakeMemberRepository(scenario),
            workoutRepository = FakeWorkoutRepository(scenario),
            dietRepository = FakeDietRepository(scenario),
            progressRepository = FakeProgressRepository(scenario),
            homeRepository = FakeHomeRepository(),
            scenarioController = scenario,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect()
        }
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.todaysWorkout)
        assertNotNull(vm.uiState.value.latestTrainerNote)

        scenario.setScenario(DemoScenario.NO_WORKOUT)
        advanceUntilIdle()
        assertNull(vm.uiState.value.todaysWorkout)

        scenario.setScenario(DemoScenario.NO_TRAINER)
        advanceUntilIdle()
        assertNull(vm.uiState.value.latestTrainerNote)
    }

    @Test
    fun workout_toggleSetStartsRestTimerAndFinishRecordsHistory() = runTest {
        val scenario = FakeDemoScenarioController()
        val workoutRepo = FakeWorkoutRepository(scenario)
        val vm = WorkoutViewModel(workoutRepo, scenario)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect()
        }
        advanceUntilIdle()

        val initialHistorySize = vm.uiState.value.history.size
        val workoutId = vm.uiState.value.plans.first().id
        val exerciseId = vm.uiState.value.plans.first().exercises.first().id

        vm.startSession(workoutId)
        vm.toggleSetCompleted(exerciseId, 0)
        assertEquals(1, vm.activeSession.value.completedSets)
        assertTrue(vm.activeSession.value.restSecondsRemaining > 0)

        vm.skipRest()
        assertEquals(0, vm.activeSession.value.restSecondsRemaining)

        val summary = vm.finishSession()
        advanceUntilIdle()
        assertNotNull(summary)
        assertEquals(initialHistorySize + 1, vm.uiState.value.history.size)
    }

    @Test
    fun diet_addCustomMealAndWaterAdjustmentUpdateSnapshot() = runTest {
        val scenario = FakeDemoScenarioController()
        val dietRepo = FakeDietRepository(scenario)
        val vm = DietViewModel(dietRepo, scenario)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect()
        }
        advanceUntilIdle()

        val beforeWater = vm.uiState.value.snapshot!!.waterLoggedGlasses
        vm.adjustWater(1)
        advanceUntilIdle()
        assertEquals(beforeWater + 1, vm.uiState.value.snapshot!!.waterLoggedGlasses)

        val beforeCount = vm.uiState.value.snapshot!!.meals.size
        vm.updateLogSlot(MealSlot.SNACK)
        vm.updateLogTitle("Protein Shake")
        vm.updateLogKcal("220")
        vm.updateLogProtein("30")
        vm.submitCustomMeal()
        advanceUntilIdle()

        assertTrue(vm.logForm.value.saved)
        assertEquals(beforeCount + 1, vm.uiState.value.snapshot!!.meals.size)
    }

    @Test
    fun progress_grantPhotoConsentAndLogWeightWork() = runTest {
        val scenario = FakeDemoScenarioController()
        val vm = ProgressViewModel(
            progressRepository = FakeProgressRepository(scenario),
            memberRepository = FakeMemberRepository(scenario),
            scenarioController = scenario,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect()
        }
        advanceUntilIdle()

        assertEquals(false, vm.uiState.value.privacy.allowPhotoConsent)
        vm.grantPhotoConsent()
        advanceUntilIdle()
        assertEquals(true, vm.uiState.value.privacy.allowPhotoConsent)

        vm.logWeight(73.8f)
        advanceUntilIdle()
        assertEquals(73.8f, vm.uiState.value.snapshot!!.currentWeightKg, 0.01f)
    }

    @Test
    fun profile_switchScenarioUpdatesErrorAndRetryRecovers() = runTest {
        val scenario = FakeDemoScenarioController()
        val vm = ProfileViewModel(FakeMemberRepository(scenario), scenario)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect()
        }
        advanceUntilIdle()

        vm.setScenario(DemoScenario.ERROR)
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.errorMessage)

        vm.retry()
        advanceUntilIdle()
        assertNull(vm.uiState.value.errorMessage)
        assertNotNull(vm.uiState.value.member)
    }
}
