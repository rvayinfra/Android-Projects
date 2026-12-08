package com.example.restaurantapp.repository

import com.example.adminapp.model.response.MenuItemAddResponse
import com.example.adminapp.model.response.MenuItemsUpdateResponse
import com.example.restaurantapp.model.request.BillingOrderSummaryRequest
import com.example.restaurantapp.model.request.MenuItemAddRequest
import com.example.restaurantapp.model.request.MenuItemUpdateRequest
import com.example.restaurantapp.model.request.OperatingHoursRequest
import com.example.restaurantapp.model.request.OperatingHoursUpdateRequest
import com.example.restaurantapp.model.request.SessionTimingSlot
import com.example.restaurantapp.model.request.SessionTimingsRequest
import com.example.restaurantapp.model.request.SessionTimingsUpdateRequest
import com.example.restaurantapp.model.request.TemporaryCloseRequest
import com.example.restaurantapp.model.request.TemporaryCloseUpdateRequest
import com.example.restaurantapp.model.request.TimeSlot
import com.example.restaurantapp.model.response.BusinessSettingsResponse
import com.example.restaurantapp.model.response.BillingOrderSummaryReportResponse
import com.example.restaurantapp.model.response.BillingOrderSummaryResponse
import com.example.restaurantapp.model.response.BusinessDetailsResponse
import com.example.restaurantapp.model.response.FetchETAResponse
import com.example.restaurantapp.model.response.FetchNewOrdersListResponse
import com.example.restaurantapp.model.response.ImageUploadResponse
import com.example.restaurantapp.model.response.MasterDataSyncResponse
import com.example.restaurantapp.model.response.MenuListResponse
import com.example.restaurantapp.model.response.OrderStatusUpdateResponse
import com.example.restaurantapp.network.SecureApiService
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

class SecureRepository @Inject constructor(
    private val api: SecureApiService
) {
    suspend fun masterDataSync(): Response<MasterDataSyncResponse>{
        return api.masterDataSync()
    }

    suspend fun getBusinessDetails(businessId: String?) : Response<BusinessDetailsResponse>{
        return api.getBusinessDetails(businessId)
    }

    suspend fun fetchNewOrders(businessId: String?, from: String?) : Response<FetchNewOrdersListResponse>{
        return api.fetchNewOrders(businessId, from)
    }

    suspend fun fetchOrders(businessId: String?) : Response<FetchNewOrdersListResponse>{
        return api.fetchOrders(businessId)
    }

    suspend fun acceptOrder(orderId : String) : Response<OrderStatusUpdateResponse>{
        return api.acceptOrder(orderId)
    }

    suspend fun prepareOrder(orderId : String) : Response<OrderStatusUpdateResponse>{
        return api.prepareOrder(orderId)
    }

    suspend fun verifyOrder(orderId : String, verificationCode: String) : Response<OrderStatusUpdateResponse>{
        return api.verifyOrder(orderId = orderId, verificationCode = verificationCode)
    }

    suspend fun completeOrder(orderId : String) : Response<OrderStatusUpdateResponse>{
        return api.completeOrder(orderId)
    }

    suspend fun getMenuList(businessId: String): Response<MenuListResponse> {
        return api.getMenuList(businessId)
    }

    suspend fun downloadMenuImage(menuId: String, imageId: String?,businessId: String
    ): Response<ResponseBody> {
        return api.downloadMenuImage(menuId, imageId, businessId)
    }

    suspend fun addMenuItem(businessId: String, request: MenuItemAddRequest): Response<MenuItemAddResponse> {
        return api.addMenuItem(businessId, request)
    }

    suspend fun uploadMenuImage(menuItemId: String, businessId: String, image: MultipartBody.Part): Response<List<ImageUploadResponse>>{
        return api.uploadMenuImage(menuItemId, businessId, image)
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

    suspend fun fetchETA(orderId : String) : Response<FetchETAResponse>{
        return api.fetchETA(orderId)
    }

    suspend fun getOrderSummary(request : BillingOrderSummaryRequest) : Response<BillingOrderSummaryResponse>{
        return api.getOrderSummary(request)
    }

    suspend fun getOrderSummaryReport(request : BillingOrderSummaryRequest) : Response<BillingOrderSummaryReportResponse>{
        return api.getOrderSummaryReport(request)
    }
}
