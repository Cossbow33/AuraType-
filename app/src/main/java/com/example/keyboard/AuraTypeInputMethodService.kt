package com.example.keyboard

import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.data.AuraTypePreferencesRepository
import com.example.data.AuraTypeSettings
import com.example.ui.theme.AuraTypeTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class KeyboardLayer { ALPHA, SYMBOLS, SYMBOLS_EXT, EMOJI }
private enum class ShiftState { OFF, SHIFTED, CAPS_LOCK }

private val BASIC_WORDS = listOf(
    "the", "thank", "thanks", "that", "their", "there", "these", "think", "this", "time",
    "today", "tomorrow", "together", "hello", "help", "happy", "have", "here", "great",
    "good", "going", "please", "project", "professional", "perfect", "meeting", "message",
    "morning", "make", "would", "could", "should", "write", "writing", "work", "working",
    "update", "understand", "urgent", "quick", "question", "ready", "reply", "review",
    "regarding", "regards", "really", "appreciate", "available", "attached", "about", "always",
    "best", "better", "because", "before", "busy", "call", "check", "clear", "confirm",
    "email", "evening", "everyone", "excited", "feedback", "follow", "forward", "friend",
    "friendly", "later", "looking", "love", "might", "minutes", "nice", "notes", "number",
    "okay", "open", "option", "send", "share", "shortly", "simple", "soon", "sorry",
    "sounds", "start", "sure", "team", "tell", "very", "welcome", "well", "when", "with",
    "your", "you're", "namaste", "achha", "theek", "karna", "kabhi", "bahut", "jaldi",
)

private val QUICK_EMOJIS = listOf(
    "😊", "😂", "❤️", "👍", "🙏", "🎉", "🔥", "✨",
    "😎", "🤝", "💡", "🚀", "🙌", "😅", "💯", "😍",
    "🤔", "👏", "🌟", "📝", "☕", "🎯", "💬", "✅",
)

class AuraTypeInputMethodService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private lateinit var preferencesRepository: AuraTypePreferencesRepository
    private val isPasswordField = mutableStateOf(false)
    private val currentAction = mutableStateOf(EditorInfo.IME_ACTION_NONE)
    private val currentWordPrefix = mutableStateOf("")
    private val aiNoticeMessage = mutableStateOf<String?>(null)

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        preferencesRepository = AuraTypePreferencesRepository(applicationContext)
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        decorView?.setViewTreeLifecycleOwner(this)
        decorView?.setViewTreeViewModelStoreOwner(this)
        decorView?.setViewTreeSavedStateRegistryOwner(this)

        return ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnLifecycleDestroyed(lifecycle))
            setViewTreeLifecycleOwner(this@AuraTypeInputMethodService)
            setViewTreeViewModelStoreOwner(this@AuraTypeInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@AuraTypeInputMethodService)

            setContent {
                val settings by preferencesRepository.settingsFlow
                    .collectAsState(initial = AuraTypeSettings())
                val passwordMode by isPasswordField
                val action by currentAction
                val prefix by currentWordPrefix
                val aiNotice by aiNoticeMessage

                AuraTypeTheme(
                    themePreference = settings.themePreference,
                    accentPreset = settings.accentPreset,
                    customAccentHex = settings.customAccentHex,
                ) {
                    AuraTypeKeyboardContent(
                        settings = settings,
                        isPasswordField = passwordMode,
                        imeAction = action,
                        wordPrefix = prefix,
                        aiNotice = aiNotice,
                        onDismissAiNotice = { aiNoticeMessage.value = null },
                        onKeyClick = { text ->
                            triggerFeedback(settings)
                            commitCharacter(text)
                        },
                        onBackspace = {
                            triggerFeedback(settings)
                            deleteBackward()
                        },
                        onSpace = {
                            triggerFeedback(settings)
                            commitCharacter(" ")
                        },
                        onEnter = {
                            triggerFeedback(settings)
                            performEnterAction()
                        },
                        onSuggestionPicked = { suggestion ->
                            triggerFeedback(settings)
                            replacePrefixWith(suggestion)
                        },
                        onAiAction = { label ->
                            triggerFeedback(settings)
                            aiNoticeMessage.value = if (passwordMode) {
                                getString(R.string.ime_password_notice)
                            } else {
                                "$label: ${getString(R.string.ime_ai_connect_notice)}"
                            }
                        },
                        onOpenSettings = {
                            triggerFeedback(settings)
                            val launchIntent = Intent(this@AuraTypeInputMethodService, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            }
                            startActivity(launchIntent)
                        },
                    )
                }
            }
        }
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        isPasswordField.value = isSensitiveInput(editorInfo)
        currentAction.value = (editorInfo?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        aiNoticeMessage.value = null
        refreshWordPrefix()
    }

    override fun onWindowShown() {
        super.onWindowShown()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        refreshWordPrefix()
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun isSensitiveInput(editorInfo: EditorInfo?): Boolean {
        val inputType = editorInfo?.inputType ?: return false
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return when (inputClass) {
            InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }

    private fun commitCharacter(text: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(text, 1)
        refreshWordPrefix()
    }

    private fun deleteBackward() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingText(1, 0)
        }
        refreshWordPrefix()
    }

    private fun replacePrefixWith(word: String) {
        val ic = currentInputConnection ?: return
        val prefix = currentWordPrefix.value
        if (prefix.isNotEmpty()) {
            ic.deleteSurroundingText(prefix.length, 0)
        }
        ic.commitText("$word ", 1)
        currentWordPrefix.value = ""
    }

    private fun performEnterAction() {
        val ic = currentInputConnection ?: return
        val action = currentAction.value
        if (action == EditorInfo.IME_ACTION_SEARCH ||
            action == EditorInfo.IME_ACTION_SEND ||
            action == EditorInfo.IME_ACTION_GO ||
            action == EditorInfo.IME_ACTION_DONE
        ) {
            ic.performEditorAction(action)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
        currentWordPrefix.value = ""
    }

    private fun refreshWordPrefix() {
        if (isPasswordField.value) {
            currentWordPrefix.value = ""
            return
        }
        val before = currentInputConnection?.getTextBeforeCursor(24, 0)?.toString().orEmpty()
        val token = before.takeLastWhile { it.isLetter() || it == '\'' }
        currentWordPrefix.value = token
    }

    private fun triggerFeedback(settings: AuraTypeSettings) {
        if (settings.keySoundEnabled) {
            val audio = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audio?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.5f)
        }
        if (settings.hapticFeedbackEnabled) {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(18L)
            }
        }
    }
}

@Composable
private fun AuraTypeKeyboardContent(
    settings: AuraTypeSettings,
    isPasswordField: Boolean,
    imeAction: Int,
    wordPrefix: String,
    aiNotice: String?,
    onDismissAiNotice: () -> Unit,
    onKeyClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onSuggestionPicked: (String) -> Unit,
    onAiAction: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    var layer by remember { mutableStateOf(KeyboardLayer.ALPHA) }
    var shiftState by remember { mutableStateOf(ShiftState.SHIFTED) }
    val keyHeight: Dp = (46f * settings.keyboardHeightScale).dp
    val suggestions = remember(wordPrefix, isPasswordField) {
        if (isPasswordField || wordPrefix.isBlank()) {
            emptyList()
        } else {
            BASIC_WORDS
                .filter { it.startsWith(wordPrefix, ignoreCase = true) && !it.equals(wordPrefix, ignoreCase = true) }
                .take(3)
                .map { word ->
                    if (wordPrefix.first().isUpperCase()) word.replaceFirstChar { it.uppercase() } else word
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .navigationBarsPadding()
            .padding(horizontal = 4.dp, vertical = 6.dp),
    ) {
        // AI Toolbar + Live Basic Suggestions
        if (isPasswordField) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.ime_password_notice),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.ime_password_notice),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ToolbarIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Open AuraType settings",
                    onClick = onOpenSettings,
                )
            }
        } else if (suggestions.isNotEmpty() && settings.autoGrammarMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                suggestions.forEach { suggestion ->
                    Surface(
                        onClick = { onSuggestionPicked(suggestion) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                ToolbarIconButton(
                    icon = Icons.Rounded.AutoAwesome,
                    contentDescription = stringResource(R.string.ime_toolbar_ai_fix),
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { onAiAction("AI Fix") },
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ToolbarChip(
                    label = stringResource(R.string.ime_toolbar_ai_fix),
                    icon = Icons.Rounded.AutoAwesome,
                    highlighted = true,
                    onClick = { onAiAction("AI Fix") },
                )
                ToolbarChip(
                    label = stringResource(R.string.ime_toolbar_rewrite),
                    icon = Icons.Rounded.EditNote,
                    highlighted = false,
                    onClick = { onAiAction("Rewrite") },
                )
                ToolbarChip(
                    label = stringResource(R.string.ime_toolbar_tone),
                    icon = Icons.Rounded.Tune,
                    highlighted = false,
                    onClick = { onAiAction("Tone") },
                )
                ToolbarIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Open AuraType settings",
                    onClick = onOpenSettings,
                )
            }
        }

        AnimatedVisibility(visible = aiNotice != null) {
            Surface(
                onClick = onDismissAiNotice,
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                Text(
                    text = aiNotice.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Optional Number Row
        if (settings.numberRowEnabled && layer == KeyboardLayer.ALPHA) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").forEach { digit ->
                    KeyButton(
                        label = digit,
                        height = (keyHeight.value * 0.80f).dp,
                        fontSizeSp = settings.keyFontSizeSp - 3f,
                        showBorder = settings.keyBordersEnabled,
                        modifier = Modifier.weight(1f),
                        onClick = { onKeyClick(digit) },
                    )
                }
            }
        }

        when (layer) {
            KeyboardLayer.ALPHA -> {
                val isUpper = shiftState != ShiftState.OFF
                val row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
                val row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
                val row3 = listOf("z", "x", "c", "v", "b", "n", "m")

                KeyRow(row1, isUpper, keyHeight, settings, onKeyClick = { ch ->
                    onKeyClick(ch)
                    if (shiftState == ShiftState.SHIFTED) shiftState = ShiftState.OFF
                })
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    KeyRow(row2, isUpper, keyHeight, settings, onKeyClick = { ch ->
                        onKeyClick(ch)
                        if (shiftState == ShiftState.SHIFTED) shiftState = ShiftState.OFF
                    })
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SpecialKeyButton(
                        icon = Icons.Rounded.KeyboardCapslock,
                        contentDescription = "Shift",
                        height = keyHeight,
                        isActive = shiftState != ShiftState.OFF,
                        accentBorder = shiftState == ShiftState.CAPS_LOCK,
                        showBorder = settings.keyBordersEnabled,
                        modifier = Modifier.weight(1.45f),
                        onClick = {
                            shiftState = when (shiftState) {
                                ShiftState.OFF -> ShiftState.SHIFTED
                                ShiftState.SHIFTED -> ShiftState.CAPS_LOCK
                                ShiftState.CAPS_LOCK -> ShiftState.OFF
                            }
                        },
                    )
                    row3.forEach { raw ->
                        val label = if (isUpper) raw.uppercase() else raw
                        KeyButton(
                            label = label,
                            height = keyHeight,
                            fontSizeSp = settings.keyFontSizeSp,
                            showBorder = settings.keyBordersEnabled,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onKeyClick(label)
                                if (shiftState == ShiftState.SHIFTED) shiftState = ShiftState.OFF
                            },
                        )
                    }
                    BackspaceKeyButton(
                        height = keyHeight,
                        showBorder = settings.keyBordersEnabled,
                        modifier = Modifier.weight(1.45f),
                        onDelete = onBackspace,
                    )
                }
            }

            KeyboardLayer.SYMBOLS -> {
                val sym1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
                val sym2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/")
                val sym3 = listOf("*", "\"", "'", ":", ";", "!", "?")

                KeyRow(sym1, false, keyHeight, settings, onKeyClick = onKeyClick)
                Spacer(modifier = Modifier.height(6.dp))
                KeyRow(sym2, false, keyHeight, settings, onKeyClick = onKeyClick)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    KeyButton(
                        label = "=\\<",
                        height = keyHeight,
                        fontSizeSp = settings.keyFontSizeSp - 4f,
                        showBorder = settings.keyBordersEnabled,
                        isSecondary = true,
                        modifier = Modifier.weight(1.45f),
                        onClick = { layer = KeyboardLayer.SYMBOLS_EXT },
                    )
                    sym3.forEach { sym ->
                        KeyButton(
                            label = sym,
                            height = keyHeight,
                            fontSizeSp = settings.keyFontSizeSp,
                            showBorder = settings.keyBordersEnabled,
                            modifier = Modifier.weight(1f),
                            onClick = { onKeyClick(sym) },
                        )
                    }
                    BackspaceKeyButton(
                        height = keyHeight,
                        showBorder = settings.keyBordersEnabled,
                        modifier = Modifier.weight(1.45f),
                        onDelete = onBackspace,
                    )
                }
            }

            KeyboardLayer.SYMBOLS_EXT -> {
                val ext1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "△")
                val ext2 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\")
                val ext3 = listOf("%", "©", "®", "™", "✓", "[", "]")

                KeyRow(ext1, false, keyHeight, settings, onKeyClick = onKeyClick)
                Spacer(modifier = Modifier.height(6.dp))
                KeyRow(ext2, false, keyHeight, settings, onKeyClick = onKeyClick)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    KeyButton(
                        label = "?123",
                        height = keyHeight,
                        fontSizeSp = settings.keyFontSizeSp - 4f,
                        showBorder = settings.keyBordersEnabled,
                        isSecondary = true,
                        modifier = Modifier.weight(1.45f),
                        onClick = { layer = KeyboardLayer.SYMBOLS },
                    )
                    ext3.forEach { sym ->
                        KeyButton(
                            label = sym,
                            height = keyHeight,
                            fontSizeSp = settings.keyFontSizeSp,
                            showBorder = settings.keyBordersEnabled,
                            modifier = Modifier.weight(1f),
                            onClick = { onKeyClick(sym) },
                        )
                    }
                    BackspaceKeyButton(
                        height = keyHeight,
                        showBorder = settings.keyBordersEnabled,
                        modifier = Modifier.weight(1.45f),
                        onDelete = onBackspace,
                    )
                }
            }

            KeyboardLayer.EMOJI -> {
                val rows = QUICK_EMOJIS.chunked(8)
                rows.forEachIndexed { idx, chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        chunk.forEach { emoji ->
                            KeyButton(
                                label = emoji,
                                height = keyHeight,
                                fontSizeSp = 21f,
                                showBorder = settings.keyBordersEnabled,
                                modifier = Modifier.weight(1f),
                                onClick = { onKeyClick(emoji) },
                            )
                        }
                    }
                    if (idx < rows.lastIndex) Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom Utility Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KeyButton(
                label = if (layer == KeyboardLayer.ALPHA) "?123" else "ABC",
                height = keyHeight,
                fontSizeSp = 14f,
                showBorder = settings.keyBordersEnabled,
                isSecondary = true,
                modifier = Modifier.weight(1.4f),
                onClick = {
                    layer = if (layer == KeyboardLayer.ALPHA) KeyboardLayer.SYMBOLS else KeyboardLayer.ALPHA
                },
            )
            if (settings.emojiShortcutEnabled) {
                SpecialKeyButton(
                    icon = Icons.Rounded.Mood,
                    contentDescription = "Emoji",
                    height = keyHeight,
                    isActive = layer == KeyboardLayer.EMOJI,
                    accentBorder = false,
                    showBorder = settings.keyBordersEnabled,
                    modifier = Modifier.weight(0.95f),
                    onClick = {
                        layer = if (layer == KeyboardLayer.EMOJI) KeyboardLayer.ALPHA else KeyboardLayer.EMOJI
                    },
                )
            }
            KeyButton(
                label = ",",
                height = keyHeight,
                fontSizeSp = 18f,
                showBorder = settings.keyBordersEnabled,
                isSecondary = true,
                modifier = Modifier.weight(0.8f),
                onClick = { onKeyClick(",") },
            )
            KeyButton(
                label = "AuraType",
                height = keyHeight,
                fontSizeSp = 13f,
                showBorder = settings.keyBordersEnabled,
                isSubtleLabel = true,
                modifier = Modifier.weight(if (settings.emojiShortcutEnabled) 3.4f else 4.35f),
                onClick = {
                    onSpace()
                    if (shiftState == ShiftState.SHIFTED) shiftState = ShiftState.OFF
                },
            )
            KeyButton(
                label = ".",
                height = keyHeight,
                fontSizeSp = 18f,
                showBorder = settings.keyBordersEnabled,
                isSecondary = true,
                modifier = Modifier.weight(0.8f),
                onClick = {
                    onKeyClick(".")
                },
            )
            val enterIcon = when (imeAction) {
                EditorInfo.IME_ACTION_SEARCH -> Icons.Rounded.Search
                EditorInfo.IME_ACTION_SEND -> Icons.Rounded.Send
                EditorInfo.IME_ACTION_DONE -> Icons.Rounded.CheckCircle
                else -> Icons.AutoMirrored.Rounded.KeyboardReturn
            }
            Surface(
                onClick = onEnter,
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .weight(1.45f)
                    .height(keyHeight),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = enterIcon,
                        contentDescription = "Enter",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyRow(
    keys: List<String>,
    isUpper: Boolean,
    keyHeight: Dp,
    settings: AuraTypeSettings,
    onKeyClick: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        keys.forEach { raw ->
            val label = if (isUpper) raw.uppercase() else raw
            KeyButton(
                label = label,
                height = keyHeight,
                fontSizeSp = settings.keyFontSizeSp,
                showBorder = settings.keyBordersEnabled,
                modifier = Modifier.weight(1f),
                onClick = { onKeyClick(label) },
            )
        }
    }
}

@Composable
private fun KeyButton(
    label: String,
    height: Dp,
    fontSizeSp: Float,
    showBorder: Boolean,
    modifier: Modifier = Modifier,
    isSecondary: Boolean = false,
    isSubtleLabel: Boolean = false,
    onClick: () -> Unit,
) {
    val container = if (isSecondary) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surface
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = container,
        border = if (showBorder) BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline) else null,
        modifier = modifier.height(height),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = fontSizeSp.sp,
                fontWeight = if (isSubtleLabel || isSecondary) FontWeight.Medium else FontWeight.Normal,
                color = if (isSubtleLabel) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SpecialKeyButton(
    icon: ImageVector,
    contentDescription: String,
    height: Dp,
    isActive: Boolean,
    accentBorder: Boolean,
    showBorder: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val container = if (isActive) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val tint = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val border = when {
        accentBorder -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        showBorder -> BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        else -> null
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = container,
        border = border,
        modifier = modifier.height(height),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun BackspaceKeyButton(
    height: Dp,
    showBorder: Boolean,
    modifier: Modifier = Modifier,
    onDelete: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = if (showBorder) BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline) else null,
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(9.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onDelete()
                        val repeatJob = scope.launch {
                            delay(420L)
                            while (true) {
                                onDelete()
                                delay(60L)
                            }
                        }
                        tryAwaitRelease()
                        repeatJob.cancel()
                    }
                )
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun ToolbarChip(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outline
            }
        ),
        modifier = Modifier.height(34.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ToolbarIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp),
        )
    }
}
