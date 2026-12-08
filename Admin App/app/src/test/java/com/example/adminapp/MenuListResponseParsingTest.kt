package com.example.adminapp

import com.example.adminapp.model.response.MenuListResponse
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Parses the getMenuList sample from the backend team (categories → itemList, with sessions). */
class MenuListResponseParsingTest {

    private val sample = """
        {
          "MenuListResonse": {
            "code": "13",
            "businessId": "6b13a707f3861731653b452b",
            "menuItemList": {
              "categories": [
                {
                  "name": "Main Course",
                  "itemList": [
                    {
                      "id": "6b13a707f3861731653b452b_1",
                      "name": "QAT1796607887 meal",
                      "description": "QA meal",
                      "ingredients": "rice",
                      "menutype": "VEG",
                      "category": "Main Course",
                      "quantity": "1",
                      "isHalfPlateEnabled": null,
                      "halfPlateQuantity": null,
                      "halfPlateDescription": null,
                      "halfPlatePrice": 0.0,
                      "price": 110.0,
                      "isAvailable": true,
                      "sessionAvailability": ["BREAKFAST"],
                      "images": [ { "id": "qa.webp", "name": "image1", "type": "webp" } ]
                    }
                  ]
                }
              ],
              "activeSessions": ["BREAKFAST"],
              "nextSession": null,
              "sessionTimings": [ { "session": "BREAKFAST", "open": "07:16", "close": "07:17" } ]
            },
            "message": "Restraunt added successfully. Our office would come to inspect"
          }
        }
    """.trimIndent()

    @Test
    fun parsesItemsDirectlyUnderCategories() {
        val list = Gson().fromJson(sample, MenuListResponse::class.java)
            .menuListResonse!!.menuItemList!!

        val items = list.categories!!.flatMap { it?.itemList.orEmpty() }.filterNotNull()
        assertEquals(1, items.size)

        val item = items.single()
        assertEquals("6b13a707f3861731653b452b_1", item.id)
        assertEquals("110.0", item.price.toString())
        assertEquals(listOf("BREAKFAST"), item.sessionAvailability)
        assertNull(item.isHalfPlateEnabled)
        assertEquals("qa.webp", item.images!!.single()!!.id)

        assertEquals(listOf("BREAKFAST"), list.activeSessions)
        assertNull(list.nextSession)
        assertEquals("07:16", list.sessionTimings!!.single()!!.open)
    }
}
