package com.pinder.app.ui.map

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.models.MapUser
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.CalculateDistance
import kotlin.math.roundToInt

/**
 * @param me null until my location is loaded
 * @param map shows people and tells who was tapped, or null for a tap on an empty place; replaced in tests
 */
@Composable
fun MapScreen(me: MapUser?, matches: List<MapUser>, onOpenProfile: (MapUser) -> Unit, onOpenChat: (MapUser) -> Unit, onBack: () -> Unit,
              map: @Composable (onSelect: (MapUser?) -> Unit) -> Unit = { PeopleMap(me, matches, it) }) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    // Somebody who stops being visible also disappears from here
    val selected = (matches + listOfNotNull(me)).find { it.userId == selectedId }
    Box(Modifier.fillMaxSize()) {
        map { selectedId = it?.userId }
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.background, shadowElevation = 3.dp) {
                IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back_arrow), stringResource(R.string.back)) }
            }
            if (selected != null) {
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.background, shadowElevation = 3.dp,
                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) { Person(selected, me, onOpenProfile, onOpenChat) }
            }
        }
    }
}

@Composable
private fun Person(user: MapUser, me: MapUser?, onOpenProfile: (MapUser) -> Unit, onOpenChat: (MapUser) -> Unit) {
    val isMe = user.userId == me?.userId
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.clickable(onClickLabel = stringResource(R.string.chat_open_profile)) { onOpenProfile(user) }.padding(12.dp)) {
        Avatar(user.profileImageUrl, 56.dp)
        Column(Modifier.weight(1f)) {
            Text(if (isMe) stringResource(R.string.map_me) else user.name, style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            val details = when {
                isMe -> stringResource(if (user.showsLocation) R.string.map_visible else R.string.map_hidden)
                me != null -> stringResource(R.string.cards_distance,
                        CalculateDistance.distance(me.latitude, me.longitude, user.latitude, user.longitude).roundToInt())
                else -> null
            }
            if (details != null) Text(details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!isMe) IconButton(onClick = { onOpenChat(user) }) {
            Icon(painterResource(R.drawable.ic_chat_black_24dp), stringResource(R.string.map_write), tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Preview
@Composable
private fun MapPreview() = PinderTheme {
    val me = MapUser("me", "Ania", "default", 52.2, 21.0, true)
    Person(MapUser("1", "Adam", "default", 52.25, 21.0, true), me, {}, {})
}
