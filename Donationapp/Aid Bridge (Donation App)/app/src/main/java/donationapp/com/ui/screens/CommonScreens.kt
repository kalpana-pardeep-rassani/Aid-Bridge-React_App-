package donationapp.com.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import donationapp.com.data.models.UserRole
import donationapp.com.navigation.Screen
import donationapp.com.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(key1 = true) {
        delay(2000)
        navController.navigate(Screen.Login.route) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("AidBridge", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Bridging Humanity", fontSize = 16.sp, color = Color.Gray)
        }
    }
}

@Composable
fun LoginScreen(navController: NavController, viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE) }
    
    var email by remember { mutableStateOf(prefs.getString("saved_email", "") ?: "") }
    var password by remember { mutableStateOf(prefs.getString("saved_password", "") ?: "") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { 
        mutableStateOf(
            try {
                UserRole.values()[prefs.getInt("saved_role", UserRole.BENEFICIARY.ordinal)]
            } catch (e: Exception) {
                UserRole.BENEFICIARY
            }
        )
    }
    
    val currentUser by viewModel.currentUser.collectAsState()
    var loginError by remember { mutableStateOf<String?>(null) }
    var isLoggingIn by remember { mutableStateOf(false) }

    // Reset login state if user changes or after a timeout
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            isLoggingIn = false
            currentUser?.let { user ->
                if (user.role == UserRole.ADMIN || user.isApproved) {
                    // Save credentials for next time
                    prefs.edit()
                        .putString("saved_email", email)
                        .putString("saved_password", password)
                        .putInt("saved_role", selectedRole.ordinal)
                        .apply()

                    when (user.role) {
                        UserRole.DONOR -> navController.navigate(Screen.DonorDashboard.route) { popUpTo(Screen.Login.route) { inclusive = true } }
                        UserRole.BENEFICIARY -> navController.navigate(Screen.BeneficiaryDashboard.route) { popUpTo(Screen.Login.route) { inclusive = true } }
                        UserRole.SHOPKEEPER -> navController.navigate(Screen.ShopkeeperDashboard.route) { popUpTo(Screen.Login.route) { inclusive = true } }
                        UserRole.ADMIN -> navController.navigate(Screen.AdminDashboard.route) { popUpTo(Screen.Login.route) { inclusive = true } }
                    }
                } else {
                    loginError = "Your account is pending approval by Admin."
                    Toast.makeText(context, "Waiting for Admin Approval", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        
        Text("Welcome Back", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        
        Spacer(modifier = Modifier.height(8.dp))
        
        loginError?.let {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            ) {
                Text(
                    text = it,
                    color = Color.Red,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; loginError = null },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; loginError = null },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = "Toggle password")
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )

        Spacer(modifier = Modifier.height(32.dp))
        
        Text("Select Your Role", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(8.dp))
        RoleSelectionRadioGroup(selectedRole) { selectedRole = it }

        Spacer(modifier = Modifier.height(40.dp))

        if (isLoggingIn) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text("Signing in...", modifier = Modifier.padding(top = 8.dp))
        } else {
            Button(
                onClick = {
                    if (email.contains("@") && email.length > 5) {
                        isLoggingIn = true
                        loginError = null
                        Toast.makeText(context, "Attempting Login...", Toast.LENGTH_SHORT).show()
                        viewModel.login(email, selectedRole)
                        
                        // Safety fallback to unlock button if no response
                        scope.launch {
                            delay(5000)
                            if (isLoggingIn) {
                                isLoggingIn = false
                                if (currentUser == null) {
                                    loginError = "Connection timeout. Please check your internet."
                                }
                            }
                        }
                    } else {
                        loginError = "Please enter a valid email address"
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium,
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text("LOGIN", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun RoleSelectionRadioGroup(selectedRole: UserRole, onRoleSelected: (UserRole) -> Unit) {
    val roles = UserRole.values()
    Column(
        Modifier
            .selectableGroup()
            .fillMaxWidth()) {
        roles.forEach { role ->
            Surface(
                onClick = { onRoleSelected(role) },
                shape = MaterialTheme.shapes.small,
                color = if (role == selectedRole) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = (role == selectedRole), onClick = null)
                    Text(
                        text = role.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 16.dp),
                        fontWeight = if (role == selectedRole) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
