package donationapp.com.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import donationapp.com.data.models.Voucher
import donationapp.com.utils.QRUtils
import donationapp.com.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeneficiaryDashboard(navController: NavController, viewModel: MainViewModel) {
    val vouchers by viewModel.vouchers.collectAsState()
    val totalBalance = vouchers.sumOf { it.remainingAmount }
    var selectedVoucher by remember { mutableStateOf<Voucher?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Vouchers") },
                actions = {
                    IconButton(onClick = { 
                        viewModel.logout()
                        navController.navigate(donationapp.com.navigation.Screen.Login.route) {
                            popUpTo(0)
                        }
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFC8E6C9))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Balance", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("$${String.format("%.2f", totalBalance)}", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Active Vouchers", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(vouchers) { voucher ->
                    VoucherItem(voucher) {
                        selectedVoucher = voucher
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Nearby Authorized Shops", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("• Al-Madina Grocery (0.5 km)", fontSize = 14.sp)
                    Text("• City Pharma (1.2 km)", fontSize = 14.sp)
                    Text("• Allied Book Center (2.0 km)", fontSize = 14.sp)
                }
            }
        }
    }

    if (selectedVoucher != null) {
        QRCodeDialog(voucher = selectedVoucher!!, onDismiss = { selectedVoucher = null })
    }
}

@Composable
fun VoucherItem(voucher: Voucher, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(voucher.category, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Remaining: $${voucher.remainingAmount}", color = Color.Gray)
            }
            Icon(Icons.Default.QrCode, contentDescription = "Show QR", modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun QRCodeDialog(voucher: Voucher, onDismiss: () -> Unit) {
    val qrBitmap = remember(voucher.qrCodeData) {
        QRUtils.generateQRCode(voucher.qrCodeData)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Voucher QR Code") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                qrBitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "QR Code",
                        modifier = Modifier.size(200.dp)
                    )
                } ?: Text("Error generating QR code")

                Spacer(modifier = Modifier.height(16.dp))
                Text("Category: ${voucher.category}", fontWeight = FontWeight.Bold)
                Text("Code: ${voucher.qrCodeData}", fontSize = 12.sp, color = Color.Gray)
                Text("Show this to the shopkeeper", fontSize = 12.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
