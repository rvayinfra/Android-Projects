package com.example.adminapp.utils.enums

/** [partName] is the multipart name the server expects for the certificate. */
enum class LicenceType(val title: String, val partName: String) {
    FOOD("Food License Certificate", "FoodLicenseCerficate_1234"),
    GST("GST Certificate", "GSTCertificate_345"),
    TRADE("Trade License Certificate", "TradeLicense_890"),
    WATER("Water License Certificate", "WaterLicense_567"),
    PEST("Pest Control Certificate", "PestControl_000")
}
