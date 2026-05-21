package com.example.stylicamakeupclothingbrandapp.ui.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.stylicamakeupclothingbrandapp.data.models.CartItem
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

@Composable
fun CartItemCard(
    item: CartItem,
    isSelected: Boolean,
    onSelect: (Boolean) -> Unit,
    onProductClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = onSelect,
                colors = CheckboxDefaults.colors(
                    checkedColor = YellowAccent,
                    checkmarkColor = AppBlack
                )
            )

            Spacer(modifier = Modifier.width(4.dp))

            AsyncImage(
                model = item.product.imageUrl,
                contentDescription = item.product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = AppBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "\$${String.format("%.2f", item.product.price)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = YellowAccent
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecrement,
                    enabled = item.quantity > 1
                ) {
                    Icon(
                        Icons.Default.RemoveCircleOutline,
                        contentDescription = null,
                        tint = if (item.quantity > 1) AppBlack else AppBlack.copy(alpha = 0.3f)
                    )
                }
                Text(
                    text = "${item.quantity}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppBlack
                )
                IconButton(onClick = onIncrement) {
                    Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = AppBlack)
                }
            }
        }
    }
}