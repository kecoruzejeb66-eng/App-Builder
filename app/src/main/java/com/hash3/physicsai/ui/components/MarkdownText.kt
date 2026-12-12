package com.hash3.physicsai.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hash3.physicsai.ui.theme.TextCharcoal

@Composable
fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val parts = parseMarkdown(text)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        parts.forEach { part ->
            when (part) {
                is MarkdownPart.Text -> {
                    Text(
                        text = part.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextCharcoal
                    )
                }
                is MarkdownPart.CodeBlock -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = part.language.ifBlank { "code" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Code", part.code)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Code copied to clipboard", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy Code",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = part.code,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = Color(0xFFF1F5F9)
                            )
                        }
                    }
                }
            }
        }
    }
}

sealed class MarkdownPart {
    data class Text(val content: String) : MarkdownPart()
    data class CodeBlock(val language: String, val code: String) : MarkdownPart()
}

fun parseMarkdown(input: String): List<MarkdownPart> {
    val result = mutableListOf<MarkdownPart>()
    val codeBlockRegex = """```([a-zA-Z]*)\n([\s\S]*?)```""".toRegex()
    var lastIndex = 0

    codeBlockRegex.findAll(input).forEach { match ->
        val startIndex = match.range.first
        if (startIndex > lastIndex) {
            val textChunk = input.substring(lastIndex, startIndex).trim()
            if (textChunk.isNotBlank()) {
                result.add(MarkdownPart.Text(textChunk))
            }
        }
        val lang = match.groupValues[1]
        val code = match.groupValues[2].trim()
        result.add(MarkdownPart.CodeBlock(lang, code))
        lastIndex = match.range.last + 1
    }

    if (lastIndex < input.length) {
        val remaining = input.substring(lastIndex).trim()
        if (remaining.isNotBlank()) {
            result.add(MarkdownPart.Text(remaining))
        }
    }

    if (result.isEmpty() && input.isNotBlank()) {
        result.add(MarkdownPart.Text(input))
    }

    return result
}
