package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.Announcement
import com.example.data.model.AppConfig
import com.example.data.model.ReferralRecord
import com.example.data.model.UidRegistry
import com.example.data.model.UserNotification
import com.example.data.model.UserProfile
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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UserRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
    if (userId.isBlank()) {
      emit(null)
      return@flow
    }
    emitAll(
      db.collection("users").document(userId).snapshots().map { snapshot ->
        if (snapshot.exists()) {
          snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
          null
        }
      }
    )
  }

  fun observeUidBan(freeFireUid: String): Flow<UidRegistry?> = flow {
    if (freeFireUid.isBlank()) {
      emit(null)
      return@flow
    }
    emitAll(
      db.collection("uidRegistry").document(freeFireUid).snapshots().map { snapshot ->
        if (snapshot.exists()) {
          snapshot.toObject(UidRegistry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
          null
        }
      }
    )
  }

  fun observeAppConfig(): Flow<AppConfig> =
    db.collection("appConfig").document("settings").snapshots().map { snapshot ->
      if (snapshot.exists()) {
        snapshot.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          ?: AppConfig()
      } else {
        AppConfig()
      }
    }

  fun observeMyReferrals(userId: String): Flow<List<ReferralRecord>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    emitAll(
      db.collection("referrals")
        .whereEqualTo("referrerUserId", userId)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
    )
  }

  fun observeMyNotifications(userId: String): Flow<List<UserNotification>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    emitAll(
      db.collection("notifications")
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
    )
  }

  fun observeAnnouncements(): Flow<List<Announcement>> =
    db.collection("announcements")
      .orderBy("createdAt", Query.Direction.DESCENDING)
      .snapshots()
      .map { snap ->
        snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }

  suspend fun registerPlayerProfile(
    username: String,
    freeFireUid: String,
    phone: String,
    upiId: String,
    referralCodeInput: String,
  ): Result<Unit> {
    val cleanUsername = username.trim()
    val cleanFfUid = freeFireUid.trim()
    val cleanPhone = phone.trim()
    val cleanUpi = upiId.trim()
    val cleanRefCode = referralCodeInput.trim().uppercase()

    var path = "users"
    return try {
      val uid = requireUserId()
      val email = auth.currentUser?.email ?: "player@cccoin.app"
      require(cleanUsername.length in 3..24) { "Username must be 3–24 characters." }
      require(cleanFfUid.length in 6..15 && cleanFfUid.all { it.isDigit() }) {
        "Free Fire UID must be 6–15 digits."
      }
      require(cleanPhone.length in 10..15) { "Enter a valid 10–15 digit phone number." }
      require(cleanUpi.length in 3..80 && cleanUpi.contains("@")) {
        "Enter a valid UPI ID (e.g., player@upi)."
      }
      if (cleanRefCode.isNotEmpty()) {
        require(cleanRefCode.length in 6..16) { "Referral code must be 6–16 characters." }
      }

      val myReferralCode = ("CC" + uid.filter { it.isLetterOrDigit() }.take(6).uppercase())
        .padEnd(8, 'X')
      path = "users/$uid"

      db.runTransaction { tx ->
        val userRef = db.collection("users").document(uid)
        val uidRegRef = db.collection("uidRegistry").document(cleanFfUid)
        val myCodeRef = db.collection("referralCodes").document(myReferralCode)

        val userSnap = tx.get(userRef)
        if (userSnap.exists()) {
          throw IllegalStateException("Profile is already registered.")
        }
        val uidRegSnap = tx.get(uidRegRef)
        if (uidRegSnap.exists()) {
          throw IllegalStateException("This Free Fire UID is already linked to another account.")
        }

        var referrerId: String? = null
        var referrerPromo = 0.0
        var referrerEarnings = 0.0
        var referrerCount = 0L

        if (cleanRefCode.isNotEmpty()) {
          val refCodeSnap = tx.get(db.collection("referralCodes").document(cleanRefCode))
          if (!refCodeSnap.exists()) {
            throw IllegalArgumentException("Referral code '$cleanRefCode' was not found.")
          }
          val ownerId = refCodeSnap.getString("ownerUserId")
            ?: throw IllegalStateException("Invalid referral code owner.")
          if (ownerId == uid) {
            throw IllegalArgumentException("Self-referrals are not permitted.")
          }
          val referrerSnap = tx.get(db.collection("users").document(ownerId))
          if (!referrerSnap.exists()) {
            throw IllegalStateException("Referrer account not found.")
          }
          referrerId = ownerId
          referrerPromo = (referrerSnap.get("promoBalance") as? Number)?.toDouble() ?: 0.0
          referrerEarnings = (referrerSnap.get("referralEarnings") as? Number)?.toDouble() ?: 0.0
          referrerCount = (referrerSnap.get("referralCount") as? Number)?.toLong() ?: 0L
        }

        val userPayload =
          mapOf(
              "userId" to uid,
              "username" to cleanUsername,
              "email" to email,
              "freeFireUid" to cleanFfUid,
              "phone" to cleanPhone,
              "upiId" to cleanUpi,
              "referralCode" to myReferralCode,
              "referredBy" to cleanRefCode.ifBlank { null },
              "walletBalance" to 0.0,
              "promoBalance" to 0.0,
              "totalDeposits" to 0.0,
              "totalWithdrawals" to 0.0,
              "totalEarnings" to 0.0,
              "referralEarnings" to 0.0,
              "matchesPlayed" to 0L,
              "wins" to 0L,
              "kills" to 0L,
              "referralCount" to 0L,
              "bannedAccount" to false,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
            .filterValues { it != null }

        tx.set(userRef, userPayload)
        tx.set(
          uidRegRef,
          mapOf(
            "freeFireUid" to cleanFfUid,
            "userId" to uid,
            "username" to cleanUsername,
            "bannedUid" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        tx.set(
          myCodeRef,
          mapOf(
            "code" to myReferralCode,
            "ownerUserId" to uid,
            "ownerUsername" to cleanUsername,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )

        if (referrerId != null) {
          tx.set(
            db.collection("referrals").document(uid),
            mapOf(
              "referrerUserId" to referrerId,
              "refereeUserId" to uid,
              "refereeUsername" to cleanUsername,
              "referralCode" to cleanRefCode,
              "rewardAmount" to 5.0,
              "status" to "credited",
              "createdAt" to FieldValue.serverTimestamp(),
            ),
          )
          tx.update(
            db.collection("users").document(referrerId),
            mapOf(
              "promoBalance" to referrerPromo + 5.0,
              "referralEarnings" to referrerEarnings + 5.0,
              "referralCount" to referrerCount + 1L,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          val refTxId = "ref_${UUID.randomUUID().toString().replace("-", "").take(12)}"
          tx.set(
            db.collection("transactions").document(refTxId),
            mapOf(
              "userId" to referrerId,
              "type" to "REFERRAL",
              "amount" to 5.0,
              "balanceType" to "PROMO",
              "status" to "SUCCESSFUL",
              "description" to "Referral reward for inviting $cleanUsername",
              "referenceId" to uid,
              "createdAt" to FieldValue.serverTimestamp(),
            ),
          )
          val refNotifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
          tx.set(
            db.collection("notifications").document(refNotifId),
            mapOf(
              "userId" to referrerId,
              "title" to "Referral Reward Credited",
              "message" to "You received ₹5 promo coins because $cleanUsername joined with your code!",
              "category" to "REFERRAL",
              "readFlag" to false,
              "createdAt" to FieldValue.serverTimestamp(),
            ),
          )
        }

        val welcomeNotifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("notifications").document(welcomeNotifId),
          mapOf(
            "userId" to uid,
            "title" to "Welcome to CC Coin Earning",
            "message" to "Free Fire UID $cleanFfUid verified. Explore tournaments and earn rewards!",
            "category" to "SYSTEM",
            "readFlag" to false,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      }.await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updatePlayerProfile(
    username: String,
    phone: String,
    upiId: String,
    avatarUri: String?,
  ): Result<Unit> {
    var path = "users"
    return try {
      val uid = requireUserId()
      path = "users/$uid"
      val cleanUsername = username.trim()
      val cleanPhone = phone.trim()
      val cleanUpi = upiId.trim()
      require(cleanUsername.length in 3..24) { "Username must be 3–24 characters." }
      require(cleanPhone.length in 10..15) { "Enter a valid phone number." }
      require(cleanUpi.length in 3..80 && cleanUpi.contains("@")) { "Enter a valid UPI ID." }

      val updates =
        mutableMapOf<String, Any>(
          "username" to cleanUsername,
          "phone" to cleanPhone,
          "upiId" to cleanUpi,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      if (!avatarUri.isNullOrBlank()) {
        updates["avatarUri"] = avatarUri.take(500)
      }
      db.collection("users").document(uid).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun markNotificationRead(notificationId: String): Result<Unit> {
    val path = "notifications/$notificationId"
    return try {
      requireUserId()
      require(notificationId.isNotBlank())
      db.collection("notifications").document(notificationId).update("readFlag", true).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }
}
