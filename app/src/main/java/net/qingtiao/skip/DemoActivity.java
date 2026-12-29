package net.qingtiao.skip;

import android.os.*;
import android.view.*;
import android.widget.*;
import static android.view.ViewGroup.LayoutParams.*;

public final class DemoActivity extends Ui {
    static volatile boolean active;
    static volatile long automatedAt;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private Rules.Kind current=Rules.Kind.NONE;
    private boolean resumed;

    @Override protected void onCreate(Bundle b){super.onCreate(b);menu(null);}
    @Override protected void onResume(){super.onResume();resumed=true;}
    @Override protected void onPause(){
        resumed=false;
        if(active)menu("测试已停止，请回到此页重新测试。");
        super.onPause();
    }
    @Override public void onBackPressed(){if(active)menu(null);else super.onBackPressed();}
    private void menu(String status){
        active=false;ui.removeCallbacksAndMessages(null);
        shell.removeAllViews();header("功能自测");scrolling();
        LinearLayout top=card();pad(top,17,18,17,18);
        add(top,text(status==null?"选择一种模拟广告":status,18,INK,true),0);
        TextView t=text("开始后请等待自动关闭。所有页面都在本机模拟，不会下载应用、开通会员或发放奖励。",14,SUB,false);
        t.setLineSpacing(dp(3),1);add(top,t,9);add(page,top,12);
        add(page,section("视频与开屏"),20);
        LinearLayout cases=card();
        sample(cases,Rules.Kind.REWARD,Prefs.REWARD,R.drawable.gift);
        line(cases,68);sample(cases,Rules.Kind.VIDEO,Prefs.VIDEO,R.drawable.video);
        line(cases,68);
        sample(cases,Rules.Kind.SPLASH,Prefs.SPLASH,R.drawable.splash);
        line(cases,68);sample(cases,Rules.Kind.POPUP,Prefs.POPUP,R.drawable.pop);
        line(cases,68);sample(cases,Rules.Kind.SHAKE,Prefs.SHAKE,R.drawable.motion);
        add(page,cases,10);

        add(page,section("横幅与信息流"),20);
        LinearLayout inline=card();
        sample(inline,Rules.Kind.BANNER,Prefs.BANNER,R.drawable.banner);
        line(inline,68);sample(inline,Rules.Kind.FEED,Prefs.FEED,R.drawable.feed);
        line(inline,68);sample(inline,Rules.Kind.FLOATING,Prefs.FLOATING,R.drawable.floating);
        add(page,inline,10);

        add(page,section("推广与互动"),20);
        LinearLayout offers=card();
        sample(offers,Rules.Kind.PROMO,Prefs.PROMO,R.drawable.promo);
        line(offers,68);sample(offers,Rules.Kind.MEMBER,Prefs.MEMBER,R.drawable.member);
        line(offers,68);sample(offers,Rules.Kind.INSTALL,Prefs.INSTALL,R.drawable.install);
        line(offers,68);sample(offers,Rules.Kind.INTERACTIVE,Prefs.INTERACTIVE,R.drawable.interactive);
        add(page,offers,10);
        if(!SkipService.connected) add(page,button("检查无障碍服务",DEEP,WHITE,v->checkService()),17);
    }
    private void checkService(){
        if(serviceState()==ServiceState.OFF) access();
        else go(BackgroundActivity.class);
    }
    private void sample(LinearLayout cases,Rules.Kind k,String pref,int icon){
        LinearLayout r=entry(icon,MINT,GREEN,Prefs.label(k),null);
        r.addView(text("开始",14,GREEN,true));gap(r,2);
        link(r,v->{
            if(!SkipService.connected){checkService();return;}
            if(prefs.getBoolean(Prefs.PAUSED,false)){toast("请先在首页恢复运行");return;}
            if(k==Rules.Kind.REWARD){
                if(Prefs.rewardMode(prefs)==Rules.RewardMode.OFF){
                    toast("请先在首页选择激励视频的处理模式");return;
                }
            }else if(!prefs.getBoolean(pref,true)){toast("请先开启对应的跳过规则");return;}
            simulate(k);
        });
        add(cases,r,0);
    }
    private void simulate(Rules.Kind k){
        current=k;
        shell.removeAllViews();
        FrameLayout frame=new FrameLayout(this);
        frame.setBackgroundColor(0xffe1f3e9);
        shell.addView(frame,lp(MATCH_PARENT,MATCH_PARENT));
        LinearLayout center=col();center.setGravity(Gravity.CENTER);
        boolean local=k==Rules.Kind.BANNER || k==Rules.Kind.FEED || k==Rules.Kind.FLOATING
                || k==Rules.Kind.PROMO || k==Rules.Kind.MEMBER || k==Rules.Kind.INSTALL;
        if(!local) {
            center.addView(new Flight(this),lp(dp(138),dp(130)));
            center.addView(text(k==Rules.Kind.VIDEO?"插屏广告":"本机演示",27,INK,true));
        } else {
            center.addView(text("本机演示",20,INK,true));
            pad(center,0,25,0,0);
        }
        boolean reward=k==Rules.Kind.REWARD;
        boolean early=reward && Prefs.rewardMode(prefs)==Rules.RewardMode.EARLY;
        TextView notice=text(reward?"观看视频可获得奖励":"请等待自动关闭",15,SUB,false);pad(notice,0,8,0,22);
        center.addView(notice);
        int placement=local?Gravity.TOP|Gravity.CENTER_HORIZONTAL:Gravity.CENTER;
        frame.addView(center,new FrameLayout.LayoutParams(WRAP_CONTENT,WRAP_CONTENT,placement));
        View.OnClickListener report=v->{
            boolean auto=automatedAt>0 && SystemClock.uptimeMillis()-automatedAt<1400;
            if (!auto) {menu("检测到手动点击，请重试");return;}
            if(reward && !early && !"奖励已发放".contentEquals(notice.getText())){
                menu("未等到模拟获奖提示，请重试");return;
            }
            menu(reward?(early?"已退出并确认放弃模拟奖励":"已等待模拟获奖提示并关闭"):Prefs.label(current)+" · 自动点击成功");
        };
        if(local)presentCard(frame,k,report);
        else if(k==Rules.Kind.POPUP)center.addView(button("关闭广告",DEEP,WHITE,report));
        else {
            TextView skip=button(k==Rules.Kind.SPLASH?"跳过 5s":"关闭",DEEP,WHITE,report);
            if(early)skip.setOnClickListener(v->{
                if(automatedAt<=0 || SystemClock.uptimeMillis()-automatedAt>=1400){
                    menu("检测到手动点击，请重试");return;
                }
                automatedAt=0;
                frame.removeView(skip);
                notice.setText("提前关闭将无法获得奖励");
                center.addView(button("放弃奖励",DEEP,WHITE,report));
                center.addView(button("继续观看",WHITE,GREEN,z->menu("未退出模拟视频")));
            });
            FrameLayout.LayoutParams pos=new FrameLayout.LayoutParams(WRAP_CONTENT,WRAP_CONTENT,Gravity.END|Gravity.TOP);
            pos.topMargin=dp(18);pos.rightMargin=dp(17);frame.addView(skip,pos);
        }
        if(k==Rules.Kind.SHAKE || k==Rules.Kind.INTERACTIVE){
            TextView motion=text(k==Rules.Kind.SHAKE?"摇一摇 了解详情":"上滑查看详情",20,GREEN,true);
            pad(motion,0,0,0,75);
            frame.addView(motion,new FrameLayout.LayoutParams(WRAP_CONTENT,WRAP_CONTENT,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL));
        }
        if(k==Rules.Kind.REWARD || k==Rules.Kind.SHAKE || k==Rules.Kind.INTERACTIVE){
            TextView tag=text("广告",12,SUB,false);pad(tag,16,16,16,16);
            frame.addView(tag,new FrameLayout.LayoutParams(WRAP_CONTENT,WRAP_CONTENT,Gravity.BOTTOM|Gravity.START));
        }
        automatedAt=0;
        active=true;
        if(reward&&!early) ui.postDelayed(()->{
            if(resumed && active)notice.setText("奖励已发放");
        },1800);
        ui.postDelayed(()->{if(resumed && active) menu("未检测到点击，请检查服务和规则");},6500);
    }

    private FrameLayout.LayoutParams at(int gravity,int inset){
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(WRAP_CONTENT,WRAP_CONTENT,gravity);
        int m=dp(inset);p.setMargins(m,m,m,m);
        return p;
    }

    private FrameLayout panel(FrameLayout frame,int width,int height,int gravity,int inset){
        FrameLayout card=new FrameLayout(this);
        card.setBackground(round(WHITE,18));
        card.setElevation(dp(3));
        card.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        FrameLayout.LayoutParams p=at(gravity,inset);
        p.width=dp(Math.min(width,getResources().getConfiguration().screenWidthDp-2*inset));
        p.height=dp(height);
        frame.addView(card,p);
        return card;
    }

    private void dismiss(FrameLayout card,String label,int width,int gravity,int inset,
                         View.OnClickListener report){
        TextView action=text(label,"×".equals(label)?21:14,GREEN,true);
        action.setGravity(Gravity.CENTER);
        touch(action,MINT,16,report);
        FrameLayout.LayoutParams p=at(gravity,inset);
        p.width=dp(width);p.height=dp(32);
        card.addView(action,p);
    }

    private void presentCard(FrameLayout frame,Rules.Kind k,View.OnClickListener report){
        int corner=Gravity.TOP|Gravity.RIGHT,foot=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;
        if(k==Rules.Kind.BANNER){
            FrameLayout ad=panel(frame,320,70,foot,12);
            ad.addView(text("广告",11,SUB,false),at(Gravity.CENTER_VERTICAL|Gravity.LEFT,10));
            ad.addView(text("春日新品已上线",15,INK,true),at(Gravity.CENTER,0));
            dismiss(ad,"×",32,corner,4,report);
        }else if(k==Rules.Kind.FEED){
            FrameLayout ad=panel(frame,310,150,Gravity.CENTER,0);
            ad.addView(text("发现好物",19,INK,true),at(Gravity.CENTER,0));
            ad.addView(text("赞助推广",12,SUB,false),at(Gravity.LEFT|Gravity.BOTTOM,12));
            dismiss(ad,"关闭",50,corner,6,report);
        }else if(k==Rules.Kind.FLOATING){
            FrameLayout ad=panel(frame,110,86,Gravity.CENTER_VERTICAL|Gravity.RIGHT,8);
            ad.addView(text("悬浮广告",14,INK,true),at(foot,15));
            dismiss(ad,"×",32,corner,4,report);
        }else{
            FrameLayout ad=panel(frame,290,170,Gravity.CENTER,0);
            boolean member=k==Rules.Kind.MEMBER,install=k==Rules.Kind.INSTALL;
            String heading=member?"会员限时特惠":install?"下载应用广告":"新人专享优惠券";
            String cta=member?"立即开通":install?"立即下载":"立即领取";
            ad.addView(text(heading,19,INK,true),at(Gravity.TOP|Gravity.CENTER_HORIZONTAL,38));
            // The simulated promotional button only reports a failed test.
            TextView offer=button(cta,DEEP,WHITE,v->menu("点到了模拟推广按钮，本次未通过"));
            ad.addView(offer,at(member?Gravity.RIGHT|Gravity.BOTTOM:foot,18));
            if(member)dismiss(ad,"暂不需要",90,Gravity.LEFT|Gravity.BOTTOM,22,report);
            else dismiss(ad,"×",32,corner,6,report);
        }
    }
}
