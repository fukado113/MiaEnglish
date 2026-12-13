package com.mia.sunnyenglish.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import kotlin.random.Random

/**
 * Multiplication gate (a × b = ?) to protect the Parent Dashboard from accidental child taps.
 */
@Composable
fun ParentGateDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    val a = remember { Random.nextInt(4, 10) }
    val b = remember { Random.nextInt(4, 10) }
    var answer by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Góc Dành Cho Ba Mẹ 🔒",
                    style = MaterialTheme.typography.titleLarge,
                    color = SunnyBrown
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Ba mẹ giải phép tính để mở khóa:",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "$a × $b = ?",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SunnyBrown
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = answer,
                    onValueChange = {
                        answer = it.filter { ch -> ch.isDigit() }
                        showError = false
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("Kết quả") },
                    isError = showError
                )
                if (showError) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Chưa đúng, ba mẹ thử lại nhé!", color = Color.Red, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Đóng")
                    }
                    Button(
                        onClick = {
                            if (answer.toIntOrNull() == a * b) {
                                onUnlocked()
                            } else {
                                showError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber)
                    ) {
                        Text("Mở khóa", color = SunnyBrown, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
