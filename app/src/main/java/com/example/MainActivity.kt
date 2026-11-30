package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RoutineeDestination
import com.example.ui.RoutineeViewModel
import com.example.ui.components.RoutineeDrawerContent
import com.example.ui.components.RoutineeFloatingBottomBar
import com.example.ui.screens.AddExpenseSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IncomeScreen
import com.example.ui.screens.LentBorrowedScreen
import com.example.ui.screens.SavingsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksHabitsScreen
import com.example.ui.theme.RoutineeTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            RoutineeTheme {
                RoutineeApp(
                    onUpdateSystemBars = { isDark ->
                        if (isDark) {
                            enableEdgeToEdge(
                                statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
                                navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                            )
                        } else {
                            enableEdgeToEdge(
                                statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
                                navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun RoutineeApp(
    onUpdateSystemBars: (Boolean) -> Unit = {},
    viewModel: RoutineeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddExpenseSheet by remember { mutableStateOf(false) }

    LaunchedEffect(destination) {
        onUpdateSystemBars(destination == RoutineeDestination.ANALYTICS)
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Close drawer first on back press
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    // Return to Home on back press from any non-Home screen
    BackHandler(enabled = !drawerState.isOpen && destination != RoutineeDestination.HOME) {
        viewModel.navigateBackToHome()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.Transparent,
                drawerTonalElevation = 0.dp
            ) {
                RoutineeDrawerContent(
                    settings = state.settings,
                    currentDestination = destination,
                    onSelect = { viewModel.navigateTo(it) },
                    onClose = { scope.launch { drawerState.close() } }
                )
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = destination,
                animationSpec = tween(durationMillis = 200),
                label = "routineeScreenTransition",
                modifier = Modifier.fillMaxSize()
            ) { current ->
                when (current) {
                    RoutineeDestination.HOME -> HomeScreen(
                        state = state,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onRefresh = viewModel::refreshSummaryFeedback,
                        onAddExpense = { showAddExpenseSheet = true },
                        onNavigate = viewModel::navigateTo,
                        onSelectWallet = viewModel::updateWallet,
                        onDeleteExpense = viewModel::deleteExpense
                    )

                    RoutineeDestination.BUDGET -> BudgetScreen(
                        state = state,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onNavigate = viewModel::navigateTo,
                        onSaveQuickSetup = viewModel::saveQuickSetupBudgets,
                        onUpsertSingleBudget = viewModel::upsertBudget,
                        onDeleteBudget = viewModel::deleteBudget
                    )

                    RoutineeDestination.HISTORY -> HistoryScreen(
                        state = state,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onAddExpense = { showAddExpenseSheet = true },
                        onDeleteExpense = viewModel::deleteExpense
                    )

                    RoutineeDestination.TASKS -> TasksHabitsScreen(
                        state = state,
                        onAddTask = viewModel::addTask,
                        onToggleTask = viewModel::toggleTask,
                        onDeleteTask = viewModel::deleteTask,
                        onAddHabit = viewModel::addHabit,
                        onToggleHabitToday = viewModel::toggleHabitToday,
                        onDeleteHabit = viewModel::deleteHabit
                    )

                    RoutineeDestination.INCOME -> IncomeScreen(
                        state = state,
                        onBack = viewModel::navigateBackToHome,
                        onAddIncome = viewModel::addIncome,
                        onToggleActive = viewModel::toggleIncomeActive,
                        onDeleteIncome = viewModel::deleteIncome
                    )

                    RoutineeDestination.SAVINGS -> SavingsScreen(
                        state = state,
                        onBack = viewModel::navigateBackToHome,
                        onNavigate = viewModel::navigateTo,
                        onAddSaving = viewModel::addSaving,
                        onDeleteSaving = viewModel::deleteSaving
                    )

                    RoutineeDestination.LENT_BORROWED -> LentBorrowedScreen(
                        state = state,
                        onBack = viewModel::navigateBackToHome,
                        onAddRecord = viewModel::addLentBorrowed,
                        onRecordPartPayment = viewModel::recordPartPayment,
                        onToggleSettled = viewModel::toggleSettled,
                        onDeleteRecord = viewModel::deleteLentBorrowed
                    )

                    RoutineeDestination.ANALYTICS -> AnalyticsScreen(
                        state = state,
                        onBack = viewModel::navigateBackToHome,
                        onShiftMonth = viewModel::shiftAnalyticsMonth,
                        onRefresh = viewModel::refreshSummaryFeedback
                    )

                    RoutineeDestination.SETTINGS -> SettingsScreen(
                        state = state,
                        onBack = viewModel::navigateBackToHome,
                        onNavigate = viewModel::navigateTo,
                        onUpdateProfile = viewModel::updateProfile,
                        onUpdateCurrency = viewModel::updateCurrency,
                        onRequestExportJson = viewModel::exportBackup,
                        onImportJson = viewModel::importBackup,
                        onClearAllData = viewModel::clearAllData,
                        onShowMessage = viewModel::emitToast
                    )
                }
            }

            // Snackbar positioned cleanly above floating bottom navigation bar
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 96.dp, start = 16.dp, end = 16.dp)
            )

            // Persistent 5-Slot Floating Bottom Navigation Bar
            RoutineeFloatingBottomBar(
                currentDestination = destination,
                onSelectDestination = viewModel::navigateTo,
                onAddExpenseClick = { showAddExpenseSheet = true },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showAddExpenseSheet) {
        AddExpenseSheet(
            categories = state.categories,
            currency = state.currency,
            onDismiss = { showAddExpenseSheet = false },
            onSaveExpense = viewModel::addExpense,
            onAddCustomCategory = viewModel::addCustomCategory
        )
    }
}
