package com.monolith.tv

import com.monolith.tv.data.CardStyle
import com.monolith.tv.data.GridMode
import com.monolith.tv.data.InputRepository
import com.monolith.tv.data.LauncherApp
import com.monolith.tv.data.LauncherRepository
import com.monolith.tv.data.LauncherSettings
import com.monolith.tv.data.SettingsRepository
import com.monolith.tv.data.SourceState
import com.monolith.tv.data.TvSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LauncherViewModelTest {
    private class FakeSettings : SettingsRepository {
        override val settings = MutableStateFlow(LauncherSettings())
        override suspend fun update(change: (LauncherSettings) -> LauncherSettings) = settings.update(change)
    }

    private class FakeLauncher : LauncherRepository {
        override suspend fun apps() = listOf("a", "b").map { LauncherApp(it, it, it, null, 0) }
        override fun launch(app: LauncherApp) = true
    }

    private class FakeInputs : InputRepository {
        override suspend fun sources() = listOf(TvSource("hdmi", "HDMI 1", true, SourceState.CONNECTED))
        override fun open(source: TvSource) = true
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `refresh and settings changes reach the ui state`() = runTest {
        val viewModel = LauncherViewModel(FakeLauncher(), FakeSettings(), FakeInputs())
        assertTrue(viewModel.uiState.value.loading)

        viewModel.refresh()
        viewModel.toggleApp("a")
        viewModel.setGridMode(GridMode.COMPACT)
        viewModel.setCardStyle(CardStyle.BANNER)
        viewModel.openSettings()

        val state = viewModel.uiState.value
        assertEquals(listOf("b"), state.apps.map { it.packageName })
        assertEquals(GridMode.COMPACT, state.settings.gridMode)
        assertEquals(CardStyle.BANNER, state.settings.cardStyle)
        assertTrue(state.panelOpen)
    }

    @Test
    fun `moving an app reorders the grid and inputs open in their panel`() = runTest {
        val viewModel = LauncherViewModel(FakeLauncher(), FakeSettings(), FakeInputs())
        viewModel.refresh()

        viewModel.startMove("a")
        viewModel.move(1)
        assertEquals(listOf("b", "a"), viewModel.uiState.value.apps.map { it.packageName })

        viewModel.openInputs()
        assertEquals(Panel.INPUTS, viewModel.uiState.value.panel)
        assertEquals(null, viewModel.uiState.value.moving)
        assertEquals(listOf("HDMI 1"), viewModel.uiState.value.sources.map { it.label })
    }
}
