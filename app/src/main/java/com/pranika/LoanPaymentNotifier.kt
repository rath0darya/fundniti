package com.pranika

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.DateFormat
import java.util.Date
import java.util.Locale

internal object LoanPaymentNotifier {
    private const val CHANNEL_ID = "loan_payment_activity"

    fun show(context: Context, loan: LoanEntity, payment: PaymentEntity, remainingBalance: Double) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Loan payment activity", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Confirmation when a loan payment is recorded in PRANITHYA"
                }
            )
        }
        val person = listOf(loan.personName, loan.personName2, loan.personName3)
            .filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Loan record" }
        val action = if (loan.direction == "LENT") "Repayment received" else "Payment recorded"
        val body = "$action for $person. Amount: ${notificationMoney(payment.amount)}. Remaining balance: ${notificationMoney(remainingBalance)}."
        val openApp = PendingIntent.getActivity(
            context, payment.id.toInt(),
            Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Loan payment saved")
            .setContentText("$action · ${notificationMoney(payment.amount)}")
            .setStyle(NotificationCompat.BigTextStyle().bigText("$body\n${notificationDate(payment.paidAt)} · ${payment.paymentMethod}"))
            .setContentIntent(openApp)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        try {
            if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                NotificationManagerCompat.from(context).notify(payment.id.toInt(), notification)
            }
        } catch (_: SecurityException) {
            // The payment remains saved if permission is revoked while the app is running.
        }
    }
}

private fun notificationMoney(value: Double): String {
    val symbols = DecimalFormatSymbols(Locale("en", "IN")).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
        currencySymbol = "₹"
    }
    return DecimalFormat("₹#,##,##0.00", symbols).format(value.coerceAtLeast(0.0))
}

private fun notificationDate(timestamp: Long): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(Date(timestamp))
