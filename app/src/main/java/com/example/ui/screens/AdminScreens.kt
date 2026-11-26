package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Announcement
import com.example.data.model.Tournament
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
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
import com.example.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoginScreen(
  currentUserEmail: String,
  adminViewModel: AdminViewModel,
  onBack: () -> Unit,
  onUnlocked: () -> Unit,
) {
  val isAuthorized by adminViewModel.isAuthorizedAdmin.collectAsStateWithLifecycle()
  val hasPin by adminViewModel.hasPinConfigured.collectAsStateWithLifecycle()
  val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()
  val message by adminViewModel.adminMessage.collectAsStateWithLifecycle()
  var pin by remember { mutableStateOf("") }

  LaunchedEffect(Unit) { adminViewModel.refreshAdminAuthStatus() }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Admin Security Gate", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
      contentAlignment = Alignment.Center,
    ) {
      GlassCard(
        modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
        borderColor = ElectricPurple.copy(alpha = 0.6f),
      ) {
        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ElectricPurple)
        Spacer(Modifier.height(8.dp))
        Text("CC Coin Admin Console", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Text("Signed in as: $currentUserEmail", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(Modifier.height(12.dp))

        if (!isAuthorized) {
          Text(
            "Access Denied: Only authorized administrator accounts verified in Firebase security rules can unlock the Admin Console.",
            style = MaterialTheme.typography.bodyMedium,
            color = NeonRed,
          )
        } else {
          Text(
            if (hasPin) "Enter your 4–8 digit Admin Security PIN." else "First-time setup: Create your 4–8 digit Admin Security PIN.",
            style = MaterialTheme.typography.bodyMedium,
            color = NeonCyan,
          )
          Spacer(Modifier.height(10.dp))
          OutlinedTextField(
            value = pin,
            onValueChange = { if (it.all(Char::isDigit) && it.length <= 8) pin = it },
            label = { Text("Admin PIN") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = ElectricPurple) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricPurple,
                unfocusedBorderColor = GlassBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("admin_pin_input"),
          )
          if (message != null) {
            Spacer(Modifier.height(6.dp))
            Text(message.orEmpty(), style = MaterialTheme.typography.bodySmall, color = WarningOrange)
          }
          Spacer(Modifier.height(12.dp))
          NeonPrimaryButton(
            text = if (hasPin) "Verify & Unlock Console" else "Set PIN & Unlock",
            loading = isBusy,
            onClick = { adminViewModel.verifyPin(pin, onUnlocked) },
            modifier = Modifier.fillMaxWidth(),
            testTag = "admin_unlock_button",
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
  adminViewModel: AdminViewModel,
  tournaments: List<Tournament>,
  onBack: () -> Unit,
  onOpenUsers: () -> Unit,
  onOpenTournaments: () -> Unit,
  onOpenJoinHistory: () -> Unit,
  onOpenDeposits: () -> Unit,
  onOpenWithdrawals: () -> Unit,
  onOpenUpiSettings: () -> Unit,
  onOpenBans: () -> Unit,
  onOpenAnnouncements: () -> Unit,
) {
  val users by adminViewModel.allUsers.collectAsStateWithLifecycle()
  val deposits by adminViewModel.allDeposits.collectAsStateWithLifecycle()
  val withdrawals by adminViewModel.allWithdrawals.collectAsStateWithLifecycle()
  val transactions by adminViewModel.allTransactions.collectAsStateWithLifecycle()
  val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()

  val bannedCount = users.count { it.bannedAccount }
  val activeUsers = users.size - bannedCount
  val activeMatches = tournaments.count { it.status in listOf("OPEN", "UPCOMING", "LIVE") }
  val totalDeposits = deposits.filter { it.status == "APPROVED" }.sumOf { it.amount }
  val pendingDeposits = deposits.count { it.status == "PENDING" }
  val pendingWithdrawals = withdrawals.count { it.status == "PENDING" || it.status == "PROCESSING" }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Admin Command Center", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Admin", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = NeonCyan),
      )
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(padding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text("PLATFORM OVERVIEW", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
      }
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StatTile("Total Users", users.size.toString(), Icons.Filled.Group, NeonCyan, Modifier.weight(1f))
          StatTile("Active / Banned", "$activeUsers / $bannedCount", Icons.Filled.Block, NeonRed, Modifier.weight(1f))
        }
      }
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StatTile("Tournaments", "${tournaments.size} ($activeMatches active)", Icons.Filled.EmojiEvents, CoinGold, Modifier.weight(1f))
          StatTile("Total Deposits", "₹${totalDeposits.toInt()}", Icons.Filled.Payments, NeonGreen, Modifier.weight(1f))
        }
      }
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StatTile("Pending Deposits", pendingDeposits.toString(), Icons.Filled.AccountBalance, WarningOrange, Modifier.weight(1f))
          StatTile("Pending Withdraw", pendingWithdrawals.toString(), Icons.Filled.ArrowOutward, ElectricPurple, Modifier.weight(1f))
        }
      }
      item {
        StatTile("Total Ledger Transactions", transactions.size.toString(), Icons.AutoMirrored.Filled.ReceiptLong, NeonCyan, Modifier.fillMaxWidth())
      }

      if (tournaments.isEmpty()) {
        item {
          NeonPrimaryButton(
            text = "Publish Starter BR / CS / Lone Wolf Brackets",
            loading = isBusy,
            onClick = { adminViewModel.seedStarterTournaments() },
            modifier = Modifier.fillMaxWidth(),
            testTag = "admin_seed_tournaments_button",
          )
        }
      }

      item {
        Text("MANAGEMENT MODULES", style = MaterialTheme.typography.labelLarge, color = ElectricPurple)
      }
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          AdminMenuButton("User Management (${users.size})", Icons.Filled.Group, NeonCyan, onOpenUsers, "admin_menu_users")
          AdminMenuButton("Tournament & Room Management (${tournaments.size})", Icons.Filled.EmojiEvents, CoinGold, onOpenTournaments, "admin_menu_tournaments")
          AdminMenuButton("Deposit Approvals ($pendingDeposits pending)", Icons.Filled.Payments, NeonGreen, onOpenDeposits, "admin_menu_deposits")
          AdminMenuButton("Withdrawal Management ($pendingWithdrawals pending)", Icons.Filled.ArrowOutward, WarningOrange, onOpenWithdrawals, "admin_menu_withdrawals")
          AdminMenuButton("Match Join History", Icons.Filled.History, NeonCyan, onOpenJoinHistory, "admin_menu_join_history")
          AdminMenuButton("UPI, Bank & Support Settings", Icons.Filled.Settings, ElectricPurple, onOpenUpiSettings, "admin_menu_upi")
          AdminMenuButton("Ban Management ($bannedCount banned)", Icons.Filled.Block, NeonRed, onOpenBans, "admin_menu_bans")
          AdminMenuButton("Announcements & Audit Logs", Icons.Filled.Campaign, CoinGold, onOpenAnnouncements, "admin_menu_announcements")
        }
      }
    }
  }
}

@Composable
private fun AdminMenuButton(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accent: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  tag: String,
) {
  GlassCard(
    modifier = Modifier.fillMaxWidth().testTag(tag),
    onClick = onClick,
    borderColor = accent.copy(alpha = 0.45f),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = title, tint = accent)
      Spacer(Modifier.width(12.dp))
      Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
      Text("→", style = MaterialTheme.typography.titleLarge, color = accent)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUserManagementScreen(
  adminViewModel: AdminViewModel,
  onBack: () -> Unit,
) {
  val users by adminViewModel.allUsers.collectAsStateWithLifecycle()
  val transactions by adminViewModel.allTransactions.collectAsStateWithLifecycle()
  var query by remember { mutableStateOf("") }
  var selectedUser by remember { mutableStateOf<UserProfile?>(null) }

  val filtered =
    remember(users, query) {
      val q = query.trim().lowercase()
      if (q.isEmpty()) users
      else users.filter {
        it.username.lowercase().contains(q) || it.freeFireUid.contains(q) || it.email.lowercase().contains(q)
      }
    }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("User Management", style = MaterialTheme.typography.titleLarge) },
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
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        label = { Text("Search by Username or Free Fire UID") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonCyan) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
        modifier = Modifier.fillMaxWidth().padding(16.dp).testTag("admin_user_search"),
      )

      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(filtered, key = { it.userId }) { user ->
          GlassCard(
            onClick = { selectedUser = user },
            borderColor = if (user.bannedAccount) NeonRed.copy(alpha = 0.6f) else GlassBorder,
          ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column(modifier = Modifier.weight(1f)) {
                Text(user.username, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text("UID: ${user.freeFireUid} • ${user.email}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(
                  "Main: ₹${user.walletBalance.toInt()} • Promo: ₹${user.promoBalance.toInt()}",
                  style = MaterialTheme.typography.labelMedium,
                  color = CoinGold,
                )
              }
              StatusPill(
                text = if (user.bannedAccount) "BANNED" else "ACTIVE",
                color = if (user.bannedAccount) NeonRed else NeonGreen,
              )
            }
          }
        }
      }
    }

    selectedUser?.let { user ->
      var promoDelta by remember { mutableStateOf("10") }
      var promoReason by remember { mutableStateOf("Event Reward") }
      var banReason by remember { mutableStateOf(user.banReason ?: "Policy Violation") }
      val userTxs = transactions.filter { it.userId == user.userId }.take(4)

      AlertDialog(
        onDismissRequest = { selectedUser = null },
        containerColor = DarkNavy,
        title = { Text("${user.username} (UID ${user.freeFireUid})", color = TextPrimary) },
        text = {
          Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("Phone: ${user.phone} • UPI: ${user.upiId}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text("Wallet: ₹${user.walletBalance.toInt()} • Promo: ₹${user.promoBalance.toInt()}", style = MaterialTheme.typography.titleSmall, color = CoinGold)
            OutlinedTextField(
              value = promoDelta,
              onValueChange = { promoDelta = it },
              label = { Text("Promo Coin Delta (e.g. 20 or -10)") },
              colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
            )
            OutlinedTextField(
              value = promoReason,
              onValueChange = { promoReason = it },
              label = { Text("Adjustment Audit Reason") },
              colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
            )
            NeonPrimaryButton(
              text = "Apply Promo Adjustment",
              onClick = {
                val delta = promoDelta.toDoubleOrNull()
                if (delta != null && delta != 0.0) {
                  adminViewModel.adjustPromoCoins(user.userId, delta, promoReason)
                  selectedUser = null
                }
              },
              modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
              value = banReason,
              onValueChange = { banReason = it },
              label = { Text("Ban Reason") },
              colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonRed, unfocusedBorderColor = GlassBorder),
            )
            NeonOutlinedButton(
              text = if (user.bannedAccount) "Unban Account & UID" else "Ban Account & UID",
              onClick = {
                adminViewModel.setBan(user.userId, user.freeFireUid, !user.bannedAccount, banReason)
                selectedUser = null
              },
              borderColor = if (user.bannedAccount) NeonGreen else NeonRed,
              contentColor = if (user.bannedAccount) NeonGreen else NeonRed,
              modifier = Modifier.fillMaxWidth(),
            )
            if (userTxs.isNotEmpty()) {
              Text("Recent Transactions:", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
              userTxs.forEach { t ->
                Text("• ${t.type} ₹${t.amount.toInt()} (${t.status})", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { selectedUser = null }) { Text("Close", color = TextSecondary) }
        },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBanManagementScreen(
  adminViewModel: AdminViewModel,
  onBack: () -> Unit,
) {
  val users by adminViewModel.allUsers.collectAsStateWithLifecycle()
  val bannedUids by adminViewModel.bannedUids.collectAsStateWithLifecycle()
  var ffUidInput by remember { mutableStateOf("") }
  var reasonInput by remember { mutableStateOf("") }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Ban Management", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(padding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        GlassCard(borderColor = NeonRed.copy(alpha = 0.55f)) {
          Text("Ban Free Fire UID / Linked Account", style = MaterialTheme.typography.titleMedium, color = NeonRed)
          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = ffUidInput,
            onValueChange = { if (it.all(Char::isDigit) && it.length <= 15) ffUidInput = it },
            label = { Text("Free Fire UID") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonRed, unfocusedBorderColor = GlassBorder),
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = reasonInput,
            onValueChange = { reasonInput = it },
            label = { Text("Ban Reason") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonRed, unfocusedBorderColor = GlassBorder),
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(10.dp))
          NeonPrimaryButton(
            text = "Ban UID & Account",
            enabled = ffUidInput.length >= 6,
            onClick = {
              val user = users.firstOrNull { it.freeFireUid == ffUidInput }
              adminViewModel.setBan(user?.userId, ffUidInput, true, reasonInput)
              ffUidInput = ""
              reasonInput = ""
            },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      item {
        Text("CURRENTLY BANNED UIDS (${bannedUids.size})", style = MaterialTheme.typography.labelLarge, color = NeonRed)
      }
      if (bannedUids.isEmpty()) {
        item {
          EmptyStateView(
            icon = Icons.Filled.CheckCircle,
            title = "No banned UIDs",
            subtitle = "All registered players currently comply with Fair Play rules.",
          )
        }
      } else {
        items(bannedUids, key = { it.freeFireUid }) { reg ->
          GlassCard(borderColor = NeonRed.copy(alpha = 0.5f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f)) {
                Text("${reg.username} • UID ${reg.freeFireUid}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(reg.banReason ?: "Policy violation", style = MaterialTheme.typography.bodySmall, color = NeonRed)
              }
              NeonOutlinedButton(
                text = "Unban",
                onClick = { adminViewModel.setBan(reg.userId, reg.freeFireUid, false, "Ban lifted") },
                borderColor = NeonGreen,
                contentColor = NeonGreen,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAnnouncementManagementScreen(
  adminViewModel: AdminViewModel,
  announcements: List<Announcement>,
  onBack: () -> Unit,
) {
  val auditLogs by adminViewModel.auditLogs.collectAsStateWithLifecycle()
  var title by remember { mutableStateOf("") }
  var message by remember { mutableStateOf("") }
  var priority by remember { mutableStateOf("INFO") }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Announcements & Audit Logs", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(padding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        GlassCard(borderColor = CoinGold.copy(alpha = 0.5f)) {
          Text("Publish Global Announcement", style = MaterialTheme.typography.titleMedium, color = CoinGold)
          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = CoinGold, unfocusedBorderColor = GlassBorder),
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Message") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = CoinGold, unfocusedBorderColor = GlassBorder),
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("INFO", "TOURNAMENT", "URGENT").forEach { p ->
              FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
            }
          }
          Spacer(Modifier.height(8.dp))
          NeonPrimaryButton(
            text = "Publish Announcement",
            enabled = title.trim().length >= 2 && message.trim().length >= 2,
            onClick = {
              adminViewModel.publishAnnouncement(title, message, priority)
              title = ""
              message = ""
            },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      item {
        Text("LIVE ANNOUNCEMENTS (${announcements.size})", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
      }
      items(announcements, key = { it.id }) { ann ->
        GlassCard {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(ann.title, style = MaterialTheme.typography.titleSmall, color = CoinGold)
              Text(ann.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            IconButton(onClick = { adminViewModel.deleteAnnouncement(ann.id) }) {
              Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = NeonRed)
            }
          }
        }
      }

      item {
        Text("ADMIN AUDIT LOGS (${auditLogs.size})", style = MaterialTheme.typography.labelLarge, color = ElectricPurple)
      }
      items(auditLogs.take(25), key = { it.id }) { log ->
        GlassCard(contentPadding = PaddingValues(12.dp)) {
          Text(log.action, style = MaterialTheme.typography.labelMedium, color = NeonCyan, fontWeight = FontWeight.Bold)
          Text(log.details, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
          Text(
            "${log.adminEmail} • ${log.createdAt?.toDate()?.time?.let(::formatTimestamp) ?: "Now"}",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
        }
      }
    }
  }
}
