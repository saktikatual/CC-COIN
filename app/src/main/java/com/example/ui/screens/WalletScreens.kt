package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConfig
import com.example.data.model.DepositRequest
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.ui.components.ConfirmFinancialDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.UpiQrCodeCard
import com.example.ui.components.formatTimestamp
import com.example.ui.components.statusColor
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningOrange
import java.net.URLEncoder
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun WalletDashboardScreen(
  profile: UserProfile,
  transactions: List<WalletTransaction>,
  deposits: List<DepositRequest>,
  withdrawals: List<WithdrawalRequest>,
  onAddCoins: () -> Unit,
  onWithdraw: () -> Unit,
  onViewAllTransactions: () -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize().background(DeepBlack),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Text("CC COIN WALLET", style = MaterialTheme.typography.headlineMedium, color = NeonCyan)
    }

    item {
      GlassCard(borderColor = NeonCyan.copy(alpha = 0.5f)) {
        Text("AVAILABLE WITHDRAWABLE BALANCE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        Text(
          text = "₹${String.format("%.2f", profile.walletBalance)}",
          style = MaterialTheme.typography.displaySmall,
          color = CoinGold,
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Column {
            Text("Promotional Coins", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text("₹${String.format("%.2f", profile.promoBalance)}", style = MaterialTheme.typography.titleMedium, color = ElectricPurple)
          }
          Column(horizontalAlignment = Alignment.End) {
            Text("Linked UPI ID", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(profile.upiId, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
          }
        }
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          NeonPrimaryButton(
            text = "Add Coins",
            onClick = onAddCoins,
            icon = Icons.Filled.AddCircle,
            modifier = Modifier.weight(1f),
            testTag = "wallet_add_coins_button",
          )
          NeonOutlinedButton(
            text = "Withdraw",
            onClick = onWithdraw,
            icon = Icons.Filled.ArrowOutward,
            modifier = Modifier.weight(1f),
            testTag = "wallet_withdraw_button",
          )
        }
      }
    }

    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WalletMiniMetric("Total Deposits", "₹${profile.totalDeposits.toInt()}", NeonGreen, Modifier.weight(1f))
        WalletMiniMetric("Withdrawals", "₹${profile.totalWithdrawals.toInt()}", WarningOrange, Modifier.weight(1f))
      }
    }
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WalletMiniMetric("Match Winnings", "₹${profile.totalEarnings.toInt()}", CoinGold, Modifier.weight(1f))
        WalletMiniMetric("Referral Rewards", "₹${profile.referralEarnings.toInt()}", ElectricPurple, Modifier.weight(1f))
      }
    }

    if (deposits.any { it.status == "PENDING" }) {
      item {
        Text("PENDING DEPOSITS (24H REVIEW)", style = MaterialTheme.typography.labelLarge, color = WarningOrange)
      }
      items(deposits.filter { it.status == "PENDING" }, key = { it.id }) { dep ->
        PendingDepositTimerCard(dep)
      }
    }

    if (withdrawals.any { it.status == "PENDING" || it.status == "PROCESSING" }) {
      item {
        Text("ACTIVE WITHDRAWAL REQUESTS", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
      }
      items(withdrawals.filter { it.status == "PENDING" || it.status == "PROCESSING" }, key = { it.id }) { wd ->
        GlassCard(borderColor = NeonCyan.copy(alpha = 0.4f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
              Text("₹${wd.amount.toInt()} to ${wd.upiId}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text(
                wd.createdAt?.toDate()?.time?.let(::formatTimestamp) ?: "Just now",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
            StatusPill(text = wd.status, color = statusColor(wd.status))
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("RECENT TRANSACTIONS", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
        TextButton(onClick = onViewAllTransactions, modifier = Modifier.testTag("wallet_view_all_tx_button")) {
          Text("See All", color = NeonCyan)
        }
      }
    }

    if (transactions.isEmpty()) {
      item {
        EmptyStateView(
          icon = Icons.AutoMirrored.Filled.ReceiptLong,
          title = "No transactions yet",
          subtitle = "Deposits, tournament entries, winnings, and withdrawals appear here.",
        )
      }
    } else {
      items(transactions.take(6), key = { it.id }) { tx ->
        TransactionRowCard(tx)
      }
    }
  }
}

@Composable
private fun WalletMiniMetric(
  label: String,
  value: String,
  color: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  GlassCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    Spacer(Modifier.height(2.dp))
    Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
  }
}

@Composable
fun PendingDepositTimerCard(dep: DepositRequest) {
  var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(dep.expiresAtMillis) {
    while (true) {
      now = System.currentTimeMillis()
      delay(1000L)
    }
  }
  val rem = (dep.expiresAtMillis - now).coerceAtLeast(0L)
  val hrs = rem / 3_600_000L
  val mins = (rem % 3_600_000L) / 60_000L
  val secs = (rem % 60_000L) / 1000L

  GlassCard(borderColor = WarningOrange.copy(alpha = 0.6f)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Column(modifier = Modifier.weight(1f)) {
        Text("₹${dep.amount.toInt()} • UTR ${dep.utrNumber}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.Schedule, contentDescription = null, tint = WarningOrange, modifier = Modifier.size(14.dp))
          Spacer(Modifier.width(4.dp))
          Text(
            text = String.format(Locale.US, "Pending timer: %02dh %02dm %02ds", hrs, mins, secs),
            style = MaterialTheme.typography.labelSmall,
            color = WarningOrange,
          )
        }
      }
      StatusPill(text = dep.status, color = statusColor(dep.status))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCoinsScreen(
  config: AppConfig,
  onBack: () -> Unit,
  onProceedToQr: (Double) -> Unit,
) {
  var amountText by remember { mutableStateOf("50") }
  var errorText by remember { mutableStateOf<String?>(null) }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Add Coins (₹1 – ₹1000)", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      GlassCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
        Text("Enter Deposit Amount", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text(
          "Minimum ₹1 • Maximum ₹1000 per transaction.",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
          value = amountText,
          onValueChange = { if (it.all(Char::isDigit) && it.length <= 4) amountText = it },
          label = { Text("Amount (₹)") },
          leadingIcon = { Icon(Icons.Filled.CurrencyRupee, contentDescription = null, tint = CoinGold) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = GlassBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
            ),
          modifier = Modifier.fillMaxWidth().testTag("add_coins_amount_input"),
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(20, 50, 100, 250, 500).forEach { preset ->
            FilterChip(
              selected = amountText == preset.toString(),
              onClick = { amountText = preset.toString() },
              label = { Text("₹$preset") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                  selectedLabelColor = NeonCyan,
                ),
            )
          }
        }
      }

      if (!config.adminUpiId.contains("@")) {
        GlassCard(borderColor = WarningOrange.copy(alpha = 0.6f)) {
          Text("UPI Destination Not Configured Yet", style = MaterialTheme.typography.titleSmall, color = WarningOrange)
          Text(
            "An administrator must configure the official UPI ID in Admin > UPI Settings before QR payments can be processed.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      }

      if (errorText != null) {
        Text(errorText.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = NeonRed)
      }

      NeonPrimaryButton(
        text = "Generate Dynamic UPI QR",
        enabled = config.adminUpiId.contains("@"),
        icon = Icons.Filled.QrCode2,
        onClick = {
          val amt = amountText.toDoubleOrNull()
          if (amt == null || amt < 1.0 || amt > 1000.0) {
            errorText = "Enter an amount between ₹1 and ₹1000."
          } else {
            errorText = null
            onProceedToQr(amt)
          }
        },
        modifier = Modifier.fillMaxWidth(),
        testTag = "add_coins_generate_qr_button",
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpiQrPaymentScreen(
  amount: Double,
  profile: UserProfile,
  config: AppConfig,
  onBack: () -> Unit,
  onProceedToUtr: (txRef: String, upiUri: String) -> Unit,
) {
  val context = LocalContext.current
  val txRef = remember { "CC${System.currentTimeMillis().toString().takeLast(8)}" }
  val encodedNote = remember(profile.userId, txRef) {
    URLEncoder.encode("${profile.userId.take(10)}_$txRef", "UTF-8")
  }
  val encodedName = remember(config.adminUpiName) {
    URLEncoder.encode(config.adminUpiName.ifBlank { "CCCoinEarning" }, "UTF-8")
  }
  val upiUri =
    "upi://pay?pa=${config.adminUpiId}&pn=$encodedName&am=${String.format(Locale.US, "%.2f", amount)}&tn=$encodedNote"

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("UPI QR Payment", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "Pay ₹${amount.toInt()} via Any UPI App",
        style = MaterialTheme.typography.headlineMedium,
        color = CoinGold,
      )

      UpiQrCodeCard(payload = upiUri)

      GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonCyan.copy(alpha = 0.4f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Admin UPI ID", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(config.adminUpiId, style = MaterialTheme.typography.titleSmall, color = NeonCyan)
            Spacer(Modifier.height(6.dp))
            Text("Transaction Ref", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(txRef, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
          }
          IconButton(
            onClick = {
              val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
              cb.setPrimaryClip(ClipData.newPlainText("Admin UPI", config.adminUpiId))
            }
          ) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy UPI ID", tint = NeonCyan)
          }
        }
        if (config.bankDetails.isNotBlank()) {
          Spacer(Modifier.height(8.dp))
          Text("Bank Details: ${config.bankDetails}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
      }

      NeonOutlinedButton(
        text = "Open Installed UPI App",
        onClick = {
          val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri))
          try {
            context.startActivity(intent)
          } catch (_: Exception) {
          }
        },
        icon = Icons.Filled.ArrowOutward,
        modifier = Modifier.fillMaxWidth(),
        testTag = "upi_launch_intent_button",
      )

      NeonPrimaryButton(
        text = "I Have Paid — Submit UTR",
        onClick = { onProceedToUtr(txRef, upiUri) },
        modifier = Modifier.fillMaxWidth(),
        testTag = "proceed_to_utr_button",
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtrSubmissionScreen(
  amount: Double,
  upiUri: String,
  config: AppConfig,
  deposits: List<DepositRequest>,
  isBusy: Boolean,
  onBack: () -> Unit,
  onSubmitUtr: (utr: String) -> Unit,
) {
  var utr by remember { mutableStateOf("") }
  var showConfirm by remember { mutableStateOf(false) }
  var localError by remember { mutableStateOf<String?>(null) }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Submit UTR Verification", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      GlassCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
        Text("Deposit Summary: ₹${amount.toInt()}", style = MaterialTheme.typography.titleMedium, color = CoinGold)
        Text("Paid to: ${config.adminUpiId}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
          value = utr,
          onValueChange = { if (it.length <= 30) utr = it.trim() },
          label = { Text("12-Digit UTR / UPI Ref Number") },
          singleLine = true,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = GlassBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
            ),
          modifier = Modifier.fillMaxWidth().testTag("utr_number_input"),
        )
        if (localError != null) {
          Spacer(Modifier.height(6.dp))
          Text(localError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = NeonRed)
        }
        Spacer(Modifier.height(12.dp))
        NeonPrimaryButton(
          text = "Submit UTR for Admin Approval",
          loading = isBusy,
          onClick = {
            if (utr.length < 6) {
              localError = "Enter a valid UTR / Reference ID (minimum 6 characters)."
            } else {
              localError = null
              showConfirm = true
            }
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "utr_submit_button",
        )
      }

      Text("YOUR PENDING & RECENT DEPOSITS", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
      deposits.take(5).forEach { dep ->
        PendingDepositTimerCard(dep)
      }
    }

    if (showConfirm) {
      ConfirmFinancialDialog(
        title = "Confirm UTR Submission",
        message =
          "Submit UTR '$utr' for ₹${amount.toInt()}? Admin will verify your payment before crediting coins (24h pending window).",
        confirmLabel = "Confirm Submit",
        onConfirm = {
          showConfirm = false
          onSubmitUtr(utr)
        },
        onDismiss = { showConfirm = false },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawCoinsScreen(
  profile: UserProfile,
  config: AppConfig,
  withdrawals: List<WithdrawalRequest>,
  isBusy: Boolean,
  onBack: () -> Unit,
  onOpenSupport: () -> Unit,
  onSubmitWithdraw: (amount: Double, upiId: String) -> Unit,
) {
  var amountText by remember { mutableStateOf("") }
  var upiText by remember(profile.upiId) { mutableStateOf(profile.upiId) }
  var showConfirm by remember { mutableStateOf(false) }
  var localError by remember { mutableStateOf<String?>(null) }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Withdraw Coins", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      GlassCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
        Text("Withdrawable Balance: ₹${String.format("%.2f", profile.walletBalance)}", style = MaterialTheme.typography.titleLarge, color = CoinGold)
        Text(
          "Limits: Min ₹${config.minWithdrawal.toInt()} • Max ₹${config.maxWithdrawal.toInt()} • Support: ${config.supportPhone}",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
          value = amountText,
          onValueChange = { if (it.all(Char::isDigit) && it.length <= 6) amountText = it },
          label = { Text("Withdrawal Amount (₹)") },
          leadingIcon = { Icon(Icons.Filled.CurrencyRupee, contentDescription = null, tint = CoinGold) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = GlassBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
            ),
          modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input"),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = upiText,
          onValueChange = { upiText = it },
          label = { Text("Confirm Destination UPI ID") },
          leadingIcon = { Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = NeonCyan) },
          singleLine = true,
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = NeonCyan,
              unfocusedBorderColor = GlassBorder,
              focusedTextColor = TextPrimary,
              unfocusedTextColor = TextPrimary,
            ),
          modifier = Modifier.fillMaxWidth().testTag("withdraw_upi_input"),
        )
        if (localError != null) {
          Spacer(Modifier.height(6.dp))
          Text(localError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = NeonRed)
        }
        Spacer(Modifier.height(14.dp))
        NeonPrimaryButton(
          text = "Request Withdrawal",
          loading = isBusy,
          onClick = {
            val amt = amountText.toDoubleOrNull()
            localError =
              when {
                amt == null || amt < config.minWithdrawal || amt > config.maxWithdrawal ->
                  "Amount must be between ₹${config.minWithdrawal.toInt()} and ₹${config.maxWithdrawal.toInt()}."
                amt > profile.walletBalance -> "Insufficient withdrawable wallet balance."
                !upiText.contains("@") || upiText.trim().length < 3 -> "Enter a valid UPI ID."
                else -> null
              }
            if (localError == null) showConfirm = true
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "withdraw_submit_button",
        )
      }

      NeonOutlinedButton(
        text = "Withdrawal Help (${config.supportPhone})",
        onClick = onOpenSupport,
        icon = Icons.Filled.SupportAgent,
        modifier = Modifier.fillMaxWidth(),
      )

      Text("WITHDRAWAL HISTORY", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
      if (withdrawals.isEmpty()) {
        EmptyStateView(
          icon = Icons.Filled.ArrowOutward,
          title = "No withdrawals requested",
          subtitle = "Win matches and withdraw your earnings directly to your UPI ID.",
        )
      } else {
        withdrawals.forEach { wd ->
          GlassCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column {
                Text("₹${wd.amount.toInt()} → ${wd.upiId}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                if (!wd.adminNote.isNullOrBlank()) {
                  Text(wd.adminNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
              }
              StatusPill(text = wd.status, color = statusColor(wd.status))
            }
          }
        }
      }
    }

    if (showConfirm) {
      val amt = amountText.toDoubleOrNull() ?: 0.0
      ConfirmFinancialDialog(
        title = "Confirm Withdrawal Request",
        message = "Withdraw ₹${amt.toInt()} to UPI '$upiText'? Coins will be reserved until admin settles the payout.",
        confirmLabel = "Confirm Withdraw",
        onConfirm = {
          showConfirm = false
          onSubmitWithdraw(amt, upiText)
        },
        onDismiss = { showConfirm = false },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
  transactions: List<WalletTransaction>,
  onBack: () -> Unit,
) {
  var selectedFilter by remember { mutableStateOf("ALL") }
  val filters = listOf("ALL", "DEPOSIT", "WITHDRAWAL", "ENTRY_FEE", "WINNINGS", "REFERRAL")
  val filtered =
    remember(transactions, selectedFilter) {
      if (selectedFilter == "ALL") transactions else transactions.filter { it.type == selectedFilter }
    }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Transaction History", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            filters.take(4).forEach { f ->
              FilterChip(
                selected = selectedFilter == f,
                onClick = { selectedFilter = f },
                label = { Text(f.replace("_", " "), style = MaterialTheme.typography.labelSmall) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                    selectedLabelColor = NeonCyan,
                  ),
              )
            }
          }
        }
        if (filtered.isEmpty()) {
          item {
            EmptyStateView(
              icon = Icons.AutoMirrored.Filled.ReceiptLong,
              title = "No matching transactions",
              subtitle = "Try another filter or complete a wallet action.",
            )
          }
        } else {
          items(filtered, key = { it.id }) { tx -> TransactionRowCard(tx) }
        }
      }
    }
  }
}

@Composable
fun TransactionRowCard(tx: WalletTransaction) {
  val isCredit = tx.type in listOf("DEPOSIT", "WINNINGS", "REFERRAL")
  GlassCard(contentPadding = PaddingValues(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(tx.description, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        Text(
          "${tx.typeEnum.label} • ${tx.balanceType} • ${tx.createdAt?.toDate()?.time?.let(::formatTimestamp) ?: "Now"}",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
      }
      Spacer(Modifier.width(8.dp))
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "${if (isCredit) "+" else "-"}₹${tx.amount.toInt()}",
          style = MaterialTheme.typography.titleMedium,
          color = if (isCredit) NeonGreen else NeonRed,
          fontWeight = FontWeight.Bold,
        )
        StatusPill(text = tx.status, color = statusColor(tx.status))
      }
    }
  }
}
