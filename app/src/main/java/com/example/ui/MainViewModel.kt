package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveSubscriptionEntity
import com.example.data.BeneficiaryEntity
import com.example.data.Carrier
import com.example.data.CreditLedgerEntity
import com.example.data.DataPlanEntity
import com.example.data.DataSubRepository
import com.example.data.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HistoryFilter(val label: String) {
    ALL("All"),
    SUBS("Data Subs"),
    TOPUPS("Allowance")
}

data class NamamanshiUiState(
    val plans: List<DataPlanEntity> = emptyList(),
    val beneficiaries: List<BeneficiaryEntity> = emptyList(),
    val activeSubscriptions: List<ActiveSubscriptionEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val ledger: CreditLedgerEntity = CreditLedgerEntity(),
    val selectedCarrier: String? = null,
    val selectedCategory: String? = null,
    val planSearchQuery: String = "",
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val pendingSubscribePlan: DataPlanEntity? = null,
    val prefillPhone: String = "",
    val prefillLabel: String = "",
    val activeReceipt: TransactionEntity? = null,
    val showTopUpDialog: Boolean = false,
    val showAddBeneficiaryDialog: Boolean = false,
    val showAddCustomPlanDialog: Boolean = false,
    val snackbarMessage: String? = null
) {
    val filteredPlans: List<DataPlanEntity>
        get() = plans.filter { plan ->
            val matchesCarrier = selectedCarrier == null ||
                plan.carrier.equals(selectedCarrier, ignoreCase = true)
            val matchesCategory = selectedCategory == null ||
                plan.category.equals(selectedCategory, ignoreCase = true)
            val q = planSearchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                plan.name.contains(q, ignoreCase = true) ||
                plan.carrier.contains(q, ignoreCase = true) ||
                plan.category.contains(q, ignoreCase = true) ||
                plan.priceNgn.toString().contains(q)
            matchesCarrier && matchesCategory && matchesQuery
        }

    val filteredTransactions: List<TransactionEntity>
        get() = when (historyFilter) {
            HistoryFilter.ALL -> transactions
            HistoryFilter.SUBS -> transactions.filter { it.type == "DATA_SUB" }
            HistoryFilter.TOPUPS -> transactions.filter { it.type == "CREDIT_TOPUP" }
        }

    val totalRemainingMb: Int
        get() = activeSubscriptions
            .filter { it.status != "EXPIRED" }
            .sumOf { (it.totalDataMb - it.usedDataMb).coerceAtLeast(0) }

    val monthlySubSpendNgn: Int
        get() {
            val thirtyDaysAgo = System.currentTimeMillis() - 30L * 24L * 60L * 60L * 1000L
            return transactions
                .filter { it.type == "DATA_SUB" && it.timestampMillis >= thirtyDaysAgo }
                .sumOf { it.amountNgn }
        }

    val totalSubscribedMb: Int
        get() = transactions
            .filter { it.type == "DATA_SUB" }
            .sumOf { it.dataMb }
}

private data class FilterAndDialogState(
    val selectedCarrier: String? = null,
    val selectedCategory: String? = null,
    val planSearchQuery: String = "",
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val pendingSubscribePlan: DataPlanEntity? = null,
    val prefillPhone: String = "",
    val prefillLabel: String = "",
    val activeReceipt: TransactionEntity? = null,
    val showTopUpDialog: Boolean = false,
    val showAddBeneficiaryDialog: Boolean = false,
    val showAddCustomPlanDialog: Boolean = false,
    val snackbarMessage: String? = null
)

class MainViewModel(private val repository: DataSubRepository) : ViewModel() {

    private val localControls = MutableStateFlow(FilterAndDialogState())

    val uiState: StateFlow<NamamanshiUiState> = combine(
        repository.plans,
        repository.beneficiaries,
        repository.activeSubscriptions,
        repository.transactions,
        repository.ledger,
        localControls
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val plans = values[0] as List<DataPlanEntity>
        @Suppress("UNCHECKED_CAST")
        val beneficiaries = values[1] as List<BeneficiaryEntity>
        @Suppress("UNCHECKED_CAST")
        val subscriptions = values[2] as List<ActiveSubscriptionEntity>
        @Suppress("UNCHECKED_CAST")
        val transactions = values[3] as List<TransactionEntity>
        val ledger = values[4] as CreditLedgerEntity
        val ctrl = values[5] as FilterAndDialogState

        NamamanshiUiState(
            plans = plans,
            beneficiaries = beneficiaries,
            activeSubscriptions = subscriptions,
            transactions = transactions,
            ledger = ledger,
            selectedCarrier = ctrl.selectedCarrier,
            selectedCategory = ctrl.selectedCategory,
            planSearchQuery = ctrl.planSearchQuery,
            historyFilter = ctrl.historyFilter,
            pendingSubscribePlan = ctrl.pendingSubscribePlan,
            prefillPhone = ctrl.prefillPhone,
            prefillLabel = ctrl.prefillLabel,
            activeReceipt = ctrl.activeReceipt,
            showTopUpDialog = ctrl.showTopUpDialog,
            showAddBeneficiaryDialog = ctrl.showAddBeneficiaryDialog,
            showAddCustomPlanDialog = ctrl.showAddCustomPlanDialog,
            snackbarMessage = ctrl.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NamamanshiUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectCarrierFilter(carrier: String?) {
        localControls.update { it.copy(selectedCarrier = carrier) }
    }

    fun selectCategoryFilter(category: String?) {
        localControls.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        localControls.update { it.copy(planSearchQuery = query) }
    }

    fun selectHistoryFilter(filter: HistoryFilter) {
        localControls.update { it.copy(historyFilter = filter) }
    }

    fun openSubscribeSheet(plan: DataPlanEntity, phone: String = "", label: String = "") {
        localControls.update {
            it.copy(
                pendingSubscribePlan = plan,
                prefillPhone = phone.ifBlank { it.prefillPhone },
                prefillLabel = label.ifBlank { it.prefillLabel }
            )
        }
    }

    fun setPrefillRecipient(phone: String, label: String, carrier: String?) {
        localControls.update {
            it.copy(
                prefillPhone = phone,
                prefillLabel = label,
                selectedCarrier = carrier ?: it.selectedCarrier
            )
        }
    }

    fun dismissSubscribeSheet() {
        localControls.update {
            it.copy(pendingSubscribePlan = null, prefillPhone = "", prefillLabel = "")
        }
    }

    fun confirmSubscription(
        plan: DataPlanEntity,
        phoneNumber: String,
        recipientLabel: String,
        autoRenew: Boolean,
        saveToBeneficiaries: Boolean,
        deductFromAllowance: Boolean
    ) {
        viewModelScope.launch {
            val receipt = repository.activateSubscription(
                plan = plan,
                phoneNumber = phoneNumber,
                recipientLabel = recipientLabel,
                autoRenew = autoRenew,
                saveToBeneficiaries = saveToBeneficiaries,
                deductFromAllowance = deductFromAllowance
            )
            localControls.update {
                it.copy(
                    pendingSubscribePlan = null,
                    prefillPhone = "",
                    prefillLabel = "",
                    activeReceipt = receipt,
                    snackbarMessage = "${plan.name} activated for $phoneNumber"
                )
            }
        }
    }

    fun openReceipt(transaction: TransactionEntity) {
        localControls.update { it.copy(activeReceipt = transaction) }
    }

    fun dismissReceipt() {
        localControls.update { it.copy(activeReceipt = null) }
    }

    fun setTopUpDialogVisible(visible: Boolean) {
        localControls.update { it.copy(showTopUpDialog = visible) }
    }

    fun topUpAllowance(addedNgn: Int, monthlyBudgetNgn: Int) {
        viewModelScope.launch {
            repository.topUpAllowance(addedNgn = addedNgn, monthlyBudgetNgn = monthlyBudgetNgn)
            localControls.update {
                it.copy(
                    showTopUpDialog = false,
                    snackbarMessage = if (addedNgn > 0) "Prepaid allowance updated" else "Monthly budget updated"
                )
            }
        }
    }

    fun setAddBeneficiaryDialogVisible(visible: Boolean) {
        localControls.update { it.copy(showAddBeneficiaryDialog = visible) }
    }

    fun saveBeneficiary(label: String, phoneNumber: String, carrier: Carrier, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.saveBeneficiary(label, phoneNumber, carrier, isFavorite)
            localControls.update {
                it.copy(
                    showAddBeneficiaryDialog = false,
                    snackbarMessage = "Saved $phoneNumber to Quick-Sub Numbers"
                )
            }
        }
    }

    fun toggleBeneficiaryFavorite(item: BeneficiaryEntity) {
        viewModelScope.launch { repository.toggleBeneficiaryFavorite(item) }
    }

    fun deleteBeneficiary(id: Int) {
        viewModelScope.launch {
            repository.deleteBeneficiary(id)
            localControls.update { it.copy(snackbarMessage = "Removed saved number") }
        }
    }

    fun setAddCustomPlanDialogVisible(visible: Boolean) {
        localControls.update { it.copy(showAddCustomPlanDialog = visible) }
    }

    fun addCustomPlan(
        carrier: Carrier,
        name: String,
        category: String,
        dataMb: Int,
        validityDays: Int,
        priceNgn: Int
    ) {
        viewModelScope.launch {
            repository.addCustomPlan(carrier, name, category, dataMb, validityDays, priceNgn)
            localControls.update {
                it.copy(
                    showAddCustomPlanDialog = false,
                    snackbarMessage = "Added $name to ${carrier.displayName} bundles"
                )
            }
        }
    }

    fun logSubscriptionUsage(sub: ActiveSubscriptionEntity, addedMb: Int = 250) {
        viewModelScope.launch {
            repository.logUsage(sub, addedMb)
        }
    }

    fun toggleAutoRenew(sub: ActiveSubscriptionEntity) {
        viewModelScope.launch {
            repository.toggleAutoRenew(sub)
        }
    }

    fun renewSubscription(sub: ActiveSubscriptionEntity) {
        viewModelScope.launch {
            val receipt = repository.renewSubscription(sub)
            localControls.update {
                it.copy(
                    activeReceipt = receipt,
                    snackbarMessage = "Renewed ${sub.planName} for ${sub.phoneNumber}"
                )
            }
        }
    }

    fun deleteSubscription(id: Int) {
        viewModelScope.launch {
            repository.deleteSubscription(id)
            localControls.update { it.copy(snackbarMessage = "Subscription removed") }
        }
    }

    fun clearSnackbar() {
        localControls.update { it.copy(snackbarMessage = null) }
    }
}

class NamamanshiViewModelFactory(
    private val repository: DataSubRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
