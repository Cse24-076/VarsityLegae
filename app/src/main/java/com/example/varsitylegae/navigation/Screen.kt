package com.example.varsitylegae.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Login : Screen("login")
    object Register : Screen("register")
    object Profile : Screen("profile")
    object AddProperty : Screen("add_property")
    object Map : Screen("map")
    object SavedProperties : Screen("saved_properties")
    object MyListings : Screen("my_listings")
    object CameraCapture : Screen("camera_capture")
    object EditProperty : Screen("edit_property/{propertyId}") {
        fun createRoute(propertyId: Int) = "edit_property/$propertyId"
    }
    object PropertyDetail : Screen("property_detail/{propertyId}") {
        fun createRoute(propertyId: Int) = "property_detail/$propertyId"
    }
}
