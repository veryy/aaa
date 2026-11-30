package dev.operit.searchstable;
import android.app.Activity;
import android.os.Looper;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.*;
import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class Main implements IXposedHookLoadPackage {
  static final String HOST="com.heytap.quicksearchbox";
  WeakReference<Activity> home=new WeakReference<>(null);
  final WeakHashMap<Object,List<String>> orders=new WeakHashMap<>();
  boolean seen;
  public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p){
    if(!HOST.equals(p.packageName)||!HOST.equals(p.processName))return;
    XposedHelpers.findAndHookMethod(Activity.class,"onResume",new XC_MethodHook(){protected void beforeHookedMethod(MethodHookParam m){Activity a=(Activity)m.thisObject;if(a.getClass().getName().equals(HOST+".ui.activity.SearchHomeActivity")){home=new WeakReference<>(a);orders.clear();}}});
    XposedHelpers.findAndHookMethod(Activity.class,"onPause",new XC_MethodHook(){protected void beforeHookedMethod(MethodHookParam m){if(m.thisObject==home.get()){home.clear();orders.clear();}}});
    XposedHelpers.findAndHookMethod(HOST+".adapter.NewRecommendAppAdapter",p.classLoader,"Q",String.class,int.class,int.class,List.class,new XC_MethodHook(){protected void beforeHookedMethod(MethodHookParam m){
      Activity a=home.get();if(a==null||Looper.myLooper()!=Looper.getMainLooper())return;
      TextView q=a.findViewById(a.getResources().getIdentifier("search_box","id",HOST));
      if(q==null||q.length()!=0){orders.remove(m.thisObject);return;}
      if(!(m.args[3] instanceof List))return;
      try{LinkedHashMap<String,Object> rows=new LinkedHashMap<>();
        for(Object item:(List<?>)m.args[3]){String k=key(item);if(k==null||rows.put(k,item)!=null){orders.remove(m.thisObject);return;}}
        List<String> incoming=new ArrayList<>(rows.keySet()),old=orders.get(m.thisObject),next=new ArrayList<>();
        if(old!=null)for(String k:old)if(rows.containsKey(k))next.add(k);
        for(String k:incoming)if(!next.contains(k))next.add(k);
        orders.put(m.thisObject,next);
        if(!incoming.equals(next)){List<Object> sorted=new ArrayList<>();for(String k:next)sorted.add(rows.get(k));m.args[3]=sorted;}
        if(!seen&&!next.isEmpty()){seen=true;XposedBridge.log("SearchStable 0.5: accepted count="+next.size());}
      }catch(ReflectiveOperationException|RuntimeException ex){orders.remove(m.thisObject);}
    }});
    XposedBridge.log("SearchStable 0.5: submit hook ready");
  }
  String key(Object row)throws ReflectiveOperationException {
    if(row==null)return null;Class<?> c=row.getClass();Object pkg=c.getMethod("getPackageName").invoke(row);
    if(!(pkg instanceof String)||((String)pkg).isEmpty())return null;
    StringBuilder k=new StringBuilder((String)pkg);for(String n:new String[]{"getUserId","getComponentName","getActivityName"})try{k.append('|').append(c.getMethod(n).invoke(row));}catch(NoSuchMethodException ignored){}
    return k.toString();
  }
}
