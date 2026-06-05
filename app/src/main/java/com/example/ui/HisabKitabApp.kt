package com.example.ui

import android.app.DatePickerDialog
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.TransactionEntity
import com.example.ui.theme.*
import com.example.viewmodel.TransactionStats
import com.example.viewmodel.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.*

val LocalThemeIsDark = staticCompositionLocalOf { true }

val DeepBlack: Color
    @Composable
    get() = if (LocalThemeIsDark.current) Color(0xFF0A0A0A) else Color(0xFFFAFAFA)

val DarkGreenSurface: Color
    @Composable
    get() = if (LocalThemeIsDark.current) Color(0xFF141416) else Color.White

val CardGreenBorder: Color
    @Composable
    get() = if (LocalThemeIsDark.current) Color(0xFF242427) else Color(0xFFE4E4E7)

val TextWhite: Color
    @Composable
    get() = if (LocalThemeIsDark.current) Color(0xFFF4F4F4) else Color(0xFF18181B)

val TextGray: Color
    @Composable
    get() = if (LocalThemeIsDark.current) Color(0xFF8E8E93) else Color(0xFF71717A)

val TealGray: Color
    @Composable
    get() = if (LocalThemeIsDark.current) Color(0xFF1C1C1E) else Color(0xFFF4F4F5)

@Composable
fun HisabKitabApp(viewModel: TransactionViewModel) {
    val context = LocalContext.current
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isAppUnlocked.collectAsStateWithLifecycle()
    val activeLang by viewModel.language.collectAsStateWithLifecycle()

    HisabKitabTheme(darkTheme = isDarkMode) {
        CompositionLocalProvider(
            LocalAppLanguage provides activeLang,
            LocalThemeIsDark provides isDarkMode
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                if (!isUnlocked) {
                    PinUnlockScreen(
                        viewModel = viewModel,
                        onVerify = { pin ->
                            if (viewModel.unlockApp(pin)) {
                                Toast.makeText(context, "Welcome to HisabKitab!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, Translation.get("wrong_pin", activeLang), Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                } else {
                    MainAppScaffold(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun PinUnlockScreen(viewModel: TransactionViewModel, onVerify: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    val lang = LocalAppLanguage.current
    val context = LocalContext.current

    val isBiometricsActive by viewModel.isBiometricsEnabled.collectAsStateWithLifecycle()
    val fragActivity = context as? androidx.fragment.app.FragmentActivity

    val triggerBiometrics = {
        if (isBiometricsActive && fragActivity != null) {
            val executor = androidx.core.content.ContextCompat.getMainExecutor(context)
            val prompt = androidx.biometric.BiometricPrompt(
                fragActivity,
                executor,
                object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        viewModel.isAppUnlocked.value = true
                        Toast.makeText(context, "Welcome!", Toast.LENGTH_SHORT).show()
                    }
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                    }
                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                    }
                }
            )

            val promptInfo = androidx.biometric.BiometricPrompt.PromptInfo.Builder()
                .setTitle(Translation.get("biometric_prompt_title", lang))
                .setSubtitle(Translation.get("biometric_prompt_subtitle", lang))
                .setNegativeButtonText(Translation.get("use_pin", lang))
                .build()

            prompt.authenticate(promptInfo)
        }
    }

    LaunchedEffect(isBiometricsActive) {
        if (isBiometricsActive) {
            triggerBiometrics()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = "Lock Icon",
            tint = PrimaryEmerald,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = Translation.get("enter_pin", lang),
            style = MaterialTheme.typography.titleLarge,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Visual code indicators
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(bottom = 40.dp)
        ) {
            for (i in 1..4) {
                val filled = code.length >= i
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (filled) PrimaryEmerald else CardGreenBorder)
                        .border(1.5.dp, if (filled) AccentMint else TextGray, CircleShape)
                )
            }
        }

        // 3x4 Numerical Keypad Grid
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(280.dp)
        ) {
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(if (isBiometricsActive) "B" else "", "0", "C")
            )

            for (row in keys) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (key in row) {
                        if (key.isEmpty()) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.2f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkGreenSurface)
                                    .border(1.dp, CardGreenBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (key == "C") {
                                            if (code.isNotEmpty()) code = code.dropLast(1)
                                        } else if (key == "B") {
                                            triggerBiometrics()
                                        } else {
                                            if (code.length < 4) {
                                                code += key
                                                if (code.length == 4) {
                                                    onVerify(code)
                                                    code = ""
                                                }
                                            }
                                        }
                                    }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "C") {
                                    Icon(
                                        imageVector = Icons.Rounded.Backspace,
                                        contentDescription = "Backspace",
                                        tint = ExpenseRed
                                    )
                                } else if (key == "B") {
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = "Biometric Unlock",
                                        tint = PrimaryEmerald,
                                        modifier = Modifier.size(28.dp)
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

sealed class Screen(val route: String, val labelKey: String, val icon: ImageVector) {
    object Home : Screen("home", "home", Icons.Rounded.Home)
    object Analytics : Screen("analytics", "analytics", Icons.Rounded.PieChart)
    object Wallets : Screen("wallets", "wallets", Icons.Rounded.AccountBalanceWallet)
    object Settings : Screen("settings", "settings", Icons.Rounded.Settings)
}

@Composable
fun MainAppScaffold(viewModel: TransactionViewModel) {
    val navController = rememberNavController()
    var showAddDialog by remember { mutableStateOf(false) }
    var transactionToEdit by remember { mutableStateOf<TransactionEntity?>(null) }
    val lang = LocalAppLanguage.current

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = DeepBlack,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .border(width = 1.dp, color = CardGreenBorder, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val items = listOf(Screen.Home, Screen.Analytics, Screen.Wallets, Screen.Settings)
                items.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = Translation.get(screen.labelKey, lang)
                            )
                        },
                        label = {
                            Text(
                                text = Translation.get(screen.labelKey, lang),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepBlack,
                            selectedTextColor = PrimaryEmerald,
                            indicatorColor = PrimaryEmerald,
                            unselectedIconColor = TextGray,
                            unselectedTextColor = TextGray
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PrimaryEmerald,
                contentColor = DeepBlack,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("floating_add_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = Translation.get("add_transaction", lang),
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onEditTransaction = { tx ->
                        transactionToEdit = tx
                    }
                )
            }
            composable(Screen.Analytics.route) {
                AnalyticsScreen(viewModel = viewModel)
            }
            composable(Screen.Wallets.route) {
                WalletsScreen(viewModel = viewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
        }

        // Add Transaction Dialog Form overlay
        if (showAddDialog) {
            TransactionFormDialog(
                onDismiss = { showAddDialog = false },
                onSave = { type, amt, cat, dt, wal, note ->
                    viewModel.addTransaction(type, amt, cat, dt, wal, note)
                    showAddDialog = false
                }
            )
        }

        // Edit Transaction Dialog Form overlay
        if (transactionToEdit != null) {
            TransactionFormDialog(
                transaction = transactionToEdit,
                onDismiss = { transactionToEdit = null },
                onSave = { type, amt, cat, dt, wal, note ->
                    viewModel.updateTransaction(transactionToEdit!!.id, type, amt, cat, dt, wal, note)
                    transactionToEdit = null
                }
            )
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: TransactionViewModel,
    onEditTransaction: (TransactionEntity) -> Unit
) {
    val lang = LocalAppLanguage.current
    val currSymbol by viewModel.currency.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val currentSpend by viewModel.currentMonthSpending.collectAsStateWithLifecycle()
    val budgetLimit by viewModel.budgetLimit.collectAsStateWithLifecycle()
    val recentTxs by viewModel.filteredTransactions.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        // App Custom Greeting Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "আসসালামু আলাইকুম",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextGray,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = Translation.get("app_title", lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }

                // Mini Indicator icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DarkGreenSurface)
                        .border(1.dp, CardGreenBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Secure Badge",
                        tint = PrimaryEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Total Balance Emerald Gradient Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(40.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF059669), Color(0xFF047857))
                        )
                    )
                    .padding(28.dp)
            ) {
                Column {
                    Text(
                        text = Translation.get("total_balance", lang).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFD1FAE5).copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$currSymbol ${String.format("%,.1f", stats.totalBalance)}",
                        style = MaterialTheme.typography.displayMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // Monthly Income & Expenses row inside Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(IncomeGreen.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDownward,
                                        contentDescription = "Income Flag",
                                        tint = IncomeGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = Translation.get("monthly_income", lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextGray
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$currSymbol ${String.format("%,.0f", stats.totalIncome)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(ExpenseRed.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowUpward,
                                        contentDescription = "Expense Flag",
                                        tint = ExpenseRed,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = Translation.get("monthly_expense", lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextGray
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$currSymbol ${String.format("%,.0f", stats.totalExpense)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Monthly Budget Warning progression Block
        if (budgetLimit > 0.0) {
            item {
                val progress = if (budgetLimit > 0) (currentSpend / budgetLimit).toFloat().coerceIn(0f..1f) else 0f
                val budgetExceeded = currentSpend > budgetLimit

                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                    border = BorderStroke(1.dp, if (budgetExceeded) ExpenseRed else CardGreenBorder),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (budgetExceeded) Icons.Rounded.Warning else Icons.Rounded.Savings,
                                    contentDescription = "Warning Badge",
                                    tint = if (budgetExceeded) ExpenseRed else PrimaryEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (budgetExceeded) Translation.get("budget_warning", lang) else Translation.get("budget_limit", lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (budgetExceeded) ExpenseRed else TextWhite
                                )
                            }
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (budgetExceeded) ExpenseRed else PrimaryEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = if (budgetExceeded) ExpenseRed else PrimaryEmerald,
                            trackColor = CardGreenBorder
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        val limitStr = "$currSymbol ${String.format("%,.0f", budgetLimit)}"
                        val spendStr = "$currSymbol ${String.format("%,.0f", currentSpend)}"
                        Text(
                            text = if (budgetExceeded) {
                                String.format(Translation.get("budget_warning_desc", lang), spendStr, limitStr)
                            } else {
                                "${Translation.get("current_month_spending", lang)}: $spendStr / $limitStr"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (budgetExceeded) ExpenseRed.copy(alpha = 0.9f) else TextGray
                        )
                    }
                }
            }
        }

        // Empty State Check
        if (recentTxs.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inbox,
                        contentDescription = "Empty",
                        tint = TextSecondaryTheme(),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = Translation.get("no_transactions", lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray
                    )
                }
            }
        } else {
            // Header for Recent Lists
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Translation.get("recent_transactions", lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Lazy lists of items
            items(recentTxs, key = { it.id }) { tx ->
                TransactionCard(
                    tx = tx,
                    currencySymbol = currSymbol,
                    onEdit = { onEditTransaction(tx) },
                    onDelete = { viewModel.deleteTransaction(tx) }
                )
            }
        }
    }
}

@Composable
fun TransactionCard(
    tx: TransactionEntity,
    currencySymbol: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val isIncome = tx.type == "INCOME"
    val dateStr = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(tx.date))

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, CardGreenBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transaction_item_${tx.id}")
            .clickable { onEdit() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Category Brand Icon Backdrop
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(getCategoryColor(tx.category).copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getCategoryIcon(tx.category),
                        contentDescription = "Category Icon",
                        tint = getCategoryColor(tx.category),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (tx.note.trim().isNotEmpty()) tx.note else tx.category,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Badge denoting the active wallet source
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(getWalletColor(tx.wallet).copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tx.wallet,
                                fontSize = 9.sp,
                                color = getWalletColor(tx.wallet),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Right block with total and micro action delete key
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (isIncome) "+" else "-"} $currencySymbol ${String.format("%.1f", tx.amount)}",
                    color = if (isIncome) IncomeGreen else ExpenseRed,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = TextGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        val lang = LocalAppLanguage.current
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = DarkGreenSurface,
            title = {
                Text(
                    Translation.get("delete_confirm", lang),
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    }
                ) {
                    Text(Translation.get("delete", lang), color = ExpenseRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(Translation.get("cancel", lang), color = TextWhite)
                }
            }
        )
    }
}

@Composable
fun AnalyticsScreen(viewModel: TransactionViewModel) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val currSymbol by viewModel.currency.collectAsStateWithLifecycle()
    val rawTxs by viewModel.allTransactions.collectAsStateWithLifecycle()
    
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val activeWallet by viewModel.selectedWallet.collectAsStateWithLifecycle()
    
    val totalExpense = stats.totalExpense

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        item {
            Text(
                text = Translation.get("analytics", lang),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        // Live search bar
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.searchQuery.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_bar_input"),
                placeholder = { Text(Translation.get("search", lang), color = TextGray) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = PrimaryEmerald) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryEmerald,
                    unfocusedBorderColor = CardGreenBorder,
                    focusedContainerColor = DarkGreenSurface,
                    unfocusedContainerColor = DarkGreenSurface,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Horizontal Category Filter tabs
        item {
            val categories = listOf("All", "Food", "Transport", "Shopping", "Education", "Internet", "Medicine", "Family", "Savings", "Others")
            Text(
                text = Translation.get("filter_by_category", lang),
                style = MaterialTheme.typography.labelMedium,
                color = AccentMint,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScrollableRow(items = categories, selected = activeCategory) { cat ->
                    viewModel.selectedCategory.value = cat
                }
            }
        }

        // Horizontal Wallet select tabs
        item {
            val wallets = listOf("All", "Cash", "bKash", "Nagad", "Bank")
            Text(
                text = Translation.get("filter_by_wallet", lang),
                style = MaterialTheme.typography.labelMedium,
                color = AccentMint,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScrollableRow(items = wallets, selected = activeWallet) { wal ->
                    viewModel.selectedWallet.value = wal
                }
            }
        }

        // Custom drawn Pie Chart Canvas
        item {
            if (totalExpense > 0.0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                    border = BorderStroke(1.dp, CardGreenBorder),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = Translation.get("pie_chart_title", lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        // Drawing Canvas
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(160.dp)
                            ) {
                                Canvas(modifier = Modifier.size(150.dp)) {
                                    var startAngle = 0f
                                    stats.categorySpending.forEach { (cat, amt) ->
                                        val sweep = ((amt / totalExpense) * 360f).toFloat()
                                        drawArc(
                                            color = getCategoryColor(cat),
                                            startAngle = startAngle,
                                            sweepAngle = sweep,
                                            useCenter = true,
                                            size = Size(size.width, size.height),
                                            style = androidx.compose.ui.graphics.drawscope.Fill
                                        )
                                        startAngle += sweep
                                    }
                                }
                                // Inner circle of Donut style
                                Box(
                                    modifier = Modifier
                                        .size(75.dp)
                                        .clip(CircleShape)
                                        .background(DarkGreenSurface)
                                )
                            }

                            // Dynamic Legend Sidebar List
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(start = 12.dp)
                            ) {
                                stats.categorySpending.entries.sortedByDescending { it.value }.take(5).forEach { (cat, amt) ->
                                    val percent = (amt / totalExpense * 100).toInt()
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(getCategoryColor(cat))
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "$cat ($percent%)",
                                            fontSize = 11.sp,
                                            color = TextWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkGreenSurface)
                        .border(1.dp, CardGreenBorder, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Add some expenses to view breakdown analytics",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }
        }

        // Export Report Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                border = BorderStroke(1.dp, CardGreenBorder),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Report Generators",
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                ExportHelper.exportToPdf(
                                    context,
                                    rawTxs,
                                    currSymbol,
                                    stats.totalIncome,
                                    stats.totalExpense,
                                    stats.totalBalance
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald, contentColor = DeepBlack),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Rounded.PictureAsPdf, contentDescription = "PDF arrow")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(Translation.get("export_pdf", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                ExportHelper.exportToCsv(
                                    context,
                                    rawTxs,
                                    currSymbol
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen, contentColor = TextWhite),
                            border = BorderStroke(1.dp, CardGreenBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Rounded.GridOn, contentDescription = "CSV arrow")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(Translation.get("export_excel", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScrollableRow(
    items: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(items) { item ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected == item) PrimaryEmerald else DarkGreenSurface)
                    .border(1.dp, if (selected == item) AccentMint else CardGreenBorder, RoundedCornerShape(12.dp))
                    .clickable { onSelected(item) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = item,
                    fontSize = 12.sp,
                    color = if (selected == item) DeepBlack else TextWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun WalletsScreen(viewModel: TransactionViewModel) {
    val lang = LocalAppLanguage.current
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val currSymbol by viewModel.currency.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        item {
            Text(
                text = Translation.get("wallets", lang),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        // Cash Wallet
        item {
            WalletBrick(
                name = Translation.get("cash", lang),
                balance = stats.walletBalances["Cash"] ?: 0.0,
                currSymbol = currSymbol,
                brandColor = CashGold,
                vectorIcon = Icons.Rounded.LocalAtm,
                accText = "Offline Hand Cash"
            )
        }

        // bKash Wallet
        item {
            WalletBrick(
                name = Translation.get("bkash", lang),
                balance = stats.walletBalances["bKash"] ?: 0.0,
                currSymbol = currSymbol,
                brandColor = BkashPink,
                vectorIcon = Icons.Rounded.MobileFriendly,
                accText = "bKash Mobile Money"
            )
        }

        // Nagad Wallet
        item {
            WalletBrick(
                name = Translation.get("nagad", lang),
                balance = stats.walletBalances["Nagad"] ?: 0.0,
                currSymbol = currSymbol,
                brandColor = NagadOrange,
                vectorIcon = Icons.Rounded.SwapHorizontalCircle,
                accText = "Nagad Digital Wallet"
            )
        }

        // Bank Card Wallet
        item {
            WalletBrick(
                name = Translation.get("bank", lang),
                balance = stats.walletBalances["Bank"] ?: 0.0,
                currSymbol = currSymbol,
                brandColor = BankBlue,
                vectorIcon = Icons.Rounded.CreditCard,
                accText = "Savings Bank Account / Card"
            )
        }
    }
}

@Composable
fun WalletBrick(
    name: String,
    balance: Double,
    currSymbol: String,
    brandColor: Color,
    vectorIcon: ImageVector,
    accText: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, CardGreenBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(brandColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = vectorIcon,
                        contentDescription = name,
                        tint = brandColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(name, fontWeight = FontWeight.Bold, color = TextWhite, style = MaterialTheme.typography.bodyLarge)
                    Text(accText, fontSize = 11.sp, color = TextGray)
                }
            }
            Text(
                text = "$currSymbol ${String.format("%,.1f", balance)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (balance >= 0) PrimaryEmerald else ExpenseRed
            )
        }
    }
}

@Composable
fun SettingsScreen(viewModel: TransactionViewModel) {
    val lang = LocalAppLanguage.current
    val currSymbol by viewModel.currency.collectAsStateWithLifecycle()
    val isDarkSelected by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val budgetLimit by viewModel.budgetLimit.collectAsStateWithLifecycle()
    val rawPinCode by viewModel.pinCode.collectAsStateWithLifecycle()
    val rawTxs by viewModel.allTransactions.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val driveBackupLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val backupStr = viewModel.backupData()
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(backupStr.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(context, "Backup saved successfully!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to write file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val driveRestoreLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val backupStr = inputStream.bufferedReader().use { it.readText() }
                    if (viewModel.restoreData(backupStr)) {
                        Toast.makeText(context, "Backup successfully restored!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Invalid backup data content!", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to read file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    var editLimit by remember { mutableStateOf(if (budgetLimit > 0.0) budgetLimit.toString() else "") }
    var editPin by remember { mutableStateOf(rawPinCode) }
    var restoreText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        item {
            Text(
                text = Translation.get("settings", lang),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        // Dark Mode Toggle
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                border = BorderStroke(1.dp, CardGreenBorder),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Rounded.DarkMode, contentDescription = "Dark mode icon", tint = PrimaryEmerald)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(Translation.get("dark_mode", lang), color = TextWhite, fontWeight = FontWeight.Bold)
                    }
                    Switch(
                        checked = isDarkSelected,
                        onCheckedChange = { viewModel.setDark(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepBlack,
                            checkedTrackColor = PrimaryEmerald,
                            uncheckedThumbColor = TextGray,
                            uncheckedTrackColor = DarkGreenSurface
                        )
                    )
                }
            }
        }

        // Localization Language Settings
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                border = BorderStroke(1.dp, CardGreenBorder),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(Translation.get("language", lang), color = AccentMint, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setLang(AppLanguage.ENGLISH) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (lang == AppLanguage.ENGLISH) PrimaryEmerald else CardGreenBorder
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("English", color = if (lang == AppLanguage.ENGLISH) DeepBlack else TextWhite, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.setLang(AppLanguage.BANGLA) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (lang == AppLanguage.BANGLA) PrimaryEmerald else CardGreenBorder
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("বাংলা", color = if (lang == AppLanguage.BANGLA) DeepBlack else TextWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Currency setting
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                border = BorderStroke(1.dp, CardGreenBorder),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(Translation.get("currency", lang), color = AccentMint, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setCurr("৳") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currSymbol == "৳") PrimaryEmerald else CardGreenBorder
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("BDT (৳)", color = if (currSymbol == "৳") DeepBlack else TextWhite, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.setCurr("$") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currSymbol == "$") PrimaryEmerald else CardGreenBorder
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("USD ($)", color = if (currSymbol == "$") DeepBlack else TextWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Budget Limit Settings
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                border = BorderStroke(1.dp, CardGreenBorder),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(Translation.get("budget_limit", lang), color = AccentMint, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editLimit,
                        onValueChange = { editLimit = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("0.0 (${Translation.get("not_set", lang)})", color = TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryEmerald,
                            unfocusedBorderColor = CardGreenBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val lim = editLimit.toDoubleOrNull() ?: 0.0
                            viewModel.setLimit(lim)
                            Toast.makeText(context, "Budget configured successfully!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald, contentColor = DeepBlack),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(Translation.get("save", lang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Security PIN Lock
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                border = BorderStroke(1.dp, CardGreenBorder),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(Translation.get("pin_lock", lang), color = AccentMint, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    val isLockSet = rawPinCode.isNotEmpty()
                    Text(
                        text = if (isLockSet) Translation.get("pin_enabled", lang) else Translation.get("pin_disabled", lang),
                        fontSize = 11.sp,
                        color = if (isLockSet) PrimaryEmerald else TextGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editPin,
                        onValueChange = { if (it.length <= 4) editPin = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(Translation.get("enter_new_pin", lang), color = TextGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryEmerald,
                            unfocusedBorderColor = CardGreenBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (editPin.length == 4 || editPin.isEmpty()) {
                                    viewModel.setAppPin(editPin)
                                    Toast.makeText(context, "Security settings updated!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "PIN must be exactly 4-digits!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald, contentColor = DeepBlack),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(Translation.get("save", lang), fontWeight = FontWeight.Bold)
                        }

                        if (isLockSet) {
                            Button(
                                onClick = {
                                    viewModel.setAppPin("")
                                    editPin = ""
                                    Toast.makeText(context, "PIN Lock Disabled", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed, contentColor = TextWhite),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(Translation.get("delete", lang), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Biometrics Security Card
        item {
            val isBiometricsActive by viewModel.isBiometricsEnabled.collectAsStateWithLifecycle()
            val hasPin = rawPinCode.isNotEmpty()

            Card(
                colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                border = BorderStroke(1.dp, CardGreenBorder),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = Translation.get("biometrics", lang),
                        color = AccentMint,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = Translation.get("biometrics_desc", lang),
                        fontSize = 11.sp,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(TealGray)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = "Biometric Icon",
                                tint = if (isBiometricsActive) PrimaryEmerald else TextGray,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = Translation.get("biometrics", lang),
                                    color = TextWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (!hasPin) "Please configure a PIN first" else if (isBiometricsActive) "Active" else "Inactive",
                                    color = if (!hasPin) ExpenseRed else if (isBiometricsActive) PrimaryEmerald else TextGray,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Switch(
                            checked = isBiometricsActive && hasPin,
                            onCheckedChange = { checked ->
                                if (!hasPin) {
                                    Toast.makeText(context, "A security PIN must be set first to enable biometrics!", Toast.LENGTH_SHORT).show()
                                    return@Switch
                                }
                                if (checked) {
                                    // Verify hardware
                                    val biometricManager = androidx.biometric.BiometricManager.from(context)
                                    val authStatus = biometricManager.canAuthenticate(androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG)
                                    if (authStatus == androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS) {
                                        // Request biometric prompt to verify
                                        val fragActivity = context as? androidx.fragment.app.FragmentActivity
                                        if (fragActivity != null) {
                                            val executor = androidx.core.content.ContextCompat.getMainExecutor(context)
                                            val prompt = androidx.biometric.BiometricPrompt(
                                                fragActivity, 
                                                executor,
                                                object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                                                    override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) {
                                                        super.onAuthenticationSucceeded(result)
                                                        viewModel.setBiometrics(true)
                                                        Toast.makeText(context, "Biometric authentication enabled!", Toast.LENGTH_SHORT).show()
                                                    }
                                                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                                        super.onAuthenticationError(errorCode, errString)
                                                        Toast.makeText(context, "Verification failed: $errString", Toast.LENGTH_SHORT).show()
                                                    }
                                                    override fun onAuthenticationFailed() {
                                                        super.onAuthenticationFailed()
                                                    }
                                                }
                                            )

                                            val promptInfo = androidx.biometric.BiometricPrompt.PromptInfo.Builder()
                                                .setTitle(Translation.get("biometric_prompt_title", lang))
                                                .setSubtitle(Translation.get("biometric_prompt_subtitle", lang))
                                                .setNegativeButtonText(Translation.get("cancel", lang))
                                                .build()

                                            prompt.authenticate(promptInfo)
                                        } else {
                                            viewModel.setBiometrics(true)
                                            Toast.makeText(context, "Biometric authentication enabled!", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        val errorMsg = when (authStatus) {
                                            androidx.biometric.BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "No biometrics registered. Please register a fingerprint or face lock in system settings."
                                            else -> Translation.get("biometrics_not_ready", lang)
                                        }
                                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    viewModel.setBiometrics(false)
                                    Toast.makeText(context, "Biometric authentication disabled!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DeepBlack,
                                checkedTrackColor = PrimaryEmerald,
                                uncheckedThumbColor = TextGray,
                                uncheckedTrackColor = DarkGreenSurface
                            )
                        )
                    }
                }
            }
        }

        // Backup and Restore Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                border = BorderStroke(1.dp, CardGreenBorder),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(Translation.get("backup_restore", lang), color = AccentMint, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Secure cloud-linked backups using Google Drive or internal storage.", fontSize = 11.sp, color = TextGray)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                driveBackupLauncher.launch("hisabkitab_backup_${System.currentTimeMillis()}.json")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald, contentColor = DeepBlack),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Rounded.CloudUpload, contentDescription = "Backup Drive", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Drive Backup", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                driveRestoreLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen, contentColor = TextWhite),
                            border = BorderStroke(1.dp, CardGreenBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Rounded.CloudDownload, contentDescription = "Restore Drive", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Drive Restore", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = CardGreenBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(Translation.get("backup_desc", lang), fontSize = 11.sp, color = TextGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val backupStr = viewModel.backupData()
                            clipboardManager.setText(AnnotatedString(backupStr))
                            Toast.makeText(context, Translation.get("backup_copied", lang), Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepForestGreen, contentColor = TextWhite),
                        border = BorderStroke(1.dp, CardGreenBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copy Backup String", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(Translation.get("restore_desc", lang), fontSize = 11.sp, color = TextGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = restoreText,
                        onValueChange = { restoreText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(Translation.get("paste_here", lang), color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryEmerald,
                            unfocusedBorderColor = CardGreenBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (restoreText.isNotEmpty()) {
                                if (viewModel.restoreData(restoreText)) {
                                    Toast.makeText(context, Translation.get("restore_success", lang), Toast.LENGTH_SHORT).show()
                                    restoreText = ""
                                } else {
                                    Toast.makeText(context, Translation.get("restore_error", lang), Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald, contentColor = DeepBlack),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(Translation.get("restore_btn", lang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Dangerous Zone
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
                border = BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Danger Zone", color = ExpenseRed, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.clearAllData()
                            editLimit = ""
                            editPin = ""
                            restoreText = ""
                            Toast.makeText(context, "All HisabKitab cleared!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clear All Data", fontWeight = FontWeight.Bold, color = TextWhite)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormDialog(
    transaction: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSave: (type: String, amount: Double, category: String, date: Long, wallet: String, note: String) -> Unit
) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current

    var type by remember { mutableStateOf(transaction?.type ?: "EXPENSE") }
    var amount by remember { mutableStateOf(transaction?.amount?.toString() ?: "") }
    var category by remember { mutableStateOf(transaction?.category ?: "Food") }
    var wallet by remember { mutableStateOf(transaction?.wallet ?: "Cash") }
    var note by remember { mutableStateOf(transaction?.note ?: "") }
    var dateInMillis by remember { mutableStateOf(transaction?.date ?: System.currentTimeMillis()) }

    var expandedCat by remember { mutableStateOf(false) }
    var expandedWallet by remember { mutableStateOf(false) }

    val categories = listOf("Food", "Transport", "Shopping", "Education", "Internet", "Medicine", "Family", "Savings", "Others")
    val wallets = listOf("Cash", "bKash", "Nagad", "Bank")

    val dateStr = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(dateInMillis))

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkGreenSurface),
            border = BorderStroke(1.dp, CardGreenBorder),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (transaction == null) Translation.get("add_transaction", lang) else Translation.get("edit_transaction", lang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                // Tab Switcher (Income vs Expense)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DeepBlack)
                        .padding(4.dp)
                ) {
                    val activeColor = PrimaryEmerald
                    Button(
                        onClick = { type = "EXPENSE" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "EXPENSE") activeColor else Color.Transparent,
                            contentColor = if (type == "EXPENSE") DeepBlack else TextWhite
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(Translation.get("expense", lang), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { type = "INCOME" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "INCOME") activeColor else Color.Transparent,
                            contentColor = if (type == "INCOME") DeepBlack else TextWhite
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(Translation.get("income", lang), fontWeight = FontWeight.Bold)
                    }
                }

                // Amount text input
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(Translation.get("amount", lang), color = TextGray) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("add_amount_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryEmerald,
                        unfocusedBorderColor = CardGreenBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                // Category selector
                ExposedDropdownMenuBox(
                    expanded = expandedCat,
                    onExpandedChange = { expandedCat = it }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(Translation.get("category", lang), color = TextGray) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCat) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryEmerald,
                            unfocusedBorderColor = CardGreenBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCat,
                        onDismissRequest = { expandedCat = false },
                        modifier = Modifier.background(DarkGreenSurface)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, color = TextWhite) },
                                onClick = {
                                    category = cat
                                    expandedCat = false
                                }
                            )
                        }
                    }
                }

                // Wallet selector
                ExposedDropdownMenuBox(
                    expanded = expandedWallet,
                    onExpandedChange = { expandedWallet = it }
                ) {
                    OutlinedTextField(
                        value = wallet,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(Translation.get("wallet", lang), color = TextGray) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedWallet) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryEmerald,
                            unfocusedBorderColor = CardGreenBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedWallet,
                        onDismissRequest = { expandedWallet = false },
                        modifier = Modifier.background(DarkGreenSurface)
                    ) {
                        wallets.forEach { wal ->
                            DropdownMenuItem(
                                text = { Text(wal, color = TextWhite) },
                                onClick = {
                                    wallet = wal
                                    expandedWallet = false
                                }
                            )
                        }
                    }
                }

                // Date Picker trigger button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DeepBlack)
                        .border(1.dp, CardGreenBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            val calendar = Calendar.getInstance().apply { timeInMillis = dateInMillis }
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    val newCal = Calendar.getInstance().apply {
                                        set(Calendar.YEAR, year)
                                        set(Calendar.MONTH, month)
                                        set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                    }
                                    dateInMillis = newCal.timeInMillis
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(Translation.get("date", lang), color = TextGray, fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(dateStr, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Rounded.CalendarToday, contentDescription = "Pick Date", tint = PrimaryEmerald, modifier = Modifier.size(18.dp))
                    }
                }

                // Note description
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(Translation.get("note", lang), color = TextGray) },
                    placeholder = { Text(Translation.get("note_hint", lang), color = TextDarkGray) },
                    modifier = Modifier.fillMaxWidth().testTag("add_note_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryEmerald,
                        unfocusedBorderColor = CardGreenBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Confirmation / Dismiss buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = CardGreenBorder, contentColor = TextWhite),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(Translation.get("cancel", lang), fontSize = 14.sp)
                    }

                    Button(
                        onClick = {
                            val amtVal = amount.toDoubleOrNull()
                            if (amtVal != null && amtVal > 0.0) {
                                onSave(type, amtVal, category, dateInMillis, wallet, note)
                            } else {
                                Toast.makeText(context, "Please enter a valid amount!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald, contentColor = DeepBlack),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(Translation.get("save", lang), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Helpers for thematic variables
@Composable
fun TextSecondaryTheme() = TextGray

fun getCategoryColor(cat: String): Color {
    return when (cat.trim().lowercase()) {
        "food" -> PrimaryEmerald
        "transport" -> BankBlue
        "shopping" -> BkashPink
        "education" -> NagadOrange
        "internet" -> AccentMint
        "medicine" -> ExpenseRed
        "family" -> Color(0xFF8B5CF6)
        "savings" -> Color(0xFF10B981)
        else -> Color(0xFF8E8E93)
    }
}

fun getWalletColor(wallet: String): Color {
    return when (wallet.trim().lowercase()) {
        "cash" -> CashGold
        "bkash" -> BkashPink
        "nagad" -> NagadOrange
        "bank" -> BankBlue
        else -> PrimaryEmerald
    }
}

fun getCategoryIcon(cat: String): ImageVector {
    return when (cat.trim().lowercase()) {
        "food" -> Icons.Rounded.Restaurant
        "transport" -> Icons.Rounded.DirectionsCar
        "shopping" -> Icons.Rounded.ShoppingBag
        "education" -> Icons.Rounded.School
        "internet" -> Icons.Rounded.Language
        "medicine" -> Icons.Rounded.MedicalServices
        "family" -> Icons.Rounded.Group
        "savings" -> Icons.Rounded.TrendingUp
        else -> Icons.Rounded.Category
    }
}
