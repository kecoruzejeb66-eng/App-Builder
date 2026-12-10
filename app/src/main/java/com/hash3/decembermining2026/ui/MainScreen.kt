package com.hash3.decembermining2026.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.decembermining2026.data.AdminSettings
import com.hash3.decembermining2026.data.KycSubmission
import com.hash3.decembermining2026.data.MiningRepository
import com.hash3.decembermining2026.data.MiningSessionRecord
import com.hash3.decembermining2026.data.MiningTask
import com.hash3.decembermining2026.data.UserProfile
import com.hash3.decembermining2026.ui.theme.LightCardBg
import com.hash3.decembermining2026.ui.theme.NavyText
import com.hash3.decembermining2026.ui.theme.RoyalBlue
import com.hash3.decembermining2026.ui.theme.SkyBlue
import com.hash3.decembermining2026.ui.theme.White
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    token: String,
    initialProfile: UserProfile,
    repository: MiningRepository,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var profile by remember { mutableStateOf(initialProfile) }
    var adminSettings by remember { mutableStateOf(AdminSettings("", "real", 2.50, 0.50, "")) }
    var sessions by remember { mutableStateOf<List<MiningSessionRecord>>(emptyList()) }
    var kycSubmissions by remember { mutableStateOf<List<KycSubmission>>(emptyList()) }
    var allProfiles by remember { mutableStateOf<List<UserProfile>>(emptyList()) }
    var tasks by remember { mutableStateOf<List<MiningTask>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var actionMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    val activeDateKey = remember(adminSettings.dateSimulation) {
        when (adminSettings.dateSimulation) {
            "dec20" -> "2026-12-20"
            "dec25" -> "2026-12-25"
            else -> {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                sdf.format(Date())
            }
        }
    }

    val refreshData: () -> Unit = {
        scope.launch {
            val p = repository.getProfile(token, profile.userId)
            if (p != null) profile = p
            val s = repository.getAdminSettings(token)
            adminSettings = s
            val sess = repository.getMyMiningSessions(token, profile.userId)
            sessions = sess
            kycSubmissions = repository.getKycSubmissions(token)
            allProfiles = repository.getAllProfiles(token)
            tasks = repository.getTasks(token)
        }
    }

    LaunchedEffect(Unit) {
        refreshData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("December Mining 2026", color = White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoyalBlue)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = LightCardBg) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Mining") },
                    label = { Text("Mining") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.List, contentDescription = "Tasks") },
                    label = { Text("Tasks") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "KYC") },
                    label = { Text("KYC") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
                if (profile.isAdmin) {
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Admin") },
                        label = { Text("Admin") }
                    )
                }
            }
        }
    ) { paddingVals ->
        Box(modifier = Modifier.padding(paddingVals).fillMaxSize().background(White)) {
            when (selectedTab) {
                0 -> MiningTab(
                    profile = profile,
                    adminSettings = adminSettings,
                    activeDateKey = activeDateKey,
                    sessions = sessions,
                    loading = loading,
                    actionMessage = actionMessage,
                    onMineClick = {
                        loading = true
                        actionMessage = null
                        scope.launch {
                            val res = repository.mineToday(token, profile, activeDateKey, adminSettings.dailyMiningRate)
                            loading = false
                            res.fold(
                                onSuccess = { amt ->
                                    actionMessage = "Successfully mined $" + amt + " USD for " + activeDateKey
                                    refreshData()
                                },
                                onFailure = { err ->
                                    actionMessage = err.localizedMessage ?: "Mining failed"
                                }
                            )
                        }
                    }
                )
                1 -> TasksTab(tasks = tasks)
                2 -> KycTab(
                    token = token,
                    profile = profile,
                    adminSettings = adminSettings,
                    activeDateKey = activeDateKey,
                    repository = repository,
                    kycSubmissions = kycSubmissions,
                    onKycSubmitted = { refreshData() }
                )
                3 -> ProfileTab(profile = profile, onLogout = onLogout)
                4 -> AdminTab(
                    token = token,
                    adminSettings = adminSettings,
                    repository = repository,
                    kycSubmissions = kycSubmissions,
                    allProfiles = allProfiles,
                    onSettingsUpdated = { updated ->
                        adminSettings = updated
                        refreshData()
                    },
                    onRefresh = { refreshData() }
                )
            }
        }
    }
}

@Composable
fun MiningTab(
    profile: UserProfile,
    adminSettings: AdminSettings,
    activeDateKey: String,
    sessions: List<MiningSessionRecord>,
    loading: Boolean,
    actionMessage: String?,
    onMineClick: () -> Unit
) {
    val alreadyMinedToday = sessions.any { it.dateKey == activeDateKey }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = LightCardBg)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "User ID: " + profile.userId, fontSize = 13.sp, color = RoyalBlue, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Available Balance", fontSize = 14.sp, color = NavyText)
                Text(text = "$" + String.format(Locale.US, "%.2f", profile.balance), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Total Mined: $" + String.format(Locale.US, "%.2f", profile.totalMined), fontSize = 13.sp, color = NavyText)
                    Text(text = "Referral Code: " + profile.referralCode, fontSize = 13.sp, color = SkyBlue, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "December 2026 Mining Station", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyText)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Active Date Mode: " + adminSettings.dateSimulation.uppercase() + " (Date: " + activeDateKey + ")", fontSize = 13.sp, color = SkyBlue)
        Spacer(modifier = Modifier.height(16.dp))

        if (actionMessage != null) {
            Text(text = actionMessage, color = RoyalBlue, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = onMineClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
            enabled = !loading && !alreadyMinedToday
        ) {
            if (loading) {
                CircularProgressIndicator(color = White, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = if (alreadyMinedToday) "Already Mined for " + activeDateKey else "Start Mining ($" + adminSettings.dailyMiningRate + ")",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Mining History", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyText)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(sessions) { session ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = LightCardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Date: " + session.dateKey, fontWeight = FontWeight.Bold, color = NavyText)
                            Text(text = "Session Completed", fontSize = 12.sp, color = RoyalBlue)
                        }
                        Text(text = "+$$ " + String.format(Locale.US, "%.2f", session.minedAmount), fontWeight = FontWeight.Bold, color = SkyBlue)
                    }
                }
            }
        }
    }
}

@Composable
fun TasksTab(tasks: List<MiningTask>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "December Tasks & Bounties", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Complete tasks to earn bonus rewards.", fontSize = 13.sp, color = NavyText)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(tasks) { task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = LightCardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = task.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyText)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = task.description, fontSize = 13.sp, color = NavyText)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
                        ) {
                            Text(text = "+$$ " + task.rewardAmount, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KycTab(
    token: String,
    profile: UserProfile,
    adminSettings: AdminSettings,
    activeDateKey: String,
    repository: MiningRepository,
    kycSubmissions: List<KycSubmission>,
    onKycSubmitted: () -> Unit
) {
    val context = LocalContext.current
    val mySub = kycSubmissions.find { it.userId == profile.userId }
    val isKycUnlocked = adminSettings.dateSimulation == "dec20" || adminSettings.dateSimulation == "dec25" || activeDateKey >= "2026-12-20"

    var selectedCrypto by remember { mutableStateOf("USDT") }
    var walletAddress by remember { mutableStateOf("") }
    var walletConnected by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "User KYC Verification", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
        Spacer(modifier = Modifier.height(8.dp))

        if (!isKycUnlocked) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LightCardBg)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "KYC Unlocks on December 20, 2026", fontWeight = FontWeight.Bold, color = RoyalBlue)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Current Date Mode: " + adminSettings.dateSimulation.uppercase(), fontSize = 13.sp, color = NavyText)
                }
            }
        } else if (mySub != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LightCardBg)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "KYC Status: " + mySub.status.uppercase(), fontWeight = FontWeight.Bold, color = if (mySub.status == "approved") SkyBlue else RoyalBlue)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Selected Currency: " + mySub.selectedCrypto, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SkyBlue)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "NIN: " + mySub.ninNumber, fontSize = 14.sp, color = NavyText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Wallet: " + mySub.walletAddress, fontSize = 12.sp, color = NavyText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Tx Hash: " + mySub.txSignature, fontSize = 11.sp, color = NavyText)
                }
            }
        } else {
            Text(text = "Step 1: Select Verification Currency", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NavyText)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("USDT", "BNB", "TRX", "TON").forEach {
                    FilterChip(
                        selected = selectedCrypto == it,
                        onClick = { selectedCrypto = it },
                        label = { Text(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Step 2: Connect Crypto Wallet", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NavyText)
            Spacer(modifier = Modifier.height(8.dp))

            if (!walletConnected) {
                Button(
                    onClick = {
                        try {
                            val intent = context.packageManager.getLaunchIntentForPackage("com.wallet.crypto.trustapp")
                            if (intent != null) {
                                context.startActivity(intent)
                            } else {
                                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://trustwallet.com"))
                                context.startActivity(browserIntent)
                            }
                        } catch (_: Exception) {}

                        walletAddress = when (selectedCrypto) {
                            "BNB" -> "0x71C...38A2 (BNB Chain)"
                            "TRX" -> "TN7x...9Kp4 (TronLink)"
                            "TON" -> "EQD4...8f1c (TonKeeper)"
                            else -> "0x9A2...4B1C (Web3 Wallet)"
                        }
                        walletConnected = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
                ) {
                    Text(text = "Connect Crypto Wallet")
                }
            } else {
                Text(text = "Connected: " + walletAddress, fontSize = 13.sp, color = SkyBlue, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(16.dp))
                KycSubmissionSection(
                    token = token,
                    profile = profile,
                    adminSettings = adminSettings,
                    selectedCrypto = selectedCrypto,
                    walletAddress = walletAddress,
                    onSubmitted = onKycSubmitted
                )
            }
        }
    }
}
