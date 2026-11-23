package com.example.mapapplication.retrofit


import com.example.mapapplication.model.menuList.MenuListResponse
import com.example.mapapplication.model.requests.BusinessListRequest
import com.example.mapapplication.model.requests.CouponValidateRequest
import com.example.mapapplication.model.requests.CreateOrderRequest
import com.example.mapapplication.model.requests.LoginTokenRequest
import com.example.mapapplication.model.requests.SignUpRequest
import com.example.mapapplication.model.requests.UpdateETARequest
import com.example.mapapplication.model.responses.BusinessListResponse
import com.example.mapapplication.model.responses.CouponListResponse
import com.example.mapapplication.model.responses.CouponValidateResponse
import com.example.mapapplication.model.responses.CreateOrderResponse
import com.example.mapapplication.model.responses.DirectionResponse
import com.example.mapapplication.model.responses.LoginTokenResponse
import com.example.mapapplication.model.responses.OrderStatusFetchResponse
import com.example.mapapplication.model.responses.OrdersHistoryResponse
import com.example.mapapplication.model.responses.SignInResponse
import com.example.mapapplication.model.responses.SignUpResponse
import com.example.mapapplication.model.responses.UpdateETAResponse
import com.example.mapapplication.model.responses.UpdatePaymentResponse
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryName
import retrofit2.http.Url

interface ApiInterface {

    @Headers("Content-Type: application/json")
    @POST("customer/signup")
    fun doCustomerSignUp(@Body request: SignUpRequest): Call<SignUpResponse>

    @Headers("Content-Type: application/json")
    @GET("customer/login")
    fun doCustomerLogin(@Query("mobileNumber") mobileNumber : String?): Call<SignInResponse>

    @POST("customer/validateOtp")
    fun validateOtp(@Query("userId") userId : String?, @Query("otp") otp : String?): Call<SignUpResponse>

    @Headers("Content-Type: application/json")
    @GET("customer/fetchToken")
    fun fetchToken(@Query("userId") userId : String?, @Query("deviceId") deviceId : String?): Call<LoginTokenResponse>

    @Headers("Content-Type: application/json")
    @POST("customer/getBusinessListWithinShape")
   suspend fun getRestaurants2(@Body request: BusinessListRequest/*, @Header("Authorization") authToken: String*/): Response<BusinessListResponse>

    @GET
    suspend fun getDirections2(
        @Url url: String,
        @Query("origin") origin: String,
        @Query("destination") destination: String,
        @Query("mode") mode: String,
        @Query("departure_time") departureTime: String = "now",
        @Query("traffic_model") trafficModel: String = "best_guess",
        @Query("key") key: String
    ): Response<DirectionResponse>

    @Headers("Content-Type: application/json")
    @POST("login")
    fun getAccessToken(@Body loginRequest: LoginTokenRequest) : Call<LoginTokenResponse>

    @Headers("Content-Type: application/json")
    @GET("images/businessImages")
    suspend fun getBusinessImage(@Query("businessId") businessId : String?, @Query("imageId") imageId : String?) : Response<ResponseBody>

    @Headers("Content-Type: application/json")
    @GET("getMenuList/{value}")
    suspend fun getMenuList(@Path("value") value : String?) : Response<MenuListResponse>

    @Headers("Content-Type: application/json")
    @GET("images/menuImages")
    suspend fun getMenuImage(@Query("menuId") menuId : String?, @Query("imageId") imageId: String?, @Query("businessId") businessId: String?) : Response<ResponseBody>

    @Headers("Content-Type: application/json")
    @GET("customer/fetchToken")
    suspend fun getCustomerToken(@Query("userId") userId: String?, @Query("deviceId") deviceId : String?) : Response<LoginTokenResponse>

    @Headers("Content-Type: application/json")
    @POST("orders/createOrder")
    suspend fun createOrder( @Header("Use-Customer-Token") useCustomerToken: String = "true",@Body createOrderRequest: CreateOrderRequest): Response<CreateOrderResponse>

    @Headers("Content-Type: application/json")
    @POST("orders/updatePaymentStatus/{value}")
    suspend fun updatePaymentStatus(@Header("Use-Customer-Token") useCustomerToken: String = "true",@Path("value") value : String?, @Query("isPaymentSuccessfull") isPaymentSuccessfull : Boolean): Response<UpdatePaymentResponse>

    @Headers("Content-Type: application/json")
    @GET("coupons/getAll")
    suspend fun getAllCoupons(): Response<CouponListResponse>

    @Headers("Content-Type: application/json")
    @POST("coupons/validate")
    suspend fun validateCoupon(@Body couponValidateRequest: CouponValidateRequest): Response<CouponValidateResponse>

    @Headers("Content-Type: application/json")
    @POST("orders/updateETA")
    suspend fun updateETA(@Body updateETARequest: UpdateETARequest): Response<UpdateETAResponse>

    @Headers("Content-Type: application/json")
    @GET("orders/fetchOrderStatus/{value}")
    suspend fun fetchOrderStatus(@Path("value") value : String?) : Response<OrderStatusFetchResponse>

    @Headers("Content-Type: application/json")
    @GET("orders/getOrderHistory/{value}")
    suspend fun fetchOrdersHistory(@Path("value") value : String?) : Response<OrdersHistoryResponse>
}