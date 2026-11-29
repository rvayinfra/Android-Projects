package com.example.mapapplication.ui.activities.jetpackUI.screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mapapplication.R
import com.example.mapapplication.model.childitems.ItemList
import com.example.mapapplication.ui.Theme.BottleGreen
import com.example.mapapplication.utility.PlateType
import com.example.mapapplication.viewmodel.RestaurantViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

lateinit var restaurantName : String
lateinit var restaurantId : String
@Composable
fun HomeScreen(businessId: String,restaurantNameParam: String, navController: NavController, viewModel: RestaurantViewModel) {
    //val viewModel: RestaurantViewModel = viewModel()
    restaurantName = restaurantNameParam
    restaurantId = businessId
    StartRendering(viewModel, businessId, navController)
}


@Composable
fun StartRendering(viewModel: RestaurantViewModel, businessId: String, navController: NavController){
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.fetchMenuItemsListAPI(businessId)
    }
    if (viewModel.isReady) {
        MaterialTheme {
            Surface(color = Color(0xFFEFEFEF), modifier = Modifier.fillMaxSize()) {
                CustomLayout(viewModel, navController)
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.Yellow)
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun CustomLayout(viewModel: RestaurantViewModel, navController: NavController) {
    val dataList by viewModel.dataList
    val allItemsData = viewModel.allItems
    var searchText by remember { mutableStateOf("") }

    val expandedCategories = remember { mutableStateMapOf<Int, Boolean>() }
    val expandedSubCategories = remember { mutableStateMapOf<Pair<Int, Int>, Boolean>() }
    var showDropdown by remember { mutableStateOf(false) }
    var scrollToIndex by remember { mutableStateOf<Int?>(null) }
    val listState = rememberLazyListState()

    var showPlateDialog by remember { mutableStateOf<ItemList?>(null) }
    var showCartDialog by remember {mutableStateOf(false)}
    var showCustomizationDialogItem by remember { mutableStateOf<ItemList?>(null) }
    var totalCount by remember { mutableStateOf(0) }
    totalCount = viewModel.getTotalItemCount()
    var isBottomCartVisible by remember { mutableStateOf(false) }
    isBottomCartVisible = totalCount > 0
    val coroutineScope = rememberCoroutineScope()
    var selectedItem by remember { mutableStateOf<ItemList?>(null) }

    val itemPositions = remember { mutableMapOf<ItemList, Float>() }
    var windowHeight by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    LaunchedEffect(dataList) {
        dataList.forEachIndexed { categoryIndex, category ->
            expandedCategories[categoryIndex] = true
           category.subcategories?.let { subList ->
               subList.forEachIndexed { subIndex, _ ->
                   expandedSubCategories[categoryIndex to subIndex] = true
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
                totalCount = viewModel.getTotalItemCount()
            },
            onDecrement = { type ->
                viewModel.decrementItem(item, type)
                totalCount = viewModel.getTotalItemCount()
            },
            onAddNewType = {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            //.padding(5.dp)
            .background(
                color = Color.White
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.25f)
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(color = Color.Black)
        ) {
            // Main Row container 20% from top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .align(Alignment.BottomCenter)
                    //.offset(y = (LocalConfiguration.current.screenHeightDp * 0.1).dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Column with 4 Texts
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.best_food),
                            contentDescription = "Sample Image",
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Best in Biryani")
                    }
                    Text(
                        text = restaurantName,
                        style = TextStyle(
                            fontSize = 20.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text("20-25 mins 2.3km Arekere", color = Color.Black)
                    Text("Biryani, Andhra", color = Color.Black)
                }

                // Right Column with 2 rounded TextViews centered
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier
                            .background(color = BottleGreen, shape = RoundedCornerShape(20))
                            .padding(horizontal = 5.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.white_star), // Replace with your image resource
                            contentDescription = "Sample Image",
                            //modifier = Modifier.size(25.dp), // adjust size as needed
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("4.6", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("97k+ ratings")
                }
            }
        }
        Box(
            modifier = Modifier
                .clickable {
                    navController.navigate("search")
                }
        ) {
        BasicTextField(
            value = searchText,
            onValueChange = { searchText = it },
            enabled = false,
            singleLine = true,
            textStyle = TextStyle(
                fontSize = 20.sp,
                color = Color.Black
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .padding(horizontal = 16.dp, vertical = 5.dp)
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
                    Box(Modifier.weight(1f),) {
                        if (searchText.isEmpty()) {
                            Text(
                                "Search for dishes",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Icon"
                    )
                }
            }
        )
    }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenHeight = constraints.maxHeight
            val bottomInset = WindowInsets.navigationBars
                .asPaddingValues()
                .calculateBottomPadding()
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    bottom = if (isBottomCartVisible) {
                        180.dp + bottomInset
                    } else {
                        120.dp + bottomInset
                    }
                )
                /*contentPadding = PaddingValues(
                    bottom = if (isBottomCartVisible) (88.dp + bottomInset) else bottomInset
                )*/
                /*contentPadding = PaddingValues(
                    bottom = if (isBottomCartVisible) 88.dp else 0.dp
                )*/
            ) {
                dataList.forEachIndexed { catIndex, category ->
                    item {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedCategories[catIndex] = !(expandedCategories[catIndex] ?: false)
                                    }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                category.name?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                                Icon(
                                    imageVector = if (expandedCategories[catIndex] == true)
                                        Icons.Default.KeyboardArrowUp
                                    else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null
                                )
                            }
                            Divider(thickness = 0.5.dp, color = Color.Gray.copy(alpha = 0.2f),
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp))

                            if (expandedCategories[catIndex] == true) {
                                category.subcategories?.forEachIndexed { subIndex, subCategory ->
                                    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    val key = Pair(catIndex, subIndex)
                                                    expandedSubCategories[key] =
                                                        !(expandedSubCategories[key] ?: false)
                                                }
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            subCategory?.name?.let {
                                                Text(
                                                    text = it,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                            }
                                            Icon(
                                                imageVector = if (expandedSubCategories[catIndex to subIndex] == true)
                                                    Icons.Default.KeyboardArrowUp
                                                else Icons.Default.KeyboardArrowDown,
                                                contentDescription = null
                                            )
                                        }


                                        if (expandedSubCategories[catIndex to subIndex] == true) {
                                            subCategory?.itemList?.forEachIndexed {index, item ->
                                                val plateQuantities = viewModel.getItemPlateQuantities(item)
                                                Column(
                                                    modifier = Modifier
                                                        .onGloballyPositioned { layoutCoordinates ->
                                                            // Get the position of the item
                                                            itemPositions[item as ItemList] = layoutCoordinates.positionInRoot().y
                                                            windowHeight = layoutCoordinates.size.height
                                                        }
                                                ) {
                                                    FoodListItem(
                                                        item,
                                                        onAddClicked = {
                                                            selectedItem = item
                                                            itemPositions[item]?.let { yPos ->
                                                                val isBelow = yPos > (screenHeight * 0.9f) // Check if the position is below 70% of the screen height
                                                                Log.d("Position", "Clicked at $yPos (${if (isBelow) "below" else "above"} 90%)")
                                                                if (isBelow) {
                                                                    coroutineScope.launch {
                                                                        val offset = with(density) { 88.dp.toPx() }
                                                                        listState.animateScrollBy(offset)
                                                                    }
                                                                }
                                                            }
                                                            if (item?.isHalfPlateEnabled == true) {
                                                                showPlateDialog = item
                                                            } else {
                                                                viewModel.addItemToCart(
                                                                    item,
                                                                    PlateType.FULL
                                                                ) // assuming full by default
                                                                showCartDialog = true
                                                                //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                                                totalCount = viewModel.getTotalItemCount()
                                                                isBottomCartVisible = totalCount > 0
                                                            }
                                                        },
                                                        onIncrement = {
                                                            if (item?.isHalfPlateEnabled == true) {
                                                                showCustomizationDialogItem = item
                                                            } else {
                                                                viewModel.incrementItem(item, PlateType.FULL)
                                                                //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                                                totalCount = viewModel.getTotalItemCount()
                                                            }
                                                        },
                                                        onDecrement = {
                                                            if (item?.isHalfPlateEnabled == true) {
                                                                showCustomizationDialogItem = item
                                                            } else {
                                                                viewModel.decrementItem(item, PlateType.FULL)
                                                                //plateQuantitiesStaggred = viewModel.getItemPlateQuantities(item).values.sum()
                                                                totalCount = viewModel.getTotalItemCount()
                                                            }
                                                        },
                                                        quantity = plateQuantities.values.sum()
                                                    )
                                                    if (index == subCategory.itemList.lastIndex) {
                                                        Spacer(modifier = Modifier.height(20.dp)) // Adjust as needed
                                                    } else {
                                                        Divider(
                                                            thickness = 0.5.dp,
                                                            color = Color.Gray.copy(alpha = 0.1f),
                                                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 20.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating Dropdown Button
            Box(modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 16.dp,
                    bottom = if (isBottomCartVisible) 100.dp else 32.dp
                )
            ){
                //.padding(bottom = if (isBottomCartVisible) 80.dp else 16.dp)) {
                Column(horizontalAlignment = Alignment.End) {
                    if (showDropdown) {
                        DropdownMenu(
                            expanded = true,
                            onDismissRequest = { showDropdown = false },
                            modifier = Modifier
                                .width(300.dp) // Increase width
                                .background(Color.Black, shape = RoundedCornerShape(8.dp)) // Black background with rounded corners
                                .border(1.dp, Color.White, RoundedCornerShape(8.dp)) // Optional white border
                        ) {
                            dataList.forEachIndexed { catIndex, category ->
                                val totalItemCount = category.subcategories?.sumOf { it?.itemList?.size?: 0 } ?: 0
                               // category.subcategories?.forEachIndexed { subIndex, subCategory ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(text = category.name.orEmpty(), color = Color.White)
                                                Text(text = totalItemCount.toString(), color = Color.White)
                                            }
                                        },
                                        onClick = {
                                            showDropdown = false
                                            scrollToIndex = catIndex

                                        }
                                    )
                               // }
                            }
                        }
                    }

                    FloatingActionButton(
                        onClick = { showDropdown = !showDropdown },
                        containerColor = Color.Black,
                        shape = CircleShape,
                        modifier = Modifier.size(80.dp)
                    ) {
                        Column( horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.food_menu),
                                contentDescription = "Menu",
                                tint = Color.White
                            )
                            Text(
                                text = "Menu",
                                color = Color.White
                            )
                        }
                    }
                }
            }
            if (isBottomCartVisible) {
                val totalItemCount = viewModel.cartItems.values.sumOf { it.quantity }
                BottomCartBar(itemCount = totalItemCount,navController = navController)
            }
            LaunchedEffect(scrollToIndex) {
                scrollToIndex?.let { index ->
                    snapshotFlow { listState.layoutInfo.totalItemsCount > index }
                        .filter { it }
                        .first() // wait until item is available
                    listState.animateScrollToItem(index = index, scrollOffset = 0)
                    scrollToIndex = null // Reset after scroll
                }
            }

            LaunchedEffect(isBottomCartVisible) {
                if (isBottomCartVisible) {
                    val flatItemList = dataList
                        .flatMap { it.subcategories.orEmpty() } // handles null subcategories
                        .filterNotNull()                         // removes null SubcategoriesItem
                        .flatMap { it.itemList.orEmpty() }
                    if (selectedItem?.equals(flatItemList.get(flatItemList.lastIndex)) == true) {
                        coroutineScope.launch {
                            delay(100)
                            listState.animateScrollToItem(flatItemList.lastIndex)
                        }
                    }
                }
            }
        }

    }
}

/*
@Composable
fun FoodListItem1(
    item: ItemList?,
    onAddClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 15.dp)
    ) {
        Box(
            modifier = Modifier
                .width(150.dp)
                .height(150.dp) // Slightly taller to accommodate the overlap
        ) {
            item?.image?.asImageBitmap()?.let {
                Image(
                    bitmap = it,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp) // The actual image height
                        .clip(RoundedCornerShape(15.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Button(
                onClick = onAddClicked,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 20.dp) // Push it downward to sit half inside, half outside
                    .height(40.dp)
                    .width(120.dp),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                //border = BorderStroke(1.dp, Color.Gray),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text("ADD", fontSize = 15.sp, color = Color.Green)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
        ) {
            item?.menuType?.let { type ->
                val image = if (type == "VEG") R.drawable.veg_icon else R.drawable.nonveg_icon
                Image(
                    painter = painterResource(id = image),
                    contentDescription = if (type == "VEG") "Veg" else "NON-VEG",
                    modifier = Modifier.padding(5.dp)
                )
            }
            item?.name?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
            Spacer(modifier = Modifier.height(4.dp))
            Text("₹"+item?.price.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            item?.description?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    // maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun calculateGlobalIndex(
    dataList: List<CategoriesItem>,
    catIndex: Int,
    subIndex: Int,
    itemIndex: Int
): Int {
    var index = 0
    dataList.forEachIndexed { i, cat ->
        index++ // category row
        if (i == catIndex) {
            if (cat.subcategories != null) {
                for (j in 0..subIndex) {
                    index++ // subcategory row
                    if (j == subIndex) {
                        index += itemIndex // skip to our target item
                        return index
                    }
                    val subItems = cat.subcategories[j]?.itemList ?: emptyList()
                    index += subItems.size
                }
            }
        } else {
            cat.subcategories?.forEach { sub ->
                index++ // subcategory row
                index += sub?.itemList?.size ?: 0
            }
        }
    }
    return index
}

data class IndexedItem(
    val catIndex: Int,
    val subIndex: Int,
    val itemIndex: Int,
    val item: ItemList?
)*/
