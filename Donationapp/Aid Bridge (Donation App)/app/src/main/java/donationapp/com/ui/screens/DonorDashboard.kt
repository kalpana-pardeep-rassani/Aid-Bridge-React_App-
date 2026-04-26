package donationapp.com.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import donationapp.com.data.models.Donation
import donationapp.com.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ImpactChart(donations: List<Donation>) {
    val categories = donations.groupBy { it.category }
    val total = donations.sumOf { it.amount }
    
    if (total == 0.0) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(130.dp)) {
            var startAngle = 0f
            val colors = listOf(Color(0xFF1976D2), Color(0xFF2E7D32), Color(0xFFE65100), Color(0xFF673AB7))
            
            categories.entries.forEachIndexed { index, entry ->
                val sweepAngle = (entry.value.sumOf { it.amount } / total * 360).toFloat()
                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = 30f)
                )
                startAngle += sweepAngle
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Distribution", fontSize = 12.sp, color = Color.Gray)
            Text("${categories.size} Types", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorDashboard(navController: NavController, viewModel: MainViewModel) {
    val donations by viewModel.donations.collectAsState()
    val totalDonated = donations.sumOf { it.amount }
    var showDonationDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Donor Dashboard") },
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
                    containerColor = Color(0xFF1976D2),
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDonationDialog = true },
                icon = { Icon(Icons.Default.VolunteerActivism, null) },
                text = { Text("Donate Now") },
                containerColor = Color(0xFF1976D2),
                contentColor = Color.White
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Stats Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFBBDEFB))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Impact", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("$${String.format("%.2f", totalDonated)}", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Families Helped: ${donations.size}", fontSize = 14.sp)
                }
            }

            if (donations.isNotEmpty()) {
                ImpactChart(donations)
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }

            Text("Donation History", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(donations.reversed()) { donation ->
                    DonationItem(donation)
                }
            }
        }
    }

    if (showDonationDialog) {
        DonationDialog(
            onDismiss = { showDonationDialog = false },
            onDonate = { amount, category ->
                viewModel.donate(amount, category)
                showDonationDialog = false
            }
        )
    }
}

@Composable
fun DonationItem(donation: Donation) {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(donation.category, fontWeight = FontWeight.Bold)
                Text(sdf.format(Date(donation.date)), fontSize = 12.sp, color = Color.Gray)
            }
            Text("$${donation.amount}", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), fontSize = 18.sp)
        }
    }
}

@Composable
fun DonationDialog(onDismiss: () -> Unit, onDonate: (Double, String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    val categories = listOf("Food", "Medical", "Education")
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Make a Donation") },
        text = {
            Column {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount ($)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("25", "50", "100", "250").forEach { preset ->
                        OutlinedButton(
                            onClick = { amount = preset },
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("$$preset")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Select Category")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { 
                amount.toDoubleOrNull()?.let { onDonate(it, selectedCategory) }
            }) {
                Text("Donate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
