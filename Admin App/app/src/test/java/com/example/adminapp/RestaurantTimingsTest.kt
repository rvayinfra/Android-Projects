package com.example.adminapp

import com.example.adminapp.model.request.OperatingHoursRequest
import com.example.adminapp.model.request.OperatingHoursUpdateRequest
import com.example.adminapp.model.request.SessionTimingSlot
import com.example.adminapp.model.request.SessionTimingsRequest
import com.example.adminapp.model.request.SessionTimingsUpdateRequest
import com.example.adminapp.model.request.TemporaryCloseRequest
import com.example.adminapp.model.request.TemporaryCloseUpdateRequest
import com.example.adminapp.model.request.TimeSlot
import com.example.adminapp.model.response.BusinessSettingsResponse
import com.example.adminapp.utils.RestaurantTimings
import com.example.adminapp.utils.extensions.toRestaurant
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale

class RestaurantTimingsTest {

    private val gson = Gson()

    // ---- operating hours validation ----

    @Test
    fun singleSlotIsValid() {
        assertNull(RestaurantTimings.validateOperatingHours(listOf(TimeSlot("08:00", "22:00"))))
    }

    @Test
    fun overnightSlotIsValid() {
        assertNull(RestaurantTimings.validateOperatingHours(listOf(TimeSlot("18:00", "02:00"))))
    }

    @Test
    fun adjacentSlotsDoNotOverlap() {
        assertNull(
            RestaurantTimings.validateOperatingHours(
                listOf(TimeSlot("08:00", "12:00"), TimeSlot("12:00", "16:00"))
            )
        )
    }

    @Test
    fun overlappingSlotsAreRejected() {
        assertNotNull(
            RestaurantTimings.validateOperatingHours(
                listOf(TimeSlot("08:00", "13:00"), TimeSlot("12:00", "16:00"))
            )
        )
    }

    @Test
    fun overnightSlotOverlappingNextMorningIsRejected() {
        assertNotNull(
            RestaurantTimings.validateOperatingHours(
                listOf(TimeSlot("18:00", "02:00"), TimeSlot("01:00", "03:00"))
            )
        )
    }

    @Test
    fun overnightSlotEndingBeforeMorningSlotIsValid() {
        assertNull(
            RestaurantTimings.validateOperatingHours(
                listOf(TimeSlot("18:00", "02:00"), TimeSlot("07:00", "11:00"))
            )
        )
    }

    @Test
    fun badFormatOrEmptyIsRejected() {
        assertNotNull(RestaurantTimings.validateOperatingHours(emptyList()))
        assertNotNull(RestaurantTimings.validateOperatingHours(listOf(TimeSlot("8:00", "22:00"))))
        assertNotNull(RestaurantTimings.validateOperatingHours(listOf(TimeSlot("08:00", "24:00"))))
        assertNotNull(RestaurantTimings.validateOperatingHours(listOf(TimeSlot("09:00", "09:00"))))
    }

    // ---- session timings validation ----

    @Test
    fun defaultSessionTimingsAreValid() {
        assertNull(RestaurantTimings.validateSessionTimings(RestaurantTimings.DEFAULT_SESSION_TIMINGS))
    }

    @Test
    fun invalidSessionTimingsAreRejected() {
        assertNotNull(RestaurantTimings.validateSessionTimings(listOf(SessionTimingSlot("ALL_DAY", "06:00", "23:00"))))
        assertNotNull(
            RestaurantTimings.validateSessionTimings(
                listOf(SessionTimingSlot("LUNCH", "12:00", "15:00"), SessionTimingSlot("LUNCH", "16:00", "17:00"))
            )
        )
        assertNotNull(RestaurantTimings.validateSessionTimings(listOf(SessionTimingSlot("DINNER", "19:00", "7pm"))))
    }

    // ---- time helpers ----

    @Test
    fun timeHelpers() {
        assertEquals("02:00", RestaurantTimings.plusMinutes("22:00", 4 * 60))
        assertEquals("12:00", RestaurantTimings.plusMinutes("08:00", 4 * 60))
        assertEquals(true, RestaurantTimings.endsNextDay("18:00", "02:00"))
        assertEquals(false, RestaurantTimings.endsNextDay("08:00", "22:00"))
        assertEquals(9 to 5, RestaurantTimings.parseHhMm("09:05"))
        assertEquals("07 Dec 2026, 09:00 AM", RestaurantTimings.displayReopenAt("2026-12-07T09:00:00.000+05:30"))
    }

    // ---- reopenAt format ----

    @Test
    fun reopenAtIsIsoInIndiaTime() {
        val utc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
            .parse("2026-12-07T03:30:00Z")!!.time
        assertEquals("2026-12-07T09:00:00.000+05:30", RestaurantTimings.formatReopenAt(utc))
    }

    // ---- request / response JSON ----

    @Test
    fun operatingHoursRequestMatchesApi() {
        val json = gson.toJson(OperatingHoursUpdateRequest(OperatingHoursRequest(listOf(TimeSlot("08:00", "22:00")))))
        assertEquals("""{"OperatingHoursRequest":{"operatingHours":[{"open":"08:00","close":"22:00"}]}}""", json)
    }

    @Test
    fun temporaryCloseRequestsMatchApi() {
        val close = gson.toJson(
            TemporaryCloseUpdateRequest(TemporaryCloseRequest(true, "2026-12-07T09:00:00.000+05:30"))
        )
        assertEquals(
            """{"TemporaryCloseRequest":{"closed":true,"reopenAt":"2026-12-07T09:00:00.000+05:30"}}""",
            close
        )
        val reopen = gson.toJson(TemporaryCloseUpdateRequest(TemporaryCloseRequest(false)))
        assertEquals("""{"TemporaryCloseRequest":{"closed":false}}""", reopen)
    }

    @Test
    fun sessionTimingsRequestMatchesApi() {
        val json = gson.toJson(
            SessionTimingsUpdateRequest(SessionTimingsRequest(listOf(SessionTimingSlot("BREAKFAST", "07:00", "11:00"))))
        )
        assertEquals(
            """{"SessionTimingsRequest":{"sessionTimings":[{"session":"BREAKFAST","open":"07:00","close":"11:00"}]}}""",
            json
        )
    }

    @Test
    fun onBoardRequestCarriesOperatingHours() {
        val json = gson.toJson(
            com.example.adminapp.model.request.OnBoardRestaurantRequest(
                com.example.adminapp.model.request.OnBoardBusinessRequest(
                    name = "Test",
                    operatingHours = listOf(TimeSlot("08:00", "22:00"))
                )
            )
        )
        assertEquals(
            """{"OnBoardBusinessRequest":{"name":"Test","operatingHours":[{"open":"08:00","close":"22:00"}]}}""",
            json
        )
    }

    @Test
    fun businessParsesTimingFields() {
        val json = """{"BusinessResponse":{"code":"200","business":{"id":"6b18077a1745705fd68f68c5",
            "operatingHours":[{"open":"08:00","close":"22:00"}],"temporarilyClosed":true,"reopenAt":null,
            "sessionTimings":[{"session":"BREAKFAST","open":"06:00","close":"11:00"}],"isOpenNow":false},
            "message":"SUCCESS","userList":[]}}"""
        val business = gson.fromJson(json, com.example.adminapp.model.response.BusinessDetailsResponse::class.java)
            .businessResponse!!.business!!
        assertEquals(true, business.temporarilyClosed)
        assertEquals(false, business.isOpenNow)
        assertNull(business.reopenAt)
        assertEquals("22:00", business.operatingHours!!.single()!!.close)
        assertEquals("BREAKFAST", business.sessionTimings!!.single()!!.session)
    }

    @Test
    fun listItemMapsAvailability() {
        val json = """{"BusinessListResponse":{"code":"200","businessList":[{"id":"a","name":"R",
            "approvalStatus":"APPROVED","operatingHours":null,"temporarilyClosed":true,
            "reopenAt":"2026-12-09T09:00:00.000+05:30","isOpenNow":false}]}}"""
        val item = gson.fromJson(json, com.example.adminapp.model.response.BusinessListAllResponse::class.java)
            .businessListResponse!!.businessList!!.single()!!
        val restaurant = item.toRestaurant()!!
        assertEquals(true, restaurant.temporarilyClosed)
        assertEquals(false, restaurant.isOpenNow)
        assertEquals("09 Dec 2026, 09:00 AM", RestaurantTimings.displayReopenAt(restaurant.reopenAt!!))
    }

    @Test
    fun responseParses() {
        val body = gson.fromJson(
            """{"OnBoardBusinessResponse":{"code":"42","id":"6b160f5a1745705fd68f68b7","message":"Session timings updated successfully."}}""",
            BusinessSettingsResponse::class.java
        ).onBoardBusinessResponse!!
        assertEquals(BusinessSettingsResponse.CODE_SESSION_TIMINGS_UPDATED, body.code)
        assertEquals("Session timings updated successfully.", body.message)
    }
}
