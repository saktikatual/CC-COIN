package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.CCCoinLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.viewmodel.AuthViewModel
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
  val transition = rememberInfiniteTransition(label = "splash")
  val scale by
    transition.animateFloat(
      initialValue = 0.94f,
      targetValue = 1.06f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "logo_scale",
    )

  LaunchedEffect(Unit) {
    delay(1100L)
    onFinished()
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.radialGradient(
            colors = listOf(DarkNavy, DeepBlack),
          )
        )
        .safeDrawingPadding(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      CCCoinLogo(size = 112.dp, modifier = Modifier.scale(scale))
      Text(
        text = "CC COIN EARNING",
        style = MaterialTheme.typography.displaySmall,
        color = NeonCyan,
      )
      Text(
        text = "FREE FIRE ESPORTS TOURNAMENT ARENA",
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
      )
      Spacer(Modifier.height(12.dp))
      CircularProgressIndicator(
        modifier = Modifier.size(28.dp),
        color = NeonCyan,
        trackColor = GlassNavy,
        strokeWidth = 2.5.dp,
      )
    }
  }
}

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
  val pages =
    remember {
      listOf(
        Triple(
          R.drawable.img_hero_esports,
          "Compete in Verified FF Brackets",
          "Join Battle Royale, Clash Squad, and Lone Wolf ₹10 showdowns with real-time slot locks and private Room IDs.",
        ),
        Triple(
          R.drawable.img_banner_br,
          "Instant Wallet & Dynamic UPI QR",
          "Top up coins with live dynamic UPI QR, submit your UTR securely, and withdraw winnings straight to your UPI.",
        ),
        Triple(
          R.drawable.img_banner_lw,
          "Invite Squadmates, Earn ₹5 Coins",
          "Share your unique referral code to earn ₹5 promotional coins per verified player and climb the arena.",
        ),
      )
    }
  val pagerState = rememberPagerState(pageCount = { pages.size })
  val scope = rememberCoroutineScope()

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(DeepBlack)
        .safeDrawingPadding()
        .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        CCCoinLogo(size = 36.dp)
        Spacer(Modifier.width(8.dp))
        Text("CC COIN", style = MaterialTheme.typography.titleLarge, color = NeonCyan)
      }
      TextButton(onClick = onComplete, modifier = Modifier.testTag("onboarding_skip_button")) {
        Text("Skip", color = TextSecondary)
      }
    }

    Spacer(Modifier.height(16.dp))

    HorizontalPager(
      state = pagerState,
      modifier = Modifier.weight(1f).widthIn(max = 560.dp).fillMaxWidth(),
    ) { page ->
      val (imgRes, title, desc) = pages[page]
      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Image(
          painter = painterResource(imgRes),
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.fillMaxWidth()
              .height(240.dp)
              .clip(RoundedCornerShape(22.dp))
              .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
        )
        Spacer(Modifier.height(28.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
          text = desc,
          style = MaterialTheme.typography.bodyLarge,
          color = TextSecondary,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      repeat(pages.size) { idx ->
        Box(
          modifier =
            Modifier.height(8.dp)
              .width(if (pagerState.currentPage == idx) 24.dp else 8.dp)
              .clip(CircleShape)
              .background(if (pagerState.currentPage == idx) NeonCyan else GlassNavy)
        )
      }
    }

    Spacer(Modifier.height(20.dp))

    NeonPrimaryButton(
      text = if (pagerState.currentPage == pages.lastIndex) "Enter Arena" else "Next",
      onClick = {
        if (pagerState.currentPage < pages.lastIndex) {
          scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        } else {
          onComplete()
        }
      },
      icon = Icons.AutoMirrored.Filled.ArrowForward,
      modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
      testTag = "onboarding_next_button",
    )
  }
}

@Composable
fun LoginScreen(
  authViewModel: AuthViewModel,
  credentialManager: CredentialManager,
  context: android.content.Context,
  onAdminEntryTapped: () -> Unit = {},
) {
  val isLoading by authViewModel.isLoading.collectAsStateWithLifecycle()
  val errorMessage by authViewModel.errorMessage.collectAsStateWithLifecycle()
  var showRecoveryDialog by remember { mutableStateOf(false) }
  var tapCount by remember { mutableStateOf(0) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(DeepBlack, DarkNavy, DeepBlack)))
        .safeDrawingPadding()
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 8.dp),
      ) {
        CCCoinLogo(size = 56.dp)
        Spacer(Modifier.width(12.dp))
        Column {
          Text(
            text = "CC COIN EARNING",
            style = MaterialTheme.typography.headlineMedium,
            color = NeonCyan,
          )
          Text(
            text = "Real-Time Free Fire Esports",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      }

      Image(
        painter = painterResource(R.drawable.img_hero_esports),
        contentDescription = "CC Coin Esports Arena",
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp)),
      )

      AuthModeSwitcher(
        isRegisterSelected = false,
        onSelectLogin = {},
        onSelectRegister = { authViewModel.openRegisterScreen() },
      )

      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = NeonCyan.copy(alpha = 0.45f),
      ) {
        Text(
          text = "Player Sign In & Account Access",
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text =
            "Authenticate securely with Google Sign-In to link your Free Fire UID, join live brackets, and sync your real-time wallet.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        Spacer(Modifier.height(16.dp))

        if (errorMessage != null) {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = NeonRed.copy(alpha = 0.6f),
          ) {
            Text(
              text = errorMessage.orEmpty(),
              style = MaterialTheme.typography.bodyMedium,
              color = NeonRed,
            )
          }
          Spacer(Modifier.height(12.dp))
        }

        NeonPrimaryButton(
          text = "Continue with Google",
          onClick = { authViewModel.signInWithGoogle(context, credentialManager) },
          loading = isLoading,
          icon = Icons.Filled.Security,
          modifier = Modifier.fillMaxWidth(),
          testTag = "google_signin_button",
        )

        Spacer(Modifier.height(10.dp))

        NeonOutlinedButton(
          text = "New Player? Register Account",
          onClick = { authViewModel.openRegisterScreen() },
          borderColor = NeonCyan,
          contentColor = NeonCyan,
          icon = Icons.Filled.PersonAdd,
          modifier = Modifier.fillMaxWidth(),
          testTag = "open_register_screen_button",
        )

        Spacer(Modifier.height(10.dp))

        NeonOutlinedButton(
          text = "Forgot Account / Password Help",
          onClick = { showRecoveryDialog = true },
          borderColor = ElectricPurple,
          contentColor = TextPrimary,
          icon = Icons.Filled.HelpOutline,
          modifier = Modifier.fillMaxWidth(),
          testTag = "forgot_password_button",
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GlassCard(modifier = Modifier.weight(1f)) {
          Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CoinGold)
          Spacer(Modifier.height(4.dp))
          Text("BR • CS • LW", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
          Text("Daily Tournaments", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        GlassCard(modifier = Modifier.weight(1f)) {
          Icon(Icons.Filled.Lock, contentDescription = null, tint = NeonGreen)
          Spacer(Modifier.height(4.dp))
          Text("UID Verified", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
          Text("Atomic Slot Locks", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
      }

      TextButton(
        onClick = {
          tapCount++
          if (tapCount >= 5) {
            tapCount = 0
            onAdminEntryTapped()
          }
        }
      ) {
        Text(
          text = "Protected by Firebase Authentication • Support: 7327027368",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted,
        )
      }
    }
  }

  if (showRecoveryDialog) {
    AlertDialog(
      onDismissRequest = { showRecoveryDialog = false },
      containerColor = DarkNavy,
      title = { Text("Account & Password Recovery", color = TextPrimary) },
      text = {
        Text(
          "CC Coin Earning uses verified Google Sign-In for player and admin security. To recover your Google password or switch accounts, use Google Account Recovery on your device or contact Support at 7327027368 if you need to re-link a Free Fire UID.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      },
      confirmButton = {
        TextButton(onClick = { showRecoveryDialog = false }) {
          Text("Got It", color = NeonCyan)
        }
      },
    )
  }
}

@Composable
fun RegistrationScreen(
  authViewModel: AuthViewModel,
  userEmail: String,
  defaultDisplayName: String,
  isBusy: Boolean,
  onRegister: (username: String, ffUid: String, phone: String, upiId: String, referralCode: String) -> Unit,
  onSignOut: () -> Unit,
  isAuthenticated: Boolean = true,
  onBackToLogin: (() -> Unit)? = null,
) {
  val draft by authViewModel.registrationDraft.collectAsStateWithLifecycle()
  val authError by authViewModel.errorMessage.collectAsStateWithLifecycle()

  LaunchedEffect(defaultDisplayName) {
    if (draft.username.isBlank() && defaultDisplayName.isNotBlank()) {
      authViewModel.updateRegistrationDraft(username = defaultDisplayName.take(20))
    }
  }

  val username = draft.username
  val ffUid = draft.freeFireUid
  val phone = draft.phone
  val upiId = draft.upiId
  val referralCode = draft.referralCode
  var localError by remember { mutableStateOf<String?>(null) }

  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedBorderColor = NeonCyan,
      unfocusedBorderColor = GlassBorder,
      focusedTextColor = TextPrimary,
      unfocusedTextColor = TextPrimary,
      focusedLabelColor = NeonCyan,
      unfocusedLabelColor = TextSecondary,
      cursorColor = NeonCyan,
    )

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(DeepBlack)
        .safeDrawingPadding()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          CCCoinLogo(size = 42.dp)
          Spacer(Modifier.width(10.dp))
          Column {
            Text(
              text = "PLAYER REGISTRATION",
              style = MaterialTheme.typography.headlineMedium,
              color = NeonCyan,
            )
            Text(
              text =
                if (isAuthenticated && userEmail.isNotBlank()) userEmail
                else "Create account • Google verification on submit",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
        }
        if (onBackToLogin != null && !isAuthenticated) {
          TextButton(onClick = onBackToLogin, modifier = Modifier.testTag("register_back_to_login_button")) {
            Text("Back to Login", color = NeonCyan)
          }
        } else {
          TextButton(onClick = onSignOut) {
            Text("Switch Account", color = NeonRed)
          }
        }
      }

      if (!isAuthenticated && onBackToLogin != null) {
        AuthModeSwitcher(
          isRegisterSelected = true,
          onSelectLogin = onBackToLogin,
          onSelectRegister = {},
        )
      }

      GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonCyan.copy(alpha = 0.45f)) {
        Text(
          text = "Verify Free Fire UID & Payout Details",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = "Each Free Fire UID can only be bound to one CC Coin Earning account.",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
          value = username,
          onValueChange = { authViewModel.updateRegistrationDraft(username = it.take(24)) },
          label = { Text("Username (3–24 chars)") },
          leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = NeonCyan) },
          singleLine = true,
          colors = fieldColors,
          modifier = Modifier.fillMaxWidth().testTag("register_username_input"),
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
          value = ffUid,
          onValueChange = {
            if (it.all(Char::isDigit) && it.length <= 15) {
              authViewModel.updateRegistrationDraft(freeFireUid = it)
            }
          },
          label = { Text("Free Fire UID (6–15 digits)") },
          leadingIcon = { Icon(Icons.Filled.Fingerprint, contentDescription = null, tint = NeonCyan) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          colors = fieldColors,
          modifier = Modifier.fillMaxWidth().testTag("register_ffuid_input"),
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
          value = phone,
          onValueChange = {
            if (it.all(Char::isDigit) && it.length <= 15) {
              authViewModel.updateRegistrationDraft(phone = it)
            }
          },
          label = { Text("Phone Number (WhatsApp / Calls)") },
          leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = NeonCyan) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          colors = fieldColors,
          modifier = Modifier.fillMaxWidth().testTag("register_phone_input"),
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
          value = upiId,
          onValueChange = { authViewModel.updateRegistrationDraft(upiId = it) },
          label = { Text("UPI ID for Withdrawals (e.g., name@okaxis)") },
          leadingIcon = { Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = NeonCyan) },
          singleLine = true,
          colors = fieldColors,
          modifier = Modifier.fillMaxWidth().testTag("register_upi_input"),
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
          value = referralCode,
          onValueChange = {
            authViewModel.updateRegistrationDraft(referralCode = it.uppercase().take(16))
          },
          label = { Text("Referral Code (Optional — ₹5 bonus to friend)") },
          leadingIcon = { Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = CoinGold) },
          singleLine = true,
          colors = fieldColors,
          modifier = Modifier.fillMaxWidth().testTag("register_referral_input"),
        )

        val displayError = localError ?: authError
        if (displayError != null) {
          Spacer(Modifier.height(10.dp))
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = NeonRed.copy(alpha = 0.6f),
          ) {
            Text(
              text = displayError,
              style = MaterialTheme.typography.bodyMedium,
              color = NeonRed,
            )
          }
        }

        Spacer(Modifier.height(16.dp))

        NeonPrimaryButton(
          text = if (isAuthenticated) "Complete Registration" else "Verify Google & Register",
          loading = isBusy,
          onClick = {
            localError =
              when {
                username.trim().length !in 3..24 -> "Username must be 3–24 characters."
                ffUid.length !in 6..15 -> "Enter a valid 6–15 digit Free Fire UID."
                phone.length !in 10..15 -> "Enter a valid 10–15 digit phone number."
                !upiId.contains("@") || upiId.trim().length < 3 -> "Enter a valid UPI ID (e.g., name@upi)."
                else -> null
              }
            if (localError == null) {
              onRegister(username, ffUid, phone, upiId, referralCode)
            }
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "register_submit_button",
        )
      }
    }
  }
}

@Composable
private fun AuthModeSwitcher(
  isRegisterSelected: Boolean,
  onSelectLogin: () -> Unit,
  onSelectRegister: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(DarkNavy.copy(alpha = 0.9f))
        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
        .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier =
        Modifier.weight(1f)
          .clip(RoundedCornerShape(12.dp))
          .background(
            if (!isRegisterSelected) NeonCyan.copy(alpha = 0.2f) else Color.Transparent
          )
          .border(
            1.dp,
            if (!isRegisterSelected) NeonCyan.copy(alpha = 0.7f) else Color.Transparent,
            RoundedCornerShape(12.dp),
          )
          .clickable(enabled = isRegisterSelected, onClick = onSelectLogin)
          .padding(vertical = 12.dp)
          .testTag("auth_switch_login"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "SIGN IN",
        style = MaterialTheme.typography.labelLarge,
        color = if (!isRegisterSelected) NeonCyan else TextSecondary,
        fontWeight = FontWeight.Bold,
      )
    }
    Box(
      modifier =
        Modifier.weight(1f)
          .clip(RoundedCornerShape(12.dp))
          .background(
            if (isRegisterSelected) ElectricPurple.copy(alpha = 0.25f) else Color.Transparent
          )
          .border(
            1.dp,
            if (isRegisterSelected) ElectricPurple.copy(alpha = 0.75f) else Color.Transparent,
            RoundedCornerShape(12.dp),
          )
          .clickable(enabled = !isRegisterSelected, onClick = onSelectRegister)
          .padding(vertical = 12.dp)
          .testTag("auth_switch_register"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "REGISTER",
        style = MaterialTheme.typography.labelLarge,
        color = if (isRegisterSelected) TextPrimary else TextSecondary,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
