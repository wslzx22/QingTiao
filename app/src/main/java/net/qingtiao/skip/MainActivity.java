package net.qingtiao.skip;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
import static android.view.ViewGroup.LayoutParams.*;

public final class MainActivity extends Ui {
    private boolean previous;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final Runnable sync=new Runnable(){
        public void run(){
            if(previous!=SkipService.connected) render();
            ui.postDelayed(this,1000);
        }
    };
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Prefs.seed(this);
        scrolling();
    }
    @Override protected void onResume() {
        super.onResume();
        render();ui.postDelayed(sync,500);
    }
    @Override protected void onPause() {
        ui.removeCallbacks(sync);
        super.onPause();
    }
    private void render(){
        int offset=scroll.getScrollY();
        previous=SkipService.connected;
        page.removeAllViews();
        LinearLayout head=row();pad(head,1,13,0,12);
        head.addView(image(R.drawable.icon,0),lp(dp(35),dp(35)));gap(head,10);
        head.addView(text("轻跳",25,INK,true),stretch());
        LinearLayout help=row();pad(help,10,8,3,8); help.setMinimumHeight(dp(44));
        help.addView(image(R.drawable.help,SUB),lp(dp(19),dp(19)));gap(help,5);
        help.addView(text("使用帮助",14,SUB,false));
        touch(help,0,14,v->go(GuideActivity.class));
        head.addView(help);add(page,head,0);

        int count=Prefs.selected(prefs).size();
        add(page,hero(count),0);
        LinearLayout settings=card();
        LinearLayout apps=entry(R.drawable.apps,MINT,GREEN,"生效应用",null);
        apps.addView(text(count==0 ? "选择应用" : "已选 "+count+" 个",14,GREEN,true));gap(apps,2);
        link(apps,v->go(AppsActivity.class));add(settings,apps,0);
        line(settings,68);
        LinearLayout extras=entry(R.drawable.extra,0xffe5f3f7,0xff187091,"更多广告类型","横幅、信息流、优惠券等");
        TextView badge=text(Prefs.extras(prefs).size()+" / "+Prefs.EXTRA_KEYS.length+" 已开",12,GREEN,true);
        badge.setBackground(round(MINT,12));pad(badge,8,4,8,4);extras.addView(badge);gap(extras,2);
        link(extras,v->go(MoreActivity.class));add(settings,extras,0);
        add(page,settings,12);
        LinearLayout titleBar=row();
        titleBar.addView(section("跳过规则"),stretch());
        TextView self=text("功能自测",14,GREEN,true);
        self.setMinHeight(dp(42));pad(self,9,6,5,6);touch(self,0,14,v->go(DemoActivity.class));
        titleBar.addView(self);add(page,titleBar,8);
        LinearLayout rules=card();
        Rules.RewardMode mode=Prefs.rewardMode(prefs);
        String summary=mode==Rules.RewardMode.AFTER?"等到页面提示已获奖":mode==Rules.RewardMode.EARLY?"可能自动放弃奖励":"看广告得奖励时如何处理";
        LinearLayout reward=entry(R.drawable.gift,0xfff5eaff,0xff8852ae,"激励视频",summary);
        reward.addView(text(rewardTitle(mode),13,mode==Rules.RewardMode.EARLY?0xffa74512:GREEN,true));
        link(reward,v->rewardOptions());add(rules,reward,0);line(rules,68);
        rule(rules,Prefs.VIDEO,Rules.Kind.VIDEO,"关闭贴片、插屏和广告结束页",R.drawable.video,0xffe1f1f9,0xff226c9b);
        line(rules,68);
        rule(rules,Prefs.SPLASH,Rules.Kind.SPLASH,"识别跳过按钮与倒计时",R.drawable.splash,0xffe1f5eb,0xff138960);
        line(rules,68);
        rule(rules,Prefs.POPUP,Rules.Kind.POPUP,"点击标明「关闭广告」的按钮",R.drawable.pop,0xffeaf0ff,0xff466cc4);
        line(rules,68);
        rule(rules,Prefs.SHAKE,Rules.Kind.SHAKE,"识别摇动、扭动提示并尝试关闭",R.drawable.motion,0xfffff0db,0xffb66317);
        add(page,rules,2);

        LinearLayout tools=card();
        LinearLayout recent=entry(R.drawable.history,0xffeef2f1,0xff49625b,"本机记录",null);
        recent.addView(text("已点击 "+prefs.getLong(Prefs.TOTAL,0)+" 次",13,SUB,false));gap(recent,2);
        link(recent,v->history());add(tools,recent,0);
        add(page,tools,16);
        LinearLayout privacy=row();privacy.setGravity(Gravity.CENTER);
        privacy.addView(image(R.drawable.lock,0xff668078),lp(dp(15),dp(15)));gap(privacy,5);
        privacy.addView(text("仅在本机处理  ·  无需联网",12,SUB,false));add(page,privacy,19);
        scroll.post(()->scroll.scrollTo(0,offset));
    }
    private String rewardTitle(Rules.RewardMode mode) {
        switch(mode) {
            case AFTER: return "获奖后关闭";
            case EARLY: return "尽早退出";
            default: return "不处理";
        }
    }
    private void rewardOptions() {
        LinearLayout body=col();pad(body,18,18,18,10);
        LinearLayout title=row();
        title.addView(badge(R.drawable.gift,0xfff5eaff,0xff8852ae),lp(dp(38),dp(38)));
        gap(title,10);title.addView(text("激励视频",20,INK,true));add(body,title,0);
        TextView note=text("所选模式适用于全部生效应用。奖励由原应用决定。",14,SUB,false);
        note.setLineSpacing(dp(3),1);add(body,note,12);
        ScrollView container=new ScrollView(this);container.addView(body);
        AlertDialog dialog=new AlertDialog.Builder(this).setView(container).create();
        for(Rules.RewardMode m : Rules.RewardMode.values()) {
            boolean selected=m==Prefs.rewardMode(prefs);
            String desc=m==Rules.RewardMode.OFF?"识别到激励视频时不自动点击。":
                m==Rules.RewardMode.AFTER?"出现「奖励已发放」等明确提示后，再尝试关闭广告。":
                "有可用按钮就尝试跳过，可能自动确认放弃奖励。";
            LinearLayout choice=row();pad(choice,14,13,12,13);
            choice.addView(titles(rewardTitle(m),desc),stretch());
            if(selected){
                gap(choice,8);choice.addView(image(R.drawable.check,GREEN),lp(dp(22),dp(22)));
            }
            choice.setSelected(selected);
            touch(choice,selected?MINT:PAPER,15,v->{
                dialog.dismiss();
                if(selected) return;
                if(m!=Rules.RewardMode.EARLY){ saveMode(m);return; }
                new AlertDialog.Builder(this).setTitle("确定要尽早退出吗？")
                        .setMessage("轻跳会在所有生效应用中尝试提前关闭激励视频。如随后出现明确的放弃奖励提示，还会尝试点击「放弃奖励」。你可能无法获得金币、复活或解锁机会。")
                        .setNegativeButton("取消",null)
                        .setPositiveButton("确认尽早退出",(a,w)->saveMode(m)).show();
            });
            add(body,choice,10);
        }
        add(body,button("取消",0,SUB,v->dialog.dismiss()),6);
        dialog.show();
    }
    private void saveMode(Rules.RewardMode mode){
        prefs.edit().putString(Prefs.REWARD,mode.name()).apply();
        render();
    }
    private void rule(LinearLayout parent,String key,Rules.Kind kind,String subtitle,int icon,int bg,int fg) {
        String title=Prefs.label(kind);
        LinearLayout r=entry(icon,bg,fg,title,subtitle);
        Switch toggle=toggle(prefs.getBoolean(key,true),title);
        toggle.setOnCheckedChangeListener((v,value)->{
            prefs.edit().putBoolean(key,value).apply();
            page.post(this::render);
        });
        r.addView(toggle);touch(r,0,18,v->toggle.toggle());add(parent,r,0);
    }
    private View hero(int count) {
        boolean paused=prefs.getBoolean(Prefs.PAUSED,false);
        boolean none=!paused && !Prefs.enabled(prefs);
        boolean ready=previous && !paused && !none && count>0;
        FrameLayout card=new FrameLayout(this);
        GradientDrawable panel=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff103e35,0xff145342,0xff14513e});
        panel.setCornerRadius(dp(24));card.setBackground(panel);card.setClipToOutline(true);
        int w=Math.min(156,Math.round((getResources().getConfiguration().screenWidthDp-36)*.43f));
        FrameLayout.LayoutParams art=new FrameLayout.LayoutParams(dp(w),dp(164),Gravity.END|Gravity.CENTER_VERTICAL);
        art.rightMargin=dp(3);card.addView(new Flight(this),art);
        LinearLayout info=col();pad(info,20,20,Math.max(4, w-28),20);
        LinearLayout flag=row(); View dot=new View(this);
        dot.setBackground(round(ready?LIME:0xffffda8c,10));flag.addView(dot,lp(dp(8),dp(8)));gap(flag,7);
        flag.addView(text("无障碍服务",13,0xffd5ede0,false));add(info,flag,0);
        String title=!previous?"等待开启":paused?"已暂停":none?"规则已关闭":count==0?"待选应用":"正在运行";
        add(info,text(title,28,WHITE,true),7);
        String hint=!previous?"开启后可在后台自动跳过":paused?"当前不会自动点击":none?"请在下方开启需要的规则":count==0?"选择要自动跳过广告的应用":"正在后台识别广告按钮";
        add(info,text(hint,13,0xffcee7dc,false),5);
        String label=!previous?"开启无障碍服务":paused?"恢复运行":none?"查看规则":count==0?"选择应用":"暂停运行";
        LinearLayout action=row();pad(action,15,8,14,8);action.setMinimumHeight(dp(44));
        action.addView(text(label,14,DEEP,true),new LinearLayout.LayoutParams(0,WRAP_CONTENT,1));gap(action,5);
        action.addView(image(R.drawable.arrow,DEEP),lp(dp(18),dp(18)));
        touch(action,LIME,30,v->{
            if(!previous) access();
            else if(paused || ready){prefs.edit().putBoolean(Prefs.PAUSED,!paused).apply();render();}
            else if(none) scroll.smoothScrollTo(0,page.getChildAt(3).getTop());
            else go(AppsActivity.class);
        });
        LinearLayout.LayoutParams sizing=lp(WRAP_CONTENT,WRAP_CONTENT);sizing.topMargin=dp(18);
        info.addView(action,sizing);card.addView(info,new FrameLayout.LayoutParams(MATCH_PARENT,WRAP_CONTENT));
        return card;
    }

    private void history(){
        String records=prefs.getString(Prefs.RECORDS,"");
        StringBuilder s=new StringBuilder("只记录系统接受的点击，广告是否消失需以实际页面为准。最多保留最近 20 条，自测不计入。");
        if(records.isEmpty()) s.append("\n\n暂无点击记录");
        else for(String row:records.split("\n")){
            String[] a=row.split(",");
            if(a.length!=3) continue;
            String name=a[2];
            try {name=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(a[2],0)).toString();}
            catch(Exception ignored){}
            String time=new SimpleDateFormat("MM-dd HH:mm",Locale.CHINA).format(new Date(Long.parseLong(a[0])));
            s.append("\n\n").append(name).append(" · ").append(Prefs.label(Rules.Kind.valueOf(a[1])))
                    .append('\n').append(time);
        }
        AlertDialog.Builder d=new AlertDialog.Builder(this).setTitle("本机记录").setMessage(s).setPositiveButton("知道了",null);
        if(!records.isEmpty()) d.setNeutralButton("清除记录",(v,w)->new AlertDialog.Builder(this)
                .setMessage("清除所有本机记录并将点击次数归零？").setNegativeButton("取消",null)
                .setPositiveButton("清除",(v2,w2)->{prefs.edit().remove(Prefs.RECORDS).remove(Prefs.TOTAL).apply();render();}).show());
        d.show();
    }
}
