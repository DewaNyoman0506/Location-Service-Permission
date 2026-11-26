package inyo.pam.satuoktober.data.location

data class DeviceLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float? = null,
    val accessType: String = "Precise",
    val timestamp: String = ""
)
