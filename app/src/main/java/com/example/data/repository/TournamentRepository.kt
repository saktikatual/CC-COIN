package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.JoinHistory
import com.example.data.model.RoomCredentials
import com.example.data.model.Tournament
import com.example.data.model.TournamentSlot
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

class TournamentRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  fun observeTournaments(): Flow<List<Tournament>> =
    db.collection("tournaments")
      .snapshots()
      .map { snap ->
        snap
          .toObjects(Tournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .sortedBy { it.matchTimeMillis }
      }

  fun observeTournament(tournamentId: String): Flow<Tournament?> = flow {
    if (tournamentId.isBlank()) {
      emit(null)
      return@flow
    }
    emitAll(
      db.collection("tournaments").document(tournamentId).snapshots().map { snap ->
        if (snap.exists()) {
          snap.toObject(Tournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
          null
        }
      }
    )
  }

  fun observeTournamentSlots(tournamentId: String): Flow<List<TournamentSlot>> = flow {
    if (tournamentId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    emitAll(
      db.collection("tournaments")
        .document(tournamentId)
        .collection("slots")
        .snapshots()
        .map { snap ->
          snap
            .toObjects(TournamentSlot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.slotNumber }
        }
    )
  }

  fun observeRoomCredentials(tournamentId: String): Flow<RoomCredentials?> = flow {
    if (tournamentId.isBlank()) {
      emit(null)
      return@flow
    }
    emitAll(
      db.collection("tournaments")
        .document(tournamentId)
        .collection("roomCredentials")
        .document("info")
        .snapshots()
        .map { snap ->
          if (snap.exists()) {
            snap.toObject(RoomCredentials::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
    )
  }

  fun observeMyJoinHistory(userId: String): Flow<List<JoinHistory>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    emitAll(
      db.collection("joinHistory")
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snap ->
          snap
            .toObjects(JoinHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.joinedAt?.seconds ?: 0L }
        }
    )
  }

  suspend fun joinTournament(tournamentId: String, slotNumber: Int): Result<Unit> {
    var path = "tournaments/$tournamentId"
    return try {
      val uid = requireUserId()
      require(tournamentId.isNotBlank()) { "Invalid tournament ID." }
      require(slotNumber in 1..100) { "Invalid slot number." }

      db.runTransaction { tx ->
        val userRef = db.collection("users").document(uid)
        val tournRef = db.collection("tournaments").document(tournamentId)
        val slotRef = tournRef.collection("slots").document(uid)
        val slotNumRef = tournRef.collection("slotNumbers").document(slotNumber.toString())

        val userSnap = tx.get(userRef)
        val tournSnap = tx.get(tournRef)
        val slotSnap = tx.get(slotRef)
        val slotNumSnap = tx.get(slotNumRef)

        if (!userSnap.exists()) throw IllegalStateException("Please complete registration first.")
        if (!tournSnap.exists()) throw IllegalStateException("Tournament no longer exists.")

        val ffUid = userSnap.getString("freeFireUid") ?: ""
        val username = userSnap.getString("username") ?: "Player"
        val uidRegSnap = tx.get(db.collection("uidRegistry").document(ffUid))

        val isAccountBanned = userSnap.getBoolean("bannedAccount") ?: false
        val isUidBanned = uidRegSnap.getBoolean("bannedUid") ?: false
        if (isAccountBanned || isUidBanned) {
          throw IllegalStateException("Your account or Free Fire UID is banned from tournaments.")
        }

        if (slotSnap.exists()) {
          throw IllegalStateException("You already joined this tournament.")
        }
        if (slotNumSnap.exists()) {
          throw IllegalStateException("Slot #$slotNumber is already taken. Select another slot.")
        }

        val status = tournSnap.getString("status") ?: "OPEN"
        if (status != "OPEN" && status != "UPCOMING") {
          throw IllegalStateException("Tournament is currently $status and cannot accept joins.")
        }

        val totalSlots = (tournSnap.get("totalSlots") as? Number)?.toLong() ?: 0L
        val joinedCount = (tournSnap.get("joinedCount") as? Number)?.toLong() ?: 0L
        if (slotNumber > totalSlots || joinedCount >= totalSlots) {
          throw IllegalStateException("Tournament slots are full.")
        }

        val entryFee = (tournSnap.get("entryFee") as? Number)?.toDouble() ?: 0.0
        val title = tournSnap.getString("title") ?: "Tournament"
        val walletBalance = (userSnap.get("walletBalance") as? Number)?.toDouble() ?: 0.0
        val promoBalance = (userSnap.get("promoBalance") as? Number)?.toDouble() ?: 0.0
        val matchesPlayed = (userSnap.get("matchesPlayed") as? Number)?.toLong() ?: 0L

        if (walletBalance + promoBalance < entryFee) {
          throw IllegalStateException("Insufficient balance. Please add coins to join.")
        }

        val promoUsed = minOf(promoBalance, entryFee)
        val walletUsed = entryFee - promoUsed
        val newPromo = promoBalance - promoUsed
        val newWallet = walletBalance - walletUsed

        val newJoined = joinedCount + 1L
        val newStatus = if (newJoined >= totalSlots) "FULL" else "OPEN"

        tx.update(
          userRef,
          mapOf(
            "walletBalance" to newWallet,
            "promoBalance" to newPromo,
            "matchesPlayed" to matchesPlayed + 1L,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        tx.update(
          tournRef,
          mapOf(
            "joinedCount" to newJoined,
            "status" to newStatus,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        tx.set(
          slotRef,
          mapOf(
            "tournamentId" to tournamentId,
            "userId" to uid,
            "username" to username,
            "freeFireUid" to ffUid,
            "slotNumber" to slotNumber.toLong(),
            "entryFee" to entryFee,
            "joinedAt" to FieldValue.serverTimestamp(),
          ),
        )
        tx.set(
          slotNumRef,
          mapOf(
            "tournamentId" to tournamentId,
            "slotNumber" to slotNumber.toLong(),
            "userId" to uid,
            "joinedAt" to FieldValue.serverTimestamp(),
          ),
        )
        val joinId = "join_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("joinHistory").document(joinId),
          mapOf(
            "tournamentId" to tournamentId,
            "tournamentTitle" to title,
            "userId" to uid,
            "username" to username,
            "freeFireUid" to ffUid,
            "slotNumber" to slotNumber.toLong(),
            "entryFee" to entryFee,
            "status" to "CONFIRMED",
            "joinedAt" to FieldValue.serverTimestamp(),
          ),
        )
        if (entryFee > 0.0) {
          val txId = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}"
          tx.set(
            db.collection("transactions").document(txId),
            mapOf(
              "userId" to uid,
              "type" to "ENTRY_FEE",
              "amount" to entryFee,
              "balanceType" to if (walletUsed > 0) "WALLET" else "PROMO",
              "status" to "SUCCESSFUL",
              "description" to "Joined $title (Slot #$slotNumber)",
              "referenceId" to joinId,
              "createdAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        tx.set(
          db.collection("notifications").document(notifId),
          mapOf(
            "userId" to uid,
            "title" to "Match Slot Confirmed",
            "message" to "Slot #$slotNumber confirmed for $title. Room ID unlocks before match start.",
            "category" to "MATCH",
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
}
