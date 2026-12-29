package app.ursus.patches.vivi

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val ENGLISH_TEXTS = "assets/flutter_assets/assets/translations/en-US.json"

/** Key, text in the app, corrected text. */
private val CORRECTIONS = listOf(
    Triple("navigate_to_station", "Doties uz staciju", "Go to the station"),
    Triple("repeate_new_password", "Repeate new password", "Repeat new password"),
    Triple("password_too_weak", "Password is too  weak", "Password is too weak"),
    Triple(
        "continue_purchasing_in_elron",
        "Continue purchasing tickets for flights between the Baltic States on the Vivi international ticket portal.",
        "Continue purchasing tickets for trains between the Baltic States on the Vivi international ticket portal."
    ),
)

@Suppress("unused")
val englishTextsPatch = patch(
    name = "English text corrections",
    description = "Corrects mistakes in the English texts of the app, " +
        "such as the button that leads to the station, which is in Latvian.",
    default = true
) {
    category("Texts")

    compatibleWith(COMPATIBILITY_VIVI)

    execute {
        val file = resourceFile(ENGLISH_TEXTS)

        // Replaces single entries instead of parsing the file, so that everything else stays as it is.
        val corrected = CORRECTIONS.fold(file.readText()) { texts, (key, old, new) ->
            val entry = "\"$key\": \"$old\""
            if (entry !in texts) throw PatchException("Could not find the English text \"$key\"")

            texts.replace(entry, "\"$key\": \"$new\"")
        }

        file.writeText(corrected)
    }
}
