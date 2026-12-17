package hr.ferit.grillpizza.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.ferit.grillpizza.ui.theme.BorderColor
import hr.ferit.grillpizza.ui.theme.DisabledColor
import hr.ferit.grillpizza.ui.theme.PrimaryRed
import hr.ferit.grillpizza.ui.theme.SecondaryText

/**
 * Reusable menu product card.
 *
 * This component deliberately does not depend on a specific Product model or
 * image-loading library. Pass the fields from your own model and provide an
 * optional image composable (for example, Coil's AsyncImage) through imageContent.
 *
 * priceText should already be formatted for display, e.g. "€8.50".
 */
@Composable
fun ProductCard(
    name: String,
    description: String,
    priceText: String,
    isAvailable: Boolean,
    onClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageContent: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.45f)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (imageContent != null) {
                    imageContent()
                } else {
                    Text(
                        text = "🍕",
                        fontSize = 36.sp,
                        color = SecondaryText
                    )
                }
            }

            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryRed
                )

                Button(
                    onClick = onAddClick,
                    enabled = isAvailable,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryRed,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFE7E2DC),
                        disabledContentColor = DisabledColor
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isAvailable) "Add" else "Unavailable")
                }
            }
        }
    }
}
