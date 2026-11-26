package com.mabs.patient.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mabs.patient.network.DoctorItem
import com.mabs.patient.network.MabsApiClient
import com.mabs.patient.ui.theme.AccentTeal
import com.mabs.patient.ui.theme.PrimaryBlue
import com.mabs.patient.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorsListScreen(
    onSelectDoctor: (DoctorItem) -> Unit,
    onOpenAppointments: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSpecialty by remember { mutableStateOf(0) }
    var doctors by remember { mutableStateOf<List<DoctorItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    val specialties = listOf(
        0 to "الكل",
        4 to "قلبية",
        2 to "جلدية",
        3 to "أطفال",
        1 to "أسنان",
        7 to "عظام"
    )

    LaunchedEffect(selectedSpecialty, searchQuery) {
        loading = true
        doctors = MabsApiClient.searchDoctors(selectedSpecialty, searchQuery)
        loading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("البحث عن طبيب", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue),
                actions = {
                    IconButton(onClick = onOpenAppointments) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = "مواعيدي", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Surface(color = PrimaryBlue, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث باسم الطبيب أو التخصص...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                )
            }

            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                specialties.forEach { (id, label) ->
                    FilterChip(
                        selected = selectedSpecialty == id,
                        onClick = { selectedSpecialty = id },
                        label = { Text(label) }
                    )
                }
            }

            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(doctors, key = { it.doctorId }) { doc ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectDoctor(doc) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = PrimaryBlue.copy(alpha = 0.12f),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(30.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(doc.fullName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(doc.specialty, color = AccentTeal, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text(doc.addressText, color = TextMuted, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                            Text(" ${doc.avgRating} (${doc.totalReviews})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text(
                                            "الكشفية: ${doc.consultationFee.toInt()} ل.س",
                                            color = PrimaryBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
