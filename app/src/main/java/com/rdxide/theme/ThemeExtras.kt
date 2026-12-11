package com.rdxide.theme

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun chatPartBackground(): Color = MaterialTheme.colorScheme.background

fun hasThemeWallpaper(): Boolean = false

fun Modifier.themeWallpaper(): Modifier = this

@Suppress("UNUSED_PARAMETER")
fun Modifier.pageWallpaper(dense: Boolean = false): Modifier = this

fun Modifier.terminalWallpaper(base: Color): Modifier = background(base)
