package com.example.adminapp.repository

import com.example.adminapp.model.request.AdminCreateRequest
import com.example.adminapp.model.request.FacilitiesApprovalRequest
import com.example.adminapp.model.request.ManagersCreateRequest
import com.example.adminapp.model.request.MenuItemAddRequest
import com.example.adminapp.model.request.MenuItemUpdateRequest
import com.example.adminapp.model.request.OnBoardRestaurantRequest
import com.example.adminapp.model.request.OperatingHoursRequest
import com.example.adminapp.model.request.OperatingHoursUpdateRequest
import com.example.adminapp.model.request.SessionTimingSlot
import com.example.adminapp.model.request.SessionTimingsRequest
import com.example.adminapp.model.request.SessionTimingsUpdateRequest
import com.example.adminapp.model.request.TemporaryCloseRequest
import com.example.adminapp.model.request.TemporaryCloseUpdateRequest
import com.example.adminapp.model.request.TimeSlot
import com.example.adminapp.model.response.BusinessSettingsResponse
import com.example.adminapp.model.response.AdminCreateResponse
import com.example.adminapp.model.response.AdminListResponse
import com.example.adminapp.model.response.BusinessDetailsResponse
import com.example.adminapp.model.response.BusinessListAllResponse
import com.example.adminapp.model.response.FacilitiesApprovalResponse
import com.example.adminapp.model.response.FirstLevelApprovalResponse
import com.example.adminapp.model.response.FirstLevelRejectResponse
import com.example.adminapp.model.response.ImageUploadResponse
import com.example.adminapp.model.response.ManagersCreateResponse
import com.example.adminapp.model.response.ManagersListResponse
import com.example.adminapp.model.response.MasterDataSyncResponse
import com.example.adminapp.model.response.MenuItemAddResponse
import com.example.adminapp.model.response.MenuItemsUpdateResponse
import com.example.adminapp.model.response.MenuListResponse
import com.example.adminapp.model.response.OnBoardRestaurantResponse
import com.example.adminapp.model.response.SecondLevelApprovalResponse
import com.example.adminapp.model.response.UploadCertificateListResponse
import com.example.adminapp.network.SecureApiService
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

class SecureRepository @Inject constructor(
    private val api: SecureApiService
) {
    suspend fun onBoardRestaurant(request: OnBoardRestaurantRequest): Response<OnBoardRestaurantResponse> {
        return api.onBoardRestaurant(request)
    }

    suspend fun uploadCertificates(
        businessId: String,
        foodLicense: MultipartBody.Part,
        gstCertificate: MultipartBody.Part,
        tradeLicense: MultipartBody.Part,
        waterLicense: MultipartBody.Part,
        pestControl: MultipartBody.Part
    ): Response<UploadCertificateListResponse> {
        return api.uploadCertificates(
            businessId,
            foodLicense,
            gstCertificate,
            tradeLicense,
            waterLicense,
            pestControl
        )
    }
    suspend fun submitFacilitiesAndAmenities(
        businessId: String,
        facilitiesApprovalRequest: FacilitiesApprovalRequest
    ): Response<FacilitiesApprovalResponse> {
        return api.facilitiesSubmit(businessId, facilitiesApprovalRequest)
    }

    suspend fun getBusinessDetails(businessId: String) : Response<BusinessDetailsResponse>{
        return api.getBusinessDetails(businessId)
    }

    suspend fun getBusinessList(region: String, type: String): Response<BusinessListAllResponse> {
        return api.getBusinessList(region, type)
    }

    suspend fun firstLevelApprovalRequest(businessId: String): Response<FirstLevelApprovalResponse>{
        return api.firstLevelApprovalRequest(businessId)
    }

    suspend fun firstLevelRejectResponse(businessId: String): Response<FirstLevelRejectResponse>{
        return api.firstLevelRejectRequest(businessId)
    }

    suspend fun masterDataSync(): Response<MasterDataSyncResponse>{
        return api.masterDataSync()
    }

    suspend fun downloadBusinessImage(businessId: String,  imageId: String): Response<ResponseBody> {
        return api.downloadBusinessImages(businessId, imageId)
    }

    suspend fun addMenuItem(businessId: String, request: MenuItemAddRequest): Response<MenuItemAddResponse>{
        return api.addMenuItem(businessId, request)
    }

    suspend fun updateMenuItem(businessId: String, request: MenuItemUpdateRequest): Response<MenuItemsUpdateResponse>{
        return api.updateMenuItem(businessId, request)
    }

    suspend fun updateOperatingHours(businessId: String, slots: List<TimeSlot>): Response<BusinessSettingsResponse> {
        return api.updateOperatingHours(
            businessId,
            OperatingHoursUpdateRequest(OperatingHoursRequest(slots))
        )
    }

    /** closed = false reopens immediately (reopenAt is ignored). */
    suspend fun updateTemporarilyClosed(
        businessId: String,
        closed: Boolean,
        reopenAt: String?
    ): Response<BusinessSettingsResponse> {
        return api.updateTemporarilyClosed(
            businessId,
            TemporaryCloseUpdateRequest(
                TemporaryCloseRequest(closed = closed, reopenAt = reopenAt.takeIf { closed })
            )
        )
    }

    suspend fun updateSessionTimings(businessId: String, timings: List<SessionTimingSlot>): Response<BusinessSettingsResponse> {
        return api.updateSessionTimings(
            businessId,
            SessionTimingsUpdateRequest(SessionTimingsRequest(timings))
        )
    }

    suspend fun deleteMenuItem(businessId: String, menuItemId: String): Response<MenuItemsUpdateResponse> {
        return api.deleteMenuItem(businessId, menuItemId)
    }

    suspend fun uploadMenuImage(menuItemId: String, businessId: String, image: MultipartBody.Part): Response<List<ImageUploadResponse>>{
        return api.uploadMenuImage(menuItemId, businessId, image)
    }

    suspend fun getMenuList(businessId: String): Response<MenuListResponse> {
        return api.getMenuList(businessId)
    }

    suspend fun downloadMenuImage(menuId: String, imageId: String?,businessId: String
    ): Response<ResponseBody> {
        return api.downloadMenuImage(menuId, imageId, businessId)
    }

    suspend fun uploadBusinessImage(businessId: String?, image: MultipartBody.Part?): Response<List<ImageUploadResponse>>{
        return api.uploadBusinessImage(businessId, image)
    }

    suspend fun secondLevelApprovalRequest(businessId: String): Response<SecondLevelApprovalResponse> {
        return api.secondLevelApprovalRequest(businessId)
    }

    suspend fun getAdminList() : Response<AdminListResponse> {
        return api.getAdminList()
    }

    suspend fun createAdmin(request: AdminCreateRequest): Response<AdminCreateResponse>{
        return api.createAdmin(request)
    }

    suspend fun getManagersList() : Response<ManagersListResponse> {
        return api.getManagersList()
    }

    suspend fun createManager(request : ManagersCreateRequest) : Response<ManagersCreateResponse>{
        return api.createManager(request)
    }

    suspend fun deleteBusiness(businessId: String): Response<OnBoardRestaurantResponse> {
        return api.deleteBusiness(businessId)
    }

    suspend fun deleteManager(userId: String): Response<ManagersCreateResponse> {
        return api.deleteBusinessUser(userId)
    }
}
