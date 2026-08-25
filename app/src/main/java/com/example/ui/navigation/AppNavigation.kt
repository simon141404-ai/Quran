package com.example.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.components.AppHeader
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.*
import com.example.viewmodel.QuranAppViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector, val unselectedIcon: ImageVector) {
    object Home : Screen("home", "হোম", Icons.Filled.Home, Icons.Outlined.Home)
    object Quran : Screen("quran", "কুরআন", Icons.Filled.MenuBook, Icons.Outlined.MenuBook)
    object Namaz : Screen("namaz", "নামাজ", Icons.Filled.Mosque, Icons.Outlined.Mosque)
    object Hadith : Screen("hadith", "হাদিস", Icons.Filled.AutoStories, Icons.Outlined.AutoStories)
    object More : Screen("more", "অন্যান্য", Icons.Filled.GridView, Icons.Outlined.GridView)

    // Sub-screens
    object SurahReader : Screen("surah_reader/{surahNumber}/{ayahNumber}", "কুরআন পাঠ", Icons.Filled.Book, Icons.Outlined.Book) {
        fun createRoute(surahNumber: Int, ayahNumber: Int = 1) = "surah_reader/$surahNumber/$ayahNumber"
    }
    object Dua : Screen("dua", "দোয়া ভাণ্ডার", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)
    object Tasbih : Screen("tasbih", "ডিজিটাল তাসবিহ", Icons.Filled.TouchApp, Icons.Outlined.TouchApp)
    object PrayerTimes : Screen("prayer_times", "নামাজের সময়", Icons.Filled.Schedule, Icons.Outlined.Schedule)
    object Qibla : Screen("qibla", "কিবলা কম্পাস", Icons.Filled.Explore, Icons.Outlined.Explore)
    object Bookmarks : Screen("bookmarks", "বুকমার্ক ও নোট", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder)
    object Settings : Screen("settings", "সেটিংস", Icons.Filled.Settings, Icons.Outlined.Settings)
    object Search : Screen("search", "অনুসন্ধান", Icons.Filled.Search, Icons.Outlined.Search)
}

@Composable
fun AppNavigation(
    viewModel: QuranAppViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val lastRead by viewModel.lastRead.collectAsState()
    val playbackInfo by viewModel.playbackInfo.collectAsState()

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Quran,
        Screen.Namaz,
        Screen.Bookmarks,
        Screen.More
    )

    val isTopLevelDestination = bottomNavItems.any { it.route == currentRoute }

    Scaffold(
        topBar = {
            if (isTopLevelDestination) {
                AppHeader(
                    title = when (currentRoute) {
                        Screen.Home.route -> "আল-কুরআন ও নামাজ শিক্ষা"
                        Screen.Quran.route -> "পবিত্র কুরআন মাজীদ"
                        Screen.Namaz.route -> "সহজ নামাজ শিক্ষা"
                        Screen.Hadith.route -> "সহীহ হাদিস সম্ভার"
                        Screen.Bookmarks.route -> "সংরক্ষিত বুকমার্ক ও আয়াত"
                        Screen.More.route -> "অন্যান্য ইসলামিক সেবা"
                        else -> "আল-কুরআন"
                    },
                    subtitle = if (currentRoute == Screen.Home.route) "বাংলা উচ্চারণ, অর্থ, তাফসীর ও অডিও" else null,
                    onSearchClick = { navController.navigate(Screen.Search.route) },
                    onBookmarkClick = { navController.navigate(Screen.Bookmarks.route) },
                    onSettingsClick = { navController.navigate(Screen.Settings.route) }
                )
            }
        },
        bottomBar = {
            Column {
                // Persistent Audio Mini Player (if audio is active)
                if (currentRoute?.startsWith("surah_reader") != true) {
                    MiniAudioPlayerBar(
                        playbackInfo = playbackInfo,
                        onTogglePlay = { viewModel.toggleAudio() },
                        onNext = { viewModel.nextAudioAyah() },
                        onPrev = { viewModel.prevAudioAyah() },
                        onStop = { viewModel.stopAudio() },
                        onOpenReader = { surah, ayah ->
                            navController.navigate(Screen.SurahReader.createRoute(surah, ayah))
                        }
                    )
                }

                if (isTopLevelDestination) {
                    Surface(
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.PolishBorderLight),
                        shadowElevation = 12.dp
                    ) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            bottomNavItems.forEach { screen ->
                                val isSelected = currentRoute == screen.route
                                NavigationBarItem(
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) screen.icon else screen.unselectedIcon,
                                            contentDescription = screen.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = screen.title,
                                            fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium
                                        )
                                    },
                                    selected = isSelected,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = com.example.ui.theme.PolishEmeraldPrimary,
                                        selectedTextColor = com.example.ui.theme.PolishEmeraldPrimary,
                                        unselectedIconColor = com.example.ui.theme.PolishTextSecondaryLight,
                                        unselectedTextColor = com.example.ui.theme.PolishTextSecondaryLight,
                                        indicatorColor = com.example.ui.theme.PolishEmeraldContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    lastRead = lastRead,
                    onNavigateToSurah = { surah, ayah ->
                        navController.navigate(Screen.SurahReader.createRoute(surah, ayah))
                    },
                    onNavigateToQuran = { navController.navigate(Screen.Quran.route) },
                    onNavigateToNamaz = { navController.navigate(Screen.Namaz.route) },
                    onNavigateToHadith = { navController.navigate(Screen.Hadith.route) },
                    onNavigateToDua = { navController.navigate(Screen.Dua.route) },
                    onNavigateToTasbih = { navController.navigate(Screen.Tasbih.route) },
                    onNavigateToPrayerTimes = { navController.navigate(Screen.PrayerTimes.route) },
                    onNavigateToQibla = { navController.navigate(Screen.Qibla.route) },
                    onNavigateToBookmarks = { navController.navigate(Screen.Bookmarks.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.Quran.route) {
                QuranScreen(
                    viewModel = viewModel,
                    onSurahSelected = { surah, ayah ->
                        navController.navigate(Screen.SurahReader.createRoute(surah, ayah))
                    }
                )
            }

            composable(Screen.Namaz.route) {
                NamazScreen(viewModel = viewModel)
            }

            composable(Screen.Hadith.route) {
                HadithScreen(viewModel = viewModel)
            }

            composable(Screen.More.route) {
                MoreMenuScreen(
                    onNavigateToDua = { navController.navigate(Screen.Dua.route) },
                    onNavigateToTasbih = { navController.navigate(Screen.Tasbih.route) },
                    onNavigateToPrayerTimes = { navController.navigate(Screen.PrayerTimes.route) },
                    onNavigateToQibla = { navController.navigate(Screen.Qibla.route) },
                    onNavigateToBookmarks = { navController.navigate(Screen.Bookmarks.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) }
                )
            }

            // Sub-screens
            composable(
                route = Screen.SurahReader.route,
                arguments = listOf(
                    navArgument("surahNumber") { type = NavType.IntType; defaultValue = 1 },
                    navArgument("ayahNumber") { type = NavType.IntType; defaultValue = 1 }
                )
            ) { backStackEntry ->
                val surahNumber = backStackEntry.arguments?.getInt("surahNumber") ?: 1
                val ayahNumber = backStackEntry.arguments?.getInt("ayahNumber") ?: 1
                SurahReaderScreen(
                    viewModel = viewModel,
                    surahNumber = surahNumber,
                    initialAyahNumber = ayahNumber,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Dua.route) {
                DuaScreen(viewModel = viewModel)
            }

            composable(Screen.Tasbih.route) {
                TasbihScreen(viewModel = viewModel)
            }

            composable(Screen.PrayerTimes.route) {
                PrayerTimesScreen(viewModel = viewModel)
            }

            composable(Screen.Qibla.route) {
                QiblaScreen(viewModel = viewModel)
            }

            composable(Screen.Bookmarks.route) {
                BookmarksScreen(
                    viewModel = viewModel,
                    onNavigateToSurah = { surah, ayah ->
                        navController.navigate(Screen.SurahReader.createRoute(surah, ayah))
                    }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }

            composable(Screen.Search.route) {
                SearchScreen(
                    viewModel = viewModel,
                    onNavigateToSurah = { surah, ayah ->
                        navController.navigate(Screen.SurahReader.createRoute(surah, ayah))
                    },
                    onNavigateToHadith = { navController.navigate(Screen.Hadith.route) },
                    onNavigateToDua = { navController.navigate(Screen.Dua.route) },
                    onNavigateToNamaz = { navController.navigate(Screen.Namaz.route) }
                )
            }
        }
    }
}
