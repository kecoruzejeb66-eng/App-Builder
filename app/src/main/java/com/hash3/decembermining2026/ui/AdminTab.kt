package com.hash3.decembermining2026.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.decembermining2026.data.AdminSettings
import com.hash3.decembermining2026.data.KycSubmission
import com.hash3.decembermining2026.data.MiningRepository
import com.hash3.decembermining2026.data.UserProfile
import com.hash3.decembermining2026.ui.theme.LightCardBg
import com.hash3.decembermining2026.ui.theme.NavyText
import com.hash3.decembermining2026.ui.theme.RoyalBlue
import com.hash3.decembermining2026.ui.theme.SkyBlue
import com.hash3.decembermining2026.ui.theme.White
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AdminTab(
    token: String,
    adminSettings: AdminSettings,
    repository: MiningRepository,
    kycSubmissions: List<KycSubmission>,
    allProfiles: List<UserProfile>,
    onSettingsUpdated: (AdminSettings) -> Unit,
    onRefresh: () -> Unit
) {
    var dateSim by remember(adminSettings) { mutableStateOf(adminSettings.dateSimulation) }
    var dailyRateStr by remember(adminSettings) { mutableStateOf(adminSettings.dailyMiningRate.toString()) }
    var refBonusStr by remember(adminSettings) { mutableStateOf(adminSettings.referralBonus.toString()) }
    var kycWallet by remember(adminSettings) { mutableStateOf(adminSettings.adminKycWallet) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Admin Control Panel", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LightCardBg)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Date Simulation Mode", fontWeight = FontWeight.Bold, color = NavyText)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("real", "dec20", "dec25").forEach {
                                FilterChip(
                                    selected = dateSim == it,
                                    onClick = { dateSim = it },
                                    label = { Text(it.uppercase()) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = dailyRateStr,
                            onValueChange = { dailyRateStr = it },
                            label = { Text("Daily Mining Rate ($)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = refBonusStr,
                            onValueChange = { refBonusStr = it },
                            label = { Text("Referral Bonus ($)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = kycWallet,
                            onValueChange = { kycWallet = it },
                            label = { Text("Admin KYC Receiving Wallet Address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (message != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = message!!, color = SkyBlue, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                saving = true
                                scope.launch {
                                    val rate = dailyRateStr.toDoubleOrNull() ?: 2.50
                                    val bonus = refBonusStr.toDoubleOrNull() ?: 0.50
                                    val ok = repository.updateAdminSettings(token, dateSim, rate, bonus, kycWallet)
                                    saving = false
                                    if (ok) {
                                        message = "Settings updated successfully!"
                                        onSettingsUpdated(
                                            AdminSettings(
                                                id = adminSettings.id,
                                                dateSimulation = dateSim,
                                                dailyMiningRate = rate,
                                                referralBonus = bonus,
                                                adminKycWallet = kycWallet
                                            )
                                        )
                                    } else {
                                        message = "Failed to update settings."
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                        ) {
                            if (saving) {
                                CircularProgressIndicator(color = White, modifier = Modifier.size(20.dp))
                            } else {
                                Text(text = "Save Admin Settings")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "KYC Review Submissions (" + kycSubmissions.size + ")", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyText)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(kycSubmissions) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = LightCardBg)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "User: " + it.username + " (" + it.email + ")", fontWeight = FontWeight.Bold, color = RoyalBlue)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "NIN: " + it.ninNumber + " | Status: " + it.status.uppercase(), fontSize = 13.sp, color = NavyText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Wallet: " + it.walletAddress, fontSize = 12.sp, color = SkyBlue)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Tx: " + it.txSignature, fontSize = 11.sp, color = NavyText)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        repository.updateKycStatus(token, it.id, "approved")
                                        onRefresh()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
                            ) {
                                Text(text = "Approve")
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        repository.updateKycStatus(token, it.id, "rejected")
                                        onRefresh()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text(text = "Reject")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "All Registered Users (" + allProfiles.size + ")", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyText)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(allProfiles) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = LightCardBg)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = it.username + " (" + it.userId + ")", fontWeight = FontWeight.Bold, color = NavyText)
                            Text(text = "Code: " + it.referralCode, fontSize = 12.sp, color = SkyBlue)
                        }
                        Text(text = "$" + String.format(Locale.US, "%.2f", it.balance), fontWeight = FontWeight.Bold, color = RoyalBlue)
                    }
                }
            }
        }
    }
}
