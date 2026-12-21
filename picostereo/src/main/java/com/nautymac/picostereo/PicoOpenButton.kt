package com.nautymac.picostereo

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

/**
 * Native PICO OS 6 spatial button for opening the 3D stereo screen from the session window.
 * Kept in `:picostereo` so it uses `com.pico.spatial.ui.design` directly without leaking
 * Spatial SDK design dependencies into the `standard` flavour.
 */
@Composable
fun PicoOpenButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    PicoTheme {
        Button(
            onClick = onClick,
            size = ButtonDefaults.Regular,
            modifier = modifier,
            colors = ButtonDefaults.buttonColors(
                containerColor = PicoTheme.colorScheme.interaction,
                contentColor = PicoTheme.colorScheme.labelPrimaryLight,
            ),
            leadingIcon = {
                Icon(
                    painter = painterResource(PicoIcons.STEREO),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
        ) {
            Text(label)
        }
    }
}
