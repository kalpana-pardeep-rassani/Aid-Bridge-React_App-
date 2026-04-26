package donationapp.com.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import donationapp.com.data.models.UserRole
import donationapp.com.data.repository.AidBridgeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: AidBridgeRepository = AidBridgeRepository()) : ViewModel() {
    
    val currentUser = repository.currentUser
    val vouchers = repository.vouchers
    val donations = repository.donations
    val transactions = repository.transactions
    val allUsers = repository.allUsers

    fun login(email: String, role: UserRole) {
        viewModelScope.launch {
            repository.login(email, role)
        }
    }

    fun updateUserStatus(userId: String, approved: Boolean) {
        repository.updateUserStatus(userId, approved)
    }

    fun logout() {
        repository.logout()
    }

    fun donate(amount: Double, category: String) {
        repository.addDonation(amount, category)
    }

    fun processTransaction(voucherId: String, amount: Double) {
        viewModelScope.launch {
            repository.createTransaction(voucherId, amount, currentUser.value?.id ?: "SHOP_001")
        }
    }
}
