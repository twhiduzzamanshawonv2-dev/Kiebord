package com.codepotro.borno.feature.ime.ui.emoji

import android.content.Context
import android.content.res.ColorStateList
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.emoji2.emojipicker.EmojiPickerView
import com.codepotro.borno.common.model.KeyDef
import com.codepotro.borno.common.model.KeyType
import com.codepotro.borno.feature.ime.R
import com.codepotro.borno.theme.KeyboardColorScheme
import com.codepotro.borno.theme.KiebordTheme
import com.codepotro.borno.theme.ResolvedKeyVisual
import com.codepotro.borno.theme.ThemeColorUtils

/**
 * Attaches Back-to-Keyboard and Emoji Search buttons to the category tab row
 * right before the AndroidX EmojiPicker categories.
 */
/** Recent + the 9 AndroidX emoji categories. */
private const val EMOJI_CATEGORY_TAB_COUNT = 10

private fun attachHeaderControls(
    picker: EmojiPickerView,
    onClose: () -> Unit,
    onOpenSearch: () -> Unit,
    colorScheme: KeyboardColorScheme,
    titleStartPx: Int = 0
) {
    try {
        val header = picker.findViewById<View>(androidx.emoji2.emojipicker.R.id.emoji_picker_header) ?: return
        val parent = header.parent as? ViewGroup ?: return
        if (parent.findViewWithTag<View>("kiebord_emoji_nav") != null) return

        val headerIdx = parent.indexOfChild(header)
        parent.removeView(header)

        val context = picker.context
        val density = context.resources.displayMetrics.density
        // Size the buttons to the category tab row so icons line up with the tabs
        val headerHeightPx = header.layoutParams?.height?.takeIf { it > 0 }
        val btnSizePx = (headerHeightPx ?: (40 * density).toInt()).coerceIn((34 * density).toInt(), (44 * density).toInt())
        // Same icon size as the keyboard toolbar (23dp) for back, search and the category tabs.
        // No side padding on the buttons: each one is only 1/12 of the row wide.
        val navIconPx = (23 * density).toInt()
        // Space before the first and after the last icon: the arrow starts exactly where the
        // category titles ("RECENTLY USED") start, and the flag ends the same distance from the
        // right edge. Worked out from the row width once it is known (see below).
        val rowEdgePx = (8 * density).toInt()
        val iconPadPx = ((btnSizePx - navIconPx) / 2).coerceAtLeast(0)

        val topNavRow = LinearLayout(context).apply {
            tag = "kiebord_emoji_nav"
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                header.layoutParams?.height ?: ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(rowEdgePx, 0, rowEdgePx, 0)
        }

        val outValue = TypedValue()
        context.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true)
        val selectableBackgroundRes = outValue.resourceId

        val navIconColor = ThemeColorUtils.ensureContrast(
            foreground = colorScheme.keyForeground,
            background = colorScheme.containerBackground,
            minContrast = 3.5f
        ).toArgb()

        // 1. Back to keyboard button
        val backBtn = ImageView(context).apply {
            setImageResource(R.drawable.ic_emoji_arrow_back)
            imageTintList = ColorStateList.valueOf(navIconColor)
            contentDescription = "Back to keyboard"
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(0, iconPadPx, 0, iconPadPx)
            if (selectableBackgroundRes != 0) {
                setBackgroundResource(selectableBackgroundRes)
            }
            isClickable = true
            isFocusable = true
            isHapticFeedbackEnabled = true
            setOnClickListener { onClose() }
        }

        // 2. Search icon button
        val searchBtn = ImageView(context).apply {
            setImageResource(R.drawable.ic_emoji_search)
            imageTintList = ColorStateList.valueOf(navIconColor)
            contentDescription = "Search emojis"
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(0, iconPadPx, 0, iconPadPx)
            if (selectableBackgroundRes != 0) {
                setBackgroundResource(selectableBackgroundRes)
            }
            isClickable = true
            isFocusable = true
            isHapticFeedbackEnabled = true
            setOnClickListener { onOpenSearch() }
        }

        // Back, search and the 10 category tabs all get the same width: the row is split into
        // 12 equal parts (back 1, search 1, tabs 10).
        val backParams = LinearLayout.LayoutParams(0, btnSizePx, 1f).apply {
            gravity = Gravity.CENTER_VERTICAL
        }
        val searchParams = LinearLayout.LayoutParams(0, btnSizePx, 1f).apply {
            gravity = Gravity.CENTER_VERTICAL
        }

        topNavRow.addView(backBtn, backParams)
        topNavRow.addView(searchBtn, searchParams)

        header.layoutParams = LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.MATCH_PARENT,
            EMOJI_CATEGORY_TAB_COUNT.toFloat()
        ).apply { gravity = Gravity.CENTER_VERTICAL }
        header.setPadding(0, header.paddingTop, 0, header.paddingBottom)
        topNavRow.addView(header)

        // Share the row equally between the category tabs: every tab gets
        // (row width / number of tabs), so there is no empty space left at the end.
        (header as? ViewGroup)?.let { tabs ->
            fun slotWidth(): Int {
                val w = (if (tabs.width > 0) tabs.width else tabs.measuredWidth) - tabs.paddingLeft - tabs.paddingRight
                return if (w > 0) w / EMOJI_CATEGORY_TAB_COUNT else 0
            }
            fun sizeTab(child: View?) {
                val lp = child?.layoutParams ?: return
                val slot = slotWidth()
                if (slot > 0 && lp.width != slot) lp.width = slot
            }
            tabs.setOnHierarchyChangeListener(object : ViewGroup.OnHierarchyChangeListener {
                // Tabs are added right before they are measured, so the new width is used at once
                override fun onChildViewAdded(p: View?, child: View?) = sizeTab(child)
                override fun onChildViewRemoved(p: View?, child: View?) {}
            })
            tabs.addOnLayoutChangeListener { v, l, _, r, _, oldL, _, oldR, _ ->
                if (r - l != oldR - oldL) {
                    for (i in 0 until tabs.childCount) sizeTab(tabs.getChildAt(i))
                    v.post { v.requestLayout() }
                }
            }
        }

        if (titleStartPx > 0) {
            // The 24-unit icons have about 4 units of empty space inside on each side
            val innerPx = navIconPx * 4 / 24
            topNavRow.addOnLayoutChangeListener { v, l, _, r, _, oldL, _, oldR, _ ->
                val w = r - l
                if (w <= 0 || w == oldR - oldL && v.paddingLeft != rowEdgePx) return@addOnLayoutChangeListener
                // icon box left = edge + (slot - icon) / 2 with slot = (w - 2 * edge) / 12;
                // solve for the edge that puts the arrow's visible left at titleStartPx
                val boxLeft = titleStartPx - innerPx
                val edge = (((boxLeft - w / 24f + navIconPx / 2f) * 12f) / 11f).toInt().coerceAtLeast(0)
                if (v.paddingLeft != edge || v.paddingRight != edge) {
                    v.setPadding(edge, 0, edge, 0)
                    v.post { v.requestLayout() }
                }
            }
        }

        parent.addView(topNavRow, headerIdx)
    } catch (_: Exception) {}
}

@Composable
private fun EmojiBottomKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    baseBackground: Color,
    keyShape: Shape,
    verticalPadding: Dp,
    showShadow: Boolean,
    colorScheme: KeyboardColorScheme,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val activeBg = if (isPressed) {
        if (colorScheme.keyPressedBackground != Color.Unspecified) colorScheme.keyPressedBackground
        else colorScheme.accentColor.copy(alpha = 0.28f)
    } else {
        baseBackground
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 3.dp, vertical = verticalPadding)
            .then(
                if (showShadow && colorScheme.keyShadow.alpha > 0.01f) {
                    Modifier.shadow(
                        elevation = 1.5.dp,
                        shape = keyShape,
                        clip = false,
                        ambientColor = colorScheme.keyShadow,
                        spotColor = colorScheme.keyShadow
                    )
                } else Modifier
            )
            .clip(keyShape)
            .background(activeBg)
            .then(
                if (borderWidth > 0.dp && borderColor.alpha > 0.01f) {
                    Modifier.border(width = borderWidth, color = borderColor, shape = keyShape)
                } else Modifier
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            },
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun EmojiPanelView(
    onEmojiSelected: (String) -> Unit,
    onDelete: () -> Unit,
    onSpace: () -> Unit,
    onClose: () -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 290.dp,
    showKeyBorders: Boolean = true
) {
    val colorScheme = KiebordTheme.colorScheme
    val context = LocalContext.current

    val isDark = colorScheme.containerBackground.luminance() < 0.5f
    val themeResId = if (isDark) R.style.Theme_Kiebord_EmojiPicker_Dark else R.style.Theme_Kiebord_EmojiPicker_Light

    // The current callbacks, read by the (kept and reused) picker when it is tapped
    EmojiPickerCache.callbacks.onPick = onEmojiSelected
    EmojiPickerCache.callbacks.onClose = onClose
    EmojiPickerCache.callbacks.onOpenSearch = onOpenSearch

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(colorScheme.containerBackground)
    ) {
        // 1. AndroidX EmojiPicker View. It is created once and kept, so opening the panel shows
        // the emoji straight away instead of an empty panel that fills in over a few frames.
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val panelDensity = androidx.compose.ui.platform.LocalDensity.current
            val widthPx = with(panelDensity) { maxWidth.roundToPx() }
            val spec = remember(widthPx, context.resources.configuration.fontScale, panelDensity.density) {
                emojiGridSpec(context, widthPx)
            }
            val cacheKey = EmojiPickerCache.keyFor(context, themeResId, colorScheme, spec)

            androidx.compose.runtime.key(cacheKey) {
                AndroidView(
                    factory = { EmojiPickerCache.obtain(context, themeResId, colorScheme, spec) },
                    update = { picker -> applyGridSpacing(picker, spec) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(top = 2.dp)
                )
            }
        }

        // 2. Bottom Action Bar: [ABC], [Spacebar], [Delete] following keyboard key colors and shapes
        val abcVisual = remember(colorScheme, showKeyBorders) {
            colorScheme.resolveKeycapVisual(
                key = KeyDef(label = "ABC", type = KeyType.SYMBOLS),
                showKeyBorders = showKeyBorders
            )
        }
        val spaceVisual = remember(colorScheme, showKeyBorders) {
            colorScheme.resolveKeycapVisual(
                key = KeyDef(label = " ", type = KeyType.SPACE),
                showKeyBorders = showKeyBorders
            )
        }
        val deleteVisual = remember(colorScheme, showKeyBorders) {
            colorScheme.resolveKeycapVisual(
                key = KeyDef(label = "", type = KeyType.DELETE),
                showKeyBorders = showKeyBorders
            )
        }

        fun resolveBottomKeyShape(visual: ResolvedKeyVisual): RoundedCornerShape = when {
            visual.isPill -> RoundedCornerShape(percent = 50)
            visual.cornerRadiusDp != null -> RoundedCornerShape(visual.cornerRadiusDp!!)
            else -> RoundedCornerShape(8.dp)
        }

        val abcFg = abcVisual.foregroundColor
        val deleteFg = deleteVisual.foregroundColor

        // Same vertical inset for all three keys so their tops and bottoms line up
        val bottomKeyVerticalPadding = if (showKeyBorders) 4.dp else 6.dp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "ABC" return key (left)
            val abcShape = resolveBottomKeyShape(abcVisual)
            EmojiBottomKey(
                onClick = onClose,
                baseBackground = abcVisual.backgroundColor,
                keyShape = abcShape,
                verticalPadding = bottomKeyVerticalPadding,
                showShadow = showKeyBorders,
                colorScheme = colorScheme,
                borderColor = abcVisual.strokeColor,
                borderWidth = abcVisual.strokeWidthDp,
                modifier = Modifier.width(68.dp)
            ) {
                Text(
                    text = "ABC",
                    color = abcFg,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Spacebar keycap (center)
            val spaceShape = resolveBottomKeyShape(spaceVisual)
            EmojiBottomKey(
                onClick = onSpace,
                baseBackground = spaceVisual.backgroundColor,
                keyShape = spaceShape,
                verticalPadding = bottomKeyVerticalPadding,
                showShadow = showKeyBorders,
                colorScheme = colorScheme,
                borderColor = spaceVisual.strokeColor,
                borderWidth = spaceVisual.strokeWidthDp,
                modifier = Modifier.weight(1f)
            ) {}

            // Delete / Backspace keycap (right)
            val deleteShape = resolveBottomKeyShape(deleteVisual)
            EmojiBottomKey(
                onClick = onDelete,
                baseBackground = deleteVisual.backgroundColor,
                keyShape = deleteShape,
                verticalPadding = bottomKeyVerticalPadding,
                showShadow = showKeyBorders,
                colorScheme = colorScheme,
                borderColor = deleteVisual.strokeColor,
                borderWidth = deleteVisual.strokeWidthDp,
                modifier = Modifier.width(68.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescription = "Backspace",
                    tint = deleteFg,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/**
 * Context for the AndroidX emoji picker. It only changes one value: the gap the picker leaves
 * around each emoji (emoji_picker_emoji_view_padding), which Kiebord works out per screen so
 * emoji are drawn at exactly 1:1 across the full width.
 */
private class EmojiGridContext(
    base: android.content.Context,
    themeResId: Int,
    private val gapPx: IntArray
) : ContextThemeWrapper(base, themeResId) {
    private val gapResources: android.content.res.Resources by lazy {
        val baseRes = super.getResources()
        @Suppress("DEPRECATION")
        object : android.content.res.Resources(baseRes.assets, baseRes.displayMetrics, baseRes.configuration) {
            override fun getDimensionPixelSize(id: Int): Int {
                val gap = gapPx[0]
                return if (id == androidx.emoji2.emojipicker.R.dimen.emoji_picker_emoji_view_padding && gap >= 0) {
                    gap
                } else {
                    super.getDimensionPixelSize(id)
                }
            }
        }
    }

    override fun getResources(): android.content.res.Resources = gapResources
}

/** How the emoji grid is laid out for one panel width. */
internal data class EmojiGridSpec(
    val columns: Int,
    val gapPx: Int,
    val gridStartPx: Int,
    val overhangPx: Int,
    val titleStartPx: Int
)

/**
 * The AndroidX picker draws each emoji into an off-screen bitmap at 30sp and then stretches it to
 * (cell - gap) WITHOUT smoothing, which made emoji edges jagged. So the gap is chosen so that
 * (cell - gap) equals that bitmap exactly: emoji are drawn 1:1 (sharp) and the grid still fills
 * the whole width. The grid is moved half a gap right and runs half a gap past the right edge, so
 * both sides get half a gap.
 */
internal fun emojiGridSpec(context: Context, widthPx: Int): EmojiGridSpec {
    val metrics = context.resources.displayMetrics
    val paint = android.text.TextPaint(
        android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG
    ).apply {
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 30f, metrics)
    }
    val emojiBitmapPx = paint.fontMetricsInt.let { it.bottom - it.top }
    val minGapPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8f, metrics).toInt()
    val columns = (widthPx / (emojiBitmapPx + minGapPx)).coerceIn(6, 25)
    val cellPx = widthPx / columns
    val gapPx = (cellPx - emojiBitmapPx).coerceAtLeast(0)
    val leftoverPx = widthPx - columns * cellPx
    val gridStartPx = (leftoverPx + gapPx) / 2
    val overhangPx = ((gapPx - leftoverPx) / 2).coerceAtLeast(0)
    // Category titles ("RECENTLY USED") have 7dp of their own padding
    val titleStartPx = gridStartPx + TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 7f, metrics).toInt()
    return EmojiGridSpec(columns, gapPx, gridStartPx, overhangPx, titleStartPx)
}

/** Applied the moment the emoji grid view exists, before the picker measures its cells. */
internal fun applyGridSpacing(picker: EmojiPickerView, spec: EmojiGridSpec) {
    val body = picker.findViewById<View>(androidx.emoji2.emojipicker.R.id.emoji_picker_body) ?: return
    if (body.paddingLeft != spec.gridStartPx || body.paddingRight != 0) {
        body.setPadding(spec.gridStartPx, body.paddingTop, 0, body.paddingBottom)
    }
    (body as? ViewGroup)?.clipToPadding = false
    val lp = body.layoutParams as? ViewGroup.MarginLayoutParams ?: return
    if (lp.rightMargin != -spec.overhangPx || lp.marginEnd != -spec.overhangPx) {
        lp.rightMargin = -spec.overhangPx
        lp.marginEnd = -spec.overhangPx
        body.layoutParams = lp
    }
}

/** Same storage as the picker's own recent list, so history is kept; lets us refresh on reopen. */
private class KiebordRecentEmojiProvider(context: Context) : androidx.emoji2.emojipicker.RecentEmojiProvider {
    private val prefs = context.getSharedPreferences("androidx.emoji2.emojipicker.preferences", Context.MODE_PRIVATE)
    private val list: MutableList<String> =
        prefs.getString("pref_key_recent_emoji", null)?.split(",")?.filter { it.isNotEmpty() }?.toMutableList()
            ?: mutableListOf()

    override suspend fun getRecentEmojiList(): List<String> = synchronized(list) { list.toList() }

    override fun recordSelection(emoji: String) {
        synchronized(list) {
            list.remove(emoji)
            list.add(0, emoji)
            prefs.edit().putString("pref_key_recent_emoji", list.joinToString(",")).apply()
        }
    }
}

/**
 * Keeps one emoji picker alive between openings of the emoji panel. A new picker has to load the
 * emoji list and draw every emoji, which showed as an empty panel filling in for a moment.
 */
internal object EmojiPickerCache {
    class Callbacks {
        var onPick: (String) -> Unit = {}
        var onClose: () -> Unit = {}
        var onOpenSearch: () -> Unit = {}
    }

    private class Entry(
        val key: String,
        val picker: EmojiPickerView,
        val recents: androidx.emoji2.emojipicker.RecentEmojiProvider
    )

    val callbacks = Callbacks()
    private var entry: Entry? = null

    fun keyFor(context: Context, themeResId: Int, colorScheme: KeyboardColorScheme, spec: EmojiGridSpec): String =
        listOf(
            System.identityHashCode(context), themeResId,
            colorScheme.containerBackground.toArgb(), colorScheme.keyForeground.toArgb(), spec
        ).joinToString("|")

    /** The kept picker if it still fits, otherwise a new one (which is then kept). */
    fun obtain(context: Context, themeResId: Int, colorScheme: KeyboardColorScheme, spec: EmojiGridSpec): EmojiPickerView {
        val key = keyFor(context, themeResId, colorScheme, spec)
        val current = entry
        val picker = if (current != null && current.key == key) {
            // Show emoji picked since last time in "Recently used"
            current.picker.setRecentEmojiProvider(current.recents)
            current.picker
        } else {
            create(context, themeResId, colorScheme, spec, key).picker
        }
        (picker.parent as? ViewGroup)?.removeView(picker)
        return picker
    }

    /** Builds the picker ahead of time (while typing) so even the first opening is instant. */
    fun prewarm(context: Context, themeResId: Int, colorScheme: KeyboardColorScheme, spec: EmojiGridSpec) {
        val key = keyFor(context, themeResId, colorScheme, spec)
        if (entry?.key == key) return
        create(context, themeResId, colorScheme, spec, key)
    }

    private fun create(
        context: Context,
        themeResId: Int,
        colorScheme: KeyboardColorScheme,
        spec: EmojiGridSpec,
        key: String
    ): Entry {
        val themedContext = EmojiGridContext(context, themeResId, IntArray(1) { spec.gapPx })
        val recents = KiebordRecentEmojiProvider(context)
        val picker = EmojiPickerView(themedContext).apply {
            isHapticFeedbackEnabled = true
            emojiGridColumns = spec.columns
            setRecentEmojiProvider(recents)
            setOnEmojiPickedListener { item -> callbacks.onPick(item.emoji) }
            val onClose = { callbacks.onClose() }
            val onOpenSearch = { callbacks.onOpenSearch() }
            setOnHierarchyChangeListener(object : ViewGroup.OnHierarchyChangeListener {
                override fun onChildViewAdded(parent: View?, child: View?) {
                    applyGridSpacing(this@apply, spec)
                    attachHeaderControls(this@apply, onClose, onOpenSearch, colorScheme, spec.titleStartPx)
                }
                override fun onChildViewRemoved(parent: View?, child: View?) {}
            })
            applyGridSpacing(this, spec)
        }
        return Entry(key, picker, recents).also { entry = it }
    }
}

/**
 * Invisible (zero height): builds the emoji picker a moment after the keyboard appears, with the
 * same width and theme the emoji panel will use, so tapping the emoji key shows it straight away.
 */
@Composable
fun EmojiPanelPrewarm() {
    val colorScheme = KiebordTheme.colorScheme
    val context = LocalContext.current
    val isDark = colorScheme.containerBackground.luminance() < 0.5f
    val themeResId = if (isDark) R.style.Theme_Kiebord_EmojiPicker_Dark else R.style.Theme_Kiebord_EmojiPicker_Light
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(0.dp)) {
        val widthPx = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.roundToPx() }
        LaunchedEffect(context, widthPx, themeResId, colorScheme.containerBackground, colorScheme.keyForeground) {
            if (widthPx <= 0) return@LaunchedEffect
            kotlinx.coroutines.delay(400)
            runCatching {
                EmojiPickerCache.prewarm(context, themeResId, colorScheme, emojiGridSpec(context, widthPx))
            }
        }
    }
}
