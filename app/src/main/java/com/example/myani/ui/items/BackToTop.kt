package com.example.myani.ui.items

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** A button that appears once the first [after] items of a long list have scrolled away. */
@Composable
internal fun BoxScope.BackToTop(list: LazyListState, after: Int = 5, bottom: Dp = 0.dp) {
    val scope = rememberCoroutineScope()
    val visible by remember(list, after) { derivedStateOf { list.firstVisibleItemIndex >= after } }
    AnimatedVisibility(
        visible, Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = bottom + 16.dp),
        enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()
    ) {
        SmallFloatingActionButton(
            onClick = {
                scope.launch {
                    // From far down, skip most of the way so it doesn't take long.
                    if (list.firstVisibleItemIndex > NEAR_TOP) list.scrollToItem(NEAR_TOP)
                    list.animateScrollToItem(0)
                }
            },
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) { Icon(Icons.Filled.KeyboardArrowUp, "Back to top") }
    }
}

private const val NEAR_TOP = 10
