package net.qingtiao.skip;

import android.content.pm.*;
import android.app.AlertDialog;
import android.provider.Settings;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.text.Collator;
import java.util.*;
import static android.view.ViewGroup.LayoutParams.*;

public final class AppsActivity extends Ui {
    private final ArrayList<App> all=new ArrayList<>(), shown=new ArrayList<>();
    private Set<String> chosen, beforeBulk;
    private TextView count, empty, intro, select, clear, undo;
    private EditText search;
    private Adapter adapter;
    private boolean loaded, searching;
    private static class App {
        String name,pkg;
        ResolveInfo ri;
        Drawable icon;
    }
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        chosen=Prefs.selected(prefs);
        header("生效应用");
        LinearLayout body=col();pad(body,18,0,18,8);
        shell.addView(body,new LinearLayout.LayoutParams(maxWidth(),0,1));
        LinearLayout hint=row();
        intro=text("",14,SUB,false);intro.setLineSpacing(dp(3),1);
        hint.addView(intro,stretch());
        undo=button("撤销",MINT,GREEN,v->{
            if(beforeBulk==null)return;
            chosen=beforeBulk;beforeBulk=null;save();
        });
        hint.addView(undo);add(body,hint,7);
        LinearLayout field=row();pad(field,14,0,10,0);field.setBackground(round(WHITE,15));
        field.addView(image(R.drawable.search,SUB),lp(dp(21),dp(21)));gap(field,10);
        search=new EditText(this);search.setBackground(null);search.setSingleLine(true);
        search.setHint("搜索名称或包名");search.setHintTextColor(0xff788e86);search.setTextSize(15);search.setTextColor(INK);
        search.setMinHeight(dp(50));search.setPadding(0,0,0,0);
        field.addView(search,stretch());add(body,field,14);
        LinearLayout summary=row();
        count=text("",14,GREEN,true);summary.addView(count,stretch());
        select=button("全部勾选",MINT,GREEN,v->confirmSelection());
        clear=button("取消全选",0,SUB,v->clearSelection());
        pad(select,4,6,4,6);pad(clear,4,6,4,6);
        summary.addView(select,stretch());gap(summary,4);summary.addView(clear,stretch());
        add(body,summary,6);
        empty=text("正在读取可选应用…",14,SUB,false);empty.setGravity(Gravity.CENTER);pad(empty,10,18,10,18);add(body,empty,0);
        ListView list=new ListView(this);list.setBackground(round(WHITE,18));list.setClipToOutline(true);
        list.setDividerHeight(0);list.setVerticalScrollBarEnabled(false);
        list.setPadding(0,dp(4),0,dp(4));list.setEmptyView(empty);list.setItemsCanFocus(false);
        adapter=new Adapter();list.setAdapter(adapter);
        list.setOnItemClickListener((parent,view,i,id)->{
            App item=shown.get(i);
            if(!chosen.add(item.pkg)) chosen.remove(item.pkg);
            beforeBulk=null;save();
        });
        list.setOnItemLongClickListener((parent,view,i,id)->{
            App app=shown.get(i);
            new AlertDialog.Builder(this).setTitle(app.name+" · 防摇一摇")
                .setMessage("可在此应用的系统权限中查找「获取设备方向」。如果手机支持，关闭此项可减少摇动触发的广告跳转，也可能影响该应用的体感功能。部分机型需在系统设置中搜索「设备方向」。")
                .setNegativeButton("返回",null)
                .setPositiveButton("打开应用信息",(d,w)->settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,app.pkg))
                .show();
            return true;
        });
        LinearLayout.LayoutParams listParams=new LinearLayout.LayoutParams(MATCH_PARENT,0,1);
        listParams.topMargin=dp(6);body.addView(list,listParams);
        body.setFocusableInTouchMode(true);body.requestFocus();
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){filter();}
            public void afterTextChanged(Editable s){}
        });
        update();
        Set<String> initial=new HashSet<>(chosen);
        new Thread(()->{
            List<App> items=new ArrayList<>();
            for(ResolveInfo info:Prefs.installed(this)){
                App a=new App();a.pkg=info.activityInfo.packageName;a.ri=info;
                try {a.name=info.loadLabel(getPackageManager()).toString();}catch(RuntimeException e){a.name=a.pkg;}
                items.add(a);
            }
            Collator order=Collator.getInstance(Locale.CHINA);
            items.sort((a,c)->{
                boolean first=initial.contains(a.pkg),second=initial.contains(c.pkg);
                return first==second?order.compare(a.name,c.name):first?-1:1;
            });
            runOnUiThread(()->{
                if(isFinishing()||isDestroyed())return;
                all.addAll(items);loaded=true;filter();
            });
        },"AppNames").start();
    }
    private void save(){
        prefs.edit().putStringSet(Prefs.APPS,new HashSet<>(chosen)).apply();
        update();
        adapter.notifyDataSetChanged();
    }
    private void confirmSelection(){
        if(!loaded||shown.isEmpty())return;
        // Keep confirmation scoped to the packages shown when the user tapped.
        Set<String> next=new HashSet<>(chosen);
        for(App app:shown)next.add(app.pkg);
        int added=next.size()-chosen.size();
        if(added==0)return;
        new AlertDialog.Builder(this)
            .setTitle(searching?"勾选全部搜索结果？":"勾选全部可选应用？")
            .setMessage("将新增 "+added+" 个生效应用。"+(searching?"其他应用保持原来的选择。":"新安装的应用仍需手动勾选。")
                +"\n\n开启无障碍服务后，轻跳可读取这些应用的界面并自动点击。部分敏感应用可能未被过滤，请核对后再继续。")
            .setNegativeButton("取消",null)
            .setPositiveButton("全部勾选",(d,w)->applyBulk(next)).show();
    }
    private void clearSelection(){
        if(!loaded||shown.isEmpty())return;
        Set<String> next=new HashSet<>();
        if(searching){
            next.addAll(chosen);
            for(App app:shown)next.remove(app.pkg);
        }
        applyBulk(next);
    }
    private void applyBulk(Set<String> next){
        beforeBulk=chosen;chosen=next;save();
    }
    private void update(){
        int n=0;
        for(App app:shown)if(chosen.contains(app.pkg))n++;
        count.setText(searching?"已选 "+n+" / "+shown.size():"已选 "+chosen.size()+" 个");
        select.setText(searching?"全选结果":"全部勾选");
        select.setEnabled(loaded&&n<shown.size());
        clear.setEnabled(loaded&&!shown.isEmpty()&&(searching?n>0:!chosen.isEmpty()));
        select.setAlpha(select.isEnabled()?1f:.45f);
        clear.setAlpha(clear.isEnabled()?1f:.45f);
        undo.setVisibility(beforeBulk==null?View.GONE:View.VISIBLE);
        if(beforeBulk!=null){
            int change=chosen.size()-beforeBulk.size();
            intro.setText((searching?"仅对搜索结果操作，":"")+(change>0?"已新增 ":"已取消勾选 ")+Math.abs(change)+" 个应用。");
        }else{
            intro.setText(searching?"全部勾选和取消全选仅作用于当前搜索结果，其他应用保持原来的选择。"
                :"初次使用会预选部分常用应用，勾选后立即生效。长按应用可查看防摇一摇设置。已排除部分系统和支付应用。");
        }
    }
    private void filter(){
        String key=search.getText().toString().trim().toLowerCase(Locale.ROOT);
        searching=!key.isEmpty();beforeBulk=null;
        shown.clear();
        for(App a:all) if(a.name.toLowerCase(Locale.ROOT).contains(key)||a.pkg.toLowerCase(Locale.ROOT).contains(key))shown.add(a);
        if(loaded)empty.setText(all.isEmpty()?"没有找到可选应用。请检查系统是否允许读取应用列表。":"没有匹配的应用");
        update();
        adapter.notifyDataSetChanged();
    }
    private final class Adapter extends BaseAdapter {
        public int getCount(){return shown.size();}
        public Object getItem(int i){return shown.get(i);}
        public long getItemId(int i){return i;}
        public View getView(int i,View old,ViewGroup parent){
            App a=shown.get(i);
            LinearLayout r=row();pad(r,14,12,14,12);r.setMinimumHeight(dp(68));
            ImageView icon=new ImageView(AppsActivity.this);
            if(a.icon==null)try{a.icon=a.ri.loadIcon(getPackageManager());}catch(RuntimeException ignored){}
            icon.setImageDrawable(a.icon);r.addView(icon,lp(dp(40),dp(40)));gap(r,13);
            LinearLayout labels=titles(a.name,a.pkg);
            for(int j=0;j<labels.getChildCount();j++)ellipsize((TextView)labels.getChildAt(j));
            r.addView(labels,stretch());gap(r,6);
            CheckBox on=new CheckBox(AppsActivity.this);on.setChecked(chosen.contains(a.pkg));
            on.setClickable(false);on.setFocusable(false);r.addView(on);
            return r;
        }
    }
}
