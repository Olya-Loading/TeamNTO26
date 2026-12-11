package ru.nto.guestmanagement.mobile.ui.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.data.RequestSummary
import ru.nto.guestmanagement.mobile.data.formatDate
import ru.nto.guestmanagement.mobile.data.formatInterval
import ru.nto.guestmanagement.mobile.ui.common.StatusLabel

@Composable
fun CardProfile(card: RequestSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    val openRequest by rememberUpdatedState(onClick)
    val colors = MaterialTheme.colorScheme
    val borderColor = if (focused) colors.primary else colors.outlineVariant
    val cardModifier = modifier
        .fillMaxWidth()
        .semantics(mergeDescendants = false) {
            role = Role.Button
            this.onClick(label = "Открыть заявку") {
                openRequest()
                true
            }
        }
        .pointerInput(Unit) { detectTapGestures { openRequest() } }
        .onKeyEvent { event ->
            val opensCard = event.key == Key.Enter || event.key == Key.Spacebar
            if (opensCard && event.type == KeyEventType.KeyUp) openRequest()
            opensCard
        }
        .onFocusChanged { focused = it.isFocused }
        .focusable()

    OutlinedCard(modifier = cardModifier, border = BorderStroke(1.dp, borderColor)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = card.fullName,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.testTag("request_name"),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = formatDate(card.validFrom),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .testTag("request_date"),
                )
                Text(
                    text = formatInterval(card.validFrom, card.validTo),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .testTag("request_time"),
                )
                StatusLabel(
                    card.status,
                    "request_status",
                    Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }
}
