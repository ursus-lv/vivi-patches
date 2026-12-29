package app.ursus.patches.vivi

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_VIVI = Compatibility(
    name = "Vivi Latvija",
    packageName = "com.pv.vivi",
    // Google Play delivers the app as split APKs.
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xF7B500,
    targets = listOf(AppTarget(version = "1.0.127"))
)
