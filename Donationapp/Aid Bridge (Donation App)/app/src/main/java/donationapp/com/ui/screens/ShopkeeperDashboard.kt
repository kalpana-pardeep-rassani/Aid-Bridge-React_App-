package donationapp.com.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import donationapp.com.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopkeeperDashboard(navController: NavController, viewModel: MainViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    var showScanner by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Sales", "Inventory", "Payments")

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Shopkeeper Portal") },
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
                        containerColor = Color(0xFFE65100),
                        titleContentColor = Color.White
                    )
                )
                TabRow(selectedTabIndex = selectedTab, containerColor = Color(0xFFE65100), contentColor = Color.White) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, color = Color.White) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showScanner = true },
                icon = { Icon(Icons.Default.QrCodeScanner, null) },
                text = { Text("Scan Voucher") },
                containerColor = Color(0xFFE65100),
                contentColor = Color.White
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    Text("Today's Transactions", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    if (transactions.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No transactions yet", color = Color.Gray)
                        }
                    } else {
                        LazyColumn {
                            items(transactions.reversed()) { transaction ->
                                TransactionItem(transaction)
                            }
                        }
                    }
                }
                1 -> {
                    Text("Stock Management", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    // Mock Inventory
                    listOf("Flour (10kg)", "Cooking Oil (5L)", "Pulses (2kg)", "Rice (5kg)").forEach { item ->
                        ListItem(headlineContent = { Text(item) }, trailingContent = { Text("In Stock", color = Color(0xFF2E7D32)) })
                    }
                }
                2 -> {
                    Text("Reimbursement Status", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Pending Payment: $450.00", fontWeight = FontWeight.Bold)
                            Text("Last Payout: $1,200.00 on 20th Oct", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }

    if (showScanner) {
        CameraScanner(
            onResult = { result ->
                viewModel.processTransaction(result, 25.0) // Mock deduction
                showScanner = false
            },
            onDismiss = { showScanner = false }
        )
    }
}

@Composable
fun TransactionItem(transaction: donationapp.com.data.models.Transaction) {
    val sdf = SimpleDateFormat("HH:mm, dd MMM", Locale.getDefault())
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Voucher ID: ${transaction.voucherId.take(8)}...", fontWeight = FontWeight.Bold)
                Text(sdf.format(Date(transaction.timestamp)), fontSize = 12.sp, color = Color.Gray)
            }
            Text("-$${transaction.amount}", color = Color.Red, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ScannerMockDialog(onDismiss: () -> Unit, onScan: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scan Voucher QR") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Align the QR code within the frame")
                Spacer(modifier = Modifier.height(20.dp))
                // Mock Scanner Area
                Surface(
                    modifier = Modifier.size(200.dp),
                    color = Color.Black,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("[ CAMERA VIEW ]", color = Color.White)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onScan("MOCK_QR_DATA") }) {
                Text("Simulate Scan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
