package donationapp.com.data.models

import java.util.Date

enum class UserRole {
    DONOR, BENEFICIARY, SHOPKEEPER, ADMIN
}

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: UserRole = UserRole.BENEFICIARY,
    val isApproved: Boolean = false
)

data class Voucher(
    val id: String = "",
    val category: String = "",
    val amount: Double = 0.0,
    val remainingAmount: Double = 0.0,
    val expiryDate: Long = 0L,
    val beneficiaryId: String = "",
    val qrCodeData: String = ""
)

data class Transaction(
    val id: String = "",
    val voucherId: String = "",
    val shopId: String = "",
    val amount: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)

data class Donation(
    val id: String = "",
    val donorId: String = "",
    val amount: Double = 0.0,
    val category: String = "",
    val date: Long = System.currentTimeMillis()
)
