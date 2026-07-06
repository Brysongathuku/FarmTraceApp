// ui/components/SharedComponents.kt
package com.farmtrace.app.ui.components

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
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.farmtrace.app.ui.theme.BgCard
import com.farmtrace.app.ui.theme.BgPrimary
import com.farmtrace.app.ui.theme.Divider
import com.farmtrace.app.ui.theme.ErrorRed
import com.farmtrace.app.ui.theme.Green50
import com.farmtrace.app.ui.theme.Green700
import com.farmtrace.app.ui.theme.Green800
import com.farmtrace.app.ui.theme.StatusApproved
import com.farmtrace.app.ui.theme.StatusApprovedBg
import com.farmtrace.app.ui.theme.StatusPending
import com.farmtrace.app.ui.theme.StatusPendingBg
import com.farmtrace.app.ui.theme.StatusRejected
import com.farmtrace.app.ui.theme.StatusRejectedBg
import com.farmtrace.app.ui.theme.TextHint
import com.farmtrace.app.ui.theme.TextPrimary
import com.farmtrace.app.ui.theme.TextSecondary

// ── Status Badge ───────────────────────────────────────────────────────────────
@Composable
fun StatusBadge(status: String) {
    val (bg, textColor, label) = when (status.uppercase()) {
        "APPROVED" -> Triple(StatusApprovedBg, StatusApproved, "Approved")
        "REJECTED" -> Triple(StatusRejectedBg, StatusRejected, "Rejected")
        else       -> Triple(StatusPendingBg,  StatusPending,  "Pending")
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

// ── Crop Badge ─────────────────────────────────────────────────────────────────
@Composable
fun CropBadge(cropType: String) {
    val isTea = cropType.equals("TEA", ignoreCase = true)
    val bg    = if (isTea) Green50 else Color(0xFFFBE9E7)
    val fg    = if (isTea) Green800 else Color(0xFF8D4E2A)
    val label = if (isTea) "🌿 Tea" else "☕ Coffee"
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

// ── Farmer Card ────────────────────────────────────────────────────────────────
data class FarmerCardData(
    val id: String,
    val fullName: String,
    val farmName: String,
    val cropType: String,
    val status: String,
    val thumbnailUrl: String? = null
)

@Composable
fun FarmerCard(
    farmer: FarmerCardData,
    onClick: () -> Unit
) {
    Card(
        onClick    = onClick,
        shape      = RoundedCornerShape(16.dp),
        colors     = CardDefaults.cardColors(containerColor = BgCard),
        elevation  = CardDefaults.cardElevation(2.dp),
        modifier   = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail
            Box(
                modifier         = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Green50),
                contentAlignment = Alignment.Center
            ) {
                if (farmer.thumbnailUrl != null) {
                    AsyncImage(
                        model        = farmer.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier     = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Green700
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    farmer.farmName,
                    color      = TextPrimary,
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines   = 1
                )
                Text(
                    farmer.fullName,
                    color    = TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CropBadge(farmer.cropType)
                    StatusBadge(farmer.status)
                }
            }
        }
    }
}

// ── Loading State ──────────────────────────────────────────────────────────────
@Composable
fun LoadingState() {
    Box(
        modifier         = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Green700)
    }
}

// ── Error State ────────────────────────────────────────────────────────────────
@Composable
fun ErrorState(message: String, onRetry: (() -> Unit)? = null) {
    Column(
        modifier             = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment  = Alignment.CenterHorizontally
    ) {
        Text(message, color = ErrorRed, fontSize = 14.sp)
        if (onRetry != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Tap to retry",
                color    = Green700,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onRetry() }
            )
        }
    }
}

// ── Empty State ────────────────────────────────────────────────────────────────
@Composable
fun EmptyState(
    message: String,
    icon: ImageVector = Icons.Default.Agriculture
) {
    Column(
        modifier             = Modifier
            .fillMaxWidth()
            .padding(48.dp),
        horizontalAlignment  = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint     = TextHint,
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(message, color = TextHint, fontSize = 14.sp)
    }
}