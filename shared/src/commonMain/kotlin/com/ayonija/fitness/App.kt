package com.ayonija.fitness

import com.ayonija.fitness.feature.auth.RecoveryCodeScreen
import com.ayonija.fitness.feature.auth.ResetPasswordScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import com.ayonija.fitness.core.designsystem.FitMateTheme
import com.ayonija.fitness.core.designsystem.isDarkFor
import com.ayonija.fitness.feature.auth.domain.LogoutUseCase
import com.ayonija.fitness.feature.auth.domain.StartDestination
import com.ayonija.fitness.feature.settings.SettingsViewModel
import kotlinx.serialization.Serializable
import com.ayonija.fitness.di.appModule
import com.ayonija.fitness.feature.chat.ChatScreen
import com.ayonija.fitness.feature.home.HomeEvent
import com.ayonija.fitness.feature.onboarding.AppStartViewModel
import kotlinx.coroutines.launch
import com.ayonija.fitness.feature.home.HomeViewModel
import androidx.compose.runtime.LaunchedEffect
import com.ayonija.fitness.feature.reminders.ReminderPlanner
import com.ayonija.fitness.feature.reminders.ReminderScheduler
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.ayonija.fitness.core.designsystem.components.BottomNavItem
import com.ayonija.fitness.core.designsystem.components.FitBottomBar
import com.ayonija.fitness.feature.attendance.AttendanceScreen
import com.ayonija.fitness.feature.attendance.LogActivityScreen
import com.ayonija.fitness.feature.home.HomeScreen
import com.ayonija.fitness.feature.nutrition.AddFoodScreen
import com.ayonija.fitness.feature.nutrition.NutritionGoalsViewModel
import com.ayonija.fitness.feature.nutrition.domain.MealType
import com.ayonija.fitness.feature.nutrition.NutritionGoalsScreen
import com.ayonija.fitness.feature.nutrition.PhotoMealScreen
import com.ayonija.fitness.feature.onboarding.SetupScreen
import com.ayonija.fitness.feature.recipes.RecipeDetailScreen
import com.ayonija.fitness.feature.recipes.sampleRecipes
import com.ayonija.fitness.feature.workout.WorkoutSummaryScreen
import com.ayonija.fitness.feature.hydration.HydrationScreen
import com.ayonija.fitness.feature.nutrition.NutritionScreen
import com.ayonija.fitness.feature.onboarding.AuthScreen
import com.ayonija.fitness.feature.onboarding.OnboardingScreen
import com.ayonija.fitness.feature.onboarding.SplashScreen
import com.ayonija.fitness.feature.progress.LogWeightScreen
import com.ayonija.fitness.feature.progress.ProgressScreen
import com.ayonija.fitness.feature.recipes.RecipesScreen
import com.ayonija.fitness.feature.settings.ProfileScreen
import com.ayonija.fitness.feature.settings.SettingsScreen
import com.ayonija.fitness.feature.workout.WorkoutSessionScreen
import com.ayonija.fitness.feature.workout.domain.SessionResult
import com.ayonija.fitness.feature.workout.WorkoutScreen

@Serializable
private sealed interface Route {
    @Serializable data object Splash : Route
    @Serializable data object Onboarding : Route
    @Serializable data object Login : Route
    @Serializable data object SignUp : Route
    @Serializable data object ResetPassword : Route
    @Serializable data object RecoveryCode : Route
    @Serializable data object Main : Route
    @Serializable data class Session(val day: Int) : Route
    @Serializable data object Hydration : Route
    @Serializable data object Profile : Route
    @Serializable data object Settings : Route
    @Serializable data object Setup : Route
    @Serializable data object EditProfile : Route
    @Serializable data object LogActivity : Route
    @Serializable data object LogWeight : Route
    @Serializable data object Attendance : Route
    @Serializable data class AddFood(val meal: MealType? = null) : Route
    @Serializable data object Chat : Route
    @Serializable data object NutritionGoalsRoute : Route
    @Serializable data class PhotoMeal(val fromCamera: Boolean) : Route
    @Serializable data class WorkoutSummary(val minutes: Int, val kcal: Int, val exercises: Int, val setsDone: Int, val totalSets: Int) : Route
    @Serializable data class RecipeDetail(val index: Int) : Route
}

private val tabs = listOf(
    BottomNavItem("Home", "🏠"),
    BottomNavItem("Workout", "🏋️"),
    BottomNavItem("Nutrition", "🍎"),
    BottomNavItem("Recipes", "🍲"),
    BottomNavItem("Progress", "📊"),
)

@Composable
@Preview
fun App() {
    KoinApplication(application = { modules(appModule) }) {
        val settingsViewModel = koinViewModel<SettingsViewModel>()
        val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
        val reminders = koinInject<ReminderScheduler>()
        // Re-applies on every start and whenever the reminder settings change.
        LaunchedEffect(settings.waterReminders, settings.waterIntervalHours, settings.workoutReminder, settings.workoutReminderHour) {
            val plan = ReminderPlanner.plan(settings)
            if (plan.isNotEmpty()) reminders.requestPermission()
            reminders.schedule(plan)
        }
        FitMateTheme(darkTheme = isDarkFor(settings.themeMode)) {
            Box(
                Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.background)))
                    .safeContentPadding(),
            ) {
                AppNavHost()
            }
        }
    }
}

/** Screens are wired with Jetpack/JetBrains Navigation; routes are type-safe @Serializable classes. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AppNavHost() {
    val nav = rememberNavController()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val goalsViewModel = koinViewModel<NutritionGoalsViewModel>()
    val goalsState by goalsViewModel.state.collectAsStateWithLifecycle()
    val homeViewModel = koinViewModel<HomeViewModel>()
    val appStart = koinViewModel<AppStartViewModel>()
    val scope = rememberCoroutineScope()
    val logoutUseCase = koinInject<LogoutUseCase>()
    val logout: suspend () -> Unit = { logoutUseCase() }
    val home by homeViewModel.state.collectAsStateWithLifecycle()

    fun push(route: Route) { nav.navigate(route) }
    fun back() { nav.popBackStack() }
    /** Clears everything and shows [route] as the only screen. */
    fun reset(route: Route) {
        nav.navigate(route) {
            popUpTo(nav.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    // System/gesture back on a non-Home tab goes to Home first. Everything else is handled by the NavHost.
    val current by nav.currentBackStackEntryAsState()
    val onMain = current?.destination?.hasRoute<Route.Main>() == true
    BackHandler(enabled = onMain && tab != 0) { tab = 0 }

    NavHost(nav, startDestination = Route.Splash) {
        composable<Route.Splash> {
            SplashScreen {
                scope.launch {
                    reset(
                        when (appStart.destination()) {
                            StartDestination.MAIN -> Route.Main
                            StartDestination.SETUP -> Route.Setup
                            StartDestination.LOGIN -> Route.Login
                            StartDestination.ONBOARDING -> Route.Onboarding
                        },
                    )
                }
            }
        }
        composable<Route.Onboarding> { OnboardingScreen { reset(Route.Login) } }
        composable<Route.Login> { AuthScreen(isSignUp = false, onSubmit = { scope.launch { reset(if (appStart.hasProfile()) Route.Main else Route.Setup) } }, onSwitch = { reset(Route.SignUp) }, onBack = { reset(Route.Onboarding) }, onForgotPassword = { push(Route.ResetPassword) }) }
        composable<Route.SignUp> { AuthScreen(isSignUp = true, onSubmit = { reset(Route.Setup) }, onSwitch = { reset(Route.Login) }, onBack = { reset(Route.Onboarding) }) }
        composable<Route.ResetPassword> { ResetPasswordScreen(onBack = ::back, onDone = { reset(Route.Login) }) }
        composable<Route.RecoveryCode> { RecoveryCodeScreen(onBack = ::back) }
        composable<Route.Setup> { SetupScreen(onFinish = { reset(Route.Main) }) }
        composable<Route.Main> {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f)) {
                    when (tab) {
                        0 -> HomeScreen(
                            onOpenChat = { push(Route.Chat) },
                            waterMl = home.waterMl,
                            onAddWater = { homeViewModel.onEvent(HomeEvent.AddWater(it)) },
                            onStartWorkout = { tab = 1 },
                            onOpenHydration = { push(Route.Hydration) },
                            onOpenProfile = { push(Route.Profile) },
                            onOpenRecipes = { tab = 3 },
                        )
                        1 -> WorkoutScreen(onOpenWorkout = { push(Route.Session(it)) })
                        2 -> NutritionScreen(onAddFood = { push(Route.AddFood(it)) }, onPhotoMeal = { push(Route.PhotoMeal(it)) }, onOpenGoals = { push(Route.NutritionGoalsRoute) })
                        3 -> RecipesScreen(onOpenRecipe = { push(Route.RecipeDetail(it)) })
                        else -> ProgressScreen(onOpenAttendance = { push(Route.Attendance) }, onLogWeight = { push(Route.LogWeight) })
                    }
                }
                FitBottomBar(tabs, tab, { tab = it })
            }
        }
        composable<Route.Session> { entry ->
            WorkoutSessionScreen(
                entry.toRoute<Route.Session>().day,
                onBack = ::back,
                onFinish = { r -> reset(Route.WorkoutSummary(r.minutes, r.kcal, r.exercisesCompleted, r.setsDone, r.totalSets)) },
            )
        }
        composable<Route.WorkoutSummary> { entry ->
            val r = entry.toRoute<Route.WorkoutSummary>()
            WorkoutSummaryScreen(SessionResult(r.minutes, r.kcal, r.exercises, r.setsDone, r.totalSets)) { reset(Route.Main) }
        }
        composable<Route.Attendance> { AttendanceScreen(onBack = ::back, onLogActivity = { push(Route.LogActivity) }) }
        composable<Route.LogActivity> { LogActivityScreen(onBack = ::back) }
        composable<Route.LogWeight> { LogWeightScreen(onBack = ::back) }
        composable<Route.AddFood> { entry -> AddFoodScreen(entry.toRoute<Route.AddFood>().meal, onBack = ::back) }
        composable<Route.Chat> { ChatScreen(onBack = ::back) }
        composable<Route.NutritionGoalsRoute> { NutritionGoalsScreen(goalsState, goalsViewModel::onEvent, onBack = ::back) }
        composable<Route.PhotoMeal> { entry -> PhotoMealScreen(entry.toRoute<Route.PhotoMeal>().fromCamera, onBack = ::back, onSave = ::back) }
        composable<Route.RecipeDetail> { entry ->
            val index = entry.toRoute<Route.RecipeDetail>().index
            sampleRecipes.getOrNull(index)?.let { RecipeDetailScreen(it, onBack = ::back) }
        }
        composable<Route.Hydration> { HydrationScreen(onBack = ::back) }
        composable<Route.Profile> {
            ProfileScreen(
                onBack = ::back,
                onOpenSettings = { push(Route.Settings) },
                onLogout = { scope.launch { logout(); tab = 0; reset(Route.Login) } },
                onEditProfile = { push(Route.EditProfile) },
                onOpenNutritionGoals = { push(Route.NutritionGoalsRoute) },
                onOpenWorkoutPlan = { tab = 1; reset(Route.Main) },
                onOpenRecovery = { push(Route.RecoveryCode) },
            )
        }
        composable<Route.EditProfile> { SetupScreen(onFinish = ::back, editing = true, onCancel = ::back) }
        composable<Route.Settings> { SettingsScreen(onBack = ::back) }
    }
}
