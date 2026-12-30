package ly.anoma.hex.keyboard

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Labs › Keyboard › Gboard mode (GboardMode.kt, meBoard): off it changes nothing, the control keys are a wide screen's
 * only, Ctrl and Alt make chords of the keys a keyboard has, and h, j, k and l held are the arrows. */
class GboardModeTest {
    @Test fun offIsHexsOwnKeysOnEveryScreen() {
        val off = GboardLook.OFF
        assertFalse(off.on)
        assertEquals(1f, off.stripShare, 0f)
        assertEquals(1f, off.textShare, 0f)
        for (width in listOf(320f, 411f, 673f, 1280f)) {
            assertEquals(KeyboardMetrics.SIDE, off.sideDp(width), 0f)
            assertFalse(off.controlKeys(width))
        }
        // The options alone do nothing while the lab is off.
        assertFalse(GboardLook(on = false, controlKeys = true).controlKeys(900f))
    }

    @Test fun aWideScreensKeysStandInFromItsEdges() {
        val look = GboardLook(on = true)
        // A Galaxy Z Fold's cover screen: where Hex's keys already are.
        assertEquals(KeyboardMetrics.SIDE, look.sideDp(411f), 0f)
        // Its inner screen (1968 px wide): Gboard's first key starts 129 px in, half a 26 px gap inside its cell.
        val inner = 1968f
        assertEquals(129f - 13f, look.sideDp(inner), 1f)
    }

    @Test fun theControlKeysAreAWideScreensOnly() {
        val look = GboardLook(on = true, controlKeys = true)
        assertFalse(look.controlKeys(360f))
        assertFalse(look.controlKeys(411f))
        assertTrue(look.controlKeys(600f))
        assertTrue(look.controlKeys(673f))
        assertFalse(GboardLook(on = true).controlKeys(673f))
    }

    @Test fun theControlKeysFitTheRoomAtTheRowsEnds() {
        // Ten columns on any wide screen: the room at each end is two thirds of a key, never a new row.
        val margin = GboardLook.marginCells(10f)
        assertEquals(0.669f, margin, 0.005f)
        // The same room as the keys' own inset: a Z Fold 7's inner screen, 750 dp wide.
        val width = 750f; val side = GboardLook(on = true).sideDp(width)
        assertEquals(side, margin * (width - 2 * side) / 10f, 0.01f)
    }

    @Test fun aWideUprightScreensRowsAreGboardsShorterOnes() {
        val own = RowSize(KeyboardMetrics.ROW, KeyboardMetrics.KEY_HEIGHT)
        val look = GboardLook(on = true)
        // A Z Fold 7's cover screen keeps the phone's rows; its inner screen's are 115 px every 147 px at 2.625.
        assertEquals(own, look.rows(own, 411f, landscape = false))
        val inner = look.rows(own, 750f, landscape = false)
        assertEquals(147f, inner.pitch * 2.625f, 0.5f)
        assertEquals(115f, inner.key * 2.625f, 0.5f)
        // Turned, and with the lab off, the screen's own.
        val turned = RowSize(KeyboardMetrics.ROW_LANDSCAPE, KeyboardMetrics.KEY_HEIGHT_LANDSCAPE)
        assertEquals(turned, look.rows(turned, 900f, landscape = true))
        assertEquals(own, GboardLook.OFF.rows(own, 750f, landscape = false))
    }

    @Test fun aWideUprightScreenKeepsLessUnderItsKeys() {
        val look = GboardLook(on = true)
        assertEquals(KeyboardMetrics.BOTTOM, look.bottomDp(KeyboardMetrics.BOTTOM, 411f, landscape = false), 0f)
        // 21 px under the space bar at 2.625: the rows' half gap and this.
        val inner = look.bottomDp(KeyboardMetrics.BOTTOM, 750f, landscape = false)
        assertEquals(21f, (inner + (GboardLook.WIDE_ROW - GboardLook.WIDE_KEY) / 2) * 2.625f, 0.5f)
        assertEquals(KeyboardMetrics.BOTTOM_LANDSCAPE, look.bottomDp(KeyboardMetrics.BOTTOM_LANDSCAPE, 900f, landscape = true), 0f)
        assertEquals(KeyboardMetrics.BOTTOM, GboardLook.OFF.bottomDp(KeyboardMetrics.BOTTOM, 750f, landscape = false), 0f)
    }

    @Test fun slidersStayInsideTheirRanges() {
        assertEquals(GboardLook.STRIP_MIN, GboardLook.clampStrip(0))
        assertEquals(100, GboardLook.clampStrip(180))
        assertEquals(GboardLook.TEXT_MIN, GboardLook.clampText(-5))
        assertEquals(100, GboardLook.clampText(101))
        assertEquals(GboardLook.KEY_HEIGHT_MIN, GboardLook.clampKeyHeight(10))
        assertEquals(GboardLook.KEY_HEIGHT_MAX, GboardLook.clampKeyHeight(500))
        assertEquals(100, GboardLook.clampKeyHeight(100))
    }

    @Test fun ctrlAndAltHoldTheirKeysAroundThePress() {
        assertEquals(0, ControlKeys.meta(ctrl = false, alt = false))
        assertTrue(ControlKeys.modifiers(0).isEmpty())
        val ctrl = ControlKeys.meta(ctrl = true, alt = false)
        assertTrue(ctrl and KeyEvent.META_CTRL_ON != 0)
        assertEquals(0, ctrl and KeyEvent.META_ALT_ON)
        assertEquals(listOf(KeyEvent.KEYCODE_CTRL_LEFT), ControlKeys.modifiers(ctrl))
        val both = ControlKeys.meta(ctrl = true, alt = true)
        assertEquals(listOf(KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_ALT_LEFT), ControlKeys.modifiers(both))
    }

    @Test fun aTappedModifierIsForTheNextKeyOnly() {
        val ctrl = Modifier()
        assertFalse(ctrl.on)
        ctrl.down(); ctrl.up()
        assertTrue(ctrl.on)
        ctrl.used()
        assertFalse(ctrl.on)
        // A second tap takes it back without a key.
        ctrl.down(); ctrl.up(); assertTrue(ctrl.on)
        ctrl.down(); ctrl.up(); assertFalse(ctrl.on)
    }

    @Test fun aHeldModifierIsForEveryKeyUntilItLifts() {
        val ctrl = Modifier()
        ctrl.down()
        assertTrue(ctrl.on)
        ctrl.used(); assertTrue(ctrl.on)
        ctrl.used(); assertTrue(ctrl.on)
        ctrl.up()
        // It made its chords while held: lifting leaves nothing armed for a later key.
        assertFalse(ctrl.on)
    }

    @Test fun aModifierArmedThenHeldStillChords() {
        val ctrl = Modifier()
        ctrl.down(); ctrl.up()
        ctrl.down(); ctrl.used(); assertTrue(ctrl.on)
        ctrl.up(); assertFalse(ctrl.on)
    }

    @Test fun aCancelledModifierIsOff() {
        val ctrl = Modifier()
        ctrl.down(); ctrl.cancel(); assertFalse(ctrl.on)
        ctrl.down(); ctrl.up(); ctrl.cancel(); assertFalse(ctrl.on)
        ctrl.toggle(); assertTrue(ctrl.on)
        ctrl.toggle(); assertFalse(ctrl.on)
    }

    @Test fun aChordPressesTheKeyAKeyboardHasForIt() {
        assertEquals(KeyEvent.KEYCODE_C, ControlKeys.keyCode("c"))
        assertEquals(KeyEvent.KEYCODE_C, ControlKeys.keyCode("C"))
        assertEquals(KeyEvent.KEYCODE_Z, ControlKeys.keyCode("z"))
        assertEquals(KeyEvent.KEYCODE_7, ControlKeys.keyCode("7"))
        assertEquals(KeyEvent.KEYCODE_SLASH, ControlKeys.keyCode("/"))
        // No key of its own: typed as it is, never a wrong chord.
        assertNull(ControlKeys.keyCode("é"))
        assertNull(ControlKeys.keyCode("ß"))
        assertNull(ControlKeys.keyCode("ab"))
        assertNull(ControlKeys.keyCode(""))
    }

    @Test fun hjklHeldAreTheArrowsAsInVi() {
        assertEquals(ArrowPad.Arrow.Left, ArrowPad.of('h'))
        assertEquals(ArrowPad.Arrow.Down, ArrowPad.of('j'))
        assertEquals(ArrowPad.Arrow.Up, ArrowPad.of('k'))
        assertEquals(ArrowPad.Arrow.Right, ArrowPad.of('l'))
        // Every other key keeps what its hold already does.
        assertEquals(ArrowPad.Arrow.Home, ArrowPad.of('a'))
        assertEquals(ArrowPad.Arrow.End, ArrowPad.of('f'))
        assertEquals(ArrowPad.Arrow.PageUp, ArrowPad.of('s'))
        assertEquals(ArrowPad.Arrow.PageDown, ArrowPad.of('d'))
        for (c in "bcegimnopqrtuvwxyz1;") assertNull(ArrowPad.of(c))
        assertEquals(8, ArrowPad.Arrow.entries.map { it.symbol }.toSet().size)
    }

    @Test fun eachArrowIsItsOwnKey() {
        assertEquals(KeyEvent.KEYCODE_DPAD_LEFT, ArrowPad.Arrow.Left.keyCode)
        assertEquals(KeyEvent.KEYCODE_DPAD_RIGHT, ArrowPad.Arrow.Right.keyCode)
        assertEquals(KeyEvent.KEYCODE_DPAD_UP, ArrowPad.Arrow.Up.keyCode)
        assertEquals(KeyEvent.KEYCODE_DPAD_DOWN, ArrowPad.Arrow.Down.keyCode)
        assertEquals(KeyEvent.KEYCODE_MOVE_HOME, ArrowPad.Arrow.Home.keyCode)
        assertEquals(KeyEvent.KEYCODE_MOVE_END, ArrowPad.Arrow.End.keyCode)
        assertEquals(KeyEvent.KEYCODE_PAGE_UP, ArrowPad.Arrow.PageUp.keyCode)
        assertEquals(KeyEvent.KEYCODE_PAGE_DOWN, ArrowPad.Arrow.PageDown.keyCode)
    }

    @Test fun heldLettersMoveOnAnyScreenWithControlKeys() {
        assertTrue(GboardLook(on = true, controlKeys = true).moves)
        assertFalse(GboardLook(on = true, controlKeys = false).moves)
        assertFalse(GboardLook(on = false, controlKeys = true).moves)
    }
}
