package com.example.restaurantapp.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.restaurantapp.components.HomeTopBar
import com.example.restaurantapp.components.LabeledEditTextField
import com.example.restaurantapp.components.LabeledText
import com.example.restaurantapp.components.PrimaryButton
import com.example.restaurantapp.model.data.MenuItem
import com.example.restaurantapp.ui.state.MenuDetailsUiState
import com.example.restaurantapp.ui.theme.VeryLightGrey
import com.example.restaurantapp.ui.theme.appThemeColor
import com.example.restaurantapp.utils.enums.MenuScreenMode
import com.example.restaurantapp.model.data.ALL_DAY_SESSION
import com.example.restaurantapp.model.data.sessionLabel
import com.example.restaurantapp.viewmodel.IMenuDetailsViewModel
import com.example.restaurantapp.viewmodel.MenuHomeViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.toString

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MenuDetailsScreen(
    navController: NavController,
    viewModel: IMenuDetailsViewModel,
    businessId: String,
    mode: MenuScreenMode,
    menuItemId: String? = null,
    allMenuItems: List<MenuItem> = emptyList()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var isEditable by remember { mutableStateOf(mode == MenuScreenMode.ADD) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val sharedViewModel: MenuHomeViewModel = hiltViewModel(navController.previousBackStackEntry!!)
    val imageMap = sharedViewModel.uiState.collectAsState().value.imageMap

    val launcherGallery =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { viewModel.setImage(it) }
        }

    val launcherCamera =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            bitmap?.let {
                val uri = bitmapToUri(context, it)
                viewModel.setImage(uri)
            }
        }

    LaunchedEffect(menuItemId) {
        //menuItemId?.let { viewModel.loadMenuItemById(it) } // You define this function to fetch item by ID
    }

    LaunchedEffect(businessId) {
        viewModel.loadSessions(businessId)
    }

    LaunchedEffect(key1 = menuItemId) {
        if (mode == MenuScreenMode.VIEW_EDIT && menuItemId != null) {
            val selectedItem = allMenuItems.find { it.id == menuItemId }
            val cachedBitmap = imageMap[menuItemId]
            selectedItem?.let { viewModel.setExistingMenuItem(it, cachedBitmap) }

            /*  val menuItem = allMenuItems.find { it.id == menuItemId }
              menuItem?.let { viewModel.setExistingMenuItem(it) }*/
            //viewModel.loadMenuItemById(menuItemId, allMenuItems)
        }
    }

    if (showDeleteDialog && menuItemId != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete menu item?") },
            text = {
                Text(
                    "\"${uiState.name}\" and its images will be permanently deleted. " +
                        "This can't be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteMenuItem(
                            businessId = businessId,
                            menuItemId = menuItemId,
                            onSuccess = {
                                sharedViewModel.clearImageForItem(menuItemId)
                                navController.previousBackStackEntry
                                    ?.savedStateHandle
                                    ?.set("shouldRefresh", true)

                                Toast.makeText(
                                    context,
                                    "Menu item deleted",
                                    Toast.LENGTH_SHORT
                                ).show()

                                navController.popBackStack()
                            },
                            onError = {
                                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    Scaffold(
        topBar = {
            HomeTopBar(
                title = "",
                showBackButton = true,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            if (uiState.price.toString().isNotBlank()) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // Loading indicator
                    if (uiState.isLoading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = appThemeColor,
                                strokeWidth = 2.5.dp
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = if (uiState.isDeleting) "Deleting menu item..."
                                else "Saving menu item and uploading image...",
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    val buttonText = when {
                        mode == MenuScreenMode.ADD -> "Submit"
                        mode == MenuScreenMode.VIEW_EDIT && isEditable -> "Update Menu"
                        else -> null
                    }

                    // Toasts cut long messages off, so also show the full text here.
                    uiState.error?.let { error ->
                        Text(
                            text = error,
                            color = Color.Red,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        )
                    }

                    buttonText?.let {
                        PrimaryButton(
                            text = it,
                            isLoading = uiState.isLoading,
                            enabled = !uiState.isLoading,
                            onClick = {
                                if (uiState.isLoading) return@PrimaryButton

                                if (mode == MenuScreenMode.ADD) {
                                    viewModel.addMenuItem(
                                        businessId = businessId,
                                        context = context,
                                        onSuccess = {
                                            navController.previousBackStackEntry
                                                ?.savedStateHandle
                                                ?.set("shouldRefresh", true)

                                            Toast.makeText(
                                                context,
                                                "Menu item added!",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            navController.popBackStack()
                                        },
                                        onError = {
                                            Toast.makeText(
                                                context,
                                                it,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    )
                                } else if (
                                    mode == MenuScreenMode.VIEW_EDIT &&
                                    isEditable &&
                                    menuItemId != null
                                ) {
                                    viewModel.updateMenuItem(
                                        businessId = businessId,
                                        menuItemId = menuItemId,
                                        context = context,
                                        onSuccess = {
                                            navController.previousBackStackEntry
                                                ?.savedStateHandle
                                                ?.set("shouldRefresh", true)

                                            Toast.makeText(
                                                context,
                                                "Menu item updated!",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            navController.popBackStack()
                                        },
                                        onError = {
                                            Toast.makeText(
                                                context,
                                                it,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(VeryLightGrey) // Full background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LabeledText(
                        text = if (mode == MenuScreenMode.ADD) "Fill in the menu details" else "Edit Menu Details",
                        style = MaterialTheme.typography.titleLarge,
                    )

                    if (mode == MenuScreenMode.VIEW_EDIT) {
                        Row {
                            IconButton(
                                onClick = { isEditable = true },
                                enabled = !isEditable // Disable after clicked
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = if (isEditable) Color.Gray else Color.Black // Grey when editing
                                )
                            }
                            if (menuItemId != null) {
                                IconButton(
                                    onClick = { showDeleteDialog = true },
                                    enabled = !uiState.isLoading
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = if (uiState.isLoading) Color.Gray else Color.Red
                                    )
                                }
                            }
                        }
                    }
                }
                LabeledEditTextField(
                    value = uiState.name,
                    onValueChange = viewModel::updateName,
                    label = "Menu Item Name",
                    enabled = isEditable
                )

                LabeledEditTextField(
                    value = uiState.description,
                    onValueChange = viewModel::updateDescription,
                    label = "Description",
                    enabled = isEditable
                )

                LabeledEditTextField(
                    value = uiState.ingredients,
                    onValueChange = viewModel::updateIngredients,
                    label = "Ingredients",
                    enabled = isEditable
                )

                LabeledText(
                    text = "Upload Image:",
                    style = MaterialTheme.typography.bodyMedium,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val imageModifier = Modifier
                        .width(200.dp) // Reduced width
                        .height(150.dp) // Reduced height
                        .clip(RoundedCornerShape(8.dp))
                    when {
                        uiState.imageBitmap != null -> {
                            uiState.imageBitmap?.asImageBitmap()?.let {
                                Image(
                                    bitmap = it,
                                    contentDescription = null,
                                    modifier = imageModifier
                                )
                            }
                        }

                        uiState.imageUri != null -> {
                            Image(
                                painter = rememberAsyncImagePainter(uiState.imageUri),
                                contentDescription = null,
                                modifier = imageModifier
                            )
                        }

                        else -> {
                            Box(
                                modifier = imageModifier.background(Color.LightGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No Image", fontSize = 14.sp, color = Color.DarkGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier
                            .wrapContentSize()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Gallery Button
                        Column(
                            modifier = Modifier
                                .clickable(enabled = isEditable) { launcherGallery.launch("image/*") }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Gallery",
                                modifier = Modifier.size(32.dp) ,
                                tint = if (isEditable) Color.Black else Color.Gray
                            )
                            LabeledText(
                                text = "Gallery",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        // Camera Button
                        Column(
                            modifier = Modifier
                                .clickable(enabled = isEditable) { launcherCamera.launch(null) }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera",
                                modifier = Modifier.size(32.dp),
                                tint = if (isEditable) Color.Black else Color.Gray
                            )
                            LabeledText(
                                text = "Camera",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LabeledText(
                        text = "Menu Type :",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.wrapContentWidth()
                    ) {
                        Switch(
                            checked = uiState.isVeg,
                            onCheckedChange = { viewModel.toggleVeg() },
                            enabled = isEditable,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (uiState.isVeg) Color.Green else Color.Red,
                                uncheckedThumbColor = if (!uiState.isVeg) Color.Red else Color.Green,
                                checkedTrackColor = Color.White,
                                uncheckedTrackColor = Color.White
                            )
                        )
                        LabeledText(
                            text =  if (uiState.isVeg) "Veg" else "Non-Veg",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                }

                LabeledEditTextField(
                    value = uiState.category,
                    onValueChange = viewModel::updateCategory,
                    label = "Category",
                    enabled = isEditable
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LabeledText(
                        text = "Available During:",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SessionChip("All Day", ALL_DAY_SESSION, uiState, isEditable, viewModel::toggleSession)
                        // Sessions that are off are refused, unless the item was already saved with them.
                        uiState.restaurantSessions.forEach { session ->
                            val key = session.key ?: return@forEach
                            if (session.enabled) {
                                SessionChip(session.name, key, uiState, isEditable, viewModel::toggleSession)
                            } else if (key in uiState.savedSessions) {
                                SessionChip("${session.name} (off)", key, uiState, isEditable, viewModel::toggleSession)
                            }
                        }
                        // Until the sessions are loaded, still show the ones the item has.
                        if (uiState.restaurantSessions.isEmpty()) {
                            (uiState.savedSessions - ALL_DAY_SESSION).forEach { key ->
                                SessionChip(sessionLabel(key), key, uiState, isEditable, viewModel::toggleSession)
                            }
                        }
                    }
                    if (uiState.isLoadingSessions) {
                        Text("Loading sessions…", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                    }
                    uiState.sessionsError?.let { error ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                error,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Red,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.loadSessions(businessId) }) {
                                Text("Retry", color = Color.Black)
                            }
                        }
                    }
                }
                LabeledEditTextField(
                    value = if (uiState.quantity == 0) "" else uiState.quantity.toString(),
                    onValueChange = {
                        val quantity = it.toIntOrNull() ?: 0
                        viewModel.updateQuantity(quantity)
                    },
                    label = "Serves",
                    keyboardType = KeyboardType.Number,
                    enabled = isEditable
                )
                LabeledEditTextField(
                    value = if (uiState.price == 0.0) "" else uiState.price.toString(),
                    onValueChange = {
                        val price = it.toDoubleOrNull() ?: 0.0
                        viewModel.updatePrice(price)
                    },
                    label = "Price",
                    keyboardType = KeyboardType.Number,
                    enabled = isEditable
                )

                if (mode == MenuScreenMode.VIEW_EDIT) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LabeledText(
                            text = "Available :",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.wrapContentWidth()
                        ) {
                            Switch(
                                checked = uiState.isItemAvailable,
                                onCheckedChange = { viewModel.toggleItemAvailable() },
                                enabled = isEditable,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = appThemeColor,
                                    uncheckedThumbColor = Color.Gray,
                                    checkedTrackColor = Color.White,
                                    uncheckedTrackColor = Color.White
                                )
                            )
                            LabeledText(
                                text = if (uiState.isItemAvailable) "Available" else "Not Available",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LabeledText(
                        text = "Half Plate Enabled:",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.wrapContentWidth()
                    ) {
                        Switch(
                            checked = uiState.isHalfPlateEnabled,
                            onCheckedChange = { viewModel.toggleHalfPlateEnabled() },
                            enabled = isEditable,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = appThemeColor,
                                uncheckedThumbColor = Color.Gray,
                                checkedTrackColor =  Color.White,
                                uncheckedTrackColor =  Color.White,
                                )
                        )
                        LabeledText(
                            text = if (uiState.isHalfPlateEnabled) "Enabled" else "Disabled",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                if (uiState.isHalfPlateEnabled) {
                    LabeledEditTextField(
                        value = uiState.halfPlateDescription,
                        onValueChange = viewModel::updateHalfPlateDescription,
                        label = "Half Plate Description",
                        enabled = isEditable
                    )
                    LabeledEditTextField(
                        value = if (uiState.halfPlateQuantity == 0) "" else uiState.halfPlateQuantity.toString(),
                        onValueChange = {
                            val quantity = it.toIntOrNull() ?: 0
                            viewModel.updateHalfPlateQuantity(quantity)
                        },
                        label = "Half Plate Serves",
                        keyboardType = KeyboardType.Number,
                        enabled = isEditable
                    )
                    LabeledEditTextField(
                        value = if (uiState.halfPlatePrice == 0.0) "" else uiState.halfPlatePrice.toString(),
                        onValueChange = {
                            val price = it.toDoubleOrNull() ?: 0.0
                            viewModel.updateHalfPlatePrice(price)
                        },
                        label = "Half Plate Price",
                        keyboardType = KeyboardType.Number,
                        enabled = isEditable
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionChip(
    label: String,
    session: String,
    uiState: MenuDetailsUiState,
    enabled: Boolean,
    onToggle: (String) -> Unit
) {
    FilterChip(
        selected = session in uiState.sessions,
        onClick = { onToggle(session) },
        label = { Text(label) },
        enabled = enabled,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = appThemeColor,
            selectedLabelColor = Color.White
        )
    )
}

fun bitmapToUri(context: Context, bitmap: Bitmap): Uri {
    val path = MediaStore.Images.Media.insertImage(
        context.contentResolver, bitmap, "TempImage", null
    )
    return Uri.parse(path)
}

class PreviewIMenuDetailsViewModel() : IMenuDetailsViewModel{
    override val uiState: StateFlow<MenuDetailsUiState> =
        MutableStateFlow(
            MenuDetailsUiState(
                quantity = 1,
                price = 150.00
            )
        )
    override fun updateName(name: String) {}

    override fun updateDescription(desc: String) {}

    override fun updateIngredients(ing: String) {}

    override fun updateCategory(cat: String) {}

    override fun loadSessions(businessId: String) {}

    override fun toggleSession(session: String) {}

    override fun updateQuantity(quantity: Int) {}

    override fun updatePrice(price: Double) {}

    override fun toggleVeg() {}

    override fun toggleItemAvailable() {}

    override fun setImage(uri: Uri) {}
    override fun toggleHalfPlateEnabled() {}

    override fun updateHalfPlateQuantity(quantity: Int) {}

    override fun updateHalfPlatePrice(price: Double) {}

    override fun updateHalfPlateDescription(desc: String) {}

    override fun addMenuItem(
        businessId: String,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {}

    override fun setExistingMenuItem(
        item: MenuItem,
        bitmap: Bitmap?
    ) {}

    override fun updateMenuItem(
        businessId: String,
        menuItemId: String,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {}

    override fun deleteMenuItem(
        businessId: String,
        menuItemId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {}

}
@Preview
@Composable
fun PreviewMenuDetailScreen(){
    MenuDetailsScreen(
        navController = rememberNavController(),
        viewModel = PreviewIMenuDetailsViewModel(),
        businessId = "265732bdjhdhjdj",
        mode = MenuScreenMode.ADD,
        menuItemId = "",
        allMenuItems = listOf()
    )
}