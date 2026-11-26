package com.mabs.patient.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mabs.patient.ui.theme.PrimaryBlue
import com.mabs.patient.ui.theme.TextMuted

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var phone by remember { mutableStateOf("+9639") }
    var otp by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(PrimaryBlue.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocalHospital,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "طبيبي — حجز المواعيد الطبية",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "احجز موعدك الطبي بسهولة مع الأطباء والعيادات الموثقة",
            fontSize = 14.sp,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(28.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it; errorMsg = null },
            label = { Text("رقم الهاتف المحمول") },
            leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (otpSent) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = otp,
                onValueChange = { otp = it; errorMsg = null },
                label = { Text("رمز التحقق (للتجربة: 123456)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = errorMsg!!, color = Color(0xFFDC2626), fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = {
                if (!otpSent) {
                    if (phone.trim().length < 8) {
                        errorMsg = "يرجى إدخال رقم هاتف صحيح"
                    } else {
                        otpSent = true
                        otp = "123456"
                    }
                } else {
                    if (otp.trim().length >= 4) {
                        onLoginSuccess()
                    } else {
                        errorMsg = "أدخل رمز التحقق الصحيح"
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = if (!otpSent) "إرسال رمز التحقق" else "تأكيد الدخول",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
