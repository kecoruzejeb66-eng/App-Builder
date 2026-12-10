package com.hash3.decembermining2026.data

import android.content.Context
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

class MiningRepository(private val context: Context) {
    companion object {
        private const val PREFS_NAME = "december_mining_prefs"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "auth_user_id"
    }

    fun saveSession(token: String, userId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_TOKEN, token).putString(KEY_USER_ID, userId).apply()
    }

    fun getSavedToken(): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_TOKEN, null)
    }

    fun getSavedUserId(): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_USER_ID, null)
    }

    fun clearSession() {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_TOKEN).remove(KEY_USER_ID).apply()
    }

    suspend fun registerNewUser(email: String, pass: String, username: String, refCode: String?): Result<String> = withContext(Dispatchers.IO) {
        try {
            val regRes = Hash3Database.register(email, pass)
            if (regRes.has("error")) {
                return@withContext Result.failure(Exception(regRes.get("error").asString))
            }
            val msg = if (regRes.has("message")) regRes.get("message").asString else "Registration successful! Please check your email and log in."
            Result.success(msg)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginAndEnsureProfile(email: String, pass: String, providedRefCode: String?): Result<Pair<String, UserProfile>> = withContext(Dispatchers.IO) {
        try {
            val loginRes = Hash3Database.login(email, pass)
            if (loginRes.has("error")) {
                return@withContext Result.failure(Exception(loginRes.get("error").asString))
            }
            val token = loginRes.get("token").asString
            val userId = loginRes.get("userId").asString
            saveSession(token, userId)

            val profilesList = Hash3Database.list(token, "profiles", 100, 0)
            var myProfile: UserProfile? = null
            val records = profilesList.getAsJsonArray("records")
            for (i in 0 until records.size()) {
                val rec = records.get(i).asJsonObject
                val data = rec.getAsJsonObject("data")
                if (data.get("userId").asString == userId || rec.get("user_id").asString == userId) {
                    val isAdmin = email.lowercase() == "kecoruzejeb66@gmail.com" || (data.has("isAdmin") && data.get("isAdmin").asBoolean)
                    myProfile = UserProfile(
                        id = rec.get("id").asString,
                        userId = data.get("userId").asString,
                        username = data.get("username").asString,
                        email = email,
                        referralCode = data.get("referralCode").asString,
                        referredBy = if (data.has("referredBy") && !data.get("referredBy").isJsonNull) data.get("referredBy").asString else null,
                        balance = data.get("balance").asDouble,
                        totalMined = data.get("totalMined").asDouble,
                        isAdmin = isAdmin,
                        createdAt = rec.get("created_at").asString
                    )
                    break
                }
            }

            if (myProfile == null) {
                val randCode = String.format("%06d", Random.nextInt(100000, 999999))
                val dmId = "DM26-" + String.format("%04d", Random.nextInt(1000, 9999))
                val isAdmin = email.lowercase() == "kecoruzejeb66@gmail.com"
                
                val initialBalance = 10.0
                var validRef: String? = null

                if (!providedRefCode.isNullOrBlank()) {
                    for (i in 0 until records.size()) {
                        val rec = records.get(i).asJsonObject
                        val data = rec.getAsJsonObject("data")
                        val code = data.get("referralCode").asString
                        if (code == providedRefCode.trim()) {
                            validRef = data.get("userId").asString
                            val refProfileId = rec.get("id").asString
                            val refCurrentBal = data.get("balance").asDouble
                            val refUpdateObj = JsonObject().apply {
                                addProperty("userId", data.get("userId").asString)
                                addProperty("username", data.get("username").asString)
                                addProperty("referralCode", code)
                                addProperty("referredBy", if(data.has("referredBy") && !data.get("referredBy").isJsonNull) data.get("referredBy").asString else "")
                                addProperty("balance", refCurrentBal + 0.50)
                                addProperty("totalMined", data.get("totalMined").asDouble)
                                addProperty("isAdmin", data.get("isAdmin").asBoolean)
                            }
                            Hash3Database.update(token, "profiles", refProfileId, refUpdateObj)
                            break
                        }
                    }
                }

                val newObj = JsonObject().apply {
                    addProperty("userId", dmId)
                    addProperty("username", email.substringBefore("@"))
                    addProperty("referralCode", randCode)
                    addProperty("referredBy", validRef ?: "")
                    addProperty("balance", initialBalance)
                    addProperty("totalMined", 0.0)
                    addProperty("isAdmin", isAdmin)
                }
                val createRes = Hash3Database.create(token, "profiles", newObj)
                val createdRec = createRes.getAsJsonObject("record")
                val recId = createdRec.get("id").asString
                myProfile = UserProfile(
                    id = recId,
                    userId = dmId,
                    username = email.substringBefore("@"),
                    email = email,
                    referralCode = randCode,
                    referredBy = validRef,
                    balance = initialBalance,
                    totalMined = 0.0,
                    isAdmin = isAdmin,
                    createdAt = createdRec.get("created_at").asString
                )
            }

            Result.success(Pair(token, myProfile))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProfile(token: String, userId: String): UserProfile? = withContext(Dispatchers.IO) {
        try {
            val res = Hash3Database.list(token, "profiles", 100, 0)
            val records = res.getAsJsonArray("records")
            for (i in 0 until records.size()) {
                val rec = records.get(i).asJsonObject
                val data = rec.getAsJsonObject("data")
                val uId = data.get("userId").asString
                if (uId == userId) {
                    val email = "user@december.com"
                    val isAdmin = (data.has("isAdmin") && data.get("isAdmin").asBoolean)
                    return@withContext UserProfile(
                        id = rec.get("id").asString,
                        userId = uId,
                        username = data.get("username").asString,
                        email = email,
                        referralCode = data.get("referralCode").asString,
                        referredBy = if (data.has("referredBy") && !data.get("referredBy").isJsonNull) data.get("referredBy").asString else null,
                        balance = data.get("balance").asDouble,
                        totalMined = data.get("totalMined").asDouble,
                        isAdmin = isAdmin,
                        createdAt = rec.get("created_at").asString
                    )
                }
            }
        } catch (_: Exception) {}
        null
    }

    suspend fun getAllProfiles(token: String): List<UserProfile> = withContext(Dispatchers.IO) {
        val list = mutableListOf<UserProfile>()
        try {
            val res = Hash3Database.list(token, "profiles", 200, 0)
            val records = res.getAsJsonArray("records")
            for (i in 0 until records.size()) {
                val rec = records.get(i).asJsonObject
                val data = rec.getAsJsonObject("data")
                list.add(
                    UserProfile(
                        id = rec.get("id").asString,
                        userId = data.get("userId").asString,
                        username = data.get("username").asString,
                        email = "user@december.com",
                        referralCode = data.get("referralCode").asString,
                        referredBy = if (data.has("referredBy") && !data.get("referredBy").isJsonNull) data.get("referredBy").asString else null,
                        balance = data.get("balance").asDouble,
                        totalMined = data.get("totalMined").asDouble,
                        isAdmin = data.has("isAdmin") && data.get("isAdmin").asBoolean,
                        createdAt = rec.get("created_at").asString
                    )
                )
            }
        } catch (_: Exception) {}
        list
    }

    suspend fun getAdminSettings(token: String): AdminSettings = withContext(Dispatchers.IO) {
        try {
            val res = Hash3Database.list(token, "admin_settings", 10, 0)
            val records = res.getAsJsonArray("records")
            if (records.size() > 0) {
                val rec = records.get(0).asJsonObject
                val data = rec.getAsJsonObject("data")
                return@withContext AdminSettings(
                    id = rec.get("id").asString,
                    dateSimulation = data.get("dateSimulation").asString,
                    dailyMiningRate = data.get("dailyMiningRate").asDouble,
                    referralBonus = data.get("referralBonus").asDouble,
                    adminKycWallet = if (data.has("adminKycWallet")) data.get("adminKycWallet").asString else ""
                )
            }
        } catch (_: Exception) {}

        AdminSettings(id = "", dateSimulation = "real", dailyMiningRate = 2.50, referralBonus = 0.50, adminKycWallet = "")
    }

    suspend fun updateAdminSettings(token: String, dateSim: String, rate: Double, refBonus: Double, kycWallet: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val res = Hash3Database.list(token, "admin_settings", 10, 0)
            val records = res.getAsJsonArray("records")
            val obj = JsonObject().apply {
                addProperty("dateSimulation", dateSim)
                addProperty("dailyMiningRate", rate)
                addProperty("referralBonus", refBonus)
                addProperty("adminKycWallet", kycWallet)
            }
            if (records.size() > 0) {
                val recId = records.get(0).asJsonObject.get("id").asString
                Hash3Database.update(token, "admin_settings", recId, obj)
            } else {
                Hash3Database.create(token, "admin_settings", obj)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun mineToday(token: String, profile: UserProfile, dateKey: String, rate: Double): Result<Double> = withContext(Dispatchers.IO) {
        try {
            val sessionsRes = Hash3Database.list(token, "mining_sessions", 200, 0)
            val records = sessionsRes.getAsJsonArray("records")
            for (i in 0 until records.size()) {
                val rec = records.get(i).asJsonObject
                val data = rec.getAsJsonObject("data")
                if (data.get("userId").asString == profile.userId && data.get("dateKey").asString == dateKey) {
                    return@withContext Result.failure(Exception("You have already mined for $dateKey!"))
                }
            }

            val sessionObj = JsonObject().apply {
                addProperty("userId", profile.userId)
                addProperty("dateKey", dateKey)
                addProperty("minedAmount", rate)
                addProperty("timestamp", System.currentTimeMillis())
            }
            Hash3Database.create(token, "mining_sessions", sessionObj)

            val newBalance = profile.balance + rate
            val newTotalMined = profile.totalMined + rate
            val updateObj = JsonObject().apply {
                addProperty("userId", profile.userId)
                addProperty("username", profile.username)
                addProperty("referralCode", profile.referralCode)
                addProperty("referredBy", profile.referredBy ?: "")
                addProperty("balance", newBalance)
                addProperty("totalMined", newTotalMined)
                addProperty("isAdmin", profile.isAdmin)
            }
            Hash3Database.update(token, "profiles", profile.id, updateObj)

            Result.success(rate)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyMiningSessions(token: String, userId: String): List<MiningSessionRecord> = withContext(Dispatchers.IO) {
        val list = mutableListOf<MiningSessionRecord>()
        try {
            val res = Hash3Database.list(token, "mining_sessions", 100, 0)
            val records = res.getAsJsonArray("records")
            for (i in 0 until records.size()) {
                val rec = records.get(i).asJsonObject
                val data = rec.getAsJsonObject("data")
                if (data.get("userId").asString == userId) {
                    list.add(
                        MiningSessionRecord(
                            id = rec.get("id").asString,
                            userId = userId,
                            dateKey = data.get("dateKey").asString,
                            minedAmount = data.get("minedAmount").asDouble,
                            timestamp = data.get("timestamp").asLong
                        )
                    )
                }
            }
        } catch (_: Exception) {}
        list.sortedByDescending { it.timestamp }
    }

    suspend fun submitKyc(token: String, userId: String, username: String, email: String, nin: String, wallet: String, crypto: String, txSig: String, frontUri: String, backUri: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val obj = JsonObject().apply {
                addProperty("userId", userId)
                addProperty("username", username)
                addProperty("email", email)
                addProperty("ninNumber", nin)
                addProperty("walletAddress", wallet)
                addProperty("selectedCrypto", crypto)
                addProperty("txSignature", txSig)
                addProperty("status", "pending")
                addProperty("frontImageUri", frontUri)
                addProperty("backImageUri", backUri)
                addProperty("timestamp", System.currentTimeMillis())
            }
            Hash3Database.create(token, "kyc_submissions", obj)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getKycSubmissions(token: String): List<KycSubmission> = withContext(Dispatchers.IO) {
        val list = mutableListOf<KycSubmission>()
        try {
            val res = Hash3Database.list(token, "kyc_submissions", 200, 0)
            val records = res.getAsJsonArray("records")
            for (i in 0 until records.size()) {
                val rec = records.get(i).asJsonObject
                val data = rec.getAsJsonObject("data")
                list.add(
                    KycSubmission(
                        id = rec.get("id").asString,
                        userId = data.get("userId").asString,
                        username = data.get("username").asString,
                        email = data.get("email").asString,
                        ninNumber = data.get("ninNumber").asString,
                        walletAddress = data.get("walletAddress").asString,
                        selectedCrypto = if (data.has("selectedCrypto")) data.get("selectedCrypto").asString else "USDT",
                        txSignature = data.get("txSignature").asString,
                        status = data.get("status").asString,
                        frontImageUri = data.get("frontImageUri").asString,
                        backImageUri = data.get("backImageUri").asString,
                        timestamp = data.get("timestamp").asLong
                    )
                )
            }
        } catch (_: Exception) {}
        list.sortedByDescending { it.timestamp }
    }

    suspend fun updateKycStatus(token: String, submissionId: String, status: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val res = Hash3Database.get(token, "kyc_submissions", submissionId)
            val data = res.getAsJsonObject("data")
            data.addProperty("status", status)
            Hash3Database.update(token, "kyc_submissions", submissionId, data)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getTasks(token: String): List<MiningTask> = withContext(Dispatchers.IO) {
        val list = mutableListOf<MiningTask>()
        try {
            val res = Hash3Database.list(token, "tasks", 50, 0)
            val records = res.getAsJsonArray("records")
            for (i in 0 until records.size()) {
                val rec = records.get(i).asJsonObject
                val data = rec.getAsJsonObject("data")
                list.add(
                    MiningTask(
                        id = rec.get("id").asString,
                        title = data.get("title").asString,
                        description = data.get("description").asString,
                        rewardAmount = data.get("rewardAmount").asDouble,
                        completed = data.get("completed").asBoolean
                    )
                )
            }
        } catch (_: Exception) {}
        if (list.isEmpty()) {
            list.add(MiningTask("1", "Join Telegram Community", "Join our official Dec 2026 channel", 5.0, false))
            list.add(MiningTask("2", "Follow X (Twitter)", "Follow @DecemberMining2026", 3.0, false))
            list.add(MiningTask("3", "Invite 3 Friends", "Share your referral code with friends", 10.0, false))
        }
        list
    }
}
