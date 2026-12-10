package com.hash3.decembermining2026.data

data class UserProfile(
    val id: String,
    val userId: String,
    val username: String,
    val email: String,
    val referralCode: String,
    val referredBy: String?,
    val balance: Double,
    val totalMined: Double,
    val isAdmin: Boolean,
    val createdAt: String
)

data class MiningSessionRecord(
    val id: String,
    val userId: String,
    val dateKey: String,
    val minedAmount: Double,
    val timestamp: Long
)

data class AdminSettings(
    val id: String,
    val dateSimulation: String,
    val dailyMiningRate: Double,
    val referralBonus: Double,
    val adminKycWallet: String
)

data class KycSubmission(
    val id: String,
    val userId: String,
    val username: String,
    val email: String,
    val ninNumber: String,
    val walletAddress: String,
    val selectedCrypto: String,
    val txSignature: String,
    val status: String, // "pending", "approved", "rejected"
    val frontImageUri: String,
    val backImageUri: String,
    val timestamp: Long
)

data class MiningTask(
    val id: String,
    val title: String,
    val description: String,
    val rewardAmount: Double,
    val completed: Boolean
)
