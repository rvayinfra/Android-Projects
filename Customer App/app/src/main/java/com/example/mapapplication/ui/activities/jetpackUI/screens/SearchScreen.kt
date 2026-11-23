package com.example.mapapplication.ui.activities.jetpackUI.screens

import android.annotation.SuppressLint
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mapapplication.R
import com.example.mapapplication.model.childitems.ItemList
import com.example.mapapplication.viewmodel.RestaurantViewModel

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Scaffold
import androidx.compose.material.ScaffoldState
import androidx.compose.material.SnackbarDuration
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarResult
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.rememberScaffoldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.alpha
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.mapapplication.retrofit.UrlConstants.Companion.BASE_URL
import com.example.mapapplication.ui.Theme.BottleGreen
import com.example.mapapplication.utility.Constants.Companion.BUSINESS_ID
import com.example.mapapplication.utility.PlateType
import com.example.mapapplication.utility.SharedPrefManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.collections.orEmpty


@SuppressLint("UnrememberedMutableState", "UnusedMaterialScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(viewModel: RestaurantViewModel, navController: NavController) {
    val allItems by viewModel.allItems.observeAsState(emptyList())
    var query by remember { mutableStateOf("") }
    val context = LocalContext.current

    val businessId = SharedPrefManager.getStringPreference(BUSINESS_ID)
    Log.d("AllItems", "allitems " + allItems)
    val filteredItems = if (query.length >= 2) {
        allItems.filter {
            it.isAvailable == true &&
                    it.name?.contains(query, ignoreCase = true) == true
        }
    } else {
        emptyList()
    }


    var showPlateDialog by remember { mutableStateOf<ItemList?>(null) }
    //var showBottomDialog by remember { mutableStateOf(false) }
    //var showCartDialog by remember {mutableStateOf(false)}
    var showBottomDialog2 by remember { mutableStateOf(false) }

    //var showRepeatDialogItem by remember { mutableStateOf<ItemList?>(null) }
    var showCustomizationDialogItem by remember { mutableStateOf<ItemList?>(null) }
    var selectedItem by remember { mutableStateOf<ItemList?>(null) }
    var plateQuantitiesStaggred by remember { mutableStateOf(0) }
    var totalCount by remember { mutableStateOf(0) }
    totalCount = viewModel.getTotalItemCount()
    val isBottomCartVisible = totalCount > 0
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    if (showBottomDialog2) {
        selectedItem?.let { item ->
            //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
            //showCartDialog = false
            val selectedItemCount = viewModel.getItemPlateQuantities(item).values.sum()
            ModalBottomSheet(
                onDismissRequest = { showBottomDialog2 = false },
                sheetState = sheetState,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                dragHandle = null // 🔥 Key fix
            ) {
                selectedItem?.let { item ->
                    val imageBitmap = item.image?.asImageBitmap()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.8f)
                    ) {
                        imageBitmap?.let {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .heightIn(min = 200.dp, max = 300.dp)
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            ) {
                                Image(
                                    bitmap = imageBitmap,
                                    contentDescription = item.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )

                                IconButton(
                                    onClick = { showBottomDialog2 = false
                                                 //showCartDialog = true
                                                 //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                                 totalCount = viewModel.getTotalItemCount()
                                              },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .background(Color.White.copy(alpha = 0.7f), shape = CircleShape)
                                        .size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = Color.Black
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 16.dp, vertical = 16.dp)
                                .alpha(if (item.isAvailable) 1f else 0.45f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = item.name.orEmpty(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )

                                if (!item.isAvailable) {
                                    Text(
                                        text = "Currently Unavailable",
                                        color = Color.Red,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else if (selectedItemCount == 0) {
                                    Button(
                                        onClick = {

                                            if (item.isHalfPlateEnabled == true) {
                                                showPlateDialog = item
                                            } else {
                                                viewModel.addItemToCart(item, PlateType.FULL) // assuming full by default
                                                //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                                totalCount = viewModel.getTotalItemCount()
                                                showBottomDialog2 = false
                                            }
                                        },
                                        modifier = Modifier
                                            .height(40.dp)
                                            .width(120.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                                    ) {
                                        Text("ADD", fontSize = 15.sp, color = Color.Green)
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .height(40.dp)
                                            .background(Color.White, RoundedCornerShape(8.dp))
                                            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp)),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = {

                                            if (item.isHalfPlateEnabled == true) {
                                                showCustomizationDialogItem = item
                                            } else {
                                                viewModel.decrementItem(item,PlateType.FULL)
                                               // showCartDialog = false
                                            }
                                            //viewModel.decrementItem(item, PlateType.FULL)
                                            //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                        }) {
                                            Icon(
                                                Icons.Default.Remove,
                                                contentDescription = "Remove",
                                                tint = Color.Green
                                            )
                                        }

                                        Text(
                                            text = selectedItemCount.toString(),
                                            fontSize = 15.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        )

                                        IconButton(onClick = {

                                            if (item.isHalfPlateEnabled == true) {
                                                showCustomizationDialogItem = item
                                            } else {
                                                viewModel.incrementItem(item,PlateType.FULL)
                                               // showCartDialog = false
                                            }
                                            //viewModel.incrementItem(item, PlateType.FULL)
                                            //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                        }) {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = "Add",
                                                tint = Color.Green
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "₹"+item.price.toString(),
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = item.description.orEmpty(),
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .statusBarsPadding()
        ) {
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 22.sp,
                    color = Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(65.dp)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .background(Color.LightGray, shape = RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp), // Inner text padding
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier
                                // .size(24.dp)
                                .clickable { navController.popBackStack() }
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Search for dishes",
                                    color = Color.Gray,
                                    fontSize = 18.sp
                                )
                            }
                            innerTextField()
                        }

                        if (query.isEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                //modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                modifier = Modifier
                                    //  .size(20.dp)
                                    .clickable { query = "" }
                            )
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))


            if (query.trim().isEmpty() || query.length == 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    StaggeredGridList(
                        allItems,
                        viewModel,
                        isBottomCartVisible,
                        onItemClick = { item ->
                            if (item.isAvailable == true) {
                                selectedItem = item
                                showBottomDialog2 = true
                            }
                        }
                    )
                }
            } else {
                LazyColumn(state = listState,modifier = Modifier
                    .padding(bottom = if (isBottomCartVisible) 88.dp else 0.dp)) {
                    itemsIndexed(filteredItems) { index, item ->
                        val plateQuantities = viewModel.getItemPlateQuantities(item)
                        Column {
                            FoodListItem(
                                item,
                                onAddClicked = {
                                    selectedItem = item
                                    if (item.isHalfPlateEnabled == true) {
                                        showPlateDialog = item
                                    } else {
                                        viewModel.addItemToCart(
                                            item,
                                            PlateType.FULL
                                        ) // assuming full by default
                                        //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                        totalCount = viewModel.getTotalItemCount()
                                    }
                                },
                                onIncrement = {
                                    if (item.isHalfPlateEnabled == true) {
                                        showCustomizationDialogItem = item
                                    } else {
                                        viewModel.incrementItem(item, PlateType.FULL)
                                        //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                        totalCount = viewModel.getTotalItemCount()
                                       // showCartDialog = true
                                    }
                                },
                                onDecrement = {
                                    if (item.isHalfPlateEnabled == true) {
                                        showCustomizationDialogItem = item
                                    } else {
                                        viewModel.decrementItem(item, PlateType.FULL)
                                       // plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                        totalCount = viewModel.getTotalItemCount()
                                        //showCartDialog = true
                                    }
                                },
                                quantity = plateQuantities.values.sum()
                            )
                            if (index == filteredItems.lastIndex) {
                                Spacer(modifier = Modifier.height(20.dp)) // Adjust as needed
                            } else {
                                Divider(
                                    thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.1f),
                                    modifier = Modifier.padding(
                                        start = 16.dp, end = 16.dp, top = 30.dp, bottom = 20.dp
                                    )
                                )
                            }
                        }
                    }
                }
            }


            if (showCustomizationDialogItem != null) {
                val item = showCustomizationDialogItem!!
                val plateQuantities = viewModel.getItemPlateQuantities(item)
                CustomizationDialog(
                    item = item,
                    plateQuantities = plateQuantities,
                    onDismiss = {
                        showCustomizationDialogItem = null
                    },
                    onIncrement = { type ->
                        viewModel.incrementItem(item, type)
                        //showCartDialog = true
                        //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                        totalCount = viewModel.getTotalItemCount()
                    },
                    onDecrement = { type ->
                        viewModel.decrementItem(item, type)
                        //showCartDialog = true
                        //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                        totalCount = viewModel.getTotalItemCount()
                    },
                    onAddNewType = {
                        //showCartDialog = true
                        showPlateDialog = item // open Half/Full dialog
                        showCustomizationDialogItem = null
                    }
                )
            }


            /*To Show Cart Alert Dialog */
            if (showPlateDialog != null) {
                val item = showPlateDialog!!
                var selectedPlate by remember { mutableStateOf<PlateType?>(null) }

                AlertDialog(
                    onDismissRequest = { showPlateDialog = null },
                    title = { Text("Choose Portion Size") },
                    text = {
                        Column {
                            Text("Select portion size for ${item.name}")
                            Spacer(modifier = Modifier.height(16.dp))

                            // Half Plate Option
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedPlate = PlateType.HALF }
                                    .padding(vertical = 8.dp)
                            ) {
                                RadioButton(
                                    selected = selectedPlate == PlateType.HALF,
                                    onClick = { selectedPlate = PlateType.HALF }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Half Plate")
                                Spacer(modifier = Modifier.weight(1f))
                                Text("₹${item.halfPlatePrice}")
                            }

                            // Full Plate Option
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedPlate = PlateType.FULL }
                                    .padding(vertical = 8.dp)
                            ) {
                                RadioButton(
                                    selected = selectedPlate == PlateType.FULL,
                                    onClick = { selectedPlate = PlateType.FULL }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Full Plate")
                                Spacer(modifier = Modifier.weight(1f))
                                Text("₹${item.price}")
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                selectedPlate?.let {
                                    viewModel.addItemToCart(item, it)
                                    showPlateDialog = null
                                    showBottomDialog2 = false
                                    totalCount = viewModel.getTotalItemCount()
                                }
                            },
                            enabled = selectedPlate != null
                        ) {
                            Text("Add to Cart")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPlateDialog = null }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
        // ✅ Overlay (simulates blur) when dialog is visible
        if (showBottomDialog2) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)) // adjust alpha as needed
            )
        }
        if (isBottomCartVisible) {
            Log.d("Total Items, ","total iitemssss "+viewModel.cartItems.values.sumOf { it.quantity })
            Log.d("Total Items2, ","total iitemssss2 "+viewModel.cartItems.size)
            //val totalItemCount = viewModel.cartItems.values.sumOf { it.quantity }
            BottomCartBar(itemCount = totalCount, navController = navController)
        }
        LaunchedEffect(isBottomCartVisible) {
            if (isBottomCartVisible) {
                if (filteredItems.isNotEmpty() && selectedItem?.equals(filteredItems.get(filteredItems.lastIndex)) == true) {
                    coroutineScope.launch {
                        delay(100)
                        listState.animateScrollToItem(filteredItems.lastIndex)
                    }
                }
            }
        }
    }
}


@Composable
fun FoodListItem(
    item: ItemList?,
    onAddClicked: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    quantity: Int
) {
    val isAvailable = item?.isAvailable == true

    val disabledColor = Color.Gray.copy(alpha = 0.5f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .alpha(if (isAvailable) 1f else 0.45f)
    ) {

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
        ) {
            item?.menuType?.let { type ->
                val image = if (type == "VEG")
                    R.drawable.veg_icon
                else
                    R.drawable.nonveg_icon

                Image(
                    painter = painterResource(id = image),
                    contentDescription = if (type == "VEG") "Veg" else "NON-VEG",
                    modifier = Modifier.padding(0.dp)
                )
            }

            item?.name?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isAvailable) Color.Black else Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "₹" + item?.price.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isAvailable) Color.Black else Color.Gray
            )

            Spacer(modifier = Modifier.height(6.dp))

            item?.description?.let {
                ExpandableText(it)
            }

            // Show unavailable status
            if (!isAvailable) {
                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Currently Unavailable",
                    color = Color.Red,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .width(150.dp)
                .height(150.dp)
        ) {

            item?.image?.asImageBitmap()?.let {
                Image(
                    bitmap = it,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(15.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            if (isAvailable) {

                if (quantity == 0) {

                    Button(
                        onClick = onAddClicked,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = 20.dp)
                            .height(40.dp)
                            .width(120.dp),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        Text(
                            "ADD",
                            fontSize = 15.sp,
                            color = Color.Green
                        )
                    }

                } else {

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = 20.dp)
                            .height(40.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(
                                1.dp,
                                Color.Gray,
                                RoundedCornerShape(8.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        IconButton(onClick = onDecrement) {
                            Icon(
                                Icons.Default.Remove,
                                contentDescription = "Remove",
                                tint = Color.Green
                            )
                        }

                        Text(
                            text = quantity.toString(),
                            fontSize = 15.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        IconButton(onClick = onIncrement) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add",
                                tint = Color.Green
                            )
                        }
                    }
                }

            } else {

                // Disabled ADD button for unavailable items
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 20.dp)
                        .height(40.dp)
                        .width(120.dp)
                        .background(
                            color = disabledColor,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "UNAVAILABLE",
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


@Composable
fun ExpandableText(
    text: String,
    minimizedMaxLines: Int = 2
) {
    var isExpanded by remember { mutableStateOf(false) }
    var isOverflowing by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            maxLines = if (isExpanded) Int.MAX_VALUE else minimizedMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { textLayoutResult ->
                // Check if the text is overflowing when not expanded
                if (!isExpanded) {
                    isOverflowing = textLayoutResult.hasVisualOverflow
                }
            },
            style = MaterialTheme.typography.bodySmall, fontSize = 10.sp
        )

        if (isOverflowing && !isExpanded) {
            //Spacer(modifier = Modifier.height(4.dp))
            Text(
                text ="...more",
                color = Color.Blue,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { isExpanded = !isExpanded }
            )
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StaggeredGridList(
    items: List<ItemList>,
    viewModel: RestaurantViewModel,
    isBottomCartVisible : Boolean,
    onItemClick: (ItemList) -> Unit
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(2),
        modifier = Modifier.fillMaxSize()
            .padding(bottom = if (isBottomCartVisible) 88.dp else 0.dp),
        verticalItemSpacing = 8.dp,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(8.dp)
    ) {
        items(items) { item ->
            val quantity = viewModel.getItemPlateQuantities(item).values.sum()
            val isSelected = quantity > 0
            StaggeredCard(item = item, isSelected = isSelected, quantity,onClick = { onItemClick(item) })
        }
    }
}


@Composable
fun StaggeredCard(
    item: ItemList,
    isSelected: Boolean,
    addedCount: Int = 0,
    onClick: () -> Unit
) {
    val isAvailable = item.isAvailable == true

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .alpha(if (isAvailable) 1f else 0.45f)
            .clickable(
                enabled = isAvailable,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                item.image?.asImageBitmap()?.let {
                    Image(
                        bitmap = it,
                        contentDescription = item.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                if (isSelected && addedCount > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .align(Alignment.TopStart)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Added ($addedCount)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(8.dp)
                ) {
                    Column {
                        Text(
                            text = item.name.orEmpty(),
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (!isAvailable) {
                            Text(
                                text = "Currently Unavailable",
                                fontSize = 11.sp,
                                color = Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}


/*@Composable
fun StaggeredCard(
    item: ItemList,
    isSelected: Boolean,
    addedCount: Int = 0,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((140..240).random().dp)
            ) {
                item.image?.asImageBitmap()?.let {
                    Image(
                        bitmap = it,
                        contentDescription = item.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                // 🔥 Overlay the "Added" text
                if (isSelected && addedCount > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .align(Alignment.TopStart)
                            *//* .background(
                                color = Color(0xAA000000),
                                shape = RoundedCornerShape(bottomEnd = 10.dp)
                            )*//*
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Added ($addedCount)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .align(androidx.compose.ui.Alignment.BottomCenter)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    item.name?.let {
                        Text(
                            text = it,
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}*/


@Composable
fun CustomizationDialog(
    item: ItemList,
    plateQuantities: Map<PlateType, Int>,
    onDismiss: () -> Unit,
    onIncrement: (PlateType) -> Unit,
    onDecrement: (PlateType) -> Unit,
    onAddNewType: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize ${item.name}") },
        text = {
            Column {
                PlateType.values().forEach { type ->
                    val quantity = plateQuantities[type] ?: 0
                    if (quantity > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$type")
                            Row {
                                IconButton(onClick = { onDecrement(type) }) {
                                    Icon(Icons.Default.Remove, contentDescription = null)
                                }
                                Text("$quantity", modifier = Modifier.align(Alignment.CenterVertically))
                                IconButton(onClick = { onIncrement(type) }) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                }
                            }
                        }
                    }
                }

                if (plateQuantities.size < PlateType.values().size) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onAddNewType) {
                        Text("Add Another Customization")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
fun BottomCartBar(itemCount: Int, navController: NavController) {
    if (itemCount > 0) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = WindowInsets.navigationBars
                        .asPaddingValues()
                        .calculateBottomPadding() + 16.dp
                )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .clickable {
                        navController.navigate("cart")
                    },
                color = BottleGreen,
                tonalElevation = 8.dp,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$itemCount item${if (itemCount > 1) "s" else ""} in cart",
                        color = Color.White
                    )
                    Text(
                        text = "View Cart",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/*
@Composable
fun BottomCartBar(itemCount: Int, navController: NavController) {
    if (itemCount > 0) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp) // To ensure proper spacing
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .clickable{
                        navController.navigate("cart")
                    },
                color = BottleGreen,
                tonalElevation = 8.dp,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$itemCount item${if (itemCount > 1) "s" else ""} in cart",
                        color = Color.White, // Change text color to visible
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "View Cart",
                        color = Color.White, // Change text color to visible
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}*/
