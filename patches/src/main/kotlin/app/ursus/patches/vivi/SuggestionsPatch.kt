package app.ursus.patches.vivi

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

// The compiled Dart code of the app. Google Play delivers it for this architecture on current phones.
private const val DART_LIBRARY = "lib/arm64-v8a/libapp.so"

/**
 * Replaces ARM64 instructions. [before] and [after] are the instructions around them,
 * so that the place is found by its code and must exist exactly once.
 */
private class CodeEdit(
    val name: String,
    before: String,
    original: String,
    replacement: String,
    after: String = "",
) {
    private val search = (before + original + after).hexToByteArray()
    private val replacementBytes = replacement.hexToByteArray()
    private val replacementOffset = before.length / 2

    init {
        require(original.length == replacement.length) { "The replacement must have the same size" }
    }

    fun apply(code: ByteArray) {
        val matches = (0..code.size - search.size step 4).filter { start ->
            search.indices.all { code[start + it] == search[it] }
        }
        if (matches.size != 1) throw PatchException("Found ${matches.size} places instead of 1 for: $name")

        replacementBytes.copyInto(code, matches.single() + replacementOffset)
    }
}

/**
 * `_RawAutocompleteState._buildOptionsView` of Flutter. All positions are relative to the text field:
 * d0 is the top of the screen, d2 its bottom, d1 the space above the field and d4 the space below it.
 * The result is x3, whether the list opens upwards.
 *
 * Flutter does not know about the keyboard here, so its usual share of the screen counts as not available.
 */
private val openDirectionEdit = CodeEdit(
    name = "opening direction of the suggestions",
    before = "00f040fc0140611e02f041fca0035ef803f040fc4438631ea2835ff841b040b821801c8b3f00166b40100054",
    // switch (widget.optionsViewOpenDirection) { up, down, mostSpace }
    original = "23b041b863801c8b617040f83f0400f1ec0000543f0000f16c000054c382009108000014" +
        "c3c20091060000142020641ed0820091d1c2009101c2919ae30301aa",
    replacement = "4538601e" + // fsub d5, d2, d0     height of the screen
        "03106b1e" + // fmov d3, #0.375
        "a308631e" + // fmul d3, d5, d3     height of the keyboard
        "4238631e" + // fsub d2, d2, d3     the bottom is above the keyboard
        "8438631e" + // fsub d4, d4, d3
        "c3c20091" + // add  x3, x22, #0x30 false, opens downwards
        "2020641e" + // fcmp d1, d4
        "2d010054" + // b.le end
        "c3820091" + // add  x3, x22, #0x20 true, opens upwards
        "01068052" + // mov  w1, #48
        "2500621e" + // scvtf d5, w1
        "0028651e" + // fadd d0, d0, d5     the top is below the status bar
        "0140611e" + // fneg d1, d0
        "03000014" + // b    end
        "1f2003d5" + // nop
        "1f2003d5", // nop
)

/**
 * The list of the app is wrapped in Align(alignment: Alignment.topLeft), which would keep it at the top of
 * the screen when it opens upwards. Without it, Flutter places the list next to the field in both directions.
 */
private val listAlignmentEdit = CodeEdit(
    name = "alignment of the suggestions",
    before = "004c41f920b003b8a0035ff820b000b8c0c20091203001b8",
    original = "a3e7f797613b4091",
    replacement = "e00301aa" + // mov x0, x1    returns the list itself
        "05000014", // b   return
    after = "215041f901f000b8a1835ff801b000b8ef031daafd79c1a8c0035fd6",
)

@Suppress("unused")
val suggestionsPatch = patch(
    name = "Suggestions above the field",
    description = "Opens the station suggestions of the route search above the field if there is more space " +
        "than between the field and the keyboard, and keeps them out from under the keyboard.",
    default = true
) {
    category("Display")

    compatibleWith(COMPATIBILITY_VIVI)

    execute {
        val library = resourceFile(DART_LIBRARY)
        if (!library.exists()) throw PatchException("The app has no code for 64-bit ARM phones ($DART_LIBRARY)")

        val code = library.readBytes()
        openDirectionEdit.apply(code)
        listAlignmentEdit.apply(code)
        library.writeBytes(code)
    }
}
