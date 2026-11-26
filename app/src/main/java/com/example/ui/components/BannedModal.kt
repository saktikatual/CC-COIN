package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BannedFullScreenModal(
  reason: String,
  freeFireUid: String,
  supportPhone: String,
  onAppealSupport: () -> Unit,
  onSignOut: () -> Unit,
) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(listOf(DeepBlack, DarkNavy, DeepBlack))
        )
        .safeDrawingPadding()
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    GlassCard(
      modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
      borderColor = NeonRed.copy(alpha = 0.7f),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(72.dp)
              .clip(CircleShape)
              .background(NeonRed.copy(alpha = 0.18f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.Filled.Block,
            contentDescription = "Account Banned",
            tint = NeonRed,
            modifier = Modifier.size(40.dp),
          )
        }
        Text(
          text = "ACCOUNT / UID BANNED",
          style = MaterialTheme.typography.headlineMedium,
          color = NeonRed,
          textAlign = TextAlign.Center,
        )
        Text(
          text =
            "Access to tournaments, deposits, withdrawals, and match rooms has been restricted for Free Fire UID $freeFireUid.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          borderColor = NeonRed.copy(alpha = 0.4f),
        ) {
          Text(
            text = "Ban Reason",
            style = MaterialTheme.typography.labelMedium,
            color = NeonRed,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = reason.ifBlank { "Fair play or policy violation detected by administrator." },
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
          )
        }
        Text(
          text = "Support Helpline: $supportPhone",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
        )
        NeonPrimaryButton(
          text = "Submit Ban Appeal via Support",
          onClick = onAppealSupport,
          icon = Icons.Filled.SupportAgent,
          modifier = Modifier.fillMaxWidth(),
          testTag = "banned_appeal_button",
        )
        NeonOutlinedButton(
          text = "Sign Out",
          onClick = onSignOut,
          borderColor = NeonRed,
          contentColor = NeonRed,
          icon = Icons.AutoMirrored.Filled.Logout,
          modifier = Modifier.fillMaxWidth(),
          testTag = "banned_signout_button",
        )
      }
    }
  }
}
