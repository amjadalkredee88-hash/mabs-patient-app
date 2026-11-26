package com.mabs.patient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.mabs.patient.network.AppointmentRecord
import com.mabs.patient.network.DoctorItem
import com.mabs.patient.ui.screens.AppointmentsScreen
import com.mabs.patient.ui.screens.BookingScreen
import com.mabs.patient.ui.screens.DoctorsListScreen
import com.mabs.patient.ui.screens.LoginScreen
import com.mabs.patient.ui.theme.MABSPatientTheme

private enum class AppRoute {
    LOGIN, DOCTORS, BOOKING, APPOINTMENTS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MABSPatientTheme {
                    var route by remember { mutableStateOf(AppRoute.LOGIN) }
                    var selectedDoctor by remember { mutableStateOf<DoctorItem?>(null) }
                    val appointments = remember {
                        mutableStateListOf(
                            AppointmentRecord(
                                appointmentId = "init-1",
                                bookingRef = "APT-48210",
                                doctorName = "د. سامر العلي",
                                specialty = "أمراض القلب والأوعية الدموية",
                                date = "2026-12-05",
                                startTime = "10:20",
                                status = "CONFIRMED"
                            )
                        )
                    }

                    when (route) {
                        AppRoute.LOGIN -> LoginScreen(
                            onLoginSuccess = { route = AppRoute.DOCTORS }
                        )
                        AppRoute.DOCTORS -> DoctorsListScreen(
                            onSelectDoctor = { doc ->
                                selectedDoctor = doc
                                route = AppRoute.BOOKING
                            },
                            onOpenAppointments = { route = AppRoute.APPOINTMENTS }
                        )
                        AppRoute.BOOKING -> {
                            val doc = selectedDoctor
                            if (doc != null) {
                                BookingScreen(
                                    doctor = doc,
                                    onBack = { route = AppRoute.DOCTORS },
                                    onBooked = { record ->
                                        appointments.add(0, record)
                                    }
                                )
                            } else {
                                route = AppRoute.DOCTORS
                            }
                        }
                        AppRoute.APPOINTMENTS -> AppointmentsScreen(
                            appointments = appointments,
                            onCancel = { id ->
                                val idx = appointments.indexOfFirst { it.appointmentId == id }
                                if (idx >= 0) {
                                    appointments[idx] = appointments[idx].copy(status = "CANCELLED")
                                }
                            },
                            onBack = { route = AppRoute.DOCTORS }
                        )
                    }
                }
            }
        }
    }
}
