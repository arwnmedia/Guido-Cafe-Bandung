package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.BonRoute
import com.example.ui.DashboardRoute
import com.example.ui.GuidoViewModel
import com.example.ui.InputRoute
import com.example.ui.LaporanRoute
import com.example.ui.MenuRoute
import com.example.ui.OnlineRoute
import com.example.ui.PeriodRoute
import com.example.ui.components.BottomTab
import com.example.ui.components.GuidoBottomBar
import com.example.ui.components.GuidoTopHeader
import com.example.ui.screens.BonScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InputScreen
import com.example.ui.screens.LaporanScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.OnlineScreen
import com.example.ui.screens.PeriodScreen
import com.example.ui.theme.GuidoBackground
import com.example.ui.theme.GuidoCafeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GuidoCafeTheme {
                GuidoCafeApp()
            }
        }
    }
}

@Composable
fun GuidoCafeApp(
    viewModel: GuidoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMsg) {
        if (state.toastMsg.isNotEmpty()) {
            snackbarHostState.showSnackbar(state.toastMsg)
            viewModel.clearToast()
        }
    }

    if (!state.auth.isLoggedIn) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = GuidoBackground
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LoginScreen(
                    savedUsername = state.auth.savedUsername,
                    errorMessage = state.loginError,
                    onLogin = viewModel::attemptLogin,
                    onClearError = viewModel::clearLoginError,
                    onResetLogin = viewModel::resetLogin
                )
            }
        }
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination

    val activeTab = when {
        currentDest?.hasRoute<InputRoute>() == true -> BottomTab.INPUT
        currentDest?.hasRoute<OnlineRoute>() == true -> BottomTab.ONLINE
        currentDest?.hasRoute<DashboardRoute>() == true -> BottomTab.DASHBOARD
        currentDest?.hasRoute<BonRoute>() == true -> BottomTab.BON
        currentDest?.hasRoute<LaporanRoute>() == true -> BottomTab.LAPORAN
        else -> null
    }

    fun navigateTopTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            GuidoTopHeader(onLogoutClick = viewModel::logout)
        },
        bottomBar = {
            GuidoBottomBar(
                activeTab = activeTab,
                onSelectTab = { tab ->
                    when (tab) {
                        BottomTab.INPUT -> navigateTopTab(InputRoute)
                        BottomTab.ONLINE -> navigateTopTab(OnlineRoute)
                        BottomTab.DASHBOARD -> navigateTopTab(DashboardRoute)
                        BottomTab.BON -> navigateTopTab(BonRoute)
                        BottomTab.LAPORAN -> navigateTopTab(LaporanRoute)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = GuidoBackground
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DashboardRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable<DashboardRoute> {
                DashboardScreen(
                    state = state,
                    onSelectRange = viewModel::setDashRange,
                    onOpenPeriodLaporan = {
                        navController.navigate(PeriodRoute) {
                            launchSingleTop = true
                        }
                    },
                    onOpenBonTab = { navigateTopTab(BonRoute) },
                    onOpenInputTab = { navigateTopTab(InputRoute) },
                    onOpenMenuScreen = {
                        navController.navigate(MenuRoute) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable<InputRoute> {
                InputScreen(
                    state = state,
                    onQueryChange = viewModel::setInputQuery,
                    onSelectDate = viewModel::selectDate,
                    onSelectToday = viewModel::selectToday,
                    onSelectFilterCat = viewModel::setInputFilterCat,
                    onAddSale = viewModel::addSale,
                    onMinSale = viewModel::minSale,
                    onAddTamu = viewModel::addTamu,
                    onMinTamu = viewModel::minTamu,
                    onSaveDiscountsAndQris = viewModel::saveDiscountsAndQris
                )
            }
            composable<OnlineRoute> {
                OnlineScreen(
                    state = state,
                    onSearchChange = viewModel::setOnlineSearch,
                    onIncItem = viewModel::onlineInc,
                    onDecItem = viewModel::onlineDec,
                    onAddOrder = viewModel::addManualOnlineOrder,
                    onDeleteOrder = viewModel::deleteManualOnlineOrder
                )
            }
            composable<BonRoute> {
                BonScreen(
                    state = state,
                    onSearchChange = viewModel::setBonSearch,
                    onIncItem = viewModel::bonInc,
                    onDecItem = viewModel::bonDec,
                    onAddBon = viewModel::addBon,
                    onMarkLunas = viewModel::markBonLunas,
                    onDeleteBon = viewModel::deleteBon
                )
            }
            composable<LaporanRoute> {
                LaporanScreen(
                    state = state,
                    onShowToast = viewModel::emitToast
                )
            }
            composable<MenuRoute> {
                MenuScreen(
                    state = state,
                    onQueryChange = viewModel::setMenuQuery,
                    onSelectFilterCat = viewModel::setMenuFilterCat,
                    onUpdateItem = viewModel::updateMenuItem,
                    onDeleteItem = viewModel::deleteMenuItem,
                    onAddMenu = viewModel::addMenuItem,
                    onResetMenu = viewModel::resetMenuToDefault,
                    onBack = { navController.popBackStack() }
                )
            }
            composable<PeriodRoute> {
                PeriodScreen(
                    state = state,
                    onBackToDashboard = {
                        navController.popBackStack()
                    },
                    onOpenDailyLaporan = {
                        navigateTopTab(LaporanRoute)
                    }
                )
            }
        }
    }
}
