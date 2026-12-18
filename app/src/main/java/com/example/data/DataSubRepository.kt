package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class DataSubRepository(private val database: AppDatabase) {
    private val planDao = database.dataPlanDao()
    private val beneficiaryDao = database.beneficiaryDao()
    private val subscriptionDao = database.activeSubscriptionDao()
    private val transactionDao = database.transactionDao()
    private val ledgerDao = database.creditLedgerDao()

    val plans: Flow<List<DataPlanEntity>> = planDao.observeAllPlans()
    val beneficiaries: Flow<List<BeneficiaryEntity>> = beneficiaryDao.observeAllBeneficiaries()
    val activeSubscriptions: Flow<List<ActiveSubscriptionEntity>> =
        subscriptionDao.observeSubscriptions()
    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeTransactions()
    val ledger: Flow<CreditLedgerEntity> = ledgerDao.observeLedger().map { existing ->
        existing ?: CreditLedgerEntity(id = 1, availableCreditNgn = 0, monthlyBudgetNgn = 15000)
    }

    suspend fun ensureSeeded() {
        if (planDao.countPlans() == 0) {
            planDao.insertAll(defaultCarrierCatalog())
        }
        if (ledgerDao.getLedgerOnce() == null) {
            ledgerDao.upsertLedger(
                CreditLedgerEntity(
                    id = 1,
                    availableCreditNgn = 0,
                    monthlyBudgetNgn = 15000
                )
            )
        }
    }

    suspend fun addCustomPlan(
        carrier: Carrier,
        name: String,
        category: String,
        dataMb: Int,
        validityDays: Int,
        priceNgn: Int
    ) {
        planDao.insertPlan(
            DataPlanEntity(
                carrier = carrier.displayName,
                name = name.trim(),
                category = category,
                dataMb = dataMb,
                validityDays = validityDays,
                priceNgn = priceNgn,
                ussdDialString = carrier.ussdCode,
                isPopular = false
            )
        )
    }

    suspend fun saveBeneficiary(
        label: String,
        phoneNumber: String,
        carrier: Carrier,
        isFavorite: Boolean = false
    ) {
        beneficiaryDao.insertBeneficiary(
            BeneficiaryEntity(
                label = label.trim().ifBlank { "${carrier.displayName} Line" },
                phoneNumber = phoneNumber.trim(),
                carrier = carrier.displayName,
                isFavorite = isFavorite
            )
        )
    }

    suspend fun toggleBeneficiaryFavorite(item: BeneficiaryEntity) {
        beneficiaryDao.updateBeneficiary(item.copy(isFavorite = !item.isFavorite))
    }

    suspend fun deleteBeneficiary(id: Int) {
        beneficiaryDao.deleteById(id)
    }

    suspend fun activateSubscription(
        plan: DataPlanEntity,
        phoneNumber: String,
        recipientLabel: String,
        autoRenew: Boolean,
        saveToBeneficiaries: Boolean,
        deductFromAllowance: Boolean
    ): TransactionEntity {
        val now = System.currentTimeMillis()
        val expiryMillis = now + plan.validityDays * 24L * 60L * 60L * 1000L
        val cleanPhone = phoneNumber.trim()
        val cleanLabel = recipientLabel.trim().ifBlank { cleanPhone }
        val reference = "NMS-${UUID.randomUUID().toString().take(8).uppercase()}"

        val transaction = TransactionEntity(
            referenceCode = reference,
            type = "DATA_SUB",
            carrier = plan.carrier,
            planName = plan.name,
            dataMb = plan.dataMb,
            amountNgn = plan.priceNgn,
            phoneNumber = cleanPhone,
            recipientLabel = cleanLabel,
            status = "COMPLETED",
            timestampMillis = now
        )

        database.withTransaction {
            subscriptionDao.insertSubscription(
                ActiveSubscriptionEntity(
                    carrier = plan.carrier,
                    planName = plan.name,
                    totalDataMb = plan.dataMb,
                    usedDataMb = 0,
                    priceNgn = plan.priceNgn,
                    phoneNumber = cleanPhone,
                    recipientLabel = cleanLabel,
                    startMillis = now,
                    expiryMillis = expiryMillis,
                    autoRenew = autoRenew,
                    status = "ACTIVE"
                )
            )
            transactionDao.insertTransaction(transaction)

            if (saveToBeneficiaries) {
                beneficiaryDao.insertBeneficiary(
                    BeneficiaryEntity(
                        label = cleanLabel,
                        phoneNumber = cleanPhone,
                        carrier = plan.carrier,
                        isFavorite = false,
                        createdAtMillis = now
                    )
                )
            }

            if (deductFromAllowance) {
                val current = ledgerDao.getLedgerOnce() ?: CreditLedgerEntity()
                val nextCredit = (current.availableCreditNgn - plan.priceNgn).coerceAtLeast(0)
                ledgerDao.upsertLedger(
                    current.copy(
                        availableCreditNgn = nextCredit,
                        updatedAtMillis = now
                    )
                )
            }
        }
        return transaction
    }

    suspend fun logUsage(subscription: ActiveSubscriptionEntity, addedMb: Int) {
        val nextUsed = (subscription.usedDataMb + addedMb).coerceAtMost(subscription.totalDataMb)
        val remainingRatio =
            (subscription.totalDataMb - nextUsed).toFloat() / subscription.totalDataMb.coerceAtLeast(1)
        val nextStatus = when {
            nextUsed >= subscription.totalDataMb -> "EXPIRED"
            remainingRatio <= 0.20f -> "LOW_DATA"
            else -> "ACTIVE"
        }
        subscriptionDao.updateSubscription(
            subscription.copy(
                usedDataMb = nextUsed,
                status = nextStatus
            )
        )
    }

    suspend fun toggleAutoRenew(subscription: ActiveSubscriptionEntity) {
        subscriptionDao.updateSubscription(subscription.copy(autoRenew = !subscription.autoRenew))
    }

    suspend fun renewSubscription(subscription: ActiveSubscriptionEntity): TransactionEntity {
        val now = System.currentTimeMillis()
        val durationMillis = (subscription.expiryMillis - subscription.startMillis)
            .coerceAtLeast(24L * 60L * 60L * 1000L)
        val reference = "NMS-${UUID.randomUUID().toString().take(8).uppercase()}"
        val tx = TransactionEntity(
            referenceCode = reference,
            type = "DATA_SUB",
            carrier = subscription.carrier,
            planName = subscription.planName,
            dataMb = subscription.totalDataMb,
            amountNgn = subscription.priceNgn,
            phoneNumber = subscription.phoneNumber,
            recipientLabel = subscription.recipientLabel,
            status = "COMPLETED",
            timestampMillis = now
        )
        database.withTransaction {
            subscriptionDao.updateSubscription(
                subscription.copy(
                    usedDataMb = 0,
                    startMillis = now,
                    expiryMillis = now + durationMillis,
                    status = "ACTIVE"
                )
            )
            transactionDao.insertTransaction(tx)
        }
        return tx
    }

    suspend fun deleteSubscription(id: Int) {
        subscriptionDao.deleteById(id)
    }

    suspend fun topUpAllowance(addedNgn: Int, monthlyBudgetNgn: Int) {
        val now = System.currentTimeMillis()
        val reference = "TOP-${UUID.randomUUID().toString().take(8).uppercase()}"
        database.withTransaction {
            val current = ledgerDao.getLedgerOnce() ?: CreditLedgerEntity()
            ledgerDao.upsertLedger(
                current.copy(
                    availableCreditNgn = (current.availableCreditNgn + addedNgn).coerceAtLeast(0),
                    monthlyBudgetNgn = monthlyBudgetNgn.coerceAtLeast(1000),
                    updatedAtMillis = now
                )
            )
            if (addedNgn > 0) {
                transactionDao.insertTransaction(
                    TransactionEntity(
                        referenceCode = reference,
                        type = "CREDIT_TOPUP",
                        carrier = "Allowance",
                        planName = "Prepaid Credit Top-Up",
                        dataMb = 0,
                        amountNgn = addedNgn,
                        phoneNumber = "Local Ledger",
                        recipientLabel = "Namamanshi Data Credit",
                        status = "COMPLETED",
                        timestampMillis = now
                    )
                )
            }
        }
    }

    private fun defaultCarrierCatalog(): List<DataPlanEntity> = listOf(
        // MTN
        DataPlanEntity(carrier = "MTN", name = "500MB SME", category = "SME", dataMb = 500, validityDays = 30, priceNgn = 160),
        DataPlanEntity(carrier = "MTN", name = "1GB SME", category = "SME", dataMb = 1024, validityDays = 30, priceNgn = 290, isPopular = true),
        DataPlanEntity(carrier = "MTN", name = "2GB SME", category = "SME", dataMb = 2048, validityDays = 30, priceNgn = 580, isPopular = true),
        DataPlanEntity(carrier = "MTN", name = "3GB SME", category = "SME", dataMb = 3072, validityDays = 30, priceNgn = 870),
        DataPlanEntity(carrier = "MTN", name = "5GB Corporate", category = "Corporate", dataMb = 5120, validityDays = 30, priceNgn = 1450, isPopular = true),
        DataPlanEntity(carrier = "MTN", name = "10GB Corporate", category = "Corporate", dataMb = 10240, validityDays = 30, priceNgn = 2850),
        DataPlanEntity(carrier = "MTN", name = "20GB Monthly Gifting", category = "Gifting", dataMb = 20480, validityDays = 30, priceNgn = 5500),
        DataPlanEntity(carrier = "MTN", name = "1.5GB Weekly Bundle", category = "Weekly", dataMb = 1536, validityDays = 7, priceNgn = 500),

        // Airtel
        DataPlanEntity(carrier = "Airtel", name = "500MB Corporate", category = "Corporate", dataMb = 500, validityDays = 30, priceNgn = 170),
        DataPlanEntity(carrier = "Airtel", name = "1GB Corporate", category = "Corporate", dataMb = 1024, validityDays = 30, priceNgn = 310, isPopular = true),
        DataPlanEntity(carrier = "Airtel", name = "2GB Corporate", category = "Corporate", dataMb = 2048, validityDays = 30, priceNgn = 620, isPopular = true),
        DataPlanEntity(carrier = "Airtel", name = "5GB Corporate", category = "Corporate", dataMb = 5120, validityDays = 30, priceNgn = 1520),
        DataPlanEntity(carrier = "Airtel", name = "10GB Gifting", category = "Gifting", dataMb = 10240, validityDays = 30, priceNgn = 3000),
        DataPlanEntity(carrier = "Airtel", name = "2GB Daily Binge", category = "Daily", dataMb = 2048, validityDays = 2, priceNgn = 600),

        // Glo
        DataPlanEntity(carrier = "Glo", name = "1GB Corporate", category = "Corporate", dataMb = 1024, validityDays = 30, priceNgn = 280, isPopular = true),
        DataPlanEntity(carrier = "Glo", name = "2GB Corporate", category = "Corporate", dataMb = 2048, validityDays = 30, priceNgn = 550),
        DataPlanEntity(carrier = "Glo", name = "3.9GB Mega Gifting", category = "Gifting", dataMb = 3994, validityDays = 30, priceNgn = 1000, isPopular = true),
        DataPlanEntity(carrier = "Glo", name = "7.5GB Mega Gifting", category = "Gifting", dataMb = 7680, validityDays = 30, priceNgn = 1950),
        DataPlanEntity(carrier = "Glo", name = "15GB Corporate", category = "Corporate", dataMb = 15360, validityDays = 30, priceNgn = 3900),

        // 9mobile
        DataPlanEntity(carrier = "9mobile", name = "1GB Corporate", category = "Corporate", dataMb = 1024, validityDays = 30, priceNgn = 240, isPopular = true),
        DataPlanEntity(carrier = "9mobile", name = "2GB Corporate", category = "Corporate", dataMb = 2048, validityDays = 30, priceNgn = 480),
        DataPlanEntity(carrier = "9mobile", name = "5GB Corporate", category = "Corporate", dataMb = 5120, validityDays = 30, priceNgn = 1200),
        DataPlanEntity(carrier = "9mobile", name = "10GB Gifting", category = "Gifting", dataMb = 10240, validityDays = 30, priceNgn = 2400)
    )
}
