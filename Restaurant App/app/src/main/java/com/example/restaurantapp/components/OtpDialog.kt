package com.example.restaurantapp.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun OtpDialog(
    onDismiss: () -> Unit,
    onVerify: (String) -> Unit,
    error: String?    // <-- ADD THIS
) {
    var otp by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { LabeledText(text = "Enter 4-digit OTP") },
        text = {
            Column {
                LabeledEditTextField(
                    value = otp,
                    onValueChange = {
                        if (it.length <= 4 && it.all { ch -> ch.isDigit() })
                            otp = it
                    },

                    //placeholder = { LabeledText(text = "----") }
                )

                // 🔥 Show error under OTP field
                if (error != null) {
                    Text(
                        text = error,
                        color = Color.Red,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            PrimaryButton(
                onClick = { onVerify(otp) },
                enabled = otp.length == 4,
                text = "Verify"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                LabeledText(text = "Cancel")
            }
        }
    )
}


/*@Composable
fun OtpDialog(
    onDismiss: () -> Unit,
    onVerify: (String) -> Unit
) {
    var otp by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enter 4-digit OTP") },
        text = {
            OutlinedTextField(
                value = otp,
                onValueChange = {
                    if (it.length <= 4 && it.all { ch -> ch.isDigit() })
                        otp = it
                },
                placeholder = { LabeledText(text = "----") }
            )
        },
        confirmButton = {
            PrimaryButton(
                onClick = { onVerify(otp) },
                enabled = otp.length == 4,
                text = "Verify"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                LabeledText( text = "Cancel")
            }
        }
    )
}*/

@Preview
@Composable
fun PreviewOtpDialog(){
    OtpDialog(
        onDismiss = {},
        onVerify = {},
        error = ""
    )
}