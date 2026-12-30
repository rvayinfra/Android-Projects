package com.example.adminapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.adminapp.R
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.keepAboveKeyboard
import com.example.adminapp.ui.state.LoginUIState
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.ErrorText
import com.example.adminapp.ui.theme.InputText
import com.example.adminapp.ui.theme.PillLabel
import com.example.adminapp.ui.theme.PlaceholderGrey
import com.example.adminapp.ui.theme.ScreenHeading
import com.example.adminapp.ui.theme.ScreenSubtitle
import com.example.adminapp.ui.theme.TermsText
import com.example.adminapp.ui.theme.TextLink
import com.example.adminapp.viewmodel.ILoginViewModel
import kotlinx.coroutines.flow.MutableStateFlow

/** Positions from the Login v7 spec, measured on a 412 x 915 dp screen including the system bars. */
private object LoginSpec {
    val LogoTop = 95.dp
    val LogoWidth = 264.dp
    val LogoHeight = 103.dp
    val LogoToPill = 13.dp          // 211 - (95 + 103)
    val PillHeight = 32.dp
    val PillToSheet = 49.dp         // 292 - (211 + 32)
    val SheetRadius = 40.dp
    val SideMargin = 21.dp
    val TermsBottom = 37.dp         // 915 - (840 + 2 x 19)
}

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: ILoginViewModel
) {
    val uiState by viewModel.loginUiState.collectAsState()
    val context = LocalContext.current

    if (uiState.isLoggedIn) {
        LaunchedEffect(Unit) {
            onLoginSuccess()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val logoTop = maxOf(LoginSpec.LogoTop, statusBarTop + 16.dp)
        val headerHeight = logoTop + LoginSpec.LogoHeight + LoginSpec.LogoToPill +
            LoginSpec.PillHeight + LoginSpec.PillToSheet
        val sheetMinHeight = maxOf(maxHeight - headerHeight, 0.dp)

        // The sheet fills the rest of the screen; with the keyboard open, everything scrolls.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            LoginHeader(logoTop = logoTop, height = headerHeight)

            // Amber shows through behind the sheet's rounded corners.
            Box(modifier = Modifier.background(BrandAmber)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = sheetMinHeight)
                        .clip(
                            RoundedCornerShape(
                                topStart = LoginSpec.SheetRadius,
                                topEnd = LoginSpec.SheetRadius
                            )
                        )
                        .background(Color.White)
                        .padding(horizontal = LoginSpec.SideMargin)
                        .padding(
                            top = 32.dp,
                            bottom = maxOf(LoginSpec.TermsBottom, navBarBottom + 12.dp)
                        ),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    LoginForm(
                        uiState = uiState,
                        viewModel = viewModel,
                        onForgotPassword = {
                            // TODO: open Forgot Password once that screen and its API exist
                            Toast.makeText(
                                context,
                                "Forgot Password is not available yet",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                    TermsLine(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginHeader(logoTop: Dp, height: Dp) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(BrandAmber)
            .padding(top = logoTop),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_rvay),
            contentDescription = "rVay",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(LoginSpec.LogoWidth, LoginSpec.LogoHeight)
        )
        Spacer(Modifier.height(LoginSpec.LogoToPill))
        Box(
            modifier = Modifier
                .size(LoginSpec.LogoWidth, LoginSpec.PillHeight)
                .background(Color.Black, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Admin App", style = PillLabel, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun LoginForm(
    uiState: LoginUIState,
    viewModel: ILoginViewModel,
    onForgotPassword: () -> Unit
) {
    Column {
        Text(text = "Login", style = ScreenHeading)
        Spacer(Modifier.height(8.dp))
        Text(text = "Enter your Email ID and Password.", style = ScreenSubtitle)
        Spacer(Modifier.height(22.dp))

        Column(modifier = Modifier.keepAboveKeyboard()) {
            LoginField(
                value = uiState.username,
                onValueChange = viewModel::onUsernameChange,
                placeholder = "Email ID",
                icon = Icons.Rounded.MailOutline,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )
            Spacer(Modifier.height(16.dp))
            LoginField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                placeholder = "Password",
                icon = Icons.Outlined.Lock,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        defaultKeyboardAction(ImeAction.Done)
                        viewModel.login()
                    }
                ),
                visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
                trailing = {
                    // 48 touch area; puts the 24 icon 19 from the pill's right edge.
                    IconButton(
                        onClick = viewModel::togglePasswordVisibility,
                        modifier = Modifier
                            .padding(end = 7.dp)
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isPasswordVisible) Icons.Outlined.VisibilityOff
                            else Icons.Outlined.Visibility,
                            contentDescription = if (uiState.isPasswordVisible) "Hide password"
                            else "Show password",
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            )

            // 48 high touch area, with the text 10 below the password field.
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onForgotPassword)
                    .padding(start = 6.dp, top = 10.dp, end = 6.dp)
            ) {
                Text(text = "Forgot Password?", style = TextLink)
            }
            Spacer(Modifier.height(6.dp))

            BrandButton(
                text = "Submit",
                height = 59.dp,
                enabled = uiState.canSubmit,
                loading = uiState.isLoading,
                onClick = viewModel::login
            )

            if (!uiState.errorMessage.isNullOrEmpty()) {
                Text(
                    text = uiState.errorMessage,
                    style = ErrorText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
            }
        }
    }
}

/** Outlined pill: icon, divider, text and an optional trailing button. */
@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = InputText,
        cursorBrush = SolidColor(Color.Black),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(1.dp, Color.Black, RoundedCornerShape(28.dp))
                    .padding(start = 19.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(1.dp, 26.dp)
                        .background(Color.Black)
                )
                Spacer(Modifier.width(14.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = InputText,
                            color = PlaceholderGrey,
                            maxLines = 1
                        )
                    }
                    innerTextField()
                }
                if (trailing != null) trailing() else Spacer(Modifier.width(19.dp))
            }
        }
    )
}

/** The links are styled only: there are no Terms or Privacy pages to open yet. */
@Composable
private fun TermsLine(modifier: Modifier = Modifier) {
    val link = SpanStyle(color = Color.Black, textDecoration = TextDecoration.Underline)
    Text(
        text = buildAnnotatedString {
            append("By continuing, you agree to our ")
            withStyle(link) { append("Terms of Service") }
            append("\nand ")
            withStyle(link) { append("Privacy Policy") }
        },
        style = TermsText,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

class PreviewILoginViewModel() : ILoginViewModel{
    override val loginUiState: MutableStateFlow<LoginUIState> =
        MutableStateFlow(LoginUIState())
    override fun updateLoginState(update: (LoginUIState) -> LoginUIState) {}

    override fun onUsernameChange(username: String) {}

    override fun onPasswordChange(password: String) {}

    override fun togglePasswordVisibility() {}

    override fun login() {}
}

@Preview(widthDp = 412, heightDp = 915)
@Composable
fun PreviewLoginScreen(){
    LoginScreen(
        onLoginSuccess = {},
        viewModel = PreviewILoginViewModel()
    )
}
