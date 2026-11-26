package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TournamentCategory(val label: String) {
  BATTLE_ROYALE("Battle Royale"),
  CLASH_SQUAD("Clash Squad"),
  LONE_WOLF("Lone Wolf");

  companion object {
    fun fromRaw(raw: String): TournamentCategory =
      entries.firstOrNull { it.name == raw } ?: BATTLE_ROYALE
  }
}

enum class TournamentStatus(val label: String) {
  UPCOMING("Upcoming"),
  OPEN("Open"),
  LIVE("Live"),
  FULL("Full"),
  COMPLETED("Completed"),
  CANCELLED("Cancelled");

  companion object {
    fun fromRaw(raw: String): TournamentStatus =
      entries.firstOrNull { it.name == raw } ?: OPEN
  }
}

enum class DepositStatus(val label: String) {
  PENDING("Pending"),
  APPROVED("Approved"),
  REJECTED("Rejected");

  companion object {
    fun fromRaw(raw: String): DepositStatus =
      entries.firstOrNull { it.name == raw } ?: PENDING
  }
}

enum class WithdrawalStatus(val label: String) {
  PENDING("Pending"),
  PROCESSING("Processing"),
  SUCCESSFUL("Successful"),
  REJECTED("Rejected");

  companion object {
    fun fromRaw(raw: String): WithdrawalStatus =
      entries.firstOrNull { it.name == raw } ?: PENDING
  }
}

enum class TransactionType(val label: String) {
  DEPOSIT("Deposit"),
  WITHDRAWAL("Withdrawal"),
  ENTRY_FEE("Entry Fee"),
  WINNINGS("Winnings"),
  REFERRAL("Referral"),
  ADMIN_ADJUSTMENT("Admin Adjustment");

  companion object {
    fun fromRaw(raw: String): TransactionType =
      entries.firstOrNull { it.name == raw } ?: DEPOSIT
  }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val username: String = "",
  val email: String = "",
  val freeFireUid: String = "",
  val phone: String = "",
  val upiId: String = "",
  val referralCode: String = "",
  val referredBy: String? = null,
  val avatarUri: String? = null,
  val walletBalance: Double = 0.0,
  val promoBalance: Double = 0.0,
  val totalDeposits: Double = 0.0,
  val totalWithdrawals: Double = 0.0,
  val totalEarnings: Double = 0.0,
  val referralEarnings: Double = 0.0,
  val matchesPlayed: Long = 0L,
  val wins: Long = 0L,
  val kills: Long = 0L,
  val referralCount: Long = 0L,
  val bannedAccount: Boolean = false,
  val banReason: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UidRegistry(
  @DocumentId val id: String = "",
  val freeFireUid: String = "",
  val userId: String = "",
  val username: String = "",
  val bannedUid: Boolean = false,
  val banReason: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
  @DocumentId val id: String = "",
  val referrerUserId: String = "",
  val refereeUserId: String = "",
  val refereeUsername: String = "",
  val referralCode: String = "",
  val rewardAmount: Double = 5.0,
  val status: String = "credited",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
  @DocumentId val id: String = "",
  val adminUpiId: String = "",
  val adminUpiName: String = "CCCoinEarning",
  val bankDetails: String = "",
  val minDeposit: Double = 1.0,
  val maxDeposit: Double = 1000.0,
  val minWithdrawal: Double = 20.0,
  val maxWithdrawal: Double = 5000.0,
  val supportPhone: String = "7327027368",
  val whatsappSupportUrl: String = "https://wa.me/917327027368",
  val whatsappChannelUrl: String = "https://whatsapp.com/channel/0029VaCCCOIN",
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Tournament(
  @DocumentId val id: String = "",
  val title: String = "",
  val category: String = TournamentCategory.BATTLE_ROYALE.name,
  val mode: String = "Solo",
  val entryFee: Double = 20.0,
  val prizePool: Double = 0.0,
  val winnerReward: Double = 0.0,
  val perKillReward: Double = 0.0,
  val totalSlots: Long = 50L,
  val joinedCount: Long = 0L,
  val status: String = TournamentStatus.OPEN.name,
  val matchTimeMillis: Long = 0L,
  val mapName: String = "Bermuda",
  val rulesSummary: String = "",
  val roomPublished: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val categoryEnum: TournamentCategory get() = TournamentCategory.fromRaw(category)
  val statusEnum: TournamentStatus get() = TournamentStatus.fromRaw(status)
  val remainingSlots: Int get() = (totalSlots - joinedCount).coerceAtLeast(0L).toInt()
}

@Keep
@IgnoreExtraProperties
data class TournamentSlot(
  @DocumentId val id: String = "",
  val tournamentId: String = "",
  val userId: String = "",
  val username: String = "",
  val freeFireUid: String = "",
  val slotNumber: Long = 0L,
  val entryFee: Double = 0.0,
  @ServerTimestamp val joinedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoomCredentials(
  @DocumentId val id: String = "",
  val tournamentId: String = "",
  val roomId: String = "",
  val roomPassword: String = "",
  val notes: String = "",
  @ServerTimestamp val publishedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class JoinHistory(
  @DocumentId val id: String = "",
  val tournamentId: String = "",
  val tournamentTitle: String = "",
  val userId: String = "",
  val username: String = "",
  val freeFireUid: String = "",
  val slotNumber: Long = 0L,
  val entryFee: Double = 0.0,
  val status: String = "CONFIRMED",
  @ServerTimestamp val joinedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DepositRequest(
  @DocumentId val id: String = "",
  val userId: String = "",
  val username: String = "",
  val amount: Double = 0.0,
  val utrNumber: String = "",
  val adminUpiId: String = "",
  val upiUri: String = "",
  val status: String = DepositStatus.PENDING.name,
  val expiresAtMillis: Long = 0L,
  val adminNote: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val statusEnum: DepositStatus get() = DepositStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
  @DocumentId val id: String = "",
  val userId: String = "",
  val username: String = "",
  val upiId: String = "",
  val amount: Double = 0.0,
  val status: String = WithdrawalStatus.PENDING.name,
  val adminNote: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val statusEnum: WithdrawalStatus get() = WithdrawalStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
  @DocumentId val id: String = "",
  val userId: String = "",
  val type: String = TransactionType.DEPOSIT.name,
  val amount: Double = 0.0,
  val balanceType: String = "WALLET",
  val status: String = "PENDING",
  val description: String = "",
  val referenceId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  val typeEnum: TransactionType get() = TransactionType.fromRaw(type)
}

@Keep
@IgnoreExtraProperties
data class AuditLog(
  @DocumentId val id: String = "",
  val adminId: String = "",
  val adminEmail: String = "",
  val action: String = "",
  val targetUserId: String = "",
  val details: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Announcement(
  @DocumentId val id: String = "",
  val title: String = "",
  val message: String = "",
  val priority: String = "INFO",
  val active: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val message: String = "",
  val category: String = "SYSTEM",
  val readFlag: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
)
