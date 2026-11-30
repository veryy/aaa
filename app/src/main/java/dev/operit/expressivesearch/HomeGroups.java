package dev.operit.expressivesearch;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import java.util.ArrayList;
import java.util.WeakHashMap;
import de.robv.android.xposed.XSharedPreferences;

final class HomeGroups {
    final Activity page;
    final XSharedPreferences prefs;
    final WeakHashMap<View, Button> headings = new WeakHashMap<>();
    final WeakHashMap<View, Boolean> collapsed = new WeakHashMap<>();
    HomeGroups(Activity page, XSharedPreferences prefs) { this.page = page; this.prefs = prefs; }
    int dp(int n) { return Math.round(n * page.getResources().getDisplayMetrics().density); }
    String name(View v) {
        try { return page.getResources().getResourceEntryName(v.getId()); }
        catch (android.content.res.Resources.NotFoundException e) { return ""; }
    }
    int classify(View v) {
        String s = (name(v) + " " + v.getClass().getSimpleName()).toLowerCase(java.util.Locale.ROOT);
        if (s.contains("appsuggest") || s.contains("recommend_app")) return 2;
        if (s.contains("history")) return 5;
        if (s.contains("hotword") || s.contains("hot_word") || s.contains("hotsearch")) return 4;
        if (s.contains("recommendsearch") || s.contains("recommend_search")) return 3;
        return -1;
    }
    void render() {
        int id = page.getResources().getIdentifier("card_container", "id", Options.TARGET);
        View container = page.findViewById(id);
        if (!(container instanceof LinearLayout)) return;
        LinearLayout list = (LinearLayout) container;
        ArrayList<View> cards = new ArrayList<>();
        for (int i=0; i<list.getChildCount(); i++) cards.add(list.getChildAt(i));
        for (View card : cards) {
            int group = classify(card);
            if (group < 0) continue;
            boolean enabled = prefs.getBoolean(Options.KEYS[group], true);
            Button header = headings.get(card);
            if (!enabled) { card.setVisibility(View.GONE); if(header!=null) header.setVisibility(View.GONE); continue; }
            if (!prefs.getBoolean("style", true)) continue;
            if (header == null && card.getVisibility() == View.VISIBLE) {
                String label = new String[]{"", "", "推荐应用", "推荐搜索词", "热榜", "搜索历史"}[group];
                header = new Button(page); Button button = header;
                button.setAllCaps(false); button.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
                button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL)); button.setTextSize(20);
                boolean dark = (page.getResources().getConfiguration().uiMode & 48) == 32;
                int fill = page.getColor(dark ? android.R.color.system_accent2_800 : android.R.color.system_accent2_100);
                button.setTextColor(page.getColor(dark ? android.R.color.system_neutral1_50 : android.R.color.system_neutral1_900));
                GradientDrawable surface=new GradientDrawable(); surface.setColor(fill);
                float r=dp(26), s=dp(8); surface.setCornerRadii(new float[]{r,r,r,r,s,s,s,s});
                button.setBackgroundTintList(null); button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22777777),surface,null));
                button.setPaddingRelative(dp(20),0,dp(16),0); button.setText(label+"  ▾"); button.setStateDescription("已展开");
                button.setOnClickListener(v->{ boolean hide=!Boolean.TRUE.equals(collapsed.get(card)); collapsed.put(card,hide); card.setVisibility(hide?View.GONE:View.VISIBLE); button.setText(label+(hide?"  ▸":"  ▾")); button.setStateDescription(hide?"已折叠":"已展开"); });
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(14); lp.bottomMargin=dp(2); button.setMinHeight(dp(56));
                headings.put(card,button); list.addView(button,list.indexOfChild(card),lp);
                int titleId=page.getResources().getIdentifier("title_layout","id", Options.TARGET);
                View title=card.findViewById(titleId); if(title instanceof ViewGroup) { // Keep the host's action buttons accessible.
                    for(int i=0;i<((ViewGroup)title).getChildCount();i++){View child=((ViewGroup)title).getChildAt(i); if(child instanceof android.widget.TextView && !child.isClickable()) child.setVisibility(View.GONE);}
                }
            }
        }
        for (Button b : new ArrayList<>(headings.values())) { if(b!=null && b.getParent()==list && !hasCard(list,b)) list.removeView(b); }
    }
    boolean hasCard(ViewGroup list, Button button) { for(View card:headings.keySet()) if(card!=null && card.getParent()==list && headings.get(card)==button) return true; return false; }
}
