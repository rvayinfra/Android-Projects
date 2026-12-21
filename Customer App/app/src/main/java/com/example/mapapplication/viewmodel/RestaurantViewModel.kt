package com.example.mapapplication.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapapplication.model.childitems.CategoriesItem
import com.example.mapapplication.model.childitems.ItemList
import com.example.mapapplication.model.childitems.SessionTiming
import com.example.mapapplication.model.menuList.SessionTimingResponse
import com.example.mapapplication.model.data.OrderDetails
import com.example.mapapplication.model.data.OrderedItem
import com.example.mapapplication.model.menuList.CartItem
import com.example.mapapplication.model.requests.CouponValidateRequest
import com.example.mapapplication.model.requests.CouponValidationRequest
import com.example.mapapplication.model.requests.CreateOrderRequest
import com.example.mapapplication.model.requests.CreateOrderRequestBody
import com.example.mapapplication.model.requests.ItemsItem
import com.example.mapapplication.model.responses.CouponListItem
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.retrofit.UrlConstants.Companion.BASE_URL
import com.example.mapapplication.ui.activities.jetpackUI.screens.restaurantId
import com.example.mapapplication.ui.activities.jetpackUI.screens.restaurantName
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.ImageUtils
import com.example.mapapplication.utility.PlateType
import com.example.mapapplication.utility.SharedPrefManager
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.collections.isNullOrEmpty

class RestaurantViewModel(
    private val mainRepository: MainRepository,
    private val context: Context
) : ViewModel() {
    private val _dataList = mutableStateOf<List<CategoriesItem>>(emptyList())
    val dataList: State<List<CategoriesItem>> = _dataList
    private val _allItems = MutableLiveData<List<ItemList>>(emptyList())
    val allItems: LiveData<List<ItemList>> = _allItems
    var isReady by mutableStateOf(false)

    // Session info from /getMenuList
    private val _activeSessions = mutableStateOf<List<String>>(emptyList())
    val activeSessions: State<List<String>> = _activeSessions
    private val _nextSession = mutableStateOf<SessionTiming?>(null)
    val nextSession: State<SessionTiming?> = _nextSession
    private val _sessionTimings = mutableStateOf<List<SessionTiming>>(emptyList())
    val sessionTimings: State<List<SessionTiming>> = _sessionTimings

    private val _cartItems = mutableStateMapOf<String, CartItem>()
    val cartItems : SnapshotStateMap<String, CartItem> = _cartItems

    private val _startPaymentEvent = MutableSharedFlow<Unit>()
    val startPaymentEvent = _startPaymentEvent.asSharedFlow()

    private val _coupons = MutableStateFlow<List<CouponListItem?>>(emptyList())
    val coupons: StateFlow<List<CouponListItem?>> = _coupons

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    /*private val _appliedCoupon = mutableStateOf<CouponListItem?>(null)
    val appliedCoupon: State<CouponListItem?> = _appliedCoupon*/

    private val _appliedCoupon = MutableStateFlow<CouponListItem?>(null)
    val appliedCoupon = _appliedCoupon.asStateFlow()

    private val _navigateToCart = MutableStateFlow(false)
    val navigateToCart: StateFlow<Boolean> = _navigateToCart

    private val _paymentStatusUpdated = MutableLiveData<Boolean>()
    val paymentStatusUpdated: LiveData<Boolean> = _paymentStatusUpdated

    fun triggerPayment(/*totalAmount: Double*/) {
        viewModelScope.launch {
            _startPaymentEvent.emit(Unit)
        }
    }

    fun List<CategoriesItem>.getAllItems(): List<ItemList> {
        return flatMap { category ->
            category.itemList.orEmpty().filterNotNull()
        }.distinctBy { it.menuId ?:""}
    }


    /**
     * /getMenuList returns categories[].itemList plus session info (activeSessions, nextSession,
     * sessionTimings). Customers may only see/order items whose sessionAvailability is ALL_DAY
     * (or null) or one of the activeSessions. The backend should already filter; we filter
     * again so an out-of-session item can never be added to the cart.
     */
    fun fetchMenuItemsListAPI(businessId: String?) {
        viewModelScope.launch {
            // Clear the previous restaurant's session info
            _activeSessions.value = emptyList()
            _nextSession.value = null
            _sessionTimings.value = emptyList()
            try {
                val response = mainRepository.getMenuList(businessId)
                if (response.isSuccessful) {
                    val menu =response.body()?.menuListResonse?.menuItemList
                    val active = menu?.activeSessions.orEmpty().filterNotNull().map { it.uppercase() }
                    _activeSessions.value = active
                    _nextSession.value = menu?.nextSession?.toSessionTiming()
                    _sessionTimings.value =
                        menu?.sessionTimings.orEmpty().mapNotNull { it?.toSessionTiming() }

                    val categories = menu?.categories.orEmpty()
                    // 1️⃣ Map categories/items (without images), dropping empty categories
                    val tempList = categories.filterNotNull().map { cat ->
                        CategoriesItem(
                            name = cat.name,
                            itemList = cat.itemList.orEmpty().filterNotNull()
                                .filter { isInActiveSession(it.sessionAvailability, active) }
                                .map { item ->
                                ItemList(
                                    name = item.name,
                                    menuId = item.id,
                                    isAvailable = item.isAvailable == true,
                                    quantity = item.quantity.orEmpty(),
                                    halfPlateQuantity = item.halfPlateQuantity,
                                    menuType = item.menutype,
                                    description = item.description,
                                    isHalfPlateEnabled = item.isHalfPlateEnabled == true,
                                    halfPlateDescription = item.halfPlateDescription,
                                    price = item.price,
                                    ingredients = item.ingredients,
                                    halfPlatePrice = item.halfPlatePrice,
                                    category = item.category,
                                    sessionAvailability = item.sessionAvailability.orEmpty()
                                        .filterNotNull().map { it.uppercase() },
                                    imageId = item.images?.firstOrNull()?.id,
                                    image = null
                                )
                            }
                        )
                    }.filter { !it.itemList.isNullOrEmpty() }

                    // 2️⃣ Immediately update UI (without waiting for images)
                    _dataList.value = tempList
                    _allItems.value = tempList.getAllItems()

                    // 3️⃣ Download images in parallel; apply each result on the main thread
                    tempList.getAllItems().forEach { item ->
                        launch {
                            val bitmap = withContext(Dispatchers.IO) {
                                downloadMenuItemImageAPI(
                                    item.menuId,
                                    item.imageId,
                                    businessId,
                                    mainRepository
                                )
                            }
                            bitmap?.let { updateItemImage(item.menuId, it) }
                        }
                    }
                } else {
                    Log.e("MenuAPI", "Failed response: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("Exception", "Coroutine Exception $e")
            } finally {
                // Show the menu (or the empty state) instead of an endless spinner
                isReady = true
            }
        }
    }


    // Below function is while using Coil for loading images
    /*fun fetchMenuItemsListAPI(businessId: String?) {
        viewModelScope.launch {
            try {
                val response = mainRepository.getMenuList(businessId)
                if (response.isSuccessful) {
                    response.body()?.menuListResonse?.menuItemList?.categories?.let { categories ->

                        // Map categories/subcategories/items and generate image URLs
                        val tempList = categories.map { cat ->
                            CategoriesItem(
                                name = cat?.name,
                                subcategories = cat?.subcategories?.map { subCat ->
                                    SubcategoriesItem(
                                        name = subCat?.name,
                                        itemList = subCat?.itemList?.map { item ->
                                            ItemList(
                                                name = item?.name,
                                                menuId = item?.id,
                                                isAvailable = item?.isAvailable == true,
                                                itemType = item?.itemType,
                                                quantity = item?.quantity.toString(),
                                                halfPlateQuantity = item?.halfPlateQuantity,
                                                menuType = item?.menutype,
                                                description = item?.description,
                                                isHalfPlateEnabled = item?.isHalfPlateEnabled,
                                                halfPlateDescription = item?.halfPlateDescription,
                                                price = item?.price,
                                                ingredients = item?.ingredients,
                                                halfPlatePrice = item?.halfPlatePrice,
                                                category = item?.category,
                                                subcategory = item?.subcategory,
                                                imageId = item?.images?.firstOrNull()?.id,

                                                // ✅ Set Coil URL instead of Bitmap
                                                imageUrl = ImageUtils.getMenuImageUrl(
                                                    item?.id,
                                                    item?.images?.firstOrNull()?.id,
                                                    businessId
                                                )
                                            )
                                        }
                                    )
                                }
                            )
                        }

                        // Update LiveData for UI
                        _dataList.value = tempList
                        _allItems.value = tempList.getAllItems()
                        isReady = true
                    }
                } else {
                    Log.e("MenuAPI", "Failed response: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("MenuAPI", "Exception: ${e.message}", e)
            }
        }
    }*/



    private fun isInActiveSession(sessionAvailability: List<String?>?, activeSessions: List<String>): Boolean {
        val sessions = sessionAvailability.orEmpty().filterNotNull()
            .map { it.uppercase() }.filter { it.isNotBlank() }
        return sessions.isEmpty() || "ALL_DAY" in sessions || sessions.any { it in activeSessions }
    }

    private fun SessionTimingResponse.toSessionTiming(): SessionTiming? =
        session?.let { SessionTiming(it.uppercase(), open, close) }

    /** Must be called on the main thread so concurrent image results don't overwrite each other. */
    private fun updateItemImage(menuId: String?, bitmap: Bitmap) {
        if (menuId == null) return
        val updatedList = _dataList.value.map { category ->
            category.copy(
                itemList = category.itemList?.map { item ->
                    if (item?.menuId == menuId) item.copy(image = bitmap) else item
                }
            )
        }
        _dataList.value = updatedList
        _allItems.value = updatedList.getAllItems()
    }


   suspend fun downloadMenuItemImageAPI(menuId: String?, imageId: String?, businessId: String?,
                                        mainRepository : MainRepository): Bitmap?{
           return try {
                val imageResponse = mainRepository.getMenuImage(menuId,imageId,businessId)
                if (imageResponse.isSuccessful){
                    val bufferedInput = BufferedInputStream(imageResponse.body()?.byteStream())
                    BitmapFactory.decodeStream(bufferedInput)
                } else {
                    null
                }
            } catch (e: Exception) {
                Log.d("Menu Item is ", "Exception")
                Log.e("Exception", "Coroutine Exception Restaurant" + e.toString())
               null
            }
    }
    fun getCustomerTokenAPI(){
        viewModelScope.launch {
            try {
               val response = mainRepository.getCustomerToken()
               if (response.isSuccessful){
                  // SharedPrefManager.setStringPreference(Constants.CUSTOMER_TOKEN, response.body()?.loginResponse?.token)
               }
            } catch (e : Exception){
                Log.e("Exception", "GetCustomerToken Exception $e")
            }
        }
    }
    fun createOrderRequestAPI() {
        val itemsList = cartItems.map { (_, cartItem) ->
            val item = cartItem.item
            val quantity = cartItem.quantity
            /*val pricePerItem = (item?.price as? Number)?.toDouble() ?: 0.0
            val totalPrice = quantity * pricePerItem*/
            val pricePerItem = cartItem.unitPrice()
            val isHalfPlate = cartItem.plateType == PlateType.HALF
            val totalPrice = cartItem.rowTotal()

            ItemsItem(
                quantity = quantity,
                pricePerItem = pricePerItem,
                price = totalPrice,
                name = item?.name,
                id = item?.menuId,
                isHalfPlate = isHalfPlate
            )
        }

        val requestBody = CreateOrderRequestBody().apply {
            customerId = SharedPrefManager.getStringPreference(Constants.USER_ID)
            customerName = "test"
            businessId = restaurantId
            businessName = restaurantName
            items = itemsList
            coupon = appliedCoupon.value?.code.orEmpty()
            price = getSubtotal()
            discount = getDiscountAmount()
            finalPrice = getFinalTotal()
        }

        val request = CreateOrderRequest().apply {
            createOrderRequest = requestBody
        }

        viewModelScope.launch {
            try {
                val response = mainRepository.createOrder(request)
                if (response.isSuccessful){
                    SharedPrefManager.setStringPreference(Constants.ORDER_ID, response.body()?.createOrderResponse?.orderId)
                    SharedPrefManager.setStringPreference(Constants.PAYMENT_ID, response.body()?.createOrderResponse?.paymentId)
                    SharedPrefManager.setStringPreference(Constants.OTP_CODE,
                        response.body()?.createOrderResponse?.verificationCode.toString()
                    )
                    triggerPayment()
                } else {
                    // Backend rejects orders when the restaurant is closed or an item
                    // is outside the current session.
                    val error = response.errorBody()?.string()
                    Log.e("CreateOrder", "Failed ${response.code()}: $error")
                    Toast.makeText(
                        context,
                        "Couldn't place the order. The restaurant may be closed or some items aren't available right now.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e : Exception){
                Log.e("Exception", "createOrderRequest Exception $e")
            }
        }
    }
    /*fun createOrderRequest(createOrderRequest: CreateOrderRequest){
        viewModelScope.launch {
            try {
                val response = mainRepository.createOrder(createOrderRequest)
                if (response.isSuccessful){
                    SharedPrefManager.setStringPreference(Constants.ORDER_ID, response.body()?.createOrderResponse?.orderId)
                    SharedPrefManager.setStringPreference(Constants.PAYMENT_ID, response.body()?.createOrderResponse?.paymentId)
                    triggerPayment()
                }
            } catch (e : Exception){
                Log.e("Exception", "createOrderRequest Exception $e")
            }
        }
    }*/

    fun updatePaymentStatusAPI(orderId : String?){
        viewModelScope.launch {
            try {
                val response = mainRepository.updatePaymentStatus(orderId, true)
                if (response.isSuccessful){
                    Toast.makeText(context,response.body()?.response?.message, Toast.LENGTH_LONG).show()
                    _paymentStatusUpdated.postValue(true)
                } else {
                    _paymentStatusUpdated.postValue(false)
                }
            } catch (e : Exception){
                Log.e("Exception", "createOrderRequest Exception $e")
            }
        }
    }
    fun fetchDiscountCouponsAPI() {
       viewModelScope.launch {
            try {
                _isLoading.value = true
                val response = mainRepository.getAllCoupons()
                if (response.isSuccessful) {
                    val couponList = response.body()?.couponListResponse?.couponList ?: emptyList()
                    _coupons.value = couponList
                    Log.d("GetAll", "Coupons fetched: ${couponList.size}")
                } else {
                    Log.e("GetAll", "Failed: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("Coroutine Exception", "GetAllCoupons: $e")
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun validateDiscountCouponAPI(coupon: CouponListItem?){
        val request = CouponValidationRequest(coupon?.code, getSubtotal())
        val validateRequest = CouponValidateRequest().apply {
            couponValidationRequest = request
        }
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val response = mainRepository.validateCoupon(validateRequest)
                if (response.isSuccessful){
                    _appliedCoupon.value = coupon
                    _navigateToCart.value = true
                    Log.d("Coupon Validate","success "+response.body()?.response?.message)
                }
            } catch (e: Exception) {
                Log.e("Coroutine Exception", "GetAllCoupons: $e")
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun addItemToCart(item: ItemList?, plateType: PlateType = PlateType.FULL) {
        if (item?.isAvailable != true) return
        val key = item.menuId.toString() + "_" + plateType.name
        _cartItems[key] = _cartItems[key]?.copy(quantity = _cartItems[key]!!.quantity + 1)
            ?: CartItem(item, 1, plateType)
    }

    fun incrementItem(item: ItemList?, plateType: PlateType) {
        if (item?.isAvailable != true) return
        val key = item.menuId.toString() + "_" + plateType.name
        _cartItems[key]?.let {
            _cartItems[key] = it.copy(quantity = it.quantity + 1)
        }
    }

    fun decrementItem(item: ItemList?, plateType: PlateType) {
        if (item?.isAvailable != true) return
        val key = item.menuId.toString() + "_" + plateType.name
        _cartItems[key]?.let {
            if (it.quantity > 1) {
                _cartItems[key] = it.copy(quantity = it.quantity - 1)
            } else {
                _cartItems.remove(key)
            }
        }
    }

    fun getItemQuantity(item: ItemList?): Int {
        val halfKey = item?.menuId.toString() + "_" + PlateType.HALF.name
        val fullKey = item?.menuId.toString() + "_" + PlateType.FULL.name

        return (_cartItems[halfKey]?.quantity ?: 0) + (_cartItems[fullKey]?.quantity ?: 0)
    }

    fun getItemPlateQuantities(item: ItemList?): Map<PlateType, Int> {
        val result = mutableMapOf<PlateType, Int>()
        PlateType.values().forEach { type ->
            val key = item?.menuId.toString() + "_" + type.name
            _cartItems[key]?.let {
                result[type] = it.quantity
            }
        }
        return result
    }
    fun getTotalItemCount(): Int {
        return _cartItems.values.sumOf { it.quantity }
    }

    fun getTotalCartAmount(): Double {
        var total = 0.0
        for (item in _cartItems.values) {
            val price : Double = (item.item?.price ?: 0.0) as Double
            total += price * item.quantity
        }
        val coupon = _appliedCoupon.value
        return if (coupon != null) {
            val discountPercent = (coupon.discountPercent ?: 0.0) as Double
            val maxDiscount = (coupon.maxDiscountAmount ?: 0.0) as Double
            val discountAmount = (discountPercent / 100) * total
            val finalDiscount = minOf(discountAmount, maxDiscount)
            total - finalDiscount
        } else {
            total
        }
    }

    fun getSubtotal(): Double {
       /* var total = 0.0
        for (item in _cartItems.values) {
            val price = (item.item?.price ?: 0.0) as Double
            total += price * item.quantity
        }
        return total*/
        return _cartItems.values.sumOf { it.rowTotal() }
    }

    fun getDiscountAmount(): Double {
        val subtotal = getSubtotal()
        val coupon = _appliedCoupon.value
        return if (coupon != null) {
            val discountPercent = (coupon.discountPercent ?: 0.0) as Double
            val maxDiscount = (coupon.maxDiscountAmount ?: 0.0) as Double
            val discount = (discountPercent / 100) * subtotal
            minOf(discount, maxDiscount)
        } else {
            0.0
        }
    }

    fun getFinalTotal(): Double {
        val subtotal = getSubtotal()
        val discount = getDiscountAmount()
        val taxableAmount = subtotal - discount
        return taxableAmount
    }
    fun getFinalTotalWithGST(): Double {
       /* val subtotal = getSubtotal()
        val discount = getDiscountAmount()
        val taxableAmount = subtotal - discount
          val cgst = taxableAmount * 0.025
          val sgst = taxableAmount * 0.025
        return taxableAmount + cgst + sgst*/
        val taxableAmount = getFinalTotal()
        val cgst = taxableAmount * 0.025
        val sgst = taxableAmount * 0.025
        return taxableAmount + getPlatformFee() + cgst + sgst
    }

    /** Flat platform fee added to every order (not taxed). Zero for an empty cart. */
    fun getPlatformFee(): Double = if (_cartItems.isEmpty()) 0.0 else PLATFORM_FEE
    fun getCGST(): Double {
       // return (getSubtotal() - getDiscountAmount()) * 0.025
        return getFinalTotal() * 0.025
    }

    fun getSGST(): Double {
       // return (getSubtotal() - getDiscountAmount()) * 0.025
        return getFinalTotal() * 0.025
    }
    fun generateInvoiceNumber(): String {
        val prefix = "INV"
        val code = "NH3"
        val staticZeros = "0000"

        val dateFormat = SimpleDateFormat("yyMMdd", Locale.getDefault())
        val datePart = dateFormat.format(Date())

        return "$prefix$code$staticZeros$datePart"
    }
    private fun createOrderId(): String {
        return "ORD_${System.currentTimeMillis()}"
    }
    fun createOrderDetails(
        restaurantName: String,
        businessId: String,
        locationPoint: LatLng?,
        address: String?,
        ): OrderDetails {
        val invoiceNumber = generateInvoiceNumber()
        val itemCount = getTotalItemCount()
        val totalAmount = getFinalTotalWithGST()
        return OrderDetails(
            restaurantName = restaurantName,
            restaurantId = businessId,
            invoiceNumber = invoiceNumber,
            orderNumber = createOrderId(),
            totalAmount = totalAmount,
            locationPoint = locationPoint,
            address = address,
            totalItemCount = itemCount,
            orderId = SharedPrefManager.getStringPreference(Constants.ORDER_ID),
            orderedItems = getOrderedItems()
        )
    }
    fun resetNavigation() {
        _navigateToCart.value = false
    }
    fun clearCoupon() {
        _appliedCoupon.value = null
    }

    fun getOrderedItems(): List<OrderedItem> {
        return _cartItems.values.mapNotNull { cartItem ->
            val food = cartItem.item ?: return@mapNotNull null

            val unitPrice = cartItem.unitPrice()

            OrderedItem(
                itemId = food.menuId.toString(),
                itemName = food.name.toString(),
                plateType = cartItem.plateType,
                quantity = cartItem.quantity,
                unitPrice = unitPrice,
                rowTotal = unitPrice * cartItem.quantity
            )
        }
    }

    companion object {
        const val PLATFORM_FEE = 10.0
    }
}