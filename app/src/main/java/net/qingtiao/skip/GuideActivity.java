package net.qingtiao.skip;

import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import android.app.AlertDialog;
import java.io.*;
import java.nio.charset.StandardCharsets;

public final class GuideActivity extends Ui {
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);header("使用帮助");scrolling();
        LinearLayout setup=topic("如何开始使用","先在「生效应用」中核对选择。点「全部勾选」可批量选择当前可选应用，搜索后只影响搜索结果。批量操作后可点「撤销」。请排除支付、银行等敏感应用。\n\n打开系统无障碍设置，在「已下载的服务」或「已安装的应用」中找到轻跳并开启。返回首页，可用「功能自测」试一下。");
        add(setup,button("打开无障碍设置",DEEP,WHITE,v->access()),14);
        LinearLayout more=topic("更多广告类型","横幅、信息流和悬浮广告会按所在卡片查找关闭按钮。优惠券、会员和下载推广还会核对营销说明与操作按钮，避免把普通优惠券、应用更新或会员中心当作广告。识别到上滑、长按或试玩广告时，只尝试点击退出控件，不模拟互动。");
        add(more,button("管理七类规则",MINT,GREEN,v->go(MoreActivity.class)),14);
        topic("激励视频的三种模式","默认「不处理」。想看完领取奖励，可以选「获奖后关闭」，等广告页面明确提示已获奖，再自动尝试关闭。只有倒计时结束或播放结束时会继续等待。\n\n不需要奖励，可以选「尽早退出」。有可用按钮时会尝试跳过，并可能自动点击紧接着弹出的「放弃奖励」。此模式适用于所有生效应用，请谨慎选择。\n\n轻跳不点击「领取奖励」或「继续观看」。是否发奖由原应用决定，轻跳不能保证奖励到账。");
        topic("视频与插屏广告","支持有明确广告标识的视频贴片、全屏插屏和广告结束页。倒计时仍锁定的按钮无法点击。普通视频的片头、播放结束和课程提示不作为广告依据。");
        LinearLayout details=topic("系统提示受限设置","部分 Android 13 及以上设备会限制侧载应用。请先确认安装来源可信、理解授权范围。如系统提供此项，可在轻跳应用信息右上角菜单中允许受限制的设置，再回到无障碍设置。");
        add(details,button("查看轻跳应用信息",MINT,GREEN,v->settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,getPackageName())),12);
        LinearLayout background=topic("后台运行与暂停","系统保留授权并连接服务后，轻跳会在重启首次解锁后恢复设置。正常划掉最近任务无需再次授权。首页的「暂停运行」会一直保留，彻底关闭请到系统无障碍设置。");
        add(background,button("检查后台运行",MINT,GREEN,v->go(BackgroundActivity.class)),14);
        LinearLayout shake=topic("摇一摇广告","识别摇一摇、扭一扭等营销提示后，轻跳会尝试点击可用的跳过或关闭按钮。无需真的摇动手机。若广告先跳转或按钮不可用，可能无法跳过。轻跳不能禁用其他应用的传感器。长按「生效应用」中的应用可查看设备方向权限说明。");
        add(shake,button("查看生效应用",MINT,GREEN,v->go(AppsActivity.class)),12);
        topic("为何有些广告没跳过","无文字或控件标识的图片、未开放控件的网页和视频、没有跳过按钮的广告都可能漏过。单独的「跳过」「关闭」也可能用于引导页或普通弹窗，缺少广告特征时会忽略。出现误点时，请在生效应用中取消勾选相应应用。");
        topic("隐私与权限","仅在所选应用和自测页读取当前窗口的控件信息，点击匹配的跳过或关闭控件。不请求联网权限，不截图、录音或保存界面文字。仅保留设置、累计点击次数和最近 20 次点击的时间、应用包名与规则类型，可在「本机记录」清除。");
        LinearLayout credits=topic("轻跳  1.3.0","改编自 Android-Touch-Helper 的无障碍遍历和短标签识别方法，参考 GKD 等公开的控件匹配示例。");
        add(credits,button("查看开源许可",MINT,GREEN,v->license()),14);
    }
    private LinearLayout topic(String title,String detail){
        LinearLayout c=card();pad(c,17,17,17,17);
        add(c,text(title,17,INK,true),0);
        TextView t=text(detail,14,SUB,false);t.setLineSpacing(dp(4),1);
        add(c,t,9);add(page,c,12);return c;
    }
    private void license(){
        try(BufferedReader r=new BufferedReader(new InputStreamReader(
                getAssets().open("Android-Touch-Helper-LICENSE.txt"),StandardCharsets.UTF_8))){
            StringBuilder message=new StringBuilder("https://github.com/zfdang/Android-Touch-Helper\n\n");
            for(String line;(line=r.readLine())!=null;)message.append(line).append('\n');
            new AlertDialog.Builder(this).setTitle("Android-Touch-Helper").setMessage(message)
                .setPositiveButton("关闭",null).show();
        }catch(IOException e){toast("未能加载许可文件");}
    }
}
