package ly.anoma.hex.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import ly.anoma.hex.R

/** Gboard mode › Control keys in wide mode (meBoard): Esc, Alt, Ctrl and Tab, which the key plane puts in the room
 * Gboard leaves at the ends of a wide screen's first two rows ([GboardLook.controlKeys]), never in a row of their
 * own. Esc and Tab are sent to the app as key presses. Ctrl and Alt work both ways a keyboard's sticky keys do
 * ([Modifier]): tapped, one is armed for the next key only; held, it applies to every key pressed until it lifts.
 * [send] presses a key with the modifiers given. The arrows are h, j, k and l held ([ArrowPad]). */
@SuppressLint("ClickableViewAccessibility")
internal class ControlCaps(private val context: Context, private val caps: KeyCaps,
                           private val send: (code: Int, meta: Int) -> Unit) {
    private val ctrlState = Modifier()
    private val altState = Modifier()
    /** The modifiers that apply to a key pressed now, as a key event's meta state. */
    val meta: Int get() = ControlKeys.meta(ctrlState.on, altState.on)

    /** The modifiers for the key now pressed: a tapped one is used up, a held one stays until it lifts. */
    fun take(): Int = meta.also { if (it != 0) { ctrlState.used(); altState.used(); show() } }

    private fun key(label: Int, description: Int, click: () -> Unit) =
        caps.cap(context.getString(label), context.getString(description), caps.modifier, 14f, click).also { it.textEntry = false }

    val esc = key(R.string.keyboard_escape_label, R.string.keyboard_escape) { send(KeyEvent.KEYCODE_ESCAPE, take()) }
    val tab = key(R.string.keyboard_tab_label, R.string.keyboard_tab) { send(KeyEvent.KEYCODE_TAB, take()) }
    val ctrl: KeyCap = modifier(R.string.keyboard_control_label, R.string.keyboard_control, ctrlState)
    val alt: KeyCap = modifier(R.string.keyboard_alt_label, R.string.keyboard_alt, altState)

    /** A Ctrl or Alt key: its touch is the modifier going down and lifting; TalkBack's click arms or disarms it. */
    private fun modifier(label: Int, description: Int, state: Modifier): KeyCap =
        key(label, description) { state.toggle(); show() }.also { k ->
            k.setOnTouchListener { v, e ->
                when (e.actionMasked) {
                    MotionEvent.ACTION_DOWN -> { v.isPressed = true; state.down(); show() }
                    MotionEvent.ACTION_UP -> { v.isPressed = false; state.up(); show() }
                    MotionEvent.ACTION_CANCEL -> { v.isPressed = false; state.cancel(); show() }
                }
                true
            }
        }

    private fun show() {
        ctrl.fill(if (ctrlState.on) caps.paints.pressed else caps.modifier)
        alt.fill(if (altState.on) caps.paints.pressed else caps.modifier)
        ctrl.isSelected = ctrlState.on; alt.isSelected = altState.on
    }

    /** The keys are going away: nothing stays held or armed. */
    fun cancel() { ctrlState.cancel(); altState.cancel(); show() }

    /** Takes every control key out of the row it was in, so the keys drawn again can place them. */
    fun free() { for (key in listOf<View>(esc, tab, ctrl, alt)) (key.parent as? ViewGroup)?.removeView(key) }
}
