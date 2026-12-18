package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DataPlanDao {
    @Query("SELECT * FROM data_plans ORDER BY carrier ASC, priceNgn ASC")
    fun observeAllPlans(): Flow<List<DataPlanEntity>>

    @Query("SELECT COUNT(*) FROM data_plans")
    suspend fun countPlans(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(plans: List<DataPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: DataPlanEntity)
}

@Dao
interface BeneficiaryDao {
    @Query("SELECT * FROM beneficiaries ORDER BY isFavorite DESC, createdAtMillis DESC")
    fun observeAllBeneficiaries(): Flow<List<BeneficiaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeneficiary(beneficiary: BeneficiaryEntity)

    @Update
    suspend fun updateBeneficiary(beneficiary: BeneficiaryEntity)

    @Query("DELETE FROM beneficiaries WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface ActiveSubscriptionDao {
    @Query("SELECT * FROM active_subscriptions ORDER BY startMillis DESC")
    fun observeSubscriptions(): Flow<List<ActiveSubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: ActiveSubscriptionEntity): Long

    @Update
    suspend fun updateSubscription(subscription: ActiveSubscriptionEntity)

    @Query("DELETE FROM active_subscriptions WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long
}

@Dao
interface CreditLedgerDao {
    @Query("SELECT * FROM credit_ledger WHERE id = 1")
    fun observeLedger(): Flow<CreditLedgerEntity?>

    @Query("SELECT * FROM credit_ledger WHERE id = 1")
    suspend fun getLedgerOnce(): CreditLedgerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLedger(ledger: CreditLedgerEntity)
}
