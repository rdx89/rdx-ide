package com.rdxide

import androidx.compose.runtime.Composable
import com.rdxide.ui.chat.ChatScreen
import com.rdxide.ui.chat.ChatViewModel

@Composable
fun MainNavigation(viewModel: ChatViewModel? = null) {
    if (viewModel != null) {
        ChatScreen(viewModel = viewModel)
    } else {
        ChatScreen()
    }
}
