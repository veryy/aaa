package dev.operit.expressivesearch;

import android.app.Activity;
import android.content.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public final class SettingsActivity extends Activity {
    private final String[] labels={"Expressive 外观","搜索建议","推荐应用","推荐词","热榜","历史记录"};
    private final String[] examples={"","附近的咖啡店","相机    ·    相册    ·    日历","周末去哪儿","今日热榜","天气"};
    private SharedPreferences prefs;
    private final boolean[] enabled=new boolean[6];
    private LinearLayout page,preview;
    private int ink,paper,accent,panel;
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private TextView text(String s,int size,boolean medium){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(ink);if(medium)v.setTypeface(Typeface.create("sans-serif-medium",0));return v;}
    private void pad(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
    private GradientDrawable shape(int c,int r){GradientDrawable bg=new GradientDrawable();bg.setColor(c);bg.setCornerRadius(dp(r));return bg;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    @Override @SuppressWarnings("deprecation") protected void onCreate(Bundle state){
        super.onCreate(state);if(getActionBar()!=null)getActionBar().hide();
        boolean dark=(getResources().getConfiguration().uiMode&48)==32;
        ink=dark?0xfff2f1eb:0xff202521;paper=dark?0xff151916:0xfffafbf7;
        accent=dark?0xffa8dab6:0xff205c42;panel=dark?0xff253a30:0xffdfefe2;
        if(android.os.Build.VERSION.SDK_INT>=31){accent=getColor(dark?android.R.color.system_accent1_200:android.R.color.system_accent1_700);panel=getColor(dark?android.R.color.system_accent2_800:android.R.color.system_accent2_100);}
        getWindow().setStatusBarColor(paper);getWindow().setNavigationBarColor(paper);
        if(!dark)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        try{prefs=getSharedPreferences(Options.FILE,Context.MODE_WORLD_READABLE);}catch(SecurityException ignored){}
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(paper);scroll.setFillViewport(true);page=column();pad(page,20,18);scroll.addView(page);setContentView(scroll);
        TextView title=text("Experience",34,true);title.setAccessibilityHeading(true);page.addView(title);
        TextView caption=text("全局搜索 · 示例预览",14,false);caption.setTextColor(accent);pad(caption,0,6);page.addView(caption);
        preview=column();pad(preview,16,14);preview.setBackground(shape(panel,24));page.addView(preview);
        Button launch=new Button(this);launch.setText("打开全局搜索  ↗");launch.setAllCaps(false);launch.setTextColor(dark?0xff132319:0xffffffff);launch.setBackground(shape(accent,24));LinearLayout.LayoutParams action=new LinearLayout.LayoutParams(-1,-2);action.topMargin=dp(10);page.addView(launch,action);
        launch.setOnClickListener(v->{try{startActivity(new Intent("android.search.action.GLOBAL_SEARCH").setClassName(Options.TARGET,"com.heytap.quicksearchbox.ui.activity.SearchHomeActivity"));}catch(RuntimeException e){Toast.makeText(this,"未能打开全局搜索",Toast.LENGTH_SHORT).show();}});
        TextView heading=text("显示设置",20,true);pad(heading,0,14);page.addView(heading);
        if(prefs==null)page.addView(text("仅预览：启用模块后重新打开即可保存。",14,false));
        for(int i=0;i<labels.length;i++){final int index=i;enabled[i]=prefs==null||prefs.getBoolean(Options.KEYS[i],true);Switch toggle=new Switch(this);toggle.setText(labels[i]);toggle.setTextColor(ink);toggle.setTextSize(16);toggle.setMinHeight(dp(52));toggle.setChecked(enabled[i]);page.addView(toggle);toggle.setOnCheckedChangeListener((b,on)->{enabled[index]=on;if(prefs!=null)prefs.edit().putBoolean(Options.KEYS[index],on).apply();render();});}
        render();
    }
    private void render(){preview.removeAllViews();TextView search=text("搜索",17,true);pad(search,16,10);search.setBackground(shape(paper,enabled[0]?28:4));preview.addView(search);int count=0;
        for(int i:new int[]{2,1,3,4,5})if(enabled[i]){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);pad(row,2,5);TextView left=text(labels[i],12,true);left.setTextColor(accent);row.addView(left,new LinearLayout.LayoutParams(dp(66),-2));row.addView(text(examples[i],14,false),new LinearLayout.LayoutParams(0,-2,1));preview.addView(row);count++;}
        if(count==0){TextView empty=text("暂无展示项",14,false);pad(empty,2,10);preview.addView(empty);}
    }
}