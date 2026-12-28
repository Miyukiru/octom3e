package io.github.miyukiru.octom3e.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.miyukiru.octom3e.data.MainViewModel
import io.github.miyukiru.octom3e.theme.M3ETheme
import io.github.miyukiru.octom3e.ui.components.M3EFab
import io.github.miyukiru.octom3e.ui.components.M3EIcon
import io.github.miyukiru.octom3e.ui.components.M3EIconGlyph
import io.github.miyukiru.octom3e.ui.components.M3EIconSize
import io.github.miyukiru.octom3e.ui.components.M3ENavigationBar
import io.github.miyukiru.octom3e.ui.components.M3ESnackbar

private data class Tab(val route: String, val label: String, val glyph: M3EIconGlyph)

private val TABS = listOf(
    Tab("home", "我的", M3EIconGlyph.HOME),
    Tab("search", "搜索", M3EIconGlyph.SEARCH),
    Tab("settings", "设置", M3EIconGlyph.SETTINGS)
)

@Composable
fun OctoM3EApp(vm: MainViewModel) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    // §5.1：主题只在此层注入；切换主题时仅 ThemeProvider 层重组（§5.2）
    M3ETheme(theme = state.theme) {
        if (state.token == null) {
            LoginScreen(vm = vm, error = state.error)
            return@M3ETheme
        }

        LaunchedEffect(state.error) {
            state.error?.let {
                snackbar.showSnackbar(it)
                vm.clearError()
            }
        }

        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val current = entry?.destination
        val showBar = current?.route != "repo"

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            snackbarHost = {
                SnackbarHost(snackbar) { data -> M3ESnackbar(data.visuals.message) }
            },
            floatingActionButton = {
                if (current?.route == "home") M3EFab(onClick = vm::refresh, glyph = M3EIconGlyph.REFRESH)
            },
            bottomBar = {
                if (showBar) {
                    // §3.2：NavigationBar 顶角 large、底角 0dp（tray aesthetic）
                    M3ENavigationBar {
                        TABS.forEach { tab ->
                            val selected = current?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    nav.navigate(tab.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    // §6.1：选中态 weight 700 / FILL 1，由 spring 动画过渡
                                    M3EIcon(
                                        tab.glyph,
                                        size = M3EIconSize.NAV,
                                        active = selected,
                                        tint = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                colors = NavigationBarItemDefaults.colors()
                            )
                        }
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = "home",
                modifier = Modifier.padding(padding)
            ) {
                composable("home") {
                    HomeScreen(state = state, vm = vm) { repo ->
                        vm.openRepo(repo)
                        nav.navigate("repo")
                    }
                }
                composable("search") {
                    SearchScreen(state = state, vm = vm) { repo ->
                        vm.openRepo(repo)
                        nav.navigate("repo")
                    }
                }
                composable("settings") { SettingsScreen(state = state, vm = vm) }
                composable("repo") {
                    RepoDetailScreen(state = state, onBack = {
                        vm.closeRepo()
                        nav.popBackStack()
                    })
                }
            }
        }
    }
}
