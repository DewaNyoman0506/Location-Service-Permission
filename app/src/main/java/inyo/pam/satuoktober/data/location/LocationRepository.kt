package inyo.pam.satuoktober.data.location

interface LocationRepository {
    suspend fun getCurrentLocation(): Result<DeviceLocation>
}
