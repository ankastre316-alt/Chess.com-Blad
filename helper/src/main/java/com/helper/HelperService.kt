package com.helper

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class HelperService : AccessibilityService() {
    companion object { var instance: HelperService? = null }

    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun dumpScreen(): String {
        val root = rootInActiveWindow ?: return "no root"
        val sb = StringBuilder()
        walk(root, sb, 0)
        return sb.toString().take(3500)
    }

    private fun walk(n: AccessibilityNodeInfo?, sb: StringBuilder, d: Int) {
        if (n == null || d > 12) return
        val t = n.text?.toString() ?: n.contentDescription?.toString()
        if (!t.isNullOrBlank()) sb.append("  ".repeat(d)).append(t).append("\n")
        for (i in 0 until n.childCount) walk(n.getChild(i), sb, d + 1)
    }

    fun clickText(text: String): String {
        val root = rootInActiveWindow ?: return "no root"
        val found = findText(root, text) ?: return "not found"
        found.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        return "clicked: $text"
    }

    private fun findText(n: AccessibilityNodeInfo, text: String): AccessibilityNodeInfo? {
        if (n.text?.toString()?.contains(text, true) == true) return n
        for (i in 0 until n.childCount) {
            val r = findText(n.getChild(i), text); if (r != null) return r
        }
        return null
    }

    fun tap(x: Float, y: Float): String {
        val path = Path().apply { moveTo(x, y) }
        val g = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 80)).build()
        return dispatchGesture(g, null, null).toString()
    }
}
