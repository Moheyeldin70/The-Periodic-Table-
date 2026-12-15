package com.periodictable.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

fun buildSymbolHighlightText(
    name: String,
    symbol: String,
    highlightColor: Color,
    highlightBackground: Color,
    dimColor: Color,
): AnnotatedString {
    if (name.isEmpty() || symbol.isEmpty()) {
        return AnnotatedString(name)
    }

    val lowerName = name.lowercase()
    val lowerSym = symbol.lowercase()
    val matchedIndices = HashSet<Int>()

    val contiguousIdx = lowerName.indexOf(lowerSym)
    if (contiguousIdx != -1) {
        for (i in lowerSym.indices) {
            matchedIndices.add(contiguousIdx + i)
        }
    } else {
        val temp = ArrayList<Int>(lowerSym.length)
        var searchFrom = 0
        for (ch in lowerSym) {
            val found = lowerName.indexOf(ch, searchFrom)
            if (found == -1) break
            temp.add(found)
            searchFrom = found + 1
        }
        if (temp.size == lowerSym.length) {
            matchedIndices.addAll(temp)
        }
    }

    if (matchedIndices.isEmpty()) {
        return AnnotatedString(name)
    }

    return buildAnnotatedString {
        for (i in name.indices) {
            val ch = name[i]
            if (matchedIndices.contains(i)) {
                pushStyle(
                    SpanStyle(
                        color = highlightColor,
                        background = highlightBackground,
                        fontWeight = FontWeight.ExtraBold,
                        textDecoration = TextDecoration.Underline,
                    )
                )
                append(ch)
                pop()
            } else {
                pushStyle(SpanStyle(color = dimColor))
                append(ch)
                pop()
            }
        }
    }
}

fun hasSymbolMatch(name: String, symbol: String): Boolean {
    if (name.isEmpty() || symbol.isEmpty()) return false
    val lowerName = name.lowercase()
    val lowerSym = symbol.lowercase()
    if (lowerName.contains(lowerSym)) return true
    var searchFrom = 0
    for (ch in lowerSym) {
        val found = lowerName.indexOf(ch, searchFrom)
        if (found == -1) return false
        searchFrom = found + 1
    }
    return true
}
