package com.example.mapapplication.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.utility.toDistanceText


@Composable
fun RestaurantItem(
    item: RecyclerData,
    isHighlighted: Boolean,
    onClick: (RecyclerData) -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .clickable {
                onClick(item)
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                if (isHighlighted)
                    Color(0xFFFFF8E1)
                else
                    Color.White
        ),
        border =
            if (isHighlighted)
                BorderStroke(
                    2.dp,
                    Color(0xFFFF9800)
                )
            else
                null,
        elevation = CardDefaults.cardElevation(
            defaultElevation =
                if (isHighlighted)
                    10.dp
                else
                    4.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {

            // =====================================================
            // LEFT IMAGE
            // =====================================================

            Box {

                if (item.image != null) {

                    Image(
                        bitmap = item.image.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .width(130.dp)
                            .height(120.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )

                } else {

                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .height(120.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.LightGray)
                    )
                }

                // Optional favorite icon
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // =====================================================
            // RIGHT CONTENT
            // =====================================================

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(120.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                // Restaurant name
                Text(
                    text = item.name ?: "",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Rating + ETA
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "4.2",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "•",
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = item.estimatedTime,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "•",
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = item.distanceInMeters.toDistanceText(),
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                // Address
                Text(
                    text = item.address ?: "",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Offer text
                Text(
                    text =  "50% OFF",
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}


