package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun CCCoinLogo(
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
  animated: Boolean = true,
) {
  val transition = rememberInfiniteTransition(label = "coin_glow")
  val pulse by
    transition.animateFloat(
      initialValue = 0.6f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1400, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse",
    )
  val alpha = if (animated) pulse else 0.9f

  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.matchParentSize()) {
      val w = this.size.width
      val h = this.size.height
      val cx = w / 2f
      val cy = h / 2f
      val r = minOf(w, h) * 0.45f

      // Outer neon halo
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(NeonCyan.copy(alpha = 0.35f * alpha), Color.Transparent),
            center = Offset(cx, cy),
            radius = r * 1.25f,
          ),
        radius = r * 1.25f,
        center = Offset(cx, cy),
      )

      // Hexagonal coin body
      val hex = Path()
      for (i in 0 until 6) {
        val angle = Math.toRadians((60 * i - 30).toDouble())
        val px = cx + (r * kotlin.math.cos(angle)).toFloat()
        val py = cy + (r * kotlin.math.sin(angle)).toFloat()
        if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
      }
      hex.close()

      drawPath(
        path = hex,
        brush =
          Brush.linearGradient(
            colors = listOf(DarkNavy, GlassNavy),
            start = Offset(0f, 0f),
            end = Offset(w, h),
          ),
      )
      drawPath(
        path = hex,
        brush = Brush.linearGradient(colors = listOf(NeonCyan, ElectricPurple)),
        style = Stroke(width = w * 0.06f),
      )

      // Inner metallic ring
      drawCircle(
        brush = Brush.linearGradient(colors = listOf(CoinGold, NeonCyan)),
        radius = r * 0.62f,
        center = Offset(cx, cy),
        style = Stroke(width = w * 0.045f, cap = StrokeCap.Round),
      )
    }
    Text(
      text = "CC",
      style = MaterialTheme.typography.labelLarge,
      color = CoinGold,
      fontWeight = FontWeight.ExtraBold,
    )
  }
}

@Composable
fun NeonCircularLoader(
  modifier: Modifier = Modifier,
  size: Dp = 48.dp,
  glowColor: Color = NeonCyan,
  strokeWidth: Dp = 4.dp,
) {
  val transition = rememberInfiniteTransition(label = "neon_loader")
  val rotation by transition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "rotation"
  )
  val pulse by transition.animateFloat(
    initialValue = 0.4f,
    targetValue = 0.9f,
    animationSpec = infiniteRepeatable(
      animation = tween(1000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse"
  )

  Box(modifier = modifier.size(size * 1.4f), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.matchParentSize()) {
      val w = this.size.width
      val h = this.size.height
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(glowColor.copy(alpha = pulse * 0.45f), Color.Transparent),
          center = Offset(w / 2f, h / 2f),
          radius = w * 0.65f
        ),
        radius = w * 0.65f,
        center = Offset(w / 2f, h / 2f)
      )
    }

    CircularProgressIndicator(
      modifier = Modifier
        .size(size)
        .rotate(rotation),
      color = glowColor,
      trackColor = GlassNavy,
      strokeWidth = strokeWidth,
      strokeCap = StrokeCap.Round
    )

    Box(
      modifier = Modifier
        .size(size * 0.35f)
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            colors = listOf(glowColor, ElectricPurple)
          )
        )
    )
  }
}

@Composable
fun NeonLoadingBox(
  modifier: Modifier = Modifier,
  message: String = "Connecting to Firebase...",
  glowColor: Color = NeonCyan,
) {
  Box(
    modifier = modifier.fillMaxSize().background(DeepBlack.copy(alpha = 0.88f)),
    contentAlignment = Alignment.Center
  ) {
    GlassCard(
      modifier = Modifier.widthIn(max = 280.dp),
      borderColor = glowColor.copy(alpha = 0.6f)
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        NeonCircularLoader(size = 52.dp, glowColor = glowColor)
        Spacer(Modifier.height(16.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
          fontWeight = FontWeight.Medium
        )
      }
    }
  }
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  borderColor: Color = GlassBorder,
  onClick: (() -> Unit)? = null,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  val cardModifier =
    modifier
      .clip(RoundedCornerShape(18.dp))
      .background(
        Brush.linearGradient(
          colors = listOf(GlassNavy.copy(alpha = 0.88f), DarkNavy.copy(alpha = 0.94f))
        )
      )
      .border(1.dp, borderColor, RoundedCornerShape(18.dp))
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .padding(contentPadding)

  Column(modifier = cardModifier, content = content)
}

@Composable
fun NeonPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  loading: Boolean = false,
  icon: ImageVector? = null,
  testTag: String? = null,
) {
  Button(
    onClick = onClick,
    enabled = enabled && !loading,
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    shape = RoundedCornerShape(14.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = NeonCyan,
        contentColor = DeepBlack,
        disabledContainerColor = GlassNavy,
        disabledContentColor = TextMuted,
      ),
  ) {
    if (loading) {
      CircularProgressIndicator(
        modifier = Modifier.size(20.dp),
        color = DeepBlack,
        strokeWidth = 2.dp,
      )
      Spacer(Modifier.width(8.dp))
    } else if (icon != null) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun NeonOutlinedButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  borderColor: Color = NeonCyan,
  contentColor: Color = NeonCyan,
  icon: ImageVector? = null,
  testTag: String? = null,
) {
  OutlinedButton(
    onClick = onClick,
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, borderColor.copy(alpha = 0.7f)),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
  ) {
    if (icon != null) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun StatusPill(
  text: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = color.copy(alpha = 0.16f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
  ) {
    Text(
      text = text.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = color,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun StatTile(
  label: String,
  value: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  GlassCard(
    modifier = modifier,
    borderColor = accentColor.copy(alpha = 0.35f),
    contentPadding = PaddingValues(12.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.size(34.dp)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(18.dp))
      }
      Spacer(Modifier.width(10.dp))
      Column {
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun AnimatedNotificationTicker(
  items: List<String>,
  modifier: Modifier = Modifier,
) {
  if (items.isEmpty()) return
  var index by remember(items) { mutableIntStateOf(0) }
  LaunchedEffect(items) {
    while (true) {
      delay(4000L)
      index = (index + 1) % items.size
    }
  }

  GlassCard(
    modifier = modifier.fillMaxWidth(),
    borderColor = ElectricPurple.copy(alpha = 0.45f),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        Icons.Filled.Campaign,
        contentDescription = "Live Ticker",
        tint = NeonCyan,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(8.dp))
      AnimatedContent(
        targetState = items[index],
        transitionSpec = {
          (slideInVertically { it } + fadeIn(tween(250))) togetherWith
            (slideOutVertically { -it } + fadeOut(tween(250)))
        },
        label = "ticker_text",
      ) { text ->
        Text(
          text = text,
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun MatchCountdownText(
  targetMillis: Long,
  prefix: String = "Starts in ",
  style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.labelMedium,
  color: Color = NeonCyan,
) {
  var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(targetMillis) {
    while (true) {
      now = System.currentTimeMillis()
      delay(1000L)
    }
  }
  val diff = targetMillis - now
  val display =
    if (diff <= 0L) {
      "Match Time Reached"
    } else {
      val totalSec = diff / 1000L
      val hrs = totalSec / 3600L
      val mins = (totalSec % 3600L) / 60L
      val secs = totalSec % 60L
      String.format(Locale.US, "%s%02dh %02dm %02ds", prefix, hrs, mins, secs)
    }
  Text(text = display, style = style, color = color)
}

@Composable
fun EmptyStateView(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  GlassCard(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(24.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier.size(56.dp)
            .clip(CircleShape)
            .background(NeonCyan.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(28.dp))
      }
      Spacer(Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
    }
  }
}

@Composable
fun ConfirmFinancialDialog(
  title: String,
  message: String,
  confirmLabel: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
  confirmColor: Color = NeonCyan,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = DarkNavy,
    titleContentColor = TextPrimary,
    textContentColor = TextSecondary,
    title = { Text(title, style = MaterialTheme.typography.titleLarge) },
    text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(containerColor = confirmColor, contentColor = DeepBlack),
      ) {
        Text(confirmLabel, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = TextSecondary)
      }
    },
  )
}

enum class MainNavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
  MATCHES("matches", "Matches", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
  WALLET("wallet", "Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
  REFERRAL("referral", "Referral", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard),
  PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person),
}

@Composable
fun CCCoinBottomNavBar(
  currentRoute: String?,
  onNavigate: (MainNavTab) -> Unit,
) {
  NavigationBar(
    containerColor = DarkNavy,
    contentColor = TextPrimary,
    tonalElevation = 8.dp,
  ) {
    MainNavTab.entries.forEach { tab ->
      val selected = currentRoute == tab.route
      NavigationBarItem(
        selected = selected,
        onClick = { onNavigate(tab) },
        modifier = Modifier.testTag("nav_${tab.route}"),
        icon = {
          Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
          )
        },
        label = {
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        colors =
          NavigationBarItemDefaults.colors(
            selectedIconColor = NeonCyan,
            selectedTextColor = NeonCyan,
            indicatorColor = NeonCyan.copy(alpha = 0.16f),
            unselectedIconColor = TextSecondary,
            unselectedTextColor = TextSecondary,
          ),
      )
    }
  }
}

@Composable
fun CCCoinNavRail(
  currentRoute: String?,
  onNavigate: (MainNavTab) -> Unit,
) {
  NavigationRail(
    containerColor = DarkNavy,
    contentColor = TextPrimary,
  ) {
    Spacer(Modifier.height(16.dp))
    CCCoinLogo(size = 40.dp)
    Spacer(Modifier.height(20.dp))
    MainNavTab.entries.forEach { tab ->
      val selected = currentRoute == tab.route
      NavigationRailItem(
        selected = selected,
        onClick = { onNavigate(tab) },
        modifier = Modifier.testTag("rail_${tab.route}"),
        icon = {
          Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
          )
        },
        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
        colors =
          NavigationRailItemDefaults.colors(
            selectedIconColor = NeonCyan,
            selectedTextColor = NeonCyan,
            indicatorColor = NeonCyan.copy(alpha = 0.16f),
            unselectedIconColor = TextSecondary,
            unselectedTextColor = TextSecondary,
          ),
      )
    }
  }
}

fun formatTimestamp(millis: Long): String =
  SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(millis))

fun statusColor(status: String): Color =
  when (status.uppercase()) {
    "OPEN", "APPROVED", "SUCCESSFUL", "CONFIRMED", "COMPLETED" -> NeonGreen
    "LIVE", "UPCOMING", "PROCESSING", "PENDING" -> WarningOrange
    "FULL", "REJECTED", "CANCELLED" -> NeonRed
    else -> NeonCyan
  }
