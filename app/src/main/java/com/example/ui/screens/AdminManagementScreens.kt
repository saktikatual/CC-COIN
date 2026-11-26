package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppConfig
import com.example.data.model.DepositRequest
import com.example.data.model.Tournament
import com.example.data.model.TournamentCategory
import com.example.data.model.WithdrawalRequest
import com.example.ui.components.ConfirmFinancialDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StatusPill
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
import com.example.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTournamentManagementScreen(
  adminViewModel: AdminViewModel,
  tournaments: List<Tournament>,
  onBack: () -> Unit,
) {
  var editingTournament by remember { mutableStateOf<Tournament?>(null) }
  var roomTournament by remember { mutableStateOf<Tournament?>(null) }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Tournament & Room Manager", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingTournament =
            Tournament(
              title = "",
              category = TournamentCategory.BATTLE_ROYALE.name,
              mode = "Solo",
              entryFee = 20.0,
              prizePool = 800.0,
              winnerReward = 500.0,
              perKillReward = 10.0,
              totalSlots = 50L,
              status = "OPEN",
              matchTimeMillis = System.currentTimeMillis() + 3600_000L,
              mapName = "Bermuda",
            )
        },
        containerColor = NeonCyan,
        contentColor = DeepBlack,
        modifier = Modifier.testTag("admin_create_tournament_fab"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Create Tournament")
      }
    },
  ) { padding ->
    if (tournaments.isEmpty()) {
      Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EmptyStateView(
          icon = Icons.Filled.EmojiEvents,
          title = "No tournaments created",
          subtitle = "Tap + to create a Battle Royale, Clash Squad, or Lone Wolf tournament.",
        )
        NeonPrimaryButton(
          text = "Publish Starter Brackets",
          onClick = { adminViewModel.seedStarterTournaments() },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(tournaments, key = { it.id }) { t ->
          GlassCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column(modifier = Modifier.weight(1f)) {
                Text(t.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text("${t.categoryEnum.label} • ${t.mode} • ${t.joinedCount}/${t.totalSlots} slots", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("Entry ₹${t.entryFee.toInt()} • Prize ₹${t.prizePool.toInt()}", style = MaterialTheme.typography.labelMedium, color = CoinGold)
              }
              StatusPill(text = t.status, color = statusColor(t.status))
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              NeonOutlinedButton(
                text = "Edit",
                onClick = { editingTournament = t },
                modifier = Modifier.weight(1f),
              )
              NeonPrimaryButton(
                text = if (t.roomPublished) "Update Room" else "Publish Room",
                onClick = { roomTournament = t },
                icon = Icons.Filled.Key,
                modifier = Modifier.weight(1.2f),
              )
              IconButton(onClick = { adminViewModel.deleteTournament(t.id) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = NeonRed)
              }
            }
          }
        }
      }
    }
  }

  editingTournament?.let { initial ->
    var title by remember(initial) { mutableStateOf(initial.title) }
    var category by remember(initial) { mutableStateOf(initial.categoryEnum) }
    var mode by remember(initial) { mutableStateOf(initial.mode) }
    var entryFee by remember(initial) { mutableStateOf(initial.entryFee.toInt().toString()) }
    var prizePool by remember(initial) { mutableStateOf(initial.prizePool.toInt().toString()) }
    var winnerReward by remember(initial) { mutableStateOf(initial.winnerReward.toInt().toString()) }
    var perKill by remember(initial) { mutableStateOf(initial.perKillReward.toInt().toString()) }
    var totalSlots by remember(initial) { mutableStateOf(initial.totalSlots.toString()) }
    var mapName by remember(initial) { mutableStateOf(initial.mapName) }
    var hoursAhead by remember(initial) { mutableStateOf("2") }

    val modesForCat =
      when (category) {
        TournamentCategory.BATTLE_ROYALE -> listOf("Solo", "Duo", "Squad", "1v1", "50 BR")
        TournamentCategory.CLASH_SQUAD -> listOf("1v1", "2v2", "3v2", "4v4")
        TournamentCategory.LONE_WOLF -> listOf("1v1")
      }

    AlertDialog(
      onDismissRequest = { editingTournament = null },
      containerColor = DarkNavy,
      title = { Text(if (initial.id.isBlank()) "Create Tournament" else "Edit Tournament", color = TextPrimary) },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tournament Title") }, colors = adminFieldColors())
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TournamentCategory.entries.forEach { cat ->
              FilterChip(
                selected = category == cat,
                onClick = {
                  category = cat
                  mode = when (cat) {
                    TournamentCategory.BATTLE_ROYALE -> "Solo"
                    TournamentCategory.CLASH_SQUAD -> "4v4"
                    TournamentCategory.LONE_WOLF -> "1v1"
                  }
                },
                label = { Text(cat.label.split(" ").first()) },
              )
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            modesForCat.forEach { m ->
              FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) })
            }
          }
          OutlinedTextField(value = entryFee, onValueChange = { entryFee = it.filter(Char::isDigit) }, label = { Text("Entry Fee (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminFieldColors())
          OutlinedTextField(value = prizePool, onValueChange = { prizePool = it.filter(Char::isDigit) }, label = { Text("Prize Pool (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminFieldColors())
          OutlinedTextField(value = winnerReward, onValueChange = { winnerReward = it.filter(Char::isDigit) }, label = { Text("Winner Reward (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminFieldColors())
          if (category != TournamentCategory.CLASH_SQUAD) {
            OutlinedTextField(value = perKill, onValueChange = { perKill = it.filter(Char::isDigit) }, label = { Text("Per Kill Reward (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminFieldColors())
          }
          OutlinedTextField(value = totalSlots, onValueChange = { totalSlots = it.filter(Char::isDigit) }, label = { Text("Total Slots (2–100)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminFieldColors())
          OutlinedTextField(value = mapName, onValueChange = { mapName = it }, label = { Text("Map (Bermuda, Purgatory...)") }, colors = adminFieldColors())
          OutlinedTextField(value = hoursAhead, onValueChange = { hoursAhead = it.filter(Char::isDigit) }, label = { Text("Starts In (Hours)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = adminFieldColors())
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            val updated =
              initial.copy(
                title = title.ifBlank { "CC Esports Match" },
                category = category.name,
                mode = mode,
                entryFee = (entryFee.toDoubleOrNull() ?: 20.0).coerceIn(0.0, 1000.0),
                prizePool = prizePool.toDoubleOrNull() ?: 500.0,
                winnerReward = winnerReward.toDoubleOrNull() ?: 300.0,
                perKillReward = if (category == TournamentCategory.CLASH_SQUAD) 0.0 else (perKill.toDoubleOrNull() ?: 0.0),
                totalSlots = (totalSlots.toLongOrNull() ?: 50L).coerceIn(2L, 100L),
                mapName = mapName.ifBlank { "Bermuda" },
                matchTimeMillis =
                  if (initial.id.isBlank()) System.currentTimeMillis() + (hoursAhead.toLongOrNull() ?: 2L) * 3600_000L
                  else initial.matchTimeMillis,
              )
            adminViewModel.saveTournament(updated) { editingTournament = null }
          }
        ) { Text("Save", color = NeonCyan) }
      },
      dismissButton = { TextButton(onClick = { editingTournament = null }) { Text("Cancel", color = TextSecondary) } },
    )
  }

  roomTournament?.let { t ->
    var roomId by remember { mutableStateOf("") }
    var roomPass by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("Join 10 minutes before match time with registered FF UID.") }
    AlertDialog(
      onDismissRequest = { roomTournament = null },
      containerColor = DarkNavy,
      title = { Text("Publish Room: ${t.title}", color = TextPrimary) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = roomId, onValueChange = { roomId = it }, label = { Text("Custom Room ID") }, colors = adminFieldColors())
          OutlinedTextField(value = roomPass, onValueChange = { roomPass = it }, label = { Text("Room Password") }, colors = adminFieldColors())
          OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Lobby Notes") }, colors = adminFieldColors())
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (roomId.trim().length >= 3 && roomPass.trim().isNotEmpty()) {
              adminViewModel.publishRoom(t.id, t.title, roomId, roomPass, notes)
              roomTournament = null
            }
          }
        ) { Text("Publish & Notify", color = NeonGreen) }
      },
      dismissButton = { TextButton(onClick = { roomTournament = null }) { Text("Cancel", color = TextSecondary) } },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminJoinHistoryScreen(
  adminViewModel: AdminViewModel,
  onBack: () -> Unit,
) {
  val history by adminViewModel.allJoinHistory.collectAsStateWithLifecycle()
  var query by remember { mutableStateOf("") }
  val filtered =
    remember(history, query) {
      val q = query.trim().lowercase()
      if (q.isEmpty()) history
      else history.filter {
        it.username.lowercase().contains(q) || it.freeFireUid.contains(q) || it.tournamentTitle.lowercase().contains(q)
      }
    }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Admin Match Join History", style = MaterialTheme.typography.titleLarge) },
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
        label = { Text("Filter by Match, Username, or FF UID") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonCyan) },
        colors = adminFieldColors(),
        modifier = Modifier.fillMaxWidth().padding(16.dp),
      )
      if (filtered.isEmpty()) {
        EmptyStateView(
          icon = Icons.Filled.History,
          title = "No join records",
          subtitle = "Confirmed tournament slot bookings appear here permanently.",
          modifier = Modifier.padding(16.dp),
        )
      } else {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(filtered, key = { it.id }) { j ->
            GlassCard {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("${j.tournamentTitle} (Slot #${j.slotNumber})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                  Text("Player: ${j.username} • FF UID: ${j.freeFireUid}", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                  Text("User ID: ${j.userId.take(12)} • Fee: ₹${j.entryFee.toInt()}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                  Text(j.joinedAt?.toDate()?.time?.let(::formatTimestamp) ?: "Just now", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                StatusPill(text = j.status, color = statusColor(j.status))
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDepositManagementScreen(
  adminViewModel: AdminViewModel,
  onBack: () -> Unit,
) {
  val deposits by adminViewModel.allDeposits.collectAsStateWithLifecycle()
  var confirmApprove by remember { mutableStateOf<DepositRequest?>(null) }
  var rejectTarget by remember { mutableStateOf<DepositRequest?>(null) }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Deposit UTR Management", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    if (deposits.isEmpty()) {
      EmptyStateView(
        icon = Icons.Filled.Payments,
        title = "No deposit requests",
        subtitle = "UTR submissions from players will appear here for verification.",
        modifier = Modifier.padding(padding).padding(16.dp),
      )
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(deposits, key = { it.id }) { dep ->
          GlassCard(borderColor = statusColor(dep.status).copy(alpha = 0.5f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column(modifier = Modifier.weight(1f)) {
                Text("${dep.username} • ₹${dep.amount.toInt()}", style = MaterialTheme.typography.titleMedium, color = CoinGold)
                Text("UTR: ${dep.utrNumber}", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                Text("To UPI: ${dep.adminUpiId}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
              }
              StatusPill(text = dep.status, color = statusColor(dep.status))
            }
            if (dep.status == "PENDING") {
              Spacer(Modifier.height(10.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NeonPrimaryButton(
                  text = "Approve & Credit",
                  onClick = { confirmApprove = dep },
                  modifier = Modifier.weight(1f),
                )
                NeonOutlinedButton(
                  text = "Reject",
                  onClick = { rejectTarget = dep },
                  borderColor = NeonRed,
                  contentColor = NeonRed,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
  }

  confirmApprove?.let { dep ->
    ConfirmFinancialDialog(
      title = "Verify Payment Received?",
      message = "Confirm you verified UTR '${dep.utrNumber}' for ₹${dep.amount.toInt()} in your bank/UPI app before crediting ${dep.username}'s wallet.",
      confirmLabel = "Approve & Credit",
      confirmColor = NeonGreen,
      onConfirm = {
        adminViewModel.approveDeposit(dep)
        confirmApprove = null
      },
      onDismiss = { confirmApprove = null },
    )
  }

  rejectTarget?.let { dep ->
    var reason by remember { mutableStateOf("UTR not found in bank statement") }
    AlertDialog(
      onDismissRequest = { rejectTarget = null },
      containerColor = DarkNavy,
      title = { Text("Reject Deposit", color = NeonRed) },
      text = {
        OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Rejection Reason") }, colors = adminFieldColors())
      },
      confirmButton = {
        TextButton(
          onClick = {
            adminViewModel.rejectDeposit(dep, reason)
            rejectTarget = null
          }
        ) { Text("Reject", color = NeonRed) }
      },
      dismissButton = { TextButton(onClick = { rejectTarget = null }) { Text("Cancel", color = TextSecondary) } },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWithdrawalManagementScreen(
  adminViewModel: AdminViewModel,
  onBack: () -> Unit,
) {
  val withdrawals by adminViewModel.allWithdrawals.collectAsStateWithLifecycle()
  var selectedWd by remember { mutableStateOf<WithdrawalRequest?>(null) }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Withdrawal Management", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    if (withdrawals.isEmpty()) {
      EmptyStateView(
        icon = Icons.Filled.Payments,
        title = "No withdrawal requests",
        subtitle = "Player payout requests will appear here.",
        modifier = Modifier.padding(padding).padding(16.dp),
      )
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(withdrawals, key = { it.id }) { wd ->
          GlassCard(borderColor = statusColor(wd.status).copy(alpha = 0.5f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column(modifier = Modifier.weight(1f)) {
                Text("${wd.username} • ₹${wd.amount.toInt()}", style = MaterialTheme.typography.titleMedium, color = CoinGold)
                Text("UPI: ${wd.upiId}", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
              }
              StatusPill(text = wd.status, color = statusColor(wd.status))
            }
            if (wd.status == "PENDING" || wd.status == "PROCESSING") {
              Spacer(Modifier.height(10.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (wd.status == "PENDING") {
                  NeonOutlinedButton(
                    text = "Processing",
                    onClick = { adminViewModel.updateWithdrawal(wd, "PROCESSING", "Payout queued") },
                    borderColor = WarningOrange,
                    contentColor = WarningOrange,
                    modifier = Modifier.weight(1f),
                  )
                }
                NeonPrimaryButton(
                  text = "Paid (Success)",
                  onClick = { selectedWd = wd },
                  modifier = Modifier.weight(1f),
                )
                NeonOutlinedButton(
                  text = "Reject",
                  onClick = { adminViewModel.updateWithdrawal(wd, "REJECTED", "Invalid UPI or policy check — refunded") },
                  borderColor = NeonRed,
                  contentColor = NeonRed,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
  }

  selectedWd?.let { wd ->
    ConfirmFinancialDialog(
      title = "Confirm Payout Sent",
      message = "Confirm you transferred ₹${wd.amount.toInt()} to ${wd.upiId}? Marking Successful finalizes the payout record.",
      confirmLabel = "Mark Successful",
      confirmColor = NeonGreen,
      onConfirm = {
        adminViewModel.updateWithdrawal(wd, "SUCCESSFUL", "Verified UPI payout completed")
        selectedWd = null
      },
      onDismiss = { selectedWd = null },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUpiSettingsScreen(
  config: AppConfig,
  adminViewModel: AdminViewModel,
  onBack: () -> Unit,
) {
  var upiId by remember(config) { mutableStateOf(config.adminUpiId) }
  var upiName by remember(config) { mutableStateOf(config.adminUpiName) }
  var bankDetails by remember(config) { mutableStateOf(config.bankDetails) }
  var minW by remember(config) { mutableStateOf(config.minWithdrawal.toInt().toString()) }
  var maxW by remember(config) { mutableStateOf(config.maxWithdrawal.toInt().toString()) }
  var supportPhone by remember(config) { mutableStateOf(config.supportPhone) }
  var channelUrl by remember(config) { mutableStateOf(config.whatsappChannelUrl) }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("UPI & Support Settings", style = MaterialTheme.typography.titleLarge) },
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
      modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GlassCard(borderColor = ElectricPurple.copy(alpha = 0.5f)) {
        Text("Payment & Support Configuration", style = MaterialTheme.typography.titleMedium, color = ElectricPurple)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("Administrator UPI ID") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = upiName, onValueChange = { upiName = it }, label = { Text("Payee Display Name") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = bankDetails, onValueChange = { bankDetails = it }, label = { Text("Optional Bank Details / QR Note") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = minW, onValueChange = { minW = it.filter(Char::isDigit) }, label = { Text("Min Withdraw") }, colors = adminFieldColors(), modifier = Modifier.weight(1f))
          OutlinedTextField(value = maxW, onValueChange = { maxW = it.filter(Char::isDigit) }, label = { Text("Max Withdraw") }, colors = adminFieldColors(), modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = supportPhone, onValueChange = { supportPhone = it }, label = { Text("Support Phone") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = channelUrl, onValueChange = { channelUrl = it }, label = { Text("WhatsApp Channel URL") }, colors = adminFieldColors(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        NeonPrimaryButton(
          text = "Save Settings",
          onClick = {
            adminViewModel.updateAppConfig(
              config.copy(
                adminUpiId = upiId,
                adminUpiName = upiName,
                bankDetails = bankDetails,
                minWithdrawal = (minW.toDoubleOrNull() ?: 20.0).coerceAtLeast(1.0),
                maxWithdrawal = (maxW.toDoubleOrNull() ?: 5000.0).coerceAtLeast(10.0),
                supportPhone = supportPhone,
                whatsappChannelUrl = channelUrl,
              )
            )
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "admin_save_upi_settings_button",
        )
      }
    }
  }
}

@Composable
private fun adminFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonCyan,
    unfocusedBorderColor = GlassBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = NeonCyan,
    unfocusedLabelColor = TextSecondary,
  )
