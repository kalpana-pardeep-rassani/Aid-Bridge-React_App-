package donationapp.com.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import donationapp.com.data.models.User
import donationapp.com.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(navController: NavController, viewModel: MainViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val totalAid = transactions.sumOf { it.amount }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Console") },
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
                    containerColor = Color(0xFF673AB7),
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
            // Stats Section
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Total Aid", "$${String.format("%.2f", totalAid)}", Modifier.weight(1f), Color(0xFFD1C4E9))
                StatCard("Total Users", "${allUsers.size}", Modifier.weight(1f), Color(0xFFC8E6C9))
            }

            Spacer(modifier = Modifier.height(24.dp))

            var selectedTab by remember { mutableIntStateOf(0) }
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Approvals") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Donations") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Transactions") })
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> {
                    Text("Pending User Verification", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    val pendingUsers = allUsers.filter { !it.isApproved && it.role != donationapp.com.data.models.UserRole.ADMIN }
                    if (pendingUsers.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No pending approvals", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(pendingUsers) { user ->
                                UserApprovalItem(user) { approved ->
                                    viewModel.updateUserStatus(user.id, approved)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val donations by viewModel.donations.collectAsState()
                    Text("All Donations", fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(donations) { donation ->
                            ListItem(
                                headlineContent = { Text("Amount: $${donation.amount}") },
                                supportingContent = { Text("Category: ${donation.category}") }
                            )
                            HorizontalDivider()
                        }
                    }
                }
                2 -> {
                    Text("Global Transactions", fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(transactions) { transaction ->
                            AdminTransactionItem(transaction)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Fraud Alerts", fontWeight = FontWeight.SemiBold, color = Color.Red)
            FraudAlertItem("Multiple scans detected for Voucher #8821")
        }
    }
}

@Composable
fun UserApprovalItem(user: User, onStatusChange: (Boolean) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        ListItem(
            headlineContent = { Text(user.name) },
            supportingContent = { Text("${user.email} (${user.role})") },
            trailingContent = { 
                Row {
                    TextButton(onClick = { onStatusChange(false) }) { Text("Reject", color = Color.Red) }
                    Button(onClick = { onStatusChange(true) }) { Text("Approve") }
                }
            }
        )
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier, color: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 14.sp)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdminTransactionItem(transaction: donationapp.com.data.models.Transaction) {
    ListItem(
        headlineContent = { Text("Voucher: ${transaction.voucherId.take(8)}") },
        supportingContent = { Text("Shop: ${transaction.shopId}") },
        trailingContent = { Text("$${transaction.amount}", fontWeight = FontWeight.Bold) }
    )
    HorizontalDivider()
}

@Composable
fun FraudAlertItem(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
            Spacer(modifier = Modifier.width(12.dp))
            Text(message, fontSize = 14.sp)
        }
    }
}
