package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "data_plans")
data class DataPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val carrier: String,
    val name: String,
    val category: String,
    val dataMb: Int,
    val validityDays: Int,
    val priceNgn: Int,
    val ussdDialString: String = "*312#",
    val isPopular: Boolean = false
)

@Entity(tableName = "beneficiaries")
data class BeneficiaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val phoneNumber: String,
    val carrier: String,
    val isFavorite: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "active_subscriptions")
data class ActiveSubscriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val carrier: String,
    val planName: String,
    val totalDataMb: Int,
    val usedDataMb: Int = 0,
    val priceNgn: Int,
    val phoneNumber: String,
    val recipientLabel: String,
    val startMillis: Long,
    val expiryMillis: Long,
    val autoRenew: Boolean = false,
    val status: String = "ACTIVE"
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val referenceCode: String,
    val type: String,
    val carrier: String,
    val planName: String,
    val dataMb: Int,
    val amountNgn: Int,
    val phoneNumber: String,
    val recipientLabel: String,
    val status: String = "COMPLETED",
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "credit_ledger")
data class CreditLedgerEntity(
    @PrimaryKey val id: Int = 1,
    val availableCreditNgn: Int = 0,
    val monthlyBudgetNgn: Int = 15000,
    val updatedAtMillis: Long = System.currentTimeMillis()
)
