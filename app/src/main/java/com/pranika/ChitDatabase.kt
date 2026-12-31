package com.pranika

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chits")
data class ChitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val memberCount: Int,
    val actualAmount: Double,
    val interestAmount: Double,
    val cycle: String,
    val startDate: Long,
    val notes: String = ""
)

@Entity(tableName = "chit_payments")
data class ChitPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chitId: Long,
    val amount: Double,
    val paidAt: Long,
    val note: String = ""
)

@Dao
interface ChitDao {
    @Query("SELECT * FROM chits ORDER BY startDate DESC, id DESC")
    fun observeChits(): Flow<List<ChitEntity>>

    @Query("SELECT * FROM chit_payments ORDER BY paidAt DESC, id DESC")
    fun observePayments(): Flow<List<ChitPaymentEntity>>

    @Insert
    suspend fun addChit(chit: ChitEntity): Long

    @Update
    suspend fun updateChit(chit: ChitEntity)

    @Query("DELETE FROM chit_payments WHERE chitId = :chitId")
    suspend fun deletePaymentsForChit(chitId: Long)

    @Query("DELETE FROM chits WHERE id = :chitId")
    suspend fun deleteChit(chitId: Long)

    @Insert
    suspend fun addPayment(payment: ChitPaymentEntity)

    @Query("DELETE FROM chit_payments WHERE id = :paymentId")
    suspend fun deletePayment(paymentId: Long)
}

@Database(entities = [ChitEntity::class, ChitPaymentEntity::class], version = 1, exportSchema = false)
abstract class ChitDatabase : RoomDatabase() {
    abstract fun chitDao(): ChitDao

    companion object {
        @Volatile private var INSTANCE: ChitDatabase? = null

        fun get(context: Context): ChitDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChitDatabase::class.java,
                    "pranika_chits.db"
                ).build().also { INSTANCE = it }
            }
    }
}
