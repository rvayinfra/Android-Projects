package com.example.adminapp.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.adminapp.components.BottomActionBar
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandFormScreen
import com.example.adminapp.components.BrandSwitch
import com.example.adminapp.components.ConfirmDeleteDialog
import com.example.adminapp.components.FormTextArea
import com.example.adminapp.components.FormTextField
import com.example.adminapp.components.OutlinedPill
import com.example.adminapp.components.RestaurantPhoto
import com.example.adminapp.components.RupeeTransformation
import com.example.adminapp.components.TickBox
import com.example.adminapp.components.VegMark
import com.example.adminapp.model.data.ALL_DAY_SESSION
import com.example.adminapp.model.data.sessionLabel
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.MenuDetailsUiState
import com.example.adminapp.ui.theme.DetailLabel
import com.example.adminapp.ui.theme.DisabledFill
import com.example.adminapp.ui.theme.ErrorText
import com.example.adminapp.ui.theme.FieldLabel
import com.example.adminapp.ui.theme.HelpText
import com.example.adminapp.ui.theme.SectionHeading
import com.example.adminapp.ui.theme.SmallButtonLabel
import com.example.adminapp.ui.theme.TextLink
import com.example.adminapp.utils.RestaurantTimings
import com.example.adminapp.utils.enums.MenuScreenMode
import com.example.adminapp.utils.enums.TimingsScreenMode
import com.example.adminapp.viewmodel.IMenuDetailsViewModel
import com.example.adminapp.viewmodel.IMenuHomeViewModel
import java.io.File

/** One menu item: adding it, editing it, or proofreading it during a review. */
@Composable
fun MenuDetailsScreen(
    navController: NavController,
    viewModel: IMenuDetailsViewModel,
    menuViewModel: IMenuHomeViewModel,
    businessId: String,
    mode: MenuScreenMode,
    menuItemId: String? = null
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val menuState by menuViewModel.uiState.collectAsState()
    val savedPhoto = menuState.imageMap[menuItemId]
    var showDeleteDialog by remember { mutableStateOf(false) }

    val launcherGallery =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { viewModel.setImage(it) }
        }

    val launcherCamera =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            bitmap?.let { viewModel.setImage(bitmapToUri(context, it)) }
        }

    // Also runs when coming back from Menu Timings, where a session may have been added.
    LaunchedEffect(businessId) {
        viewModel.loadSessions(businessId)
        if (menuItemId != null && !menuState.isLoaded) menuViewModel.fetchMenuList(businessId)
    }

    LaunchedEffect(menuItemId, menuState.menuItems) {
        menuState.menuItems.find { it.id == menuItemId }?.let(viewModel::setExistingMenuItem)
    }

    val showError = { message: String ->
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
    val finish = { message: String ->
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        navController.popBackStack()
        Unit
    }

    if (showDeleteDialog && menuItemId != null) {
        ConfirmDeleteDialog(
            title = "Delete menu item?",
            message = "\"${uiState.name}\" and its images will be permanently deleted. " +
                "This can't be undone.",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteMenuItem(
                    businessId = businessId,
                    menuItemId = menuItemId,
                    onSuccess = {
                        menuViewModel.clearImageForItem(menuItemId)
                        finish("Menu item deleted")
                    },
                    onError = showError
                )
            }
        )
    }

    BrandFormScreen(
        heading = when (mode) {
            MenuScreenMode.ADD -> "Add Menu Item"
            MenuScreenMode.VIEW_EDIT -> "Edit Menu Item"
            MenuScreenMode.PROOFREAD -> "Proofread Item"
        },
        subtitle = when (mode) {
            MenuScreenMode.ADD -> "Fill in the item details below."
            MenuScreenMode.VIEW_EDIT -> "Change the item details below."
            MenuScreenMode.PROOFREAD -> "Check the details and correct them."
        },
        onBack = { navController.popBackStack() },
        action = if (mode == MenuScreenMode.VIEW_EDIT) {
            {
                OutlinedPill(
                    text = "Delete",
                    icon = Icons.Rounded.DeleteOutline,
                    enabled = !uiState.isLoading,
                    onClick = { showDeleteDialog = true }
                )
            }
        } else null,
        bottomBar = {
            BottomActionBar(error = uiState.error) {
                when (mode) {
                    MenuScreenMode.ADD -> BrandButton(
                        text = "Save Item",
                        onClick = {
                            viewModel.addMenuItem(
                                businessId = businessId,
                                context = context,
                                onSuccess = { finish("Menu item added!") },
                                onError = showError
                            )
                        },
                        enabled = uiState.isComplete,
                        loading = uiState.isLoading,
                        showArrow = false
                    )

                    MenuScreenMode.VIEW_EDIT -> BrandButton(
                        text = "Save Changes",
                        onClick = {
                            viewModel.updateMenuItem(
                                businessId = businessId,
                                menuItemId = menuItemId.orEmpty(),
                                context = context,
                                onSuccess = { finish("Menu item updated!") },
                                onError = showError
                            )
                        },
                        enabled = uiState.hasChanges && uiState.isComplete,
                        loading = uiState.isLoading,
                        showArrow = false
                    )

                    MenuScreenMode.PROOFREAD -> ProofreadButtons(
                        uiState = uiState,
                        onOk = {
                            menuViewModel.markProofread(businessId, menuItemId.orEmpty())
                            navController.popBackStack()
                        },
                        onSaveChanges = {
                            viewModel.updateMenuItem(
                                businessId = businessId,
                                menuItemId = menuItemId.orEmpty(),
                                context = context,
                                onSuccess = {
                                    menuViewModel.markProofread(businessId, menuItemId.orEmpty())
                                    finish("Changes saved")
                                },
                                onError = showError
                            )
                        }
                    )
                }
            }
        }
    ) {
        Text(text = "Item Photo", style = FieldLabel)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val photoShape = RoundedCornerShape(20.dp)
            if (uiState.imageUri != null) {
                AsyncImage(
                    model = uiState.imageUri,
                    contentDescription = "Item photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(photoShape)
                )
            } else {
                RestaurantPhoto(bitmap = savedPhoto, size = 80.dp, shape = photoShape)
            }
            Spacer(Modifier.width(16.dp))
            OutlinedPill(
                text = "Gallery",
                icon = Icons.Outlined.Image,
                onClick = { launcherGallery.launch("image/*") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            OutlinedPill(
                text = "Camera",
                icon = Icons.Outlined.PhotoCamera,
                onClick = { launcherCamera.launch(null) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(16.dp))

        val wordInput = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
        )
        FormTextField(
            label = "Item Name",
            value = uiState.name,
            onValueChange = viewModel::updateName,
            placeholder = "Enter Item Name",
            keyboardOptions = wordInput
        )
        Spacer(Modifier.height(12.dp))
        FormTextField(
            label = "Category",
            value = uiState.category,
            onValueChange = viewModel::updateCategory,
            placeholder = "Enter Category",
            keyboardOptions = wordInput
        )
        Spacer(Modifier.height(12.dp))
        PriceField("Full Plate Price", uiState.price, viewModel::updatePrice)
        Spacer(Modifier.height(12.dp))
        SwitchRow("Half Plate Available", uiState.isHalfPlateEnabled, viewModel::toggleHalfPlateEnabled)
        Spacer(Modifier.height(12.dp))
        if (uiState.isHalfPlateEnabled) {
            PriceField("Half Plate Price", uiState.halfPlatePrice, viewModel::updateHalfPlatePrice)
            Spacer(Modifier.height(12.dp))
        }
        FormTextArea(
            label = "Item Description",
            value = uiState.description,
            onValueChange = viewModel::updateDescription,
            placeholder = "Enter Item Description",
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
        )
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            VegOption("Veg", isVeg = true, selected = uiState.isVeg, viewModel::toggleVeg, Modifier.weight(1f))
            VegOption("Non-Veg", isVeg = false, selected = !uiState.isVeg, viewModel::toggleVeg, Modifier.weight(1f))
        }
        Spacer(Modifier.height(26.dp))

        Text(text = "When Is It Available?", style = SectionHeading)
        Spacer(Modifier.height(10.dp))
        SwitchRow("24 Hours", ALL_DAY_SESSION in uiState.sessions) {
            viewModel.toggleSession(ALL_DAY_SESSION)
        }
        Spacer(Modifier.height(6.dp))
        SessionRows(uiState, viewModel::toggleSession)

        if (uiState.isLoadingSessions && uiState.restaurantSessions.isEmpty()) {
            Text(text = "Loading sessions…", style = HelpText, modifier = Modifier.padding(vertical = 8.dp))
        }
        uiState.sessionsError?.let { error ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = error, style = ErrorText, modifier = Modifier.weight(1f))
                OutlinedPill(text = "Retry", onClick = { viewModel.loadSessions(businessId) })
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedPill(
            text = "Add Time",
            icon = Icons.Rounded.Add,
            onClick = {
                navController.navigate(
                    Screen.RestaurantTimings.createRoute(businessId, TimingsScreenMode.EDIT)
                )
            },
            modifier = Modifier.width(170.dp)
        )
    }
}

/** OK when the item is correct as it is; Save Changes once something was corrected. */
@Composable
private fun ProofreadButtons(
    uiState: MenuDetailsUiState,
    onOk: () -> Unit,
    onSaveChanges: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(modifier = Modifier.weight(1f)) {
            BrandButton(
                text = "OK",
                onClick = onOk,
                enabled = uiState.loadedItemId != null && !uiState.hasChanges,
                showArrow = false
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            BrandButton(
                text = "Save Changes",
                onClick = onSaveChanges,
                enabled = uiState.hasChanges && uiState.isComplete,
                loading = uiState.isLoading,
                showArrow = false
            )
        }
    }
}

@Composable
private fun PriceField(label: String, value: String, onValueChange: (String) -> Unit) {
    FormTextField(
        label = label,
        value = value,
        onValueChange = { input -> if (PRICE_INPUT.matches(input)) onValueChange(input) },
        placeholder = "Enter Price",
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Next
        ),
        visualTransformation = RupeeTransformation
    )
}

private val PRICE_INPUT = Regex("""\d{0,6}(\.\d{0,2})?""")

@Composable
private fun SwitchRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = { onToggle() })
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = SmallButtonLabel, modifier = Modifier.weight(1f))
        BrandSwitch(checked)
    }
}

@Composable
private fun VegOption(
    text: String,
    isVeg: Boolean,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color.Black else DisabledFill,
                shape = CircleShape
            )
            .selectable(selected = selected, role = Role.RadioButton) { if (!selected) onToggle() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        VegMark(isVeg)
        Spacer(Modifier.width(10.dp))
        Text(text = text, style = TextLink)
    }
}

/** The restaurant's sessions. Ones that are off are refused, unless the item was saved with them. */
@Composable
private fun SessionRows(uiState: MenuDetailsUiState, onToggle: (String) -> Unit) {
    uiState.restaurantSessions.forEach { session ->
        val key = session.key ?: return@forEach
        if (session.enabled || key in uiState.savedSessions) {
            SessionRow(
                name = if (session.enabled) session.name else "${session.name} (off)",
                times = "${RestaurantTimings.displayTime(session.open)} – " +
                    RestaurantTimings.displayTime(session.close),
                checked = key in uiState.sessions,
                onToggle = { onToggle(key) }
            )
        }
    }
    // Until the sessions are loaded, still show the ones the item has.
    if (uiState.restaurantSessions.isEmpty()) {
        (uiState.savedSessions - ALL_DAY_SESSION).forEach { key ->
            SessionRow(sessionLabel(key), "", key in uiState.sessions) { onToggle(key) }
        }
    }
}

@Composable
private fun SessionRow(name: String, times: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TickBox(checked)
        Spacer(Modifier.width(12.dp))
        Text(text = name, style = SmallButtonLabel, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(text = times, style = DetailLabel, color = Color.Black)
    }
}

/** Keeps the photo in the app's cache until it is uploaded. */
internal fun bitmapToUri(context: Context, bitmap: Bitmap): Uri {
    val file = File.createTempFile("camera_", ".jpg", context.cacheDir)
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
    return Uri.fromFile(file)
}
