package com.example.opencity.models

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.opencity.R
import kotlinx.serialization.Serializable

@Entity(tableName = "reports")
@Serializable
data class Report(
    @PrimaryKey val id: Int,
    val title: String,
    val category: String,
    val description: String,
    val address: String,
    val status: ReportStatus,
    val date: String
)

enum class ReportStatus {
    REPORTED,       // Default, when reported
    CONFIRMED,      // Other users confirmed / admins aproved it
    IN_RESOLUTION,  // There is currently an effort being done to solve it
    RESOLVED,       // It is considered a case closed and solved
    DENIED,         // Maybe from Spam, or simply fake, should also include a message of why

    UNKNOWN         // Used for when the status returned in the API is not recognized
}


fun ReportStatus.toStringRes(): Int = when (this) {
    ReportStatus.REPORTED -> R.string.report_status_reported
    ReportStatus.CONFIRMED -> R.string.report_status_confirmed
    ReportStatus.IN_RESOLUTION -> R.string.report_status_in_resolution
    ReportStatus.RESOLVED -> R.string.report_status_resolved
    ReportStatus.DENIED -> R.string.report_status_denied
    else -> R.string.report_status_undefined // Should never occur, but for safety
}

@Composable
fun ReportStatus.toColourValue(): Color = when (this) {
    ReportStatus.REPORTED -> MaterialTheme.colorScheme.error
    ReportStatus.CONFIRMED -> MaterialTheme.colorScheme.primary
    ReportStatus.IN_RESOLUTION -> MaterialTheme.colorScheme.primary
    ReportStatus.RESOLVED -> MaterialTheme.colorScheme.tertiary
    ReportStatus.DENIED -> MaterialTheme.colorScheme.error
    else -> {MaterialTheme.colorScheme.error}
}
