package com.pocketai.app.presentation.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketai.app.ui.theme.PocketAccent
import com.pocketai.app.ui.theme.PocketSurface
import com.pocketai.app.ui.theme.PocketTextPrimary

@Composable
fun AssistantMessageBubble(
    message: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "✦ PocketAI",
            color = PocketAccent,
            fontSize = 13.sp
        )

        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .background(
                    color = PocketSurface,
                    shape = RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )
                .padding(16.dp)
        ) {
            Text(
                text = message,
                color = PocketTextPrimary,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )
        }
    }
}