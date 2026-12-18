package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.Carrier
import com.example.data.DataSubRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DataSubTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: DataSubRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DataSubRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun carrierPrefixDetectionWorks() {
        assertEquals(Carrier.MTN, Carrier.detectFromPhone("0803 123 4567"))
        assertEquals(Carrier.AIRTEL, Carrier.detectFromPhone("+2348021234567"))
        assertEquals(Carrier.GLO, Carrier.detectFromPhone("08051234567"))
        assertEquals(Carrier.NINE_MOBILE, Carrier.detectFromPhone("08091234567"))
    }

    @Test
    fun subscriptionFlowPersistsAllowanceBeneficiaryAndReceipt() = runTest {
        repository.ensureSeeded()
        val plans = repository.plans.first()
        assertTrue(plans.isNotEmpty())

        repository.topUpAllowance(addedNgn = 5000, monthlyBudgetNgn = 15000)
        val mtnPlan = plans.first { it.carrier == "MTN" }

        val receipt = repository.activateSubscription(
            plan = mtnPlan,
            phoneNumber = "08030001111",
            recipientLabel = "Main Line",
            autoRenew = true,
            saveToBeneficiaries = true,
            deductFromAllowance = true
        )

        assertNotNull(receipt.referenceCode)
        assertEquals(mtnPlan.priceNgn, receipt.amountNgn)

        val ledger = repository.ledger.first()
        assertEquals(5000 - mtnPlan.priceNgn, ledger.availableCreditNgn)

        val subs = repository.activeSubscriptions.first()
        assertEquals(1, subs.size)
        assertTrue(subs.first().autoRenew)

        val beneficiaries = repository.beneficiaries.first()
        assertEquals(1, beneficiaries.size)
        assertEquals("Main Line", beneficiaries.first().label)
    }
}
