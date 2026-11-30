package dev.operit.expressivesearch;

import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.widget.EditText;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class Main implements IXposedHookLoadPackage {
    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam pkg) {
        if (!Options.TARGET.equals(pkg.packageName) || !Options.TARGET.equals(pkg.processName)) return;
        XSharedPreferences prefs = new XSharedPreferences("dev.operit.expressivesearch", Options.FILE);
        XposedHelpers.findAndHookMethod(android.app.Activity.class, "onPostResume", new XC_MethodHook() {
            final java.util.WeakHashMap<android.app.Activity, Boolean> registered = new java.util.WeakHashMap<>();
            @Override protected void afterHookedMethod(MethodHookParam p) {
                android.app.Activity a=(android.app.Activity)p.thisObject;
                if(!a.getClass().getName().equals("com.heytap.quicksearchbox.ui.activity.SearchHomeActivity")) return;
                prefs.reload();
                if(registered.put(a,true)!=null) return;
                View root=a.getWindow().getDecorView(); HomeGroups groups=new HomeGroups(a,prefs);
                root.getViewTreeObserver().addOnGlobalLayoutListener(groups::render);
                root.post(groups::render);
            }
        });
        XposedHelpers.findAndHookMethod(LayoutInflater.class, "inflate", int.class,
                ViewGroup.class, boolean.class, new XC_MethodHook() {
            @Override protected void beforeHookedMethod(MethodHookParam p) {
                LayoutInflater inflater = (LayoutInflater) p.thisObject;
                try {
                    Resources res = inflater.getContext().getResources();
                    int id = (Integer) p.args[0];
                    if (!Options.TARGET.equals(res.getResourcePackageName(id))) return;
                    int group = Options.group(res.getResourceEntryName(id));
                    if (group < 0) return;
                    p.setObjectExtra("expressive.group", group);
                    ViewGroup parent = (ViewGroup) p.args[1];
                    if (parent != null && (Boolean) p.args[2]) {
                        p.setObjectExtra("expressive.first", parent.getChildCount());
                    }
                } catch (Resources.NotFoundException ignored) { }
            }

            @Override protected void afterHookedMethod(MethodHookParam p) {
                Object value = p.getObjectExtra("expressive.group");
                if (!(value instanceof Integer) || p.hasThrowable() || !(p.getResult() instanceof View)) return;
                int group = (Integer) value;
                boolean visible = group == 0 || group == 6 || prefs.getBoolean(Options.KEYS[group], true);
                boolean styled = prefs.getBoolean(Options.KEYS[0], true);
                View result = (View) p.getResult();
                Object start = p.getObjectExtra("expressive.first");
                if (start instanceof Integer && result == p.args[1] && result instanceof ViewGroup) {
                    ViewGroup parent = (ViewGroup) result;
                    for (int i = (Integer) start; i < parent.getChildCount(); i++) {
                        apply(parent.getChildAt(i), group, visible, styled);
                    }
                } else {
                    apply(result, group, visible, styled);
                }
            }
        });
    }

    private static void apply(View view, int group, boolean visible, boolean styled) {
        if (group == 6) {
            if (styled) {
                Resources res = view.getResources();
                boolean dark = (res.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                        == Configuration.UI_MODE_NIGHT_YES;
                replaceBackground(view, new ColorDrawable(res.getColor(dark
                        ? android.R.color.system_neutral1_900
                        : android.R.color.system_neutral1_10, view.getContext().getTheme())));
            }
            return;
        }
        if (!visible) {
            view.setVisibility(View.GONE);
            return;
        }
        if (!styled) return;
        Resources res = view.getResources();
        boolean night = (res.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int colorId = group == 0
                ? (night ? android.R.color.system_neutral2_800 : android.R.color.system_neutral2_100)
                : (night ? android.R.color.system_neutral2_800 : android.R.color.system_neutral2_50);
        int color = res.getColor(colorId, view.getContext().getTheme());
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius((group == 0 ? 32 : 20) * res.getDisplayMetrics().density);
        Drawable background = view.isClickable() && view.getForeground() == null
                ? new RippleDrawable(ColorStateList.valueOf(night ? 0x26ffffff : 0x22000000), shape, null)
                : shape;
        replaceBackground(view, background);
        if (group == 0) styleInput(view, night);
    }

    private static void styleInput(View view, boolean dark) {
        if (view instanceof EditText) {
            EditText input = (EditText) view;
            Resources res = input.getResources();
            input.setTextColor(res.getColor(dark ? android.R.color.system_neutral1_50
                    : android.R.color.system_neutral1_900, input.getContext().getTheme()));
            input.setHintTextColor(res.getColor(dark ? android.R.color.system_neutral2_200
                    : android.R.color.system_neutral2_700, input.getContext().getTheme()));
            input.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        } else if (view instanceof ViewGroup) {
            ViewGroup container = (ViewGroup) view;
            for (int i = 0; i < container.getChildCount(); i++) styleInput(container.getChildAt(i), dark);
        }
    }

    private static void replaceBackground(View view, Drawable background) {
        int start = view.getPaddingStart(), top = view.getPaddingTop();
        int end = view.getPaddingEnd(), bottom = view.getPaddingBottom();
        view.setBackgroundTintList(null);
        view.setBackground(background);
        view.setPaddingRelative(start, top, end, bottom);
    }
}