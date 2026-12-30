package ly.anoma.hex

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import ly.anoma.hex.keyboard.GboardLook
import ly.anoma.hex.typing.TypingPreferences

/** Labs › Keyboard › Gboard mode (meBoard), inside the Keyboard group's card: the toggle and, while it is on, its
 * options, each at Hex's own until changed. The keyboard is built again as a switch flips or a drag ends. The options
 * are kept while the lab is off; off, the keys are Hex's as before. */
@Composable
internal fun GboardModeRows(typing: TypingPreferences, revision: Int) {
    val on = remember(revision) { typing.gboardMode }
    Toggle(stringResource(R.string.gboard_mode), stringResource(R.string.gboard_mode_detail), on, noteLines = Int.MAX_VALUE) {
        typing.gboardMode = it
    }
    if (!on) return
    val controlKeys = remember(revision) { typing.gboardControlKeys }
    // Saved when a drag ends, so the keyboard isn't rebuilt and the page recomposed at every step.
    var strip by remember(revision) { mutableIntStateOf(typing.gboardStripPercent) }
    var keys by remember(revision) { mutableIntStateOf(typing.gboardKeyHeightPercent) }
    var text by remember(revision) { mutableIntStateOf(typing.gboardTextPercent) }
    Rule()
    Toggle(stringResource(R.string.gboard_control_keys), stringResource(R.string.gboard_control_keys_detail), controlKeys,
        noteLines = Int.MAX_VALUE) { typing.gboardControlKeys = it }
    Rule()
    StepSlider(stringResource(R.string.gboard_strip_height), stringResource(R.string.custom_height_percent, strip), strip,
        GboardLook.STRIP_MIN, 100, GboardLook.STEP, change = { strip = it }, done = { typing.gboardStripPercent = strip })
    StepSlider(stringResource(R.string.gboard_key_height), stringResource(R.string.custom_height_percent, keys), keys,
        GboardLook.KEY_HEIGHT_MIN, GboardLook.KEY_HEIGHT_MAX, GboardLook.STEP, change = { keys = it },
        done = { typing.gboardKeyHeightPercent = keys })
    StepSlider(stringResource(R.string.gboard_text_size), stringResource(R.string.custom_height_percent, text), text,
        GboardLook.TEXT_MIN, 100, GboardLook.STEP, change = { text = it }, done = { typing.gboardTextPercent = text })
}
