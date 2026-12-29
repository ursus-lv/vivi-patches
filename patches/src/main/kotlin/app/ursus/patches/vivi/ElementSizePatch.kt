package app.ursus.patches.vivi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION_CLASS = "Lapp/ursus/extension/vivi/ScreenScale;"
private const val MAIN_ACTIVITY = "Lcom/pv/vivi/MainActivity;"

@Suppress("unused")
val elementSizePatch = patch(
    name = "Smaller elements",
    description = "Makes everything in the app smaller, so that more fits on the screen. " +
        "The size can be changed in the options of the patch.",
    default = true
) {
    category("Display")

    compatibleWith(COMPATIBILITY_VIVI)

    extendWith("extensions/extension.mpe")

    val size by intOption(
        key = "size",
        default = 85,
        values = mapOf(
            "95 %" to 95,
            "90 %" to 90,
            "85 %" to 85,
            "80 %" to 80,
            "75 %" to 75,
            "70 %" to 70,
        ),
        title = "Size",
        description = "Size of the elements in percent of the original, from 50 to 100.",
        required = true,
    ) { it != null && it in 50..100 }

    execute {
        val activity = mutableClassDefBy(MAIN_ACTIVITY)
        if (activity.methods.any { it.name == "attachBaseContext" }) {
            throw PatchException("The main activity already has attachBaseContext")
        }

        activity.methods.add(
            ImmutableMethod(
                MAIN_ACTIVITY,
                "attachBaseContext",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", null, null)),
                "V",
                AccessFlags.PROTECTED.value,
                null,
                null,
                // One local register, this and the parameter.
                MutableMethodImplementation(3),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-super { p0, p1 }, ${activity.superclass}->attachBaseContext(Landroid/content/Context;)V
                        const/16 v0, $size
                        invoke-static { p0, p1, v0 }, $EXTENSION_CLASS->apply(Landroid/app/Activity;Landroid/content/Context;I)V
                        return-void
                    """
                )
            }
        )
    }
}
