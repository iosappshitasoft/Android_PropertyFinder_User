package com.app.propertyfinder.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.app.propertyfinder.R
import com.app.propertyfinder.ui.theme.MolumulkPrimaryCoralRed
import com.app.propertyfinder.ui.theme.MolumulkSuccessGreen
import com.app.propertyfinder.ui.theme.PrimaryColor
import com.app.propertyfinder.ui.theme.PrimaryColorDisable
import com.app.propertyfinder.ui.theme.TabPrimary
import com.app.propertyfinder.ui.theme.TextPrimary
import com.app.propertyfinder.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun PhoneOtpVerificationDialog(
    phoneNumber: String,
    isVerifying: Boolean,
    statusMessage: String?,
    isStatusSuccess: Boolean,
    onDismiss: () -> Unit,
    onVerify: (String) -> Unit,
    onResend: (onSuccess: () -> Unit) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        PhoneOtpVerificationContent(
            phoneNumber = phoneNumber,
            isVerifying = isVerifying,
            statusMessage = statusMessage,
            isStatusSuccess = isStatusSuccess,
            onDismiss = onDismiss,
            onVerify = onVerify,
            onResend = onResend
        )
    }
}

@Composable
private fun PhoneOtpVerificationContent(
    phoneNumber: String,
    isVerifying: Boolean,
    statusMessage: String?,
    isStatusSuccess: Boolean,
    onDismiss: () -> Unit,
    onVerify: (String) -> Unit,
    onResend: (onSuccess: () -> Unit) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var otpValue by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    var isFieldFocused by remember { mutableStateOf(false) }
    var resendTrigger by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        delay(200)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    LaunchedEffect(resendTrigger) {
        if (resendTrigger > 0) {
            delay(50)
            focusManager.clearFocus(force = true)
            delay(50)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(24.dp)
            ) {
                AppIcon(
                    resId = R.drawable.ic_cancel,
                    contentDescription = "Cancel",
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.otpvalidimg),
                    contentDescription = null,
                    modifier = Modifier
                        .size(88.dp)
                        .padding(top = 30.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                AppTextSemiBold(
                    text = stringResource(R.string.verify_phone),
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                AppTextRegular(
                    text = stringResource(R.string.enter_6_digit_verification_code_sent_to),
                    fontSize = 13.sp,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                AppTextMedium(phoneNumber, color = TabPrimary)

                Spacer(modifier = Modifier.height(28.dp))

                Box(contentAlignment = Alignment.Center) {
                    BasicTextField(
                        value = otpValue,
                        onValueChange = { newVal ->
                            otpValue = newVal.filter { it.isDigit() }.take(6)
                        },
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            .onFocusChanged { isFieldFocused = it.isFocused }
                            .size(1.dp)
                            .alpha(0f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        cursorBrush = SolidColor(Color.Transparent),
                        textStyle = TextStyle(color = Color.Transparent)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(
                            space = 6.dp,
                            alignment = Alignment.CenterHorizontally
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            }
                    ) {
                        repeat(6) { index ->
                            val char = otpValue.getOrNull(index)?.toString().orEmpty()
                            val isFocused = isFieldFocused &&
                                otpValue.length < 6 &&
                                index == otpValue.length
                            var cursorVisible by remember { mutableStateOf(true) }
                            LaunchedEffect(isFocused) {
                                if (isFocused) {
                                    while (true) {
                                        cursorVisible = true
                                        delay(500)
                                        cursorVisible = false
                                        delay(500)
                                    }
                                } else {
                                    cursorVisible = false
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .border(
                                        width = 1.dp,
                                        color = when {
                                            !statusMessage.isNullOrBlank() && !isStatusSuccess -> PrimaryColor
                                            isFocused -> PrimaryColor
                                            else -> Color.Gray.copy(alpha = 0.3f)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .background(Color.Transparent, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (char.isNotEmpty()) {
                                    Text(
                                        text = char,
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.W500,
                                            textAlign = TextAlign.Center,
                                            color = TextPrimary
                                        )
                                    )
                                } else if (isFocused && cursorVisible) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.5.dp)
                                            .height(20.dp)
                                            .background(PrimaryColor)
                                    )
                                }
                            }
                        }
                    }
                }

                if (!statusMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    AppTextRegular(
                        text = statusMessage,
                        fontSize = 12.sp,
                        color = if (isStatusSuccess) MolumulkSuccessGreen else Color.Red,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (otpValue.length == 6 && !isVerifying) {
                            onVerify(otpValue)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp)
                        .height(48.dp),
                    enabled = otpValue.length == 6 && !isVerifying,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MolumulkPrimaryCoralRed,
                        disabledContainerColor = PrimaryColorDisable
                    ),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = if (isVerifying) {
                            stringResource(R.string.verifying)
                        } else {
                            stringResource(R.string.verify)
                        },
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(25.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 30.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppTextRegular(
                        text = stringResource(R.string.didnt_receive_message),
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    AppSpacerH(8)
                    AppTextSemiBold(
                        text = stringResource(R.string.resend_it),
                        fontSize = 14.sp,
                        color = TabPrimary,
                        modifier = Modifier.clickable(enabled = !isVerifying) {
                            onResend {
                                otpValue = ""
                                resendTrigger++
                            }
                        }
                    )
                }
            }
        }
    }
}
