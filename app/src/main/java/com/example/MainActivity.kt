package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.DataSubRepository
import com.example.ui.MainViewModel
import com.example.ui.NamamanshiViewModelFactory
import com.example.ui.components.AddBeneficiaryDialog
import com.example.ui.components.AddCustomPlanDialog
import com.example.ui.components.ReceiptBottomSheet
import com.example.ui.components.SubscribeBottomSheet
import com.example.ui.components.TopUpAllowanceDialog
import com.example.ui.screens.BeneficiariesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.theme.NamamanshiDataTheme

const val ROUTE_HOME = "home"
const val ROUTE_PLANS = "plans"
const val ROUTE_NUMBERS = "numbers"
const val ROUTE_HISTORY = "history"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NamamanshiDataTheme {
                val context = LocalContext.current.applicationContext
                val repository = remember {
                    DataSubRepository(AppDatabase.getInstance(context))
                }
                val viewModel: MainViewModel = viewModel(
                    factory = NamamanshiViewModelFactory(repository)
                )
                NamamanshiAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun NamamanshiAppRoot(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }

    val navItems = remember {
        listOf(
            NavDestinationItem(ROUTE_HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavDestinationItem(ROUTE_PLANS, R.string.nav_plans, Icons.Filled.Wifi, Icons.Outlined.Wifi, "nav_plans"),
            NavDestinationItem(ROUTE_NUMBERS, R.string.nav_numbers, Icons.Filled.Contacts, Icons.Outlined.Contacts, "nav_numbers"),
            NavDestinationItem(ROUTE_HISTORY, R.string.nav_history, Icons.Filled.History, Icons.Outlined.History, "nav_history")
        )
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onSelectCarrier = { carrier ->
                                viewModel.selectCarrierFilter(carrier)
                                navigateToTab(ROUTE_PLANS)
                            },
                            onOpenPlans = { navigateToTab(ROUTE_PLANS) },
                            onOpenTopUp = { viewModel.setTopUpDialogVisible(true) },
                            onOpenBeneficiaries = { navigateToTab(ROUTE_NUMBERS) },
                            onAddBeneficiary = { viewModel.setAddBeneficiaryDialogVisible(true) },
                            onQuickSubBeneficiary = { beneficiary ->
                                viewModel.setPrefillRecipient(
                                    phone = beneficiary.phoneNumber,
                                    label = beneficiary.label,
                                    carrier = beneficiary.carrier
                                )
                                navigateToTab(ROUTE_PLANS)
                            },
                            onLogUsage = { viewModel.logSubscriptionUsage(it) },
                            onToggleAutoRenew = { viewModel.toggleAutoRenew(it) },
                            onRenewSubscription = { viewModel.renewSubscription(it) },
                            onDeleteSubscription = { viewModel.deleteSubscription(it) }
                        )
                    }
                    composable(ROUTE_PLANS) {
                        PlansScreen(
                            uiState = uiState,
                            onSelectCarrier = viewModel::selectCarrierFilter,
                            onSelectCategory = viewModel::selectCategoryFilter,
                            onSearchChange = viewModel::updateSearchQuery,
                            onSubscribePlan = { plan -> viewModel.openSubscribeSheet(plan) },
                            onAddCustomPlan = { viewModel.setAddCustomPlanDialogVisible(true) }
                        )
                    }
                    composable(ROUTE_NUMBERS) {
                        BeneficiariesScreen(
                            uiState = uiState,
                            onAddBeneficiary = { viewModel.setAddBeneficiaryDialogVisible(true) },
                            onToggleFavorite = viewModel::toggleBeneficiaryFavorite,
                            onDeleteBeneficiary = viewModel::deleteBeneficiary,
                            onBuyDataFor = { beneficiary ->
                                viewModel.setPrefillRecipient(
                                    phone = beneficiary.phoneNumber,
                                    label = beneficiary.label,
                                    carrier = beneficiary.carrier
                                )
                                navigateToTab(ROUTE_PLANS)
                            }
                        )
                    }
                    composable(ROUTE_HISTORY) {
                        HistoryScreen(
                            uiState = uiState,
                            onSelectFilter = viewModel::selectHistoryFilter,
                            onTransactionClick = viewModel::openReceipt
                        )
                    }
                }
            }
        }
    }

    uiState.pendingSubscribePlan?.let { plan ->
        SubscribeBottomSheet(
            plan = plan,
            beneficiaries = uiState.beneficiaries,
            availableCreditNgn = uiState.ledger.availableCreditNgn,
            initialPhone = uiState.prefillPhone,
            initialLabel = uiState.prefillLabel,
            onDismiss = viewModel::dismissSubscribeSheet,
            onConfirm = { phone, label, autoRenew, saveToBeneficiaries, deductFromAllowance ->
                viewModel.confirmSubscription(
                    plan = plan,
                    phoneNumber = phone,
                    recipientLabel = label,
                    autoRenew = autoRenew,
                    saveToBeneficiaries = saveToBeneficiaries,
                    deductFromAllowance = deductFromAllowance
                )
            }
        )
    }

    uiState.activeReceipt?.let { receipt ->
        ReceiptBottomSheet(
            transaction = receipt,
            onDismiss = viewModel::dismissReceipt
        )
    }

    if (uiState.showTopUpDialog) {
        TopUpAllowanceDialog(
            currentCreditNgn = uiState.ledger.availableCreditNgn,
            currentBudgetNgn = uiState.ledger.monthlyBudgetNgn,
            onDismiss = { viewModel.setTopUpDialogVisible(false) },
            onConfirm = viewModel::topUpAllowance
        )
    }

    if (uiState.showAddBeneficiaryDialog) {
        AddBeneficiaryDialog(
            onDismiss = { viewModel.setAddBeneficiaryDialogVisible(false) },
            onSave = viewModel::saveBeneficiary
        )
    }

    if (uiState.showAddCustomPlanDialog) {
        AddCustomPlanDialog(
            onDismiss = { viewModel.setAddCustomPlanDialogVisible(false) },
            onSave = viewModel::addCustomPlan
        )
    }
}
