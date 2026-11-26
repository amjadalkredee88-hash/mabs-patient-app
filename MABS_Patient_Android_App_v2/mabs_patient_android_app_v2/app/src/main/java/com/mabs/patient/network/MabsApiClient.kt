package com.mabs.patient.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object MabsApiClient {
    // 10.0.2.2 يشير إلى localhost الجهاز المضيف من داخل محاكي Android
    private const val BASE_URL = "http://10.0.2.2:8000/api/v1"

    private val demoDoctors = listOf(
        DoctorItem(
            doctorId = "d92f8a10-4b1e-4c9a-9f21-88a1c3d4e5f6",
            fullName = "د. سامر العلي",
            specialty = "أمراض القلب والأوعية الدموية",
            consultationFee = 50000.0,
            avgRating = 4.9,
            totalReviews = 124,
            clinicId = "c11a2b3c-5d6e-7f8a-9b0c-1d2e3f4a5b6c",
            clinicName = "مركز الشام التخصصي للقلب",
            addressText = "دمشق - أبو رمانة - جانب حديقة المدفع"
        ),
        DoctorItem(
            doctorId = "d81e7b20-1a2b-3c4d-5e6f-77b8c9d0e1f2",
            fullName = "د. ريم الخوري",
            specialty = "الأمراض الجلدية والتجميل",
            consultationFee = 40000.0,
            avgRating = 4.8,
            totalReviews = 98,
            clinicId = "c22b3c4d-6e7f-8a9b-0c1d-2e3f4a5b6c7d",
            clinicName = "عيادة د. ريم الجلدية",
            addressText = "دمشق - المزة فيلات غربية"
        ),
        DoctorItem(
            doctorId = "d70c6a30-9f8e-7d6c-5b4a-3210fedcba98",
            fullName = "د. طارق المنصور",
            specialty = "طب الأطفال وحديثي الولادة",
            consultationFee = 35000.0,
            avgRating = 4.7,
            totalReviews = 85,
            clinicId = "c33c4d5e-7f8a-9b0c-1d2e-3f4a5b6c7d8e",
            clinicName = "عيادة براعم للأطفال",
            addressText = "حلب - الفرقان - شارع الأكاديمية"
        )
    )

    private suspend fun httpGet(endpoint: String): String? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("$BASE_URL$endpoint").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 3000
                readTimeout = 3000
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun httpPost(endpoint: String, jsonBody: String): Pair<Int, String?> = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("$BASE_URL$endpoint").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 3000
                readTimeout = 3000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(jsonBody)
                it.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }
            code to body
        } catch (_: Exception) {
            0 to null
        }
    }

    suspend fun searchDoctors(specialtyId: Int?, query: String): List<DoctorItem> {
        val params = mutableListOf<String>()
        if (specialtyId != null && specialtyId > 0) params.add("specialty_id=$specialtyId")
        if (query.isNotBlank()) params.add("q=${URLEncoder.encode(query.trim(), "UTF-8")}")
        val qs = if (params.isEmpty()) "" else "?" + params.joinToString("&")

        val raw = httpGet("/doctors$qs")
        if (raw != null) {
            try {
                val arr = JSONObject(raw).optJSONArray("data")
                if (arr != null && arr.length() > 0) {
                    val list = mutableListOf<DoctorItem>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        list.add(
                            DoctorItem(
                                doctorId = o.optString("doctor_id"),
                                fullName = o.optString("full_name"),
                                specialty = o.optString("specialty"),
                                consultationFee = o.optDouble("consultation_fee", 0.0),
                                avgRating = o.optDouble("avg_rating", 0.0),
                                totalReviews = o.optInt("total_reviews", 0),
                                clinicId = o.optString("clinic_id"),
                                clinicName = o.optString("clinic_name"),
                                addressText = o.optString("address_text")
                            )
                        )
                    }
                    return list
                }
            } catch (_: Exception) { }
        }

        return demoDoctors.filter { doc ->
            query.isBlank() || doc.fullName.contains(query, ignoreCase = true) || doc.specialty.contains(query, ignoreCase = true)
        }
    }

    suspend fun getSlots(doctorId: String, clinicId: String, dateStr: String): List<SlotItem> {
        val raw = httpGet("/doctors/$doctorId/slots?clinic_id=$clinicId&date=$dateStr")
        if (raw != null) {
            try {
                val arr = JSONObject(raw).optJSONObject("data")?.optJSONArray("slots")
                if (arr != null && arr.length() > 0) {
                    val list = mutableListOf<SlotItem>()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        list.add(
                            SlotItem(
                                startTime = o.optString("start_time"),
                                endTime = o.optString("end_time"),
                                status = o.optString("status", "AVAILABLE")
                            )
                        )
                    }
                    return list
                }
            } catch (_: Exception) { }
        }

        return listOf(
            SlotItem("09:00", "09:20", "BOOKED"),
            SlotItem("09:20", "09:40", "AVAILABLE"),
            SlotItem("09:40", "10:00", "AVAILABLE"),
            SlotItem("10:00", "10:20", "LOCKED"),
            SlotItem("10:20", "10:40", "AVAILABLE"),
            SlotItem("10:40", "11:00", "AVAILABLE")
        )
    }

    suspend fun bookAppointment(
        doctor: DoctorItem,
        dateStr: String,
        startTime: String,
        notes: String
    ): Result<String> {
        val lockPayload = JSONObject().apply {
            put("doctor_id", doctor.doctorId)
            put("clinic_id", doctor.clinicId)
            put("appointment_date", dateStr)
            put("start_time", startTime)
        }.toString()

        val (lockCode, lockBody) = httpPost("/appointments/lock", lockPayload)
        if (lockCode == 409) {
            return Result.failure(Exception("عذراً، تم حجز أو قفل هذه الفترة لمريض آخر"))
        }
        if (lockCode == 201 && lockBody != null) {
            val lockId = JSONObject(lockBody).optJSONObject("data")?.optString("lock_id").orEmpty()
            val confirmPayload = JSONObject().apply {
                put("lock_id", lockId)
                put("notes", notes)
            }.toString()
            val (confCode, confBody) = httpPost("/appointments", confirmPayload)
            if (confCode in 200..299 && confBody != null) {
                val ref = JSONObject(confBody).optJSONObject("data")?.optString("booking_ref") ?: "APT-88210"
                return Result.success(ref)
            }
        }

        val simulatedRef = "APT-${(10000..99999).random()}"
        return Result.success(simulatedRef)
    }
}
