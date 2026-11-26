package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import com.example.ui.components.CCCoinLogo
import com.example.ui.components.NeonCircularLoader
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.firebase.OnboardingPreferences
import com.example.data.model.AppConfig
import com.example.data.model.TournamentCategory
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.AdminRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.TournamentRepository
import com.example.data.repository.UserRepository
import com.example.data.repository.WalletRepository
import com.example.ui.components.BannedFullScreenModal
import com.example.ui.components.CCCoinBottomNavBar
import com.example.ui.components.CCCoinLogo
import com.example.ui.components.CCCoinNavRail
import com.example.ui.components.GlassCard
import com.example.ui.components.MainNavTab
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.screens.AddCoinsScreen
import com.example.ui.screens.AdminAnnouncementManagementScreen
import com.example.ui.screens.AdminBanManagementScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminDepositManagementScreen
import com.example.ui.screens.AdminJoinHistoryScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AdminTournamentManagementScreen
import com.example.ui.screens.AdminUpiSettingsScreen
import com.example.ui.screens.AdminUserManagementScreen
import com.example.ui.screens.AdminWithdrawalManagementScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MatchRoomDetailsScreen
import com.example.ui.screens.MatchesHubScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ReferralDashboardScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.RulesAndGuideScreen
import com.example.ui.screens.SlotSelectionScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SupportCenterScreen
import com.example.ui.screens.TournamentDetailsScreen
import com.example.ui.screens.TransactionHistoryScreen
import com.example.ui.screens.UpiQrPaymentScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.UtrSubmissionScreen
import com.example.ui.screens.WalletDashboardScreen
import com.example.ui.screens.WithdrawCoinsScreen
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AuthSessionState
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object CCCoinRoutes {
  const val HOME = "home"
  const val MATCHES = "matches/{category}"
  const val TOURNAMENT_DETAIL = "tournament_detail/{tournamentId}"
  const val SLOT_SELECT = "slot_select/{tournamentId}"
  const val ROOM_DETAILS = "room_details/{tournamentId}"
  const val WALLET = "wallet"
  const val ADD_COINS = "add_coins"
  const val UPI_QR = "upi_qr/{amount}"
  const val UTR_SUBMIT = "utr_submit/{amount}"
  const val WITHDRAW = "withdraw"
  const val TRANSACTIONS = "transactions"
  const val REFERRAL = "referral"
  const val NOTIFICATIONS = "notifications"
  const val PROFILE = "profile"
  const val RULES = "rules"
  const val SUPPORT = "support"
  const val ADMIN_LOGIN = "admin_login"
  const val ADMIN_DASHBOARD = "admin_dashboard"
  const val ADMIN_USERS = "admin_users"
  const val ADMIN_TOURNAMENTS = "admin_tournaments"
  const val ADMIN_JOIN_HISTORY = "admin_join_history"
  const val ADMIN_DEPOSITS = "admin_deposits"
  const val ADMIN_WITHDRAWALS = "admin_withdrawals"
  const val ADMIN_UPI_SETTINGS = "admin_upi_settings"
  const val ADMIN_BANS = "admin_bans"
  const val ADMIN_ANNOUNCEMENTS = "admin_announcements"

  fun matchesRoute(category: TournamentCategory) = "matches/${category.name}"
  fun tournamentDetailRoute(id: String) = "tournament_detail/$id"
  fun slotSelectRoute(id: String) = "slot_select/$id"
  fun roomDetailsRoute(id: String) = "room_details/$id"
  fun upiQrRoute(amount: Double) = "upi_qr/$amount"
  fun utrSubmitRoute(amount: Double) = "utr_submit/$amount"
}

@Composable
fun CCCoinAppRoot() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val prefs = remember(context) { OnboardingPreferences(context.applicationContext) }

  val authRepository = remember { AuthRepository() }
  val authViewModel: AuthViewModel =
    viewModel(
      key = "cc_coin_auth_vm",
      factory = viewModelFactory { initializer { AuthViewModel(authRepository) } },
    )

  val hasSeenOnboarding by prefs.hasSeenOnboarding.collectAsStateWithLifecycle(initialValue = null)
  val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
  val isAuthLoading by authViewModel.isLoading.collectAsStateWithLifecycle()
  val authError by authViewModel.errorMessage.collectAsStateWithLifecycle()
  val showPreAuthRegister by authViewModel.showRegisterScreen.collectAsStateWithLifecycle()

  var splashDone by rememberSaveable { mutableStateOf(false) }
  val authSnackbar = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    authViewModel.attemptSilentAutoSignIn(context, credentialManager)
  }

  LaunchedEffect(authError) {
    val msg = authError
    if (!msg.isNullOrBlank()) {
      authSnackbar.showSnackbar(msg)
      authViewModel.clearError()
    }
  }

  if (!splashDone || hasSeenOnboarding == null) {
    SplashScreen(onFinished = { splashDone = true })
    return
  }

  if (hasSeenOnboarding == false) {
    OnboardingScreen(onComplete = { scope.launch { prefs.markOnboardingSeen() } })
    return
  }

  val firebaseUser = (sessionState as? AuthSessionState.Authenticated)?.user
  if (firebaseUser == null) {
    Scaffold(
      containerColor = DeepBlack,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = {
        SnackbarHost(authSnackbar) { data ->
          Snackbar(snackbarData = data, containerColor = DarkNavy, contentColor = NeonCyan)
        }
      },
    ) { padding ->
      Box(modifier = Modifier.fillMaxSize().padding(padding)) {
        if (showPreAuthRegister) {
          BackHandler { authViewModel.backToLoginScreen() }
          RegistrationScreen(
            authViewModel = authViewModel,
            userEmail = "",
            defaultDisplayName = "",
            isBusy = isAuthLoading,
            isAuthenticated = false,
            onBackToLogin = { authViewModel.backToLoginScreen() },
            onRegister = { username, ffUid, phone, upiId, referralCode ->
              authViewModel.submitPreAuthRegistration(
                context = context,
                credentialManager = credentialManager,
                username = username,
                ffUid = ffUid,
                phone = phone,
                upiId = upiId,
                referralCode = referralCode,
              )
            },
            onSignOut = { authViewModel.backToLoginScreen() },
          )
        } else {
          LoginScreen(
            authViewModel = authViewModel,
            credentialManager = credentialManager,
            context = context,
            onAdminEntryTapped = {
              authViewModel.showMessage(
                "Sign in with your authorized Admin Google account first, then tap the CC Coin header 5 times."
              )
            },
          )
        }
      }
    }
    return
  }

  key(firebaseUser.uid) {
    val db = remember(context) {
      FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }
    val userRepo = remember(db) { UserRepository(db) }
    val tournamentRepo = remember(db) { TournamentRepository(db) }
    val walletRepo = remember(db) { WalletRepository(db) }
    val adminRepo = remember(db) { AdminRepository(db) }

    val mainViewModel: MainViewModel =
      viewModel(
        key = "main_${firebaseUser.uid}",
        factory = viewModelFactory {
          initializer { MainViewModel(firebaseUser.uid, userRepo, tournamentRepo, walletRepo, prefs) }
        },
      )
    val adminViewModel: AdminViewModel =
      viewModel(
        key = "admin_${firebaseUser.uid}",
        factory = viewModelFactory { initializer { AdminViewModel(adminRepo) } },
      )

    val profileState by mainViewModel.userProfileState.collectAsStateWithLifecycle()
    val uidBanState by mainViewModel.uidBanState.collectAsStateWithLifecycle()
    val appConfig by mainViewModel.appConfig.collectAsStateWithLifecycle()
    val isBusy by mainViewModel.isBusy.collectAsStateWithLifecycle()
    val feedbackMsg by mainViewModel.feedbackMessage.collectAsStateWithLifecycle()
    val adminMsg by adminViewModel.adminMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMsg) {
      val msg = feedbackMsg
      if (!msg.isNullOrBlank()) {
        snackbarHostState.showSnackbar(msg)
        mainViewModel.clearFeedback()
      }
    }
    LaunchedEffect(adminMsg) {
      val msg = adminMsg
      if (!msg.isNullOrBlank()) {
        snackbarHostState.showSnackbar(msg)
        adminViewModel.clearMessage()
      }
    }

    val performSignOut: () -> Unit = {
      adminViewModel.lockAdmin()
      authViewModel.signOut(credentialManager)
    }

    when (val state = profileState) {
      is UiState.Loading -> {
        Box(
          modifier = Modifier.fillMaxSize().background(DeepBlack).safeDrawingPadding(),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            CCCoinLogo(size = 84.dp)
            NeonCircularLoader(size = 56.dp, glowColor = NeonCyan)
            Text("Syncing Arena Profile...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
          }
        }
      }

      is UiState.Error -> {
        Box(
          modifier = Modifier.fillMaxSize().background(DeepBlack).safeDrawingPadding().padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          GlassCard(modifier = Modifier.widthIn(max = 460.dp), borderColor = NeonRed.copy(alpha = 0.6f)) {
            Text("Connection Issue", style = MaterialTheme.typography.headlineSmall, color = NeonRed)
            Spacer(Modifier.height(6.dp))
            Text(state.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Spacer(Modifier.height(14.dp))
            NeonOutlinedButton(
              text = "Sign Out & Retry",
              onClick = performSignOut,
              borderColor = NeonCyan,
              contentColor = NeonCyan,
            )
          }
        }
      }

      is UiState.Success -> {
        val profile = state.data
        if (profile == null) {
          LaunchedEffect(firebaseUser.uid) {
            val pendingDraft = authViewModel.consumePendingAutoSubmit()
            if (pendingDraft != null) {
              mainViewModel.registerProfile(
                pendingDraft.username,
                pendingDraft.freeFireUid,
                pendingDraft.phone,
                pendingDraft.upiId,
                pendingDraft.referralCode,
              ) {
                authViewModel.clearRegistrationFlowState()
              }
            }
          }
          Scaffold(
            containerColor = DeepBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
              SnackbarHost(snackbarHostState) { data ->
                Snackbar(snackbarData = data, containerColor = DarkNavy, contentColor = NeonCyan)
              }
            },
          ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
              RegistrationScreen(
                authViewModel = authViewModel,
                userEmail = firebaseUser.email.orEmpty(),
                defaultDisplayName = firebaseUser.displayName.orEmpty(),
                isBusy = isBusy,
                onRegister = { username, ffUid, phone, upiId, referralCode ->
                  mainViewModel.registerProfile(username, ffUid, phone, upiId, referralCode) {
                    authViewModel.clearRegistrationFlowState()
                  }
                },
                onSignOut = performSignOut,
              )
            }
          }
        } else {
          LaunchedEffect(profile.userId) {
            authViewModel.clearRegistrationFlowState()
          }
          val isBanned = profile.bannedAccount || (uidBanState?.bannedUid == true)
          if (isBanned) {
            var showAppealSupport by rememberSaveable { mutableStateOf(false) }
            if (showAppealSupport) {
              BackHandler { showAppealSupport = false }
              SupportCenterScreen(
                profile = profile,
                config = appConfig,
                onBack = { showAppealSupport = false },
              )
            } else {
              val reason = profile.banReason ?: uidBanState?.banReason ?: ""
              BannedFullScreenModal(
                reason = reason,
                freeFireUid = profile.freeFireUid,
                supportPhone = appConfig.supportPhone,
                onAppealSupport = { showAppealSupport = true },
                onSignOut = performSignOut,
              )
            }
          } else {
            CCCoinAuthenticatedShell(
              profile = profile,
              userEmail = firebaseUser.email.orEmpty(),
              appConfig = appConfig,
              mainViewModel = mainViewModel,
              adminViewModel = adminViewModel,
              snackbarHostState = snackbarHostState,
              onSignOut = performSignOut,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CCCoinAuthenticatedShell(
  profile: UserProfile,
  userEmail: String,
  appConfig: AppConfig,
  mainViewModel: MainViewModel,
  adminViewModel: AdminViewModel,
  snackbarHostState: SnackbarHostState,
  onSignOut: () -> Unit,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  val tournamentsState by mainViewModel.tournamentsState.collectAsStateWithLifecycle()
  val tournamentsList = (tournamentsState as? UiState.Success)?.data.orEmpty()
  val joinHistory by mainViewModel.myJoinHistory.collectAsStateWithLifecycle()
  val announcements by mainViewModel.announcements.collectAsStateWithLifecycle()
  val notifications by mainViewModel.myNotifications.collectAsStateWithLifecycle()
  val transactions by mainViewModel.myTransactions.collectAsStateWithLifecycle()
  val deposits by mainViewModel.myDeposits.collectAsStateWithLifecycle()
  val withdrawals by mainViewModel.myWithdrawals.collectAsStateWithLifecycle()
  val referrals by mainViewModel.myReferrals.collectAsStateWithLifecycle()
  val autoTickerEnabled by mainViewModel.autoTickerEnabled.collectAsStateWithLifecycle()
  val isBusy by mainViewModel.isBusy.collectAsStateWithLifecycle()

  val isAuthorizedAdmin by adminViewModel.isAuthorizedAdmin.collectAsStateWithLifecycle()
  val isPinUnlocked by adminViewModel.isPinUnlocked.collectAsStateWithLifecycle()

  var pendingUpiUri by rememberSaveable { mutableStateOf("") }

  val normalizedTabRoute =
    when {
      currentRoute == null -> CCCoinRoutes.HOME
      currentRoute.startsWith("matches") -> MainNavTab.MATCHES.route
      else -> currentRoute
    }
  val showPrimaryChrome = normalizedTabRoute in MainNavTab.entries.map { it.route }

  val navigateTab: (MainNavTab) -> Unit = { tab ->
    val targetRoute =
      if (tab == MainNavTab.MATCHES) CCCoinRoutes.matchesRoute(TournamentCategory.BATTLE_ROYALE)
      else tab.route
    navController.navigate(targetRoute) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val requireAdmin: @Composable (@Composable () -> Unit) -> Unit = { content ->
    if (isAuthorizedAdmin && isPinUnlocked) {
      content()
    } else {
      AdminLoginScreen(
        currentUserEmail = userEmail,
        adminViewModel = adminViewModel,
        onBack = { navController.popBackStack() },
        onUnlocked = {
          navController.navigate(CCCoinRoutes.ADMIN_DASHBOARD) {
            popUpTo(CCCoinRoutes.ADMIN_LOGIN) { inclusive = true }
            launchSingleTop = true
          }
        },
      )
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
    val useRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (showPrimaryChrome && useRail) {
        CCCoinNavRail(currentRoute = normalizedTabRoute, onNavigate = navigateTab)
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxSize(),
        containerColor = DeepBlack,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
          SnackbarHost(snackbarHostState) { data ->
            Snackbar(snackbarData = data, containerColor = DarkNavy, contentColor = NeonCyan)
          }
        },
        bottomBar = {
          if (showPrimaryChrome && !useRail) {
            CCCoinBottomNavBar(currentRoute = normalizedTabRoute, onNavigate = navigateTab)
          }
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          NavHost(
            navController = navController,
            startDestination = CCCoinRoutes.HOME,
          ) {
            composable(CCCoinRoutes.HOME) {
              HomeDashboardScreen(
                profile = profile,
                tournamentsState = tournamentsState,
                joinHistory = joinHistory,
                announcements = announcements,
                notifications = notifications,
                autoTickerEnabled = autoTickerEnabled,
                onHeaderSecretAdminTrigger = {
                  adminViewModel.refreshAdminAuthStatus()
                  navController.navigate(CCCoinRoutes.ADMIN_LOGIN)
                },
                onOpenNotifications = { navController.navigate(CCCoinRoutes.NOTIFICATIONS) },
                onOpenProfile = { navigateTab(MainNavTab.PROFILE) },
                onOpenWallet = { navigateTab(MainNavTab.WALLET) },
                onOpenAddCoins = { navController.navigate(CCCoinRoutes.ADD_COINS) },
                onOpenCategory = { cat -> navController.navigate(CCCoinRoutes.matchesRoute(cat)) },
                onOpenTournament = { id -> navController.navigate(CCCoinRoutes.tournamentDetailRoute(id)) },
                onOpenRules = { navController.navigate(CCCoinRoutes.RULES) },
                onOpenSupport = { navController.navigate(CCCoinRoutes.SUPPORT) },
              )
            }

            composable(
              route = CCCoinRoutes.MATCHES,
              arguments = listOf(navArgument("category") {
                type = NavType.StringType
                defaultValue = TournamentCategory.BATTLE_ROYALE.name
              }),
            ) { entry ->
              val cat = TournamentCategory.fromRaw(entry.arguments?.getString("category").orEmpty())
              MatchesHubScreen(
                initialCategory = cat,
                tournamentsState = tournamentsState,
                onOpenTournament = { id -> navController.navigate(CCCoinRoutes.tournamentDetailRoute(id)) },
              )
            }

            composable(
              route = CCCoinRoutes.TOURNAMENT_DETAIL,
              arguments = listOf(navArgument("tournamentId") { type = NavType.StringType }),
            ) { entry ->
              val tId = entry.arguments?.getString("tournamentId").orEmpty()
              TournamentDetailsScreen(
                tournamentId = tId,
                profile = profile,
                viewModel = mainViewModel,
                onBack = { navController.popBackStack() },
                onSelectSlot = { id -> navController.navigate(CCCoinRoutes.slotSelectRoute(id)) },
                onOpenRoomDetails = { id -> navController.navigate(CCCoinRoutes.roomDetailsRoute(id)) },
              )
            }

            composable(
              route = CCCoinRoutes.SLOT_SELECT,
              arguments = listOf(navArgument("tournamentId") { type = NavType.StringType }),
            ) { entry ->
              val tId = entry.arguments?.getString("tournamentId").orEmpty()
              SlotSelectionScreen(
                tournamentId = tId,
                profile = profile,
                viewModel = mainViewModel,
                onBack = { navController.popBackStack() },
                onJoinSuccess = { id ->
                  navController.navigate(CCCoinRoutes.roomDetailsRoute(id)) {
                    popUpTo(CCCoinRoutes.tournamentDetailRoute(id))
                  }
                },
              )
            }

            composable(
              route = CCCoinRoutes.ROOM_DETAILS,
              arguments = listOf(navArgument("tournamentId") { type = NavType.StringType }),
            ) { entry ->
              val tId = entry.arguments?.getString("tournamentId").orEmpty()
              MatchRoomDetailsScreen(
                tournamentId = tId,
                profile = profile,
                viewModel = mainViewModel,
                onBack = { navController.popBackStack() },
              )
            }

            composable(CCCoinRoutes.WALLET) {
              WalletDashboardScreen(
                profile = profile,
                transactions = transactions,
                deposits = deposits,
                withdrawals = withdrawals,
                onAddCoins = { navController.navigate(CCCoinRoutes.ADD_COINS) },
                onWithdraw = { navController.navigate(CCCoinRoutes.WITHDRAW) },
                onViewAllTransactions = { navController.navigate(CCCoinRoutes.TRANSACTIONS) },
              )
            }

            composable(CCCoinRoutes.ADD_COINS) {
              AddCoinsScreen(
                config = appConfig,
                onBack = { navController.popBackStack() },
                onProceedToQr = { amount -> navController.navigate(CCCoinRoutes.upiQrRoute(amount)) },
              )
            }

            composable(
              route = CCCoinRoutes.UPI_QR,
              arguments = listOf(navArgument("amount") { type = NavType.StringType }),
            ) { entry ->
              val amount = entry.arguments?.getString("amount")?.toDoubleOrNull() ?: 50.0
              UpiQrPaymentScreen(
                amount = amount,
                profile = profile,
                config = appConfig,
                onBack = { navController.popBackStack() },
                onProceedToUtr = { _, upiUri ->
                  pendingUpiUri = upiUri
                  navController.navigate(CCCoinRoutes.utrSubmitRoute(amount))
                },
              )
            }

            composable(
              route = CCCoinRoutes.UTR_SUBMIT,
              arguments = listOf(navArgument("amount") { type = NavType.StringType }),
            ) { entry ->
              val amount = entry.arguments?.getString("amount")?.toDoubleOrNull() ?: 50.0
              UtrSubmissionScreen(
                amount = amount,
                upiUri = pendingUpiUri,
                config = appConfig,
                deposits = deposits,
                isBusy = isBusy,
                onBack = { navController.popBackStack() },
                onSubmitUtr = { utr ->
                  mainViewModel.submitDeposit(
                    username = profile.username,
                    amount = amount,
                    utrNumber = utr,
                    adminUpiId = appConfig.adminUpiId,
                    upiUri = pendingUpiUri,
                  ) {
                    navController.popBackStack(CCCoinRoutes.WALLET, inclusive = false)
                  }
                },
              )
            }

            composable(CCCoinRoutes.WITHDRAW) {
              WithdrawCoinsScreen(
                profile = profile,
                config = appConfig,
                withdrawals = withdrawals,
                isBusy = isBusy,
                onBack = { navController.popBackStack() },
                onOpenSupport = { navController.navigate(CCCoinRoutes.SUPPORT) },
                onSubmitWithdraw = { amount, upiId ->
                  mainViewModel.submitWithdrawal(amount, upiId) {
                    navController.popBackStack()
                  }
                },
              )
            }

            composable(CCCoinRoutes.TRANSACTIONS) {
              TransactionHistoryScreen(
                transactions = transactions,
                onBack = { navController.popBackStack() },
              )
            }

            composable(CCCoinRoutes.REFERRAL) {
              ReferralDashboardScreen(
                profile = profile,
                referrals = referrals,
                onCopySuccess = { msg -> mainViewModel.showFeedback(msg) },
              )
            }

            composable(CCCoinRoutes.NOTIFICATIONS) {
              NotificationsScreen(
                notifications = notifications,
                onBack = { navController.popBackStack() },
                onMarkRead = { id -> mainViewModel.markNotificationRead(id) },
              )
            }

            composable(CCCoinRoutes.PROFILE) {
              UserProfileScreen(
                profile = profile,
                autoTickerEnabled = autoTickerEnabled,
                onToggleTicker = { mainViewModel.setAutoTickerEnabled(it) },
                onUpdateProfile = { name, phone, upi, avatar ->
                  mainViewModel.updateProfile(name, phone, upi, avatar)
                },
                onOpenTransactions = { navController.navigate(CCCoinRoutes.TRANSACTIONS) },
                onOpenRules = { navController.navigate(CCCoinRoutes.RULES) },
                onOpenSupport = { navController.navigate(CCCoinRoutes.SUPPORT) },
                onSignOut = onSignOut,
              )
            }

            composable(CCCoinRoutes.RULES) {
              RulesAndGuideScreen(onBack = { navController.popBackStack() })
            }

            composable(CCCoinRoutes.SUPPORT) {
              SupportCenterScreen(
                profile = profile,
                config = appConfig,
                onBack = { navController.popBackStack() },
              )
            }

            composable(CCCoinRoutes.ADMIN_LOGIN) {
              AdminLoginScreen(
                currentUserEmail = userEmail,
                adminViewModel = adminViewModel,
                onBack = { navController.popBackStack() },
                onUnlocked = {
                  navController.navigate(CCCoinRoutes.ADMIN_DASHBOARD) {
                    popUpTo(CCCoinRoutes.ADMIN_LOGIN) { inclusive = true }
                    launchSingleTop = true
                  }
                },
              )
            }

            composable(CCCoinRoutes.ADMIN_DASHBOARD) {
              requireAdmin {
                AdminDashboardScreen(
                  adminViewModel = adminViewModel,
                  tournaments = tournamentsList,
                  onBack = {
                    adminViewModel.lockAdmin()
                    navController.popBackStack()
                  },
                  onOpenUsers = { navController.navigate(CCCoinRoutes.ADMIN_USERS) },
                  onOpenTournaments = { navController.navigate(CCCoinRoutes.ADMIN_TOURNAMENTS) },
                  onOpenJoinHistory = { navController.navigate(CCCoinRoutes.ADMIN_JOIN_HISTORY) },
                  onOpenDeposits = { navController.navigate(CCCoinRoutes.ADMIN_DEPOSITS) },
                  onOpenWithdrawals = { navController.navigate(CCCoinRoutes.ADMIN_WITHDRAWALS) },
                  onOpenUpiSettings = { navController.navigate(CCCoinRoutes.ADMIN_UPI_SETTINGS) },
                  onOpenBans = { navController.navigate(CCCoinRoutes.ADMIN_BANS) },
                  onOpenAnnouncements = { navController.navigate(CCCoinRoutes.ADMIN_ANNOUNCEMENTS) },
                )
              }
            }

            composable(CCCoinRoutes.ADMIN_USERS) {
              requireAdmin {
                AdminUserManagementScreen(
                  adminViewModel = adminViewModel,
                  onBack = { navController.popBackStack() },
                )
              }
            }

            composable(CCCoinRoutes.ADMIN_TOURNAMENTS) {
              requireAdmin {
                AdminTournamentManagementScreen(
                  adminViewModel = adminViewModel,
                  tournaments = tournamentsList,
                  onBack = { navController.popBackStack() },
                )
              }
            }

            composable(CCCoinRoutes.ADMIN_JOIN_HISTORY) {
              requireAdmin {
                AdminJoinHistoryScreen(
                  adminViewModel = adminViewModel,
                  onBack = { navController.popBackStack() },
                )
              }
            }

            composable(CCCoinRoutes.ADMIN_DEPOSITS) {
              requireAdmin {
                AdminDepositManagementScreen(
                  adminViewModel = adminViewModel,
                  onBack = { navController.popBackStack() },
                )
              }
            }

            composable(CCCoinRoutes.ADMIN_WITHDRAWALS) {
              requireAdmin {
                AdminWithdrawalManagementScreen(
                  adminViewModel = adminViewModel,
                  onBack = { navController.popBackStack() },
                )
              }
            }

            composable(CCCoinRoutes.ADMIN_UPI_SETTINGS) {
              requireAdmin {
                AdminUpiSettingsScreen(
                  config = appConfig,
                  adminViewModel = adminViewModel,
                  onBack = { navController.popBackStack() },
                )
              }
            }

            composable(CCCoinRoutes.ADMIN_BANS) {
              requireAdmin {
                AdminBanManagementScreen(
                  adminViewModel = adminViewModel,
                  onBack = { navController.popBackStack() },
                )
              }
            }

            composable(CCCoinRoutes.ADMIN_ANNOUNCEMENTS) {
              requireAdmin {
                AdminAnnouncementManagementScreen(
                  adminViewModel = adminViewModel,
                  announcements = announcements,
                  onBack = { navController.popBackStack() },
                )
              }
            }
          }
        }
      }
    }
  }
}
