package dev.operit.expressivesearch;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public final class SettingsActivity extends Activity {
    private static final String[] LABELS = {
            "Material Expressive 外观", "搜索建议", "推荐应用", "推荐搜索词", "热榜", "历史记录"
    };

    @Override @SuppressWarnings("deprecation") protected void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(12), dp(20), dp(24));
        scroll.addView(page);
        setContentView(scroll);
        SharedPreferences prefs;
        try {
            prefs = getSharedPreferences(Options.FILE, Context.MODE_WORLD_READABLE);
        } catch (SecurityException e) {
            TextView error = new TextView(this);
            error.setText("设置不可用：请先在 LSPosed 启用 Expressive Search，再重新打开此应用。");
            page.addView(error);
            return;
        }
        for (int i = 0; i < LABELS.length; i++) {
            if (i == 1) {
                TextView title = new TextView(this);
                title.setText("展示内容");
                title.setTextSize(14);
                title.setPadding(0, dp(20), 0, dp(4));
                page.addView(title);
            }
            String key = Options.KEYS[i];
            Switch toggle = new Switch(this);
            toggle.setText(LABELS[i]);
            toggle.setTextSize(16);
            toggle.setMinHeight(dp(56));
            toggle.setSwitchPadding(dp(16));
            toggle.setChecked(prefs.getBoolean(key, true));
            toggle.setOnCheckedChangeListener((button, checked) -> {
                prefs.edit().putBoolean(key, checked).apply();
                Toast.makeText(this, "重启全局搜索进程后生效", Toast.LENGTH_SHORT).show();
            });
            page.addView(toggle, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}