package com.example.stylicamakeupclothingbrandapp.ui.checkout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.stylicamakeupclothingbrandapp.data.models.CartItem
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

@Composable
fun OrderSummaryCard(items: List<CartItem>) {
    var isExpanded by remember { mutableStateOf(false) }
    val totalItems = items.sumOf { it.quantity }
    val arrowRotation by animateFloatAsState(if (isExpanded) 180f else 0f, label = "arrow")

    SectionCard(title = "Order Summary", icon = Icons.Default.ShoppingBag) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$totalItems items", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = AppBlack)
            TextButton(onClick = { isExpanded = !isExpanded }) {
                Text(
                    if (isExpanded) "Hide" else "Show Details",
                    color = YellowAccent,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    null,
                    tint = YellowAccent,
                    modifier = Modifier.size(18.dp).rotate(arrowRotation)
                )
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Column {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.product.imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.product.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = AppBlack
                            )
                            Text("Qty: ${item.quantity}", fontSize = 12.sp, color = AppBlack.copy(alpha = 0.6f))
                        }
                        Text(
                            "\$${String.format("%.2f", item.product.price * item.quantity)}",
                            fontWeight = FontWeight.Bold,
                            color = AppBlack
                        )
                    }
                }
            }
        }
    }
}