package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import com.example.ui.components.NeonCircularLoader
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Announcement
import com.example.data.model.JoinHistory
import com.example.data.model.Tournament
import com.example.data.model.TournamentCategory
import com.example.data.model.UiState
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
import com.example.ui.components.AnimatedNotificationTicker
import com.example.ui.components.CCCoinLogo
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GlassCard
import com.example.ui.components.MatchCountdownText
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StatTile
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningOrange

@Composable
fun HomeDashboardScreen(
  profile: UserProfile,
  tournamentsState: UiState<List<Tournament>>,
  joinHistory: List<JoinHistory>,
  announcements: List<Announcement>,
  notifications: List<UserNotification>,
  autoTickerEnabled: Boolean,
  onHeaderSecretAdminTrigger: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenProfile: () -> Unit,
  onOpenWallet: () -> Unit,
  onOpenAddCoins: () -> Unit,
  onOpenCategory: (TournamentCategory) -> Unit,
  onOpenTournament: (String) -> Unit,
  onOpenRules: () -> Unit,
  onOpenSupport: () -> Unit,
) {
  var logoTaps by remember { mutableIntStateOf(0) }
  var lastTapTime by remember { mutableStateOf(0L) }
  val unreadCount = notifications.count { !it.readFlag }

  val tickerItems =
    remember(announcements, tournamentsState) {
      val items = mutableListOf<String>()
      announcements.filter { it.active }.forEach { items.add("${it.title}: ${it.message}") }
      val tourns = (tournamentsState as? UiState.Success)?.data.orEmpty()
      tourns.take(3).forEach {
        items.add("${it.title} (${it.mode}) • ₹${it.entryFee.toInt()} Entry • ${it.remainingSlots} slots left")
      }
      if (items.isEmpty()) {
        items.add("Welcome ${profile.username}! Watch this ticker for live match & room alerts.")
      }
      items
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(DeepBlack),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header with 5-tap hidden admin trigger
    item {
      Row(
        modifier = Modifier.fillMaxWidth().widthIn(max = 800.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.clip(RoundedCornerShape(12.dp))
              .clickable {
                val now = System.currentTimeMillis()
                if (now - lastTapTime > 3000L) logoTaps = 0
                lastTapTime = now
                logoTaps++
                if (logoTaps >= 5) {
                  logoTaps = 0
                  onHeaderSecretAdminTrigger()
                }
              }
              .padding(4.dp)
              .testTag("home_brand_header"),
        ) {
          CCCoinLogo(size = 42.dp)
          Spacer(Modifier.width(10.dp))
          Column {
            Text("CC COIN EARNING", style = MaterialTheme.typography.titleLarge, color = NeonCyan)
            Text(
              "UID: ${profile.freeFireUid}",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onOpenNotifications,
            modifier = Modifier.testTag("home_notifications_button"),
          ) {
            BadgedBox(
              badge = {
                if (unreadCount > 0) {
                  Badge(containerColor = NeonRed, contentColor = TextPrimary) {
                    Text(unreadCount.coerceAtMost(99).toString())
                  }
                }
              }
            ) {
              Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = TextPrimary)
            }
          }
          Spacer(Modifier.width(4.dp))
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .border(1.5.dp, NeonCyan, CircleShape)
                .background(GlassNavy)
                .clickable(onClick = onOpenProfile)
                .testTag("home_profile_avatar"),
            contentAlignment = Alignment.Center,
          ) {
            if (!profile.avatarUri.isNullOrBlank()) {
              AsyncImage(
                model = profile.avatarUri,
                contentDescription = "Profile Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              Icon(Icons.Filled.Person, contentDescription = "Profile", tint = NeonCyan)
            }
          }
        }
      }
    }

    if (autoTickerEnabled) {
      item { AnimatedNotificationTicker(items = tickerItems) }
    }

    // Hero Wallet Card
    item {
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = NeonCyan.copy(alpha = 0.55f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text("TOTAL WALLET BALANCE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            Text(
              text = "₹${String.format("%.2f", profile.walletBalance + profile.promoBalance)}",
              style = MaterialTheme.typography.displaySmall,
              color = CoinGold,
            )
            Text(
              text = "Main ₹${profile.walletBalance.toInt()}  •  Promo ₹${profile.promoBalance.toInt()}",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
          Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NeonPrimaryButton(
              text = "Add Coins",
              onClick = onOpenAddCoins,
              icon = Icons.Filled.Add,
              testTag = "home_add_coins_button",
            )
            TextButton(onClick = onOpenWallet) {
              Text("Open Wallet →", color = NeonCyan)
            }
          }
        }
      }
    }

    // 4-Stat Grid
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StatTile(
            label = "Matches Played",
            value = profile.matchesPlayed.toString(),
            icon = Icons.Filled.SportsEsports,
            accentColor = NeonCyan,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            label = "Total Wins",
            value = profile.wins.toString(),
            icon = Icons.Filled.EmojiEvents,
            accentColor = CoinGold,
            modifier = Modifier.weight(1f),
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StatTile(
            label = "Total Kills",
            value = profile.kills.toString(),
            icon = Icons.Filled.Whatshot,
            accentColor = NeonRed,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            label = "Referral Earnings",
            value = "₹${profile.referralEarnings.toInt()}",
            icon = Icons.Filled.CardGiftcard,
            accentColor = ElectricPurple,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // Category Quick Launchers
    item {
      Text("TOURNAMENT MODES", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
      Spacer(Modifier.height(8.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CategoryTile(
          title = "Battle Royale",
          subtitle = "Solo, Duo, Squad, 50 BR",
          bannerRes = R.drawable.img_banner_br,
          onClick = { onOpenCategory(TournamentCategory.BATTLE_ROYALE) },
          modifier = Modifier.weight(1f),
          testTag = "home_cat_br",
        )
        CategoryTile(
          title = "Clash Squad",
          subtitle = "1v1, 2v2, 3v2, 4v4",
          bannerRes = R.drawable.img_banner_cs,
          onClick = { onOpenCategory(TournamentCategory.CLASH_SQUAD) },
          modifier = Modifier.weight(1f),
          testTag = "home_cat_cs",
        )
        CategoryTile(
          title = "Lone Wolf",
          subtitle = "1v1 ₹10 • 100 Slots",
          bannerRes = R.drawable.img_banner_lw,
          onClick = { onOpenCategory(TournamentCategory.LONE_WOLF) },
          modifier = Modifier.weight(1f),
          testTag = "home_cat_lw",
        )
      }
    }

    // Quick Utilities (Rules & Support)
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(
          modifier = Modifier.weight(1f).testTag("home_rules_card"),
          onClick = onOpenRules,
          borderColor = ElectricPurple.copy(alpha = 0.45f),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Gavel, contentDescription = "Rules", tint = ElectricPurple)
            Spacer(Modifier.width(8.dp))
            Column {
              Text("Rules & Guide", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text("Match start steps", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
          }
        }
        GlassCard(
          modifier = Modifier.weight(1f).testTag("home_support_card"),
          onClick = onOpenSupport,
          borderColor = NeonGreen.copy(alpha = 0.45f),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.SupportAgent, contentDescription = "Support", tint = NeonGreen)
            Spacer(Modifier.width(8.dp))
            Column {
              Text("Support Center", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text("WhatsApp & Help", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
          }
        }
      }
    }

    // Active & Upcoming Tournaments
    item {
      Text("ACTIVE & UPCOMING MATCHES", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
    }

    when (tournamentsState) {
      is UiState.Loading -> {
        item {
          Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            NeonCircularLoader(glowColor = NeonCyan)
          }
        }
      }
      is UiState.Error -> {
        item {
          EmptyStateView(
            icon = Icons.Filled.EmojiEvents,
            title = "Unable to load matches",
            subtitle = tournamentsState.message,
          )
        }
      }
      is UiState.Success -> {
        val activeList =
          tournamentsState.data.filter { it.status in listOf("OPEN", "UPCOMING", "LIVE") }
        if (activeList.isEmpty()) {
          item {
            EmptyStateView(
              icon = Icons.Filled.EmojiEvents,
              title = "No live matches scheduled yet",
              subtitle = "New Free Fire brackets published by the admin will appear here automatically.",
            )
          }
        } else {
          items(activeList.take(5), key = { it.id }) { tournament ->
            TournamentCard(tournament = tournament, onClick = { onOpenTournament(tournament.id) })
          }
        }
      }
    }

    // Recent Match History
    item {
      Text("RECENT MATCH HISTORY", style = MaterialTheme.typography.labelLarge, color = ElectricPurple)
    }
    if (joinHistory.isEmpty()) {
      item {
        EmptyStateView(
          icon = Icons.Filled.MilitaryTech,
          title = "No matches joined yet",
          subtitle = "Book a slot in Battle Royale, Clash Squad, or Lone Wolf to start tracking history.",
        )
      }
    } else {
      items(joinHistory.take(4), key = { it.id }) { join ->
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          onClick = { onOpenTournament(join.tournamentId) },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(join.tournamentTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
              Text(
                "Slot #${join.slotNumber} • UID ${join.freeFireUid} • Entry ₹${join.entryFee.toInt()}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
            StatusPill(text = join.status, color = statusColor(join.status))
          }
        }
      }
    }

    // Latest Announcements
    item {
      Text("LATEST ANNOUNCEMENTS", style = MaterialTheme.typography.labelLarge, color = CoinGold)
    }
    if (announcements.isEmpty()) {
      item {
        EmptyStateView(
          icon = Icons.Filled.Campaign,
          title = "No announcements yet",
          subtitle = "Platform updates and prize announcements appear here in real time.",
        )
      }
    } else {
      items(announcements.filter { it.active }.take(3), key = { it.id }) { ann ->
        GlassCard(borderColor = CoinGold.copy(alpha = 0.45f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(ann.title, style = MaterialTheme.typography.titleSmall, color = CoinGold)
            StatusPill(text = ann.priority, color = CoinGold)
          }
          Spacer(Modifier.height(4.dp))
          Text(ann.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
      }
    }
  }
}

@Composable
private fun CategoryTile(
  title: String,
  subtitle: String,
  bannerRes: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  Box(
    modifier =
      modifier
        .height(106.dp)
        .clip(RoundedCornerShape(16.dp))
        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag)
  ) {
    Image(
      painter = painterResource(bannerRes),
      contentDescription = title,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(listOf(DeepBlack.copy(alpha = 0.25f), DeepBlack.copy(alpha = 0.92f)))
          )
          .padding(10.dp),
      contentAlignment = Alignment.BottomStart,
    ) {
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = NeonCyan,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun MatchesHubScreen(
  initialCategory: TournamentCategory,
  tournamentsState: UiState<List<Tournament>>,
  onOpenTournament: (String) -> Unit,
) {
  val categories = TournamentCategory.entries
  var selectedTab by remember(initialCategory) { mutableIntStateOf(categories.indexOf(initialCategory)) }
  var selectedModeFilter by remember(selectedTab) { mutableStateOf("All") }

  val modeOptions =
    when (categories[selectedTab]) {
      TournamentCategory.BATTLE_ROYALE -> listOf("All", "Solo", "Duo", "Squad", "1v1", "50 BR")
      TournamentCategory.CLASH_SQUAD -> listOf("All", "1v1", "2v2", "3v2", "4v4")
      TournamentCategory.LONE_WOLF -> listOf("All", "1v1")
    }

  Column(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = DarkNavy,
      contentColor = NeonCyan,
      indicator = { positions ->
        TabRowDefaults.SecondaryIndicator(
          modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
          color = NeonCyan,
        )
      },
    ) {
      categories.forEachIndexed { idx, cat ->
        Tab(
          selected = selectedTab == idx,
          onClick = { selectedTab = idx },
          modifier = Modifier.testTag("matches_tab_${cat.name.lowercase()}"),
          text = {
            Text(
              cat.label,
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
        )
      }
    }

    // Mode filter chips (Note: Battle Royale strictly excludes Solo vs Squad)
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      modeOptions.forEach { mode ->
        FilterChip(
          selected = selectedModeFilter == mode,
          onClick = { selectedModeFilter = mode },
          label = { Text(mode) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
              selectedLabelColor = NeonCyan,
              labelColor = TextSecondary,
            ),
        )
      }
    }

    when (tournamentsState) {
      is UiState.Loading -> {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          NeonCircularLoader(glowColor = NeonCyan)
        }
      }
      is UiState.Error -> {
        Box(Modifier.fillMaxSize().padding(16.dp)) {
          EmptyStateView(
            icon = Icons.Filled.EmojiEvents,
            title = "Could not load tournaments",
            subtitle = tournamentsState.message,
          )
        }
      }
      is UiState.Success -> {
        val currentCat = categories[selectedTab]
        val filtered =
          tournamentsState.data.filter { t ->
            t.categoryEnum == currentCat &&
              (selectedModeFilter == "All" || t.mode.equals(selectedModeFilter, ignoreCase = true)) &&
              !(currentCat == TournamentCategory.BATTLE_ROYALE &&
                t.mode.equals("Solo vs Squad", ignoreCase = true))
          }

        if (filtered.isEmpty()) {
          Box(Modifier.fillMaxSize().padding(16.dp)) {
            EmptyStateView(
              icon = Icons.Filled.SportsEsports,
              title = "No ${currentCat.label} matches found",
              subtitle = "Check another mode filter or wait for admin to publish the next bracket.",
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(filtered, key = { it.id }) { tournament ->
              TournamentCard(tournament = tournament, onClick = { onOpenTournament(tournament.id) })
            }
          }
        }
      }
    }
  }
}

@Composable
fun TournamentCard(
  tournament: Tournament,
  onClick: () -> Unit,
) {
  val bannerRes =
    when (tournament.categoryEnum) {
      TournamentCategory.BATTLE_ROYALE -> R.drawable.img_banner_br
      TournamentCategory.CLASH_SQUAD -> R.drawable.img_banner_cs
      TournamentCategory.LONE_WOLF -> R.drawable.img_banner_lw
    }
  val progress =
    if (tournament.totalSlots > 0) {
      (tournament.joinedCount.toFloat() / tournament.totalSlots.toFloat()).coerceIn(0f, 1f)
    } else 0f

  GlassCard(
    modifier = Modifier.fillMaxWidth().testTag("tournament_card_${tournament.id}"),
    onClick = onClick,
    borderColor = NeonCyan.copy(alpha = 0.45f),
    contentPadding = PaddingValues(0.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(110.dp)) {
      Image(
        painter = painterResource(bannerRes),
        contentDescription = tournament.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(listOf(DeepBlack.copy(alpha = 0.2f), DeepBlack.copy(alpha = 0.88f)))
            )
            .padding(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().align(Alignment.TopStart),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          StatusPill(text = "${tournament.categoryEnum.label} • ${tournament.mode}", color = NeonCyan)
          StatusPill(text = tournament.status, color = statusColor(tournament.status))
        }
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
          Text(
            text = tournament.title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Map: ${tournament.mapName} • ${formatTimestamp(tournament.matchTimeMillis)}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      }
    }

    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        MetricColumn("Entry Fee", "₹${tournament.entryFee.toInt()}", NeonCyan)
        MetricColumn("Prize Pool", "₹${tournament.prizePool.toInt()}", CoinGold)
        MetricColumn("Booyah Win", "₹${tournament.winnerReward.toInt()}", NeonGreen)
        if (tournament.categoryEnum != TournamentCategory.CLASH_SQUAD) {
          MetricColumn("Per Kill", "₹${tournament.perKillReward.toInt()}", WarningOrange)
        } else {
          MetricColumn("Per Kill", "No Kill Bonus", TextSecondary)
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Group, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(
              text = "${tournament.joinedCount}/${tournament.totalSlots} Joined (${tournament.remainingSlots} left)",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
          MatchCountdownText(targetMillis = tournament.matchTimeMillis, prefix = "")
        }
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
          color = if (tournament.remainingSlots == 0) NeonRed else NeonCyan,
          trackColor = GlassNavy,
        )
      }

      NeonPrimaryButton(
        text = if (tournament.remainingSlots == 0 || tournament.status == "FULL") "Tournament Full — View" else "Join Tournament • ₹${tournament.entryFee.toInt()}",
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun MetricColumn(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
  Column {
    Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    Text(value, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
  }
}
