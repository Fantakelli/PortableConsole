package com.portableconsole.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.portableconsole.AppContainer
import com.portableconsole.presentation.home.HomeScreen
import com.portableconsole.presentation.home.HomeViewModel
import com.portableconsole.presentation.emulator.AddEmulatorProfileScreen
import com.portableconsole.presentation.emulator.EmulatorsScreen
import com.portableconsole.presentation.emulator.EmulatorsViewModel
import com.portableconsole.presentation.library.AddGameScreen
import com.portableconsole.presentation.library.LibraryScreen
import com.portableconsole.presentation.library.LibraryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val ADD_GAME = "add_game"
    const val EMULATORS = "emulators"
    const val ADD_EMULATOR_PROFILE = "add_emulator_profile"
    const val GAME = "game/{id}"
    const val SETTINGS = "settings"
    fun game(id: Long) = "game/$id"
}

@Composable
fun AppNavigation(container: AppContainer) {
    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        enterTransition = { slideInHorizontally { it / 6 } + fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 6 } + fadeOut() },
    ) {
        composable(Routes.HOME) {
            val vm: HomeViewModel = viewModel(factory = HomeViewModel.factory(container.gameRepository))
            HomeScreen(
                viewModel = vm,
                onOpenGame = { nav.navigate(Routes.game(it)) },
                onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                onOpenLibrary = { nav.navigate(Routes.LIBRARY) },
                onOpenEmulators = { nav.navigate(Routes.EMULATORS) },
            )
        }
        composable(Routes.LIBRARY) {
            val vm: LibraryViewModel = viewModel(factory = LibraryViewModel.factory(container.gameRepository))
            LibraryScreen(
                viewModel = vm,
                onBack = { nav.popBackStack() },
                onOpenGame = { nav.navigate(Routes.game(it)) },
                onAddGame = { nav.navigate(Routes.ADD_GAME) },
            )
        }
        composable(Routes.ADD_GAME) {
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            AddGameScreen(
                onBack = { nav.popBackStack() },
                onSave = { title, platform, developer, description ->
                    scope.launch {
                        container.gameRepository.addManualGame(title.trim(), platform, developer, description)
                        nav.popBackStack()
                    }
                },
            )
        }
        composable(Routes.EMULATORS) {
            val vm: EmulatorsViewModel = viewModel(factory = EmulatorsViewModel.factory(container.emulatorRepository))
            EmulatorsScreen(
                viewModel = vm,
                onBack = { nav.popBackStack() },
                onAddProfile = { nav.navigate(Routes.ADD_EMULATOR_PROFILE) },
            )
        }
        composable(Routes.ADD_EMULATOR_PROFILE) {
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            AddEmulatorProfileScreen(
                onBack = { nav.popBackStack() },
                onSave = { displayName, packageId, platforms, launchMethod ->
                    scope.launch {
                        container.emulatorRepository.addProfile(displayName.trim(), packageId.trim(), platforms, launchMethod)
                        nav.popBackStack()
                    }
                },
            )
        }
        composable(Routes.GAME, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
            Placeholder("Game Details — stage 6", onBack = { nav.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            Placeholder("Settings — later stages", onBack = { nav.popBackStack() })
        }
    }
}

@Composable
private fun Placeholder(text: String, onBack: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text)
            Button(onClick = onBack) { Text("Back") }
        }
    }
}
