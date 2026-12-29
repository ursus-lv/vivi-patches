package app.ursus.extension.vivi;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;

@SuppressWarnings("unused")
public final class ScreenScale {

    private ScreenScale() {
    }

    /**
     * Gives the activity a lower or higher screen density than the phone has. Flutter takes the density
     * of the activity as its scale, so everything in the app is drawn smaller or larger.
     *
     * Must be called from attachBaseContext, before anything uses the resources of the activity.
     */
    public static void apply(Activity activity, Context base, int percent) {
        int density = base.getResources().getConfiguration().densityDpi;
        if (density == Configuration.DENSITY_DPI_UNDEFINED) return;

        Configuration override = new Configuration();
        // 0 keeps the font size that is set on the phone.
        override.fontScale = 0;
        override.densityDpi = Math.round(density * percent / 100f);
        activity.applyOverrideConfiguration(override);
    }
}
