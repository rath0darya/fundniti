package com.pranika

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@RunWith(AndroidJUnit4::class)
class FinancialPersistenceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun loanPaymentAndPaddyCrudSurviveDatabaseReopen() = runBlocking {
        val name = "pranika_loan_test_${System.nanoTime()}.db"
        var db = Room.databaseBuilder(context, LoanDatabase::class.java, name).build()
        try {
            var dao = db.loanDao()
            val loanId = dao.addLoan(
                LoanEntity(personName = "Persistence test", direction = "LENT", principal = 12500.0,
                    monthlyRate = 2.5, startDate = 1_798_761_600_000, dueDate = null)
            )
            dao.addPayment(PaymentEntity(loanId = loanId, amount = 1500.0, paidAt = 1_799_020_800_000))
            val paddyId = dao.addSeasonPaddy(
                SeasonPaddyEntity(seasonName = "Test season", farmerName = "Test farmer",
                    paddyVariety = "Sona", storageLocation = "Store A", bags = 20, kgPerBag = 40.0,
                    ratePerQuintal = 2400.0, paidAmount = 1000.0, recordedAt = 1_799_020_800_000)
            )
            db.close()

            db = Room.databaseBuilder(context, LoanDatabase::class.java, name).build()
            dao = db.loanDao()
            val loan = dao.allLoans().single()
            val payment = dao.allPayments().single()
            val paddy = dao.allSeasonPaddy().single()
            assertEquals(loanId, loan.id)
            assertEquals(12500.0, loan.principal, 0.0)
            assertEquals(1500.0, payment.amount, 0.0)
            assertEquals(paddyId, paddy.id)
            assertEquals(20, paddy.bags)

            dao.updateLoan(loan.copy(principal = 11000.0))
            dao.updatePayment(payment.copy(amount = 2000.0))
            dao.updateSeasonPaddy(paddy.copy(paidAmount = 1500.0))
            assertEquals(11000.0, dao.allLoans().single().principal, 0.0)
            assertEquals(2000.0, dao.allPayments().single().amount, 0.0)
            assertEquals(1500.0, dao.allSeasonPaddy().single().paidAmount, 0.0)

            dao.deletePayment(payment.id)
            dao.deleteLoan(loan.id)
            dao.deleteSeasonPaddy(paddy.id)
            assertTrue(dao.allLoans().isEmpty())
            assertTrue(dao.allPayments().isEmpty())
            assertTrue(dao.allSeasonPaddy().isEmpty())
        } finally {
            db.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun chitAndContributionCrudSurviveDatabaseReopen() = runBlocking {
        val name = "pranika_chit_test_${System.nanoTime()}.db"
        var db = Room.databaseBuilder(context, ChitDatabase::class.java, name).build()
        try {
            var dao = db.chitDao()
            val chitId = dao.addChit(
                ChitEntity(personName = "Chit persistence", memberCount = 6, actualAmount = 50000.0,
                    interestAmount = 5000.0, cycle = "Half-yearly", startDate = 1_798_761_600_000)
            )
            dao.addPayment(ChitPaymentEntity(chitId = chitId, amount = 2500.0, paidAt = 1_799_020_800_000))
            db.close()

            db = Room.databaseBuilder(context, ChitDatabase::class.java, name).build()
            dao = db.chitDao()
            val chit = dao.observeChits().first().single()
            val payment = dao.observePayments().first().single()
            assertEquals(chitId, chit.id)
            assertEquals(6, chit.memberCount)
            assertEquals(50000.0, chit.actualAmount, 0.0)
            assertEquals(chitId, payment.chitId)
            assertEquals(2500.0, payment.amount, 0.0)

            dao.updateChit(chit.copy(interestAmount = 6000.0))
            assertEquals(6000.0, dao.observeChits().first().single().interestAmount, 0.0)
            dao.deletePayment(payment.id)
            dao.deleteChit(chit.id)
            assertTrue(dao.observePayments().first().isEmpty())
            assertTrue(dao.observeChits().first().isEmpty())
        } finally {
            db.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun nativeMainActivityLaunches() {
        val activity = androidx.test.core.app.ActivityScenario.launch(MainActivity::class.java)
        activity.use { scenario -> scenario.onActivity { assertNotNull(it.window) } }
    }
}
