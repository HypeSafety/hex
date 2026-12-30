package ly.anoma.hex.keyboard

import android.view.KeyEvent

/** Labs › Keyboard › Gboard mode (meBoard, MEBOARD.md): the keys in Gboard's look, measured from screenshots of
 * Gboard on a Galaxy Z Fold (cover and inner screen), and the options that only show with it. One keyboard view is
 * built for one look; another look builds a new view. Off, [on] is false and every other value is its default, so
 * nothing about the keyboard differs from Hex's own. */
internal data class GboardLook(
    val on: Boolean = false,
    /** Control keys in wide mode: Esc, Alt, Ctrl and Tab at the ends of a wide screen's rows, and h, j, k and l held
     * as the arrows. */
    val controlKeys: Boolean = false,
    /** The suggestion strip's height, as a percent of its own. */
    val stripPercent: Int = 100,
    /** The key labels' and the strip's words' size, as a percent of their own. */
    val textPercent: Int = 100,
) {
    val stripShare: Float get() = stripPercent / 100f
    val textShare: Float get() = textPercent / 100f

    /** The room at each end of a row, in dp, on a screen [widthDp] wide: Gboard's keys stand in from a wide screen's
     * edges by [WIDE_SIDE] of its width (a Z Fold's inner screen: 116 px of 1968 to the first key's cell), and on a
     * narrow one are where Hex's already are. */
    fun sideDp(widthDp: Float): Float = if (on && wide(widthDp)) widthDp * WIDE_SIDE else KeyboardMetrics.SIDE

    /** The rows on a screen [widthDp] wide whose own are [rows]: on a wide upright screen Gboard's are a little
     * shorter than a phone's (a Z Fold 7's inner screen at 420 dpi: 115 px keys every 147 px, against the cover
     * screen's 124 every 154.5, which are Hex's own). Narrow or turned, the screen's own. */
    fun rows(rows: RowSize, widthDp: Float, landscape: Boolean): RowSize =
        if (on && wide(widthDp) && !landscape) RowSize(WIDE_ROW, WIDE_KEY) else rows

    /** The room under the bottom row's cell, in dp, where the screen's own is [own]: on a wide upright screen Gboard
     * keeps less under its keys (a Z Fold 7's inner screen: 21 px from the space bar to the navigation bar, against
     * the cover screen's 32, which is Hex's own). */
    fun bottomDp(own: Float, widthDp: Float, landscape: Boolean): Float =
        if (on && wide(widthDp) && !landscape) WIDE_BOTTOM else own

    /** Whether the control keys show on a screen [widthDp] wide: the option is on and the screen is wide. A narrow
     * screen has no room at its rows' ends and never shows them. */
    fun controlKeys(widthDp: Float): Boolean = on && controlKeys && wide(widthDp)
    /** Whether held letters move the cursor ([ArrowPad]): with the control keys option, on any screen, wide or not. */
    val moves: Boolean get() = on && controlKeys

    companion object {
        val OFF = GboardLook()
        /** A wide screen: an unfolded foldable, a tablet, or a phone turned on its side. */
        const val WIDE_DP = 600f
        const val WIDE_SIDE = 0.059f
        const val WIDE_ROW = 56f
        const val WIDE_KEY = 43.8f
        /** With half the rows' 12.2 dp gap, 8 dp under the keycaps. */
        const val WIDE_BOTTOM = 1.9f
        /** The room at each end of a wide screen's row of [columns] cells, in those cells: what [WIDE_SIDE] of the
         * screen is against a cell, whatever the screen's width (0.67 of a key for ten columns). The control keys
         * stand in it: Esc before q and Tab after p, Ctrl before a and Alt after l with the half cell row 2 leaves
         * them. The bottom row is as on a narrow screen. */
        fun marginCells(columns: Float): Float = WIDE_SIDE / (1f - 2f * WIDE_SIDE) * columns

        const val STRIP_MIN = 50
        const val TEXT_MIN = 50
        const val KEY_HEIGHT_MIN = 60
        const val KEY_HEIGHT_MAX = 140
        const val STEP = 5

        fun wide(widthDp: Float) = widthDp >= WIDE_DP
        fun clampStrip(percent: Int) = percent.coerceIn(STRIP_MIN, 100)
        fun clampText(percent: Int) = percent.coerceIn(TEXT_MIN, 100)
        fun clampKeyHeight(percent: Int) = percent.coerceIn(KEY_HEIGHT_MIN, KEY_HEIGHT_MAX)
    }
}

/** One of the control keys' modifiers, Ctrl or Alt, which works both ways a keyboard's sticky key does. Tapped, it is
 * armed for the next key only, and a second tap disarms it. Held, it applies to every key pressed while it is down
 * and is off again as it lifts. [on] is whether a key pressed now gets it. */
internal class Modifier {
    private var held = false
    private var armed = false
    private var chorded = false
    private var wasArmed = false
    val on: Boolean get() = held || armed

    fun down() { held = true; chorded = false; wasArmed = armed; armed = false }
    /** Lifted: a hold that made a chord is done, a tap on an armed key disarms it, and a plain tap arms it. */
    fun up() { if (!held) return; held = false; armed = !chorded && !wasArmed }
    fun cancel() { held = false; armed = false }
    /** A key was pressed with this modifier: an armed one is used up, a held one goes on. */
    fun used() { if (held) chorded = true; armed = false }
    /** TalkBack's click, which has no hold: armed, or disarmed. */
    fun toggle() { held = false; armed = !armed }
}

/** The control keys' Ctrl and Alt: while one is on ([Modifier]) a key is sent to the app as a key press with it held
 * (Ctrl then c, or c with Ctrl held, is Ctrl+C) instead of being typed. */
internal object ControlKeys {
    fun meta(ctrl: Boolean, alt: Boolean): Int =
        (if (ctrl) KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON else 0) or
            (if (alt) KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON else 0)

    /** The modifier keys to hold around a press with [meta], pressed in this order and let go in reverse. */
    fun modifiers(meta: Int): List<Int> = listOfNotNull(
        KeyEvent.KEYCODE_CTRL_LEFT.takeIf { meta and KeyEvent.META_CTRL_ON != 0 },
        KeyEvent.KEYCODE_ALT_LEFT.takeIf { meta and KeyEvent.META_ALT_ON != 0 })

    private val marks = mapOf(
        ',' to KeyEvent.KEYCODE_COMMA, '.' to KeyEvent.KEYCODE_PERIOD, '/' to KeyEvent.KEYCODE_SLASH,
        ';' to KeyEvent.KEYCODE_SEMICOLON, '\'' to KeyEvent.KEYCODE_APOSTROPHE, '[' to KeyEvent.KEYCODE_LEFT_BRACKET,
        ']' to KeyEvent.KEYCODE_RIGHT_BRACKET, '\\' to KeyEvent.KEYCODE_BACKSLASH, '-' to KeyEvent.KEYCODE_MINUS,
        '=' to KeyEvent.KEYCODE_EQUALS, '`' to KeyEvent.KEYCODE_GRAVE, ' ' to KeyEvent.KEYCODE_SPACE,
        '@' to KeyEvent.KEYCODE_AT, '#' to KeyEvent.KEYCODE_POUND, '*' to KeyEvent.KEYCODE_STAR, '+' to KeyEvent.KEYCODE_PLUS)

    /** The key a chord presses for what a key types: a to z (either case), 0 to 9 and the marks a keyboard has keys
     * for. Null for anything else (an accented letter, an emoji), which is typed as it is. */
    fun keyCode(text: String): Int? {
        if (text.length != 1) return null
        val c = text[0].lowercaseChar()
        return when (c) {
            in 'a'..'z' -> KeyEvent.KEYCODE_A + (c - 'a')
            in '0'..'9' -> KeyEvent.KEYCODE_0 + (c - '0')
            else -> marks[c]
        }
    }
}

/** Gboard mode › Control keys: the arrows are h, j, k and l held, as in vi, and a, f, s and d held are Home, End, Page
 * Up and Page Down. Held past the hold delay, one of them moves the cursor its way at once and goes on moving it until
 * the finger lifts, and types no letter. A tap types the letter as always. Each key shows its [Arrow.symbol] in its
 * corner. */
internal object ArrowPad {
    enum class Arrow(val keyCode: Int, val symbol: String) {
        Left(KeyEvent.KEYCODE_DPAD_LEFT, "\u2190"), Right(KeyEvent.KEYCODE_DPAD_RIGHT, "\u2192"),
        Up(KeyEvent.KEYCODE_DPAD_UP, "\u2191"), Down(KeyEvent.KEYCODE_DPAD_DOWN, "\u2193"),
        Home(KeyEvent.KEYCODE_MOVE_HOME, "\u21E4"), End(KeyEvent.KEYCODE_MOVE_END, "\u21E5"),
        PageUp(KeyEvent.KEYCODE_PAGE_UP, "\u21DE"), PageDown(KeyEvent.KEYCODE_PAGE_DOWN, "\u21DF")
    }
    /** A direction held repeats after [REPEAT_DELAY_MS], then every [REPEAT_EVERY_MS]. */
    const val REPEAT_DELAY_MS = 350L
    const val REPEAT_EVERY_MS = 60L

    /** The way the key that types [letter] moves the cursor when held, or null for any other key. */
    fun of(letter: Char): Arrow? = when (letter) {
        'h' -> Arrow.Left; 'j' -> Arrow.Down; 'k' -> Arrow.Up; 'l' -> Arrow.Right
        'a' -> Arrow.Home; 'f' -> Arrow.End; 's' -> Arrow.PageUp; 'd' -> Arrow.PageDown
        else -> null
    }
}
