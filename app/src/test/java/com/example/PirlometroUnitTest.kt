package com.example

import com.example.pirlometro.PirlometroVerdicts
import com.example.pirlometro.PirlometroViewModel
import com.example.pirlometro.ScanPhase
import com.example.pirlometro.SeverityLevel
import com.example.pirlometro.valueToDialAngle
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PirlometroUnitTest {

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
  fun dialAngle_maps_1_to_200_and_100_to_340() {
    assertEquals(200f, valueToDialAngle(1f), 0.01f)
    assertEquals(270f, valueToDialAngle(50.5f), 0.01f)
    assertEquals(340f, valueToDialAngle(100f), 0.01f)
  }

  @Test
  fun verdicts_cover_every_score_1_to_100() {
    for (score in 1..100) {
      val verdict = PirlometroVerdicts.forScore(score, Random(42))
      assertTrue(verdict.title.isNotBlank())
      assertTrue(verdict.phrase.isNotBlank())
      when (score) {
        in 1..30 -> assertEquals(SeverityLevel.LOW, verdict.severity)
        in 31..60 -> assertEquals(SeverityLevel.MEDIUM, verdict.severity)
        else -> assertEquals(SeverityLevel.HIGH, verdict.severity)
      }
    }
  }

  @Test
  fun startScan_oscillates_then_settles_on_result() = runTest {
    val viewModel = PirlometroViewModel()
    viewModel.updateSubjectName("Marco")
    viewModel.startScan(Random(12345))

    advanceUntilIdle()

    val finalState = viewModel.uiState.value
    assertTrue(finalState.phase is ScanPhase.Result)
    val result = finalState.phase as ScanPhase.Result
    assertTrue(result.score in 1..100)
    assertEquals("Marco", result.measuredSubject)
    assertEquals(result.score.toFloat(), finalState.needleValue, 0.01f)
  }
}
