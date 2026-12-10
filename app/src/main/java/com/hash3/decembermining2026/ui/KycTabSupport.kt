package com.hash3.decembermining2026.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.decembermining2026.data.AdminSettings
import com.hash3.decembermining2026.data.MiningRepository
import com.hash3.decembermining2026.data.UserProfile
import com.hash3.decembermining2026.ui.theme.NavyText
import com.hash3.decembermining2026.ui.theme.RoyalBlue
import com.hash3.decembermining2026.ui.theme.SkyBlue
import com.hash3.decembermining2026.ui.theme.White
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun KycSubmissionSection(
    token: String,
    profile: UserProfile,
    adminSettings: AdminSettings,
    selectedCrypto: String,
    walletAddress: String,
    onSubmitted: () -> Unit
) {
    var ninNumber by remember { mutableStateOf("") }
    var frontUri by remember { mutableStateOf("content://media/front_nin.jpg") }
    var backUri by remember { mutableStateOf("content://media/back_nin.jpg") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var successMsg by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val repository = MiningRepository(androidx.compose.ui.platform.LocalContext.current)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Step 3: Pay $1.00 " + selectedCrypto + " Fee to Admin Receiving Address", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NavyText)
        Spacer(modifier = Modifier.height(4.dp))
        if (adminSettings.adminKycWallet.isNotBlank()) {
            Text(text = "Admin Receiving Address: " + adminSettings.adminKycWallet, fontSize = 11.sp, color = SkyBlue)
        } else {
            Text(text = "Admin Receiving Address not set yet. Proceed with mock TX approval.", fontSize = 11.sp, color = RoyalBlue)
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = ninNumber,
            onValueChange = { if (it.length <= 11) ninNumber = it },
            label = { Text("11-Digit NIN") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "NIN Front & Back Images Attached", fontSize = 13.sp, color = NavyText)
        Spacer(modifier = Modifier.height(16.dp))

        if (errorMsg != null) {
            Text(text = errorMsg!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))
        }
        if (successMsg != null) {
            Text(text = successMsg!!, color = SkyBlue, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                if (ninNumber.length != 11) {
                    errorMsg = "Please enter a valid 11-digit NIN"
                    return@Button
                }
                loading = true
                errorMsg = null
                scope.launch {
                    val mockTxSig = selectedCrypto + "-TX-" + UUID.randomUUID().toString().take(10)
                    val res = repository.submitKyc(token, profile.userId, profile.username, profile.email, ninNumber, walletAddress, selectedCrypto, mockTxSig, frontUri, backUri)
                    loading = false
                    res.fold(
                        onSuccess = {
                            successMsg = "KYC submitted successfully with $1 " + selectedCrypto + " fee payment!"
                            onSubmitted()
                        },
                        onFailure = { err ->
                            errorMsg = err.localizedMessage ?: "Submission failed"
                        }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
            enabled = !loading
        ) {
            if (loading) {
                CircularProgressIndicator(color = White, modifier = Modifier.size(24.dp))
            } else {
                Text(text = "Submit KYC ($1 " + selectedCrypto + " Fee Paid)", fontWeight = FontWeight.Bold)
            }
        }
    }
}
