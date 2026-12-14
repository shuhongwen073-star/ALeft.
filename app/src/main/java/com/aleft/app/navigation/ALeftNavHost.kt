package com.aleft.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.aleft.app.feature.audio.AudioScreen
import com.aleft.app.feature.boarding.BoardingPassScreen
import com.aleft.app.feature.boarding.LandingResultScreen
import com.aleft.app.feature.collection.AchievementsScreen
import com.aleft.app.feature.collection.EncyclopediaScreen
import com.aleft.app.feature.flight.FlightScreen
import com.aleft.app.feature.flights.FlightsScreen
import com.aleft.app.feature.home.HomeScreen
import com.aleft.app.feature.plan.AirportSelectionScreen
import com.aleft.app.feature.plan.RoutePlanningScreen
import com.aleft.app.feature.settings.AllowlistScreen
import com.aleft.app.feature.settings.SettingsScreen
import com.aleft.app.feature.stats.StatsScreen
import com.aleft.app.core.common.model.Airport
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val routeJson = Json { ignoreUnknownKeys = true }

@Composable
fun ALeftNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val homeRoute = HomeRoute::class.qualifiedName
    val collectionRoute = CollectionRoute::class.qualifiedName
    val statsRoute = StatsRoute::class.qualifiedName
    val settingsRoute = SettingsRoute::class.qualifiedName
    val onTab = currentRoute == homeRoute || currentRoute == collectionRoute ||
        currentRoute == statsRoute || currentRoute == settingsRoute

    Scaffold(
        bottomBar = {
            if (onTab) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == homeRoute,
                        onClick = {
                            navController.navigate(HomeRoute) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "首页") },
                        label = { Text("首页") },
                    )
                    NavigationBarItem(
                        selected = currentRoute == collectionRoute,
                        onClick = {
                            navController.navigate(CollectionRoute) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Filled.Public, contentDescription = "图鉴") },
                        label = { Text("图鉴") },
                    )
                    NavigationBarItem(
                        selected = currentRoute == statsRoute,
                        onClick = {
                            navController.navigate(StatsRoute) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Filled.BarChart, contentDescription = "统计") },
                        label = { Text("统计") },
                    )
                    NavigationBarItem(
                        selected = currentRoute == settingsRoute,
                        onClick = {
                            navController.navigate(SettingsRoute) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "设置") },
                        label = { Text("设置") },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(padding),
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    onStartFlight = { navController.navigate(AirportSelectionRoute) },
                    onHistory = { navController.navigate(HistoryRoute) },
                    onAchievements = { navController.navigate(AchievementsRoute) },
                    onAudio = { navController.navigate(AudioRoute) },
                )
            }
            composable<CollectionRoute> { EncyclopediaScreen() }
            composable<StatsRoute> {
                StatsScreen(
                    onAchievements = { navController.navigate(AchievementsRoute) },
                    onHistory = { navController.navigate(HistoryRoute) },
                )
            }
            composable<SettingsRoute> {
                SettingsScreen(
                    onAudio = { navController.navigate(AudioRoute) },
                    onAchievements = { navController.navigate(AchievementsRoute) },
                    onAllowlist = { navController.navigate(AllowlistRoute) },
                )
            }
            composable<HistoryRoute> {
                FlightsScreen(onBack = { navController.popBackStack() })
            }
            composable<AchievementsRoute> {
                AchievementsScreen(onBack = { navController.popBackStack() })
            }
            composable<AudioRoute> {
                AudioScreen(onBack = { navController.popBackStack() })
            }
            composable<AllowlistRoute> {
                AllowlistScreen(onBack = { navController.popBackStack() })
            }
            composable<AirportSelectionRoute> {
                AirportSelectionScreen(
                    onBack = { navController.popBackStack() },
                    onNext = { dep, arr -> navController.navigate(RoutePlanningRoute(routeJson.encodeToString(dep), routeJson.encodeToString(arr))) },
                )
            }
            composable<RoutePlanningRoute> { entry ->
                val route = entry.toRoute<RoutePlanningRoute>()
                RoutePlanningScreen(
                    departure = routeJson.decodeFromString(route.departure),
                    arrival = routeJson.decodeFromString(route.arrival),
                    onBack = { navController.popBackStack() },
                    onNext = { dep, arr, focus -> navController.navigate(BoardingPassRoute(routeJson.encodeToString(dep), routeJson.encodeToString(arr), focus)) },
                )
            }
            composable<BoardingPassRoute> { entry ->
                val route = entry.toRoute<BoardingPassRoute>()
                BoardingPassScreen(
                    departure = routeJson.decodeFromString(route.departure),
                    arrival = routeJson.decodeFromString(route.arrival),
                    focusMinutes = route.focusMinutes,
                    onBack = { navController.popBackStack() },
                    onBoard = { dep, arr, focus, fn, rn -> navController.navigate(FlightRoute(routeJson.encodeToString(dep), routeJson.encodeToString(arr), focus, fn, rn)) },
                )
            }
            composable<FlightRoute> { entry ->
                val route = entry.toRoute<FlightRoute>()
                FlightScreen(
                    departure = routeJson.decodeFromString(route.departure),
                    arrival = routeJson.decodeFromString(route.arrival),
                    focusMinutes = route.focusMinutes,
                    flightNumber = route.flightNumber,
                    recordNumber = route.recordNumber,
                    onBack = { navController.popBackStack() },
                    onFinish = { elapsed, abandoned ->
                        navController.navigate(
                            LandingResultRoute(route.departure, route.arrival, route.focusMinutes, elapsed, abandoned),
                        )
                    },
                )
            }
            composable<LandingResultRoute> { entry ->
                val route = entry.toRoute<LandingResultRoute>()
                LandingResultScreen(
                    departure = routeJson.decodeFromString(route.departure),
                    arrival = routeJson.decodeFromString(route.arrival),
                    focusMinutes = route.focusMinutes,
                    elapsedSeconds = route.elapsedSeconds,
                    abandoned = route.abandoned,
                    onBack = { navController.popBackStack() },
                    onHome = {
                        navController.navigate(HomeRoute) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = false }
                        }
                    },
                    onHistory = {
                        navController.navigate(HistoryRoute) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = false }
                        }
                    },
                )
            }
        }
    }
}
