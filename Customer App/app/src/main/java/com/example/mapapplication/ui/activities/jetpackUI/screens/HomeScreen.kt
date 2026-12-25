package com.example.mapapplication.ui.activities.jetpackUI.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mapapplication.R
import com.example.mapapplication.components.AddButton
import com.example.mapapplication.components.BackCircleButton
import com.example.mapapplication.components.FoodImage
import com.example.mapapplication.components.FoodType
import com.example.mapapplication.components.FoodTypeIcon
import com.example.mapapplication.components.ListCardBorder
import com.example.mapapplication.components.ListCardShape
import com.example.mapapplication.components.NonVegRed
import com.example.mapapplication.components.QuantityStepper
import com.example.mapapplication.components.SearchBackground
import com.example.mapapplication.components.VegGreen
import com.example.mapapplication.components.etaOrNull
import com.example.mapapplication.components.foodTypeOf
import com.example.mapapplication.components.toRupeeText
import com.example.mapapplication.model.childitems.CategoriesItem
import com.example.mapapplication.model.childitems.ItemList
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.model.childitems.toSessionLabel
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppFonts
import com.example.mapapplication.ui.Theme.AppTextStyles
import com.example.mapapplication.utility.PlateType
import com.example.mapapplication.utility.toDistanceText
import com.example.mapapplication.utility.toSentenceCase
import com.example.mapapplication.utility.toTitleCase
import com.example.mapapplication.viewmodel.RestaurantViewModel
import kotlinx.coroutines.launch

lateinit var restaurantName : String
lateinit var restaurantId : String

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * Dish name / price with Poppins' extra space above the first line trimmed, so the
 * name's top sits level with the veg/non-veg icon and the photo instead of a few dp
 * below. Only the first line's top is trimmed, so a two-line name keeps its spacing.
 */
private fun trimmedTop(style: TextStyle) = style.copy(
    lineHeight = 23.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.FirstLineTop
    )
)
/**
 * Upward nudge for the dish name and price, chosen on device so the name sits level
 * with the veg/non-veg icon. In sp, not dp: the gap it removes is part of the font,
 * so it grows with the system font size and the nudge grows with it.
 */
private val DishTitleNudge = (-4).sp
private val DishNameStyle = trimmedTop(AppTextStyles.MenuDishName)
private val DishPriceStyle = trimmedTop(AppTextStyles.MenuDishPrice)

/** Menu of the tapped restaurant: header card, search, veg/non-veg filter, items, cart bar. */
@Composable
fun HomeScreen(
    businessId: String,
    restaurantNameParam: String,
    navController: NavController,
    viewModel: RestaurantViewModel,
    restaurant: RecyclerData? = null
) {
    restaurantName = restaurantNameParam
    restaurantId = businessId

    LaunchedEffect(Unit) {
        viewModel.fetchMenuItemsListAPI(businessId)
    }

    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Brand)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            MenuHeader(
                name = restaurantNameParam,
                restaurant = restaurant,
                onBack = { backDispatcher?.onBackPressed() }
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = SheetShape,
                color = AppColors.Background
            ) {
                if (viewModel.isReady) {
                    MenuContent(viewModel, navController)
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AppColors.Brand)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- header

@Composable
private fun MenuHeader(name: String, restaurant: RecyclerData?, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
    ) {
        BackCircleButton(onClick = onBack)

        Spacer(Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AppColors.Background,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    // Row as tall as the text column (min 72dp), so the photo can fill it
                    .height(IntrinsicSize.Min)
                    .padding(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Square photo, full card height minus the 5dp padding
                FoodImage(
                    bitmap = restaurant?.image,
                    size = 72.dp,
                    modifier = Modifier.fillMaxHeight().aspectRatio(1f)
                )

                Spacer(Modifier.width(12.dp))

                // Same as the restaurant card: name at the photo's top edge, distance & ETA
                // at its bottom edge. Name and bottom line get equal-height slots, so the
                // rating sits exactly in the middle. No extra bottom padding: it would
                // shift the middle (and the star) up from the photo's centre.
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = name.toTitleCase(),
                            style = HeaderNameStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Line 2: rating
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MetaIcon(Icons.Filled.Star)
                        Text(
                            // TODO: no rating in the business API yet; same placeholder as the map list
                            text = "4.2",
                            style = AppTextStyles.MenuRating,
                            maxLines = 1
                        )
                    }

                    // Line 3: distance • ETA
                    val distance = restaurant?.distanceInMeters?.toDistanceText()
                    val eta = restaurant?.estimatedTime.etaOrNull()
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        if (distance != null || eta != null) Row(verticalAlignment = Alignment.CenterVertically) {
                            if (distance != null) {
                                MetaIcon(Icons.Outlined.LocationOn)
                                Text(
                                    text = distance,
                                    style = AppTextStyles.MenuMetaLabel,
                                    maxLines = 1
                                )
                            }
                            if (eta != null) {
                                if (distance != null) Spacer(Modifier.width(12.dp))
                                MetaIcon(Icons.Outlined.Schedule)
                                Text(
                                    text = buildAnnotatedString {
                                        append("ETA ")
                                        withStyle(AppTextStyles.MenuMetaValue) { append(eta) }
                                    },
                                    // "ETA" grey; value black (span)
                                    style = AppTextStyles.MenuMetaLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Header restaurant name with Poppins' extra space above the letters trimmed, so the
 * name's top sits level with the photo's top edge (as on the restaurant card).
 */
private val HeaderNameStyle = AppTextStyles.MenuRestaurantName.copy(
    lineHeight = 22.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

/** Icon before a header meta value (star, location pin, clock), as on the restaurant card. */
@Composable
private fun MetaIcon(icon: ImageVector) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = AppColors.TextPrimary,
        modifier = Modifier.size(16.dp)
    )
    Spacer(Modifier.width(4.dp))
}

// ---------------------------------------------------------------- menu

@Composable
private fun MenuContent(viewModel: RestaurantViewModel, navController: NavController) {
    val dataList by viewModel.dataList
    val activeSessions by viewModel.activeSessions
    val nextSession by viewModel.nextSession
    val sessionTimings by viewModel.sessionTimings

    // Veg / Non-veg toggles: one on → only that type; both or neither → everything
    var vegOnly by rememberSaveable { mutableStateOf(false) }
    var nonVegOnly by rememberSaveable { mutableStateOf(false) }
    val visibleCategories = remember(dataList, vegOnly, nonVegOnly) {
        filterByFoodType(dataList, vegOnly, nonVegOnly)
    }

    val collapsed = remember { mutableStateMapOf<Int, Boolean>() }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var showPlateDialog by remember { mutableStateOf<ItemList?>(null) }
    var showCustomizationDialogItem by remember { mutableStateOf<ItemList?>(null) }
    // Dish whose photo was tapped → big-photo sheet (same one as the Search screen)
    var detailItem by remember { mutableStateOf<ItemList?>(null) }

    // ADD / + / − for a dish, shared by its card and its big-photo sheet:
    // half-plate dishes go through the Half/Full dialogs, others add a full plate.
    val onAdd: (ItemList) -> Unit = { item ->
        if (item.isHalfPlateEnabled) {
            showPlateDialog = item
        } else {
            viewModel.addItemToCart(item, PlateType.FULL)
        }
    }
    val onIncrement: (ItemList) -> Unit = { item ->
        if (item.isHalfPlateEnabled) {
            showCustomizationDialogItem = item
        } else {
            viewModel.incrementItem(item, PlateType.FULL)
        }
    }
    val onDecrement: (ItemList) -> Unit = { item ->
        if (item.isHalfPlateEnabled) {
            showCustomizationDialogItem = item
        } else {
            viewModel.decrementItem(item, PlateType.FULL)
        }
    }

    val totalCount = viewModel.getTotalItemCount()

    // Height of the floating Menu button + cart bar block (incl. navigation bar inset)
    val density = LocalDensity.current
    var bottomOverlayHeight by remember { mutableStateOf(140.dp) }

    // Lazy list layout: [banner] [empty message] then, per category, header + items
    val showBanner = activeSessions.isNotEmpty()
    val emptyMessage: String? = when {
        dataList.isEmpty() -> {
            val next = nextSession
            if (activeSessions.isEmpty() && next != null) {
                "Not serving right now. ${next.session.toSessionLabel()} starts at ${next.open.orEmpty()}."
            } else {
                "No items are available right now."
            }
        }
        visibleCategories.isEmpty() -> when {
            vegOnly -> "No veg dishes available right now."
            else -> "No non-veg dishes available right now."
        }
        else -> null
    }
    val categoryHeaderIndex = remember(visibleCategories, collapsed.toMap(), showBanner, emptyMessage) {
        var index = (if (showBanner) 1 else 0) + (if (emptyMessage != null) 1 else 0)
        visibleCategories.mapIndexed { catIndex, category ->
            val headerIndex = index
            index += 1 + if (collapsed[catIndex] == true) 0 else category.itemList.orEmpty().size
            headerIndex
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(modifier = Modifier.fillMaxSize()) {

            SearchBar(
                hint = "Search dishes in $restaurantName",
                onClick = { navController.navigate("search") }
            )

            FoodTypeFilters(
                vegOnly = vegOnly,
                nonVegOnly = nonVegOnly,
                onVegChange = { vegOnly = it },
                onNonVegChange = { nonVegOnly = it }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                // Room for the floating Menu button + cart bar (measured, incl. the
                // navigation bar) so the last item's ADD is never underneath them
                contentPadding = PaddingValues(bottom = bottomOverlayHeight + 12.dp)
            ) {
                if (showBanner) {
                    item(key = "banner") {
                        val label = activeSessions.joinToString(" & ") { it.toSessionLabel() }
                        val closesAt = sessionTimings
                            .filter { it.session in activeSessions }
                            .mapNotNull { it.close }
                            .maxOrNull()
                        Text(
                            text = "Serving $label menu" + (closesAt?.let { " · till $it" } ?: ""),
                            color = VegGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 16.dp, end = 20.dp, top = 4.dp)
                        )
                    }
                }

                if (emptyMessage != null) {
                    item(key = "empty") {
                        Text(
                            text = emptyMessage,
                            color = AppColors.TextSecondary,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        )
                    }
                }

                visibleCategories.forEachIndexed { catIndex, category ->
                    val isCollapsed = collapsed[catIndex] == true

                    item(key = "cat_$catIndex") {
                        CategoryHeader(
                            name = category.name.orEmpty(),
                            expanded = !isCollapsed,
                            onToggle = { collapsed[catIndex] = !isCollapsed }
                        )
                    }

                    if (!isCollapsed) {
                        val items = category.itemList.orEmpty()
                        itemsIndexed(
                            items = items,
                            key = { index, item -> "item_${catIndex}_${index}_${item?.menuId}" }
                        ) { index, item ->
                            if (item == null) return@itemsIndexed
                            MenuItemRow(
                                item = item,
                                quantity = viewModel.getItemPlateQuantities(item).values.sum(),
                                onImageClick = { detailItem = item },
                                onAdd = { onAdd(item) },
                                onIncrement = { onIncrement(item) },
                                onDecrement = { onDecrement(item) }
                            )
                        }
                    }
                }
            }
        }

        // Menu button + cart bar, kept above the system navigation bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { size ->
                    bottomOverlayHeight = with(density) { size.height.toDp() }
                }
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.End
        ) {
            if (visibleCategories.isNotEmpty()) {
                MenuJumpButton(
                    categories = visibleCategories,
                    onCategorySelected = { catIndex ->
                        categoryHeaderIndex.getOrNull(catIndex)?.let { target ->
                            coroutineScope.launch { listState.animateScrollToItem(target) }
                        }
                    }
                )
            }

            if (totalCount > 0) {
                Spacer(Modifier.height(12.dp))
                CartBar(
                    itemCount = totalCount,
                    itemTotal = viewModel.getSubtotal(),
                    onClick = { navController.navigate("cart") }
                )
            }
        }
    }

    // ---------------- Big photo of a dish (tap on its photo) ----------------
    // Declared before the plate dialogs so those open on top of it.
    detailItem?.let { item ->
        ItemDetailSheet(
            item = item,
            quantity = viewModel.getItemPlateQuantities(item).values.sum(),
            onDismiss = { detailItem = null },
            onAdd = {
                onAdd(item)
                // Full plate added straight away → close, as on the Search screen.
                // Half-plate dishes close after Half/Full is picked (PortionDialog).
                if (!item.isHalfPlateEnabled) detailItem = null
            },
            onIncrement = { onIncrement(item) },
            onDecrement = { onDecrement(item) }
        )
    }

    // ---------------- Half / full plate dialogs (same flow as before) ----------------
    showCustomizationDialogItem?.let { item ->
        CustomizationDialog(
            item = item,
            plateQuantities = viewModel.getItemPlateQuantities(item),
            onDismiss = { showCustomizationDialogItem = null },
            onIncrement = { type -> viewModel.incrementItem(item, type) },
            onDecrement = { type -> viewModel.decrementItem(item, type) },
            onAddNewType = {
                showPlateDialog = item // open Half/Full dialog
                showCustomizationDialogItem = null
            }
        )
    }

    showPlateDialog?.let { item ->
        PortionDialog(
            item = item,
            onDismiss = { showPlateDialog = null },
            onConfirm = { plate ->
                viewModel.addItemToCart(item, plate)
                showPlateDialog = null
                detailItem = null // added from the big-photo sheet → close it too
            }
        )
    }
}

private fun filterByFoodType(
    categories: List<CategoriesItem>,
    vegOnly: Boolean,
    nonVegOnly: Boolean
): List<CategoriesItem> {
    if (vegOnly == nonVegOnly) return categories
    val wanted = if (vegOnly) FoodType.VEG else FoodType.NON_VEG
    return categories
        .map { category ->
            category.copy(itemList = category.itemList.orEmpty().filter { foodTypeOf(it?.menuType) == wanted })
        }
        .filter { !it.itemList.isNullOrEmpty() }
}

@Composable
private fun SearchBar(hint: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(SearchBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = AppColors.TextPrimary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = hint,
            style = AppTextStyles.MenuSearchHint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FoodTypeFilters(
    vegOnly: Boolean,
    nonVegOnly: Boolean,
    onVegChange: (Boolean) -> Unit,
    onNonVegChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FoodTypeToggle("VEG", "Veg", VegGreen, vegOnly, onVegChange)
        Spacer(Modifier.width(20.dp))
        FoodTypeToggle("NON_VEG", "Non-veg", NonVegRed, nonVegOnly, onNonVegChange)
    }
}

@Composable
private fun FoodTypeToggle(
    menuType: String,
    label: String,
    color: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        FoodTypeIcon(menuType)
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = AppTextStyles.MenuToggleLabel
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.scale(0.75f),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = color,
                checkedBorderColor = color,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFDADADA),
                uncheckedBorderColor = Color(0xFFDADADA)
            )
        )
    }
}

@Composable
private fun CategoryHeader(name: String, expanded: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Background)
            .clickable(onClick = onToggle)
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name.toTitleCase(),
            style = AppTextStyles.MenuSectionHeading,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = if (expanded) "Collapse" else "Expand",
            tint = AppColors.TextPrimary
        )
    }
}

@Composable
private fun MenuItemRow(
    item: ItemList,
    quantity: Int,
    onImageClick: () -> Unit,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val isAvailable = item.isAvailable
    val titleNudge = with(LocalDensity.current) { DishTitleNudge.toDp() }

    // White card like the restaurant cards on the home sheet (same shape, border,
    // shadow); cards are spaced apart instead of separated by a divider.
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = ListCardShape,
        colors = CardDefaults.cardColors(containerColor = AppColors.Background),
        border = BorderStroke(1.dp, ListCardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .alpha(if (isAvailable) 1f else 0.5f)
        ) {
            // Tap the photo → big photo, like on the Search screen (which also only
            // opens it for available dishes). Nothing to enlarge while it's loading.
            FoodImage(
                bitmap = item.image,
                size = 92.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = isAvailable && item.image != null, onClick = onImageClick)
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row {
                    FoodTypeIcon(item.menuType, modifier = Modifier.padding(top = 2.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item.name.toTitleCase(),
                        style = DishNameStyle,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        // Poppins still leaves a gap above the letters: nudge up to sit
                        // level with the veg/non-veg icon
                        modifier = Modifier
                            .weight(1f)
                            .offset(y = titleNudge)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = (item.price ?: 0.0).toRupeeText(),
                        style = DishPriceStyle,
                        modifier = Modifier.offset(y = titleNudge) // stays level with the name
                    )
                }

                if (!item.description.isNullOrBlank()) {
                    Text(
                        text = item.description.toSentenceCase(),
                        fontFamily = AppFonts.NotoSans, // spec: Noto Sans for descriptive text
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.height(10.dp))

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    when {
                        !isAvailable -> Text(
                            text = "Unavailable",
                            color = AppColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SearchBackground)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                        quantity == 0 -> AddButton(onClick = onAdd)
                        else -> QuantityStepper(quantity, onDecrement, onIncrement)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuJumpButton(categories: List<CategoriesItem>, onCategorySelected: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(14.dp),
            color = Color.Black,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_utensils),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Menu", style = AppTextStyles.MenuButtonLabel)
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = AppColors.Background,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.width(260.dp)
        ) {
            categories.forEachIndexed { catIndex, category ->
                DropdownMenuItem(
                    text = {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = category.name.toTitleCase(),
                                color = AppColors.TextPrimary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = category.itemList.orEmpty().size.toString(),
                                color = AppColors.TextSecondary
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onCategorySelected(catIndex)
                    }
                )
            }
        }
    }
}

/** Black cart bar: "2 items · ₹658", "From <restaurant>", View Cart. Shared with SearchScreen. */
@Composable
internal fun CartBar(itemCount: Int, itemTotal: Double, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.Black,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$itemCount item${if (itemCount > 1) "s" else ""} · ${itemTotal.toRupeeText()}",
                    style = AppTextStyles.CartBarSummary
                )
                Text(
                    text = "From $restaurantName",
                    style = AppTextStyles.CartBarSource,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "View Cart",
                style = AppTextStyles.CartBarAction
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = AppColors.Brand
            )
        }
    }
}

@Composable
private fun PortionDialog(item: ItemList, onDismiss: () -> Unit, onConfirm: (PlateType) -> Unit) {
    var selectedPlate by remember { mutableStateOf<PlateType?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Background,
        title = { Text("Choose Portion Size", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Select portion size for ${item.name.toTitleCase()}", color = AppColors.TextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                PortionOption("Half Plate", item.halfPlatePrice, selectedPlate == PlateType.HALF) {
                    selectedPlate = PlateType.HALF
                }
                PortionOption("Full Plate", item.price, selectedPlate == PlateType.FULL) {
                    selectedPlate = PlateType.FULL
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selectedPlate?.let(onConfirm) },
                enabled = selectedPlate != null
            ) {
                Text("Add to Cart", fontWeight = FontWeight.Bold, color = if (selectedPlate != null) AppColors.TextPrimary else AppColors.TextSecondary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AppColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun PortionOption(label: String, price: Double?, selected: Boolean, onSelect: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(vertical = 4.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(selectedColor = AppColors.Brand)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, color = AppColors.TextPrimary)
        Spacer(modifier = Modifier.weight(1f))
        Text((price ?: 0.0).toRupeeText(), color = AppColors.TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}
