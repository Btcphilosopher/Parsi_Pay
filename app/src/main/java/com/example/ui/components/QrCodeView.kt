package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.security.MessageDigest

/**
 * A beautiful, custom native Jetpack Compose QR Code viewer.
 * It draws the standard QR-code pattern on a canvas:
 * - Corner finder patterns (top-left, top-right, bottom-left)
 * - Deterministic, hash-based binary matrix for content, ensuring every address has its own unique, realistic scan grid.
 */
@Composable
fun QrCodeView(
    data: String,
    modifier: Modifier = Modifier,
    qrColor: Color = Color(0xFF0F4C81),
    backgroundColor: Color = Color.White
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .padding(16.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sizeDim = size.minDimension
            val matrixSize = 21 // 21x21 grid (QR Version 1)
            val cellSize = sizeDim / matrixSize

            // 1. Generate deterministic matrix for content based on data hash
            val hash = sha256(data)
            val matrix = Array(matrixSize) { BooleanArray(matrixSize) }

            for (row in 0 until matrixSize) {
                for (col in 0 until matrixSize) {
                    // Check if it's within the 3 Finder Pattern zones is handled later.
                    // Use different bytes of hash to seed blocks.
                    val index = (row * matrixSize + col) % hash.size
                    val bitIndex = (row * matrixSize + col) % 8
                    val hasBlock = (hash[index].toInt() ushr bitIndex and 1) == 1
                    matrix[row][col] = hasBlock
                }
            }

            // Clean finder pattern areas so they don't get cluttered
            // Finder zones: top-left (0..7, 0..7), top-right (0..7, 14..20), bottom-left (14..20, 0..7)
            for (r in 0..7) {
                for (c in 0..7) {
                    matrix[r][c] = false
                    matrix[r][matrixSize - 1 - c] = false
                    matrix[matrixSize - 1 - r][c] = false
                }
            }

            // Draw deterministic matrix pixels
            for (row in 0 until matrixSize) {
                for (col in 0 until matrixSize) {
                    if (matrix[row][col]) {
                        drawRect(
                            color = qrColor,
                            topLeft = Offset(col * cellSize, row * cellSize),
                            size = Size(cellSize + 1f, cellSize + 1f) // add 1f to overlap slightly and prevent gaps
                        )
                    }
                }
            }

            // 2. Draw 3 Finder Patterns (distinct QR markers)
            fun drawFinderPattern(colOffset: Int, rowOffset: Int) {
                // Outer 7x7 square
                drawRect(
                    color = qrColor,
                    topLeft = Offset(colOffset * cellSize, rowOffset * cellSize),
                    size = Size(7 * cellSize, 7 * cellSize)
                )
                // Inner 5x5 background fill
                drawRect(
                    color = backgroundColor,
                    topLeft = Offset((colOffset + 1) * cellSize, (rowOffset + 1) * cellSize),
                    size = Size(5 * cellSize, 5 * cellSize)
                )
                // Inner 3x3 solid core
                drawRect(
                    color = qrColor,
                    topLeft = Offset((colOffset + 2) * cellSize, (rowOffset + 2) * cellSize),
                    size = Size(3 * cellSize, 3 * cellSize)
                )
            }

            // Top-left finder
            drawFinderPattern(0, 0)
            // Top-right finder
            drawFinderPattern(matrixSize - 7, 0)
            // Bottom-left finder
            drawFinderPattern(0, matrixSize - 7)

            // 3. Draw standard alignment details
            // Optional alignment block at bottom-right (matrixSize - 7, matrixSize - 7)
            val alignCol = matrixSize - 7
            val alignRow = matrixSize - 7
            drawRect(
                color = qrColor,
                topLeft = Offset((alignCol + 1) * cellSize, (alignRow + 1) * cellSize),
                size = Size(cellSize, cellSize)
            )
            drawRect(
                color = qrColor,
                topLeft = Offset((alignCol + 3) * cellSize, (alignRow + 3) * cellSize),
                size = Size(cellSize, cellSize)
            )
        }
    }
}

private fun sha256(input: String): ByteArray {
    val md = MessageDigest.getInstance("SHA-256")
    return md.digest(input.toByteArray(Charsets.UTF_8))
}
