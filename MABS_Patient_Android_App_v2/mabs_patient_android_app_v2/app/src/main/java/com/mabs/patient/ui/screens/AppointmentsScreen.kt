package com.mabs.patient.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mabs.patient.network.AppointmentRecord
import com.mabs.patient.ui.theme.AccentTeal
import com.mabs.patient.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentsScreen(
    appointments: List<AppointmentRecord>,
    onCancel: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مواعيدي الطبية", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "رجوع", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(appointments, key = { it.appointmentId }) { appt ->
                val active = appt.status == "CONFIRMED"
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(appt.bookingRef, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (active) "مؤكد" else "ملغى",
                                color = if (active) Color(0xFF15803D) else Color(0xFFB91C1C),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(appt.doctorName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(appt.specialty, color = AccentTeal, fontSize = 13.sp)
                        Text("التاريخ: ${appt.date}  |  الساعة: ${appt.startTime}", fontSize = 13.sp)
                        if (active) {
                            OutlinedButton(
                                onClick = { onCancel(appt.appointmentId) },
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text("إلغاء الموعد", color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }
        }
    }
}
