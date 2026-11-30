package dev.operit.expressivesearch;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;
import de.robv.android.xposed.XSharedPreferences;

final class HomeGroups {
 final Activity a; final XSharedPreferences prefs;
 ScrollView surface; LinearLayout body; View source; String stamp=""; int accessibility;
 HomeGroups(Activity a,XSharedPreferences p){this.a=a;prefs=p;}
 int d(int x){return Math.round(x*a.getResources().getDisplayMetrics().density);}
 int id(String s){return a.getResources().getIdentifier(s,"id",Options.TARGET);}
 int color(int l,int n){return a.getColor((a.getResources().getConfiguration().uiMode&48)==32?n:l);}
 int role(String key,int fallback){
   String mode=(a.getResources().getConfiguration().uiMode&48)==32?"_dark":"_light";
   int res=a.getResources().getIdentifier("system_"+key+mode,"color","android");return res==0?fallback:a.getColor(res);
 }
 TextView label(String s,int sp,boolean bold){TextView t=new TextView(a);t.setText(s);t.setTextSize(sp);t.setTextColor(color(android.R.color.system_neutral1_900,android.R.color.system_neutral1_50));t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));t.setGravity(Gravity.CENTER_VERTICAL);return t;}
 static class Item {View target; String text; Drawable image; Item(View v,String s,Drawable i){target=v;text=s;image=i;}}
 void collect(View v,int group,List<Item> rows){if(v.getVisibility()!=View.VISIBLE||rows.size()>=12)return;
 if(group==2 && v.getId()==id("app_container")){
   TextView t=v.findViewById(id("app_name"));
   if(t!=null && rows.size()<8){Item it=resolveApp(t.getText().toString().trim());if(it!=null&&!rows.contains(it))rows.add(it);}return;}
 if(group!=2&&v instanceof TextView){TextView t=(TextView)v;String s=t.getText().toString().trim();View target=v;while(!target.isClickable()&&target.getParent() instanceof View && target!=source)target=(View)target.getParent();if(target!=source&&target.isClickable()&&s.length()>1&&!s.matches("[0-9.万亿+]+")&&rows.stream().noneMatch(x->x.target==targetFinal(v)))rows.add(new Item(target,s,null));return;}
 if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int j=0;j<g.getChildCount();j++)collect(g.getChildAt(j),group,rows);}}
 final Map<String,Item> apps=new HashMap<>(); boolean indexed;
 Item resolveApp(String name){
   if(!indexed){indexed=true;
     android.content.pm.LauncherApps launcher=a.getSystemService(android.content.pm.LauncherApps.class);
     try {for(android.content.pm.LauncherActivityInfo info:launcher.getActivityList(null,android.os.Process.myUserHandle())){
       String title=info.getLabel().toString().trim();
       if(apps.containsKey(title)){apps.put(title,null);continue;}
       View action=new View(a); action.setOnClickListener(v->{try{launcher.startMainActivity(info.getComponentName(),info.getUser(),null,null);}catch(RuntimeException ignored){}});
       apps.put(title,new Item(action,title,info.getBadgedIcon(0)));
     }}catch(RuntimeException ignored){} }
   return apps.get(name);
 }
 View styledWrapper;
 void styleBar(){
   View wrapper=a.findViewById(id("search_box_wrapper"));
   if(wrapper==null||!(wrapper.getParent() instanceof ViewGroup))return;
   ViewGroup bar=(ViewGroup)wrapper.getParent();
   int ink=role("on_secondary_container",color(android.R.color.system_accent2_900,android.R.color.system_accent2_100));
   int hint=ink;
   if(styledWrapper!=wrapper){styledWrapper=wrapper;
     GradientDrawable pill=new GradientDrawable();pill.setCornerRadius(d(28));pill.setColor(role("secondary_container",color(android.R.color.system_accent2_100,android.R.color.system_accent2_800)));
     bar.setBackground(new InsetDrawable(pill,d(10),0,d(10),0));
   }
   wrapper.setAlpha(0f);
   for(String key:new String[]{"search_box_layout","right_views_layout","main_action_container","search_box","tv_search_box","id_main_action","iv_search_icon","iv_first_icon","iv_second_icon"}){
     View v=bar.findViewById(id(key));if(v==null)continue;
     if(v.getBackground()!=null)v.setBackground(null);
     if(v instanceof TextView){TextView t=(TextView)v;t.setTextColor(ink);t.setHintTextColor(hint);}
     if(v instanceof ImageView)((ImageView)v).setColorFilter(ink);
   }
 }
 View targetFinal(View v){while(!v.isClickable()&&v.getParent() instanceof View&&v!=source)v=(View)v.getParent();return v;}
 void restore(){if(surface!=null&&surface.getParent() instanceof ViewGroup)((ViewGroup)surface.getParent()).removeView(surface);if(source!=null){source.setAlpha(1);source.setImportantForAccessibility(accessibility);}surface=null;source=null;stamp="";}
 void render(){View host=a.findViewById(id("sv_frame"));ViewGroup cards=a.findViewById(id("card_container"));if(host==null||cards==null||!(host.getParent() instanceof FrameLayout)||!host.isShown()||!prefs.getBoolean("style",true)){if(surface!=null)restore();return;}if(source!=null&&source!=host)restore();
 styleBar(); FrameLayout parent=(FrameLayout)host.getParent();if(surface==null){source=host;accessibility=host.getImportantForAccessibility();surface=new ScrollView(a);surface.setContentDescription("全局搜索首页");surface.setFillViewport(true);surface.setVerticalScrollBarEnabled(false);surface.setBackgroundColor(color(android.R.color.system_neutral1_10,android.R.color.system_neutral1_900));body=new LinearLayout(a);body.setGravity(Gravity.CENTER_HORIZONTAL);body.setOrientation(1);body.setPadding(d(22),d(24),d(22),d(40));surface.addView(body);parent.addView(surface,parent.indexOfChild(host)+1,new FrameLayout.LayoutParams(-1,-1));host.setAlpha(0);host.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);}
 Map<Integer,List<Item>> groups=new LinkedHashMap<>();for(int g:new int[]{2,5,1,3,4})groups.put(g,new ArrayList<>());
 for(int i=0;i<cards.getChildCount();i++){View v=cards.getChildAt(i);String k=v.getClass().getSimpleName().toLowerCase(Locale.ROOT);int g=k.contains("appsuggest")?2:k.contains("hot")?4:k.contains("history")?5:k.contains("recommend")?3:1;if(prefs.getBoolean(Options.KEYS[g],true))collect(v,g,groups.get(g));}
 StringBuilder b=new StringBuilder("home").append(role("primary",0));for(int g:groups.keySet())for(Item it:groups.get(g))b.append(g).append(it.text).append(System.identityHashCode(it.target)).append(System.identityHashCode(it.image));String key=b.toString();if(key.equals(stamp))return;stamp=key;body.removeAllViews();
 for(int g:groups.keySet()){List<Item> items=groups.get(g);if(items.isEmpty())continue;LinearLayout section=new LinearLayout(a);section.setOrientation(1);int w=Math.min(d(480),Math.max(d(180),host.getWidth()-d(44)));body.addView(section,new LinearLayout.LayoutParams(w,-2));TextView h=label(new String[]{"","搜索建议","推荐应用","推荐搜索","热榜","历史记录"}[g],16,true);h.setTextColor(role("primary",color(android.R.color.system_accent1_700,android.R.color.system_accent1_200)));h.setPadding(0,d(12),0,d(8));section.addView(h);LinearLayout row=null;
 for(int j=0;j<items.size();j++){Item it=items.get(j);if(g==2){if(j%4==0){row=new LinearLayout(a);section.addView(row);}LinearLayout tile=new LinearLayout(a);tile.setOrientation(1);tile.setGravity(Gravity.CENTER);row.addView(tile,new LinearLayout.LayoutParams(w/4,d(76)));ImageView icon=new ImageView(a);Drawable.ConstantState st=it.image.getConstantState();if(st!=null)icon.setImageDrawable(st.newDrawable(a.getResources()).mutate());tile.addView(icon,new LinearLayout.LayoutParams(d(44),d(44)));TextView t=label(it.text,12,false);t.setGravity(Gravity.CENTER);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(d(2),d(4),d(2),0);tile.addView(t);activate(tile,it);}else{TextView t=label(it.text,16,false);t.setMaxLines(2);t.setEllipsize(TextUtils.TruncateAt.END);t.setPadding(0,d(10),0,d(10));t.setMinHeight(d(50));section.addView(t,new LinearLayout.LayoutParams(-1,-2));activate(t,it);if(j+1<items.size()){View line=new View(a);line.setBackgroundColor(color(android.R.color.system_neutral2_200,android.R.color.system_neutral2_700));section.addView(line,new LinearLayout.LayoutParams(-1,1));}}}}
 if(body.getChildCount()==0)body.addView(label("暂无建议",16,false));}
 void activate(View v,Item it){v.setForeground(new RippleDrawable(ColorStateList.valueOf(0x22777777),null,null));v.setOnClickListener(x->{if(it.target.isAttachedToWindow()||apps.containsValue(it))it.target.performClick();});if(it.target.isLongClickable())v.setOnLongClickListener(x->it.target.performLongClick());}
}
