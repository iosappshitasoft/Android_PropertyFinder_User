package com.app.propertyfinder.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.app.propertyfinder.R
import com.app.propertyfinder.api.TokenManager
import com.app.propertyfinder.api.network.ApiResult
import com.app.propertyfinder.api.viewmodel.AuthViewModel
import com.app.propertyfinder.navigation.Route
import com.app.propertyfinder.ui.components.AppIcon
import com.app.propertyfinder.ui.components.AppImage
import com.app.propertyfinder.ui.components.AppLoader
import com.app.propertyfinder.ui.components.AppSpacerH
import com.app.propertyfinder.ui.components.AppSpacerV
import com.app.propertyfinder.ui.components.AppSpacerWeight
import com.app.propertyfinder.ui.components.AppTextBold
import com.app.propertyfinder.ui.components.AppTextMedium
import com.app.propertyfinder.ui.components.AppTextRegular
import com.app.propertyfinder.ui.components.PrimaryRoundButton
import com.app.propertyfinder.ui.theme.MolumulkDimens
import com.app.propertyfinder.ui.theme.MolumulkPrimaryCoralRed
import com.app.propertyfinder.ui.theme.PrimaryColor
import com.app.propertyfinder.ui.theme.TabPrimary
import com.app.propertyfinder.ui.theme.TextPrimary
import com.app.propertyfinder.ui.theme.TextSecondary
import com.app.propertyfinder.utils.Constants
import com.app.propertyfinder.utils.CustomToastMessage
import com.app.propertyfinder.utils.PrefUtils

@Composable
fun PhoneOtpScreen(navController: NavController) {
    val viewModel: AuthViewModel = hiltViewModel()
    val context = LocalContext.current
    val previousHandle = remember(navController) {
        navController.previousBackStackEntry?.savedStateHandle
    }
    val otpPurpose = previousHandle?.get<String>("otpPurpose").orEmpty()
    val phoneNumber = previousHandle?.get<String>("otpPhoneNumber").orEmpty()
    val phoneCode = previousHandle?.get<String>("otpPhoneCode").orEmpty()
    val isForgotPassword = otpPurpose == "forgot_password"
    val isEditProfilePhone = otpPurpose == "edit_profile_phone"

    val digits = remember { mutableStateListOf("", "", "", "", "", "") }
    val focusRequesters = remember { List(6) { FocusRequester() } }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val otpValue = digits.joinToString("")

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(250)
        runCatching { focusRequesters.first().requestFocus() }
    }

    fun accessToken(): String {
        val saved = PrefUtils.getString(Constants.TAG_ACCESS_TOKEN, "").orEmpty()
        return TokenManager.accessToken.ifBlank { saved }
    }

    fun sendOtp(onSuccess: () -> Unit) {
        isLoading = true
        errorMessage = null
        if (isForgotPassword) {
            val request = hashMapOf<String, Any>("phoneNumber" to phoneNumber)
            viewModel.sendOtp(request) { response ->
                isLoading = false
                when (response) {
                    is ApiResult.Success -> {
                        CustomToastMessage.showSuccess(
                            context,
                            response.body.message ?: "OTP sent successfully"
                        )
                        onSuccess()
                    }
                    is ApiResult.Error -> {
                        errorMessage = response.message
                        CustomToastMessage.showError(context, response.message)
                    }
                }
            }
        } else {
            val token = accessToken()
            if (token.isBlank()) {
                isLoading = false
                CustomToastMessage.showError(context, "Session missing. Please login again.")
                return
            }
            val request = hashMapOf<String, Any>(
                "phoneNumber" to phoneNumber,
                "phoneCode" to phoneCode
            )
            viewModel.sendPhoneOtp(token, request) { response ->
                isLoading = false
                when (response) {
                    is ApiResult.Success -> {
                        CustomToastMessage.showSuccess(
                            context,
                            response.body.message ?: "OTP sent successfully"
                        )
                        onSuccess()
                    }
                    is ApiResult.Error -> {
                        errorMessage = response.message
                        CustomToastMessage.showError(context, response.message)
                    }
                }
            }
        }
    }

    fun verifyOtp() {
        if (otpValue.length != 6) {
            CustomToastMessage.showError(context, "Kindly enter the 6-digit OTP")
            return
        }
        isLoading = true
        errorMessage = null
        if (isForgotPassword) {
            val request = hashMapOf<String, Any>(
                "phoneNumber" to phoneNumber,
                "otp" to otpValue
            )
            viewModel.verifyOtp(request) { response ->
                isLoading = false
                when (response) {
                    is ApiResult.Success -> {
                        navController.currentBackStackEntry?.savedStateHandle?.apply {
                            set("email", "")
                            set("phoneNumber", phoneNumber)
                        }
                        navController.navigate(Route.Change_Password.route)
                    }
                    is ApiResult.Error -> {
                        errorMessage = response.message
                        CustomToastMessage.showError(context, response.message)
                    }
                }
            }
        } else {
            val token = accessToken()
            if (token.isBlank()) {
                isLoading = false
                CustomToastMessage.showError(context, "Session missing. Please login again.")
                return
            }
            val request = hashMapOf<String, Any>(
                "phoneNumber" to phoneNumber,
                "phoneCode" to phoneCode,
                "otp" to otpValue
            )
            viewModel.verifyPhoneOtp(token, request) { response ->
                isLoading = false
                when (response) {
                    is ApiResult.Success -> {
                        val fromEditProfile = isEditProfilePhone ||
                            navController.previousBackStackEntry?.destination?.route == Route.EditProfile.route
                        if (fromEditProfile) {
                            CustomToastMessage.showSuccess(
                                context,
                                response.body.message ?: "Phone number verified successfully"
                            )
                            previousHandle?.set("reload_edit_profile", true)
                            navController.popBackStack()
                        } else {
                            previousHandle?.set("phone_otp_verified", true)
                            navController.popBackStack()
                        }
                    }
                    is ApiResult.Error -> {
                        errorMessage = response.message
                        CustomToastMessage.showError(context, response.message)
                    }
                }
            }
        }
    }

    Scaffold(containerColor = Color.Transparent) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            AppImage(
                resId = R.drawable.login_bg,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppImage(
                        resId = R.drawable.login_logo,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .width(33.dp)
                            .height(50.dp)
                    )
                    Row(
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable { navController.popBackStack() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppImage(
                            resId = R.drawable.ic_chevron_left,
                            modifier = Modifier.size(20.dp)
                        )
                        AppSpacerH(4)
                        AppTextMedium(stringResource(R.string.back), color = Color.White)
                    }
                }

                AppSpacerV(20)
                AppTextBold(
                    text = stringResource(R.string.verify_your_account),
                    color = Color.White,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                AppSpacerV(40)

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 30.dp)
                    ) {
                        AppTextMedium(stringResource(R.string.enter_the_6_digit_code_sent_to_your_phone))
                        AppSpacerV(8)
                        AppTextMedium(phoneNumber, color = TabPrimary)
                        AppSpacerV(24)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(6) { index ->
                                BasicTextField(
                                    value = digits[index],
                                    onValueChange = { input ->
                                        errorMessage = null
                                        val onlyDigits = input.filter { it.isDigit() }
                                        when {
                                            onlyDigits.length > 1 -> {
                                                onlyDigits.take(6).forEachIndexed { pasteIndex, char ->
                                                    digits[pasteIndex] = char.toString()
                                                }
                                                val next = (onlyDigits.length).coerceAtMost(5)
                                                focusRequesters[next].requestFocus()
                                            }
                                            onlyDigits.isEmpty() -> {
                                                digits[index] = ""
                                            }
                                            else -> {
                                                digits[index] = onlyDigits.takeLast(1)
                                                if (index < 5) {
                                                    focusRequesters[index + 1].requestFocus()
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .focusRequester(focusRequesters[index])
                                        .onPreviewKeyEvent { event ->
                                            if (
                                                event.type == KeyEventType.KeyDown &&
                                                event.key == Key.Backspace &&
                                                digits[index].isEmpty() &&
                                                index > 0
                                            ) {
                                                digits[index - 1] = ""
                                                focusRequesters[index - 1].requestFocus()
                                                true
                                            } else {
                                                false
                                            }
                                        }
                                        .border(
                                            width = 1.5.dp,
                                            color = if (errorMessage != null) {
                                                PrimaryColor
                                            } else {
                                                Color(0xFFBDBDBD)
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .background(Color.White, RoundedCornerShape(10.dp)),
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        textAlign = TextAlign.Center
                                    ),
                                    cursorBrush = SolidColor(PrimaryColor),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    decorationBox = { inner ->
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            inner()
                                        }
                                    }
                                )
                            }
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            AppSpacerV(10)
                            AppTextRegular(
                                text = errorMessage.orEmpty(),
                                color = PrimaryColor,
                                fontSize = 12.sp
                            )
                        }

                        AppSpacerV(20)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppTextRegular(
                                text = stringResource(R.string.didnt_receive_otp),
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                            AppSpacerH(6)
                            AppTextBold(
                                text = stringResource(R.string.resend_it),
                                fontSize = 14.sp,
                                color = TabPrimary,
                                modifier = Modifier.clickable(enabled = !isLoading) {
                                    sendOtp {
                                        digits.indices.forEach { digits[it] = "" }
                                        focusRequesters.first().requestFocus()
                                    }
                                }
                            )
                        }

                        AppSpacerWeight(1f)
                        PrimaryRoundButton(
                            text = stringResource(R.string.verify),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(MolumulkDimens.PrimaryButtonHeight),
                            containerColor = MolumulkPrimaryCoralRed,
                            cornerRadius = MolumulkDimens.PrimaryCtaRadius,
                            enabled = !isLoading && otpValue.length == 6
                        ) {
                            verifyOtp()
                        }
                        AppSpacerV(20)
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    AppLoader()
                }
            }
        }
    }
}
