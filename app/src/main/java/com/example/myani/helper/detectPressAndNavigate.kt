package com.example.myani.helper

import android.annotation.SuppressLint
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

@SuppressLint("ModifierFactoryUnreferencedReceiver")
@Composable
fun Modifier.detectPressAndNavigate(
    onPress: () -> Unit,
    onRelease: () -> Unit,
    onTap: () -> Unit
): Modifier {
    return pointerInput(Unit) {
        detectTapGestures(
            onPress = {
                onPress()
                tryAwaitRelease()
                onRelease()
            },
            onTap = { onTap() }
        )
    }
}