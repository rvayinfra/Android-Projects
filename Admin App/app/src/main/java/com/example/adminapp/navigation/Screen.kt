package com.example.adminapp.navigation

import com.example.adminapp.utils.enums.MenuScreenMode
import com.example.adminapp.utils.enums.OverviewSource
import com.example.adminapp.utils.enums.TimingsScreenMode

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object RestaurantDetails : Screen("restaurant details")
    object MapPicker : Screen("map_picker")
    object OwnerDetails : Screen("owner_details")
    object Admin : Screen("admin")
    object AdminCreate : Screen("admin_create")
    //object ManagerCreate : Screen("manager_create")
    object LicenceUpload : Screen("license_upload/{businessId}") {
        fun createRoute(businessId: String) = "license_upload/$businessId"
    }
    object FacilitiesAmenities : Screen("facilities_amenities/{businessId}") {
        fun createRoute(businessId: String) = "facilities_amenities/$businessId"
    }
    object RestaurantTimings : Screen("restaurant_timings/{businessId}/{mode}") {
        fun createRoute(businessId: String, mode: TimingsScreenMode) =
            "restaurant_timings/$businessId/${mode.name}"
    }
    object Overview : Screen("overview/{businessId}/{source}") {
        fun createRoute(businessId: String?, source: OverviewSource) =
            "overview/$businessId/${source.name}"
    }
    object MenuHome : Screen("menu_home/{businessId}?onboarded={onboarded}") {
        fun createRoute(businessId: String, onboarded: Boolean = false): String {
            return "menu_home/$businessId?onboarded=$onboarded"
        }
    }
    /*object MenuHome : Screen("menu_home/{businessId}") {
        fun createRoute(businessId: String) = "menu_home/$businessId"
    }*/

    object MenuDetails : Screen("menu_details/{businessId}/{mode}?menuItemId={menuItemId}") {
        fun createRoute(businessId: String, mode: MenuScreenMode, menuItemId: String? = null): String {
            return if (menuItemId != null) {
                "menu_details/$businessId/${mode.name}?menuItemId=$menuItemId"
            } else {
                "menu_details/$businessId/${mode.name}"
            }
        }
    }
    object ProofreadMenu : Screen("proofread_menu/{businessId}") {
        fun createRoute(businessId: String) = "proofread_menu/$businessId"
    }
    object MenuQualityCheck : Screen("menu_quality_check/{businessId}") {
        fun createRoute(businessId: String) = "menu_quality_check/$businessId"
    }
    object ManagerCreate : Screen("manager_create/{businessId}"){
        fun createRoute(businessId: String) = "manager_create/$businessId"
    }
}