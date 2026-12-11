package ru.nto.guestmanagement.mobile.ui.details

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

@Composable
internal fun DetailField(label: String, value: String, tag: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value, modifier = Modifier.testTag(tag))
    }
}
