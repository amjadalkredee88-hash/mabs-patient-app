package com.mabs.patient.network

data class DoctorItem(
    val doctorId: String,
    val fullName: String,
    val specialty: String,
    val consultationFee: Double,
    val avgRating: Double,
    val totalReviews: Int,
    val clinicId: String,
    val clinicName: String,
    val addressText: String
)

data class SlotItem(
    val startTime: String,
    val endTime: String,
    val status: String // AVAILABLE | LOCKED | BOOKED
) {
    val isAvailable: Boolean get() = status == "AVAILABLE"
}

data class AppointmentRecord(
    val appointmentId: String,
    val bookingRef: String,
    val doctorName: String,
    val specialty: String,
    val date: String,
    val startTime: String,
    var status: String
)
