package com.chooloo.www.chooloolib.ui.preferences

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import com.chooloo.www.chooloolib.ui.components.list.ListItem
import com.chooloo.www.chooloolib.ui.theme.LocalM3DesignSystem
import com.m3.designsystem.components.M3SettingItem
import com.m3.designsystem.components.M3SwitchSettingItem

@Composable
fun ActionPreferenceListItem(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
) {
    if (LocalM3DesignSystem.current) {
        M3SettingItem(
            title = title,
            description = subtitle,
            icon = { PreferenceIcon(icon) },
            onClick = onClick,
        )
        return
    }
    ListItem(
        title = title,
        subtitle = subtitle,
        onClick = onClick,
        startContainer = { PreferenceIcon(icon) },
    )
}

@Composable
fun SwitchPreferenceListItem(
    icon: ImageVector,
    title: String,
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
    description: String? = null,
) {
    if (LocalM3DesignSystem.current) {
        M3SwitchSettingItem(
            title = title,
            checked = value,
            onCheckedChange = onValueChange,
            description = description,
        )
        return
    }
    ListItem(
        title = title,
        subtitle = description,
        modifier = Modifier.toggleable(
            value = value,
            role = Role.Switch,
            onValueChange = onValueChange,
        ),
        startContainer = { PreferenceIcon(icon) },
        endContainer = { Switch(checked = value, onCheckedChange = null) },
    )
}

@Composable
fun PreferenceIcon(icon: ImageVector) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
