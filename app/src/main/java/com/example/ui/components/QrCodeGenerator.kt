package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonCyan

@Composable
fun UpiQrCodeCard(
  payload: String,
  modifier: Modifier = Modifier,
  size: Dp = 216.dp,
) {
  val matrix = remember(payload) { QrMatrixEncoder.encode(payload) }

  Box(
    modifier =
      modifier
        .background(Color.White, RoundedCornerShape(20.dp))
        .border(2.dp, NeonCyan.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
        .padding(14.dp)
  ) {
    Canvas(modifier = Modifier.size(size)) {
      val count = matrix.size
      if (count <= 0) return@Canvas
      val cellSize = this.size.width / count.toFloat()
      for (y in 0 until count) {
        for (x in 0 until count) {
          if (matrix[y][x]) {
            drawRect(
              color = Color(0xFF080B12),
              topLeft = Offset(x * cellSize, y * cellSize),
              size = Size(cellSize + 0.4f, cellSize + 0.4f),
            )
          }
        }
      }
    }
  }
}

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code encoder (Byte mode, ECC Level M, Versions 1..8)
 * producing standard scannable QR matrices for UPI payment URIs without external dependencies.
 */
object QrMatrixEncoder {
  // Version 1..8 total codewords, ECC codewords per block (Level M), and block count
  private data class VersionSpec(
    val version: Int,
    val dataCodewords: Int,
    val eccPerBlock: Int,
    val numBlocks: Int,
    val alignmentPositions: IntArray,
  )

  private val SPECS =
    listOf(
      VersionSpec(1, 16, 10, 1, intArrayOf()),
      VersionSpec(2, 28, 16, 1, intArrayOf(6, 18)),
      VersionSpec(3, 44, 26, 1, intArrayOf(6, 22)),
      VersionSpec(4, 64, 18, 2, intArrayOf(6, 26)),
      VersionSpec(5, 86, 24, 2, intArrayOf(6, 30)),
      VersionSpec(6, 108, 16, 4, intArrayOf(6, 34)),
      VersionSpec(7, 124, 18, 4, intArrayOf(6, 22, 38)),
      VersionSpec(8, 154, 22, 4, intArrayOf(6, 24, 42)),
    )

  private val GF_EXP = IntArray(512)
  private val GF_LOG = IntArray(256)

  init {
    var x = 1
    for (i in 0 until 255) {
      GF_EXP[i] = x
      GF_LOG[x] = i
      x = x shl 1
      if (x and 0x100 != 0) x = x xor 0x11D
    }
    for (i in 255 until 512) {
      GF_EXP[i] = GF_EXP[i - 255]
    }
  }

  private fun gfMul(a: Int, b: Int): Int =
    if (a == 0 || b == 0) 0 else GF_EXP[GF_LOG[a] + GF_LOG[b]]

  private fun rsGenerator(degree: Int): IntArray {
    var poly = intArrayOf(1)
    for (i in 0 until degree) {
      val factor = intArrayOf(1, GF_EXP[i])
      val next = IntArray(poly.size + 1)
      for (j in poly.indices) {
        for (k in factor.indices) {
          next[j + k] = next[j + k] xor gfMul(poly[j], factor[k])
        }
      }
      poly = next
    }
    return poly
  }

  private fun rsRemainder(data: IntArray, eccLen: Int): IntArray {
    val gen = rsGenerator(eccLen)
    val result = IntArray(eccLen)
    for (b in data) {
      val factor = b xor result[0]
      System.arraycopy(result, 1, result, 0, eccLen - 1)
      result[eccLen - 1] = 0
      if (factor != 0) {
        for (i in 0 until eccLen) {
          result[i] = result[i] xor gfMul(gen[i + 1], factor)
        }
      }
    }
    return result
  }

  fun encode(text: String): Array<BooleanArray> {
    val bytes = text.toByteArray(Charsets.UTF_8)
    val spec =
      SPECS.firstOrNull { bytes.size + 2 <= it.dataCodewords } ?: SPECS.last()
    val payloadBytes =
      if (bytes.size + 2 > spec.dataCodewords) bytes.copyOf(spec.dataCodewords - 2) else bytes

    val bits = ArrayList<Int>(spec.dataCodewords * 8)
    fun appendBits(value: Int, count: Int) {
      for (i in count - 1 downTo 0) bits.add((value ushr i) and 1)
    }

    // Mode: Byte (0100) + 8-bit length (for Versions 1..9)
    appendBits(0b0100, 4)
    appendBits(payloadBytes.size, 8)
    for (b in payloadBytes) appendBits(b.toInt() and 0xFF, 8)

    val capBits = spec.dataCodewords * 8
    val termLen = minOf(4, capBits - bits.size)
    appendBits(0, termLen)
    while (bits.size % 8 != 0) bits.add(0)
    var padToggle = true
    while (bits.size < capBits) {
      appendBits(if (padToggle) 0xEC else 0x11, 8)
      padToggle = !padToggle
    }

    val dataBytes = IntArray(spec.dataCodewords) { idx ->
      var v = 0
      for (b in 0 until 8) v = (v shl 1) or bits[idx * 8 + b]
      v
    }

    val blocks = Array(spec.numBlocks) { i ->
      val shortLen = spec.dataCodewords / spec.numBlocks
      val longCount = spec.numBlocks - (spec.dataCodewords % spec.numBlocks)
      val start =
        if (i < longCount) i * shortLen else longCount * shortLen + (i - longCount) * (shortLen + 1)
      val len = if (i < longCount) shortLen else shortLen + 1
      dataBytes.copyOfRange(start, start + len)
    }
    val eccBlocks = Array(spec.numBlocks) { i -> rsRemainder(blocks[i], spec.eccPerBlock) }

    val interleaved = ArrayList<Int>(spec.dataCodewords + spec.numBlocks * spec.eccPerBlock)
    val maxBlockLen = blocks.maxOf { it.size }
    for (i in 0 until maxBlockLen) {
      for (b in blocks.indices) if (i < blocks[b].size) interleaved.add(blocks[b][i])
    }
    for (i in 0 until spec.eccPerBlock) {
      for (b in eccBlocks.indices) interleaved.add(eccBlocks[b][i])
    }

    val size = spec.version * 4 + 17
    val modules = Array(size) { BooleanArray(size) }
    val isFunc = Array(size) { BooleanArray(size) }

    fun setFunc(x: Int, y: Int, black: Boolean) {
      if (x in 0 until size && y in 0 until size) {
        modules[y][x] = black
        isFunc[y][x] = true
      }
    }

    fun drawFinder(cx: Int, cy: Int) {
      for (dy in -4..4) {
        for (dx in -4..4) {
          val dist = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
          val x = cx + dx
          val y = cy + dy
          if (x in 0 until size && y in 0 until size) {
            setFunc(x, y, dist != 2 && dist != 4)
          }
        }
      }
    }

    drawFinder(3, 3)
    drawFinder(size - 4, 3)
    drawFinder(3, size - 4)

    for (i in 8 until size - 8) {
      setFunc(i, 6, i % 2 == 0)
      setFunc(6, i, i % 2 == 0)
    }
    setFunc(8, size - 8, true)

    val align = spec.alignmentPositions
    for (ay in align) {
      for (ax in align) {
        val overlapsFinder =
          (ax <= 8 && ay <= 8) || (ax >= size - 9 && ay <= 8) || (ax <= 8 && ay >= size - 9)
        if (!overlapsFinder) {
          for (dy in -2..2) {
            for (dx in -2..2) {
              val dist = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
              setFunc(ax + dx, ay + dy, dist != 1)
            }
          }
        }
      }
    }

    // Reserve format & version info areas
    for (i in 0..8) {
      if (i != 6) {
        isFunc[8][i] = true
        isFunc[i][8] = true
      }
    }
    for (i in 0 until 8) {
      isFunc[8][size - 1 - i] = true
      isFunc[size - 1 - i][8] = true
    }
    if (spec.version >= 7) {
      var vBits = spec.version
      var rem = spec.version
      repeat(12) { rem = (rem shl 1) xor ((rem ushr 11) * 0x1F25) }
      vBits = (vBits shl 12) or rem
      for (i in 0 until 18) {
        val bit = ((vBits ushr i) and 1) == 1
        val a = size - 11 + i % 3
        val b = i / 3
        setFunc(a, b, bit)
        setFunc(b, a, bit)
      }
    }

    // Place data bits in zig-zag
    val allBits = BooleanArray(interleaved.size * 8)
    for (i in interleaved.indices) {
      for (b in 0 until 8) allBits[i * 8 + b] = ((interleaved[i] ushr (7 - b)) and 1) == 1
    }
    var bitIdx = 0
    var right = size - 1
    var upward = true
    while (right >= 1) {
      if (right == 6) right--
      for (vert in 0 until size) {
        val y = if (upward) size - 1 - vert else vert
        for (j in 0..1) {
          val x = right - j
          if (!isFunc[y][x] && bitIdx < allBits.size) {
            modules[y][x] = allBits[bitIdx++]
          }
        }
      }
      upward = !upward
      right -= 2
    }

    // Apply mask pattern 0 ((x + y) % 2 == 0) or best of 0..7
    var bestMask = 0
    var bestPenalty = Int.MAX_VALUE
    for (mask in 0..7) {
      val test = Array(size) { y -> BooleanArray(size) { x -> modules[y][x] } }
      for (y in 0 until size) {
        for (x in 0 until size) {
          if (!isFunc[y][x] && shouldInvert(mask, x, y)) {
            test[y][x] = !test[y][x]
          }
        }
      }
      applyFormatBits(test, mask)
      val penalty = computePenalty(test)
      if (penalty < bestPenalty) {
        bestPenalty = penalty
        bestMask = mask
      }
    }

    for (y in 0 until size) {
      for (x in 0 until size) {
        if (!isFunc[y][x] && shouldInvert(bestMask, x, y)) {
          modules[y][x] = !modules[y][x]
        }
      }
    }
    applyFormatBits(modules, bestMask)
    return modules
  }

  private fun shouldInvert(mask: Int, x: Int, y: Int): Boolean =
    when (mask) {
      0 -> (x + y) % 2 == 0
      1 -> y % 2 == 0
      2 -> x % 3 == 0
      3 -> (x + y) % 3 == 0
      4 -> (y / 2 + x / 3) % 2 == 0
      5 -> (x * y) % 2 + (x * y) % 3 == 0
      6 -> ((x * y) % 2 + (x * y) % 3) % 2 == 0
      else -> ((x + y) % 2 + (x * y) % 3) % 2 == 0
    }

  private fun applyFormatBits(grid: Array<BooleanArray>, mask: Int) {
    // ECC Level M = 00
    val data = (0b00 shl 3) or mask
    var rem = data
    repeat(10) { rem = (rem shl 1) xor ((rem ushr 9) * 0x537) }
    val bits = ((data shl 10) or rem) xor 0x5412
    val size = grid.size
    for (i in 0..5) grid[8][i] = ((bits ushr i) and 1) == 1
    grid[8][7] = ((bits ushr 6) and 1) == 1
    grid[8][8] = ((bits ushr 7) and 1) == 1
    grid[7][8] = ((bits ushr 8) and 1) == 1
    for (i in 9 until 15) grid[14 - i][8] = ((bits ushr i) and 1) == 1

    for (i in 0 until 8) grid[size - 1 - i][8] = ((bits ushr i) and 1) == 1
    for (i in 8 until 15) grid[8][size - 15 + i] = ((bits ushr i) and 1) == 1
  }

  private fun computePenalty(grid: Array<BooleanArray>): Int {
    val n = grid.size
    var penalty = 0
    for (y in 0 until n) {
      var run = 1
      for (x in 1 until n) {
        if (grid[y][x] == grid[y][x - 1]) run++ else {
          if (run >= 5) penalty += run - 2
          run = 1
        }
      }
      if (run >= 5) penalty += run - 2
    }
    for (x in 0 until n) {
      var run = 1
      for (y in 1 until n) {
        if (grid[y][x] == grid[y - 1][x]) run++ else {
          if (run >= 5) penalty += run - 2
          run = 1
        }
      }
      if (run >= 5) penalty += run - 2
    }
    return penalty
  }
}
