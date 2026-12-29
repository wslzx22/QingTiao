package net.qingtiao.skip;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import static android.view.ViewGroup.LayoutParams.*;

public final class MoreActivity extends Ui {
    private final Switch[] switches = new Switch[Prefs.EXTRA_KEYS.length];
    private boolean batch;
    private TextView summary, all;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        header("更多广告类型");
        scrolling();
        LinearLayout heading = row();
        summary = text("",14,SUB,false);
        heading.addView(summary,stretch());
        all = text("",14,GREEN,true);
        all.setMinHeight(dp(44));
        pad(all,10,4,4,4);
        touch(all,0,14,v->setAll(Prefs.extras(prefs).size()!=switches.length));
        heading.addView(all);
        add(page,heading,0);

        LinearLayout inline=card();
        item(inline,0,"收起顶栏、底栏和通栏广告",R.drawable.banner,0xffe4f1ff,0xff396abe);
        item(inline,1,"关闭带广告或赞助标识的卡片",R.drawable.feed,MINT,GREEN);
        item(inline,2,"关闭浮窗、浮标和广告气泡",R.drawable.floating,0xfff0ebfe,0xff7552ad);
        add(page,inline,4);

        add(page,section("活动与推广"),19);
        LinearLayout offers=card();
        item(offers,3,"关闭领券和限时促销弹窗",R.drawable.promo,0xffffecdf,0xffb95822);
        item(offers,4,"关闭开通、续费和试用推广",R.drawable.member,0xfffff1d7,0xffa66c0a);
        item(offers,5,"关闭应用和游戏安装推广",R.drawable.install,0xffe7f1ff,0xff4169be);
        item(offers,6,"识别上滑、长按和试玩广告",R.drawable.interactive,MINT,GREEN);
        add(page,offers,10);
        TextView hint=text("仅操作已选应用中能识别的关闭控件。部分横幅只能收起，信息流广告可能会弹出反馈菜单，轻跳不会自动提交反馈。",13,SUB,false);
        hint.setLineSpacing(dp(3),1);pad(hint,3,0,3,0);add(page,hint,14);
        add(page,button("功能自测",DEEP,WHITE,v->go(DemoActivity.class)),16);
        update();
    }
    private void item(LinearLayout group,int index,String desc,int icon,int bg,int color) {
        String key=Prefs.EXTRA_KEYS[index],name=Prefs.label(Prefs.EXTRA_KINDS[index]);
        if(group.getChildCount()>0)line(group,68);
        LinearLayout r=entry(icon,bg,color,name,desc);
        Switch s=toggle(prefs.getBoolean(key,true),name);
        switches[index]=s;
        s.setOnCheckedChangeListener((button,on)->{
            if(batch)return;
            prefs.edit().putBoolean(key,on).apply();
            update();
        });
        r.addView(s);touch(r,0,18,v->s.toggle());add(group,r,0);
    }
    private void update(){
        int n=Prefs.extras(prefs).size();
        summary.setText("已开启 "+n+" / "+switches.length+" 类");
        all.setText(n==switches.length?"全部关闭":"全部开启");
    }
    private void setAll(boolean on) {
        SharedPreferences.Editor edit=prefs.edit();
        batch=true;
        try{
            for(int i=0;i<switches.length;i++){
                switches[i].setChecked(on);
                edit.putBoolean(Prefs.EXTRA_KEYS[i],on);
            }
            edit.apply();
        } finally {batch=false;}
        update();
    }
}
