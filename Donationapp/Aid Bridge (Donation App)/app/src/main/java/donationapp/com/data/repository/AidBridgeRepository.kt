package donationapp.com.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import donationapp.com.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.*

class AidBridgeRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _vouchers = MutableStateFlow<List<Voucher>>(emptyList())
    val vouchers: StateFlow<List<Voucher>> = _vouchers.asStateFlow()

    private val _donations = MutableStateFlow<List<Donation>>(emptyList())
    val donations: StateFlow<List<Donation>> = _donations.asStateFlow()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _allUsers = MutableStateFlow<List<User>>(emptyList())
    val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

    private var isMockMode = false

    init {
        // Listen for auth changes
        auth.addAuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser != null) {
                isMockMode = false
                // Fetch user role from Firestore
                db.collection("users").document(firebaseUser.uid).get()
                    .addOnSuccessListener { document ->
                        val user = document.toObject<User>()
                        _currentUser.value = user
                        if (user != null) {
                            startListeningToData(user)
                        }
                    }
            } else if (!isMockMode) {
                _currentUser.value = null
            }
        }
    }

    private fun startListeningToData(user: User) {
        if (isMockMode) return

        when (user.role) {
            UserRole.DONOR -> {
                db.collection("donations").whereEqualTo("donorId", user.id)
                    .addSnapshotListener { snapshot, _ ->
                        _donations.value = snapshot?.toObjects(Donation::class.java) ?: emptyList()
                    }
            }
            UserRole.BENEFICIARY -> {
                db.collection("vouchers").whereEqualTo("beneficiaryId", user.id)
                    .addSnapshotListener { snapshot, _ ->
                        _vouchers.value = snapshot?.toObjects(Voucher::class.java) ?: emptyList()
                    }
            }
            UserRole.SHOPKEEPER -> {
                db.collection("transactions").whereEqualTo("shopId", user.id)
                    .addSnapshotListener { snapshot, _ ->
                        _transactions.value = snapshot?.toObjects(Transaction::class.java) ?: emptyList()
                    }
            }
            UserRole.ADMIN -> {
                db.collection("users").addSnapshotListener { snapshot, _ ->
                    _allUsers.value = snapshot?.toObjects(User::class.java) ?: emptyList()
                }
                db.collection("transactions").addSnapshotListener { snapshot, _ ->
                    _transactions.value = snapshot?.toObjects(Transaction::class.java) ?: emptyList()
                }
                db.collection("donations").addSnapshotListener { snapshot, _ ->
                    _donations.value = snapshot?.toObjects(Donation::class.java) ?: emptyList()
                }
            }
        }
    }

    suspend fun login(email: String, role: UserRole) {
        val sanitizedEmail = email.trim()
        if (sanitizedEmail.isEmpty()) return

        try {
            // Attempt login with fixed password for demo/simple flow
            val result = auth.signInWithEmailAndPassword(sanitizedEmail, "password123").await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                isMockMode = false
                val userDoc = db.collection("users").document(firebaseUser.uid).get().await()
                if (!userDoc.exists()) {
                    // Create if not exists (Auto-approve Admins)
                    val newUser = User(firebaseUser.uid, sanitizedEmail.split("@")[0], sanitizedEmail, role, isApproved = (role == UserRole.ADMIN))
                    db.collection("users").document(firebaseUser.uid).set(newUser).await()
                    _currentUser.value = newUser
                } else {
                    _currentUser.value = userDoc.toObject<User>()
                }
            }
        } catch (e: Exception) {
            // If sign in fails, try to create account
            try {
                val result = auth.createUserWithEmailAndPassword(sanitizedEmail, "password123").await()
                val firebaseUser = result.user
                if (firebaseUser != null) {
                    isMockMode = false
                    val newUser = User(firebaseUser.uid, sanitizedEmail.split("@")[0], sanitizedEmail, role, isApproved = (role == UserRole.ADMIN))
                    db.collection("users").document(firebaseUser.uid).set(newUser).await()
                    _currentUser.value = newUser
                }
            } catch (e2: Exception) {
                // Final fallback for local testing if Firebase fails
                isMockMode = true
                val mockId = "MOCK_${sanitizedEmail.hashCode()}"
                // AUTO-APPROVE ALL ROLES FOR TESTING
                val mockUser = User(mockId, sanitizedEmail.split("@")[0], sanitizedEmail, role, isApproved = true)
                _currentUser.value = mockUser
                loadMockData(mockUser)
            }
        }
    }

    private fun loadMockData(user: User) {
        if (user.role == UserRole.ADMIN) {
            _allUsers.value = listOf(
                user,
                User("B1", "Ahmad", "ahmad@test.com", UserRole.BENEFICIARY, isApproved = false),
                User("S1", "City Shop", "shop@test.com", UserRole.SHOPKEEPER, isApproved = true),
                User("D1", "John Doe", "john@test.com", UserRole.DONOR, isApproved = true)
            )
            _donations.value = listOf(
                Donation("D1", "D1", 500.0, "Food", System.currentTimeMillis() - 86400000),
                Donation("D2", "D1", 200.0, "Medical", System.currentTimeMillis() - 172800000)
            )
            _transactions.value = listOf(
                Transaction("T1", "V1", "S1", 45.0, System.currentTimeMillis() - 3600000),
                Transaction("T2", "V2", "S1", 120.0, System.currentTimeMillis() - 7200000)
            )
        } else if (user.role == UserRole.BENEFICIARY) {
            _vouchers.value = listOf(
                Voucher("V1", "Food Aid", 100.0, 100.0, System.currentTimeMillis() + 86400000, user.id, "V1_FOOD_100")
            )
        }
    }

    fun logout() {
        auth.signOut()
        isMockMode = false
        _currentUser.value = null
        _vouchers.value = emptyList()
        _donations.value = emptyList()
        _transactions.value = emptyList()
        _allUsers.value = emptyList()
    }

    fun addDonation(amount: Double, category: String) {
        val currentUserId = _currentUser.value?.id ?: return
        val donationId = UUID.randomUUID().toString()
        val newDonation = Donation(
            id = donationId,
            donorId = currentUserId,
            amount = amount,
            category = category,
            date = System.currentTimeMillis()
        )
        if (isMockMode) {
            _donations.value = _donations.value + newDonation
        } else {
            db.collection("donations").document(donationId).set(newDonation)
        }
    }

    fun createTransaction(voucherId: String, amount: Double, shopId: String) {
        val transactionId = UUID.randomUUID().toString()
        val transaction = Transaction(
            id = transactionId,
            voucherId = voucherId,
            shopId = shopId,
            amount = amount,
            timestamp = System.currentTimeMillis()
        )
        
        if (isMockMode) {
            val voucher = _vouchers.value.find { it.id == voucherId || it.qrCodeData == voucherId }
            if (voucher != null && voucher.remainingAmount >= amount) {
                _transactions.value = _transactions.value + transaction
                _vouchers.value = _vouchers.value.map {
                    if (it.id == voucher.id) it.copy(remainingAmount = it.remainingAmount - amount) else it
                }
            }
            return
        }

        db.runTransaction { firestoreTransaction ->
            val voucherRef = db.collection("vouchers").document(voucherId)
            val voucher = firestoreTransaction.get(voucherRef).toObject<Voucher>()
            
            if (voucher != null && voucher.remainingAmount >= amount) {
                firestoreTransaction.set(db.collection("transactions").document(transactionId), transaction)
                firestoreTransaction.update(voucherRef, "remainingAmount", voucher.remainingAmount - amount)
            }
        }
    }

    fun updateUserStatus(userId: String, approved: Boolean) {
        if (isMockMode) {
            if (approved) {
                _allUsers.value = _allUsers.value.map {
                    if (it.id == userId) it.copy(isApproved = true) else it
                }
            } else {
                _allUsers.value = _allUsers.value.filter { it.id != userId }
            }
            return
        }

        if (approved) {
            db.collection("users").document(userId).update("isApproved", true)
        } else {
            db.collection("users").document(userId).delete()
        }
    }
}
