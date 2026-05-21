package com.example.stylicamakeupclothingbrandapp.ui.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

@Composable
fun PromoCard(
    promoCode: String,
    discount: Double,
    onApply: (String) -> Unit,
    onRemove: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    SectionCard(title = "Promo Code", icon = Icons.Default.LocalOffer) {
        if (promoCode.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Green.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .border(1.dp, Color.Green.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = Color.Green, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Code \"$promoCode\" applied! Saved \$${String.format("%.2f", discount)}",
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Green,
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp
                )
                IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, null, tint = Color.Green, modifier = Modifier.size(18.dp))
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.uppercase() },
                    placeholder = { Text("Enter promo code", fontSize = 14.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        focusManager.clearFocus()
                        onApply(input)
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = YellowAccent,
                        unfocusedBorderColor = AppBlack.copy(alpha = 0.2f),
                        cursorColor = AppBlack,
                        focusedContainerColor = AppWhite,
                        unfocusedContainerColor = AppWhite
                    )
                )
                Button(
                    onClick = { focusManager.clearFocus(); onApply(input) },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text("Apply", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("SAVE10" to "10% OFF", "FLAT5" to "\$5 OFF").forEach { (code, label) ->
                Box(
                    modifier = Modifier
                        .background(YellowAccent.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .border(1.dp, YellowAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .clickable { input = code; onApply(code) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row {
                        Text(code, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AppBlack)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(label, fontSize = 10.sp, color = AppBlack.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}