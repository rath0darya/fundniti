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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

@Entity(tableName = "chit_members")
data class ChitMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chitId: Long,
    val memberName: String,
    /** 1-based cycle number; null means this member has not lifted yet. */
    val liftedInCycle: Int?
)

@Dao
interface ChitDao {
    @Query("SELECT * FROM chits ORDER BY startDate DESC, id DESC")
    fun observeChits(): Flow<List<ChitEntity>>

    @Query("SELECT * FROM chit_payments ORDER BY paidAt DESC, id DESC")
    fun observePayments(): Flow<List<ChitPaymentEntity>>

    @Query("SELECT * FROM chit_members ORDER BY chitId, id")
    fun observeMembers(): Flow<List<ChitMemberEntity>>

    @Insert
    suspend fun addChit(chit: ChitEntity): Long

    @Update
    suspend fun updateChit(chit: ChitEntity)

    @Query("DELETE FROM chit_members WHERE chitId = :chitId")
    suspend fun deleteMembersForChit(chitId: Long)

    @Insert
    suspend fun addMembers(members: List<ChitMemberEntity>)

    @Insert suspend fun insertChits(chits: List<ChitEntity>)
    @Insert suspend fun insertPayments(payments: List<ChitPaymentEntity>)
    @Insert suspend fun insertMembers(members: List<ChitMemberEntity>)
    @Query("SELECT * FROM chits ORDER BY id") suspend fun allChits(): List<ChitEntity>
    @Query("SELECT * FROM chit_payments ORDER BY id") suspend fun allPayments(): List<ChitPaymentEntity>
    @Query("SELECT * FROM chit_members ORDER BY id") suspend fun allMembers(): List<ChitMemberEntity>
    @Query("DELETE FROM chit_payments") suspend fun clearPayments()
    @Query("DELETE FROM chit_members") suspend fun clearMembers()
    @Query("DELETE FROM chits") suspend fun clearChits()

    @Query("DELETE FROM chit_payments WHERE chitId = :chitId")
    suspend fun deletePaymentsForChit(chitId: Long)

    @Query("DELETE FROM chits WHERE id = :chitId")
    suspend fun deleteChit(chitId: Long)

    @Insert
    suspend fun addPayment(payment: ChitPaymentEntity)

    @Query("DELETE FROM chit_payments WHERE id = :paymentId")
    suspend fun deletePayment(paymentId: Long)
}

@Database(entities = [ChitEntity::class, ChitPaymentEntity::class, ChitMemberEntity::class], version = 2, exportSchema = false)
abstract class ChitDatabase : RoomDatabase() {
    abstract fun chitDao(): ChitDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS chit_members (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, chitId INTEGER NOT NULL, memberName TEXT NOT NULL, liftedInCycle INTEGER)")
            }
        }

        @Volatile private var INSTANCE: ChitDatabase? = null

        fun get(context: Context): ChitDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChitDatabase::class.java,
                    "pranika_chits.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}
