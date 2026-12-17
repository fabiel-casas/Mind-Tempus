package virtus.synergy.core.mvi

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MviViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private data class CounterState(val count: Int = 0) : MviState

    private sealed interface CounterIntent : MviIntent {
        data object Increment : CounterIntent
        data object TriggerDone : CounterIntent
    }

    private sealed interface CounterEffect : MviEffect {
        data class Completed(val finalCount: Int) : CounterEffect
    }

    private class CounterViewModel : MviViewModel<CounterState, CounterIntent, CounterEffect>(
        initialState = CounterState()
    ) {
        override fun onIntent(intent: CounterIntent) {
            when (intent) {
                CounterIntent.Increment -> updateState { copy(count = count + 1) }
                CounterIntent.TriggerDone -> emitEffect(CounterEffect.Completed(currentState.count))
            }
        }
    }

    @Test
    fun updateStateReducesImmutableStateSynchronously() {
        val viewModel = CounterViewModel()

        viewModel.onIntent(CounterIntent.Increment)
        viewModel.onIntent(CounterIntent.Increment)

        assertEquals(2, viewModel.state.value.count)
    }

    @Test
    fun emitEffectDeliversOneShotEventToCollector() = runTest {
        val viewModel = CounterViewModel()
        viewModel.onIntent(CounterIntent.Increment)
        viewModel.onIntent(CounterIntent.TriggerDone)
        advanceUntilIdle()

        val effect = viewModel.effects.first()
        assertEquals(CounterEffect.Completed(1), effect)
    }
}
