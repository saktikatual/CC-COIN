package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.DepositRequest
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class WalletRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  fun observeMyTransactions(userId: String): Flow<List<WalletTransaction>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    emitAll(
      db.collection("transactions")
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
    )
  }

  fun observeMyDeposits(userId: String): Flow<List<DepositRequest>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    emitAll(
      db.collection("depositRequests")
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(DepositRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
    )
  }

  fun observeMyWithdrawals(userId: String): Flow<List<WithdrawalRequest>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    emitAll(
      db.collection("withdrawalRequests")
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
    )
  }

  suspend fun submitDepositRequest(
    username: String,
    amount: Double,
    utrNumber: String,
    adminUpiId: String,
    upiUri: String,
  ): Result<String> {
    val cleanUtr = utrNumber.trim()
    val cleanAdminUpi = adminUpiId.trim()
    var path = "depositRequests"
    return try {
      val uid = requireUserId()
      require(amount in 1.0..1000.0) { "Deposit amount must be between ₹1 and ₹1000." }
      require(cleanUtr.length in 6..30) { "UTR / Reference ID must be 6–30 characters." }
      require(cleanAdminUpi.contains("@")) {
        "Administrator UPI ID is not configured yet. Please contact support."
      }

      val depositId = "dep_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      path = "depositRequests/$depositId"
      val expiresAt = System.currentTimeMillis() + 24L * 60L * 60L * 1000L

      db.runTransaction { tx ->
        val userSnap = tx.get(db.collection("users").document(uid))
        if (!userSnap.exists()) throw IllegalStateException("Profile not registered.")
        if (userSnap.getBoolean("bannedAccount") == true) {
          throw IllegalStateException("Banned accounts cannot submit deposits.")
        }

        tx.set(
          db.collection("depositRequests").document(depositId),
          mapOf(
            "userId" to uid,
            "username" to username.take(24),
            "amount" to amount,
            "utrNumber" to cleanUtr,
            "adminUpiId" to cleanAdminUpi,
            "upiUri" to upiUri.take(300),
            "status" to "PENDING",
            "expiresAtMillis" to expiresAt,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("transactions").document(txId),
          mapOf(
            "userId" to uid,
            "type" to "DEPOSIT",
            "amount" to amount,
            "balanceType" to "WALLET",
            "status" to "PENDING",
            "description" to "Add Coins UTR $cleanUtr (Pending verification)",
            "referenceId" to depositId,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
        val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("notifications").document(notifId),
          mapOf(
            "userId" to uid,
            "title" to "Deposit Request Submitted",
            "message" to "₹${amount.toInt()} deposit (UTR $cleanUtr) submitted. Pending admin approval within 24h.",
            "category" to "WALLET",
            "readFlag" to false,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      }.await()

      Result.success(depositId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun submitWithdrawalRequest(
    amount: Double,
    upiId: String,
    minLimit: Double,
    maxLimit: Double,
  ): Result<String> {
    val cleanUpi = upiId.trim()
    var path = "withdrawalRequests"
    return try {
      val uid = requireUserId()
      require(amount >= minLimit && amount <= maxLimit) {
        "Withdrawal amount must be between ₹${minLimit.toInt()} and ₹${maxLimit.toInt()}."
      }
      require(cleanUpi.length in 3..80 && cleanUpi.contains("@")) { "Enter a valid UPI ID." }

      val withdrawalId = "wd_${UUID.randomUUID().toString().replace("-", "").take(12)}"
      path = "withdrawalRequests/$withdrawalId"

      db.runTransaction { tx ->
        val userRef = db.collection("users").document(uid)
        val userSnap = tx.get(userRef)
        if (!userSnap.exists()) throw IllegalStateException("Profile not registered.")
        if (userSnap.getBoolean("bannedAccount") == true) {
          throw IllegalStateException("Banned accounts cannot request withdrawals.")
        }

        val username = userSnap.getString("username") ?: "Player"
        val walletBalance = (userSnap.get("walletBalance") as? Number)?.toDouble() ?: 0.0
        if (walletBalance < amount) {
          throw IllegalStateException("Insufficient withdrawable wallet balance (promo coins cannot be withdrawn).")
        }

        tx.update(
          userRef,
          mapOf(
            "walletBalance" to (walletBalance - amount),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        tx.set(
          db.collection("withdrawalRequests").document(withdrawalId),
          mapOf(
            "userId" to uid,
            "username" to username,
            "upiId" to cleanUpi,
            "amount" to amount,
            "status" to "PENDING",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("transactions").document(txId),
          mapOf(
            "userId" to uid,
            "type" to "WITHDRAWAL",
            "amount" to amount,
            "balanceType" to "WALLET",
            "status" to "PENDING",
            "description" to "Withdrawal to $cleanUpi",
            "referenceId" to withdrawalId,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
        val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("notifications").document(notifId),
          mapOf(
            "userId" to uid,
            "title" to "Withdrawal Request Created",
            "message" to "Withdrawal of ₹${amount.toInt()} to $cleanUpi is Pending review.",
            "category" to "WALLET",
            "readFlag" to false,
            "createdAt" to FieldValue.serverTimestamp(),
          ),
        )
      }.await()

      Result.success(withdrawalId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }
}
