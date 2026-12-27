package com.example.restaurantapp.network

import com.example.adminapp.model.response.MenuItemAddResponse
import com.example.adminapp.model.response.MenuItemsUpdateResponse
import com.example.restaurantapp.model.request.BillingOrderSummaryRequest
import com.example.restaurantapp.model.request.MenuItemAddRequest
import com.example.restaurantapp.model.request.MenuItemUpdateRequest
import com.example.restaurantapp.model.request.SessionTimingsUpdateRequest
import com.example.restaurantapp.model.request.TemporaryCloseUpdateRequest
import com.example.restaurantapp.model.response.BusinessSettingsResponse
import com.example.restaurantapp.model.response.BillingOrderSummaryReportResponse
import com.example.restaurantapp.model.response.BillingOrderSummaryResponse
import com.example.restaurantapp.model.response.BusinessDetailsResponse
import com.example.restaurantapp.model.response.FetchETAResponse
import com.example.restaurantapp.model.response.FetchNewOrdersListResponse
import com.example.restaurantapp.model.response.ImageUploadResponse
import com.example.restaurantapp.model.response.MasterDataSyncResponse
import com.example.restaurantapp.model.response.MenuListResponse
import com.example.restaurantapp.model.response.MenuTimingsResponse
import com.example.restaurantapp.model.response.OrderStatusUpdateResponse
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface SecureApiService {
    @GET("masterDataSync")
    suspend fun masterDataSync(): Response<MasterDataSyncResponse>

    @GET("getBusiness/{businessId}")
    suspend fun getBusinessDetails(@Path("businessId") businessId: String?): Response<BusinessDetailsResponse>

    @GET("orders/fetchNewOrders/{businessId}")
    suspend fun fetchNewOrders(@Path("businessId") businessId: String?, @Query("from") from: String?): Response<FetchNewOrdersListResponse>

    @GET("orders/fetchOrders/{businessId}")
    suspend fun fetchOrders(@Path("businessId") businessId: String?): Response<FetchNewOrdersListResponse>

    @POST("orders/acceptOrder/{orderId}")
    suspend fun acceptOrder(
        @Path("orderId") orderId : String
    ) : Response<OrderStatusUpdateResponse>

    @POST("orders/orderPrepared/{orderId}")
    suspend fun prepareOrder(
        @Path("orderId") orderId : String
    ) : Response<OrderStatusUpdateResponse>

    @POST("orders/verifyOrder/{orderId}")
    suspend fun verifyOrder(
        @Path("orderId") orderId: String,
        @Query("verificationCode") verificationCode: String
    ): Response<OrderStatusUpdateResponse>

    @POST("orders/orderCompleted/{orderId}")
    suspend fun completeOrder(
        @Path("orderId") orderId : String
    ) : Response<OrderStatusUpdateResponse>

    @GET("getMenuList/{businessId}")
    suspend fun getMenuList(@Path("businessId") businessId: String): Response<MenuListResponse>

    @GET("images/menuImages")
    suspend fun downloadMenuImage(
        @Query("menuId") menuId: String,
        @Query("imageId") imageId: String?,
        @Query("businessId") businessId: String,
    ): Response<ResponseBody>

    @POST("addMenuItem/{businessId}")
    suspend fun addMenuItem(
        @Path("businessId") businessId: String,
        @Body request: MenuItemAddRequest
    ): Response<MenuItemAddResponse>

    @Multipart
    @POST("uploadImages/{menuItemId}/{businessId}")
    suspend fun uploadMenuImage(
        @Path("menuItemId") menuItemId: String,
        @Path("businessId") businessId: String,
        @Part image: MultipartBody.Part
    ): Response<List<ImageUploadResponse>>

    @POST("updateMenuItem/{businessId}")
    suspend fun updateMenuItem(
        @Path("businessId") businessId: String,
        @Body request: MenuItemUpdateRequest
    ): Response<MenuItemsUpdateResponse>

    // ---- Restaurant timings ----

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

    @GET("orders/fetchETA/{orderId}")
    suspend fun fetchETA(@Path("orderId") orderId: String?) : Response<FetchETAResponse>

    @POST("orders/getOrderSummary")
    suspend fun getOrderSummary(@Body request: BillingOrderSummaryRequest) : Response<BillingOrderSummaryResponse>

    @POST("orders/getOrderSummaryReport")
    suspend fun getOrderSummaryReport(@Body request: BillingOrderSummaryRequest) : Response<BillingOrderSummaryReportResponse>
}