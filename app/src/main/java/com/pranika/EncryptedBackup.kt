package com.pranika

import android.content.Context
import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.room.withTransaction
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Local encrypted backup storage. The AES key is held in Android Keystore and is
 * not written alongside the backup file.
 */
object EncryptedBackup {
    private const val KEY_ALIAS = "lendora_backup_aes_v1"
    private val MAGIC = "LENDORA1".toByteArray(Charsets.US_ASCII)
    private const val IV_LENGTH = 12

    fun encrypt(plainText: String): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return MAGIC + cipher.iv + encrypted
    }

    fun decrypt(bytes: ByteArray): String {
        if (!isEncrypted(bytes)) {
            // Preserve compatibility with older user-created JSON backups.
            return bytes.toString(Charsets.UTF_8)
        }
        if (bytes.size <= MAGIC.size + IV_LENGTH) throw IOException("Encrypted backup is incomplete")
        val iv = bytes.copyOfRange(MAGIC.size, MAGIC.size + IV_LENGTH)
        val encrypted = bytes.copyOfRange(MAGIC.size + IV_LENGTH, bytes.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        try {
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            return cipher.doFinal(encrypted).toString(Charsets.UTF_8)
        } catch (e: Exception) {
            throw IOException(
                "This encrypted backup cannot be opened with this installation's key. If this is from a reinstall or another phone, choose the portable Lendora-Data.json backup from the previous installation backup location instead.",
                e
            )
        }
    }

    fun isEncrypted(bytes: ByteArray): Boolean =
        bytes.size >= MAGIC.size && bytes.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)

    fun automaticBackupFile(context: Context): File {
        // Mirrors WhatsApp's Android/media/<package>/<app>/... folder pattern.
        val root = context.externalMediaDirs.firstOrNull()
            ?: context.getExternalFilesDir(null)
            ?: context.filesDir
        return File(root, "Lendora/backup/Lendora-Backup.lendora")
    }

    fun writeAutomatic(context: Context, plainText: String): File {
        val target = automaticBackupFile(context)
        target.parentFile?.mkdirs()
        val temporary = File(target.parentFile, target.name + ".tmp")
        temporary.writeBytes(encrypt(plainText))
        if (target.exists() && !target.delete()) throw IOException("Could not replace previous backup")
        if (!temporary.renameTo(target)) {
            temporary.copyTo(target, overwrite = true)
            temporary.delete()
        }
        return target
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }
}

internal suspend fun createBackupJson(dao: LoanDao, chitDao: ChitDao): String {
 val root=JSONObject()
 val loans=JSONArray();dao.allLoans().forEach{v->loans.put(JSONObject().put("id",v.id).put("personName",v.personName).put("personName2",v.personName2).put("personName3",v.personName3).put("direction",v.direction).put("principal",v.principal).put("monthlyRate",v.monthlyRate).put("startDate",v.startDate).put("dueDate",v.dueDate?:JSONObject.NULL).put("note",v.note))}
 val payments=JSONArray();dao.allPayments().forEach{v->payments.put(JSONObject().put("id",v.id).put("loanId",v.loanId).put("amount",v.amount).put("paidAt",v.paidAt).put("note",v.note).put("paymentMethod",v.paymentMethod).put("referenceNumber",v.referenceNumber))}
 val paddy=JSONArray();dao.allSeasonPaddy().forEach{v->paddy.put(JSONObject().put("id",v.id).put("seasonName",v.seasonName).put("farmerName",v.farmerName).put("paddyVariety",v.paddyVariety).put("storageLocation",v.storageLocation).put("cuttingPerBagKg",v.cuttingPerBagKg?:JSONObject.NULL).put("cuttingPerQuintalKg",v.cuttingPerQuintalKg?:JSONObject.NULL).put("bags",v.bags).put("kgPerBag",v.kgPerBag).put("ratePerQuintal",v.ratePerQuintal).put("paidAmount",v.paidAmount).put("recordedAt",v.recordedAt).put("notes",v.notes))}
 val chits=JSONArray();chitDao.allChits().forEach{v->chits.put(JSONObject().put("id",v.id).put("personName",v.personName).put("memberCount",v.memberCount).put("actualAmount",v.actualAmount).put("interestAmount",v.interestAmount).put("cycle",v.cycle).put("startDate",v.startDate).put("notes",v.notes))}
 val chitPayments=JSONArray();chitDao.allPayments().forEach{v->chitPayments.put(JSONObject().put("id",v.id).put("chitId",v.chitId).put("amount",v.amount).put("paidAt",v.paidAt).put("note",v.note))}
 val members=JSONArray();chitDao.allMembers().forEach{v->members.put(JSONObject().put("id",v.id).put("chitId",v.chitId).put("memberName",v.memberName).put("liftedInCycle",v.liftedInCycle?:JSONObject.NULL))}
 root.put("formatVersion",4).put("exportedAt",System.currentTimeMillis()).put("loans",loans).put("payments",payments).put("seasonPaddy",paddy).put("chits",chits).put("chitPayments",chitPayments).put("chitMembers",members)
 root.put("integrityChecksum",backupChecksum(root.toString()));return root.toString(2)
}

private fun backupChecksum(payload: String): String =
    java.security.MessageDigest.getInstance("SHA-256")
        .digest(payload.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }


/**
 * Portable automatic snapshot in shared Android/media storage.
 *
 * This copy is intentionally JSON so a fresh installation can recover it after the
 * Android Keystore key from a previous installation is gone. It contains personal
 * financial information and is therefore readable by anyone who can access the file.
 */
object DurableBackup {
    private const val BACKUP_NAME = "Pranika-Data.json"
    private const val RELATIVE_PATH = "Download/Pranika/Backup/"
    private const val LEGACY_BACKUP_NAME = "Lendora-Data.json"
    private const val LEGACY_RELATIVE_PATH = "Download/FundNiti/Backup/"

    // Android 10+ uses shared Downloads storage so the file is not removed with the app.
    // Older Android versions retain the previous app-specific fallback.
    fun automaticBackupFile(context: Context): File {
        val root = context.externalMediaDirs.firstOrNull()
            ?: throw IOException("Shared storage is unavailable on this device")
        return File(root, "Lendora/backup/$BACKUP_NAME")
    }

    private fun findSharedBackup(context: Context, backupName: String = BACKUP_NAME, relativePath: String = RELATIVE_PATH): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Downloads._ID)
        val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ? AND ${MediaStore.Downloads.RELATIVE_PATH} = ?"
        context.contentResolver.query(collection, projection, selection, arrayOf(backupName, relativePath), null)?.use { cursor ->
            var first: Uri? = null
            val duplicates = mutableListOf<Uri>()
            while (cursor.moveToNext()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID))
                val item = Uri.withAppendedPath(collection, id.toString())
                if (first == null) first = item else duplicates.add(item)
            }
            duplicates.forEach { runCatching { context.contentResolver.delete(it, null, null) } }
            if (first != null) return first
        }
        return null
    }

    private fun readShared(context: Context): String? {
        val current = findSharedBackup(context)
        val legacy = if (current == null) findSharedBackup(context, LEGACY_BACKUP_NAME, LEGACY_RELATIVE_PATH) else null
        val uri = current ?: legacy ?: return null
        return context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
    }

    private fun countRecords(json: String): Pair<Int, Int> {
        val root = JSONObject(json)
        return (root.optJSONArray("loans")?.length() ?: 0) to
            (root.optJSONArray("payments")?.length() ?: 0)
    }

    fun writeAutomatic(context: Context, plainText: String): Uri {
        val root = try { JSONObject(plainText) } catch (e: Exception) {
            throw IOException("Backup data is invalid. The previous backup was kept unchanged.", e)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val existing = findSharedBackup(context)
            val uri = existing ?: resolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, BACKUP_NAME)
                    put(MediaStore.Downloads.MIME_TYPE, "application/json")
                    put(MediaStore.Downloads.RELATIVE_PATH, RELATIVE_PATH)
                }
            ) ?: throw IOException("Could not create Download/Pranika/Backup folder")
            try {
                resolver.openOutputStream(uri, "wt")?.bufferedWriter(Charsets.UTF_8)?.use { writer ->
                    writer.write(plainText)
                    writer.flush()
                } ?: throw IOException("Could not write the shared backup file")
            } catch (e: Exception) {
                if (existing == null) runCatching { resolver.delete(uri, null, null) }
                throw e
            }
            return uri
        }

        val target = automaticBackupFile(context)
        val parent = target.parentFile ?: throw IOException("Backup folder is unavailable")
        if (!parent.exists() && !parent.mkdirs()) throw IOException("Could not create the backup folder")
        val temporary = File(parent, target.name + ".tmp")
        temporary.outputStream().bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write(plainText)
            writer.flush()
        }
        if (!temporary.renameTo(target)) {
            temporary.copyTo(target, overwrite = true)
            temporary.delete()
        }
        return Uri.fromFile(target)
    }

    fun readAutomatic(context: Context): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            readShared(context)?.let { return it }
            // Migrate a previous app-specific backup into shared Downloads on first run after update.
            val legacy = runCatching {
                val file = automaticBackupFile(context)
                if (file.isFile && file.length() > 0L) file.readText(Charsets.UTF_8) else null
            }.getOrNull()
            if (legacy != null) {
                runCatching { writeAutomatic(context, legacy) }
                return legacy
            }
            return null
        }
        val file = automaticBackupFile(context)
        return if (file.isFile && file.length() > 0L) file.readText(Charsets.UTF_8) else null
    }
}

internal suspend fun restoreBackupJson(db:LoanDatabase,dao:LoanDao,chitDb:ChitDatabase,chitDao:ChitDao,text:String){
 val root=try{JSONObject(text.trim().removePrefix("\uFEFF").trim())}catch(e:Exception){throw IOException("This file is not a readable Pranika backup.",e)}
 val expected=root.optString("integrityChecksum","");if(expected.isNotBlank()){root.remove("integrityChecksum");val actual=backupChecksum(root.toString());if(!java.security.MessageDigest.isEqual(expected.toByteArray(Charsets.US_ASCII),actual.toByteArray(Charsets.US_ASCII)))throw IOException("Backup integrity check failed. No data was changed.")}
 val loans=root.optJSONArray("loans")?:root.optJSONArray("loanRecords")?:throw IOException("Backup is missing its loans list.")
 val pays=root.optJSONArray("payments")?:root.optJSONArray("repayments")?:JSONArray();val paddy=root.optJSONArray("seasonPaddy")?:JSONArray()
 val chits=root.optJSONArray("chits")?:JSONArray();val cpays=root.optJSONArray("chitPayments")?:JSONArray();val members=root.optJSONArray("chitMembers")?:JSONArray()
 for(i in 0 until loans.length()){val o=loans.optJSONObject(i)?:throw IOException("Damaged loan ${i+1}.");if(!o.has("id")||!o.has("personName")||!o.has("principal")||!o.has("startDate"))throw IOException("Incomplete loan ${i+1}.")}
 for(i in 0 until pays.length()){val o=pays.optJSONObject(i)?:throw IOException("Damaged loan payment ${i+1}.");if(!o.has("loanId")||!o.has("amount")||!o.has("paidAt"))throw IOException("Incomplete loan payment ${i+1}.")}
 for(i in 0 until paddy.length()){val o=paddy.optJSONObject(i)?:throw IOException("Damaged paddy record ${i+1}.");if(o.optString("seasonName").isBlank()||o.optString("farmerName").isBlank()||o.optInt("bags")<1)throw IOException("Incomplete paddy record ${i+1}.")}
 val ids=mutableSetOf<Long>()
 for(i in 0 until chits.length()){val o=chits.optJSONObject(i)?:throw IOException("Damaged chit ${i+1}.");if(!o.has("id")||o.optString("personName").isBlank()||o.optInt("memberCount")<1||!o.has("actualAmount")||!o.has("interestAmount")||o.optString("cycle").isBlank()||!o.has("startDate"))throw IOException("Incomplete chit ${i+1}.");if(!ids.add(o.getLong("id")))throw IOException("Duplicate chit IDs.")}
 for(i in 0 until cpays.length()){val o=cpays.optJSONObject(i)?:throw IOException("Damaged chit payment ${i+1}.");if(!o.has("id")||!o.has("chitId")||!o.has("amount")||!o.has("paidAt")||o.getLong("chitId") !in ids)throw IOException("Invalid chit payment ${i+1}.")}
 for(i in 0 until members.length()){val o=members.optJSONObject(i)?:throw IOException("Damaged chit member ${i+1}.");if(!o.has("id")||!o.has("chitId")||o.optString("memberName").isBlank()||o.getLong("chitId") !in ids)throw IOException("Invalid chit member ${i+1}.")}
 db.withTransaction{dao.clearPayments();dao.clearLoans();dao.allSeasonPaddy().forEach{dao.deleteSeasonPaddy(it.id)}
  val remap=mutableMapOf<Long,Long>();for(i in 0 until loans.length()){val o=loans.getJSONObject(i);val due=o.opt("dueDate");val id=dao.addLoan(LoanEntity(personName=o.getString("personName"),personName2=o.optString("personName2",""),personName3=o.optString("personName3",""),direction=o.optString("direction","LENT"),principal=o.getDouble("principal"),monthlyRate=o.optDouble("monthlyRate",0.0),startDate=o.getLong("startDate"),dueDate=if(due==null||due==JSONObject.NULL)null else(due as Number).toLong(),note=o.optString("note","")));remap[o.getLong("id")]=id}
  for(i in 0 until pays.length()){val o=pays.getJSONObject(i);val id=remap[o.getLong("loanId")]?:continue;dao.addPayment(PaymentEntity(loanId=id,amount=o.getDouble("amount"),paidAt=o.getLong("paidAt"),note=o.optString("note",""),paymentMethod=o.optString("paymentMethod","Cash"),referenceNumber=o.optString("referenceNumber","")))}
  for(i in 0 until paddy.length()){val o=paddy.getJSONObject(i);dao.addSeasonPaddy(SeasonPaddyEntity(seasonName=o.getString("seasonName"),farmerName=o.getString("farmerName"),paddyVariety=o.optString("paddyVariety",""),storageLocation=o.optString("storageLocation",""),cuttingPerBagKg=o.optDouble("cuttingPerBagKg").takeIf{o.has("cuttingPerBagKg")&&!o.isNull("cuttingPerBagKg")},cuttingPerQuintalKg=o.optDouble("cuttingPerQuintalKg").takeIf{o.has("cuttingPerQuintalKg")&&!o.isNull("cuttingPerQuintalKg")},bags=o.getInt("bags"),kgPerBag=o.optDouble("kgPerBag",75.0),ratePerQuintal=o.optDouble("ratePerQuintal",0.0),paidAmount=o.optDouble("paidAmount",0.0),recordedAt=o.optLong("recordedAt",System.currentTimeMillis()),notes=o.optString("notes","")))}
 }
 chitDb.withTransaction{chitDao.clearPayments();chitDao.clearMembers();chitDao.clearChits()
  if(chits.length()>0)chitDao.insertChits((0 until chits.length()).map{i->val o=chits.getJSONObject(i);ChitEntity(id=o.getLong("id"),personName=o.getString("personName"),memberCount=o.getInt("memberCount"),actualAmount=o.getDouble("actualAmount"),interestAmount=o.getDouble("interestAmount"),cycle=o.getString("cycle"),startDate=o.getLong("startDate"),notes=o.optString("notes",""))})
  if(cpays.length()>0)chitDao.insertPayments((0 until cpays.length()).map{i->val o=cpays.getJSONObject(i);ChitPaymentEntity(id=o.getLong("id"),chitId=o.getLong("chitId"),amount=o.getDouble("amount"),paidAt=o.getLong("paidAt"),note=o.optString("note",""))})
  if(members.length()>0)chitDao.insertMembers((0 until members.length()).map{i->val o=members.getJSONObject(i);ChitMemberEntity(id=o.getLong("id"),chitId=o.getLong("chitId"),memberName=o.getString("memberName"),liftedInCycle=if(!o.has("liftedInCycle")||o.isNull("liftedInCycle"))null else o.getInt("liftedInCycle"))})
 }
}

/**
 * Refreshes the durable snapshot after a database mutation. Backup I/O is isolated
 * from the UI dispatcher and failures are returned instead of escaping the save
 * coroutine. A successful Room write is never reported as a failed record save
 * merely because shared storage is unavailable.
 */
internal suspend fun refreshAutomaticBackup(context: Context, dao: LoanDao, chitDao: ChitDao): Result<Unit> =
    withContext(Dispatchers.IO) {
        runCatching {
            DurableBackup.writeAutomatic(context, createBackupJson(dao, chitDao))
            Unit
        }
    }
