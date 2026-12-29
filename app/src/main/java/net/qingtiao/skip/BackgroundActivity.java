package net.qingtiao.skip;

import android.app.ActivityManager;
import android.os.*;
import android.provider.Settings;
import android.widget.*;

public final class BackgroundActivity extends StatusUi {
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        header("后台运行");
        scrolling();
    }
    @Override void render(){
        int offset=scroll.getScrollY();
        page.removeAllViews();
        String status, detail;
        switch(state){
            case CONNECTED:
                status="无障碍服务已连接";
                detail="重启后首次解锁，轻跳会在系统连接服务后恢复原设置。正常划掉最近任务，无需重新授权。";
                if(prefs.getBoolean(Prefs.PAUSED,false)) detail+=" 当前已暂停，重启后仍会暂停。";
                break;
            case WAITING:
                status="已授权，等待系统连接";
                detail="刚解锁或升级时，请稍等片刻。一直未连接时，先检查下方两项设置，再到系统无障碍设置中检查轻跳。";
                break;
            case OFF:
                status="无障碍服务未开启";
                detail="首次使用请手动开启轻跳。只要系统保留授权并允许服务连接，重启后无需再开一次。";
                break;
            default:
                status="请检查无障碍服务";
                detail="暂时无法读取系统开关状态。请在无障碍设置中检查轻跳是否已开启。";
        }
        LinearLayout top=panel(status,detail);
        add(top,button(state==ServiceState.OFF?"开启无障碍服务":"查看无障碍设置",DEEP,WHITE,v->access()),14);
        TextView heading=section("清理后台后经常断开？");
        add(page,heading,20);
        boolean restricted=Build.VERSION.SDK_INT>=28 && getSystemService(ActivityManager.class).isBackgroundRestricted();
        LinearLayout start=panel("允许自启动和后台运行",
                (restricted?"系统显示轻跳的后台运行受限。":"")
                +"在应用信息或手机管家中允许轻跳自启动、后台运行。如果最近任务支持锁定，可锁定轻跳，避免被一键清理。");
        add(start,button("打开轻跳应用信息",MINT,GREEN,
                v->settings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,getPackageName())),12);
        boolean exempt=getSystemService(PowerManager.class).isIgnoringBatteryOptimizations(getPackageName());
        LinearLayout battery=panel("检查电池管理",exempt?
                "轻跳已不受系统电池优化限制。手机厂商可能另有省电或后台清理设置。":
                "若省电策略经常中断服务，可在「所有应用」中找到轻跳，选择「不优化」或「无限制」。这可能增加耗电。");
        add(battery,button("打开电池优化设置",MINT,GREEN,
                v->settings(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS,null)),12);
        TextView note=text("系统强行停止应用后，请重新打开轻跳。如果无障碍开关已关闭，需由你手动开启。各品牌设置名称可能不同。",13,SUB,false);
        note.setLineSpacing(dp(3),1);pad(note,4,0,4,0);add(page,note,16);
        scroll.post(()->scroll.scrollTo(0,offset));
    }
    private LinearLayout panel(String title,String detail){
        LinearLayout box=card();pad(box,17,16,17,16);
        add(box,text(title,17,INK,true),0);
        TextView t=text(detail,14,SUB,false);t.setLineSpacing(dp(4),1);
        add(box,t,8);add(page,box,12);
        return box;
    }
}
