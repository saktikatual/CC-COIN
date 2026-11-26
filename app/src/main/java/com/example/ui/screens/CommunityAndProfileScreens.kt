package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AppConfig
import com.example.data.model.ReferralRecord
import com.example.data.model.UserNotification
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
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningOrange

@Composable
fun ReferralDashboardScreen(
  profile: UserProfile,
  referrals: List<ReferralRecord>,
  onCopySuccess: (String) -> Unit,
) {
  val context = LocalContext.current

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(DeepBlack),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Text("REFERRAL REWARDS", style = MaterialTheme.typography.headlineMedium, color = ElectricPurple)
      Text(
        "Invite squadmates & earn ₹5 promotional coins per verified player.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
    }

    item {
      GlassCard(borderColor = ElectricPurple.copy(alpha = 0.6f)) {
        Text("YOUR UNIQUE REFERRAL CODE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = profile.referralCode,
            style = MaterialTheme.typography.displaySmall,
            color = CoinGold,
          )
          NeonOutlinedButton(
            text = "Copy",
            icon = Icons.Filled.ContentCopy,
            onClick = {
              val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
              cb.setPrimaryClip(ClipData.newPlainText("Referral Code", profile.referralCode))
              onCopySuccess("Referral code ${profile.referralCode} copied!")
            },
            testTag = "copy_referral_code_button",
          )
        }
        Spacer(Modifier.height(12.dp))
        NeonPrimaryButton(
          text = "Share Invite Link",
          icon = Icons.Filled.Share,
          onClick = {
            val shareText =
              "Join CC Coin Earning Free Fire Tournaments! Use my referral code ${profile.referralCode} during registration so we dominate the arena together."
            val intent =
              Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
              }
            context.startActivity(Intent.createChooser(intent, "Share Referral Code"))
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "share_referral_button",
        )
      }
    }

    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatTile(
          label = "Successful Invites",
          value = profile.referralCount.toString(),
          icon = Icons.Filled.CardGiftcard,
          accentColor = NeonCyan,
          modifier = Modifier.weight(1f),
        )
        StatTile(
          label = "Referral Rewards",
          value = "₹${profile.referralEarnings.toInt()}",
          icon = Icons.Filled.EmojiEvents,
          accentColor = CoinGold,
          modifier = Modifier.weight(1f),
        )
      }
    }

    item {
      Text("REFERRAL HISTORY (${referrals.size})", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
    }

    if (referrals.isEmpty()) {
      item {
        EmptyStateView(
          icon = Icons.Filled.CardGiftcard,
          title = "No referrals yet",
          subtitle = "Share your code ${profile.referralCode} with friends to earn ₹5 promo coins per signup.",
        )
      }
    } else {
      items(referrals, key = { it.id }) { ref ->
        GlassCard(contentPadding = PaddingValues(12.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
              Text(ref.refereeUsername, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text(
                ref.createdAt?.toDate()?.time?.let(::formatTimestamp) ?: "Verified",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text("+₹${ref.rewardAmount.toInt()} Promo", style = MaterialTheme.typography.titleSmall, color = NeonGreen)
              StatusPill(text = ref.status, color = NeonGreen)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
  notifications: List<UserNotification>,
  onBack: () -> Unit,
  onMarkRead: (String) -> Unit,
) {
  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Notifications", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkNavy, titleContentColor = TextPrimary),
      )
    },
  ) { padding ->
    if (notifications.isEmpty()) {
      Box(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
        EmptyStateView(
          icon = Icons.Filled.Notifications,
          title = "All caught up",
          subtitle = "Room IDs, match confirmations, deposit approvals, and referral bonuses appear here.",
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(notifications, key = { it.id }) { n ->
          GlassCard(
            onClick = { if (!n.readFlag) onMarkRead(n.id) },
            borderColor = if (n.readFlag) GlassBorder else NeonCyan.copy(alpha = 0.7f),
          ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(n.title, style = MaterialTheme.typography.titleSmall, color = if (n.readFlag) TextPrimary else NeonCyan)
              StatusPill(text = n.category, color = if (n.category == "BAN") NeonRed else ElectricPurple)
            }
            Spacer(Modifier.height(4.dp))
            Text(n.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            Text(
              text = n.createdAt?.toDate()?.time?.let(::formatTimestamp) ?: "Just now",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
        }
      }
    }
  }
}

@Composable
fun UserProfileScreen(
  profile: UserProfile,
  autoTickerEnabled: Boolean,
  onToggleTicker: (Boolean) -> Unit,
  onUpdateProfile: (username: String, phone: String, upiId: String, avatarUri: String?) -> Unit,
  onOpenTransactions: () -> Unit,
  onOpenRules: () -> Unit,
  onOpenSupport: () -> Unit,
  onSignOut: () -> Unit,
) {
  var showEditDialog by remember { mutableStateOf(false) }
  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onUpdateProfile(profile.username, profile.phone, profile.upiId, uri.toString())
      }
    }

  Column(
    modifier = Modifier.fillMaxSize().background(DeepBlack).verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    GlassCard(borderColor = NeonCyan.copy(alpha = 0.5f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.size(68.dp)
              .clip(CircleShape)
              .border(2.dp, NeonCyan, CircleShape)
              .background(GlassNavy)
              .clickable {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              }
              .testTag("profile_avatar_picker"),
          contentAlignment = Alignment.Center,
        ) {
          if (!profile.avatarUri.isNullOrBlank()) {
            AsyncImage(
              model = profile.avatarUri,
              contentDescription = "Profile Photo",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            Icon(Icons.Filled.Person, contentDescription = "Change Photo", tint = NeonCyan, modifier = Modifier.size(34.dp))
          }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(profile.username, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
          Text(profile.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
          Text("FF UID: ${profile.freeFireUid}", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
        }
        IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("profile_edit_button")) {
          Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = NeonCyan)
        }
      }
    }

    GlassCard {
      ProfileInfoRow("User ID", profile.userId.take(16))
      ProfileInfoRow("Phone", profile.phone)
      ProfileInfoRow("UPI ID", profile.upiId)
      ProfileInfoRow("Referral Code", profile.referralCode)
      ProfileInfoRow("Joined", profile.createdAt?.toDate()?.time?.let(::formatTimestamp) ?: "Active")
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      StatTile("Matches", profile.matchesPlayed.toString(), Icons.Filled.EmojiEvents, NeonCyan, Modifier.weight(1f))
      StatTile("Wins / Kills", "${profile.wins} / ${profile.kills}", Icons.Filled.Shield, CoinGold, Modifier.weight(1f))
    }

    GlassCard {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Live Activity Ticker", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
          Text("Show real-time tournament & announcement updates", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(
          checked = autoTickerEnabled,
          onCheckedChange = onToggleTicker,
          colors = SwitchDefaults.colors(checkedThumbColor = DeepBlack, checkedTrackColor = NeonCyan),
        )
      }
    }

    NeonOutlinedButton(
      text = "Transaction History",
      onClick = onOpenTransactions,
      icon = Icons.AutoMirrored.Filled.ReceiptLong,
      modifier = Modifier.fillMaxWidth(),
      testTag = "profile_tx_button",
    )
    NeonOutlinedButton(
      text = "Rules & Match Start Guide",
      onClick = onOpenRules,
      icon = Icons.Filled.Gavel,
      borderColor = ElectricPurple,
      contentColor = TextPrimary,
      modifier = Modifier.fillMaxWidth(),
      testTag = "profile_rules_button",
    )
    NeonOutlinedButton(
      text = "Support Center",
      onClick = onOpenSupport,
      icon = Icons.Filled.SupportAgent,
      borderColor = NeonGreen,
      contentColor = NeonGreen,
      modifier = Modifier.fillMaxWidth(),
      testTag = "profile_support_button",
    )
    NeonOutlinedButton(
      text = "Logout",
      onClick = onSignOut,
      icon = Icons.AutoMirrored.Filled.Logout,
      borderColor = NeonRed,
      contentColor = NeonRed,
      modifier = Modifier.fillMaxWidth(),
      testTag = "profile_logout_button",
    )
  }

  if (showEditDialog) {
    var editName by remember { mutableStateOf(profile.username) }
    var editPhone by remember { mutableStateOf(profile.phone) }
    var editUpi by remember { mutableStateOf(profile.upiId) }
    AlertDialog(
      onDismissRequest = { showEditDialog = false },
      containerColor = DarkNavy,
      title = { Text("Account Settings", color = TextPrimary) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = editName,
            onValueChange = { editName = it },
            label = { Text("Username") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
          )
          OutlinedTextField(
            value = editPhone,
            onValueChange = { editPhone = it },
            label = { Text("Phone") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
          )
          OutlinedTextField(
            value = editUpi,
            onValueChange = { editUpi = it },
            label = { Text("UPI ID") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedBorderColor = NeonCyan, unfocusedBorderColor = GlassBorder),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onUpdateProfile(editName, editPhone, editUpi, null)
            showEditDialog = false
          }
        ) { Text("Save", color = NeonCyan) }
      },
      dismissButton = {
        TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = TextSecondary) }
      },
    )
  }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    Text(value, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesAndGuideScreen(onBack: () -> Unit) {
  val rules =
    listOf(
      "No hacks, scripts, auto-aim, or third-party cheating tools.",
      "No injector panels, GFX hacks, or unfair game file modifications.",
      "No teaming with rival players or squads inside Solo/Duo/Squad lobbies.",
      "No exploiting map glitches or bug spots.",
      "Join the custom room at least 10 minutes before the announced match time.",
      "Play strictly with your registered Free Fire UID — unregistered UIDs will be kicked.",
      "Follow the exact tournament mode (BR / Clash Squad / Lone Wolf).",
      "Never share Room ID or Room Password outside your booked slot.",
      "Follow all administrator instructions inside the lobby.",
      "Match result disputes must be submitted to Support with clear screenshots.",
    )
  val steps =
    listOf(
      "1. Add Coins to your CC Coin wallet using dynamic UPI QR and UTR verification.",
      "2. Pick Battle Royale, Clash Squad, or Lone Wolf and select an open slot.",
      "3. Check Tournament Details 10–15 mins before match time to unlock Room ID & Password.",
      "4. Open Free Fire > Custom Room > Enter ID & Password > Take your assigned slot.",
      "5. Winnings & per-kill rewards are audited by admin and credited to your wallet.",
    )

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Rules & Match Start Guide", style = MaterialTheme.typography.titleLarge) },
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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      GlassCard(borderColor = NeonRed.copy(alpha = 0.45f)) {
        Text("FAIR PLAY & ANTI-CHEAT RULES", style = MaterialTheme.typography.labelLarge, color = NeonRed)
        Spacer(Modifier.height(8.dp))
        rules.forEachIndexed { idx, rule ->
          Text(
            "${idx + 1}. $rule",
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.padding(vertical = 3.dp),
          )
        }
      }

      GlassCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
        Text("MATCH START GUIDE", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
        Spacer(Modifier.height(8.dp))
        steps.forEach { step ->
          Text(
            step,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(vertical = 4.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportCenterScreen(
  profile: UserProfile,
  config: AppConfig,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  fun openSupportTopic(topic: String) {
    val msg = Uri.encode("Hello CC Coin Support, User: ${profile.username} (UID: ${profile.freeFireUid}). Issue: $topic")
    val url = "https://wa.me/91${config.supportPhone}?text=$msg"
    try {
      context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {
    }
  }

  Scaffold(
    containerColor = DeepBlack,
    topBar = {
      TopAppBar(
        title = { Text("Support Center", style = MaterialTheme.typography.titleLarge) },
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
      GlassCard(borderColor = NeonGreen.copy(alpha = 0.55f)) {
        Text("OFFICIAL SUPPORT HELPLINE", style = MaterialTheme.typography.labelLarge, color = NeonGreen)
        Spacer(Modifier.height(4.dp))
        Text(config.supportPhone, style = MaterialTheme.typography.displaySmall, color = TextPrimary)
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          NeonPrimaryButton(
            text = "WhatsApp Support",
            onClick = { openSupportTopic("General Support") },
            icon = Icons.Filled.Chat,
            modifier = Modifier.weight(1f),
            testTag = "support_whatsapp_button",
          )
          NeonOutlinedButton(
            text = "Call Helpline",
            onClick = {
              try {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${config.supportPhone}")))
              } catch (_: Exception) {
              }
            },
            icon = Icons.Filled.Call,
            modifier = Modifier.weight(1f),
            testTag = "support_call_button",
          )
        }
        Spacer(Modifier.height(10.dp))
        NeonOutlinedButton(
          text = "Join Official WhatsApp Channel",
          onClick = {
            try {
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(config.whatsappChannelUrl)))
            } catch (_: Exception) {
            }
          },
          borderColor = ElectricPurple,
          contentColor = TextPrimary,
          modifier = Modifier.fillMaxWidth(),
          testTag = "support_channel_button",
        )
      }

      Text("CHOOSE AN ISSUE CATEGORY", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
      listOf(
        "Payment / UTR Problem" to WarningOrange,
        "Room ID / Password Problem" to NeonCyan,
        "Tournament Match Dispute" to ElectricPurple,
        "Account / UID Ban Appeal" to NeonRed,
        "Withdrawal Status Problem" to NeonGreen,
      ).forEach { (topic, color) ->
        GlassCard(
          onClick = { openSupportTopic(topic) },
          borderColor = color.copy(alpha = 0.45f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(topic, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Icon(
              if (topic.contains("Ban")) Icons.Filled.Block else Icons.Filled.SupportAgent,
              contentDescription = topic,
              tint = color,
            )
          }
        }
      }
    }
  }
}
