package com.ayonija.fitness

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayonija.fitness.core.designsystem.FitMateTheme
import com.ayonija.fitness.di.appModule
import com.ayonija.fitness.feature.chat.ChatScreen
import com.ayonija.fitness.feature.home.HomeEvent
import com.ayonija.fitness.feature.onboarding.AppStartViewModel
import kotlinx.coroutines.launch
import com.ayonija.fitness.feature.home.HomeViewModel
import org.koin.compose.KoinApplication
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

private sealed interface Route {
    data object Splash : Route
    data object Onboarding : Route
    data object Login : Route
    data object SignUp : Route
    data object Main : Route
    data class Session(val day: Int) : Route
    data object Hydration : Route
    data object Profile : Route
    data object Settings : Route
    data object Setup : Route
    data object EditProfile : Route
    data object LogActivity : Route
    data object LogWeight : Route
    data object Attendance : Route
    data class AddFood(val meal: MealType?) : Route
    data object Chat : Route
    data object NutritionGoalsRoute : Route
    data class PhotoMeal(val fromCamera: Boolean) : Route
    data class WorkoutSummary(val result: SessionResult) : Route
    data class RecipeDetail(val index: Int) : Route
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
        FitMateTheme {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.White, MaterialTheme.colorScheme.background))).safeContentPadding()) {
                AppNavHost()
            }
        }
    }
}

/** Minimal stack-based navigation for the UI-first phase. Real navigation lib comes later. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AppNavHost() {
    var stack by remember { mutableStateOf<List<Route>>(listOf(Route.Splash)) }
    var tab by remember { mutableIntStateOf(0) }
    val goalsViewModel = koinViewModel<NutritionGoalsViewModel>()
    val goalsState by goalsViewModel.state.collectAsStateWithLifecycle()
    val homeViewModel = koinViewModel<HomeViewModel>()
    val appStart = koinViewModel<AppStartViewModel>()
    val scope = rememberCoroutineScope()
    val home by homeViewModel.state.collectAsStateWithLifecycle()
    fun push(route: Route) { stack = stack + route }
    fun back() { if (stack.size > 1) stack = stack.dropLast(1) }
    fun reset(route: Route) { stack = listOf(route) }

    // System/gesture back: pop a screen; on a non-Home tab, go to Home first.
    BackHandler(enabled = stack.size > 1 || (stack.last() == Route.Main && tab != 0)) {
        if (stack.size > 1) back() else tab = 0
    }

    when (val route = stack.last()) {
        Route.Splash -> SplashScreen { scope.launch { reset(if (appStart.hasProfile()) Route.Main else Route.Onboarding) } }
        Route.Onboarding -> OnboardingScreen { reset(Route.Login) }
        Route.Login -> AuthScreen(isSignUp = false, onSubmit = { reset(Route.Main) }, onSwitch = { reset(Route.SignUp) }, onBack = { reset(Route.Onboarding) })
        Route.SignUp -> AuthScreen(isSignUp = true, onSubmit = { reset(Route.Setup) }, onSwitch = { reset(Route.Login) }, onBack = { reset(Route.Onboarding) })
        Route.Setup -> SetupScreen(onFinish = { reset(Route.Main) })
        Route.Main -> Column(Modifier.fillMaxSize()) {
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
        is Route.Session -> WorkoutSessionScreen(route.day, onBack = ::back, onFinish = { reset(Route.WorkoutSummary(it)) })
        is Route.WorkoutSummary -> WorkoutSummaryScreen(route.result) { reset(Route.Main) }
        Route.Attendance -> AttendanceScreen(onBack = ::back, onLogActivity = { push(Route.LogActivity) })
        Route.LogActivity -> LogActivityScreen(onBack = ::back)
        Route.LogWeight -> LogWeightScreen(onBack = ::back)
        is Route.AddFood -> AddFoodScreen(route.meal, onBack = ::back)
        Route.Chat -> ChatScreen(onBack = ::back)
        Route.NutritionGoalsRoute -> NutritionGoalsScreen(goalsState, goalsViewModel::onEvent, onBack = ::back)
        is Route.PhotoMeal -> PhotoMealScreen(route.fromCamera, onBack = ::back, onSave = ::back)
        is Route.RecipeDetail -> RecipeDetailScreen(sampleRecipes[route.index], onBack = ::back)
        Route.Hydration -> HydrationScreen(onBack = ::back)
        Route.Profile -> ProfileScreen(
            onBack = ::back,
            onOpenSettings = { push(Route.Settings) },
            onLogout = { tab = 0; reset(Route.Login) },
            onEditProfile = { push(Route.EditProfile) },
            onOpenNutritionGoals = { push(Route.NutritionGoalsRoute) },
            onOpenWorkoutPlan = { tab = 1; reset(Route.Main) },
        )
        Route.EditProfile -> SetupScreen(onFinish = ::back, editing = true, onCancel = ::back)
        Route.Settings -> SettingsScreen(onBack = ::back)
    }
}
