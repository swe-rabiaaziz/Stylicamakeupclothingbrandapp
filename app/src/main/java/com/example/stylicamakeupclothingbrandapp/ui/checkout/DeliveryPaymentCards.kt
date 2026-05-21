package com.example.stylicamakeupclothingbrandapp.ui.checkout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

@Composable
fun DeliveryCard(
    selectedSpeed: String,
    deliveryFee: Double,
    onSpeedSelect: (String) -> Unit
) {
    SectionCard(title = "Delivery Options", icon = Icons.Default.DeliveryDining) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DeliveryOption(
                title = "Standard",
                subtitle = "3-5 days",
                price = deliveryFee,
                isSelected = selectedSpeed == "Standard",
                isPopular = false,
                onClick = { onSpeedSelect("Standard") },
                modifier = Modifier.weight(1f)
            )
            DeliveryOption(
                title = "Express",
                subtitle = "1-2 days",
                price = deliveryFee * 2,
                isSelected = selectedSpeed == "Express",
                isPopular = true,
                onClick = { onSpeedSelect("Express") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DeliveryOption(
    title: String,
    subtitle: String,
    price: Double,
    isSelected: Boolean,
    isPopular: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                if (isSelected) YellowAccent.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.05f),
                RoundedCornerShape(8.dp)
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) YellowAccent else Color.Gray.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.defaultMinSize(minHeight = 80.dp)) {
            if (isPopular) {
                Box(
                    modifier = Modifier
                        .background(YellowAccent, RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .align(Alignment.End)
                ) {
                    Text("Popular", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = AppBlack)
                }
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontWeight = FontWeight.Bold, color = AppBlack)
                if (isSelected) Icon(Icons.Default.CheckCircle, null, tint = YellowAccent, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, fontSize = 12.sp, color = AppBlack.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(4.dp))
            Text("\$${String.format("%.2f", price)}", fontWeight = FontWeight.Bold, color = AppBlack)
        }
    }
}

@Composable
fun PaymentCard(
    selectedPayment: String,
    onPaymentSelect: (String) -> Unit
) {
    val options = listOf(
        Triple("Card", Icons.Default.CreditCard, "Card"),
        Triple("Cash on Delivery", Icons.Default.Money, "Cash on Delivery"),
        Triple("Google Pay", Icons.Default.Payment, "Google Pay")
    )

    SectionCard(title = "Payment Method", icon = Icons.Default.Payment) {
        options.forEach { (label, icon, value) ->
            val isSelected = selectedPayment == value
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .background(
                        if (isSelected) YellowAccent.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.05f),
                        RoundedCornerShape(8.dp)
                    )
                    .border(
                        width = if (isSelected) 2.dp else 0.dp,
                        color = if (isSelected) YellowAccent else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onPaymentSelect(value) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, null, tint = if (isSelected) YellowAccent else Color.Gray, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold, color = AppBlack, modifier = Modifier.weight(1f))
                if (isSelected) Icon(Icons.Default.CheckCircle, null, tint = YellowAccent, modifier = Modifier.size(18.dp))
            }
        }
    }
}