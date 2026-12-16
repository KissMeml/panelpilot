package com.panelpilot.android.ui.screens

/** Guards async screen loads so a stale response never overwrites newer screen state. */
internal class LoadGate {
    private var current = 0

    fun next(): Int = ++current

    fun isCurrent(token: Int): Boolean = token == current
}
