package com.example.adminapp

import com.example.adminapp.model.data.RestaurantSession
import com.example.adminapp.model.data.toRestaurantSession
import com.example.adminapp.model.request.SessionTimingsRequest
import com.example.adminapp.model.request.SessionTimingsUpdateRequest
import com.example.adminapp.model.request.TemporaryCloseRequest
import com.example.adminapp.model.request.TemporaryCloseUpdateRequest
import com.example.adminapp.model.response.MenuTimingsResponse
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

    private fun session(name: String, open: String, close: String, enabled: Boolean = true, custom: Boolean = false) =
        RestaurantSession(
            key = name.uppercase().replace(' ', '_').takeIf { !custom },
            name = name, open = open, close = close, enabled = enabled, custom = custom
        )

    private val defaults = listOf(
        session("Breakfast", "06:00", "11:00"),
        session("Lunch", "11:00", "16:00"),
        session("Evening Snacks", "16:00", "19:00"),
        session("Dinner", "19:00", "00:00"),
        session("Late Night", "00:00", "04:00", enabled = false)
    )

    private fun validate(sessions: List<RestaurantSession>, weeklyOff: Set<String> = emptySet()) =
        RestaurantTimings.validateMenuTimings(sessions, weeklyOff)

    // ---- menu timings validation ----

    @Test
    fun defaultSessionsAreValid() {
        assertNull(validate(defaults, setOf("SUNDAY")))
        assertNull(validate(defaults.map { it.copy(enabled = true) }))
        assertNull(validate(defaults + session("Highway Breakfast", "04:30", "06:00", custom = true)))
    }

    @Test
    fun onlySessionsThatAreOnMustNotOverlap() {
        val longDinner = defaults.map { if (it.key == "DINNER") it.copy(close = "02:00") else it }
        assertNull(validate(longDinner))
        assertNotNull(validate(longDinner.map { it.copy(enabled = true) }))
        assertNotNull(validate(defaults.map { if (it.key == "LUNCH") it.copy(close = "17:00") else it }))
    }

    @Test
    fun invalidMenuTimingsAreRejected() {
        assertNotNull(validate(emptyList()))
        assertNotNull(validate(defaults.map { it.copy(enabled = false) }))
        assertNotNull(validate(listOf(session("Lunch", "12:00", "12:00"))))
        assertNotNull(validate(listOf(session("Lunch", "12:00", "24:00"))))
        assertNotNull(validate(defaults + session("", "04:30", "06:00", custom = true)))
        assertNotNull(validate(defaults + session("lunch", "04:30", "06:00", custom = true)))
        assertNotNull(validate(defaults, RestaurantTimings.WEEK_DAYS.toSet()))
    }

    // ---- time helpers ----

    @Test
    fun timeHelpers() {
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
        val sessions = listOf(
            session("Breakfast", "06:00", "11:00"),
            session("Highway Breakfast", "04:30", "06:00", custom = true)
        )
        val json = gson.toJson(
            SessionTimingsUpdateRequest(SessionTimingsRequest(sessions.map { it.toRequest() }, listOf("SUNDAY")))
        )
        assertEquals(
            """{"SessionTimingsRequest":{"sessionTimings":[""" +
                """{"session":"BREAKFAST","open":"06:00","close":"11:00","enabled":true},""" +
                """{"name":"Highway Breakfast","open":"04:30","close":"06:00","enabled":true}],""" +
                """"weeklyOff":["SUNDAY"]}}""",
            json
        )
    }

    @Test
    fun businessParsesTimingFields() {
        val json = """{"BusinessResponse":{"code":"200","business":{"id":"6b18077a1745705fd68f68c5",
            "weeklyOff":["SUNDAY"],"temporarilyClosed":true,"reopenAt":null,
            "sessionTimings":[{"session":"BREAKFAST","open":"06:00","close":"11:00"}],"isOpenNow":false},
            "message":"SUCCESS","userList":[]}}"""
        val business = gson.fromJson(json, com.example.adminapp.model.response.BusinessDetailsResponse::class.java)
            .businessResponse!!.business!!
        assertEquals(true, business.temporarilyClosed)
        assertEquals(false, business.isOpenNow)
        assertNull(business.reopenAt)
        assertEquals(listOf("SUNDAY"), business.weeklyOff)
        assertEquals("BREAKFAST", business.sessionTimings!!.single()!!.session)
    }

    @Test
    fun listItemMapsAvailability() {
        val json = """{"BusinessListResponse":{"code":"200","businessList":[{"id":"a","name":"R",
            "approvalStatus":"APPROVED","temporarilyClosed":true,
            "reopenAt":"2026-12-09T09:00:00.000+05:30","isOpenNow":false}]}}"""
        val item = gson.fromJson(json, com.example.adminapp.model.response.BusinessListAllResponse::class.java)
            .businessListResponse!!.businessList!!.single()!!
        val restaurant = item.toRestaurant()!!
        assertEquals(true, restaurant.temporarilyClosed)
        assertEquals(false, restaurant.isOpenNow)
        assertEquals("09 Dec 2026, 09:00 AM", RestaurantTimings.displayReopenAt(restaurant.reopenAt!!))
    }

    @Test
    fun menuTimingsResponseParses() {
        val body = gson.fromJson(
            """{"MenuTimingsResponse":{"code":"69","message":"Menu timings retrieved successfully.","sessionTimings":[
                {"session":"EVENING_SNACKS","name":"Evening Snacks","open":"16:00","close":"19:00","enabled":true,"custom":false},
                {"session":"LATE_NIGHT","open":"00:00","close":"04:00","enabled":false,"custom":false}],
                "weeklyOff":["SUNDAY"]}}""",
            MenuTimingsResponse::class.java
        ).menuTimings!!
        assertEquals(MenuTimingsResponse.CODE_RETRIEVED, body.code)
        assertEquals(listOf("SUNDAY"), body.weeklyOff)
        assertEquals(
            listOf(
                session("Evening Snacks", "16:00", "19:00"),
                session("Late Night", "00:00", "04:00", enabled = false)
            ),
            body.sessionTimings!!.mapNotNull { it?.toRestaurantSession() }
        )
    }
}
