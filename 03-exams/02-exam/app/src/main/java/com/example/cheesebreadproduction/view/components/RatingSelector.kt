package com.example.cheesebreadproduction.view.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.cheesebreadproduction.R
import com.example.cheesebreadproduction.view.theme.StarYellow

@Composable
private fun starColor(star: Int, rating: Int): Color {
    return if (star <= rating) StarYellow else MaterialTheme.colorScheme.outlineVariant
}

@Composable
fun RatingStars(rating: Int, modifier: Modifier = Modifier, starSize: Dp = 18.dp) {
    Row(modifier = modifier) {
        for (star in 1..5) {
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                tint = starColor(star, rating),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun RatingSelector(
    label: String,
    rating: Int,
    onRatingSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (rating == 0) "Not rated" else "$rating/5",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row {
            for (star in 1..5) {
                IconButton(onClick = { onRatingSelected(star) }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = "$star of 5",
                        tint = starColor(star, rating),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
