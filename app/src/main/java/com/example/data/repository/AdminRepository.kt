package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.firebase.sha256Hex
import com.example.data.model.AppConfig
import com.example.data.model.AuditLog
import com.example.data.model.DepositRequest
import com.example.data.model.JoinHistory
import com.example.data.model.Tournament
import com.example.data.model.TournamentCategory
import com.example.data.model.UidRegistry
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  companion object {
    const val BOOTSTRAP_ADMIN_EMAIL = "saktikatual924@gmail.com"
  }

  private fun requireAdminIdentity(): Pair<String, String> {
    val user =
      auth.currentUser
        ?: throw IllegalStateException("Admin must be signed in with Google.")
    return user.uid to (user.email ?: "admin@cccoin.app")
  }

  suspend fun checkIsAuthorizedAdmin(): Boolean {
    val user = auth.currentUser ?: return false
    if (user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
      return true
    }
    return try {
      db.collection("admins").document(user.uid).get().await().exists()
    } catch (_: Exception) {
      false
    }
  }

  suspend fun hasAdminPinConfigured(): Boolean {
    return try {
      db.collection("adminSecrets").document("pin").get().await().exists()
    } catch (_: Exception) {
      false
    }
  }

  suspend fun verifyOrSetAdminPin(pin: String): Result<Unit> {
    val cleanPin = pin.trim()
    val path = "adminSecrets/pin"
    return try {
      requireAdminIdentity()
      require(cleanPin.length in 4..8 && cleanPin.all { it.isDigit() }) {
        "Admin PIN must be 4–8 digits."
      }
      val hashed = sha256Hex("cc_coin_admin_salt_$cleanPin")
      val pinRef = db.collection("adminSecrets").document("pin")
      val snap = pinRef.get().await()
      if (!snap.exists()) {
        pinRef
          .set(mapOf("pinHash" to hashed, "updatedAt" to FieldValue.serverTimestamp()))
          .await()
        Result.success(Unit)
      } else {
        val stored = snap.getString("pinHash") ?: ""
        if (stored == hashed) {
          Result.success(Unit)
        } else {
          Result.failure(IllegalArgumentException("Incorrect Admin Security PIN."))
        }
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  fun observeAllUsers(): Flow<List<UserProfile>> =
    db.collection("users").snapshots().map { snap ->
      snap
        .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

  fun observeAllDeposits(): Flow<List<DepositRequest>> =
    db.collection("depositRequests").snapshots().map { snap ->
      snap
        .toObjects(DepositRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

  fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> =
    db.collection("withdrawalRequests").snapshots().map { snap ->
      snap
        .toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

  fun observeAllTransactions(): Flow<List<WalletTransaction>> =
    db.collection("transactions")
      .orderBy("createdAt", Query.Direction.DESCENDING)
      .snapshots()
      .map { snap ->
        snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }

  fun observeAllJoinHistory(): Flow<List<JoinHistory>> =
    db.collection("joinHistory").snapshots().map { snap ->
      snap
        .toObjects(JoinHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        .sortedByDescending { it.joinedAt?.seconds ?: 0L }
    }

  fun observeBannedUids(): Flow<List<UidRegistry>> =
    db.collection("uidRegistry").snapshots().map { snap ->
      snap
        .toObjects(UidRegistry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        .filter { it.bannedUid }
    }

  fun observeAuditLogs(): Flow<List<AuditLog>> =
    db.collection("auditLogs")
      .orderBy("createdAt", Query.Direction.DESCENDING)
      .snapshots()
      .map { snap ->
        snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }

  suspend fun approveDeposit(deposit: DepositRequest, note: String = "Verified UTR payment"): Result<Unit> {
    val path = "depositRequests/${deposit.id}"
    return try {
      val (adminId, adminEmail) = requireAdminIdentity()
      db.runTransaction { tx ->
        val depRef = db.collection("depositRequests").document(deposit.id)
        val userRef = db.collection("users").document(deposit.userId)
        val depSnap = tx.get(depRef)
        val userSnap = tx.get(userRef)

        if (!depSnap.exists()) throw IllegalStateException("Deposit request not found.")
        if (depSnap.getString("status") != "PENDING") {
          throw IllegalStateException("Deposit was already processed.")
        }
        if (!userSnap.exists()) throw IllegalStateException("User not found.")

        val oldWallet = (userSnap.get("walletBalance") as? Number)?.toDouble() ?: 0.0
        val oldDeposits = (userSnap.get("totalDeposits") as? Number)?.toDouble() ?: 0.0

        tx.update(
          depRef,
          mapOf(
            "status" to "APPROVED",
            "adminNote" to note.take(300),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        tx.update(
          userRef,
          mapOf(
            "walletBalance" to oldWallet + deposit.amount,
            "totalDeposits" to oldDeposits + deposit.amount,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("transactions").document(txId),
          mapOf(
            "userId" to deposit.userId,
            "type" to "DEPOSIT",
            "amount" to deposit.amount,
            "balanceType" to "WALLET",
            "status" to "SUCCESSFUL",
            "description" to "Deposit approved (UTR ${deposit.utrNumber})",
            "referenceId" to deposit.id,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
        val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("notifications").document(notifId),
          mapOf(
            "userId" to deposit.userId,
            "title" to "Deposit Approved",
            "message" to "₹${deposit.amount.toInt()} added to your wallet (UTR ${deposit.utrNumber}).",
            "category" to "WALLET",
            "readFlag" to false,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("auditLogs").document(logId),
          mapOf(
            "adminId" to adminId,
            "adminEmail" to adminEmail,
            "action" to "APPROVE_DEPOSIT",
            "targetUserId" to deposit.userId,
            "details" to "Approved ₹${deposit.amount.toInt()} UTR ${deposit.utrNumber}",
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      }.await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun rejectDeposit(deposit: DepositRequest, reason: String): Result<Unit> {
    val path = "depositRequests/${deposit.id}"
    return try {
      val (adminId, adminEmail) = requireAdminIdentity()
      val cleanNote = reason.trim().ifBlank { "UTR verification failed" }
      db.runTransaction { tx ->
        val depRef = db.collection("depositRequests").document(deposit.id)
        val depSnap = tx.get(depRef)
        if (depSnap.getString("status") != "PENDING") {
          throw IllegalStateException("Deposit was already processed.")
        }
        tx.update(
          depRef,
          mapOf(
            "status" to "REJECTED",
            "adminNote" to cleanNote.take(300),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("transactions").document(txId),
          mapOf(
            "userId" to deposit.userId,
            "type" to "DEPOSIT",
            "amount" to deposit.amount,
            "balanceType" to "WALLET",
            "status" to "REJECTED",
            "description" to "Deposit rejected: $cleanNote",
            "referenceId" to deposit.id,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
        val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("notifications").document(notifId),
          mapOf(
            "userId" to deposit.userId,
            "title" to "Deposit Rejected",
            "message" to "₹${deposit.amount.toInt()} deposit (UTR ${deposit.utrNumber}) rejected: $cleanNote",
            "category" to "WALLET",
            "readFlag" to false,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("auditLogs").document(logId),
          mapOf(
            "adminId" to adminId,
            "adminEmail" to adminEmail,
            "action" to "REJECT_DEPOSIT",
            "targetUserId" to deposit.userId,
            "details" to "Rejected ₹${deposit.amount.toInt()} UTR ${deposit.utrNumber}: $cleanNote",
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      }.await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateWithdrawalStatus(
    withdrawal: WithdrawalRequest,
    newStatus: String,
    note: String,
  ): Result<Unit> {
    val path = "withdrawalRequests/${withdrawal.id}"
    return try {
      val (adminId, adminEmail) = requireAdminIdentity()
      val cleanNote = note.trim().ifBlank { "Updated to $newStatus" }
      db.runTransaction { tx ->
        val wdRef = db.collection("withdrawalRequests").document(withdrawal.id)
        val userRef = db.collection("users").document(withdrawal.userId)
        val wdSnap = tx.get(wdRef)
        val userSnap = tx.get(userRef)
        val oldStatus = wdSnap.getString("status") ?: "PENDING"
        if (oldStatus != "PENDING" && oldStatus != "PROCESSING") {
          throw IllegalStateException("Withdrawal is already finalized as $oldStatus.")
        }

        val oldWallet = (userSnap.get("walletBalance") as? Number)?.toDouble() ?: 0.0
        val oldWithdrawals = (userSnap.get("totalWithdrawals") as? Number)?.toDouble() ?: 0.0

        tx.update(
          wdRef,
          mapOf(
            "status" to newStatus,
            "adminNote" to cleanNote.take(300),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )

        if (newStatus == "REJECTED") {
          tx.update(
            userRef,
            mapOf(
              "walletBalance" to oldWallet + withdrawal.amount,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        } else if (newStatus == "SUCCESSFUL") {
          tx.update(
            userRef,
            mapOf(
              "totalWithdrawals" to oldWithdrawals + withdrawal.amount,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }

        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("transactions").document(txId),
          mapOf(
            "userId" to withdrawal.userId,
            "type" to "WITHDRAWAL",
            "amount" to withdrawal.amount,
            "balanceType" to "WALLET",
            "status" to newStatus,
            "description" to "Withdrawal $newStatus ($cleanNote)",
            "referenceId" to withdrawal.id,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
        val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("notifications").document(notifId),
          mapOf(
            "userId" to withdrawal.userId,
            "title" to "Withdrawal $newStatus",
            "message" to "Withdrawal of ₹${withdrawal.amount.toInt()} to ${withdrawal.upiId} is now $newStatus.",
            "category" to "WALLET",
            "readFlag" to false,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("auditLogs").document(logId),
          mapOf(
            "adminId" to adminId,
            "adminEmail" to adminEmail,
            "action" to "WITHDRAWAL_$newStatus",
            "targetUserId" to withdrawal.userId,
            "details" to "₹${withdrawal.amount.toInt()} -> $newStatus ($cleanNote)",
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      }.await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun setBanStatus(
    userId: String?,
    freeFireUid: String,
    ban: Boolean,
    reason: String,
  ): Result<Unit> {
    val path = "uidRegistry/$freeFireUid"
    return try {
      val (adminId, adminEmail) = requireAdminIdentity()
      val cleanReason = reason.trim().ifBlank { "Violation of CC Coin Fair Play Rules" }
      db.runTransaction { tx ->
        val uidRef = db.collection("uidRegistry").document(freeFireUid)
        val uidSnap = tx.get(uidRef)
        val resolvedUserId = userId ?: uidSnap.getString("userId")
        val userSnap = resolvedUserId?.let { tx.get(db.collection("users").document(it)) }

        if (uidSnap.exists()) {
          val updates =
            mutableMapOf<String, Any>(
              "bannedUid" to ban,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          if (ban) updates["banReason"] = cleanReason.take(300)
          tx.update(uidRef, updates)
        }
        if (resolvedUserId != null && userSnap != null && userSnap.exists()) {
          val userUpdates =
            mutableMapOf<String, Any>(
              "bannedAccount" to ban,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          if (ban) userUpdates["banReason"] = cleanReason.take(300)
          tx.update(db.collection("users").document(resolvedUserId), userUpdates)

          val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
          tx.set(
            db.collection("notifications").document(notifId),
            mapOf(
              "userId" to resolvedUserId,
              "title" to if (ban) "Account / UID Banned" else "Account Ban Lifted",
              "message" to if (ban) "Reason: $cleanReason" else "Your account & UID $freeFireUid have been unbanned.",
              "category" to "BAN",
              "readFlag" to false,
              "createdAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("auditLogs").document(logId),
          mapOf(
            "adminId" to adminId,
            "adminEmail" to adminEmail,
            "action" to if (ban) "BAN_USER_UID" else "UNBAN_USER_UID",
            "targetUserId" to (resolvedUserId ?: freeFireUid),
            "details" to "UID $freeFireUid -> ${if (ban) "BANNED ($cleanReason)" else "UNBANNED"}",
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      }.await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun adjustPromoCoins(userId: String, delta: Double, reason: String): Result<Unit> {
    val path = "users/$userId"
    return try {
      val (adminId, adminEmail) = requireAdminIdentity()
      require(delta != 0.0) { "Adjustment amount must be non-zero." }
      val cleanReason = reason.trim().ifBlank { "Admin promotional coin adjustment" }
      db.runTransaction { tx ->
        val userRef = db.collection("users").document(userId)
        val snap = tx.get(userRef)
        if (!snap.exists()) throw IllegalStateException("User not found.")
        val currentPromo = (snap.get("promoBalance") as? Number)?.toDouble() ?: 0.0
        val nextPromo = (currentPromo + delta).coerceAtLeast(0.0)
        tx.update(
          userRef,
          mapOf("promoBalance" to nextPromo, "updatedAt" to FieldValue.serverTimestamp()),
        )
        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("transactions").document(txId),
          mapOf(
            "userId" to userId,
            "type" to "ADMIN_ADJUSTMENT",
            "amount" to kotlin.math.abs(delta),
            "balanceType" to "PROMO",
            "status" to "SUCCESSFUL",
            "description" to "${if (delta > 0) "+" else "-"}₹${kotlin.math.abs(delta).toInt()} Promo: $cleanReason",
            "referenceId" to adminId,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("auditLogs").document(logId),
          mapOf(
            "adminId" to adminId,
            "adminEmail" to adminEmail,
            "action" to "ADJUST_PROMO_COINS",
            "targetUserId" to userId,
            "details" to "Delta $delta ($cleanReason)",
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      }.await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun saveTournament(tournament: Tournament): Result<String> {
    val isNew = tournament.id.isBlank()
    val id = tournament.id.ifBlank { "match_${UUID.randomUUID().toString().replace("-", "").take(10)}" }
    val path = "tournaments/$id"
    return try {
      val (adminId, adminEmail) = requireAdminIdentity()
      val perKill = if (tournament.categoryEnum == TournamentCategory.CLASH_SQUAD) 0.0 else tournament.perKillReward
      if (isNew) {
        db.collection("tournaments")
          .document(id)
          .set(
            mapOf(
              "title" to tournament.title.trim(),
              "category" to tournament.category,
              "mode" to tournament.mode,
              "entryFee" to tournament.entryFee,
              "prizePool" to tournament.prizePool,
              "winnerReward" to tournament.winnerReward,
              "perKillReward" to perKill,
              "totalSlots" to tournament.totalSlots,
              "joinedCount" to 0L,
              "status" to tournament.status,
              "matchTimeMillis" to tournament.matchTimeMillis,
              "mapName" to tournament.mapName.trim(),
              "rulesSummary" to tournament.rulesSummary.trim(),
              "roomPublished" to false,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        db.collection("tournaments")
          .document(id)
          .update(
            mapOf(
              "title" to tournament.title.trim(),
              "category" to tournament.category,
              "mode" to tournament.mode,
              "entryFee" to tournament.entryFee,
              "prizePool" to tournament.prizePool,
              "winnerReward" to tournament.winnerReward,
              "perKillReward" to perKill,
              "totalSlots" to tournament.totalSlots,
              "status" to tournament.status,
              "matchTimeMillis" to tournament.matchTimeMillis,
              "mapName" to tournament.mapName.trim(),
              "rulesSummary" to tournament.rulesSummary.trim(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      db.collection("auditLogs")
        .document(logId)
        .set(
          mapOf(
            "adminId" to adminId,
            "adminEmail" to adminEmail,
            "action" to if (isNew) "CREATE_TOURNAMENT" else "UPDATE_TOURNAMENT",
            "targetUserId" to id,
            "details" to "${tournament.title} (${tournament.category} - ${tournament.mode})",
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteTournament(tournamentId: String): Result<Unit> {
    val path = "tournaments/$tournamentId"
    return try {
      requireAdminIdentity()
      db.collection("tournaments").document(tournamentId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun publishRoomCredentials(
    tournamentId: String,
    tournamentTitle: String,
    roomId: String,
    roomPassword: String,
    notes: String,
  ): Result<Unit> {
    val path = "tournaments/$tournamentId/roomCredentials/info"
    return try {
      val (adminId, adminEmail) = requireAdminIdentity()
      require(roomId.trim().length in 3..40) { "Room ID must be 3–40 characters." }
      require(roomPassword.trim().length in 1..40) { "Room Password must be 1–40 characters." }

      val slots =
        db.collection("tournaments").document(tournamentId).collection("slots").get().await()
      val batch = db.batch()
      batch.set(
        db.collection("tournaments").document(tournamentId).collection("roomCredentials").document("info"),
        mapOf(
          "tournamentId" to tournamentId,
          "roomId" to roomId.trim(),
          "roomPassword" to roomPassword.trim(),
          "notes" to notes.trim().take(300),
          "publishedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.update(
        db.collection("tournaments").document(tournamentId),
        mapOf(
          "roomPublished" to true,
          "status" to "LIVE",
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      slots.documents.forEach { slotDoc ->
        val uid = slotDoc.getString("userId")
        if (!uid.isNullOrBlank()) {
          val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
          batch.set(
            db.collection("notifications").document(notifId),
            mapOf(
              "userId" to uid,
              "title" to "Room ID & Password Live!",
              "message" to "Room details published for $tournamentTitle. Open Match Room Details now.",
              "category" to "ROOM",
              "readFlag" to false,
              "createdAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
      }
      val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      batch.set(
        db.collection("auditLogs").document(logId),
        mapOf(
          "adminId" to adminId,
          "adminEmail" to adminEmail,
          "action" to "PUBLISH_ROOM",
          "targetUserId" to tournamentId,
          "details" to "Published Room ID $roomId for $tournamentTitle (${slots.size()} players notified)",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateAppConfig(config: AppConfig): Result<Unit> {
    val path = "appConfig/settings"
    return try {
      val (adminId, adminEmail) = requireAdminIdentity()
      db.collection("appConfig")
        .document("settings")
        .set(
          mapOf(
            "adminUpiId" to config.adminUpiId.trim(),
            "adminUpiName" to config.adminUpiName.trim().ifBlank { "CCCoinEarning" },
            "bankDetails" to config.bankDetails.trim(),
            "minDeposit" to config.minDeposit,
            "maxDeposit" to config.maxDeposit,
            "minWithdrawal" to config.minWithdrawal,
            "maxWithdrawal" to config.maxWithdrawal,
            "supportPhone" to config.supportPhone.trim().ifBlank { "7327027368" },
            "whatsappSupportUrl" to config.whatsappSupportUrl.trim(),
            "whatsappChannelUrl" to config.whatsappChannelUrl.trim(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      db.collection("auditLogs")
        .document(logId)
        .set(
          mapOf(
            "adminId" to adminId,
            "adminEmail" to adminEmail,
            "action" to "UPDATE_CONFIG",
            "targetUserId" to "settings",
            "details" to "Updated UPI (${config.adminUpiId}) & limits",
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun publishAnnouncement(title: String, message: String, priority: String): Result<Unit> {
    val id = "ann_${UUID.randomUUID().toString().replace("-", "").take(10)}"
    val path = "announcements/$id"
    return try {
      requireAdminIdentity()
      db.collection("announcements")
        .document(id)
        .set(
          mapOf(
            "title" to title.trim(),
            "message" to message.trim(),
            "priority" to priority,
            "active" to true,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteAnnouncement(id: String): Result<Unit> {
    val path = "announcements/$id"
    return try {
      requireAdminIdentity()
      db.collection("announcements").document(id).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun seedStarterTournaments(): Result<Unit> {
    val path = "tournaments"
    return try {
      requireAdminIdentity()
      val now = System.currentTimeMillis()
      val starters =
        listOf(
          Tournament(
            title = "Bermuda 50 BR Pro",
            category = TournamentCategory.BATTLE_ROYALE.name,
            mode = "50 BR",
            entryFee = 30.0,
            prizePool = 1200.0,
            winnerReward = 600.0,
            perKillReward = 12.0,
            totalSlots = 50L,
            status = "OPEN",
            matchTimeMillis = now + 2 * 3600_000L,
            mapName = "Bermuda",
            rulesSummary = "Standard 50-player Battle Royale. No teaming, no hacks.",
          ),
          Tournament(
            title = "Purgatory Solo Rush",
            category = TournamentCategory.BATTLE_ROYALE.name,
            mode = "Solo",
            entryFee = 50.0,
            prizePool = 2000.0,
            winnerReward = 900.0,
            perKillReward = 20.0,
            totalSlots = 48L,
            status = "OPEN",
            matchTimeMillis = now + 4 * 3600_000L,
            mapName = "Purgatory",
            rulesSummary = "Solo BR survival + per-kill bonus.",
          ),
          Tournament(
            title = "Clash Squad 4v4 Neon Cup",
            category = TournamentCategory.CLASH_SQUAD.name,
            mode = "4v4",
            entryFee = 100.0,
            prizePool = 700.0,
            winnerReward = 700.0,
            perKillReward = 0.0,
            totalSlots = 8L,
            status = "OPEN",
            matchTimeMillis = now + 3 * 3600_000L,
            mapName = "Bermuda CS",
            rulesSummary = "CS 4v4 knockout. Winner takes Booyah pool. No per-kill reward.",
          ),
          Tournament(
            title = "Lone Wolf 1v1 Showdown",
            category = TournamentCategory.LONE_WOLF.name,
            mode = "1v1",
            entryFee = 10.0,
            prizePool = 800.0,
            winnerReward = 800.0,
            perKillReward = 0.0,
            totalSlots = 100L,
            status = "OPEN",
            matchTimeMillis = now + 5 * 3600_000L,
            mapName = "Iron Cage",
            rulesSummary = "1v1 Entry ₹10, 100-slot bracket showdown.",
          ),
        )
      starters.forEach { saveTournament(it).getOrThrow() }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }
}
