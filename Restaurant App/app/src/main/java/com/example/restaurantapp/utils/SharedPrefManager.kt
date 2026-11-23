package com.example.restaurantapp.utils

import android.content.Context
import com.example.restaurantapp.MyApplication
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPrefManager {
    companion object{
        private val preference = MyApplication.myApplicationObject.getSharedPreferences(
            Constants.RESTAURANT_PREFS_FILENAME,
            Context.MODE_PRIVATE
        )
        private val editor = preference.edit()
        private val gson = Gson()


        // Save any object
        fun <T> setObjectPreference(key: String, value: T) {
            val json = gson.toJson(value)
            editor.putString(key, json)
            editor.commit()
        }

        // Get object
        internal inline fun <reified T> getObjectPreference(key: String): T? {
            val json = preference.getString(key, null)
            return if (json != null) {
                gson.fromJson(json, object : TypeToken<T>() {}.type)
            } else {
                null
            }
        }

        fun getStringPreference(pKey: String): String? {
            return if (preference.contains(pKey)) {
                preference.getString(pKey, null)
            } else {
                null
            }
        }
        fun setStringPreference(pKey: String?, pValue: String?) {
            editor.putString(pKey, pValue)
            editor.commit()
        }
        fun getBooleanPreference(pKey: String): Boolean {
            return preference.getBoolean(pKey, false)
        }

        fun setBooleanPreference(pKey: String?, pValue: Boolean) {
            editor.putBoolean(pKey, pValue)
            editor.commit()
        }
        fun clearAllPreferences() {
            editor.clear().apply()
        }
    }
}