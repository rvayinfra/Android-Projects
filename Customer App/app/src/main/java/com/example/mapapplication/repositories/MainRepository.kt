package com.example.mapapplication.repositories

import android.R
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.mapapplication.model.menuList.MenuListResponse
import com.example.mapapplication.model.requests.BusinessListRequest
import com.example.mapapplication.model.requests.CouponValidateRequest
import com.example.mapapplication.model.requests.CreateOrderRequest
import com.example.mapapplication.model.requests.LoginTokenRequest
import com.example.mapapplication.model.requests.RouteMatrixRequest
import com.example.mapapplication.model.requests.RoutesRequest
import com.example.mapapplication.model.responses.RouteMatrixElement
import com.example.mapapplication.model.requests.SignUpRequest
import com.example.mapapplication.model.requests.UpdateETARequest
import com.example.mapapplication.model.responses.BusinessListResponse
import com.example.mapapplication.model.responses.CouponListResponse
import com.example.mapapplication.model.responses.CouponValidateResponse
import com.example.mapapplication.model.responses.CreateOrderResponse
import com.example.mapapplication.model.responses.DirectionResponse
import com.example.mapapplication.model.responses.LoginResponse
import com.example.mapapplication.model.responses.LoginTokenResponse
import com.example.mapapplication.model.responses.OrderStatusFetchResponse
import com.example.mapapplication.model.responses.OrdersHistoryResponse
import com.example.mapapplication.model.responses.RoutesResponse
import com.example.mapapplication.model.responses.SignInResponse
import com.example.mapapplication.model.responses.SignUpResponse
import com.example.mapapplication.model.responses.UpdateETAResponse
import com.example.mapapplication.model.responses.UpdatePaymentResponse
import com.example.mapapplication.retrofit.RetrofitBuilder
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response

class MainRepository(private val context: Context) {
    fun doCustomerSignUp(signUpRequest: SignUpRequest) : Call<SignUpResponse> =
        RetrofitBuilder.unauthenticatedApiInterface.doCustomerSignUp(signUpRequest)

    fun doCustomerLogin(mobileNumber: String?) : Call<SignInResponse> =
        RetrofitBuilder.unauthenticatedApiInterface.doCustomerLogin(mobileNumber)

    fun otpValidation(userId : String?, otp : String?) : Call<SignUpResponse> =
        RetrofitBuilder.unauthenticatedApiInterface.validateOtp(userId,otp)

    fun fetchToken(userId : String?, deviceId : String?) : Call<LoginTokenResponse> =
        RetrofitBuilder.unauthenticatedApiInterface.fetchToken(userId,deviceId)

    fun getAccessToken(loginRequest: LoginTokenRequest) : Call<LoginTokenResponse> =
        RetrofitBuilder.unauthenticatedApiInterface.getAccessToken(loginRequest)

    suspend fun getRestaurants2(businessListRequest: BusinessListRequest/*, token: String*/) :Response<BusinessListResponse> {
       return RetrofitBuilder.apiInterface.getRestaurants2(businessListRequest)
    }

    suspend fun getDirections2(
        url: String,
        origin: String,
        destination: String
    ): Response<DirectionResponse> {
        return RetrofitBuilder.apiInterface.getDirections2(
            url = url,
            origin = origin,
            destination = destination,
            mode = "driving",
            departureTime = "now",
            trafficModel = "best_guess",
            key = "AIzaSyBOQKzObFedWWYsodnbq6ZCosl10ob5Cu0"
           // key = "AIzaSyA5BYIt5k15FIIQapNFf3D_ZFvIt4QqtDQ"
            //key = "AIzaSyCbPuSDnm2wOGZvu409maKNLxPO68Qd7dg"
        )
    }


    /**
     * computeRoutes. Pass the smallest [fieldMask] the caller needs: Google bills and
     * computes less, and the response is much smaller (steps are the bulk of it).
     */
    suspend fun getNewDirections(
        request: RoutesRequest,
        fieldMask: String
    ): Response<RoutesResponse> {

        // Google rejects polylineQuality (400 INVALID_ARGUMENT) unless the mask asks for a polyline
        val safeRequest =
            if (fieldMask.contains("polyline")) request
            else request.copy(polylineQuality = null)

        return RetrofitBuilder.googleRoutesApiInterface.computeRoutes(
            request = safeRequest,
            apiKey = GOOGLE_ROUTES_API_KEY,
            fieldMask = fieldMask
        )
    }

    /** Batch ETA for 1 origin x N destinations in a single request. */
    suspend fun computeRouteMatrix(
        request: RouteMatrixRequest
    ): Response<List<RouteMatrixElement>> {

        return RetrofitBuilder.googleRoutesApiInterface.computeRouteMatrix(
            request = request,
            apiKey = GOOGLE_ROUTES_API_KEY,
            fieldMask = RoutesFieldMask.MATRIX_ETA
        )
    }


    suspend fun getBusinessImage(businessId : String?, imageId : String?) : Response<ResponseBody> {
        return RetrofitBuilder.apiInterface.getBusinessImage(businessId, imageId)
    }

    suspend fun getMenuList(businessId: String?) : Response<MenuListResponse>{
        return RetrofitBuilder.apiInterface.getMenuList(businessId)
    }

    suspend fun getMenuImage(menuId : String?, imageId: String?, businessId : String?) : Response<ResponseBody> {
        return RetrofitBuilder.apiInterface.getMenuImage(menuId,imageId,businessId)
    }

    suspend fun getCustomerToken() : Response<LoginTokenResponse>{
        return RetrofitBuilder.apiInterface.getCustomerToken("6873ac7f6d42c850d95fb259","63f82a7a-6f4a-4bac-acda-dab30ffdfd73")
    }

    suspend fun createOrder(createOrderRequest: CreateOrderRequest) : Response<CreateOrderResponse>{
        return RetrofitBuilder.apiInterface.createOrder("true",createOrderRequest)
    }

    suspend fun updatePaymentStatus(orderId : String?,isPaymentSuccessfull : Boolean): Response<UpdatePaymentResponse>{
        return RetrofitBuilder.apiInterface.updatePaymentStatus("true",orderId, isPaymentSuccessfull)
    }
    suspend fun getAllCoupons(): Response<CouponListResponse>{
        return RetrofitBuilder.apiInterface.getAllCoupons()
    }

    suspend fun validateCoupon(couponValidateRequest: CouponValidateRequest) : Response<CouponValidateResponse>{
        return RetrofitBuilder.apiInterface.validateCoupon(couponValidateRequest)
    }

    suspend fun updateETA(updateETARequest: UpdateETARequest) : Response<UpdateETAResponse>{
        return RetrofitBuilder.apiInterface.updateETA(updateETARequest)
    }

    suspend fun fetchOrderStatus(orderID: String?) : Response<OrderStatusFetchResponse>{
        return RetrofitBuilder.apiInterface.fetchOrderStatus(orderID)
    }

    suspend fun fetchOrdersHistory(userId: String?) : Response<OrdersHistoryResponse> {
        return RetrofitBuilder.apiInterface.fetchOrdersHistory(userId)
    }

    private val _locationLiveData = MutableLiveData<Location>()
    val locationLiveData: LiveData<Location> get() = _locationLiveData
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun startLocationUpdates() {
        val locationRequest = LocationRequest.create().apply {
            interval = 2000
            fastestInterval = 5000
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }
        // Request location updates
        try {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        } catch (e: SecurityException){
            Log.e("Location Exception", "SecurityException "+e.toString())
        }
    }
    private val locationCallback = object : LocationCallback() {

        override fun onLocationResult(locationResult: LocationResult) {
            super.onLocationResult(locationResult)

            locationResult.lastLocation?.let { location ->
                _locationLiveData.postValue(location)
            }
        }
    }
   /* private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult?) {
            locationResult?.let {
                // Update LiveData with new location
                _locationLiveData.postValue(it.lastLocation)
            }
        }
    }*/
    suspend fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}