package ly.anoma.hex.keyboard

import android.content.Context
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import ly.anoma.hex.R

/** Gboard mode › Control keys in wide mode (meBoard): Esc, Alt, Ctrl and Tab, which the key plane puts in the room
 * Gboard leaves at the ends of a wide screen's first two rows ([GboardLook.controlKeys]), never in a row of their
 * own. Esc and Tab are sent to the app as key presses. Ctrl and Alt are armed by a tap and held for the next key
 * ([take]). [send] presses a key with the modifiers given. The arrows are h, j, k and l held ([ArrowPad]). */
internal class ControlCaps(private val context: Context, private val caps: KeyCaps,
                           private val send: (code: Int, meta: Int) -> Unit) {
    private var ctrlOn = false
    private var altOn = false
    /** The modifiers armed for the next key, as a key event's meta state. */
    val meta: Int get() = ControlKeys.meta(ctrlOn, altOn)

    /** The armed modifiers, which the key now pressed uses up. */
    fun take(): Int = meta.also { if (it != 0) { ctrlOn = false; altOn = false; show() } }

    private fun key(label: Int, description: Int, click: () -> Unit) =
        caps.cap(context.getString(label), context.getString(description), caps.modifier, 14f, click).also { it.textEntry = false }

    val esc = key(R.string.keyboard_escape_label, R.string.keyboard_escape) { send(KeyEvent.KEYCODE_ESCAPE, take()) }
    val tab = key(R.string.keyboard_tab_label, R.string.keyboard_tab) { send(KeyEvent.KEYCODE_TAB, take()) }
    val ctrl: KeyCap = key(R.string.keyboard_control_label, R.string.keyboard_control) { ctrlOn = !ctrlOn; show() }
    val alt: KeyCap = key(R.string.keyboard_alt_label, R.string.keyboard_alt) { altOn = !altOn; show() }

    private fun show() {
        ctrl.fill(if (ctrlOn) caps.paints.pressed else caps.modifier)
        alt.fill(if (altOn) caps.paints.pressed else caps.modifier)
        ctrl.isSelected = ctrlOn; alt.isSelected = altOn
    }

    /** Takes every control key out of the row it was in, so the keys drawn again can place them. */
    fun free() { for (key in listOf<View>(esc, tab, ctrl, alt)) (key.parent as? ViewGroup)?.removeView(key) }
}
