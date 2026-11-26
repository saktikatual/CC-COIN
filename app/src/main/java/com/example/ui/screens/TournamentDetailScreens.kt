package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SportsEsports
import com.example.ui.components.NeonCircularLoader
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.TournamentCategory
import com.example.data.model.UserProfile
import com.example.ui.components.ConfirmFinancialDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GlassCard
import com.example.ui.components.MatchCountdownText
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
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentDetailsScreen(
  tournamentId: String,
  profile: UserProfile,
  viewModel: MainViewModel,
  onBack: () -> Unit,
  onSelectSlot: (String) -> Unit,
  onOpenRoomDetails: (String) -> Unit,
) {
  val tournament by
    remember(tournamentId) { viewModel.observeTournament(tournamentId) }
      .collectAsStateWithLifecycle(initialValue = null)
  val slots by
    remember(tournamentId) { viewModel.observeTournamentSlots(tournamentId) }
      .collectAsStateWithLifecycle(initialValue = emptyList())

  val mySlot = slots.firstOrNull { it.userId == profile.userId }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Tournament Details", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    val t = tournament
    if (t == null) {
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        NeonCircularLoader(glowColor = NeonCyan)
      }
      return@Scaffold
    }

    val bannerRes =
      when (t.categoryEnum) {
        TournamentCategory.BATTLE_ROYALE -> R.drawable.img_banner_br
        TournamentCategory.CLASH_SQUAD -> R.drawable.img_banner_cs
        TournamentCategory.LONE_WOLF -> R.drawable.img_banner_lw
      }

    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(padding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(175.dp)
              .clip(RoundedCornerShape(20.dp))
              .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
        ) {
          Image(
            painter = painterResource(bannerRes),
            contentDescription = t.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(DeepBlack.copy(0.2f), DeepBlack.copy(0.92f))))
                .padding(16.dp),
          ) {
            Row(modifier = Modifier.align(Alignment.TopStart), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              StatusPill(text = "${t.categoryEnum.label} • ${t.mode}", color = NeonCyan)
              StatusPill(text = t.status, color = statusColor(t.status))
            }
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
              Text(t.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
              Text(
                "Map: ${t.mapName} • ${formatTimestamp(t.matchTimeMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
              Spacer(Modifier.height(4.dp))
              MatchCountdownText(targetMillis = t.matchTimeMillis)
            }
          }
        }
      }

      item {
        GlassCard(borderColor = CoinGold.copy(alpha = 0.4f)) {
          Text("PRIZE & ENTRY BREAKDOWN", style = MaterialTheme.typography.labelLarge, color = CoinGold)
          Spacer(Modifier.height(10.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DetailStat("Entry Fee", "₹${t.entryFee.toInt()}", NeonCyan)
            DetailStat("Total Prize", "₹${t.prizePool.toInt()}", CoinGold)
            DetailStat("Booyah Reward", "₹${t.winnerReward.toInt()}", NeonGreen)
          }
          Spacer(Modifier.height(10.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DetailStat(
              "Per Kill",
              if (t.categoryEnum == TournamentCategory.CLASH_SQUAD) "N/A (CS)" else "₹${t.perKillReward.toInt()}",
              ElectricPurple,
            )
            DetailStat("Slots", "${t.joinedCount}/${t.totalSlots}", TextPrimary)
            DetailStat("Remaining", t.remainingSlots.toString(), if (t.remainingSlots > 0) NeonGreen else NeonRed)
          }
        }
      }

      item {
        GlassCard {
          Text("MATCH RULES & VERIFICATION", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
          Spacer(Modifier.height(6.dp))
          Text(
            t.rulesSummary.ifBlank {
              "Join with your registered Free Fire UID (${profile.freeFireUid}). No hacks, panels, teaming, or room password sharing."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      item {
        if (mySlot != null) {
          GlassCard(borderColor = NeonGreen.copy(alpha = 0.6f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NeonGreen)
              Spacer(Modifier.width(8.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("Booked Slot #${mySlot.slotNumber}", style = MaterialTheme.typography.titleMedium, color = NeonGreen)
                Text(
                  "Registered: ${mySlot.username} (UID ${mySlot.freeFireUid})",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                )
              }
            }
            Spacer(Modifier.height(10.dp))
            NeonPrimaryButton(
              text = if (t.roomPublished) "View Room ID & Password" else "Room Credentials (Pending)",
              onClick = { onOpenRoomDetails(t.id) },
              icon = Icons.Filled.Key,
              modifier = Modifier.fillMaxWidth(),
              testTag = "open_room_details_button",
            )
          }
        } else {
          NeonPrimaryButton(
            text = if (t.remainingSlots > 0 && (t.status == "OPEN" || t.status == "UPCOMING")) "Select Slot & Join (₹${t.entryFee.toInt()})" else "Registration Closed",
            enabled = t.remainingSlots > 0 && (t.status == "OPEN" || t.status == "UPCOMING"),
            onClick = { onSelectSlot(t.id) },
            icon = Icons.Filled.SportsEsports,
            modifier = Modifier.fillMaxWidth(),
            testTag = "select_slot_button",
          )
        }
      }

      item {
        Text("LIVE REGISTERED ROSTER (${slots.size})", style = MaterialTheme.typography.labelLarge, color = ElectricPurple)
      }
      if (slots.isEmpty()) {
        item {
          EmptyStateView(
            icon = Icons.Filled.SportsEsports,
            title = "No slots booked yet",
            subtitle = "Be the first squad or player to lock in your slot!",
          )
        }
      } else {
        items(slots, key = { it.id }) { slot ->
          GlassCard(contentPadding = PaddingValues(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Slot #${slot.slotNumber} • ${slot.username}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text("UID ${slot.freeFireUid}", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DetailStat(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
  Column {
    Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotSelectionScreen(
  tournamentId: String,
  profile: UserProfile,
  viewModel: MainViewModel,
  onBack: () -> Unit,
  onJoinSuccess: (String) -> Unit,
) {
  val tournament by
    remember(tournamentId) { viewModel.observeTournament(tournamentId) }
      .collectAsStateWithLifecycle(initialValue = null)
  val slots by
    remember(tournamentId) { viewModel.observeTournamentSlots(tournamentId) }
      .collectAsStateWithLifecycle(initialValue = emptyList())
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

  var selectedSlot by remember { mutableStateOf<Int?>(null) }
  var showConfirm by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Select Match Slot", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    val t = tournament
    if (t == null) {
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        NeonCircularLoader(glowColor = NeonCyan)
      }
      return@Scaffold
    }

    val takenSlotNums = remember(slots) { slots.map { it.slotNumber.toInt() }.toSet() }
    val allSlots = remember(t.totalSlots) { (1..t.totalSlots.toInt()).toList() }
    val totalAvailableBalance = profile.walletBalance + profile.promoBalance

    Column(
      modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GlassCard(borderColor = NeonCyan.copy(alpha = 0.4f)) {
        Text(t.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text(
          "Booking as ${profile.username} • FF UID: ${profile.freeFireUid}",
          style = MaterialTheme.typography.bodySmall,
          color = NeonCyan,
        )
        Text(
          "Available Balance: ₹${totalAvailableBalance.toInt()} • Entry Fee: ₹${t.entryFee.toInt()}",
          style = MaterialTheme.typography.bodySmall,
          color = if (totalAvailableBalance >= t.entryFee) NeonGreen else NeonRed,
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("■ Available", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text("■ Selected", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
        Text("■ Taken", style = MaterialTheme.typography.labelSmall, color = NeonRed)
      }

      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 62.dp),
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(allSlots, key = { it }) { num ->
          val isTaken = num in takenSlotNums
          val isSelected = selectedSlot == num
          val bgColor =
            when {
              isTaken -> NeonRed.copy(alpha = 0.16f)
              isSelected -> NeonCyan.copy(alpha = 0.25f)
              else -> GlassNavy
            }
          val border =
            when {
              isTaken -> NeonRed.copy(alpha = 0.5f)
              isSelected -> NeonCyan
              else -> GlassBorder
            }
          Box(
            modifier =
              Modifier.aspectRatio(1.1f)
                .clip(RoundedCornerShape(12.dp))
                .background(bgColor)
                .border(1.5.dp, border, RoundedCornerShape(12.dp))
                .clickable(enabled = !isTaken && !isBusy) { selectedSlot = num }
                .testTag("slot_cell_$num"),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "#$num",
                style = MaterialTheme.typography.titleSmall,
                color = if (isTaken) TextMuted else if (isSelected) NeonCyan else TextPrimary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = if (isTaken) "FULL" else "OPEN",
                style = MaterialTheme.typography.labelSmall,
                color = if (isTaken) NeonRed else NeonGreen,
              )
            }
          }
        }
      }

      NeonPrimaryButton(
        text = if (selectedSlot != null) "Confirm Slot #$selectedSlot • ₹${t.entryFee.toInt()}" else "Tap an Open Slot",
        enabled = selectedSlot != null && totalAvailableBalance >= t.entryFee && !isBusy,
        loading = isBusy,
        onClick = { showConfirm = true },
        modifier = Modifier.fillMaxWidth(),
        testTag = "confirm_slot_join_button",
      )
    }

    if (showConfirm && selectedSlot != null) {
      ConfirmFinancialDialog(
        title = "Confirm Tournament Entry",
        message =
          "Join ${t.title} in Slot #$selectedSlot using Free Fire UID ${profile.freeFireUid}? ₹${t.entryFee.toInt()} will be deducted atomically.",
        confirmLabel = "Pay & Join",
        onConfirm = {
          showConfirm = false
          viewModel.joinTournament(tournamentId, selectedSlot!!) {
            onJoinSuccess(tournamentId)
          }
        },
        onDismiss = { showConfirm = false },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchRoomDetailsScreen(
  tournamentId: String,
  profile: UserProfile,
  viewModel: MainViewModel,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val tournament by
    remember(tournamentId) { viewModel.observeTournament(tournamentId) }
      .collectAsStateWithLifecycle(initialValue = null)
  val slots by
    remember(tournamentId) { viewModel.observeTournamentSlots(tournamentId) }
      .collectAsStateWithLifecycle(initialValue = emptyList())
  val roomCreds by
    remember(tournamentId) { viewModel.observeRoomCredentials(tournamentId) }
      .collectAsStateWithLifecycle(initialValue = null)

  val hasJoined = slots.any { it.userId == profile.userId }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Match Room Details", style = MaterialTheme.typography.titleLarge) },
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
      modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      tournament?.let { t ->
        GlassCard(borderColor = NeonCyan.copy(alpha = 0.4f)) {
          Text(t.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
          Text("${t.categoryEnum.label} • ${t.mode} • ${t.mapName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
          Spacer(Modifier.height(6.dp))
          MatchCountdownText(targetMillis = t.matchTimeMillis)
        }
      }

      if (!hasJoined) {
        EmptyStateView(
          icon = Icons.Filled.Lock,
          title = "Room Access Restricted",
          subtitle = "Only verified players who booked a slot in this tournament can view Room ID & Password.",
        )
      } else if (roomCreds == null) {
        EmptyStateView(
          icon = Icons.Filled.Key,
          title = "Room Credentials Pending",
          subtitle = "Admin will publish the Free Fire Custom Room ID & Password 10–15 minutes before match start.",
        )
      } else {
        val creds = roomCreds!!
        GlassCard(borderColor = NeonGreen.copy(alpha = 0.6f)) {
          Text("VERIFIED PLAYER ACCESS", style = MaterialTheme.typography.labelLarge, color = NeonGreen)
          Spacer(Modifier.height(10.dp))
          CredentialCopyRow("Room ID", creds.roomId, context, viewModel)
          Spacer(Modifier.height(10.dp))
          CredentialCopyRow("Room Password", creds.roomPassword, context, viewModel)
          if (creds.notes.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text("Admin Instructions", style = MaterialTheme.typography.labelMedium, color = CoinGold)
            Text(creds.notes, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
          }
        }
      }
    }
  }
}

@Composable
private fun CredentialCopyRow(
  label: String,
  value: String,
  context: Context,
  viewModel: MainViewModel,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(GlassNavy)
        .padding(12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column {
      Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
      Text(value, style = MaterialTheme.typography.titleLarge, color = NeonCyan)
    }
    NeonOutlinedButton(
      text = "Copy",
      onClick = {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText(label, value))
        viewModel.showFeedback("$label copied!")
      },
      icon = Icons.Filled.ContentCopy,
    )
  }
}
