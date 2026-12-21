package hr.ferit.grillpizza.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hr.ferit.grillpizza.model.OrderStatus
import hr.ferit.grillpizza.ui.theme.BorderColor
import hr.ferit.grillpizza.ui.theme.ErrorContainer
import hr.ferit.grillpizza.ui.theme.ErrorRed
import hr.ferit.grillpizza.ui.theme.InfoBlue
import hr.ferit.grillpizza.ui.theme.InfoContainer
import hr.ferit.grillpizza.ui.theme.SecondaryText
import hr.ferit.grillpizza.ui.theme.SuccessContainer
import hr.ferit.grillpizza.ui.theme.SuccessGreen
import hr.ferit.grillpizza.ui.theme.WarningContainer
import hr.ferit.grillpizza.ui.theme.WarningOrange

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val colors = when (status.uppercase()) {
        "PENDING" -> WarningContainer to WarningOrange
        "PREPARING" -> InfoContainer to InfoBlue
        "READY", "COMPLETED" -> SuccessContainer to SuccessGreen
        "CANCELLED", "CANCELED" -> ErrorContainer to ErrorRed
        else -> BorderColor to SecondaryText
    }
    val container = colors.first
    val content = colors.second

    Surface(
        modifier = modifier,
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = OrderStatus.fromString(status).label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
