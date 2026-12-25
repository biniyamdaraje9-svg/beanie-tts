package com.zema.reader.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.zema.reader.ZemaApplication
import com.zema.reader.speech.SpeechEngine
import com.zema.reader.screenoff.ScreenStateReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * ZemaAccessibilityService — the core of Zema Reader.
 *
 * This AccessibilityService receives all accessibility events from the system,
 * tracks focus, handles touch exploration, manages speech output, and implements
 * the screen-off behavior required for a professional screen reader.
 */
class ZemaAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var speechEngine: SpeechEngine
    private lateinit var screenStateReceiver: ScreenStateReceiver

    private var currentFocusNode: AccessibilityNodeInfo? = null
    private var isScreenOn = true
    private var isReadingContinuously = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        speechEngine = SpeechEngine(this)
        speechEngine.init()

        configureServiceInfo()

        screenStateReceiver = ScreenStateReceiver(this) { screenOn ->
            handleScreenStateChange(screenOn)
        }
        screenStateReceiver.register()

        // Announce that Zema is ready
        speak("Zema Reader ready", interrupt = true)
    }

    private fun configureServiceInfo() {
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPES_ALL_MASK
            feedbackType = AccessibilityServiceInfo.FEEDBACK_SPOKEN or
                    AccessibilityServiceInfo.FEEDBACK_AUDIBLE or
                    AccessibilityServiceInfo.FEEDBACK_HAPTIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                    AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE or
                    AccessibilityServiceInfo.FLAG_REQUEST_ENHANCED_WEB_ACCESSIBILITY or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 100
        }
        serviceInfo = info
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isScreenOn) return
        if (event == null) return

        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_FOCUSED -> handleFocusEvent(event)
            AccessibilityEvent.TYPE_VIEW_CLICKED -> handleClickEvent(event)
            AccessibilityEvent.TYPE_VIEW_SELECTED -> handleSelectionEvent(event)
            AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> handleTextChanged(event)
            AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED -> handleNotification(event)
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> handleWindowChanged(event)
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> handleContentChanged(event)
            AccessibilityEvent.TYPE_VIEW_HOVER_ENTER -> handleHoverEnter(event)
            AccessibilityEvent.TYPE_VIEW_HOVER_EXIT -> handleHoverExit(event)
        }
    }

    private fun handleFocusEvent(event: AccessibilityEvent) {
        val node = event.source ?: return
        currentFocusNode = node
        val description = getNodeDescription(node)
        if (description.isNotEmpty()) {
            speak(description, interrupt = true)
        }
    }

    private fun handleClickEvent(event: AccessibilityEvent) {
        val node = event.source ?: return
        val description = getNodeDescription(node)
        if (description.isNotEmpty()) {
            speak(description, interrupt = true)
        }
    }

    private fun handleSelectionEvent(event: AccessibilityEvent) {
        val node = event.source ?: return
        val text = event.text?.joinToString(" ") ?: ""
        if (text.isNotEmpty()) {
            speak(text, interrupt = true)
        }
    }

    private fun handleTextChanged(event: AccessibilityEvent) {
        val node = event.source ?: return
        val text = event.text?.joinToString(" ") ?: ""
        if (text.isNotEmpty()) {
            speak(text, interrupt = false)
        }
    }

    private fun handleNotification(event: AccessibilityEvent) {
        val text = event.text?.joinToString(" ") ?: ""
        if (text.isNotEmpty()) {
            speak("Notification: $text", interrupt = false)
        }
    }

    private fun handleWindowChanged(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: ""
        val className = event.className?.toString() ?: ""
        // Announce window change
        val title = event.text?.joinToString(" ") ?: ""
        if (title.isNotEmpty()) {
            speak(title, interrupt = true)
        }
    }

    private fun handleContentChanged(event: AccessibilityEvent) {
        // Only announce significant content changes
        // Avoid duplicate announcements
    }

    private fun handleHoverEnter(event: AccessibilityEvent) {
        val node = event.source ?: return
        val description = getNodeDescription(node)
        if (description.isNotEmpty()) {
            speak(description, interrupt = true)
        }
    }

    private fun handleHoverExit(event: AccessibilityEvent) {
        // No action needed on hover exit
    }

    private fun getNodeDescription(node: AccessibilityNodeInfo): String {
        val parts = mutableListOf<String>()

        // Content description takes priority
        node.contentDescription?.let { if (it.isNotEmpty()) parts.add(it.toString()) }

        // Then text
        node.text?.let { if (it.isNotEmpty() && parts.isEmpty()) parts.add(it.toString()) }

        // Role description
        node.roleDescription?.let { if (it.isNotEmpty()) parts.add(it.toString()) }

        // State description
        node.stateDescription?.let { if (it.isNotEmpty()) parts.add(it.toString()) }

        // Add role hint if no description found
        if (parts.isEmpty()) {
            when {
                node.isClickable -> parts.add("Button")
                node.isEditable -> parts.add("Text field")
                node.isCheckable -> parts.add(if (node.isChecked) "Checked" else "Unchecked")
                node.isScrollable -> parts.add("Scrollable")
                else -> parts.add("Element")
            }
        }

        // Add state info
        if (node.isCheckable) {
            if (node.isChecked) parts.add("checked") else parts.add("unchecked")
        }
        if (node.isSelected) parts.add("selected")
        if (!node.isEnabled) parts.add("disabled")

        return parts.joinToString(", ")
    }

    // --- Speech control ---

    fun speak(text: String, interrupt: Boolean = false) {
        if (!isScreenOn) return
        if (text.isBlank()) return
        speechEngine.speak(text, interrupt)
    }

    fun stopSpeech() {
        speechEngine.stop()
        isReadingContinuously = false
    }

    fun pauseSpeech() {
        speechEngine.pause()
    }

    fun resumeSpeech() {
        speechEngine.resume()
    }

    // --- Screen state handling (CRITICAL) ---

    private fun handleScreenStateChange(screenOn: Boolean) {
        isScreenOn = screenOn
        if (!screenOn) {
            // CRITICAL: Immediately stop all speech when screen turns off
            speechEngine.stop()
            isReadingContinuously = false
            // Cancel queued announcements
            speechEngine.clearQueue()
        } else {
            // Screen is on again (unlocked)
            speak("Screen active", interrupt = true)
        }
    }

    // --- Touch exploration ---

    fun performTouchExploration(x: Float, y: Float) {
        if (!isScreenOn) return
        val root = rootInActiveWindow ?: return
        val node = findNodeAtPoint(root, x, y)
        if (node != null) {
            currentFocusNode = node
            speak(getNodeDescription(node), interrupt = true)
        }
    }

    private fun findNodeAtPoint(root: AccessibilityNodeInfo, x: Float, y: Float): AccessibilityNodeInfo? {
        // Search for the smallest node containing the point
        val nodes = mutableListOf<AccessibilityNodeInfo>()
        collectNodesAtPoint(root, x, y, nodes)
        // Return the smallest (most specific) node
        return nodes.minByOrNull { node ->
            val rect = android.graphics.Rect()
            node.getBoundsInScreen(rect)
            rect.width() * rect.height()
        }
    }

    private fun collectNodesAtPoint(node: AccessibilityNodeInfo, x: Float, y: Float, result: MutableList<AccessibilityNodeInfo>) {
        val rect = android.graphics.Rect()
        node.getBoundsInScreen(rect)
        if (rect.contains(x.toInt(), y.toInt())) {
            result.add(node)
            for (i in 0 until node.childCount) {
                val child = node.getChild(i)
                if (child != null) {
                    collectNodesAtPoint(child, x, y, result)
                }
            }
        }
    }

    // --- Navigation ---

    fun navigateNext() {
        val current = currentFocusNode ?: return
        val next = findNextNode(current)
        if (next != null) {
            currentFocusNode = next
            next.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)
            speak(getNodeDescription(next), interrupt = true)
        }
    }

    fun navigatePrevious() {
        val current = currentFocusNode ?: return
        val prev = findPreviousNode(current)
        if (prev != null) {
            currentFocusNode = prev
            prev.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)
            speak(getNodeDescription(prev), interrupt = true)
        }
    }

    private fun findNextNode(current: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        // Simple traversal: find next sibling or parent's next sibling
        val parent = current.parent ?: return null
        val index = (0 until parent.childCount).firstOrNull { parent.getChild(it) == current } ?: -1
        if (index < 0) return null

        // Try next sibling
        if (index + 1 < parent.childCount) {
            return parent.getChild(index + 1)
        }

        // Try parent's next sibling
        return findNextNode(parent)
    }

    private fun findPreviousNode(current: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val parent = current.parent ?: return null
        val index = (0 until parent.childCount).firstOrNull { parent.getChild(it) == current } ?: -1
        if (index < 0) return null

        if (index > 0) {
            // Get last child of previous sibling
            val prevSibling = parent.getChild(index - 1)
            if (prevSibling != null && prevSibling.childCount > 0) {
                return prevSibling.getChild(prevSibling.childCount - 1)
            }
            return prevSibling
        }

        return findPreviousNode(parent)
    }

    fun activateCurrentFocus() {
        currentFocusNode?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    fun startContinuousReading() {
        isReadingContinuously = true
        // Start reading from current focus
        readNodeTree(rootInActiveWindow)
    }

    private fun readNodeTree(node: AccessibilityNodeInfo?) {
        if (node == null || !isReadingContinuously || !isScreenOn) return
        val desc = getNodeDescription(node)
        if (desc.isNotEmpty()) {
            speak(desc, interrupt = false)
        }
        for (i in 0 until node.childCount) {
            if (!isReadingContinuously) break
            readNodeTree(node.getChild(i))
        }
    }

    fun stopContinuousReading() {
        isReadingContinuously = false
        stopSpeech()
    }

    override fun onInterrupt() {
        stopSpeech()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        screenStateReceiver.unregister()
        speechEngine.shutdown()
    }

    companion object {
        @Volatile
        var instance: ZemaAccessibilityService? = null
            private set
    }
}
