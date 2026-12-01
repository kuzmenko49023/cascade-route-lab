package com.Luzrifi2.Pevnod.presentation.app

import androidx.lifecycle.ViewModel
import com.Luzrifi2.Pevnod.core.navigation.Screen
import com.Luzrifi2.Pevnod.domain.model.RunResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    private val backStack = ArrayList<Screen>()
    private var routeToken = 0

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
        syncBack()
    }

    fun navigate(target: Screen) {
        backStack.add(_screen.value)
        _screen.value = target
        syncBack()
    }

    fun back() {
        if (backStack.isEmpty()) {
            return
        }
        _screen.value = backStack.removeAt(backStack.lastIndex)
        syncBack()
    }

    fun openRoute(levelIndex: Int, daily: Boolean) {
        routeToken += 1
        navigate(Screen.Game(levelIndex, daily, routeToken))
    }

    fun replayRoute(levelIndex: Int, daily: Boolean) {
        routeToken += 1
        _screen.value = Screen.Game(levelIndex, daily, routeToken)
        syncBack()
    }

    fun showResult(result: RunResult) {
        _screen.value = Screen.GameOver(result)
        syncBack()
    }

    private fun syncBack() {
        _canGoBack.value = backStack.isNotEmpty()
    }
}
