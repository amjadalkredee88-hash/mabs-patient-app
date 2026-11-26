package com.mabs.patient.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mabs.patient.network.AppointmentRecord
import com.mabs.patient.network.DoctorItem
import com.mabs.patient.network.MabsApiClient
import com.mabs.patient.network.SlotItem
import com.mabs.patient.ui.theme.AccentTeal
import com.mabs.patient.ui.theme.PrimaryBlue
import com.mabs.patient.ui.theme.TextMuted
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    doctor: DoctorItem,
    onBack: () -> Unit,
    onBooked: (AppointmentRecord) -> Unit
) {
    val scope = rememberCoroutineScope()
    val dateFormatter = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val dates = remember {
        (1..7).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            dateFormatter.format(cal.time)
        }
    }

    var selectedDate by remember { mutableStateOf(dates.first()) }
    var slots by remember { mutableStateOf<List<SlotItem>>(emptyList()) }
    var selectedSlot by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf("") }
    var loadingSlots by remember { mutableStateOf(true) }
    var submitting by remember { mutableStateOf(false) }
    var confirmedRef by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedDate) {
        loadingSlots = true
        selectedSlot = null
        slots = MabsApiClient.getSlots(doctor.doctorId, doctor.clinicId, selectedDate)
        loadingSlots = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(doctor.fullName, color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "رجوع", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(doctor.specialty, color = AccentTeal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("العيادة: ${doctor.clinicName}", fontSize = 13.sp)
                    Text(doctor.addressText, color = TextMuted, fontSize = 12.sp)
                    Text("قيمة الكشفية: ${doctor.consultationFee.toInt()} ل.س", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            }

            Text("1. اختر التاريخ:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(dates) { dt ->
                    FilterChip(
                        selected = selectedDate == dt,
                        onClick = { selectedDate = dt },
                        label = { Text(dt) }
                    )
                }
            }

            Text("2. اختر الفترة الزمنية المتاحة:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            if (loadingSlots) {
                CircularProgressIndicator()
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(slots) { slot ->
                        FilterChip(
                            selected = selectedSlot == slot.startTime,
                            enabled = slot.isAvailable,
                            onClick = { selectedSlot = slot.startTime },
                            label = { Text("${slot.startTime} - ${slot.endTime}") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("ملاحظات للطبيب (اختياري)") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                enabled = selectedSlot != null && !submitting,
                onClick = {
                    val slotStart = selectedSlot ?: return@Button
                    submitting = true
                    scope.launch {
                        val res = MabsApiClient.bookAppointment(doctor, selectedDate, slotStart, notes)
                        submitting = false
                        res.onSuccess { ref ->
                            confirmedRef = ref
                            onBooked(
                                AppointmentRecord(
                                    appointmentId = "appt-${System.currentTimeMillis()}",
                                    bookingRef = ref,
                                    doctorName = doctor.fullName,
                                    specialty = doctor.specialty,
                                    date = selectedDate,
                                    startTime = slotStart,
                                    status = "CONFIRMED"
                                )
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (submitting) "جاري الحجز..." else "تأكيد حجز الموعد", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            if (confirmedRef != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "✓ تم تأكيد الحجز بنجاح — الرقم المرجعي: $confirmedRef",
                        color = Color(0xFF15803D),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}
