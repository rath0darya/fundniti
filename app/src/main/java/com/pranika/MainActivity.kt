package com.pranika

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.content.ClipData
import android.os.Build
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.room.withTransaction
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Switch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.withTransaction
import androidx.core.content.ContextCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import androidx.work.ExistingWorkPolicy
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.DateFormat
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Date
import java.util.Locale
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.Period
import java.time.temporal.ChronoUnit

internal object PranithyaLanguage { var current by mutableStateOf("en") }
internal fun uiText(source: String): String =
    PranithyaTranslationEngine.text(source, PranithyaLanguage.current)


private enum class AppPage(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Filled.Home),
    Loans("Loans", Icons.Filled.AccountBalance),
    Paddy("Paddy", Icons.Filled.BarChart),
    Chits("Chits", Icons.Filled.Payments),
    People("People", Icons.Filled.People),
    Calculators("Calculators", Icons.Filled.Calculate),
    Statistics("Stats", Icons.Filled.BarChart),
    Backup("Backup", Icons.Filled.Settings),
    Settings("Settings", Icons.Filled.Settings)
}

class MainActivity : androidx.fragment.app.FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PranikaApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PranikaApp() {
    val context = LocalContext.current
    PranithyaTranslationEngine.initialize(context)
    val preferences = remember { context.getSharedPreferences("pranika_settings", android.content.Context.MODE_PRIVATE) }
    var appLanguage by remember { mutableStateOf(preferences.getString("app_language", "en") ?: "en") }
    var pinConfigured by remember { mutableStateOf(preferences.contains("pin_hash")) }
    var appLocked by remember { mutableStateOf(preferences.contains("pin_hash")) }
    var fingerprintEnabled by remember { mutableStateOf(preferences.getBoolean("fingerprint_enabled", true)) }
    var fingerprintFailures by remember { mutableStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, pinConfigured) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && pinConfigured) appLocked = true
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val darkTheme = true
    val appColorScheme = androidx.compose.material3.darkColorScheme(
        primary = PranikaPalette.amber, onPrimary = PranikaPalette.background,
        primaryContainer = Color(0xFF2A2118), onPrimaryContainer = PranikaPalette.text,
        secondary = PranikaPalette.teal, onSecondary = PranikaPalette.text,
        secondaryContainer = Color(0xFF172427), onSecondaryContainer = PranikaPalette.text,
        tertiary = PranikaPalette.positive, onTertiary = PranikaPalette.background,
        background = PranikaPalette.background, onBackground = PranikaPalette.text,
        surface = PranikaPalette.elevated, onSurface = PranikaPalette.text,
        surfaceVariant = PranikaPalette.raised, onSurfaceVariant = PranikaPalette.secondaryText,
        outline = PranikaPalette.hairline, outlineVariant = PranikaPalette.hairline,
        error = PranikaPalette.negative, onError = PranikaPalette.background
    )
    val db = remember { LoanDatabase.get(context) }
    val dao = db.loanDao()
    val loanRows by dao.observeLoans().collectAsState(initial = null as List<LoanEntity>?)
    val paymentRows by dao.observePayments().collectAsState(initial = null as List<PaymentEntity>?)
    val paddyRows by dao.observeSeasonPaddy().collectAsState(initial = null as List<SeasonPaddyEntity>?)
    val chitDatabase = remember { ChitDatabase.get(context) }
    val chitDao = chitDatabase.chitDao()
    val chitRows by chitDao.observeChits().collectAsState(initial = null as List<ChitEntity>?)
    val chitPaymentRows by chitDao.observePayments().collectAsState(initial = null as List<ChitPaymentEntity>?)
    val chitMemberRows by chitDao.observeMembers().collectAsState(initial = null as List<ChitMemberEntity>?)
    val dataReady = loanRows != null && paymentRows != null && paddyRows != null &&
        chitRows != null && chitPaymentRows != null && chitMemberRows != null
    val loans = loanRows.orEmpty()
    val payments = paymentRows.orEmpty()
    val paddyRecords = paddyRows.orEmpty()
    val chits = chitRows.orEmpty()
    val chitPayments = chitPaymentRows.orEmpty()
    val chitMembers = chitMemberRows.orEmpty()
    val scope = rememberCoroutineScope()
    var page by rememberSaveable { mutableStateOf(AppPage.Home) }
    var showExitConfirmation by remember { mutableStateOf(false) }
    var showAddLoan by remember { mutableStateOf(false) }
    var editLoan by remember { mutableStateOf<LoanEntity?>(null) }
    var paymentFor by remember { mutableStateOf<LoanEntity?>(null) }
    var editingPayment by remember { mutableStateOf<PaymentEntity?>(null) }
    var reopenStatementAfterPayment by remember { mutableStateOf(false) }
    var deleteConfirmPayment by remember { mutableStateOf<PaymentEntity?>(null) }
    var detailLoan by remember { mutableStateOf<LoanEntity?>(null) }
    var deleteConfirmLoan by remember { mutableStateOf<LoanEntity?>(null) }
    var confirmLoanDeleteFinal by remember { mutableStateOf(false) }
    var confirmPaymentDeleteFinal by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    BackHandler(enabled = !appLocked) {
        when {
            deleteConfirmPayment != null -> { deleteConfirmPayment = null; confirmPaymentDeleteFinal = false }
            deleteConfirmLoan != null -> { deleteConfirmLoan = null; confirmLoanDeleteFinal = false }
            editingPayment != null -> editingPayment = null
            paymentFor != null -> paymentFor = null
            showAddLoan || editLoan != null -> { showAddLoan = false; editLoan = null }
            detailLoan != null -> detailLoan = null
            page in listOf(AppPage.Calculators, AppPage.Statistics, AppPage.Backup) -> page = AppPage.Settings
            page == AppPage.Settings -> page = AppPage.Home
            page != AppPage.Home -> page = AppPage.Home
            else -> showExitConfirmation = true
        }
    }
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    var backupStatus by remember { mutableStateOf("Device backup will be checked automatically.") }
    var restoreCandidate by remember { mutableStateOf<String?>(null) }
    var autoUpdateChecks by remember { mutableStateOf(preferences.getBoolean("auto_update_checks", true)) }
    var availableUpdate by remember { mutableStateOf<AppUpdateRelease?>(null) }
    var updateStatus by remember { mutableStateOf("Automatic update checks are enabled.") }
    var checkingForUpdate by remember { mutableStateOf(false) }
    var downloadingUpdate by remember { mutableStateOf(false) }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        AppUpdateManager.configureAutomaticChecks(context, autoUpdateChecks)
    }

    // Restore the saved language and ensure its offline model is prepared after every app start.
    LaunchedEffect(appLanguage) {
        PranithyaLanguage.current = appLanguage
        if (appLanguage == "te") {
            TeluguModelDownloadWorker.enqueue(context)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        if (uri != null) scope.launch {
            try {
                val json = createBackupJson(dao, chitDao)
                val encrypted = EncryptedBackup.encrypt(json)
                context.contentResolver.openOutputStream(uri)?.use { it.write(encrypted) }
                    ?: error("Could not write the backup file")
                snackbarHostState.showSnackbar("Encrypted backup saved")

            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Backup failed: ${e.localizedMessage ?: "unknown error"}")
            }
        }
    }
    val portableBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) scope.launch {
            runCatching {
                val json = createBackupJson(dao, chitDao)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")?.bufferedWriter(Charsets.UTF_8)?.use { it.write(json) }
                        ?: error("Could not write the backup file")
                }
                backupStatus = "Portable backup saved. Choose Google Drive in the file picker to store it there."
            }.onFailure { backupStatus = "Backup failed: ${it.localizedMessage ?: "storage unavailable"}" }
            snackbarHostState.showSnackbar(backupStatus)
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) scope.launch {
            try {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?.let { EncryptedBackup.decrypt(it) }
                        ?: error("Could not read the selected file")
                }
                restoreBackupJson(db, dao, chitDatabase, chitDao, text)
                refreshAutomaticBackup(context, dao, chitDao)
                backupStatus = "Restored loans, repayments, paddy, ${chitDao.allChits().size} chits, ${chitDao.allMembers().size} members and ${chitDao.allPayments().size} chit payments. Device backup refreshed."
                snackbarHostState.showSnackbar("Backup restored and Android folder copy refreshed")
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Restore failed: ${e.localizedMessage ?: "invalid backup"}")
            }
        }
    }

    // Recover the shared Android/media copy on a fresh installation before replacing it.
    LaunchedEffect(Unit) {
        try {
            backupStatus = withContext(Dispatchers.IO) {
                val existingLoans = dao.allLoans()
                val existingPayments = dao.allPayments()
                val existingPaddy = dao.allSeasonPaddy()
                val existingChits = chitDao.allChits(); val existingChitPayments = chitDao.allPayments(); val existingMembers = chitDao.allMembers()
                val hasLocalData = existingLoans.isNotEmpty() || existingPayments.isNotEmpty() || existingPaddy.isNotEmpty() || existingChits.isNotEmpty() || existingChitPayments.isNotEmpty() || existingMembers.isNotEmpty()
                val status = if (!hasLocalData) {
                    val saved = DurableBackup.readAutomatic(context)
                    if (saved != null) {
                        restoreCandidate = saved
                        "A backup was found. Choose whether to load it into this app."
                    } else {
                        "No existing backup was found yet."
                    }
                } else {
                    "Found ${existingLoans.size} loans, ${existingPayments.size} repayments and ${existingPaddy.size} paddy records on this device."
                }
                if (hasLocalData) {
                    refreshAutomaticBackup(context, dao, chitDao)
                }
                status
            }
        } catch (e: Exception) {
            backupStatus = "Device backup needs attention: ${e.localizedMessage ?: "storage unavailable"}"
        }
    }

    val paymentTotals = payments.groupBy { it.loanId }.mapValues { (_, list) -> list.sumOf { it.amount } }
    fun balance(loan: LoanEntity): Double =
        loanBalance(loan, payments.filter { it.loanId == loan.id }, System.currentTimeMillis()).totalDue
    val totalOutstanding = loans.sumOf { balance(it) }
    val totalPrincipal = loans.sumOf { it.principal }
    val totalPaid = payments.sumOf { it.amount }
    val monthlyInterest = loans.sumOf { it.principal * it.monthlyRate / 100.0 }

    SideEffect {
        val activity = context as? Activity
        activity?.window?.let { window ->
            window.statusBarColor = appColorScheme.background.toArgb()
            window.navigationBarColor = appColorScheme.background.toArgb()
            val bars = WindowInsetsControllerCompat(window, window.decorView)
            bars.isAppearanceLightStatusBars = !darkTheme
            bars.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    PranikaTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = PranikaPalette.background,
            topBar = {
                TopAppBar(
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                        containerColor = PranikaPalette.background
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(id = R.drawable.ic_app_logo),
                                contentDescription = "PRANITHYA logo",
                                modifier = Modifier.size(38.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(uiText("PRANITHYA"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleMedium)
                                Text(uiText(page.label), style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Box(Modifier.size(6.dp).clip(RoundedCornerShape(50)).background(PranikaPalette.amber))
                        }
                    },
                    actions = {}
                )
            },
            bottomBar = {
                Column {
                    val navItems = listOf(AppPage.Home, AppPage.Loans, AppPage.Paddy, AppPage.Chits, AppPage.Settings)
                    val selectedIndex = navItems.indexOfFirst { item ->
                        if (item == AppPage.Settings) page in listOf(AppPage.Settings, AppPage.Calculators, AppPage.Statistics, AppPage.Backup) else page == item
                    }.coerceAtLeast(0)
                    NavigationBar(containerColor = Color.Transparent) {
                        BoxWithConstraints(Modifier.fillMaxWidth().height(72.dp)) {
                            val itemWidth = maxWidth / navItems.size
                            val lensWidth = (itemWidth - 4.dp).coerceAtLeast(48.dp)
                            val lensOffset by animateDpAsState(
                                targetValue = itemWidth * selectedIndex + 2.dp,
                                animationSpec = spring(dampingRatio = 0.86f, stiffness = 520f),
                                label = "glass-lens-position"
                            )
                            Box(
                                Modifier.offset(x = lensOffset, y = 9.dp)
                                    .size(width = lensWidth, height = 54.dp)
                                    .clip(RoundedCornerShape(23.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.25f),
                                                Color.White.copy(alpha = 0.075f),
                                                Color.White.copy(alpha = 0.16f)
                                            )
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.38f), RoundedCornerShape(23.dp))
                            ) {
                                Box(
                                    Modifier.align(Alignment.TopCenter).padding(top = 1.dp)
                                        .width(29.dp).height(1.dp)
                                        .background(Color.White.copy(alpha = 0.72f), RoundedCornerShape(50))
                                )
                                Box(
                                    Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp)
                                        .fillMaxWidth(0.58f).height(1.dp)
                                        .background(PranikaPalette.amber.copy(alpha = 0.24f), RoundedCornerShape(50))
                                )
                            }
                            Row(Modifier.fillMaxSize()) {
                                navItems.forEachIndexed { index, item ->
                                    val selected = index == selectedIndex
                                    val lensFocus by animateFloatAsState(
                                        targetValue = if (selected) 1f else 0f,
                                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 520f),
                                        label = "glass-icon-refraction"
                                    )
                                    Box(
                                        Modifier.weight(1f).fillMaxHeight()
                                            .clickable { page = item },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                item.icon,
                                                contentDescription = item.label,
                                                tint = if (selected) PranikaPalette.amber else PranikaPalette.muted,
                                                modifier = Modifier.size(23.dp).graphicsLayer {
                                                    scaleX = 1f + 0.17f * lensFocus
                                                    scaleY = 1f - 0.11f * lensFocus
                                                    rotationZ = 2.4f * lensFocus
                                                }
                                            )
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                item.label,
                                                color = if (selected) PranikaPalette.amber else PranikaPalette.muted,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.width(itemWidth - 12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (page == AppPage.Home || page == AppPage.Loans) {
                    FloatingActionButton(
                        onClick = { showAddLoan = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add a new loan")
                    }
                }
            }
        ) { padding ->
            Crossfade(
                targetState = dataReady,
                animationSpec = tween(durationMillis = 200),
                label = "initial-card-skeleton-crossfade"
            ) { ready ->
                if (!ready) {
                    PranikaLoadingSkeleton(Modifier.padding(padding), page)
                } else when (page) {
                AppPage.Home -> DashboardScreen(
                    Modifier.padding(padding), loans, totalOutstanding, totalPrincipal, totalPaid,
                    monthlyInterest, ::balance, { page = AppPage.Loans }, { detailLoan = it }, payments, paddyRecords, chits, chitPayments
                )
                AppPage.Loans -> LoansScreen(
                    Modifier.padding(padding), loans, ::balance, paymentTotals, payments, search, { search = it },
                    onAddPayment = { paymentFor = it }, onViewDetails = { detailLoan = it },
                    onEdit = { editLoan = it }, onDelete = { deleteConfirmLoan = it; confirmLoanDeleteFinal = false }
                )
                AppPage.People -> PeopleScreen(Modifier.padding(padding), loans, payments, ::balance)
                AppPage.Chits -> ChitsScreen(
                    modifier = Modifier.padding(padding),
                    chits = chits,
                    payments = chitPayments,
                    allMembers = chitMembers,
                    onSave = { chit, roster -> scope.launch {
                        chitDatabase.withTransaction { val chitId = if (chit.id == 0L) chitDao.addChit(chit) else { chitDao.updateChit(chit); chit.id }; chitDao.deleteMembersForChit(chitId); if (roster.isNotEmpty()) chitDao.addMembers(roster.map { it.copy(id = 0L, chitId = chitId) }) }
                        refreshAutomaticBackup(context, dao, chitDao)
                    } },
                    onDelete = { chit -> scope.launch { chitDatabase.withTransaction { chitDao.deletePaymentsForChit(chit.id); chitDao.deleteMembersForChit(chit.id); chitDao.deleteChit(chit.id) }; refreshAutomaticBackup(context, dao, chitDao) } },
                    onAddPayment = { payment -> scope.launch { chitDao.addPayment(payment); refreshAutomaticBackup(context, dao, chitDao) } },
                    onDeletePayment = { payment -> scope.launch { chitDao.deletePayment(payment.id); refreshAutomaticBackup(context, dao, chitDao) } }
                )
                AppPage.Calculators -> CalculatorsScreen(Modifier.padding(padding))
                AppPage.Statistics -> StatisticsScreen(
                    Modifier.padding(padding), loans, payments, ::balance, totalOutstanding, totalPrincipal, paddyRecords
                )
                AppPage.Paddy -> PaddySeasonScreen(
                    modifier = Modifier.padding(padding), records = paddyRecords,
                    onSave = { record -> scope.launch {
                        if (record.id == 0L) dao.addSeasonPaddy(record) else dao.updateSeasonPaddy(record)
                        refreshAutomaticBackup(context, dao, chitDao)
                    } },
                    onDelete = { record -> scope.launch {
                        dao.deleteSeasonPaddy(record.id)
                        refreshAutomaticBackup(context, dao, chitDao)
                    } }
                )
                AppPage.Settings -> MoreScreen(
                    modifier = Modifier.padding(padding),
                    appLanguage = appLanguage,
                    onLanguageChange = { selected ->
                        PranithyaLanguage.current = selected
                        appLanguage = selected
                        preferences.edit().putString("app_language", selected).apply()
                        if (selected == "te") TeluguModelDownloadWorker.enqueue(context)
                    },
                    onNavigate = { destination -> page = destination },
                    autoUpdateChecks = autoUpdateChecks,
                    updateStatus = updateStatus,
                    updateAvailable = availableUpdate != null,
                    checkingForUpdate = checkingForUpdate,
                    downloadingUpdate = downloadingUpdate,
                    onAutoUpdateChecksChange = { enabled ->
                        autoUpdateChecks = enabled
                        preferences.edit().putBoolean("auto_update_checks", enabled).apply()
                        AppUpdateManager.configureAutomaticChecks(context, enabled)
                        updateStatus = if (enabled) "Automatic update checks are enabled." else "Automatic update checks are paused."
                    },
                    onCheckForUpdates = {
                        if (!checkingForUpdate && !downloadingUpdate) {
                            checkingForUpdate = true
                            updateStatus = "Checking GitHub Releases…"
                            scope.launch {
                                try {
                                    val release = withContext(Dispatchers.IO) { AppUpdateManager.findUpdate(context) }
                                    availableUpdate = release
                                    updateStatus = if (release == null) "PRANITHYA is up to date." else "Version ${release.versionName} is available."
                                } catch (error: Exception) {
                                    updateStatus = "Update check failed. Check your internet connection and try again."
                                } finally {
                                    checkingForUpdate = false
                                }
                            }
                        }
                    },
                    onInstallUpdate = {
                        val release = availableUpdate
                        if (release != null && !downloadingUpdate) {
                            downloadingUpdate = true
                            updateStatus = "Downloading version ${release.versionName}…"
                            scope.launch {
                                try {
                                    updateStatus = withContext(Dispatchers.IO) {
                                        AppUpdateManager.downloadAndInstall(context, release)
                                    }
                                } catch (error: Exception) {
                                    updateStatus = "Update download failed. Please try again."
                                } finally {
                                    downloadingUpdate = false
                                }
                            }
                        }
                    }
                )
                AppPage.Backup -> BackupScreen(
                    Modifier.padding(padding),
                    pinConfigured = pinConfigured,
                    fingerprintEnabled = fingerprintEnabled,
                    onSetPin = { pin ->
                        val salt = java.util.UUID.randomUUID().toString()
                        preferences.edit().putString("pin_salt", salt).putString("pin_hash", hashAppPin(pin, salt)).apply()
                        pinConfigured = true
                        appLocked = false
                        snackbarHostState.currentSnackbarData?.dismiss()
                    },
                    onDisablePin = {
                        preferences.edit().remove("pin_hash").remove("pin_salt").putBoolean("fingerprint_enabled", false).apply()
                        pinConfigured = false
                        fingerprintEnabled = false
                        appLocked = false
                    },
                    onFingerprintChange = { enabled ->
                        fingerprintEnabled = enabled
                        preferences.edit().putBoolean("fingerprint_enabled", enabled).apply()
                    },
                    backupStatus = backupStatus,
                    onBackupNow = {
                        scope.launch {
                            try {
                                val result = withContext(Dispatchers.IO) {
                                    val json = createBackupJson(dao, chitDao)
                                    val file = DurableBackup.writeAutomatic(context, json)
                                    val root = JSONObject(json)
                                    Triple(file.toString(), root.getJSONArray("loans").length(), root.getJSONArray("payments").length() + (root.optJSONArray("seasonPaddy")?.length() ?: 0) + (root.optJSONArray("chits")?.length() ?: 0) + (root.optJSONArray("chitPayments")?.length() ?: 0) + (root.optJSONArray("chitMembers")?.length() ?: 0))
                                }
                                backupStatus = "Backup refreshed with ${result.second} loans and ${result.third} additional financial records, including Chits and their payment history. File: ${result.first}"
                                snackbarHostState.showSnackbar("All data backed up to the Android folder")
                            } catch (e: Exception) {
                                backupStatus = "Backup failed: ${e.localizedMessage ?: "storage unavailable"}"
                                snackbarHostState.showSnackbar(backupStatus)
                            }
                        }
                    },
                    onRecoverDeviceBackup = {
                        scope.launch {
                            try {
                                backupStatus = withContext(Dispatchers.IO) {
                                    val existingLoans = dao.allLoans()
                                    val existingPayments = dao.allPayments()
                                    val existingPaddy = dao.allSeasonPaddy()
                                    val existingChits = chitDao.allChits(); val existingChitPayments = chitDao.allPayments(); val existingMembers = chitDao.allMembers()
                                    if (existingLoans.isNotEmpty() || existingPayments.isNotEmpty() || existingPaddy.isNotEmpty() || existingChits.isNotEmpty() || existingChitPayments.isNotEmpty() || existingMembers.isNotEmpty()) {
                                        "Recovery skipped: this app already has ${existingLoans.size} loans, ${existingPayments.size} repayments and ${existingPaddy.size} paddy records. Current records were not replaced."
                                    } else {
                                        val saved = DurableBackup.readAutomatic(context)
                                            ?: error("No Android folder backup was found")
                                        restoreBackupJson(db, dao, chitDatabase, chitDao, saved)
                                        refreshAutomaticBackup(context, dao, chitDao)
                                        "Recovered ${dao.allLoans().size} loans, ${chitDao.allChits().size} chits, ${chitDao.allMembers().size} members and ${chitDao.allPayments().size} chit payments from the Android folder."
                                    }
                                }
                                snackbarHostState.showSnackbar(backupStatus)
                            } catch (e: Exception) {
                                backupStatus = "Recovery failed: ${e.localizedMessage ?: "backup unavailable"}"
                                snackbarHostState.showSnackbar(backupStatus)
                            }
                        }
                    },
                    onExport = { exportLauncher.launch("PRANITHYA-Backup.lendora") },
                    onExportPortable = { portableBackupLauncher.launch("PRANITHYA-Backup.json") },
                    onImport = { importLauncher.launch(arrayOf("application/octet-stream", "application/json", "text/*")) }
                )
                }
            }
        }
    }

    if (showAddLoan || editLoan != null) {
        val editing = editLoan
        LoanDialog(
            existing = editing,
            onDismiss = { showAddLoan = false; editLoan = null },
            onSave = { person1, person2, person3, direction, principal, rate, startDate, dueDays, note ->
                scope.launch {
                    val due = if (dueDays > 0) LocalDate.now().plusDays(dueDays.toLong())
                        .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() else null
                    val savedLoan = LoanEntity(
                        id = editing?.id ?: 0L,
                        personName = person1.trim(),
                        personName2 = person2.trim(),
                        personName3 = person3.trim(),
                        direction = direction,
                        principal = principal,
                        monthlyRate = rate,
                        startDate = startDate,
                        dueDate = due,
                        note = note.trim()
                    )
                    val savedId = if (editing == null) dao.addLoan(savedLoan) else {
                        dao.updateLoan(savedLoan)
                        editing.id
                    }
                    refreshAutomaticBackup(context, dao, chitDao)
                    if (due != null) {
                        val delay = (due - System.currentTimeMillis()).coerceAtLeast(0L)
                        val request = OneTimeWorkRequestBuilder<LoanReminderWorker>()
                            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                            .setInputData(workDataOf("loanId" to savedId, "personName" to listOf(person1.trim(), person2.trim(), person3.trim()).filter { it.isNotBlank() }.joinToString(" & ")))
                            .build()
                        WorkManager.getInstance(context).enqueueUniqueWork("loan_due_$savedId", ExistingWorkPolicy.REPLACE, request)
                    } else {
                        WorkManager.getInstance(context).cancelUniqueWork("loan_due_$savedId")
                    }
                    showAddLoan = false
                    editLoan = null
                    snackbarHostState.showSnackbar(if (editing == null) "Loan saved" else "Loan updated")
                }
            }
        )
    }
    paymentFor?.let { loan ->
        PaymentDialog(existing = null, onDismiss = {
            paymentFor = null
            if (reopenStatementAfterPayment) { detailLoan = loan; reopenStatementAfterPayment = false }
        }, onSave = { amount, paidAt, method, reference, note ->
            scope.launch {
                val newPayment = PaymentEntity(loanId = loan.id, amount = amount,
                    paidAt = paidAt, note = note.trim(), paymentMethod = method, referenceNumber = reference.trim())
                val paymentId = dao.addPayment(newPayment)
                val updatedBalance = loanBalance(
                    loan, dao.allPayments().filter { it.loanId == loan.id }, System.currentTimeMillis()
                ).totalDue
                LoanPaymentNotifier.show(context, loan, newPayment.copy(id = paymentId), updatedBalance)
                refreshAutomaticBackup(context, dao, chitDao)
                paymentFor = null
                if (reopenStatementAfterPayment) { detailLoan = loan; reopenStatementAfterPayment = false }
                snackbarHostState.showSnackbar("Payment recorded")
            }
        })
    }
    editingPayment?.let { payment ->
        PaymentDialog(existing = payment, onDismiss = { editingPayment = null }, onSave = { amount, paidAt, method, reference, note ->
            scope.launch {
                dao.updatePayment(payment.copy(amount = amount, paidAt = paidAt, paymentMethod = method,
                    referenceNumber = reference.trim(), note = note.trim()))
                refreshAutomaticBackup(context, dao, chitDao)
                editingPayment = null
                snackbarHostState.showSnackbar("Payment updated")
            }
        })
    }
    detailLoan?.let { loan ->
        val statementGroupKey = { item: LoanEntity ->
            listOf(item.personName, item.personName2, item.personName3)
                .map { it.trim().lowercase(Locale.ROOT) }
                .joinToString("\u001F") + "\u001E" + item.direction.trim().uppercase(Locale.ROOT)
        }
        val statementLoans = loans.filter { statementGroupKey(it) == statementGroupKey(loan) }
            .sortedByDescending { it.startDate }
        val statementLoanIds = statementLoans.map { it.id }.toSet()
        LoanDetailsDialog(
            loan, statementLoans, payments.filter { it.loanId in statementLoanIds }.sortedBy { it.paidAt },
            { item -> balance(item) }, balance(loan),
            onDismiss = { detailLoan = null },
            onRecordPayment = { reopenStatementAfterPayment = true; paymentFor = loan; detailLoan = null },
            onEditPayment = { editingPayment = it },
            onDeletePayment = { deleteConfirmPayment = it; confirmPaymentDeleteFinal = false }
        )
    }
    deleteConfirmPayment?.let { payment ->
        AlertDialog(
            onDismissRequest = { deleteConfirmPayment = null },
            title = { Text(uiText(if (confirmPaymentDeleteFinal) "Final check: delete payment?" else "Delete this payment?")) },
            text = { Text(uiText(if (confirmPaymentDeleteFinal) "This is the last confirmation. Delete ${money(payment.amount)} permanently? The outstanding balance will be recalculated." else "Are you sure you want to delete the payment of ${money(payment.amount)} recorded on ${formatDate(payment.paidAt)}?")) },
            confirmButton = { TextButton(onClick = {
                if (!confirmPaymentDeleteFinal) confirmPaymentDeleteFinal = true
                else scope.launch {
                    dao.deletePayment(payment.id)
                    refreshAutomaticBackup(context, dao, chitDao)
                    deleteConfirmPayment = null
                    confirmPaymentDeleteFinal = false
                    snackbarHostState.showSnackbar("Payment deleted and balance updated")
                }
            }) { Text(uiText(if (confirmPaymentDeleteFinal) "Delete permanently" else "Continue")) } },
            dismissButton = { TextButton(onClick = { deleteConfirmPayment = null; confirmPaymentDeleteFinal = false }) { Text(uiText("Cancel")) } }
        )
    }
    deleteConfirmLoan?.let { loan ->
        AlertDialog(
            onDismissRequest = { deleteConfirmLoan = null },
            title = { Text(uiText(if (confirmLoanDeleteFinal) "Final check: delete loan?" else "Delete this loan?")) },
            text = { Text(if (confirmLoanDeleteFinal) uiText("Final confirmation: permanently delete this loan and all its payment records? This cannot be undone.") else uiText("Are you sure you want to delete the loan for ") + listOf(loan.personName, loan.personName2, loan.personName3).filter { it.isNotBlank() }.joinToString(" → ") + uiText("? You will be asked one more time before it is deleted.")) },
            confirmButton = { TextButton(onClick = {
                if (!confirmLoanDeleteFinal) confirmLoanDeleteFinal = true
                else scope.launch {
                    dao.deletePaymentsForLoan(loan.id); dao.deleteLoan(loan.id)
                    refreshAutomaticBackup(context, dao, chitDao)
                    deleteConfirmLoan = null
                    confirmLoanDeleteFinal = false
                    snackbarHostState.showSnackbar("Loan and its payment records deleted")
                }
            }) { Text(uiText(if (confirmLoanDeleteFinal) "Delete permanently" else "Continue")) } },
            dismissButton = { TextButton(onClick = { deleteConfirmLoan = null; confirmLoanDeleteFinal = false }) { Text(uiText("Cancel")) } }
        )
    }
    restoreCandidate?.let { backup ->
        AlertDialog(
            onDismissRequest = { restoreCandidate = null },
            title = { Text(uiText("Backup found")) },
            text = { Text(uiText("A PRANITHYA backup is available. Load loans, paddy, chits, members and all payment history into this app now?")) },
            confirmButton = { TextButton(onClick = {
                scope.launch {
                    runCatching {
                        restoreBackupJson(db, dao, chitDatabase, chitDao, backup)
                        refreshAutomaticBackup(context, dao, chitDao)
                        backupStatus = "Backup loaded into the app. Future changes update the same backup file."
                        snackbarHostState.showSnackbar("Backup restored")
                    }.onFailure {
                        backupStatus = "Restore failed: ${it.localizedMessage ?: "invalid backup"}"
                        snackbarHostState.showSnackbar(backupStatus)
                    }
                    restoreCandidate = null
                }
            }) { Text(uiText("Load backup")) } },
            dismissButton = { TextButton(onClick = { restoreCandidate = null }) { Text(uiText("Not now")) } }
        )
    }
    if (showExitConfirmation) {
        AlertDialog(
            onDismissRequest = { showExitConfirmation = false },
            title = { Text(uiText("Close PRANITHYA?")) },
            text = { Text(uiText("Your saved records are safe. You can return to this screen anytime.")) },
            confirmButton = { TextButton(onClick = {
                showExitConfirmation = false
                (context as? Activity)?.finish()
            }) { Text(uiText("Close app")) } },
            dismissButton = { TextButton(onClick = { showExitConfirmation = false }) { Text(uiText("Stay")) } }
        )
    }
    if (pinConfigured && appLocked) {
        PinUnlockDialog(
            fingerprintEnabled = fingerprintEnabled,
            fingerprintFailures = fingerprintFailures,
            onUnlock = { pin ->
                val salt = preferences.getString("pin_salt", "") ?: ""
                val savedHash = preferences.getString("pin_hash", "") ?: ""
                if (hashAppPin(pin, salt) == savedHash) {
                    appLocked = false
                    fingerprintFailures = 0
                    true
                } else false
            },
            onFingerprintFailureCount = { fingerprintFailures = it },
            onFingerprint = {
                val activity = context as? androidx.fragment.app.FragmentActivity
                if (activity != null) requestFingerprintUnlock(
                    activity,
                    { appLocked = false; fingerprintFailures = 0 },
                    { count -> fingerprintFailures = maxOf(fingerprintFailures, count) },
                    { message ->
                        fingerprintFailures = 3
                        scope.launch { snackbarHostState.showSnackbar(message) }
                    }
                )
            }
        )
    }
}

private data class LoanReportLine(
    val label: String,
    val value: String,
    val section: Boolean = false,
    val tableCells: List<String>? = null,
    val tableHeader: Boolean = false
)

private fun loanReportLines(
    loan: LoanEntity,
    payments: List<PaymentEntity>,
    outstanding: Double,
    compactWithRegister: Boolean = false
): List<LoanReportLine> {
    val now = System.currentTimeMillis()
    val snapshot = loanBalance(loan, payments, now)
    val interest = snapshot.interestOutstanding
    val grossTotal = snapshot.totalDue
    val paid = payments.sumOf { it.amount }
    val start = Instant.ofEpochMilli(loan.startDate).atZone(ZoneId.systemDefault()).toLocalDate()
    val today = LocalDate.now()
    val end = if (today.isBefore(start)) start else today
    val period = Period.between(start, end)
    val months = period.years * 12 + period.months
    val rows = if (compactWithRegister) mutableListOf(
        LoanReportLine("Duration", "$months months, ${period.days} days (${ChronoUnit.DAYS.between(start, end)} days total)"),
        LoanReportLine("Total amount (principal + interest)", money(grossTotal)),
        LoanReportLine("Status", if (outstanding <= 0.009) "Fully paid" else "Still to be paid")
    ) else mutableListOf(
        LoanReportLine("People", listOf(loan.personName, loan.personName2, loan.personName3).filter { it.isNotBlank() }.joinToString(" → ").ifBlank { "Not specified" }),
        LoanReportLine("Loan direction", when (loan.direction) { "LENT" -> "You lent money"; "BORROWED_FOR_OTHER" -> "Borrowed for someone else"; else -> "You borrowed money" }),
        LoanReportLine("LOAN BREAKDOWN", "", true),
        LoanReportLine("Loan date", formatDate(loan.startDate)),
        LoanReportLine("Duration", "$months months, ${period.days} days (${ChronoUnit.DAYS.between(start, end)} days total)"),
        LoanReportLine("Outstanding principal", money(snapshot.principalOutstanding)),
        LoanReportLine("Interest rate", "${loan.monthlyRate}% per month"),
        LoanReportLine("Accrued interest", money(interest)),
        LoanReportLine("Total amount (principal + interest)", money(grossTotal)),
        LoanReportLine("Payments recorded", money(paid)),
        LoanReportLine("Amount still due", money(outstanding)),
        LoanReportLine("Status", if (outstanding <= 0.009) "Fully paid" else "Still to be paid")
    )
    loan.dueDate?.let { rows.add(LoanReportLine("Reminder date", formatDate(it))) }
    if (loan.note.isNotBlank()) rows.add(LoanReportLine("Loan notes", loan.note))
    rows.add(LoanReportLine("PAYMENT HISTORY  ·  ${payments.size} records", "", true))
    if (payments.isEmpty()) rows.add(LoanReportLine("Payments", "No payments recorded"))
    payments.forEachIndexed { index, payment ->
        val dateTime = formatDate(payment.paidAt) + " · " +
            DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(payment.paidAt))
        val details = buildList {
            add(money(payment.amount))
            add(payment.paymentMethod)
            if (payment.referenceNumber.isNotBlank()) {
                add((if (payment.paymentMethod == "UPI") "UTR: " else "Ref: ") + payment.referenceNumber)
            }
            if (payment.note.isNotBlank()) add("Note: " + payment.note)
        }.joinToString("  ·  ")
        rows.add(LoanReportLine("Payment ${index + 1} · $dateTime", details))
    }
    return rows.flatMap { row ->
        if (row.section || row.value.length <= 54) listOf(row)
        else row.value.chunked(54).mapIndexed { index, chunk ->
            LoanReportLine(if (index == 0) row.label else row.label + " (cont.)", chunk)
        }
    }
}

private fun shareLoanReport(context: android.content.Context, loans: List<LoanEntity>, payments: List<PaymentEntity>, balanceFor: (LoanEntity) -> Double, asPdf: Boolean) {
    val orderedLoans = loans.distinctBy { it.id }.sortedBy { it.startDate }
    val loanIds = orderedLoans.map { it.id }.toSet()
    val relatedPayments = payments.filter { it.loanId in loanIds }.sortedBy { it.paidAt }
    val snapshots = orderedLoans.associate { entry ->
        entry.id to loanBalance(entry, relatedPayments.filter { it.loanId == entry.id }, System.currentTimeMillis())
    }
    val principalTotal = snapshots.values.sumOf { it.principalOutstanding }
    val interestTotal = snapshots.values.sumOf { it.interestOutstanding }
    val grossTotal = principalTotal + interestTotal
    val outstanding = orderedLoans.sumOf(balanceFor)
    val paidTotal = relatedPayments.sumOf { it.amount }
    val people = orderedLoans.flatMap { listOf(it.personName, it.personName2, it.personName3) }.filter { it.isNotBlank() }.distinct()
    val rows = mutableListOf(
        LoanReportLine("COMBINED ACCOUNT SUMMARY", "", true),
        LoanReportLine("People covered", people.joinToString(" · ").ifBlank { "Not specified" }),
        LoanReportLine("Loan records included", orderedLoans.size.toString()),
        LoanReportLine("Total principal", money(principalTotal)),
        LoanReportLine("Accrued interest", money(interestTotal)),
        LoanReportLine("Total amount (principal + interest)", money(grossTotal)),
        LoanReportLine("Payments recorded", money(paidTotal)),
        LoanReportLine("Current amount due", money(outstanding)),
        LoanReportLine("Account status", if (outstanding <= 0.009) "Fully paid" else "Outstanding")
    )
    if (orderedLoans.size > 1) {
        rows.add(LoanReportLine("ALL LOAN RECORDS  ·  CONSOLIDATED REGISTER", "", true))
        rows.add(LoanReportLine(
            "",
            "",
            tableCells = listOf("#", "LOAN DATE", "PERSON / PARTIES", "DIRECTION", "PRINCIPAL", "RATE / MO", "INTEREST", "PAID", "BALANCE DUE"),
            tableHeader = true
        ))
        orderedLoans.forEachIndexed { index, entry ->
            val entryPaid = relatedPayments.filter { it.loanId == entry.id }.sumOf { it.amount }
            val entryInterest = snapshots[entry.id]?.interestOutstanding ?: 0.0
            val parties = listOf(entry.personName, entry.personName2, entry.personName3)
                .filter { it.isNotBlank() }.joinToString(" / ").ifBlank { "Not specified" }
            val direction = when (entry.direction) {
                "LENT" -> "Lent"
                "BORROWED_FOR_OTHER" -> "For other"
                else -> "Borrowed"
            }
            rows.add(LoanReportLine(
                "",
                "",
                tableCells = listOf(
                    (index + 1).toString(),
                    formatDate(entry.startDate),
                    parties,
                    direction,
                    money(snapshots[entry.id]?.principalOutstanding ?: entry.principal),
                    "${entry.monthlyRate}%",
                    money(entryInterest),
                    money(entryPaid),
                    money(balanceFor(entry))
                )
            ))
        }
    }
    orderedLoans.forEachIndexed { index, entry ->
        val entryPayments = relatedPayments.filter { it.loanId == entry.id }
        rows.add(LoanReportLine("LOAN RECORD ${index + 1}  ·  ID #${entry.id}", "", true))
        rows.addAll(loanReportLines(entry, entryPayments, balanceFor(entry), compactWithRegister = orderedLoans.size > 1))
    }
    val deepGreen = android.graphics.Color.rgb(8, 62, 47)
    val emerald = android.graphics.Color.rgb(8, 121, 90)
    val mint = android.graphics.Color.rgb(225, 244, 234)
    val gold = android.graphics.Color.rgb(234, 196, 111)
    val ink = android.graphics.Color.rgb(26, 44, 36)
    val muted = android.graphics.Color.rgb(91, 109, 98)
    val paper = android.graphics.Color.rgb(246, 249, 246)
    val white = android.graphics.Color.WHITE
    val width = 1200
    val headerHeight = 165f
    val summaryHeight = 180f
    val left = 52f
    val right = width - 52f
    val rowHeights = rows.map {
        when {
            it.tableHeader -> 44f
            it.tableCells != null -> 44f
            it.section -> 44f
            else -> 50f
        }
    }
    val rowHeight = rowHeights.sum()
    val imageHeight = (headerHeight + summaryHeight + rowHeight + 125f).toInt().coerceAtLeast(800)
    val bitmap = android.graphics.Bitmap.createBitmap(width, imageHeight, android.graphics.Bitmap.Config.ARGB_8888)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        fun drawHeader(canvas: android.graphics.Canvas, compact: Boolean = false) {
        paint.shader = android.graphics.LinearGradient(0f, 0f, width.toFloat(), headerHeight,
            intArrayOf(deepGreen, emerald), null, android.graphics.Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, paint)
        paint.shader = null
        paint.color = gold
        canvas.drawRoundRect(38f, 24f, 47f, 139f, 4f, 4f, paint)
        try {
            val logo = context.packageManager.getApplicationIcon(context.packageName)
            logo.setBounds(62, 34, 128, 100)
            logo.draw(canvas)
        } catch (_: Exception) {}
        paint.color = white
        paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        paint.textSize = 40f
        canvas.drawText("PRANITHYA", 150f, 66f, paint)
        paint.textSize = 19f
        paint.typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        canvas.drawText("LOAN ACCOUNT STATEMENT", 150f, 98f, paint)
        paint.color = android.graphics.Color.rgb(210, 233, 220)
        paint.textSize = 15f
        paint.typeface = android.graphics.Typeface.DEFAULT
        canvas.drawText(if (compact) "Private lending, clearly organised" else "A clear record of principal, interest and repayments", 62f, 139f, paint)
        paint.textAlign = android.graphics.Paint.Align.RIGHT
        paint.textSize = 15f
        canvas.drawText(formatDate(System.currentTimeMillis()), right, 30f, paint)
        paint.textAlign = android.graphics.Paint.Align.LEFT
    }

    fun drawSummary(canvas: android.graphics.Canvas, top: Float) {
        paint.color = white
        canvas.drawRoundRect(left, top, right, top + summaryHeight - 12f, 20f, 20f, paint)
        paint.color = muted
        paint.textSize = 15f
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        canvas.drawText("CURRENT AMOUNT DUE", left + 22f, top + 27f, paint)
        paint.color = deepGreen
        paint.textSize = 39f
        paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        canvas.drawText(money(outstanding), left + 22f, top + 70f, paint)
        val labels = listOf("PRINCIPAL", "ACCRUED INTEREST", "TOTAL · PRINCIPAL + INTEREST")
        val values = listOf(money(principalTotal), money(interestTotal), money(grossTotal))
        val gap = 10f
        val cardWidth = (right - left - 44f - gap * 2f) / 3f
        labels.forEachIndexed { index, label ->
            val x = left + 22f + index * (cardWidth + gap)
            val tileColor = if (index == 2) mint else paper
            paint.color = tileColor
            canvas.drawRoundRect(x, top + 86f, x + cardWidth, top + 156f, 11f, 11f, paint)
            paint.color = if (index == 2) emerald else muted
            paint.textSize = 12f
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText(labels[index], x + 10f, top + 109f, paint)
            paint.color = ink
            paint.textSize = if (index == 2) 17f else 16f
            paint.typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
            canvas.drawText(values[index], x + 10f, top + 137f, paint)
        }
    }

    fun drawRows(canvas: android.graphics.Canvas, startIndex: Int, startY: Float, bottomY: Float): Pair<Int, Float> {
        var index = startIndex
        var y = startY
        while (index < rows.size) {
            val row = rows[index]
            val h = rowHeights[index]
            if (y + h > bottomY) break
            if (row.tableCells != null) {
                val columnWidths = floatArrayOf(62f, 105f, 190f, 115f, 132f, 90f, 132f, 132f, 138f)
                val tablePaint = paint
                val headerRow = row.tableHeader
                tablePaint.color = if (headerRow) deepGreen else if ((index % 2) == 0) android.graphics.Color.rgb(235, 242, 237) else white
                canvas.drawRect(left, y, right, y + h - 2f, tablePaint)
                tablePaint.color = android.graphics.Color.rgb(205, 216, 208)
                tablePaint.strokeWidth = 1.5f
                canvas.drawRect(left, y, right, y + h - 2f, tablePaint)
                var cellX = left
                row.tableCells.forEachIndexed { cellIndex, cell ->
                    val cellWidth = columnWidths[cellIndex]
                    if (cellIndex > 0) canvas.drawLine(cellX, y, cellX, y + h - 2f, tablePaint)
                    tablePaint.color = if (headerRow) white else ink
                    tablePaint.textSize = if (headerRow) 12f else 13f
                    tablePaint.typeface = if (headerRow) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                    tablePaint.textAlign = android.graphics.Paint.Align.CENTER
                    var fitted = cell
                    val availableTextWidth = cellWidth - 12f
                    if (tablePaint.measureText(fitted) > availableTextWidth) {
                        while (fitted.isNotEmpty() && tablePaint.measureText("$fitted…") > availableTextWidth) {
                            fitted = fitted.dropLast(1)
                        }
                        fitted += "…"
                    }
                    canvas.drawText(fitted, cellX + cellWidth / 2f, y + h / 2f + tablePaint.textSize * 0.34f, tablePaint)
                    cellX += cellWidth
                }
                tablePaint.textAlign = android.graphics.Paint.Align.LEFT
                tablePaint.color = muted
            } else if (row.section) {
                paint.color = deepGreen
                canvas.drawRoundRect(left, y, right, y + h - 4f, 12f, 12f, paint)
                paint.color = gold
                canvas.drawRoundRect(left + 13f, y + 10f, left + 19f, y + h - 13f, 3f, 3f, paint)
                paint.color = white
                paint.textSize = 16f
                paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
                canvas.drawText(row.label, left + 31f, y + 27f, paint)
            } else {
                val emphasized = row.label.contains("total amount", true) || row.label.contains("still due", true)
                paint.color = if (emphasized) mint else white
                canvas.drawRoundRect(left, y, right, y + h - 4f, 11f, 11f, paint)
                paint.color = if (emphasized) emerald else muted
                paint.textSize = 13f
                paint.typeface = android.graphics.Typeface.DEFAULT
                canvas.drawText(row.label.take(90), left + 14f, y + 18f, paint)
                paint.color = ink
                paint.textSize = if (emphasized) 18f else 16f
                paint.typeface = if (emphasized) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                canvas.drawText(row.value.take(120), left + 14f, y + 39f, paint)
            }
            y += h
            index++
        }
        return index to y
    }

    try {
        val canvas = android.graphics.Canvas(bitmap)
        canvas.drawColor(paper)
        drawHeader(canvas)
        drawSummary(canvas, headerHeight + 20f)
        val (imageEndIndex, endY) = drawRows(canvas, 0, headerHeight + summaryHeight + 8f, imageHeight - 78f)
        if (imageEndIndex < rows.size) {
            paint.color = muted
            paint.textSize = 19f
            paint.typeface = android.graphics.Typeface.DEFAULT
            canvas.drawText("Continued in the PDF report for the complete payment history.", left + 4f, endY + 30f, paint)
        }
        paint.color = deepGreen
        canvas.drawRoundRect(left, imageHeight - 62f, right, imageHeight - 16f, 13f, 13f, paint)
        paint.color = white
        paint.textSize = 17f
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        canvas.drawText("PRANITHYA · Consolidated loan account statement", left + 16f, imageHeight - 33f, paint)
        paint.textSize = 12f
        paint.typeface = android.graphics.Typeface.DEFAULT
        canvas.drawText("For reference only. Verify details before sharing.", left + 16f, imageHeight - 17f, paint)

        val dir = java.io.File(context.cacheDir, "shared_reports").apply { mkdirs() }
        val file = java.io.File(dir, if (asPdf) "PRANITHYA-Consolidated-Loan-Statement.pdf" else "PRANITHYA-Consolidated-Loan-Statement.png")
        if (asPdf) {
            val doc = android.graphics.pdf.PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val scale = pageWidth.toFloat() / width
            val logicalPageHeight = pageHeight / scale
            var rowIndex = 0
            var pageNo = 1
            do {
                val page = doc.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNo).create())
                val pageCanvas = page.canvas
                pageCanvas.save()
                pageCanvas.scale(scale, scale)
                pageCanvas.drawColor(paper)
                drawHeader(pageCanvas, compact = true)
                drawSummary(pageCanvas, headerHeight + 12f)
                val (nextIndex, endRowY) = drawRows(pageCanvas, rowIndex, headerHeight + summaryHeight + 8f, logicalPageHeight - 78f)
                if (nextIndex == rowIndex && rowIndex < rows.size) {
                    pageCanvas.restore()
                    doc.finishPage(page)
                    doc.close()
                    error("Could not fit a report row on the PDF page")
                }
                rowIndex = nextIndex
                paint.color = deepGreen
                pageCanvas.drawRoundRect(38f, logicalPageHeight - 76f, width - 38f, logicalPageHeight - 28f, 15f, 15f, paint)
                paint.color = white
                paint.textSize = 17f
                paint.typeface = android.graphics.Typeface.DEFAULT
                pageCanvas.drawText("PRANITHYA  ·  Verify details before use", 56f, logicalPageHeight - 46f, paint)
                paint.textAlign = android.graphics.Paint.Align.RIGHT
                pageCanvas.drawText("PAGE $pageNo", width - 56f, logicalPageHeight - 46f, paint)
                paint.textAlign = android.graphics.Paint.Align.LEFT
                if (rowIndex < rows.size) {
                    paint.color = muted
                    paint.textSize = 14f
                    pageCanvas.drawText("Continued on next page", width - 270f, endRowY - 8f, paint)
                }
                pageCanvas.restore()
                doc.finishPage(page)
                pageNo++
            } while (rowIndex < rows.size)
            java.io.FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
        } else {
            java.io.FileOutputStream(file).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
        val uri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = if (asPdf) "application/pdf" else "image/png"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(context.contentResolver,
                if (asPdf) "PRANITHYA loan statement PDF" else "PRANITHYA loan statement image", uri)
            putExtra(android.content.Intent.EXTRA_SUBJECT, "PRANITHYA — Consolidated loan account statement")
            putExtra(android.content.Intent.EXTRA_TEXT, "PRANITHYA consolidated loan account statement · ${orderedLoans.size} loan records · Principal plus accrued interest: ${money(grossTotal)} · Payments: ${money(paidTotal)} · Current amount due: ${money(outstanding)}. Please verify the records before use.")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(android.content.Intent.createChooser(intent, if (asPdf) "Share consolidated loan statement PDF" else "Share consolidated loan statement image"))
    } catch (e: Exception) {
        Toast.makeText(context, "Could not create report: " + (e.message ?: "unknown error"), Toast.LENGTH_LONG).show()
    } finally {
        bitmap.recycle()
    }
}

@Composable
private fun LoanStatementRow(
    date: String, principal: String, rate: String, interest: String,
    paid: String, balance: String, dueDate: String, notes: String, header: Boolean = false
) {
    val values = listOf(date, principal, rate, interest, paid, balance, dueDate, notes)
    values.forEachIndexed { index, value ->
        Column(
            Modifier.width(if (index == 7) 180.dp else 112.dp)
                .background(
                    if (header) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(9.dp)
                )
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (header) {
                Text(value, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
            } else {
                Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
@Composable
private fun ReportMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
     , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface, maxLines = 2)
        }
    }
}

@Composable
private fun LoanDetailsDialog(
    loan: LoanEntity,
    statementLoans: List<LoanEntity>,
    payments: List<PaymentEntity>,
    balanceFor: (LoanEntity) -> Double,
    outstanding: Double,
    onDismiss: () -> Unit,
    onRecordPayment: () -> Unit,
    onEditPayment: (PaymentEntity) -> Unit,
    onDeletePayment: (PaymentEntity) -> Unit
) {
    val context = LocalContext.current
    val statementNow = System.currentTimeMillis()
    val statementBalances = statementLoans.associate { entry ->
        entry.id to loanBalance(entry, payments.filter { it.loanId == entry.id }, statementNow)
    }
    val combinedPrincipal = statementBalances.values.sumOf { it.principalOutstanding }
    val combinedInterest = statementBalances.values.sumOf { it.interestOutstanding }
    val totalAmount = combinedPrincipal + combinedInterest
    val totalPaid = payments.sumOf { it.amount }
    val combinedOutstanding = statementLoans.sumOf { balanceFor(it) }
    val firstLoanDate = statementLoans.minOfOrNull { it.startDate } ?: loan.startDate
    val latestLoanDate = statementLoans.maxOfOrNull { it.startDate } ?: loan.startDate
    val loanStartDate = Instant.ofEpochMilli(firstLoanDate).atZone(ZoneId.systemDefault()).toLocalDate()
    val today = LocalDate.now()
    val durationEndDate = if (today.isBefore(loanStartDate)) loanStartDate else today
    val totalDays = ChronoUnit.DAYS.between(loanStartDate, durationEndDate)
    val elapsedPeriod = Period.between(loanStartDate, durationEndDate)
    val totalMonths = elapsedPeriod.years * 12 + elapsedPeriod.months
    val rates = statementLoans.map { it.monthlyRate }.distinct()
    val dueDates = statementLoans.mapNotNull { it.dueDate }.sorted()
    val notes = statementLoans.map { it.note.trim() }.filter { it.isNotBlank() }.distinct()
    val people = listOf(loan.personName, loan.personName2, loan.personName3).filter { it.isNotBlank() }.joinToString(" → ")
    val direction = when (loan.direction) {
        "LENT" -> "You lent money"
        "BORROWED_FOR_OTHER" -> "Borrowed for someone else"
        else -> "You borrowed money"
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.96f).fillMaxHeight(0.94f),
            shape = RoundedCornerShape(30.dp),
            color = PranikaPalette.background,
            contentColor = PranikaPalette.text,
            tonalElevation = 0.dp
        ) {
            Column {
                Row(
                    Modifier.fillMaxWidth().background(PranikaPalette.elevated).padding(start = 20.dp, end = 12.dp, top = 15.dp, bottom = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Surface(shape = RoundedCornerShape(16.dp), color = PranikaPalette.raised) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(id = R.drawable.ic_app_logo),
                            contentDescription = "PRANITHYA",
                            modifier = Modifier.padding(11.dp).size(26.dp)
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(uiText("Loan statement"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(if (people.isBlank()) uiText("Loan details") else people, style = MaterialTheme.typography.bodySmall,
                            color = PranikaPalette.secondaryText, maxLines = 1)
                    }
                    TextButton(onClick = onDismiss) { Text(uiText("Close")) }
                }
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = PranikaPalette.amber, contentColor = PranikaPalette.background) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(uiText("CURRENT AMOUNT DUE"), style = MaterialTheme.typography.labelMedium,
                                color = PranikaPalette.background.copy(alpha = 0.78f), fontWeight = FontWeight.Bold)
                            Text(money(combinedOutstanding), style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold, color = PranikaPalette.background)
                            Text("${if (combinedOutstanding <= 0.009) "Fully paid" else direction} · ${statementLoans.size} loan entries",
                                style = MaterialTheme.typography.bodySmall, color = PranikaPalette.background.copy(alpha = 0.86f))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReportMetric("Combined principal", money(combinedPrincipal), Modifier.weight(1f))
                        ReportMetric("Accrued interest", money(combinedInterest), Modifier.weight(1f))
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, PranikaPalette.amber.copy(alpha = 0.22f), RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PranikaPalette.raised, contentColor = PranikaPalette.text)
                     , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(uiText("TOTAL AMOUNT  ·  PRINCIPAL + INTEREST"), style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold, color = PranikaPalette.text)
                            Text(money(totalAmount), style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold, color = PranikaPalette.text)
                            Text(uiText("${money(combinedPrincipal)} principal + ${money(combinedInterest)} accrued interest"),
                                style = MaterialTheme.typography.bodySmall, color = PranikaPalette.text)
                        }
                    }
                    GlassPanel("Loan details", "Combined details for all matching loan entries") {
                        DetailLine("Loan direction", direction)
                        DetailLine("People", people)
                        DetailLine("Total loan entries", statementLoans.size.toString())
                        DetailLine("Date range", "${formatDate(firstLoanDate)} – ${formatDate(latestLoanDate)}")
                        DetailLine("Duration since first entry", "$totalMonths months, ${elapsedPeriod.days} days · $totalDays days total")
                        DetailLine("Interest rate", if (rates.size == 1) "${rates.first()}% per month" else "Varies across ${rates.size} rates")
                        DetailLine("Combined principal", money(combinedPrincipal))
                        DetailLine("Accrued interest", money(combinedInterest))
                        DetailLine("Payments recorded", money(totalPaid))
                        DetailLine("Amount still due", money(combinedOutstanding))
                        DetailLine("Status", if (combinedOutstanding <= 0.009) "Fully paid" else "Outstanding")
                        if (dueDates.isNotEmpty()) DetailLine("Reminder dates", dueDates.joinToString(", ") { formatDate(it) })
                        if (notes.isNotEmpty()) DetailLine("Notes", notes.joinToString(" · "))
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, PranikaPalette.hairline, RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated, contentColor = PranikaPalette.text)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(uiText("All loan entries"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(uiText("${statementLoans.size} entries for these people"), style = MaterialTheme.typography.bodySmall,
                                color = PranikaPalette.secondaryText)
                            val tableHorizontalScroll = rememberScrollState()
                            val tableVerticalScroll = rememberScrollState()
                            Row(Modifier.horizontalScroll(tableHorizontalScroll)) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        LoanStatementRow("DATE", "PRINCIPAL", "RATE", "INTEREST", "PAID", "BALANCE", "DUE DATE", "NOTES", header = true)
                                    }
                                    Column(
                                        Modifier.heightIn(max = 360.dp).verticalScroll(tableVerticalScroll),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        statementLoans.forEach { entry ->
                                            val entryBalance = loanBalance(entry, payments.filter { it.loanId == entry.id }, System.currentTimeMillis())
                                            val entryInterest = entryBalance.interestOutstanding
                                            val entryPaid = payments.filter { it.loanId == entry.id }.sumOf { it.amount }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                LoanStatementRow(
                                                    formatDate(entry.startDate), money(entryBalance.principalOutstanding), "${entry.monthlyRate}% / month",
                                                    money(entryInterest), money(entryPaid), money(balanceFor(entry)),
                                                    entry.dueDate?.let { formatDate(it) } ?: "—", entry.note.ifBlank { "—" }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            val currentBalances = statementLoans.map { entry ->
                                loanBalance(entry, payments.filter { it.loanId == entry.id }, System.currentTimeMillis())
                            }
                            val combinedPrincipal = currentBalances.sumOf { it.principalOutstanding }
                            val combinedInterest = currentBalances.sumOf { it.interestOutstanding }
                            val combinedPaid = payments.sumOf { it.amount }
                            val combinedBalance = statementLoans.sumOf { balanceFor(it) }
                            Text(uiText("Combined principal: ${money(combinedPrincipal)}  ·  Interest: ${money(combinedInterest)}"),
                                style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Text(uiText("Total paid: ${money(combinedPaid)}  ·  Outstanding: ${money(combinedBalance)}"),
                                style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = PranikaPalette.amber)
                        }
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, PranikaPalette.hairline, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated, contentColor = PranikaPalette.text)
                     , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(uiText("Payment activity"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(uiText("${payments.size} recorded ${if (payments.size == 1) "payment" else "payments"}"),
                                        style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText)
                                }
                                Text(money(totalPaid), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                                    color = PranikaPalette.amber)
                            }
                            if (payments.isEmpty()) {
                                Text(uiText("No repayments have been recorded yet."), style = MaterialTheme.typography.bodySmall,
                                    color = PranikaPalette.secondaryText)
                            }
                            payments.forEachIndexed { index, payment ->
                                val paymentLoan = statementLoans.firstOrNull { it.id == payment.loanId }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = PranikaPalette.raised, contentColor = PranikaPalette.text)
                                 , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(uiText("Payment ${index + 1} · ${paymentLoan?.let { formatDate(it.startDate) + " / " + money(it.principal) } ?: "Loan entry"}"),
                                                modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(money(payment.amount), style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold, color = PranikaPalette.amber)
                                        }
                                        DetailLine("Date", formatDate(payment.paidAt) + " · " + DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(payment.paidAt)))
                                        DetailLine("Method", payment.paymentMethod)
                                        if (payment.referenceNumber.isNotBlank()) DetailLine(if (payment.paymentMethod == "UPI") "UPI UTR" else "Reference", payment.referenceNumber)
                                        if (payment.note.isNotBlank()) DetailLine("Note", payment.note)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TextButton(onClick = { onEditPayment(payment) }) { Text(uiText("Edit payment")) }
                                            TextButton(onClick = { onDeletePayment(payment) }) { Text(uiText("Delete")) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().background(PranikaPalette.elevated).padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onRecordPayment, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Payments, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text(uiText("Record"))
                    }
                    androidx.compose.material3.OutlinedButton(onClick = { shareLoanReport(context, statementLoans, payments, balanceFor, true) }, modifier = Modifier.weight(1f)) {
                        Text(uiText("Share PDF"))
                    }
                    androidx.compose.material3.OutlinedButton(onClick = { shareLoanReport(context, statementLoans, payments, balanceFor, false) }, modifier = Modifier.weight(1f)) {
                        Text(uiText("Share image"))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = PranikaPalette.text, modifier = Modifier.weight(1.2f))
    }
}
@Composable
private fun DashboardScreen(
    modifier: Modifier, loans: List<LoanEntity>, outstanding: Double, principal: Double,
    paid: Double, monthlyInterest: Double, balance: (LoanEntity) -> Double, onViewLoans: () -> Unit,
    onViewDetails: (LoanEntity) -> Unit, payments: List<PaymentEntity>, paddyRecords: List<SeasonPaddyEntity>,
    chits: List<ChitEntity>, chitPayments: List<ChitPaymentEntity>
) {
    val interestNow = loans.sumOf { loan ->
        loanBalance(loan, payments.filter { it.loanId == loan.id }, System.currentTimeMillis()).interestOutstanding
    }
    val paddyBags = paddyRecords.sumOf { it.bags }
    val paddyQuintals = paddyRecords.sumOf { paddyNetQuintals(it) }
    val paddyValue = paddyRecords.sumOf { paddyNetValue(it) }
    val paddyPaid = paddyRecords.sumOf { it.paidAmount }
    val chitValue = chits.sumOf { it.actualAmount }
    val chitPaid = chitPayments.sumOf { it.amount }
    val recentPayments = payments.sortedByDescending { it.paidAt }.take(5)
    LazyColumn(modifier.fillMaxSize().background(PranikaPalette.background).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(Modifier.fillMaxWidth().padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(uiText("Your financial overview"), style = MaterialTheme.typography.headlineSmall, color = PranikaPalette.text)
                Text(uiText("A clear record of balances, activity and commitments."), style = MaterialTheme.typography.bodyMedium,
                    color = PranikaPalette.secondaryText)
            }
        }
        item {
            FinancialSummaryCard("TOTAL LOAN OUTSTANDING", money(outstanding),
                "${loans.size} loan records · ${money(interestNow)} accrued interest", Modifier.fillMaxWidth())
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader("Loans", "Principal, interest and repayment position")
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatisticsCard("Principal", money(principal), Modifier.weight(1f))
                        StatisticsCard("Accrued interest", money(interestNow), Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatisticsCard("Paid", money(paid), Modifier.weight(1f))
                        StatisticsCard("Outstanding", money(outstanding), Modifier.weight(1f))
                    }
                }
                if (loans.isNotEmpty()) {
                    FinancialCardDeck(items = loans.take(8), itemLabel = { it.personName }) { loan ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(uiText("LOAN RECORD"), style = MaterialTheme.typography.labelMedium, color = PranikaPalette.amber)
                            Text(
                                listOf(loan.personName, loan.personName2, loan.personName3)
                                    .filter { it.isNotBlank() }.joinToString(" · "),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(money(balance(loan)), style = MaterialTheme.typography.headlineMedium)
                            Text(uiText("Outstanding · Principal ${money(loan.principal)}"),
                                style = MaterialTheme.typography.labelSmall,
                                color = PranikaPalette.secondaryText
                            )
                            TextButton(onClick = { onViewDetails(loan) }) {
                                Text(uiText("Open record"), color = PranikaPalette.amber)
                            }
                        }
                    }
                } else {
                    EmptyState("No loan records", "Create a loan to see its principal, interest and balance here.")
                }
                TextButton(onClick = onViewLoans) {
                    Text(uiText("View all loans"), color = PranikaPalette.amber)
                }
            }
        }
        item {
            SectionHeader("Paddy", "Harvest, stock and settlement")
            CategorySummaryCard("Paddy records", "Independent paddy accounting") {
                DetailLine("Recorded lots", paddyRecords.size.toString())
                DetailLine("Bags / net weight", "$paddyBags bags · ${paddyNumber(paddyQuintals)} qtl")
                DetailLine("Estimated value", money(paddyValue))
                DetailLine("Paid / remaining", "${money(paddyPaid)} / ${money((paddyValue - paddyPaid).coerceAtLeast(0.0))}")
            }
        }
        item {
            SectionHeader("Chits", "Individual records and contributions")
            CategorySummaryCard("Chit portfolio", "${chits.size} individual records · ${chits.sumOf { it.memberCount }} total members") {
                DetailLine("Actual amount", money(chits.sumOf { it.actualAmount }))
                DetailLine("Interest", money(chits.sumOf { it.interestAmount }))
                DetailLine("Total value", money(chitValue))
                DetailLine("Contributions", money(chitPaid))
                DetailLine("Outstanding", money((chitValue - chitPaid).coerceAtLeast(0.0)))
            }
            if (chits.isNotEmpty()) {
                FinancialCardDeck(items = chits.take(8), itemLabel = { it.personName }) { chit ->
                    val contributed = chitPayments.filter { it.chitId == chit.id }.sumOf { it.amount }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(uiText("CHIT RECORD"), style = MaterialTheme.typography.labelMedium, color = PranikaPalette.teal)
                        Text(chit.personName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(money(chit.actualAmount), style = MaterialTheme.typography.headlineMedium)
                        Text(uiText("${chit.memberCount} members · ${chit.cycle}"), style = MaterialTheme.typography.labelSmall, color = PranikaPalette.secondaryText)
                        Text(uiText("Contributed ${money(contributed)}"), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            SectionHeader("Recent activity", "Latest loan repayments")
            if (recentPayments.isEmpty()) {
                Text(uiText("No repayments recorded yet."), style = MaterialTheme.typography.bodyMedium, color = PranikaPalette.secondaryText)
            } else recentPayments.forEach { payment ->
                val related = loans.firstOrNull { it.id == payment.loanId }
                TransactionItem(
                    related?.personName?.let { "Repayment · $it" } ?: "Loan repayment",
                    "${formatDate(payment.paidAt)} · ${payment.paymentMethod}",
                    money(payment.amount), positive = true
                )
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun LoansScreen(
    modifier: Modifier, loans: List<LoanEntity>, balance: (LoanEntity) -> Double,
    paymentTotals: Map<Long, Double>, payments: List<PaymentEntity>, search: String, onSearch: (String) -> Unit, onAddPayment: (LoanEntity) -> Unit,
    onViewDetails: (LoanEntity) -> Unit, onEdit: (LoanEntity) -> Unit, onDelete: (LoanEntity) -> Unit
) {
    fun groupKey(item: LoanEntity): String =
        listOf(item.personName, item.personName2, item.personName3)
            .map { it.trim().lowercase(Locale.ROOT) }
            .joinToString("\u001F") + "\u001E" + item.direction.trim().uppercase(Locale.ROOT)

    val filtered = loans.filter {
        it.personName.contains(search, ignoreCase = true) ||
            it.personName2.contains(search, ignoreCase = true) ||
            it.personName3.contains(search, ignoreCase = true) ||
            it.direction.contains(search, ignoreCase = true) ||
            it.note.contains(search, ignoreCase = true)
    }
    val groups = filtered.groupBy { groupKey(it) }.map { (key, entries) ->
        key to entries.sortedByDescending { it.startDate }
    }.sortedByDescending { group -> group.second.firstOrNull()?.startDate ?: 0L }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(),
            label = { Text(uiText("Search loans or people")) }, leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true)
        Spacer(Modifier.height(10.dp))
        Text(uiText("${groups.size} people / loan groups · ${filtered.size} individual records"),
            style = MaterialTheme.typography.labelLarge)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            if (groups.isEmpty()) item { EmptyState("Nothing found", "Add a loan or try another search.") }
            items(groups, key = { it.first }) { group ->
                val entries = group.second
                val balances = entries.map { entry ->
                    loanBalance(entry, payments.filter { it.loanId == entry.id }, System.currentTimeMillis())
                }
                val principal = balances.sumOf { it.principalOutstanding }
                val interest = balances.sumOf { it.interestOutstanding }
                val paid = entries.sumOf { paymentTotals[it.id] ?: 0.0 }
                val outstanding = entries.sumOf { balance(it) }
                GroupedLoanCard(
                    entries = entries, principal = principal, interest = interest, paid = paid, outstanding = outstanding,
                    onRecordPayment = onAddPayment, onViewDetails = { onViewDetails(entries.first()) },
                    balanceFor = balance, onEdit = onEdit, onDelete = onDelete
                )
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun GroupedLoanCard(
    entries: List<LoanEntity>, principal: Double, interest: Double, paid: Double, outstanding: Double,
    onRecordPayment: (LoanEntity) -> Unit, onViewDetails: () -> Unit, balanceFor: (LoanEntity) -> Double,
    onEdit: (LoanEntity) -> Unit, onDelete: (LoanEntity) -> Unit
) {
    var expanded by remember(entries.firstOrNull()?.id) { mutableStateOf(false) }
    val representative = entries.first()
    val people = listOf(representative.personName, representative.personName2, representative.personName3)
        .filter { it.isNotBlank() }.joinToString(" → ")
    val direction = when (representative.direction) {
        "LENT" -> "You lent money"
        "BORROWED_FOR_OTHER" -> "Borrowed for someone else"
        else -> "You borrowed money"
    }
    Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(people, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(uiText(direction), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(uiText("${entries.size} loan entries · Latest: ${formatDate(representative.startDate)}"),
                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(loanScreenMoney(outstanding), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(uiText("Outstanding"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(uiText("Combined principal"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(loanScreenMoney(principal), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Column(Modifier.weight(1f)) {
                    Text(uiText("Interest added"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(loanScreenMoney(interest), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Column(Modifier.weight(1f)) {
                    Text(uiText("Total paid"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(loanScreenMoney(paid), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier.weight(1f).height(42.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                ) {
                    Text(uiText("Statement"), style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = { onRecordPayment(representative) },
                    modifier = Modifier.weight(1f).height(42.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                ) {
                    Text(uiText("Payment"), style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.weight(1f).height(42.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                ) {
                    Text(uiText(if (expanded) "Hide entries" else "Manage"), style = MaterialTheme.typography.labelSmall,
                        maxLines = 1, softWrap = false)
                }
            }
            if (expanded) {
                entries.forEach { entry ->
                    androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(uiText("${formatDate(entry.startDate)} · ${loanScreenMoney(entry.principal)}"),
                                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(uiText("Rate: ${entry.monthlyRate}% / month · Balance: ${loanScreenMoney(balanceFor(entry))}"),
                                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { onRecordPayment(entry) }) { Text(uiText("Record")) }
                        IconButton(onClick = { onEdit(entry) }) { Icon(Icons.Filled.Edit, contentDescription = "Edit loan entry") }
                        IconButton(onClick = { onDelete(entry) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete loan entry") }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoanCard(
    loan: LoanEntity, balance: Double, paid: Double, onAddPayment: () -> Unit, onEdit: (() -> Unit)?, onDelete: (() -> Unit)?,
    onViewDetails: (() -> Unit)? = null, compact: Boolean = false
) {
    Card(onClick = { onViewDetails?.invoke() }, enabled = onViewDetails != null,
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(listOf(loan.personName, loan.personName2, loan.personName3).filter { it.isNotBlank() }.joinToString(" → "),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2)
                    if (!compact) Text(uiText(when (loan.direction) { "LENT" -> "You lent money"; "BORROWED_FOR_OTHER" -> "Borrowed for someone else"; else -> "You borrowed money" }),
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(if (compact) 112.dp else 150.dp)) {
                    Text(loanScreenMoney(balance), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        color = if (compact) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    Text(if (compact) uiText("Outstanding") else amountInWords(balance), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = if (compact) 1 else 2)
                }
            }
            if (compact) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(uiText(when (loan.direction) { "LENT" -> "LENT"; "BORROWED_FOR_OTHER" -> "FOR SOMEONE"; else -> "BORROWED" }),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Text(uiText("Started ${formatDate(loan.startDate)}"), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (paid > 0.0) Text(uiText("${loanScreenMoney(paid)} paid so far"), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
            val elapsedDays = elapsedLoanDays(loan.startDate, System.currentTimeMillis())
            val interestAmount = accruedInterest(loan.principal, loan.monthlyRate, loan.startDate, System.currentTimeMillis())
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(uiText("Principal: ${loanScreenMoney(loan.principal)}"), style = MaterialTheme.typography.bodySmall)
                    Text(uiText("Rate: ${loan.monthlyRate}% / month"), style = MaterialTheme.typography.bodySmall)
                }
                Text(uiText("Interest added (${elapsedDays} days since loan started): ${loanScreenMoney(interestAmount)}"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            if (paid > 0.0) Text(uiText("Paid so far: ${loanScreenMoney(paid)}"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            if (loan.note.isNotBlank()) Text(loan.note, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(uiText("Started ${formatDate(loan.startDate)}"), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (onDelete != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = onAddPayment) {
                        Icon(Icons.Filled.Payments, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(uiText("Record payment"))
                    }
                    if (onEdit != null) IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit loan") }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete loan")
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun CalculatorsScreen(modifier: Modifier) {
    var selected by rememberSaveable { mutableStateOf("INTEREST") }
    val tools = listOf(
        Triple("INTEREST", "Interest", "₹"),
        Triple("TENURE", "Date duration", "◷"),
        Triple("PADDY", "Paddy", "kg")
    )
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(uiText("Calculators"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(uiText("Choose a calculator. Results update as you enter values."),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tools.forEach { (key, label, hint) ->
                androidx.compose.material3.FilterChip(
                    selected = selected == key,
                    onClick = { selected = key },
                    label = { Text(label) },
                    leadingIcon = if (selected == key) ({ Icon(Icons.Filled.Calculate, null, Modifier.size(16.dp)) }) else null
                )
            }
        }
        when (selected) {
            "INTEREST" -> InterestCalculatorCard()
            "TENURE" -> TenureCalculatorCard()
            else -> PaddyCalculatorCard()
        }
        Text(uiText("Estimates only · Saved financial records are not changed."),
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp))
    }
}

@Composable
private fun InterestCalculatorCard() {
    val context = LocalContext.current
    var principalText by remember { mutableStateOf("") }
    var rateText by remember { mutableStateOf("") }
    var ratePeriod by remember { mutableStateOf("Monthly") }
    var interestMode by remember { mutableStateOf("ACCRUED") }
    var yearsText by remember { mutableStateOf("0") }
    var monthsText by remember { mutableStateOf("1") }
    var daysText by remember { mutableStateOf("0") }
    val principal = parseAmount(principalText)
    val enteredRate = rateText.replace(",", "").trim().toDoubleOrNull()
    val rate = enteredRate?.let { if (ratePeriod == "Annual") it / 12.0 else it }
    val years = yearsText.toLongOrNull()
    val months = monthsText.toLongOrNull()
    val days = daysText.toLongOrNull()
    val valid = principal != null && principal > 0 && rate != null && rate >= 0 &&
        years != null && years >= 0 && years <= 1000 && months != null && months >= 0 && months <= 12000 && days != null && days >= 0 && days <= 36500
    val interest = if (valid) {
        val start = LocalDate.now()
        val end = start.plusYears(years!!).plusMonths(months!!).plusDays(days!!)
        accruedInterest(
            principal!!, rate!!,
            start.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            end.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
    } else null
    Card(
        Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
     , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(uiText("Interest"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilterChip(selected = interestMode == "ACCRUED",
                    onClick = { interestMode = "ACCRUED" }, label = { Text(uiText("By duration")) })
                androidx.compose.material3.FilterChip(selected = interestMode == "PERIOD",
                    onClick = { interestMode = "PERIOD" }, label = { Text(uiText("Per month / year")) })
            }
            OutlinedTextField(principalText, { principalText = amountInputFormat(it) },
                modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Principal amount (₹)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true,
                                 colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PranikaPalette.text,
                                    unfocusedTextColor = PranikaPalette.text,
                                    disabledTextColor = PranikaPalette.muted,
                                    focusedLabelColor = PranikaPalette.amber,
                                    unfocusedLabelColor = PranikaPalette.secondaryText,
                                    focusedPlaceholderColor = PranikaPalette.secondaryText,
                                    unfocusedPlaceholderColor = PranikaPalette.muted,
                                    focusedBorderColor = PranikaPalette.amber,
                                    unfocusedBorderColor = PranikaPalette.hairline,
                                    cursorColor = PranikaPalette.amber,
                                    focusedContainerColor = PranikaPalette.raised,
                                    unfocusedContainerColor = PranikaPalette.raised
                                ))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Monthly", "Annual").forEach { period ->
                    androidx.compose.material3.FilterChip(selected = ratePeriod == period,
                        onClick = { ratePeriod = period }, label = { Text(uiText("$period rate")) })
                }
            }
            OutlinedTextField(rateText, { rateText = it.filter { c -> c.isDigit() || c == '.' }.take(8) },
                modifier = Modifier.fillMaxWidth(), label = { Text(uiText("${ratePeriod} interest rate (%)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
            if (interestMode == "ACCRUED") Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(yearsText, { yearsText = it.filter(Char::isDigit).take(4) },
                    modifier = Modifier.weight(1f), label = { Text(uiText("Years")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(monthsText, { monthsText = it.filter(Char::isDigit).take(5) },
                    modifier = Modifier.weight(1f), label = { Text(uiText("Months")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(daysText, { daysText = it.filter(Char::isDigit).take(5) },
                    modifier = Modifier.weight(1f), label = { Text(uiText("Extra days")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
            if (interestMode == "PERIOD") {
                if (principal != null && principal > 0 && rate != null && rate >= 0) {
                    HorizontalResultLine("Interest per month", money(principal * rate / 100.0))
                    HorizontalResultLine("Interest per year", money(principal * rate * 12.0 / 100.0))
                    Text(uiText("Simple interest on the original principal, without compounding."),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else Text(uiText("Enter a positive principal and a non-negative interest rate."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (interest != null) {
                HorizontalResultLine("Interest amount", money(interest))
                HorizontalResultLine("Principal + interest", money(principal!! + interest))
                HorizontalResultLine("Duration", "${yearsText.toLongOrNull() ?: 0} years, ${monthsText.toLongOrNull() ?: 0} months, ${daysText.toLongOrNull() ?: 0} days")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { shareCalculatorResult(context, "Interest Calculator", "INTEREST CALCULATION RESULT\nPrincipal: ${money(principal!!)}\n${ratePeriod} interest rate: ${enteredRate}%\nDuration: ${yearsText.toLongOrNull() ?: 0} years, ${monthsText.toLongOrNull() ?: 0} months, ${daysText.toLongOrNull() ?: 0} days\nInterest amount: ${money(interest)}\nInterest per month: ${money(principal!! * rate!! / 100.0)}\nInterest per year: ${money(principal * rate * 12.0 / 100.0)}\nPrincipal + interest: ${money(principal + interest)}") }, modifier = Modifier.weight(1f)) { Text(uiText("Share image")) }
                    OutlinedButton(onClick = { shareCalculatorResultPdf(context, "Interest Calculator", "INTEREST CALCULATION RESULT\nPrincipal: ${money(principal!!)}\n${ratePeriod} interest rate: ${enteredRate}%\nDuration: ${yearsText.toLongOrNull() ?: 0} years, ${monthsText.toLongOrNull() ?: 0} months, ${daysText.toLongOrNull() ?: 0} days\nInterest amount: ${money(interest)}\nInterest per month: ${money(principal!! * rate!! / 100.0)}\nInterest per year: ${money(principal * rate * 12.0 / 100.0)}\nPrincipal + interest: ${money(principal + interest)}") }, modifier = Modifier.weight(1f)) { Text(uiText("Share PDF")) }
                }
            } else if (interestMode == "ACCRUED") {
                Text(uiText("Enter a positive principal, a non-negative rate, and a valid duration."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TenureCalculatorCard() {
    val context = LocalContext.current
    val zone = ZoneId.systemDefault()
    var fromDateMillis by remember {
        mutableStateOf(LocalDate.now().atStartOfDay(zone).toInstant().toEpochMilli())
    }
    var toDateMillis by remember {
        mutableStateOf(LocalDate.now().atStartOfDay(zone).toInstant().toEpochMilli())
    }
    val fromDate = Instant.ofEpochMilli(fromDateMillis).atZone(zone).toLocalDate()
    val toDate = Instant.ofEpochMilli(toDateMillis).atZone(zone).toLocalDate()
    val valid = !toDate.isBefore(fromDate)
    val period = if (valid) Period.between(fromDate, toDate) else null
    val totalDays = if (valid) ChronoUnit.DAYS.between(fromDate, toDate) else 0L
    val totalMonths = period?.let { it.years * 12 + it.months } ?: 0

    Card(
        Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
     , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(uiText("Date duration"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(uiText("Select only the From date and To date. PRANITHYA calculates the exact calendar months and remaining days, plus the total number of days."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = {
                val selected = java.util.Calendar.getInstance().apply { timeInMillis = fromDateMillis }
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        val selectedDate = LocalDate.of(year, month + 1, day)
                        fromDateMillis = selectedDate.atStartOfDay(zone).toInstant().toEpochMilli()
                        if (toDate.isBefore(selectedDate)) toDateMillis = fromDateMillis
                    },
                    selected.get(java.util.Calendar.YEAR),
                    selected.get(java.util.Calendar.MONTH),
                    selected.get(java.util.Calendar.DAY_OF_MONTH)
                ).apply { datePicker.maxDate = toDateMillis }.show()
            }, modifier = Modifier.weight(1f)) {
                Text(uiText("From: ${formatDate(fromDateMillis)}"), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            TextButton(onClick = {
                val selected = java.util.Calendar.getInstance().apply { timeInMillis = toDateMillis }
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        toDateMillis = LocalDate.of(year, month + 1, day)
                            .atStartOfDay(zone).toInstant().toEpochMilli()
                    },
                    selected.get(java.util.Calendar.YEAR),
                    selected.get(java.util.Calendar.MONTH),
                    selected.get(java.util.Calendar.DAY_OF_MONTH)
                ).apply { datePicker.minDate = fromDateMillis }.show()
            }, modifier = Modifier.weight(1f)) {
                Text(uiText("To: ${formatDate(toDateMillis)}"), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            }

            if (valid && period != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                 , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(uiText("Calculated duration"), style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(uiText("$totalMonths months, ${period.days} days"), style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        HorizontalResultLine("Total days", "$totalDays days")
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { shareCalculatorResult(context, "Tenure Calculator", "DATE DURATION RESULT\nFrom: ${formatDate(fromDateMillis)}\nTo: ${formatDate(toDateMillis)}\nDuration: $totalMonths months, ${period.days} days\nTotal days: $totalDays") }, modifier = Modifier.weight(1f)) { Text(uiText("Share image")) }
                    OutlinedButton(onClick = { shareCalculatorResultPdf(context, "Tenure Calculator", "DATE DURATION RESULT\nFrom: ${formatDate(fromDateMillis)}\nTo: ${formatDate(toDateMillis)}\nDuration: $totalMonths months, ${period.days} days\nTotal days: $totalDays") }, modifier = Modifier.weight(1f)) { Text(uiText("Share PDF")) }
                }
                Text(uiText("Calendar months follow the selected dates, including different month lengths and leap years. This calculation does not change saved loan records."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PaddyCalculatorCard() {
    val context = LocalContext.current
    var calculationType by remember { mutableStateOf("TYPE1") }
    var bagsText by remember { mutableStateOf("") }
    var bagWeightText by remember { mutableStateOf("") }
    var cuttingMode by remember { mutableStateOf("BAG") }
    var cuttingText by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }

    val bags = bagsText.toLongOrNull()
    val bagWeightKg = bagWeightText.replace(",", "").trim().toDoubleOrNull()
    val cuttingKg = cuttingText.replace(",", "").trim().toDoubleOrNull()
    val pricePerQuintal = priceText.replace(",", "").trim().toDoubleOrNull()
    val validBase = bags != null && bags > 0 && bags <= 1_000_000_000L &&
        bagWeightKg != null && bagWeightKg > 0 && bagWeightKg <= 100_000.0
    val grossQuintals = if (validBase) bags!!.toDouble() * bagWeightKg!! / 100.0 else null
    val validCutting = calculationType == "TYPE1" ||
        (cuttingKg != null && cuttingKg >= 0 && cuttingKg <= 100_000.0)
    val cuttingQuintals = if (calculationType == "TYPE2" && grossQuintals != null && validCutting) {
        if (cuttingMode == "BAG") bags!!.toDouble() * cuttingKg!! / 100.0
        else grossQuintals * cuttingKg!! / 100.0
    } else 0.0
    val finalQuintals = grossQuintals?.let { (it - cuttingQuintals).coerceAtLeast(0.0) }
    val validPrice = priceText.isBlank() || (pricePerQuintal != null && pricePerQuintal >= 0 && pricePerQuintal <= 1_000_000_000.0)
    val amount = if (validPrice && priceText.isNotBlank() && finalQuintals != null) finalQuintals * pricePerQuintal!! else null
    val valid = validBase && validCutting && validPrice &&
        (calculationType != "TYPE2" || (cuttingQuintals <= (grossQuintals ?: 0.0) + 1e-9))

    fun number(value: Double): String = DecimalFormat(
        "#,##0.##", DecimalFormatSymbols(Locale.US)
    ).format(value)

    val resultText = if (valid && grossQuintals != null && finalQuintals != null) buildString {
        appendLine("PADDY CALCULATION RESULT")
        appendLine("Calculation: ${if (calculationType == "TYPE1") "Type 1 — Gross paddy" else "Type 2 — Paddy after cutting"}")
        appendLine("Total bags: $bags")
        appendLine("Weight per bag: ${number(bagWeightKg!!)} kg")
        appendLine("Total paddy: ${number(grossQuintals)} quintals")
        if (calculationType == "TYPE2") {
            appendLine("Cutting method: ${if (cuttingMode == "BAG") "Per bag" else "Per quintal"}")
            appendLine("Cutting rate: ${number(cuttingKg!!)} kg ${if (cuttingMode == "BAG") "per bag" else "per quintal"}")
            appendLine("Total cutting: ${number(cuttingQuintals * 100.0)} kg (${number(cuttingQuintals)} quintals)")
            appendLine("Final paddy: ${number(finalQuintals)} quintals")
        }
        if (priceText.isNotBlank() && amount != null) {
            appendLine("Price per quintal: ${money(pricePerQuintal!!)}")
            appendLine("Total amount: ${money(amount)}")
        } else {
            appendLine("Price per quintal: Not provided")
            appendLine("Total amount: Not calculated")
        }
        append("Formula: ${bags} bags × ${number(bagWeightKg!!)} kg ÷ 100 = ${number(grossQuintals)} quintals")
    } else ""

    Card(
        Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
     , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(uiText("Paddy"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(uiText("Convert bag weights into quintals and optionally calculate the amount at your price per quintal."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                androidx.compose.material3.FilterChip(
                    selected = calculationType == "TYPE1",
                    onClick = { calculationType = "TYPE1" },
                    label = { Text(uiText("Type 1 · Total")) }
                )
                androidx.compose.material3.FilterChip(
                    selected = calculationType == "TYPE2",
                    onClick = { calculationType = "TYPE2" },
                    label = { Text(uiText("Type 2 · Cutting")) }
                )
            }
            OutlinedTextField(
                value = bagsText,
                onValueChange = { bagsText = it.filter(Char::isDigit).take(10) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(uiText("Total bags")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            OutlinedTextField(
                value = bagWeightText,
                onValueChange = { bagWeightText = it.filter { c -> c.isDigit() || c == '.' }.take(12) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(uiText("Weight of single bag (kg)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
            if (calculationType == "TYPE2") {
                Text(uiText("Cutting unit"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    androidx.compose.material3.FilterChip(
                        selected = cuttingMode == "BAG",
                        onClick = { cuttingMode = "BAG" },
                        label = { Text(uiText("Per bag (kg)")) }
                    )
                    androidx.compose.material3.FilterChip(
                        selected = cuttingMode == "QUINTAL",
                        onClick = { cuttingMode = "QUINTAL" },
                        label = { Text(uiText("Per quintal (kg)")) }
                    )
                }
                OutlinedTextField(
                    value = cuttingText,
                    onValueChange = { cuttingText = it.filter { c -> c.isDigit() || c == '.' }.take(12) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (cuttingMode == "BAG") "Cutting for each bag (kg)" else "Cutting for each quintal (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(16) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(uiText("Price per quintal (₹, optional)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            if (valid && grossQuintals != null && finalQuintals != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                 , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(uiText("Calculation result"), style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
                        HorizontalResultLine("Total paddy", "${number(grossQuintals)} quintals")
                        if (calculationType == "TYPE2") {
                            HorizontalResultLine("Total cutting", "${number(cuttingQuintals * 100.0)} kg")
                            HorizontalResultLine("Final paddy", "${number(finalQuintals)} quintals")
                        }
                        if (priceText.isNotBlank() && amount != null) {
                            HorizontalResultLine("Price per quintal", money(pricePerQuintal!!))
                            HorizontalResultLine("Total amount", money(amount))
                        } else {
                            Text(uiText("Add a price per quintal to calculate the total amount."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Text(
                    if (calculationType == "TYPE1")
                        "${bags} bags × ${number(bagWeightKg!!)} kg ÷ 100 = ${number(grossQuintals)} quintals"
                    else if (cuttingMode == "BAG")
                        "${number(grossQuintals)} quintals − (${bags} bags × ${number(cuttingKg!!)} kg ÷ 100) = ${number(finalQuintals)} quintals"
                    else
                        "${number(grossQuintals)} quintals − (${number(grossQuintals)} × ${number(cuttingKg!!)} kg ÷ 100) = ${number(finalQuintals)} quintals",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { shareCalculatorResult(context, "Paddy Calculator", resultText) },
                        modifier = Modifier.weight(1f)
                    ) { Text(uiText("Share image")) }
                    OutlinedButton(
                        onClick = { shareCalculatorResultPdf(context, "Paddy Calculator", resultText) },
                        modifier = Modifier.weight(1f)
                    ) { Text(uiText("Share PDF")) }
                }
            } else {
                Text(uiText("Enter a positive bag count and bag weight. Cutting must be non-negative, and the final paddy weight cannot be negative. Price is optional."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun shareCalculatorResult(context: android.content.Context, title: String, result: String) {
    val navy = android.graphics.Color.rgb(18, 35, 66)
    val teal = android.graphics.Color.rgb(0, 126, 115)
    val gold = android.graphics.Color.rgb(224, 177, 83)
    val ink = android.graphics.Color.rgb(35, 48, 68)
    val muted = android.graphics.Color.rgb(104, 117, 136)
    val canvasWhite = android.graphics.Color.WHITE
    val pale = android.graphics.Color.rgb(244, 248, 252)
    val lines = result.lines().filter { it.isNotBlank() }
    val dataRows = lines.drop(1)
    val width = 1080
    val margin = 64f
    val headerHeight = 300f
    val rowHeights = dataRows.map { if (it.length > 58) 112f else 88f }
    val height = (headerHeight + 38f + rowHeights.sum() + 180f).toInt().coerceAtLeast(900)
    val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    try {
        val canvas = android.graphics.Canvas(bitmap)
        canvas.drawColor(canvasWhite)
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.color = navy
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, p)
        p.color = gold
        canvas.drawRoundRect(64f, 42f, 76f, 220f, 6f, 6f, p)
        try {
            val logo = context.packageManager.getApplicationIcon(context.packageName)
            logo.setBounds(100, 44, 190, 134)
            logo.draw(canvas)
        } catch (_: Exception) {}
        p.color = canvasWhite
        p.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        p.textSize = 54f
        canvas.drawText("PRANITHYA", 100f, 180f, p)
        p.textSize = 32f
        p.typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        canvas.drawText(title, 100f, 228f, p)
        p.color = android.graphics.Color.rgb(193, 211, 231)
        p.textSize = 21f
        p.typeface = android.graphics.Typeface.DEFAULT
        canvas.drawText("PROFESSIONAL CALCULATION SUMMARY", 100f, 268f, p)

        var y = headerHeight + 24f
        dataRows.forEachIndexed { index, line ->
            val h = rowHeights[index]
            val isEmphasis = line.contains("Total amount", true) ||
                line.contains("Final paddy", true) ||
                line.contains("Interest amount", true) ||
                line.contains("Principal + interest", true) ||
                line.contains("Calculated duration", true)
            p.color = if (isEmphasis) android.graphics.Color.rgb(231, 246, 241) else if (index % 2 == 0) pale else canvasWhite
            canvas.drawRoundRect(margin, y, width - margin, y + h - 10f, 22f, 22f, p)
            p.color = if (isEmphasis) teal else muted
            p.textSize = 22f
            p.typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
            val separator = line.indexOf(":")
            val label = if (separator > 0) line.substring(0, separator).trim() else line
            val value = if (separator > 0) line.substring(separator + 1).trim() else ""
            canvas.drawText(label.take(70), margin + 26f, y + 34f, p)
            p.color = if (isEmphasis) navy else ink
            p.textSize = if (isEmphasis) 32f else 27f
            p.typeface = if (isEmphasis) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
            val valueText = if (value.isBlank()) "" else value
            val maxChars = 54
            if (valueText.isNotBlank()) {
                val chunks = valueText.chunked(maxChars)
                chunks.take(2).forEachIndexed { j, chunk ->
                    canvas.drawText(chunk, margin + 26f, y + 68f + j * 30f, p)
                }
            }
            y += h
        }
        val footerTop = height - 132f
        p.color = navy
        canvas.drawRoundRect(38f, footerTop, width - 38f, height - 28f, 24f, 24f, p)
        p.color = gold
        canvas.drawRoundRect(64f, footerTop + 24f, 72f, height - 52f, 4f, 4f, p)
        p.color = canvasWhite
        p.textSize = 22f
        p.typeface = android.graphics.Typeface.DEFAULT_BOLD
        canvas.drawText("PRANITHYA  •  Personal finance, clearly organised", 94f, footerTop + 45f, p)
        p.textSize = 18f
        p.typeface = android.graphics.Typeface.DEFAULT
        canvas.drawText("For reference only  •  Please verify figures before use", 94f, footerTop + 78f, p)
        val directory = java.io.File(context.cacheDir, "shared_reports").apply { mkdirs() }
        val file = java.io.File(directory, "PRANITHYA-Calculator-Result.png")
        java.io.FileOutputStream(file).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        shareCalculatorFile(context, title, file, false)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not share calculation: " + (e.message ?: "unknown error"), Toast.LENGTH_LONG).show()
    } finally {
        bitmap.recycle()
    }
}

private fun shareCalculatorResultPdf(context: android.content.Context, title: String, result: String) {
    val navy = android.graphics.Color.rgb(18, 35, 66)
    val teal = android.graphics.Color.rgb(0, 126, 115)
    val gold = android.graphics.Color.rgb(224, 177, 83)
    val ink = android.graphics.Color.rgb(35, 48, 68)
    val muted = android.graphics.Color.rgb(104, 117, 136)
    val pale = android.graphics.Color.rgb(244, 248, 252)
    val rows = result.lines().filter { it.isNotBlank() }.drop(1)
    val directory = java.io.File(context.cacheDir, "shared_reports").apply { mkdirs() }
    val file = java.io.File(directory, "PRANITHYA-Calculator-Result.pdf")
    val doc = android.graphics.pdf.PdfDocument()
    try {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 32f
        var index = 0
        var pageNo = 1
        do {
            val page = doc.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNo).create())
            val canvas = page.canvas
            canvas.drawColor(android.graphics.Color.WHITE)
            val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            p.color = navy
            canvas.drawRoundRect(18f, 18f, pageWidth - 18f, 132f, 14f, 14f, p)
            p.color = gold
            canvas.drawRoundRect(34f, 34f, 39f, 112f, 3f, 3f, p)
            try {
                val drawable = context.packageManager.getApplicationIcon(context.packageName)
                val logo = android.graphics.Bitmap.createBitmap(36, 36, android.graphics.Bitmap.Config.ARGB_8888)
                val logoCanvas = android.graphics.Canvas(logo)
                drawable.setBounds(0, 0, 36, 36)
                drawable.draw(logoCanvas)
                canvas.drawBitmap(logo, 52f, 31f, p)
                logo.recycle()
            } catch (_: Exception) {}
            p.color = android.graphics.Color.WHITE
            p.typeface = android.graphics.Typeface.DEFAULT_BOLD
            p.textSize = 23f
            canvas.drawText("PRANITHYA", 96f, 53f, p)
            p.textSize = 14f
            p.typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
            canvas.drawText(title.take(48), 52f, 84f, p)
            p.color = android.graphics.Color.rgb(202, 218, 237)
            p.textSize = 8.5f
            canvas.drawText("PROFESSIONAL CALCULATION SUMMARY", 52f, 108f, p)

            var y = 148f
            val maxY = pageHeight - 62f
            while (index < rows.size) {
                val line = rows[index]
                val colon = line.indexOf(":")
                val label = if (colon > 0) line.substring(0, colon).trim() else line
                val value = if (colon > 0) line.substring(colon + 1).trim() else ""
                val chunks = value.chunked(52).ifEmpty { listOf("") }
                val cardHeight = maxOf(42f, 23f + chunks.size * 14f)
                if (y + cardHeight > maxY) break
                val emphasized = line.contains("Total amount", true) ||
                    line.contains("Final paddy", true) ||
                    line.contains("Interest amount", true) ||
                    line.contains("Principal + interest", true)
                p.color = if (emphasized) android.graphics.Color.rgb(231, 246, 241) else if (index % 2 == 0) pale else android.graphics.Color.WHITE
                canvas.drawRoundRect(margin, y, pageWidth - margin, y + cardHeight - 4f, 8f, 8f, p)
                p.color = if (emphasized) teal else muted
                p.textSize = 8.5f
                p.typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                canvas.drawText(label.take(72), margin + 12f, y + 14f, p)
                p.color = if (emphasized) navy else ink
                p.textSize = if (emphasized) 12.5f else 10.5f
                p.typeface = if (emphasized) android.graphics.Typeface.DEFAULT_BOLD else android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                chunks.take(3).forEachIndexed { j, chunk -> canvas.drawText(chunk, margin + 12f, y + 30f + j * 13f, p) }
                y += cardHeight + 5f
                index++
            }
            p.color = navy
            canvas.drawRoundRect(18f, pageHeight - 49f, pageWidth - 18f, pageHeight - 16f, 8f, 8f, p)
            p.color = android.graphics.Color.WHITE
            p.textSize = 8f
            p.typeface = android.graphics.Typeface.DEFAULT
            canvas.drawText("PRANITHYA  •  Verify figures before use", 30f, pageHeight - 29f, p)
            p.textAlign = android.graphics.Paint.Align.RIGHT
            canvas.drawText("Page $pageNo", pageWidth - 30f, pageHeight - 29f, p)
            p.textAlign = android.graphics.Paint.Align.LEFT
            doc.finishPage(page)
            pageNo++
        } while (index < rows.size)
        java.io.FileOutputStream(file).use { doc.writeTo(it) }
        shareCalculatorFile(context, title, file, true)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not create calculator PDF: " + (e.message ?: "unknown error"), Toast.LENGTH_LONG).show()
    } finally {
        doc.close()
    }
}

private fun shareCalculatorFile(context: android.content.Context, title: String, file: java.io.File, asPdf: Boolean) {
    val uri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = if (asPdf) "application/pdf" else "image/png"
        putExtra(android.content.Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newUri(context.contentResolver, if (asPdf) "PRANITHYA PDF" else "PRANITHYA image", uri)
        putExtra(android.content.Intent.EXTRA_SUBJECT, "PRANITHYA — " + title)
        putExtra(android.content.Intent.EXTRA_TEXT, "PRANITHYA " + title + " result. For reference only; no saved loan records changed.")
        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(android.content.Intent.createChooser(intent, if (asPdf) "Share calculator PDF" else "Share calculator image"))
}
@Composable
private fun HorizontalResultLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(10.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary, textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

private fun titleCaseName(name: String): String =
    name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.joinToString(" ") { word ->
        word.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
    }

@Composable
private fun PeopleScreen(modifier: Modifier, loans: List<LoanEntity>, payments: List<PaymentEntity>, balance: (LoanEntity) -> Double) {
    var selectedPersonKey by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val people = loans.flatMap { loan ->
        listOf(loan.personName, loan.personName2, loan.personName3)
            .filter { it.isNotBlank() }
            .map { it.trim() to loan }
    }.groupBy({ it.first.lowercase(Locale.ROOT) }, { it }).toSortedMap()
    val visiblePeople = people.filter { (key, entries) ->
        key.contains(searchQuery.trim(), ignoreCase = true) ||
            titleCaseName(entries.firstOrNull()?.first ?: key).contains(searchQuery.trim(), ignoreCase = true)
    }
    val totalPeopleOutstanding = loans.distinctBy { it.id }.sumOf(balance)
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(uiText("People"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(uiText("A clear view of every relationship and the balance across their loan records."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(uiText("PEOPLE TRACKED"), style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(people.size.toString(), style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(uiText("Total outstanding"), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(money(totalPeopleOutstanding), style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
        item {
            OutlinedTextField(searchQuery, { searchQuery = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text(uiText("Search people")) }, leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true)
        }
        if (visiblePeople.isEmpty()) item {
            if (people.isEmpty()) EmptyState("No people yet", "Your borrower and lender list will appear here.")
            else EmptyState("No matching people", "Try another name.")
        }
        items(visiblePeople.keys.toList(), key = { it }) { personKey ->
            val entries = visiblePeople[personKey].orEmpty()
            val name = titleCaseName(entries.firstOrNull()?.first ?: personKey)
            val records = entries.map { it.second }.distinctBy { it.id }
            val lentTotal = records.filter { it.direction == "LENT" }.sumOf(balance)
            val borrowedTotal = records.filter { it.direction == "BORROWED" || it.direction == "BORROWED_FOR_OTHER" }.sumOf(balance)
            val combinedTotal = lentTotal + borrowedTotal
            Card(Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)).clickable { selectedPersonKey = personKey },
                shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(name.split(" ").take(2).mapNotNull { it.firstOrNull()?.toString() }.joinToString(""),
                                Modifier.padding(horizontal = 13.dp, vertical = 11.dp), fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(uiText("${records.size} loan ${if (records.size == 1) "record" else "records"}"),
                                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(money(combinedTotal), style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    DetailLine("You lent", money(lentTotal))
                    DetailLine("You borrowed / for someone", money(borrowedTotal))
                    Text(amountInWords(combinedTotal), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    val selectedEntries = selectedPersonKey?.let { people[it] }.orEmpty()
    if (selectedPersonKey != null) {
        val selectedName = titleCaseName(selectedEntries.firstOrNull()?.first ?: selectedPersonKey.orEmpty())
        val selectedLoans = selectedEntries.map { it.second }.distinctBy { it.id }.sortedByDescending { it.startDate }
        val selectedPayments = payments.filter { payment -> selectedLoans.any { it.id == payment.loanId } }.sortedByDescending { it.paidAt }
        val principalTotal = selectedLoans.sumOf { it.principal }
        val selectedSnapshots = selectedLoans.associate { entry ->
            entry.id to loanBalance(entry, payments.filter { it.loanId == entry.id }, System.currentTimeMillis())
        }
        val interestTotal = selectedSnapshots.values.sumOf { it.interestOutstanding }
        val paidTotal = selectedPayments.sumOf { it.amount }
        val dueTotal = selectedLoans.sumOf(balance)
        Dialog(onDismissRequest = { selectedPersonKey = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxWidth(0.96f).fillMaxHeight(0.92f), shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.background, tonalElevation = 8.dp) {
                Column {
                    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(selectedName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(uiText("${selectedLoans.size} related loan records"), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { selectedPersonKey = null }) { Text(uiText("Close")) }
                    }
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(uiText("TOTAL OUTSTANDING"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text(money(dueTotal), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                                DetailLine("Combined principal", money(principalTotal))
                                DetailLine("Accrued interest", money(interestTotal))
                                DetailLine("Payments recorded", money(paidTotal))
                                DetailLine("Loan records", selectedLoans.size.toString())
                            }
                        }
                        selectedLoans.forEachIndexed { index, loan ->
                            val loanPayments = selectedPayments.filter { it.loanId == loan.id }
                            val peopleLabel = listOf(loan.personName, loan.personName2, loan.personName3)
                                .filter { it.isNotBlank() }.joinToString(" → ")
                            val directionLabel = when (loan.direction) {
                                "LENT" -> "You lent"
                                "BORROWED_FOR_OTHER" -> "Borrowed for someone else"
                                else -> "You borrowed"
                            }
                            Card(Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                                shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text(uiText("LOAN RECORD ${index + 1}  ·  ID #${loan.id}"), style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    DetailLine("People linked", peopleLabel)
                                    DetailLine("Direction", directionLabel)
                                    DetailLine("Loan date", formatDate(loan.startDate))
                                    DetailLine("Principal", money(loan.principal))
                                    DetailLine("Interest rate", "${loan.monthlyRate}% per month")
                                    DetailLine("Accrued interest", money(loanBalance(loan, loanPayments, System.currentTimeMillis()).interestOutstanding))
                                    DetailLine("Amount paid", money(loanPayments.sumOf { it.amount }))
                                    DetailLine("Current balance", money(balance(loan)))
                                    DetailLine("Due date", loan.dueDate?.let { formatDate(it) } ?: "Not set")
                                    DetailLine("Notes", loan.note.ifBlank { "—" })
                                    Text(uiText("Payment records (${loanPayments.size})"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (loanPayments.isEmpty()) Text(uiText("No payments recorded for this loan."),
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    loanPayments.forEach { payment ->
                                        Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)).padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            DetailLine(formatDate(payment.paidAt), money(payment.amount))
                                            DetailLine("Method", payment.paymentMethod)
                                            if (payment.referenceNumber.isNotBlank()) DetailLine("Reference", payment.referenceNumber)
                                            if (payment.note.isNotBlank()) DetailLine("Note", payment.note)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticsScreen(
    modifier: Modifier, loans: List<LoanEntity>, payments: List<PaymentEntity>,
    balance: (LoanEntity) -> Double, outstanding: Double, principal: Double,
    paddyRecords: List<SeasonPaddyEntity>
) {
    var selectedDetail by remember { mutableStateOf<Pair<String, String>?>(null) }
    val lent = loans.filter { it.direction == "LENT" }
    val borrowed = loans.filter { it.direction == "BORROWED" || it.direction == "BORROWED_FOR_OTHER" }
    val lentBalance = lent.sumOf(balance)
    val borrowedBalance = borrowed.sumOf(balance)
    val paymentSum = payments.sumOf { it.amount }
    val interestNow = loans.sumOf { loan ->
        loanBalance(loan, payments.filter { it.loanId == loan.id }, System.currentTimeMillis()).interestOutstanding
    }
    val peopleCount = loans.flatMap { listOf(it.personName, it.personName2, it.personName3) }
        .filter { it.isNotBlank() }.map { it.trim().lowercase(Locale.ROOT) }.distinct().size
    val recentMonths = (5 downTo 0).map { java.time.YearMonth.now().minusMonths(it.toLong()) }
    fun inMonth(timestamp: Long, month: java.time.YearMonth): Boolean =
        Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).let { it.year == month.year && it.monthValue == month.monthValue }
    fun endOfMonth(month: java.time.YearMonth) =
        month.atEndOfMonth().atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val paymentBars = recentMonths.map { month -> month.month.name.take(3) to payments.filter { inMonth(it.paidAt, month) }.sumOf { it.amount } }
    val balanceTrend = recentMonths.map { month ->
        val cutoff = endOfMonth(month)
        month.month.name.take(3) to loans.filter { it.startDate <= cutoff }.sumOf { loan ->
            loanBalance(loan, payments.filter { it.loanId == loan.id && it.paidAt <= cutoff }, cutoff).totalDue
        }
    }
    val currentCount = loans.count { balance(it) > 0 && it.dueDate != null && it.dueDate >= System.currentTimeMillis() }
    val overdueCount = loans.count { balance(it) > 0 && it.dueDate != null && it.dueDate < System.currentTimeMillis() }
    val noDueDateCount = loans.count { balance(it) > 0 && it.dueDate == null }
    val allocatedByMonth = mutableMapOf<String, Pair<Double, Double>>()
    loans.forEach { loan ->
        payments.filter { it.loanId == loan.id }.sortedBy { it.paidAt }.forEach { payment ->
            val before = loanBalance(loan, payments.filter { it.loanId == loan.id && it.paidAt < payment.paidAt }, payment.paidAt)
            val interestPart = minOf(payment.amount, before.interestOutstanding)
            val principalPart = (payment.amount - interestPart).coerceAtLeast(0.0)
            val key = Instant.ofEpochMilli(payment.paidAt).atZone(ZoneId.systemDefault())
                .let { java.time.YearMonth.of(it.year, it.monthValue).toString() }
            val prior = allocatedByMonth[key] ?: (0.0 to 0.0)
            allocatedByMonth[key] = (prior.first + principalPart) to (prior.second + interestPart)
        }
    }
    val stackedPayments = recentMonths.map { month ->
        val split = allocatedByMonth[month.toString()] ?: (0.0 to 0.0)
        Triple(month.month.name.take(3), split.first, split.second)
    }
    val grouped = recentMonths.map { month ->
        val monthlyLoans = loans.filter { inMonth(it.startDate, month) }
        Triple(month.month.name.take(3), monthlyLoans.filter { it.direction == "LENT" }.sumOf { it.principal },
            monthlyLoans.filter { it.direction == "BORROWED" || it.direction == "BORROWED_FOR_OTHER" }.sumOf { it.principal })
    }
    val cashFlow = recentMonths.map { month ->
        Triple(month.month.name.take(3), loans.filter { inMonth(it.startDate, month) }.sumOf { it.principal },
            payments.filter { inMonth(it.paidAt, month) }.sumOf { it.amount })
    }
    val people = loans.flatMap { loan ->
        listOf(loan.personName, loan.personName2, loan.personName3).filter { it.isNotBlank() }.map { it.trim() to loan }
    }.groupBy({ it.first.lowercase(Locale.ROOT) }, { it })
    val paddyBags = paddyRecords.sumOf { it.bags }
    val paddyQuintals = paddyRecords.sumOf { paddyNetQuintals(it) }
    val paddyCutting = paddyRecords.sumOf { paddyCuttingKg(it) }
    val paddyValue = paddyRecords.sumOf { paddyNetValue(it) }
    val paddyPaid = paddyRecords.sumOf { it.paidAmount }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(uiText("Statistics & reports"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(uiText("Financial performance"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ReportStatusBadge(if (overdueCount > 0) "Action needed" else "On track",
                if (overdueCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary)
        }
        GlassPanel("Loan overview", "Current position across all loan records") {
            DetailLine("Outstanding", money(outstanding))
            DetailLine("Principal", money(principal))
            DetailLine("Interest accrued", money(interestNow))
            DetailLine("Payments recorded", money(paymentSum))
            DetailLine("People tracked", peopleCount.toString())
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Money lent", money(lentBalance), Modifier.weight(1f))
            StatCard("Money borrowed", money(borrowedBalance), Modifier.weight(1f))
        }
        GlassPanel("Lending position", "Outstanding balances by direction") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PortfolioDonut(lentBalance, borrowedBalance, Modifier.size(116.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LegendRow("Lent", MaterialTheme.colorScheme.primary, money(lentBalance))
                    LegendRow("Borrowed", MaterialTheme.colorScheme.tertiary, money(borrowedBalance))
                }
            }
        }
        GlassPanel("Repayments by month", "Tap a month to inspect recorded payments") {
            PaymentBars(paymentBars) { month, amount -> selectedDetail = "$month repayments" to "Recorded payments: ${money(amount)}" }
        }
        GlassPanel("Payment allocation", "Estimated split between principal and interest") {
            StackedPaymentChart(stackedPayments) { month, principalPart, interestPart ->
                selectedDetail = "$month allocation" to "Principal estimate: ${money(principalPart)}\nInterest estimate: ${money(interestPart)}\nTotal: ${money(principalPart + interestPart)}"
            }
        }
        GlassPanel("Outstanding balance trend", "Month-end balance · tap a month") {
            TrendLineChart(balanceTrend) { month, value ->
                selectedDetail = "$month outstanding" to "Estimated month-end balance: ${money(value)}"
            }
        }
        GlassPanel("Loan status", "Records with an outstanding balance") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportStatusBadge("Current · $currentCount", MaterialTheme.colorScheme.tertiary)
                ReportStatusBadge("Overdue · $overdueCount", MaterialTheme.colorScheme.error)
            }
            ReportStatusBadge("No due date · $noDueDateCount", MaterialTheme.colorScheme.secondary)
        }
        GlassPanel("New lending by month", "Tap a month to compare lent and borrowed amounts") {
            GroupedDirectionChart(grouped) { month, lentAmount, borrowedAmount ->
                selectedDetail = "$month new loans" to "Money lent: ${money(lentAmount)}\nMoney borrowed: ${money(borrowedAmount)}"
            }
        }
        GlassPanel("New loans vs repayments", "Monthly principal recorded and payments made or received") {
            CashFlowBridgeChart(cashFlow) { month, originations, repayments ->
                selectedDetail = "$month cash flow" to "New loan principal: ${money(originations)}\nPayments: ${money(repayments)}"
            }
        }
        if (people.isNotEmpty()) {
            GlassPanel("People breakdown", "Tap a person to inspect their position") {
                people.toSortedMap().forEach { (_, entries) ->
                    val person = titleCaseName(entries.first().first)
                    val personLoans = entries.map { it.second }.distinctBy { it.id }
                    val due = personLoans.sumOf(balance)
                    Row(Modifier.fillMaxWidth().clickable {
                        selectedDetail = person to "Loan records: ${personLoans.size}\nPrincipal: ${money(personLoans.sumOf { it.principal })}\nOutstanding: ${money(due)}"
                    }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(person, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(uiText("${personLoans.size} loan record(s)"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(money(due), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        GlassPanel("Paddy report", "Harvest and settlement totals") {
            DetailLine("Recorded lots", paddyRecords.size.toString())
            DetailLine("Bags", paddyBags.toString())
            DetailLine("Cutting deducted", "${paddyNumber(paddyCutting)} kg")
            DetailLine("Net weight", "${paddyNumber(paddyQuintals)} quintals")
            DetailLine("Estimated value", money(paddyValue))
            DetailLine("Paid", money(paddyPaid))
            DetailLine("Remaining", money((paddyValue - paddyPaid).coerceAtLeast(0.0)))
            if (paddyRecords.isNotEmpty()) paddyRecords.groupBy { it.seasonName.trim() }.toSortedMap().forEach { (season, lots) ->
                DetailLine(season, "${lots.sumOf { it.bags }} bags · ${paddyNumber(lots.sumOf { paddyNetQuintals(it) })} qtl")
            }
        }
        selectedDetail?.let { (title, detail) ->
            AlertDialog(onDismissRequest = { selectedDetail = null }, title = { Text(title) },
                text = { Text(detail, style = MaterialTheme.typography.bodyMedium) },
                confirmButton = { TextButton(onClick = { selectedDetail = null }) { Text(uiText("Done")) } })
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ReportStatusBadge(label: String, color: Color) {
    Surface(shape = RoundedCornerShape(50), color = color.copy(alpha = 0.14f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.32f))) {
        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
    }
}

@Composable
private fun GlassPanel(title: String, subtitle: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            content()
        }
    }
}

@Composable
private fun PortfolioDonut(lent: Double, borrowed: Double, modifier: Modifier = Modifier) {
    val total = lent + borrowed
    val colors = MaterialTheme.colorScheme
    Canvas(modifier) {
        val stroke = 24.dp.toPx()
        val diameter = size.minDimension - stroke
        val topLeft = androidx.compose.ui.geometry.Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)
        drawArc(colors.surfaceVariant, -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        if (total > 0.0) {
            val lentSweep = (lent / total * 360.0).toFloat()
            drawArc(colors.primary, -90f, lentSweep, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(colors.tertiary, -90f + lentSweep, (borrowed / total * 360.0).toFloat(), false,
                topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun LegendRow(label: String, color: Color, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(Modifier.size(10.dp), shape = RoundedCornerShape(50), color = color) {}
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ComparisonBar(label: String, value: Double, maxValue: Double, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(money(value), style = MaterialTheme.typography.labelLarge)
        }
        androidx.compose.foundation.layout.Box(
            Modifier.fillMaxWidth().height(12.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50))
        ) {
            val fraction = if (maxValue <= 0.0) 0f else (value / maxValue).toFloat().coerceIn(0f, 1f)
            androidx.compose.foundation.layout.Box(
                Modifier.fillMaxWidth(fraction).height(12.dp).background(color, RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun PaymentBars(data: List<Pair<String, Double>>, onSelect: (String, Double) -> Unit) {
    val maxValue = data.maxOfOrNull { it.second } ?: 0.0
    Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom) {
        data.forEach { (month, amount) ->
            Column(Modifier.weight(1f).fillMaxSize().clickable { onSelect(month, amount) }, horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom) {
                Text(if (amount > 0) shortMoney(amount) else "—", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Spacer(Modifier.height(5.dp))
                val fraction = if (maxValue <= 0.0) 0.025f else (amount / maxValue).toFloat().coerceIn(0.025f, 1f)
                androidx.compose.foundation.layout.Box(
                    Modifier.fillMaxWidth(0.72f).fillMaxHeight(fraction).background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.72f), MaterialTheme.colorScheme.primary)),
                        RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                    )
                )
                Spacer(Modifier.height(7.dp))
                Text(month, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun DataNeededPanel(title: String, description: String) {
    Card(modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            Text(uiText("Needs more data"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StackedPaymentChart(data: List<Triple<String, Double, Double>>, onSelect: (String, Double, Double) -> Unit) {
    val maxValue = data.maxOfOrNull { it.second + it.third } ?: 0.0
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.Bottom) {
            data.forEach { (label, principalPart, interestPart) ->
                Column(Modifier.weight(1f).fillMaxHeight().clickable { onSelect(label, principalPart, interestPart) }, horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom) {
                    Text(shortMoney(principalPart + interestPart), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    Spacer(Modifier.height(4.dp))
                    val totalHeight = if (maxValue <= 0.0) 2f else 100f * ((principalPart + interestPart) / maxValue).toFloat()
                    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth(0.65f).height(totalHeight.dp)) {
                        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
                            if (maxValue > 0.0) {
                                androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth()
                                    .height((100f * (interestPart / maxValue).toFloat()).dp)
                                    .background(MaterialTheme.colorScheme.tertiary))
                                androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth()
                                    .height((100f * (principalPart / maxValue).toFloat()).dp)
                                    .background(MaterialTheme.colorScheme.primary))
                            }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LegendRow("Principal estimate", MaterialTheme.colorScheme.primary, "Allocated")
            LegendRow("Interest estimate", MaterialTheme.colorScheme.tertiary, "Allocated")
        }
    }
}

@Composable
private fun TrendLineChart(data: List<Pair<String, Double>>, onSelect: (String, Double) -> Unit) {
    val maxValue = data.maxOfOrNull { it.second } ?: 0.0
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(150.dp)) {
            if (data.isNotEmpty()) {
                val pad = 12.dp.toPx()
                val w = (size.width - 2 * pad).coerceAtLeast(1f)
                val h = (size.height - 2 * pad).coerceAtLeast(1f)
                val pts = data.mapIndexed { i, item ->
                    val x = if (data.size == 1) size.width / 2f else pad + w * i / (data.size - 1)
                    val y = size.height - pad - if (maxValue <= 0.0) h else h * (item.second / maxValue).toFloat()
                    androidx.compose.ui.geometry.Offset(x, y)
                }
                for (step in 0..3) {
                    val y = pad + h * step / 3f
                    drawLine(colors.outlineVariant, androidx.compose.ui.geometry.Offset(pad, y),
                        androidx.compose.ui.geometry.Offset(size.width - pad, y), strokeWidth = 1.dp.toPx())
                }
                pts.zipWithNext().forEach { (a, b) -> drawLine(colors.primary, a, b, 3.dp.toPx(), cap = StrokeCap.Round) }
                pts.forEach { drawCircle(colors.primary, 4.dp.toPx(), it) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            data.forEach { (label, value) -> Text(label, modifier = Modifier.clickable { onSelect(label, value) }.padding(horizontal = 3.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall) }
        }
        Text("Latest: " + (data.lastOrNull()?.second?.let { money(it) } ?: money(0.0)),
            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HealthDonut(current: Int, overdue: Int, noDueDate: Int, modifier: Modifier = Modifier) {
    val total = current + overdue + noDueDate
    val colors = MaterialTheme.colorScheme
    Canvas(modifier) {
        val stroke = 24.dp.toPx()
        val diameter = size.minDimension - stroke
        val topLeft = androidx.compose.ui.geometry.Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)
        drawArc(colors.surfaceVariant, -90f, 360f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        if (total > 0) {
            val a = current.toFloat() / total * 360f
            val b = overdue.toFloat() / total * 360f
            val c = noDueDate.toFloat() / total * 360f
            drawArc(colors.primary, -90f, a, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
            drawArc(colors.secondary, -90f + a, b, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
            drawArc(colors.tertiary, -90f + a + b, c, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
        }
    }
}

@Composable
private fun GroupedDirectionChart(data: List<Triple<String, Double, Double>>, onSelect: (String, Double, Double) -> Unit) {
    val maxValue = data.maxOfOrNull { maxOf(it.second, it.third) } ?: 0.0
    Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom) {
        data.forEach { (label, lent, borrowed) ->
            Column(Modifier.weight(1f).fillMaxHeight().clickable { onSelect(label, lent, borrowed) }, horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                    val h1 = if (maxValue <= 0.0) 2.dp else (86f * (lent / maxValue).toFloat()).dp
                    val h2 = if (maxValue <= 0.0) 2.dp else (86f * (borrowed / maxValue).toFloat()).dp
                    androidx.compose.foundation.layout.Box(Modifier.width(12.dp).height(h1).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)))
                    Spacer(Modifier.width(3.dp))
                    androidx.compose.foundation.layout.Box(Modifier.width(12.dp).height(h2).background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)))
                }
                Spacer(Modifier.height(6.dp))
                Text(label, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun CashFlowBridgeChart(data: List<Triple<String, Double, Double>>, onSelect: (String, Double, Double) -> Unit) {
    val maxValue = data.maxOfOrNull { maxOf(it.second, it.third) } ?: 0.0
    Row(Modifier.fillMaxWidth().height(164.dp), horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.Bottom) {
        data.forEach { (label, originations, repayments) ->
            Column(Modifier.weight(1f).fillMaxHeight().clickable { onSelect(label, originations, repayments) }, horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom) {
                Text(shortMoney(originations), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                val h1 = if (maxValue <= 0.0) 2.dp else (78f * (originations / maxValue).toFloat()).dp
                androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth(0.62f).height(h1)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
                Spacer(Modifier.height(4.dp))
                val h2 = if (maxValue <= 0.0) 2.dp else (78f * (repayments / maxValue).toFloat()).dp
                androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth(0.62f).height(h2)
                    .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
                Spacer(Modifier.height(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LegendRow("Originations", MaterialTheme.colorScheme.primary, "New principal")
        LegendRow("Repayments", MaterialTheme.colorScheme.secondary, "Recorded payments")
    }
}

private fun shortMoney(value: Double): String = when {
    value >= 10000000 -> "₹%.1fCr".format(Locale.getDefault(), value / 10000000)
    value >= 100000 -> "₹%.1fL".format(Locale.getDefault(), value / 100000)
    value >= 1000 -> "₹%.1fK".format(Locale.getDefault(), value / 1000)
    else -> "₹%.0f".format(Locale.getDefault(), value)
}

@Composable
private fun AppLockSettings(
    pinConfigured: Boolean,
    fingerprintEnabled: Boolean,
    onSetPin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onFingerprintChange: (Boolean) -> Unit
) {
    var showPinSetup by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Card(
        Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(uiText("App lock"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(uiText(if (pinConfigured) "Your records are protected by a 6-digit PIN." else "Add a 6-digit PIN so other people cannot open your loan records."))
            if (pinConfigured) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(uiText("Fingerprint unlock"), fontWeight = FontWeight.SemiBold)
                        Text(uiText("Use your phone fingerprint when available."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = fingerprintEnabled, onCheckedChange = onFingerprintChange)
                }
                TextButton(onClick = { pin = ""; confirmPin = ""; error = ""; showPinSetup = true }) { Text(uiText("Change 6-digit PIN")) }
                TextButton(onClick = onDisablePin) { Text(uiText("Turn off app lock")) }
            } else {
                OutlinedButton(onClick = { pin = ""; confirmPin = ""; error = ""; showPinSetup = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(uiText("Set 6-digit PIN"))
                }
            }
        }
    }
    if (showPinSetup) {
        AlertDialog(
            onDismissRequest = { showPinSetup = false },
            title = { Text(uiText(if (pinConfigured) "Change app PIN" else "Set app PIN")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(uiText("Choose a 6-digit number. You will need it to open PRANITHYA."))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.all(Char::isDigit) && it.length <= 6) pin = it },
                        label = { Text(uiText("6-digit PIN"), color = PranikaPalette.secondaryText, style = MaterialTheme.typography.labelMedium) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { if (it.all(Char::isDigit) && it.length <= 6) confirmPin = it },
                        label = { Text(uiText("Enter PIN again")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (pin.length != 6) error = "PIN must contain exactly 6 digits."
                    else if (pin != confirmPin) error = "The PINs do not match."
                    else { onSetPin(pin); showPinSetup = false }
                }) { Text(uiText("Save PIN")) }
            },
            dismissButton = { TextButton(onClick = { showPinSetup = false }) { Text(uiText("Cancel")) } }
        )
    }
}

@Composable
private fun PinUnlockDialog(
    fingerprintEnabled: Boolean,
    fingerprintFailures: Int,
    onUnlock: (String) -> Boolean,
    onFingerprintFailureCount: (Int) -> Unit,
    onFingerprint: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val pinFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val showPin = !fingerprintEnabled || fingerprintFailures >= 1
    LaunchedEffect(Unit) {
        if (fingerprintEnabled) onFingerprint()
    }
    LaunchedEffect(fingerprintFailures) {
        if (fingerprintFailures >= 3) {
            pinFocus.requestFocus()
            keyboard?.show()
        }
    }
    LaunchedEffect(pin) {
        if (pin.length == 6) {
            if (onUnlock(pin)) {
                error = ""
                pin = ""
                onFingerprintFailureCount(0)
            } else {
                pin = ""
                error = "That PIN is not correct. Try again."
            }
        }
    }
    Dialog(onDismissRequest = {}) {
        val glassShape = RoundedCornerShape(30.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .clip(glassShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xF2222A33),
                            Color(0xF111171E),
                            Color(0xF21A2029)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            Color(0x99FFFFFF),
                            Color(0x55D99548),
                            Color(0x447E9BAA)
                        )
                    ),
                    glassShape
                )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF34302B), Color(0xFF171D23), Color(0xFF202A30))
                            )
                        )
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(Color(0x99FFFFFF), Color(0x88E8913C), Color(0x447E9BAA))
                            ),
                            RoundedCornerShape(25.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = R.drawable.ic_app_logo),
                        contentDescription = "PRANITHYA app icon",
                        modifier = Modifier.size(58.dp)
                    )
                }
                Text(uiText("Welcome back"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PranikaPalette.text
                )
                Text(uiText("PRANITHYA is locked"),
                    style = MaterialTheme.typography.titleMedium,
                    color = PranikaPalette.amber
                )
                Text(
                    if (fingerprintEnabled && fingerprintFailures < 3) "Use your fingerprint to open your private loan records." else "Enter your 6-digit PIN to continue.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PranikaPalette.secondaryText,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                if (showPin) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { value ->
                            if (value.all(Char::isDigit) && value.length <= 6) {
                                pin = value
                                error = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(pinFocus),
                        label = { Text(uiText("6-digit PIN")) },
                        placeholder = { Text(uiText("••••••"), color = PranikaPalette.muted, style = MaterialTheme.typography.bodyLarge) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = PranikaPalette.text),
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PranikaPalette.text,
                            unfocusedTextColor = PranikaPalette.text,
                            focusedLabelColor = PranikaPalette.amber,
                            unfocusedLabelColor = PranikaPalette.secondaryText,
                            focusedPlaceholderColor = PranikaPalette.muted,
                            unfocusedPlaceholderColor = PranikaPalette.muted,
                            cursorColor = PranikaPalette.amber,
                            focusedBorderColor = PranikaPalette.amber,
                            unfocusedBorderColor = Color(0xFF56616B),
                            focusedContainerColor = Color(0xFF11171D),
                            unfocusedContainerColor = Color(0xFF11171D)
                        )
                    )
                    if (error.isNotBlank()) {
                        Text(error, color = PranikaPalette.negative, style = MaterialTheme.typography.bodySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                    Text(uiText("Your PIN is checked automatically when you enter the last digit."), style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                if (fingerprintEnabled) {
                    OutlinedButton(
                        onClick = {
                            error = ""
                            onFingerprint()
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(uiText("Try fingerprint again"), color = PranikaPalette.amber, style = MaterialTheme.typography.labelLarge)
                    }
                }
                if (!showPin && fingerprintEnabled) {
                    Text(uiText("If fingerprint does not work, choose Use PIN on the fingerprint prompt."), style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                if (showPin && !fingerprintEnabled) {
                    Text(uiText("Enter your PIN above. No extra button is needed."), style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun BackupScreen(
    modifier: Modifier,
    pinConfigured: Boolean,
    fingerprintEnabled: Boolean,
    onSetPin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onFingerprintChange: (Boolean) -> Unit,
    backupStatus: String,
    onBackupNow: () -> Unit,
    onRecoverDeviceBackup: () -> Unit,
    onExport: () -> Unit,
    onExportPortable: () -> Unit,
    onImport: () -> Unit
) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(uiText("Backup & Security"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(uiText("Keep your records backed up and protect access to the app."),
            style = MaterialTheme.typography.bodyMedium, color = PranikaPalette.secondaryText)
        Card(
            Modifier.fillMaxWidth().border(1.dp, PranikaPalette.hairline, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated, contentColor = PranikaPalette.text),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Icon(Icons.Filled.FileDownload, contentDescription = null, tint = PranikaPalette.amber)
                    Text(uiText("Backup"), style = MaterialTheme.typography.titleMedium, color = PranikaPalette.text)
                }
                Text(uiText("Save a copy of your records or export one to a location you choose."),
                    style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText)
                OutlinedButton(onClick = onBackupNow, modifier = Modifier.fillMaxWidth()) { Text(uiText("Back up now")) }
                OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text(uiText("Export protected backup")) }
                OutlinedButton(onClick = onExportPortable, modifier = Modifier.fillMaxWidth()) { Text(uiText("Save a portable copy")) }
                Box(Modifier.fillMaxWidth().height(1.dp).background(PranikaPalette.hairline))
                Text(uiText("Backup status"), style = MaterialTheme.typography.labelLarge, color = PranikaPalette.text)
                Text(backupStatus, style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText)
            }
        }
        Card(
            Modifier.fillMaxWidth().border(1.dp, PranikaPalette.hairline, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated, contentColor = PranikaPalette.text),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Icon(Icons.Filled.FileUpload, contentDescription = null, tint = PranikaPalette.amber)
                    Text(uiText("Restore"), style = MaterialTheme.typography.titleMedium, color = PranikaPalette.text)
                }
                Text(uiText("Recover a saved copy or choose a backup file."),
                    style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText)
                OutlinedButton(onClick = onRecoverDeviceBackup, modifier = Modifier.fillMaxWidth()) { Text(uiText("Restore saved backup")) }
                OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Text(uiText("Choose backup file")) }
            }
        }
        AppLockSettings(
            pinConfigured = pinConfigured,
            fingerprintEnabled = fingerprintEnabled,
            onSetPin = onSetPin,
            onDisablePin = onDisablePin,
            onFingerprintChange = onFingerprintChange
        )
    }
}

@Composable
private fun LoanDirectionCard(
    label: String,
    description: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val content = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Card(
        onClick = onClick,
        modifier = modifier.border(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
            shape = RoundedCornerShape(18.dp)
        ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = container)
     , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = content)
            Text(description, style = MaterialTheme.typography.labelSmall, color = content.copy(alpha = 0.78f))
        }
    }
}

@Composable
private fun LoanFormHeading(number: String, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
            Text(number, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium)
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LoanDialog(
    existing: LoanEntity? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Double, Double, Long, Int, String) -> Unit
) {
    val context = LocalContext.current
    var name1 by remember(existing?.id) { mutableStateOf(existing?.personName ?: "") }
    var name2 by remember(existing?.id) { mutableStateOf(existing?.personName2 ?: "") }
    var name3 by remember(existing?.id) { mutableStateOf(existing?.personName3 ?: "") }
    var direction by remember(existing?.id) { mutableStateOf(existing?.direction ?: "LENT") }
    var principal by remember(existing?.id) { mutableStateOf(existing?.principal?.let { amountInputFormat(it.toString()) } ?: "") }
    var rate by remember(existing?.id) { mutableStateOf(existing?.monthlyRate?.toString() ?: "") }
    var startDateText by remember(existing?.id) {
        mutableStateOf(existing?.startDate?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString() } ?: LocalDate.now().toString())
    }
    var dueDays by remember(existing?.id) {
        mutableStateOf(existing?.dueDate?.let { ((it - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0).toString() } ?: "30")
    }
    var note by remember(existing?.id) { mutableStateOf(existing?.note ?: "") }
    val amount = parseAmount(principal)
    val interestRate = rate.toDoubleOrNull()
    val parsedDate = runCatching { LocalDate.parse(startDateText) }.getOrNull()
    val validStartDate = parsedDate != null && !parsedDate.isAfter(LocalDate.now())
    val startMillis = if (validStartDate) parsedDate!!.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() else null
    val canSave = name1.isNotBlank() &&
        (direction != "BORROWED_FOR_OTHER" || (name2.isNotBlank() && name3.isNotBlank())) &&
        amount != null && amount > 0 && interestRate != null && interestRate >= 0 && startMillis != null
    val monthlyInterest = if (amount != null && interestRate != null && interestRate >= 0) amount * interestRate / 100.0 else null

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.96f).fillMaxHeight(0.94f),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 8.dp
        ) {
            Column {
                Row(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(start = 19.dp, end = 12.dp, top = 15.dp, bottom = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.padding(11.dp).size(26.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(uiText(if (existing == null) "Add a loan" else "Edit loan"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(uiText("A clear record, ready when you need it"), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onDismiss) { Text(uiText("Cancel")) }
                }
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            LoanFormHeading("01", "Loan direction", "Choose how this money is being tracked")
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                LoanDirectionCard("I lent", "You gave money", direction == "LENT", Modifier.weight(1f)) { direction = "LENT" }
                                LoanDirectionCard("I borrowed", "You received money", direction == "BORROWED", Modifier.weight(1f)) { direction = "BORROWED" }
                            }
                            LoanDirectionCard("Borrowed for someone", "You borrowed money and passed it on", direction == "BORROWED_FOR_OTHER", Modifier.fillMaxWidth()) { direction = "BORROWED_FOR_OTHER" }
                        }
                    }
                    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            LoanFormHeading("02", "People", "Keep everyone linked to this loan")
                            OutlinedTextField(
                                value = name1, onValueChange = { name1 = it }, modifier = Modifier.fillMaxWidth(),
                                label = { Text(uiText(if (direction == "LENT") "Borrower / person who received money" else "Lender / person you borrowed from")) },
                                supportingText = { Text(uiText(if (direction == "LENT") "Who did you give the money to?" else "Who gave you the money?")) },
                                singleLine = true, shape = RoundedCornerShape(16.dp)
                            )
                            OutlinedTextField(
                                value = name2, onValueChange = { name2 = it }, modifier = Modifier.fillMaxWidth(),
                                label = { Text(uiText(if (direction == "BORROWED_FOR_OTHER") "Your name (borrower)" else if (direction == "LENT") "Your name / lender name" else "Your name (optional)")) },
                                supportingText = { Text(uiText(if (direction == "BORROWED_FOR_OTHER") "Name used when you borrowed the money" else "Optional name for your side of this record")) },
                                singleLine = true, shape = RoundedCornerShape(16.dp)
                            )
                            if (direction == "BORROWED_FOR_OTHER") {
                                OutlinedTextField(
                                    value = name3, onValueChange = { name3 = it }, modifier = Modifier.fillMaxWidth(),
                                    label = { Text(uiText("Person you gave the money to")) },
                                    supportingText = { Text(uiText("The person who asked you for money")) }, singleLine = true,
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }
                    }
                    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            LoanFormHeading("03", "Amount and interest", "Interest is calculated on the original principal")
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = principal, onValueChange = { principal = amountInputFormat(it) },
                                    modifier = Modifier.weight(1.35f), label = { Text(uiText("Principal (₹)")) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                OutlinedTextField(
                                    value = rate, onValueChange = { rate = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8) },
                                    modifier = Modifier.weight(1f), label = { Text(uiText("Rate / month (%)")) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true,
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                            if (monthlyInterest != null) {
                                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                                    Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(uiText("Estimated interest per full month"), modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Text(money(monthlyInterest), fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                }
                            }
                        }
                    }
                    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            LoanFormHeading("04", "Dates and reminder", "Use the actual loan date and set a reminder if needed")
                            OutlinedTextField(
                                value = startDateText, onValueChange = { startDateText = it }, modifier = Modifier.fillMaxWidth(),
                                label = { Text(uiText("Loan date")) }, supportingText = { Text(uiText("Choose a date today or earlier")) },
                                trailingIcon = {
                                    TextButton(onClick = {
                                        val date = parsedDate ?: LocalDate.now()
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day -> startDateText = LocalDate.of(year, month + 1, day).toString() },
                                            date.year, date.monthValue - 1, date.dayOfMonth
                                        ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
                                    }) { Text(uiText("Choose date")) }
                                },
                                isError = !validStartDate, singleLine = true, shape = RoundedCornerShape(16.dp)
                            )
                            if (!validStartDate) Text(uiText("Enter a valid date that is not in the future."),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            OutlinedTextField(
                                value = dueDays, onValueChange = { dueDays = it.filter(Char::isDigit).take(4) },
                                modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Reminder after (days)")) },
                                supportingText = { Text(uiText("Enter 0 if you do not want a reminder")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true, shape = RoundedCornerShape(16.dp)
                            )
                            val reminderDate = dueDays.toLongOrNull()?.takeIf { it > 0 }?.let { days -> LocalDate.now().plusDays(days) }
                            if (reminderDate != null) Text(uiText("Reminder date: ${reminderDate.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd yyyy EEEE", Locale.ENGLISH))}"),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth(),
                                label = { Text(uiText("Note (optional)")) }, minLines = 2, maxLines = 4,
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text(uiText("Cancel")) }
                    OutlinedButton(
                        onClick = {
                            if (canSave && amount != null && interestRate != null && startMillis != null) {
                                onSave(name1, name2, name3, direction, amount, interestRate, startMillis, dueDays.toIntOrNull() ?: 0, note)
                            }
                        },
                        enabled = canSave,
                        modifier = Modifier.weight(1.35f), shape = RoundedCornerShape(16.dp)
                    ) { Text(uiText(if (existing == null) "Save loan" else "Save changes")) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaymentDialog(existing: PaymentEntity?, onDismiss: () -> Unit, onSave: (Double, Long, String, String, String) -> Unit) {
    val context = LocalContext.current
    var amountText by remember { mutableStateOf(existing?.amount?.let { amountInputFormat(it.toString()) } ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var method by remember { mutableStateOf(existing?.paymentMethod ?: "Cash") }
    var reference by remember { mutableStateOf(existing?.referenceNumber ?: "") }
    var paidAt by remember { mutableStateOf(existing?.paidAt ?: System.currentTimeMillis()) }
    val amount = parseAmount(amountText)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxWidth(0.94f).widthIn(max = 560.dp)
            .fillMaxHeight(0.9f).heightIn(max = 760.dp)
            .border(1.dp, PranikaPalette.hairline, RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp), color = PranikaPalette.elevated, contentColor = PranikaPalette.text, tonalElevation = 0.dp) {
            Column {
                Row(Modifier.fillMaxWidth().background(PranikaPalette.raised)
                    .padding(start = 18.dp, end = 10.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(15.dp), color = PranikaPalette.raised) {
                        Icon(Icons.Filled.Payments, null, Modifier.padding(11.dp).size(24.dp),
                            tint = PranikaPalette.text)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(uiText(if (existing == null) "Record payment" else "Edit payment"),
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(uiText("Capture the amount, method and payment reference."),
                            style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText)
                    }
                    TextButton(onClick = onDismiss) { Text(uiText("Close")) }
                }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = PranikaPalette.raised, contentColor = PranikaPalette.text) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(uiText("PAYMENT AMOUNT"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                                color = PranikaPalette.text)
                            OutlinedTextField(value = amountText, onValueChange = { amountText = amountInputFormat(it) },
                                modifier = Modifier.fillMaxWidth(), label = { Text(uiText("Amount (₹)")) },
                                supportingText = { amount?.takeIf { it > 0 }?.let { Text(amountInWords(it)) } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                        }
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, PranikaPalette.hairline, RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PranikaPalette.raised, contentColor = PranikaPalette.text),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(uiText("Payment method"), style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold, color = PranikaPalette.text)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Cash", "UPI", "NEFT", "IMPS", "RTGS", "Other").forEach { option ->
                                    androidx.compose.material3.FilterChip(
                                        selected = method == option,
                                        onClick = { method = option; if (option == "Cash") reference = "" },
                                        label = { Text(option, style = MaterialTheme.typography.labelLarge, maxLines = 1) },
                                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                            containerColor = PranikaPalette.elevated,
                                            labelColor = PranikaPalette.secondaryText,
                                            selectedContainerColor = PranikaPalette.raised,
                                            selectedLabelColor = PranikaPalette.amber
                                        ),
                                        border = androidx.compose.material3.FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = method == option,
                                            borderColor = PranikaPalette.hairline,
                                            selectedBorderColor = PranikaPalette.amber
                                        )
                                    )
                                }
                            }
                        }
                    }
                    if (method != "Cash") OutlinedTextField(reference, { reference = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(uiText(if (method == "UPI") "UPI UTR number" else "Transaction / reference number")) },
                        singleLine = true, colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PranikaPalette.text,
                                    unfocusedTextColor = PranikaPalette.text,
                                    disabledTextColor = PranikaPalette.muted,
                                    focusedLabelColor = PranikaPalette.amber,
                                    unfocusedLabelColor = PranikaPalette.secondaryText,
                                    focusedPlaceholderColor = PranikaPalette.secondaryText,
                                    unfocusedPlaceholderColor = PranikaPalette.muted,
                                    focusedBorderColor = PranikaPalette.amber,
                                    unfocusedBorderColor = PranikaPalette.hairline,
                                    cursorColor = PranikaPalette.amber,
                                    focusedContainerColor = PranikaPalette.raised,
                                    unfocusedContainerColor = PranikaPalette.raised
                                ))
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated, contentColor = PranikaPalette.text) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(uiText("Payment date & time"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                androidx.compose.material3.OutlinedButton(onClick = {
                                    val selected = java.util.Calendar.getInstance().apply { timeInMillis = paidAt }
                                    DatePickerDialog(context, { _, year, month, day ->
                                        paidAt = java.util.Calendar.getInstance().apply {
                                            timeInMillis = paidAt
                                            set(java.util.Calendar.YEAR, year)
                                            set(java.util.Calendar.MONTH, month)
                                            set(java.util.Calendar.DAY_OF_MONTH, day)
                                        }.timeInMillis
                                    }, selected.get(java.util.Calendar.YEAR), selected.get(java.util.Calendar.MONTH),
                                        selected.get(java.util.Calendar.DAY_OF_MONTH)).show()
                                }, modifier = Modifier.weight(1f)) { Text(formatDate(paidAt)) }
                                androidx.compose.material3.OutlinedButton(onClick = {
                                    val selected = java.util.Calendar.getInstance().apply { timeInMillis = paidAt }
                                    TimePickerDialog(context, { _, hour, minute ->
                                        selected.set(java.util.Calendar.HOUR_OF_DAY, hour)
                                        selected.set(java.util.Calendar.MINUTE, minute)
                                        paidAt = selected.timeInMillis
                                    }, selected.get(java.util.Calendar.HOUR_OF_DAY), selected.get(java.util.Calendar.MINUTE), false).show()
                                }, modifier = Modifier.weight(1f)) {
                                    Text(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(paidAt)))
                                }
                            }
                        }
                    }
                    OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth(),
                        label = { Text(uiText("Notes (optional)")) }, minLines = 2, colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PranikaPalette.text,
                                    unfocusedTextColor = PranikaPalette.text,
                                    disabledTextColor = PranikaPalette.muted,
                                    focusedLabelColor = PranikaPalette.amber,
                                    unfocusedLabelColor = PranikaPalette.secondaryText,
                                    focusedPlaceholderColor = PranikaPalette.secondaryText,
                                    unfocusedPlaceholderColor = PranikaPalette.muted,
                                    focusedBorderColor = PranikaPalette.amber,
                                    unfocusedBorderColor = PranikaPalette.hairline,
                                    cursorColor = PranikaPalette.amber,
                                    focusedContainerColor = PranikaPalette.raised,
                                    unfocusedContainerColor = PranikaPalette.raised
                                ))
                }
                Row(Modifier.fillMaxWidth().background(PranikaPalette.raised)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) { Text(uiText("Cancel")) }
                    OutlinedButton(onClick = { if (amount != null && amount > 0) onSave(amount, paidAt, method, reference, note) },
                        modifier = Modifier.weight(1f),
                        enabled = amount != null && amount > 0 && (method == "Cash" || reference.isNotBlank())) {
                        Text(uiText(if (existing == null) "Save payment" else "Save changes"))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    showAmountInWords: Boolean = true
) {
    Card(
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary)
            if (showAmountInWords && value.trim().startsWith("₹")) {
                value.replace("₹", "").replace(",", "").toDoubleOrNull()?.let { amount ->
                    Text(amountInWords(amount), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Card(Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.AccountBalance, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}



private fun paddyGrossKg(record: SeasonPaddyEntity): Double = record.bags * record.kgPerBag

private fun paddyCuttingKg(record: SeasonPaddyEntity): Double {
    val grossQuintals = paddyGrossKg(record) / 100.0
    val perBagCutting = (record.cuttingPerBagKg ?: 0.0) * record.bags
    val perQuintalCutting = (record.cuttingPerQuintalKg ?: 0.0) * grossQuintals
    return (perBagCutting + perQuintalCutting).coerceAtLeast(0.0)
}

private fun paddyNetKg(record: SeasonPaddyEntity): Double =
    (paddyGrossKg(record) - paddyCuttingKg(record)).coerceAtLeast(0.0)

private fun paddyNetQuintals(record: SeasonPaddyEntity): Double = paddyNetKg(record) / 100.0

private fun paddyNetValue(record: SeasonPaddyEntity): Double =
    paddyNetQuintals(record) * record.ratePerQuintal

private fun paddyNumber(value: Double): String = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale("en", "IN"))).format(value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaddySeasonScreen(
    modifier: Modifier,
    records: List<SeasonPaddyEntity>,
    onSave: (SeasonPaddyEntity) -> Unit,
    onDelete: (SeasonPaddyEntity) -> Unit
) {
    var editing by remember { mutableStateOf<SeasonPaddyEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<SeasonPaddyEntity?>(null) }
    var seasonFilter by remember { mutableStateOf("All Seasons") }
    var filterExpanded by remember { mutableStateOf(false) }
    val visible = records.filter {
        seasonFilter == "All Seasons" || it.seasonName.contains(seasonFilter, true)
    }
    val totalBags = visible.sumOf { it.bags }
    val totalQuintals = visible.sumOf { paddyNetQuintals(it) }
    val totalCuttingKg = visible.sumOf { paddyCuttingKg(it) }
    val totalValue = visible.sumOf { paddyNetValue(it) }
    val totalPaid = visible.sumOf { it.paidAmount }
    val storageSummary = visible.groupBy { it.storageLocation.trim().ifBlank { "Not specified" } }
        .mapValues { (_, lots) -> lots.sumOf { paddyNetQuintals(it) } }
        .toList().sortedByDescending { it.second }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(uiText("Paddy seasons & storage"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(uiText("A season-by-season view of harvest, stock locations and settlement."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = { editing = null; showEditor = true }) {
                Icon(Icons.Filled.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(5.dp)); Text(uiText("Add lot"))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = seasonFilter,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(uiText("Filter by season")) },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = { Text(uiText("▼")) }
                )
                // A full-field hit target avoids nested popup/scroll gesture conflicts.
                Box(Modifier.matchParentSize().clickable { filterExpanded = !filterExpanded })
            }
            if (filterExpanded) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column {
                        listOf("All Seasons", "Kharif", "Rabi").forEach { option ->
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clickable { seasonFilter = option; filterExpanded = false }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(option, color = if (seasonFilter == option) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (seasonFilter == option) FontWeight.SemiBold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Paddy bags", totalBags.toString(), Modifier.weight(1f))
            StatCard("Harvest weight", "${paddyNumber(totalQuintals)} qtl", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Estimated value", money(totalValue), Modifier.weight(1f))
            StatCard("Paid", money(totalPaid), Modifier.weight(1f))
        }
        Card(Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface) , elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(uiText("Storage overview"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(uiText("${storageSummary.size} locations · ${visible.size} recorded lots"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (storageSummary.isEmpty()) Text(uiText("Storage details will appear here when you add a paddy lot."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                storageSummary.take(5).forEach { (location, quintals) ->
                    DetailLine(location, "${paddyNumber(quintals)} quintals")
                }
                DetailLine("Cutting deducted", "${paddyNumber(totalCuttingKg)} kg")
                DetailLine("Balance to pay", money((totalValue - totalPaid).coerceAtLeast(0.0)))
            }
        }
        Text(uiText("Net weight = gross weight − cutting (bags × cutting per bag + gross quintals × cutting per quintal). Value = net quintals × rate per quintal."),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (visible.isEmpty()) {
            EmptyState("No paddy records yet", "Add a lot to track its season, harvest weight, payment and storage location.")
            OutlinedButton(onClick = { editing = null; showEditor = true }, modifier = Modifier.fillMaxWidth()) { Text(uiText("Add first paddy lot")) }
        } else visible.forEach { record ->
            val grossQuintals = paddyGrossKg(record) / 100.0
            val cuttingQuintals = paddyCuttingKg(record) / 100.0
            val quintals = paddyNetQuintals(record)
            val value = paddyNetValue(record)
            Card(Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                .clickable { editing = record; showEditor = true },
                shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(titleCaseName(record.farmerName), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(record.seasonName + if (record.paddyVariety.isBlank()) "" else " · " + record.paddyVariety,
                                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { confirmDelete = record }) { Icon(Icons.Filled.Delete, contentDescription = "Delete paddy record") }
                    }
                    DetailLine("Harvest before cutting", "${record.bags} bags · ${paddyNumber(grossQuintals)} quintals")
                    DetailLine("Cutting deducted", "${paddyNumber(cuttingQuintals * 100.0)} kg")
                    DetailLine("Net paddy", "${paddyNumber(quintals)} quintals")
                    DetailLine("Rate / quintal", money(record.ratePerQuintal))
                    DetailLine("Lot value", money(value))
                    DetailLine("Paid / remaining", "${money(record.paidAmount)} / ${money((value - record.paidAmount).coerceAtLeast(0.0))}")
                    DetailLine("Lot status", record.storageLocation.ifBlank { "Preserved" })
                    record.cuttingPerBagKg?.let { DetailLine("Cutting per bag", "$it kg") }
                    record.cuttingPerQuintalKg?.let { DetailLine("Cutting per quintal", "$it kg") }
                    if (record.notes.isNotBlank()) Text(record.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(uiText("Tap lot to edit details"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    if (showEditor) PaddyRecordDialog(
        existing = editing,
        availableSeasons = (listOf("Kharif", "Rabi") + records.map { it.seasonName })
            .map { it.trim() }.filter { it.isNotBlank() }.distinct().sorted(),
        onDismiss = { showEditor = false },
        onSave = { record -> onSave(record); showEditor = false }
    )
    confirmDelete?.let { record ->
        AlertDialog(onDismissRequest = { confirmDelete = null },
            title = { Text(uiText("Delete paddy lot?")) },
            text = { Text(uiText("Delete") + " " + record.farmerName + " · " + record.seasonName + uiText("? This cannot be undone.")) },
            confirmButton = { TextButton(onClick = { onDelete(record); confirmDelete = null }) { Text(uiText("Delete")) } },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text(uiText("Cancel")) } })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaddyRecordDialog(
    existing: SeasonPaddyEntity?,
    availableSeasons: List<String>,
    onDismiss: () -> Unit,
    onSave: (SeasonPaddyEntity) -> Unit
) {
    var season by remember(existing?.id) { mutableStateOf(existing?.seasonName ?: "") }
    var farmer by remember(existing?.id) { mutableStateOf(existing?.farmerName ?: "") }
    var variety by remember(existing?.id) { mutableStateOf(existing?.paddyVariety ?: "") }
    var storage by remember(existing?.id) { mutableStateOf(existing?.storageLocation?.takeIf { it == "Sold" || it == "Preserved" } ?: "Preserved") }
    var storageExpanded by remember { mutableStateOf(false) }
    var seasonExpanded by remember { mutableStateOf(false) }
    var cuttingPerBag by remember(existing?.id) { mutableStateOf(existing?.cuttingPerBagKg?.toString() ?: "") }
    var cuttingPerQuintal by remember(existing?.id) { mutableStateOf(existing?.cuttingPerQuintalKg?.toString() ?: "") }
    var bags by remember(existing?.id) { mutableStateOf(existing?.bags?.toString() ?: "") }
    var kgPerBag by remember(existing?.id) { mutableStateOf(existing?.kgPerBag?.toString() ?: "") }
    var rate by remember(existing?.id) { mutableStateOf(existing?.ratePerQuintal?.toString() ?: "") }
    var paid by remember(existing?.id) { mutableStateOf(existing?.paidAmount?.toString() ?: "0") }
    var notes by remember(existing?.id) { mutableStateOf(existing?.notes ?: "") }
    val bagCount = bags.toIntOrNull() ?: 0
    val kg = kgPerBag.toDoubleOrNull() ?: 0.0
    val grossKg = bagCount * kg
    val grossQuintals = grossKg / 100.0
    val cuttingKg = (bagCount * (cuttingPerBag.toDoubleOrNull() ?: 0.0)) +
        (grossQuintals * (cuttingPerQuintal.toDoubleOrNull() ?: 0.0))
    val netKg = (grossKg - cuttingKg).coerceAtLeast(0.0)
    val quintals = netKg / 100.0
    val total = quintals * (rate.toDoubleOrNull() ?: 0.0)
    val cuttingValid = (cuttingPerBag.toDoubleOrNull() ?: 0.0) >= 0.0 &&
        (cuttingPerQuintal.toDoubleOrNull() ?: 0.0) >= 0.0 &&
        cuttingKg <= grossKg + 1e-9
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text(uiText(if (existing == null) "Add paddy record" else "Edit paddy record")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = season,
                                onValueChange = {},
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(uiText("Season")) },
                                readOnly = true,
                                singleLine = true,
                                trailingIcon = { Text(uiText("▼")) }
                            )
                            Box(Modifier.matchParentSize().clickable { seasonExpanded = !seasonExpanded })
                            DropdownMenu(
                                expanded = seasonExpanded,
                                onDismissRequest = { seasonExpanded = false }
                            ) {
                                availableSeasons.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = { season = option; seasonExpanded = false }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(farmer, { farmer = it }, modifier = Modifier.weight(1.4f), label = { Text(uiText("Farmer / owner")) }, singleLine = true)
                    }
                OutlinedTextField(variety, { variety = it }, label = { Text(uiText("Paddy variety (optional)")) }, singleLine = true)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = storage,
                            onValueChange = {},
                            label = { Text(uiText("Lot status")) },
                            readOnly = true,
                            trailingIcon = { Text(uiText("▼")) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        // Keep selection inside the dialog window instead of opening a nested popup.
                        Box(Modifier.matchParentSize().clickable { storageExpanded = !storageExpanded })
                    }
                    if (storageExpanded) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column {
                                listOf("Sold", "Preserved").forEach { option ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth()
                                            .clickable { storage = option; storageExpanded = false }
                                            .padding(horizontal = 16.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(option, color = if (storage == option) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (storage == option) FontWeight.SemiBold else FontWeight.Normal)
                                    }
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(cuttingPerBag, { cuttingPerBag = it.filter { c -> c.isDigit() || c == '.' } }, modifier = Modifier.weight(1f), label = { Text(uiText("Cut / bag (kg)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(cuttingPerQuintal, { cuttingPerQuintal = it.filter { c -> c.isDigit() || c == '.' } }, modifier = Modifier.weight(1f), label = { Text(uiText("Cut / qtl (kg)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(bags, { bags = it.filter(Char::isDigit) }, modifier = Modifier.weight(1f), label = { Text(uiText("Bags")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(kgPerBag, { kgPerBag = it.filter { c -> c.isDigit() || c == '.' } }, modifier = Modifier.weight(1f), label = { Text(uiText("Kg / bag")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(rate, { rate = it.filter { c -> c.isDigit() || c == '.' } }, modifier = Modifier.weight(1f), label = { Text(uiText("Price / qtl (₹)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(paid, { paid = it.filter { c -> c.isDigit() || c == '.' } }, modifier = Modifier.weight(1f), label = { Text(uiText("Paid (₹)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                }
                Text(uiText("Gross: ${paddyNumber(grossQuintals)} qtl · Cutting: ${paddyNumber(cuttingKg)} kg · Net: ${paddyNumber(quintals)} qtl\nValue after cutting: ${money(total)} · Remaining: ${money((total - (paid.toDoubleOrNull() ?: 0.0)).coerceAtLeast(0.0))}"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(notes, { notes = it }, label = { Text(uiText("Notes (optional)")) }, minLines = 2)
            }
        },
        confirmButton = {
            TextButton(enabled = season.isNotBlank() && farmer.isNotBlank() && bagCount > 0 && kg > 0.0 &&
                (rate.toDoubleOrNull() ?: 0.0) >= 0.0 && (paid.toDoubleOrNull() ?: -1.0) >= 0.0 && cuttingValid,
                onClick = {
                    onSave(SeasonPaddyEntity(id = existing?.id ?: 0L, seasonName = season.trim(),
                        farmerName = farmer.trim(), paddyVariety = variety.trim(), storageLocation = storage.trim(),
                        cuttingPerBagKg = cuttingPerBag.toDoubleOrNull(), cuttingPerQuintalKg = cuttingPerQuintal.toDoubleOrNull(),
                        bags = bagCount, kgPerBag = kg, ratePerQuintal = rate.toDoubleOrNull() ?: 0.0,
                        paidAmount = paid.toDoubleOrNull() ?: 0.0, recordedAt = existing?.recordedAt ?: System.currentTimeMillis(),
                        notes = notes.trim()))
                }) { Text(uiText("Save record")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiText("Cancel")) } }
    )
}

@Composable
private fun MoreScreen(
    modifier: Modifier = Modifier,
    onNavigate: (AppPage) -> Unit,
    appLanguage: String,
    onLanguageChange: (String) -> Unit,
    autoUpdateChecks: Boolean,
    updateStatus: String,
    updateAvailable: Boolean,
    checkingForUpdate: Boolean,
    downloadingUpdate: Boolean,
    onAutoUpdateChecksChange: (Boolean) -> Unit,
    onCheckForUpdates: () -> Unit,
    onInstallUpdate: () -> Unit
) {
    val destinations = listOf(
        Triple(AppPage.People, Icons.Filled.People, "People & statements" to "Browse people, related loans and statements"),
        Triple(AppPage.Calculators, Icons.Filled.Calculate, "Calculators" to "Loan, interest and paddy calculations"),
        Triple(AppPage.Statistics, Icons.Filled.BarChart, "Statistics & reports" to "Portfolio totals, repayment trends and insights"),
        Triple(AppPage.Backup, Icons.Filled.Settings, "Backup & security" to "Protect, export and restore your records")
    )
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(uiText("Settings & tools"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(modifier = Modifier.fillMaxWidth().border(1.dp, PranikaPalette.hairline, RoundedCornerShape(20.dp)), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated, contentColor = PranikaPalette.text), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(uiText("Appearance & Language"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(uiText("App language"), style = MaterialTheme.typography.bodyMedium)
                Text(uiText("Choose the language used throughout PRANITHYA."), style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("en" to "English", "te" to "తెలుగు").forEach { option ->
                        OutlinedButton(onClick = { onLanguageChange(option.first) }, modifier = Modifier.weight(1f), enabled = appLanguage != option.first) { Text(option.second) }
                    }
                }
                Text(uiText("Language changes apply immediately and are saved on this device."), style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText)
                if (appLanguage == "te") {
                    Text(
                        uiText(PranithyaTranslationEngine.status),
                        style = MaterialTheme.typography.bodySmall,
                        color = PranikaPalette.secondaryText
                    )
                    if (PranithyaTranslationEngine.status.contains("Downloading Telugu language model") ||
                        PranithyaTranslationEngine.status.contains("Preparing Telugu offline translation")) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = PranikaPalette.amber,
                            trackColor = PranikaPalette.hairline
                        )
                        Text(
                            uiText("The model download runs in the background. The translation service does not expose exact file-size progress or ETA."),
                            style = MaterialTheme.typography.labelSmall,
                            color = PranikaPalette.secondaryText
                        )
                    }
                    if (PranithyaTranslationEngine.status.contains("download failed")) {
                        TextButton(onClick = { PranithyaTranslationEngine.retryModelDownload() }) {
                            Text(uiText("Retry translation"))
                        }
                    }
                }
            }
        }
        Text(uiText("Calculations, insights and data protection in one place."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, PranikaPalette.hairline, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated, contentColor = PranikaPalette.text),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.FileDownload, contentDescription = null, tint = PranikaPalette.amber)
                    Text(uiText("App updates"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(uiText("Automatic update checks"), style = MaterialTheme.typography.bodyMedium)
                        Text(uiText("Check GitHub Releases once a day"), style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText)
                    }
                    Switch(checked = autoUpdateChecks, onCheckedChange = onAutoUpdateChecksChange)
                }
                Text(updateStatus, style = MaterialTheme.typography.bodySmall, color = PranikaPalette.secondaryText)
                OutlinedButton(onClick = onCheckForUpdates, enabled = !checkingForUpdate && !downloadingUpdate, modifier = Modifier.fillMaxWidth()) {
                    Text(uiText(if (checkingForUpdate) "Checking…" else "Check for updates"))
                }
                if (updateAvailable) {
                    Button(onClick = onInstallUpdate, enabled = !downloadingUpdate, modifier = Modifier.fillMaxWidth()) {
                        Text(uiText(if (downloadingUpdate) "Downloading…" else "Download and install update"))
                    }
                }
            }
        }
        destinations.forEach { destination ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onNavigate(destination.first) },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Icon(
                            destination.second,
                            contentDescription = null,
                            modifier = Modifier.padding(12.dp).size(26.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(uiText(destination.third.first), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(uiText(destination.third.second), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(uiText("›"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChitsScreen(
    modifier: Modifier,
    chits: List<ChitEntity>,
    payments: List<ChitPaymentEntity>,
    allMembers: List<ChitMemberEntity>,
    onSave: (ChitEntity, List<ChitMemberEntity>) -> Unit,
    onDelete: (ChitEntity) -> Unit,
    onAddPayment: (ChitPaymentEntity) -> Unit,
    onDeletePayment: (ChitPaymentEntity) -> Unit
) {
    var editing by remember { mutableStateOf<ChitEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var paymentFor by remember { mutableStateOf<ChitEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<ChitEntity?>(null) }
    var memberEditor by remember { mutableStateOf<Pair<ChitEntity, ChitMemberEntity>?>(null) }
    var memberName by remember { mutableStateOf("") }
    var memberLiftCycle by remember { mutableStateOf<Int?>(null) }
    var liftMenuExpanded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var members by remember { mutableStateOf("6") }
    var totalAmount by remember { mutableStateOf("") }
    var cycleMonths by remember { mutableStateOf("1") }
    var startDate by remember { mutableStateOf(LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))) }
    var notes by remember { mutableStateOf("") }
    var expandedCycle by remember { mutableStateOf(false) }
    var paymentAmount by remember { mutableStateOf("") }
    var paymentDate by remember { mutableStateOf(LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))) }
    var paymentNote by remember { mutableStateOf("") }
    val count = members.toIntOrNull()?.coerceIn(1, 500) ?: 0
    val total = parseAmount(totalAmount) ?: 0.0
    val perPerson = if (count > 0) total / count else 0.0
    val interestPool = if (count >= 6) perPerson * (count / 6) else 0.0
    val totalPaid = payments.sumOf { it.amount }
    val totalValue = chits.sumOf { it.actualAmount }
    val outstanding = (totalValue - totalPaid).coerceAtLeast(0.0)
    val dateFormatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(uiText("Chits ledger"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(uiText("Automatic cycle dates and member-wise net payment schedule."),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Chit records", chits.size.toString(), Modifier.weight(1f))
            StatCard("Total chit value", money(totalValue), Modifier.weight(1f), showAmountInWords = false)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Contributions", money(totalPaid), Modifier.weight(1f), showAmountInWords = false)
            StatCard("Remaining", money(outstanding), Modifier.weight(1f), showAmountInWords = false)
        }
        OutlinedButton(onClick = {
            editing = null; name = ""; members = "6"; totalAmount = ""; cycleMonths = "1"
            startDate = LocalDate.now().format(dateFormatter); notes = ""; showEditor = true
        }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Add, null); Spacer(Modifier.width(8.dp)); Text(uiText("Add chit"))
        }

        chits.forEach { chit ->
            val storedRoster = allMembers.filter { it.chitId == chit.id }.sortedBy { it.id }
            val roster = if (storedRoster.size == chit.memberCount) storedRoster else
                (1..chit.memberCount.coerceAtLeast(0)).map { index ->
                    storedRoster.getOrNull(index - 1) ?: ChitMemberEntity(
                        chitId = chit.id, memberName = "Person " + index, liftedInCycle = null
                    )
                }
            val chitPayments = payments.filter { it.chitId == chit.id }.sortedByDescending { it.paidAt }
            val startLocal = Instant.ofEpochMilli(chit.startDate).atZone(ZoneId.systemDefault()).toLocalDate()
            val today = LocalDate.now()
            val perMember = if (chit.memberCount > 0) chit.actualAmount / chit.memberCount else 0.0
            val pool = perMember * (chit.memberCount / 6)
            val paid = chitPayments.sumOf { it.amount }
            val cycleRows = (1..chit.memberCount.coerceAtLeast(0)).map { cycleNumber ->
                val cycleDate = ChitCalculator.cycleDate(startLocal, chit.cycle, cycleNumber)
                val calc = runCatching {
                    ChitCalculator.calculateCycle(
                        BigDecimal.valueOf(perMember), BigDecimal.valueOf(pool),
                        roster.mapIndexed { index, member ->
                            ChitMemberPlan(if (member.id == 0L) (index + 1).toLong() else member.id,
                                member.memberName, ChitCalculator.effectiveLiftCycle(member.liftedInCycle, index))
                        }, cycleNumber, cycleDate
                    )
                }.getOrNull()
                cycleDate to calc
            }
            GlassPanel(title = chit.personName,
                subtitle = chit.memberCount.toString() + " members · Every " + chit.cycle + " month(s) · Starts " + startDateLabel(chit.startDate)) {
                DetailLine("Total chit amount", money(chit.actualAmount))
                DetailLine("Chit amount per person", money(perMember))
                DetailLine("Interest pool per cycle", money(pool))
                DetailLine("Contributions received", money(paid))
                DetailLine("Remaining", money((chit.actualAmount - paid).coerceAtLeast(0.0)))

                Text(uiText("Member names"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                roster.forEachIndexed { memberIndex, member ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(member.memberName, fontWeight = FontWeight.Medium)
                            val assignedLiftCycle = ChitCalculator.effectiveLiftCycle(member.liftedInCycle, memberIndex)
                            val liftDate = ChitCalculator.cycleDate(startLocal, chit.cycle, assignedLiftCycle)
                            val liftStatus = when {
                                liftDate.isBefore(today) -> "Lifted · Cycle " + assignedLiftCycle
                                liftDate.isEqual(today) -> "Lifts today · Cycle " + assignedLiftCycle
                                else -> "Scheduled · Cycle " + assignedLiftCycle
                            }
                            Text(liftStatus, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = {
                            memberEditor = chit to member
                            memberName = member.memberName
                            memberLiftCycle = member.liftedInCycle
                        }) { Icon(Icons.Filled.Edit, null); Text(uiText("Edit")) }
                    }
                }

                Text(uiText("Cycle payment schedule"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(uiText("Each row is a cycle date. Each member column shows that person's net payment for that cycle."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.width(112.dp).background(MaterialTheme.colorScheme.surfaceVariant).padding(8.dp)) {
                                Text(uiText("Cycle Date"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                            roster.forEach { member ->
                                Box(Modifier.width(132.dp).background(MaterialTheme.colorScheme.surfaceVariant).padding(8.dp)) {
                                    Column {
                                        Text(member.memberName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                        Text(uiText("Net Payment"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        cycleRows.forEach { (cycleDate, calculation) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.width(112.dp).padding(8.dp)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(cycleDate.format(dateFormatter), style = MaterialTheme.typography.labelMedium)
                                        Text(
                                            when {
                                                cycleDate.isBefore(today) -> "Lifted"
                                                cycleDate.isEqual(today) -> "Today"
                                                else -> "Upcoming"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                roster.forEachIndexed { index, member ->
                                    val memberId = if (member.id == 0L) (index + 1).toLong() else member.id
                                    val row = calculation?.members?.firstOrNull { it.memberId == memberId }
                                    Box(Modifier.width(132.dp).padding(8.dp)) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(row?.let { money(it.amountDue.toDouble()).removePrefix("₹") } ?: "—",
                                                fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            androidx.compose.material3.HorizontalDivider()
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        editing = chit; name = chit.personName; members = chit.memberCount.toString()
                        totalAmount = chit.actualAmount.toString(); cycleMonths = (chit.cycle.toIntOrNull() ?: 1).toString()
                        startDate = startLocal.format(dateFormatter); notes = chit.notes; showEditor = true
                    }) { Icon(Icons.Filled.Edit, null); Text(uiText("Edit chit")) }
                    TextButton(onClick = {
                        paymentFor = chit; paymentAmount = perMember.toString()
                        paymentDate = LocalDate.now().format(dateFormatter); paymentNote = ""
                    }) { Icon(Icons.Filled.Add, null); Text(uiText("Add payment")) }
                    TextButton(onClick = { deleteTarget = chit }) { Icon(Icons.Filled.Delete, null); Text(uiText("Delete")) }
                }
                Text(uiText("Payment history"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (chitPayments.isEmpty()) Text(uiText("No payments recorded."), color = MaterialTheme.colorScheme.onSurfaceVariant)
                chitPayments.forEach { p ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(money(p.amount), fontWeight = FontWeight.SemiBold)
                            Text(startDateLabel(p.paidAt) + " · " + p.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeletePayment(p) }) { Icon(Icons.Filled.Delete, "Delete payment") }
                    }
                }
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            modifier = Modifier.fillMaxWidth(0.94f).widthIn(max = 560.dp),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = { showEditor = false },
            title = { Text(uiText(if (editing == null) "Create chit" else "Edit chit")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text(uiText("Chit name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(members, { members = it.filter(Char::isDigit).take(3) },
                        label = { Text(uiText("Total members")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Box(Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { expandedCycle = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(uiText("Cycle: ") + cycleMonths + " month(s)")
                        }
                        DropdownMenu(expanded = expandedCycle, onDismissRequest = { expandedCycle = false }) {
                            (1..12).forEach { m ->
                                DropdownMenuItem(text = { Text(uiText(m.toString() + " month(s)")) },
                                    onClick = { cycleMonths = m.toString(); expandedCycle = false })
                            }
                        }
                    }
                    OutlinedTextField(totalAmount, { totalAmount = amountInputFormat(it) }, label = { Text(uiText("Total chit amount (₹)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text(uiText("Per person: ") + money(perPerson), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(uiText("Interest pool: ") + money(interestPool), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary)
                    OutlinedTextField(startDate, { startDate = it }, label = { Text(uiText("Start date (DD/MM/YYYY)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(notes, { notes = it }, label = { Text(uiText("Notes (optional)")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Text(uiText("Members are automatically created as Person 1, Person 2, etc. Rename each person from the member list after saving."),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                val parsedDate = runCatching { LocalDate.parse(startDate, dateFormatter) }.getOrNull()
                TextButton(enabled = name.isNotBlank() && count > 0 && total > 0 && parsedDate != null,
                    onClick = {
                        val millis = parsedDate!!.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        val roster = if (editing == null) (1..count).map { index ->
                            ChitMemberEntity(chitId = 0L, memberName = "Person " + index, liftedInCycle = null)
                        } else {
                            val existing = allMembers.filter { it.chitId == editing!!.id }.sortedBy { it.id }
                            (1..count).map { index -> existing.getOrNull(index - 1) ?: ChitMemberEntity(
                                chitId = editing!!.id, memberName = "Person " + index, liftedInCycle = null
                            ) }
                        }
                        onSave(ChitEntity(id = editing?.id ?: 0L, personName = name.trim(), memberCount = count,
                            actualAmount = total, interestAmount = interestPool, cycle = cycleMonths, startDate = millis, notes = notes.trim()), roster)
                        showEditor = false
                    }) { Text(uiText("Save chit")) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text(uiText("Cancel")) } })
    }

    memberEditor?.let { (chit, member) ->
        AlertDialog(onDismissRequest = { memberEditor = null }, title = { Text(uiText("Edit member")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(memberName, { memberName = it }, label = { Text(uiText("Member name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Box {
                        OutlinedButton(onClick = { liftMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(memberLiftCycle?.let { uiText("Lifted in cycle ") + it }
                                ?: "Automatic · Person " + (allMembers.filter { it.chitId == chit.id }.sortedBy { it.id }.indexOfFirst { it.id == member.id } + 1))
                        }
                        DropdownMenu(expanded = liftMenuExpanded, onDismissRequest = { liftMenuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text(uiText("Automatic · Person ") + (allMembers.filter { it.chitId == chit.id }.sortedBy { it.id }.indexOfFirst { it.id == member.id } + 1)) },
                                onClick = { memberLiftCycle = null; liftMenuExpanded = false }
                            )
                            (1..chit.memberCount).forEach { cycle ->
                                DropdownMenuItem(text = { Text(uiText("Lifted in cycle ") + cycle) }, onClick = { memberLiftCycle = cycle; liftMenuExpanded = false })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = memberName.isNotBlank(), onClick = {
                    val roster = allMembers.filter { it.chitId == chit.id }.map {
                        if (it.id == member.id) it.copy(memberName = memberName.trim(), liftedInCycle = memberLiftCycle) else it
                    }
                    onSave(chit, roster)
                    memberEditor = null
                }) { Text(uiText("Save member")) }
            },
            dismissButton = { TextButton(onClick = { memberEditor = null }) { Text(uiText("Cancel")) } })
    }

    paymentFor?.let { chit ->
        AlertDialog(onDismissRequest = { paymentFor = null }, title = { Text(uiText("Record payment")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(paymentAmount, { paymentAmount = amountInputFormat(it) }, label = { Text(uiText("Amount (₹)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(paymentDate, { paymentDate = it }, label = { Text(uiText("Payment date (DD/MM/YYYY)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(paymentNote, { paymentNote = it }, label = { Text(uiText("Note (optional)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                val parsed = runCatching { LocalDate.parse(paymentDate, dateFormatter) }.getOrNull()
                TextButton(enabled = (parseAmount(paymentAmount) ?: 0.0) > 0.0 && parsed != null, onClick = {
                    val millis = parsed!!.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    onAddPayment(ChitPaymentEntity(chitId = chit.id, amount = parseAmount(paymentAmount)!!, paidAt = millis, note = paymentNote.trim()))
                    paymentFor = null
                }) { Text(uiText("Save payment")) }
            }, dismissButton = { TextButton(onClick = { paymentFor = null }) { Text(uiText("Cancel")) } })
    }
    deleteTarget?.let { chit ->
        AlertDialog(onDismissRequest = { deleteTarget = null }, title = { Text(uiText("Delete chit?")) },
            text = { Text(uiText("Delete ") + chit.personName + " and its payment history?") },
            confirmButton = { TextButton(onClick = { onDelete(chit); deleteTarget = null }) { Text(uiText("Delete")) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(uiText("Cancel")) } })
    }
}

private fun startDateLabel(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))

private fun loanScreenMoney(value: Double): String {
    val symbols = DecimalFormatSymbols(Locale("en", "IN")).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
    }
    return DecimalFormat("#,##,##0", symbols).apply {
        roundingMode = RoundingMode.HALF_UP
    }.format(value.coerceAtLeast(0.0))
}

private fun money(value: Double): String {
    val symbols = DecimalFormatSymbols(Locale("en", "IN")).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
        currencySymbol = "₹"
    }
    return DecimalFormat("₹#,##,##0.00", symbols).format(value.coerceAtLeast(0.0))
}

private fun parseAmount(text: String): Double? =
    text.replace(",", "").replace("₹", "").trim().toDoubleOrNull()

/** Formats editable amounts with Indian grouping, e.g. 1,23,456.78. */
private fun amountInputFormat(raw: String): String {
    val cleaned = raw.filter { it.isDigit() || it == '.' }
    val dot = cleaned.indexOf('.')
    val integerPart = (if (dot >= 0) cleaned.substring(0, dot) else cleaned)
        .trimStart('0').ifEmpty { if (cleaned.startsWith("0")) "0" else "" }
    val decimalPart = if (dot >= 0) "." + cleaned.substring(dot + 1).filter(Char::isDigit).take(2) else ""
    val grouped = if (integerPart.length <= 3) integerPart else {
        val lastThree = integerPart.takeLast(3)
        val leading = integerPart.dropLast(3).reversed().chunked(2)
            .joinToString(",") { it }.reversed()
        "$leading,$lastThree"
    }
    return grouped + decimalPart
}

private fun amountInWords(value: Double): String {
    val totalPaise = (value.coerceAtLeast(0.0) * 100.0).toLong()
    val rupees = totalPaise / 100
    val paise = totalPaise % 100
    val rupeeWords = indianNumberWords(rupees)
    val paiseWords = if (paise > 0) " and ${indianNumberWords(paise)} Paise" else ""
    return "$rupeeWords Rupees$paiseWords Only"
}

private fun indianNumberWords(number: Long): String {
    if (number == 0L) return "Zero"
    val ones = arrayOf("", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen",
        "Eighteen", "Nineteen")
    val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
    fun underThousand(n: Int): String {
        var v = n
        val parts = mutableListOf<String>()
        if (v >= 100) { parts += ones[v / 100] + " Hundred"; v %= 100 }
        if (v >= 20) { parts += tens[v / 10]; v %= 10 }
        if (v in 1..19) parts += ones[v]
        return parts.joinToString(" ")
    }
    var n = number
    val parts = mutableListOf<String>()
    val crore = n / 10_000_000
    if (crore > 0) { parts += indianNumberWords(crore) + " Crore"; n %= 10_000_000 }
    val lakh = n / 100_000
    if (lakh > 0) { parts += underThousand(lakh.toInt()) + " Lakh"; n %= 100_000 }
    val thousand = n / 1_000
    if (thousand > 0) { parts += underThousand(thousand.toInt()) + " Thousand"; n %= 1_000 }
    if (n > 0) parts += underThousand(n.toInt())
    return parts.joinToString(" ")
}

private fun formatDate(time: Long): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(Date(time))

/**
 * Simple interest using calendar-month anniversaries for completed periods.
 * Each completed month earns one full monthly interest amount. For a partial
 * period, each day is prorated using the actual number of days in that
 * particular calendar month (28/29/30/31).
 * Repayments settle accrued interest first, then reduce principal.
 */
/**
 * Date-to-date monthly simple interest.
 * Each full period runs from an anniversary date to the next anniversary
 * (for example, Dec 24 -> Jan 24 -> Feb 24). A partial period is prorated
 * by the actual number of days in that specific anniversary-to-anniversary
 * period. The same rule naturally handles 28/29/30/31-day months and leap years.
 */
private fun accruedInterest(principal: Double, monthlyRate: Double, startMillis: Long, endMillis: Long): Double {
    if (principal <= 0.0 || monthlyRate <= 0.0 || endMillis <= startMillis) return 0.0
    val zone = ZoneId.systemDefault()
    val start = Instant.ofEpochMilli(startMillis).atZone(zone).toLocalDate()
    val end = Instant.ofEpochMilli(endMillis).atZone(zone).toLocalDate()
    if (end.isBefore(start)) return 0.0

    val hundred = BigDecimal.valueOf(100L)
    val scale = 16
    val rounding = RoundingMode.HALF_UP
    val monthlyInterest = BigDecimal.valueOf(principal)
        .multiply(BigDecimal.valueOf(monthlyRate))
        .divide(hundred, scale, rounding)

    var interest = BigDecimal.ZERO
    var periodStart = start

    // Count each completed date-to-date monthly anniversary as one full month.
    while (true) {
        val nextAnniversary = periodStart.plusMonths(1)
        if (nextAnniversary.isAfter(end)) break
        interest = interest.add(monthlyInterest)
        periodStart = nextAnniversary
    }

    // Prorate the remaining days against this exact monthly anniversary period.
    if (periodStart.isBefore(end)) {
        val nextAnniversary = periodStart.plusMonths(1)
        val periodDays = java.time.temporal.ChronoUnit.DAYS.between(periodStart, nextAnniversary)
        val elapsedDays = java.time.temporal.ChronoUnit.DAYS.between(periodStart, end)
        if (periodDays > 0L && elapsedDays > 0L) {
            interest = interest.add(
                monthlyInterest.multiply(BigDecimal.valueOf(elapsedDays))
                    .divide(BigDecimal.valueOf(periodDays), scale, rounding)
            )
        }
    }

    return interest.setScale(2, rounding).toDouble().coerceAtLeast(0.0)
}
private data class LoanBalanceSnapshot(
    val principalOutstanding: Double,
    val interestOutstanding: Double,
    val principalRepaid: Double,
    val interestPaid: Double
) {
    val totalDue: Double get() = (principalOutstanding + interestOutstanding).coerceAtLeast(0.0)
}

/** Replays repayments chronologically; editing or deleting a payment therefore
 * recalculates all later interest on the correct remaining principal. */
private fun loanBalance(
    loan: LoanEntity,
    payments: List<PaymentEntity>,
    asOfMillis: Long
): LoanBalanceSnapshot {
    val rounding = RoundingMode.HALF_UP
    fun cents(value: Double) = BigDecimal.valueOf(value).setScale(2, rounding)
    var principal = cents(loan.principal)
    var interest = BigDecimal.ZERO.setScale(2, rounding)
    var principalRepaid = BigDecimal.ZERO.setScale(2, rounding)
    var interestPaid = BigDecimal.ZERO.setScale(2, rounding)
    var cursor = loan.startDate

    payments.asSequence()
        .filter { it.loanId == loan.id && it.paidAt >= loan.startDate && it.paidAt <= asOfMillis }
        .sortedWith(compareBy<PaymentEntity> { it.paidAt }.thenBy { it.id })
        .forEach { payment ->
            if (payment.paidAt > cursor && principal > BigDecimal.ZERO) {
                interest = interest.add(cents(accruedInterest(principal.toDouble(), loan.monthlyRate, cursor, payment.paidAt)))
            }
            var remaining = cents(payment.amount).max(BigDecimal.ZERO)
            val interestPart = remaining.min(interest)
            interest = interest.subtract(interestPart)
            interestPaid = interestPaid.add(interestPart)
            remaining = remaining.subtract(interestPart)
            val principalPart = remaining.min(principal)
            principal = principal.subtract(principalPart)
            principalRepaid = principalRepaid.add(principalPart)
            cursor = maxOf(cursor, payment.paidAt)
        }

    if (asOfMillis > cursor && principal > BigDecimal.ZERO) {
        interest = interest.add(cents(accruedInterest(principal.toDouble(), loan.monthlyRate, cursor, asOfMillis)))
    }
    return LoanBalanceSnapshot(
        principal.setScale(2, rounding).toDouble(),
        interest.setScale(2, rounding).toDouble(),
        principalRepaid.setScale(2, rounding).toDouble(),
        interestPaid.setScale(2, rounding).toDouble()
    )
}

private fun elapsedLoanDays(startMillis: Long, endMillis: Long): Long {
    val zone = ZoneId.systemDefault()
    val start = Instant.ofEpochMilli(startMillis).atZone(zone).toLocalDate()
    val end = Instant.ofEpochMilli(endMillis).atZone(zone).toLocalDate()
    return java.time.temporal.ChronoUnit.DAYS.between(start, end).coerceAtLeast(0)
}

@Composable
private fun PranikaLoadingSkeleton(modifier: Modifier, page: AppPage) {
    Column(
        modifier.fillMaxSize()
            .background(PranikaPalette.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (page) {
            AppPage.Home -> {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    SkeletonLine(0.64f, 23.dp)
                    SkeletonLine(0.88f, 11.dp)
                }
                SkeletonCard(Modifier.fillMaxWidth().height(132.dp), 22.dp) {
                    SkeletonLine(0.48f, 10.dp)
                    SkeletonLine(0.76f, 25.dp)
                    SkeletonLine(0.62f, 10.dp)
                }
                SkeletonSectionHeading()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonCard(Modifier.weight(1f).height(82.dp), 18.dp) {
                        SkeletonLine(0.68f, 9.dp); SkeletonLine(0.82f, 17.dp)
                    }
                    SkeletonCard(Modifier.weight(1f).height(82.dp), 18.dp) {
                        SkeletonLine(0.68f, 9.dp); SkeletonLine(0.82f, 17.dp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonCard(Modifier.weight(1f).height(82.dp), 18.dp) {
                        SkeletonLine(0.68f, 9.dp); SkeletonLine(0.82f, 17.dp)
                    }
                    SkeletonCard(Modifier.weight(1f).height(82.dp), 18.dp) {
                        SkeletonLine(0.68f, 9.dp); SkeletonLine(0.82f, 17.dp)
                    }
                }
                SkeletonCard(Modifier.fillMaxWidth().height(158.dp), 24.dp) {
                    SkeletonLine(0.38f, 10.dp); SkeletonLine(0.72f, 19.dp)
                    SkeletonLine(0.55f, 25.dp); SkeletonLine(0.83f, 10.dp)
                }
                SkeletonSectionHeading()
                SkeletonCard(Modifier.fillMaxWidth().height(126.dp), 24.dp) {
                    SkeletonLine(0.45f, 15.dp); SkeletonLine(0.78f, 10.dp)
                    SkeletonLine(0.68f, 10.dp); SkeletonLine(0.58f, 10.dp)
                }
                SkeletonSectionHeading()
                SkeletonCard(Modifier.fillMaxWidth().height(126.dp), 24.dp) {
                    SkeletonLine(0.45f, 15.dp); SkeletonLine(0.78f, 10.dp)
                    SkeletonLine(0.68f, 10.dp); SkeletonLine(0.58f, 10.dp)
                }
                SkeletonCard(Modifier.fillMaxWidth().height(148.dp), 24.dp) {
                    SkeletonLine(0.42f, 10.dp); SkeletonLine(0.72f, 20.dp)
                    SkeletonLine(0.55f, 10.dp); SkeletonLine(0.82f, 10.dp)
                }
            }
            AppPage.Loans -> {
                SkeletonLine(1f, 54.dp)
                SkeletonLine(0.62f, 12.dp)
                repeat(3) {
                    SkeletonCard(Modifier.fillMaxWidth().height(150.dp), 18.dp) {
                        SkeletonLine(0.42f, 10.dp); SkeletonLine(0.72f, 18.dp)
                        SkeletonLine(0.54f, 24.dp); SkeletonLine(0.86f, 10.dp)
                    }
                }
            }
            AppPage.Chits, AppPage.Paddy -> {
                SkeletonSectionHeading()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonCard(Modifier.weight(1f).height(82.dp), 18.dp) {
                        SkeletonLine(0.68f, 9.dp); SkeletonLine(0.82f, 17.dp)
                    }
                    SkeletonCard(Modifier.weight(1f).height(82.dp), 18.dp) {
                        SkeletonLine(0.68f, 9.dp); SkeletonLine(0.82f, 17.dp)
                    }
                }
                repeat(3) {
                    SkeletonCard(Modifier.fillMaxWidth().height(142.dp), 24.dp) {
                        SkeletonLine(0.44f, 12.dp); SkeletonLine(0.72f, 19.dp)
                        SkeletonLine(0.56f, 10.dp); SkeletonLine(0.84f, 10.dp)
                    }
                }
            }
            else -> {
                SkeletonSectionHeading()
                repeat(4) {
                    SkeletonCard(Modifier.fillMaxWidth().height(112.dp), 22.dp) {
                        SkeletonLine(0.48f, 13.dp); SkeletonLine(0.84f, 10.dp)
                        SkeletonLine(0.68f, 10.dp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SkeletonSectionHeading() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SkeletonLine(0.34f, 17.dp)
        SkeletonLine(0.76f, 10.dp)
    }
}

@Composable
private fun SkeletonLine(
    widthFraction: Float = 1f,
    height: androidx.compose.ui.unit.Dp = 10.dp
) {
    Box(
        Modifier.fillMaxWidth(widthFraction)
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(PranikaPalette.muted.copy(alpha = 0.24f))
    )
}

@Composable
private fun SkeletonCard(
    modifier: Modifier,
    radius: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Card(
        modifier = modifier.border(1.dp, PranikaPalette.hairline, shape),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = PranikaPalette.elevated, contentColor = PranikaPalette.text),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            content()
        }
    }
}
