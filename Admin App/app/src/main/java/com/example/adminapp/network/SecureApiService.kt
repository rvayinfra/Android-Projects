package com.example.adminapp.network

import com.example.adminapp.model.request.AdminCreateRequest
import com.example.adminapp.model.request.FacilitiesApprovalRequest
import com.example.adminapp.model.request.ManagersCreateRequest
import com.example.adminapp.model.request.MenuItemAddRequest
import com.example.adminapp.model.request.MenuItemUpdateRequest
import com.example.adminapp.model.request.OnBoardRestaurantRequest
import com.example.adminapp.model.request.SessionTimingsUpdateRequest
import com.example.adminapp.model.request.TemporaryCloseUpdateRequest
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
import com.example.adminapp.model.response.MenuTimingsResponse
import com.example.adminapp.model.response.OnBoardRestaurantResponse
import com.example.adminapp.model.response.SecondLevelApprovalResponse
import com.example.adminapp.model.response.UploadCertificateListResponse
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface SecureApiService {
    @POST("onBoardBusiness")
    suspend fun onBoardRestaurant(@Body request: OnBoardRestaurantRequest): Response<OnBoardRestaurantResponse>

    @Multipart
    @POST("uploadCertificates/{businessId}")
    suspend fun uploadCertificates(
        @Path("businessId") businessId: String,
        @Part foodLicense: MultipartBody.Part,
        @Part gstCertificate: MultipartBody.Part,
        @Part tradeLicense: MultipartBody.Part,
        @Part waterLicense: MultipartBody.Part,
        @Part pestControl: MultipartBody.Part
    ): Response<UploadCertificateListResponse>

    @POST("approvalCheck/{businessId}")
    suspend fun facilitiesSubmit( @Path("businessId") businessId: String, @Body request : FacilitiesApprovalRequest) : Response<FacilitiesApprovalResponse>

    @GET("getBusiness/{businessId}")
    suspend fun getBusinessDetails(@Path("businessId") businessId: String): Response<BusinessDetailsResponse>

    @GET("getBusinessList")
    suspend fun getBusinessList(
        @Query("region") region: String,
        @Query("type") type: String
    ): Response<BusinessListAllResponse>

    @POST("approveBusinessOnboard/{businessId}")
    suspend fun firstLevelApprovalRequest(@Path("businessId") businessId: String) : Response<FirstLevelApprovalResponse>

    @POST("rejectBusinessOnboard/{businessId}")
    suspend fun firstLevelRejectRequest(@Path("businessId") businessId: String) : Response<FirstLevelRejectResponse>

    @GET("masterDataSync")
    suspend fun masterDataSync(): Response<MasterDataSyncResponse>

    //@GET("downloadBusinessImages")
    @GET("images/businessImages")
    suspend fun downloadBusinessImages(@Query("businessId") businessId: String, @Query("imageId") imageId: String): Response<ResponseBody>

    @POST("addMenuItem/{businessId}")
    suspend fun addMenuItem(
        @Path("businessId") businessId: String,
        @Body request: MenuItemAddRequest
    ): Response<MenuItemAddResponse>

    @POST("updateMenuItem/{businessId}")
    suspend fun updateMenuItem(
        @Path("businessId") businessId: String,
        @Body request: MenuItemUpdateRequest
    ): Response<MenuItemsUpdateResponse>

    // ---- Restaurant timings (owner/manager of the restaurant, admin or superuser) ----

    @PUT("business/temporarilyClosed/{businessId}")
    suspend fun updateTemporarilyClosed(
        @Path("businessId") businessId: String,
        @Body request: TemporaryCloseUpdateRequest
    ): Response<BusinessSettingsResponse>

    /** The restaurant's menu sessions and weekly off days. Success code "69". */
    @GET("business/sessionTimings/{businessId}")
    suspend fun getSessionTimings(
        @Path("businessId") businessId: String
    ): Response<MenuTimingsResponse>

    /** Success code "42"; refused with "43" and the reason. */
    @PUT("business/sessionTimings/{businessId}")
    suspend fun updateSessionTimings(
        @Path("businessId") businessId: String,
        @Body request: SessionTimingsUpdateRequest
    ): Response<MenuTimingsResponse>

    /** Also deletes the item's images. Response has the same shape as update. */
    @DELETE("deleteMenuItem/{businessId}")
    suspend fun deleteMenuItem(
        @Path("businessId") businessId: String,
        @Query("menuId") menuId: String
    ): Response<MenuItemsUpdateResponse>

    @Multipart
    @POST("uploadImages/{menuItemId}/{businessId}")
    suspend fun uploadMenuImage(
        @Path("menuItemId") menuItemId: String,
        @Path("businessId") businessId: String,
        @Part image: MultipartBody.Part
    ): Response<List<ImageUploadResponse>>

    @GET("getMenuList/{businessId}")
    suspend fun getMenuList(@Path("businessId") businessId: String): Response<MenuListResponse>

    //@GET("downloadmenuImages")
    @GET("images/menuImages")
    suspend fun downloadMenuImage(
        @Query("menuId") menuId: String,
        @Query("imageId") imageId: String?,
        @Query("businessId") businessId: String,
    ): Response<ResponseBody>

    @Multipart
    @POST("addBusinessImages/{businessId}")
    suspend fun uploadBusinessImage(
        @Path("businessId") businessId: String?,
        @Part image: MultipartBody.Part?
    ): Response<List<ImageUploadResponse>>

    @POST("secondLevelCheck/{businessId}")
    suspend fun secondLevelApprovalRequest(
        @Path("businessId") businessId: String
    ): Response<SecondLevelApprovalResponse>

    @GET("superUser/getAdminList")
    suspend fun getAdminList() : Response<AdminListResponse>

    @POST("superUser/addAdmin")
    suspend fun createAdmin(
        @Body request: AdminCreateRequest
    ): Response<AdminCreateResponse>

    @GET("getBusinessUsersList")
    suspend fun getManagersList() : Response<ManagersListResponse>

    @POST("addBusinessUser")
    suspend fun createManager(
        @Body request: ManagersCreateRequest
    ): Response<ManagersCreateResponse>

    /** Admin or superuser only. Also deletes the restaurant's users. Success code "46". */
    @DELETE("deleteBusiness/{businessId}")
    suspend fun deleteBusiness(
        @Path("businessId") businessId: String
    ): Response<OnBoardRestaurantResponse>

    /** Deletes a restaurant user (manager). Success code "49". */
    @DELETE("deleteBusinessUser/{userId}")
    suspend fun deleteBusinessUser(
        @Path("userId") userId: String
    ): Response<ManagersCreateResponse>
}