package net.qingtiao.skip;

import android.content.*;
import android.content.pm.*;
import java.util.*;

final class Prefs {
    static final String APPS="packages", PAUSED="paused", SPLASH="splash", POPUP="popup", SHAKE="shake";
    static final String RECORDS="records", TOTAL="total";
    static final String VIDEO="video", REWARD="rewardMode";
    static final String BANNER="banner", FEED="feed", FLOATING="floating", PROMO="promo",
            MEMBER="member", INSTALL="install", INTERACTIVE="interactive";
    static final String[] EXTRA_KEYS={ BANNER, FEED, FLOATING, PROMO, MEMBER, INSTALL, INTERACTIVE };
    static final Rules.Kind[] EXTRA_KINDS={ Rules.Kind.BANNER, Rules.Kind.FEED, Rules.Kind.FLOATING,
            Rules.Kind.PROMO, Rules.Kind.MEMBER, Rules.Kind.INSTALL, Rules.Kind.INTERACTIVE };
    private static final Set<String> COMMON = new HashSet<>(Arrays.asList(
        "com.zhihu.android", "tv.danmaku.bili", "com.sina.weibo", "com.sina.weibolite",
        "com.xingin.xhs", "com.netease.cloudmusic", "com.tencent.qqmusic", "com.kugou.android",
        "com.qiyi.video", "com.tencent.qqlive", "com.youku.phone", "com.ss.android.article.news",
        "com.tencent.news", "com.netease.newsreader.activity", "com.baidu.searchbox",
        "com.baidu.tieba", "com.douban.frodo", "com.ximalaya.ting.android", "com.cainiao.wireless",
        "com.jingdong.app.mall", "com.taobao.taobao", "com.sankuai.meituan", "com.dianping.v1",
        "com.autonavi.minimap", "com.baidu.BaiduMap", "net.csdn.csdnplus", "com.smzdm.client.android",
        "com.hupu.games", "com.coolapk.market", "com.dongqiudi.news", "com.taobao.idlefish"));
    private static final Set<String> EXCLUDED = new HashSet<>(Arrays.asList(
        "android", "com.eg.android.AlipayGphone", "com.tencent.mm", "com.unionpay",
        "com.google.android.gms", "com.google.android.gsf", "com.android.vending",
        "com.google.android.permissioncontroller", "com.google.android.packageinstaller",
        "com.google.android.apps.authenticator2", "com.google.android.apps.walletnfcrel"));

    static SharedPreferences get(Context c) {
        SharedPreferences p = c.getSharedPreferences("local", Context.MODE_PRIVATE);
        // A 1.0 user who turned off every rule must stay opted out on upgrade,
        // including when Android binds the service before opening the UI.
        if (!p.contains(VIDEO)) {
            boolean any = p.getBoolean(SPLASH,true) || p.getBoolean(POPUP,true) || p.getBoolean(SHAKE,true);
            p.edit().putBoolean(VIDEO,any).apply();
        }
        if (!p.contains(BANNER)) {
            // Match the previous opt-out for related ad formats on upgrade.
            boolean popup=p.getBoolean(POPUP,true), splash=p.getBoolean(SPLASH,true);
            SharedPreferences.Editor edit=p.edit();
            for (String key : EXTRA_KEYS) edit.putBoolean(key, INTERACTIVE.equals(key)?splash:popup);
            edit.apply();
        }
        return p;
    }
    static boolean allowedPackage(String p) {
        if (p == null || p.isEmpty() || EXCLUDED.contains(p) || p.startsWith("com.android.")) return false;
        String key = p.toLowerCase(Locale.ROOT);
        return !(key.contains("bank") || key.contains("wallet") || key.contains("alipay") ||
                key.contains("password") || key.contains("keyguard") || key.contains("inputmethod") ||
                key.contains("launcher") || key.contains("permissioncontroller") || key.contains("packageinstaller"));
    }
    static List<ResolveInfo> installed(Context context) {
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ResolveInfo ri : context.getPackageManager().queryIntentActivities(intent, 0)) {
            ApplicationInfo info = ri.activityInfo.applicationInfo;
            String pkg = info.packageName;
            if (pkg.equals(context.getPackageName()) || !allowedPackage(pkg) || !seen.add(pkg)) continue;
            if ((info.flags & ApplicationInfo.FLAG_SYSTEM) != 0 && !COMMON.contains(pkg)) continue;
            result.add(ri);
        }
        return result;
    }
    static void seed(Context c) {
        SharedPreferences p = get(c);
        if (p.contains(APPS)) return;
        Set<String> initial = new HashSet<>();
        for (ResolveInfo ri : installed(c)) {
            String name = ri.activityInfo.packageName;
            if (COMMON.contains(name)) initial.add(name);
        }
        p.edit().putStringSet(APPS, initial).apply();
    }
    static Set<String> selected(SharedPreferences p) {
        return new HashSet<>(p.getStringSet(APPS, Collections.emptySet()));
    }
    static boolean enabled(SharedPreferences p) {
        return !p.getBoolean(PAUSED, false) && (p.getBoolean(SPLASH,true) ||
                p.getBoolean(POPUP,true) || p.getBoolean(SHAKE,true) || p.getBoolean(VIDEO,true)
                || rewardMode(p) != Rules.RewardMode.OFF || !extras(p).isEmpty());
    }
    static EnumSet<Rules.Kind> extras(SharedPreferences p) {
        EnumSet<Rules.Kind> set=EnumSet.noneOf(Rules.Kind.class);
        for(int i=0;i<EXTRA_KEYS.length;i++)
            if(p.getBoolean(EXTRA_KEYS[i],true)) set.add(EXTRA_KINDS[i]);
        return set;
    }
    static Rules.RewardMode rewardMode(SharedPreferences p) {
        String saved = p.getString(REWARD,"OFF");
        if ("EARLY".equals(saved)) return Rules.RewardMode.EARLY;
        if ("AFTER".equals(saved)) return Rules.RewardMode.AFTER;
        return Rules.RewardMode.OFF;
    }
    static String label(Rules.Kind kind) {
        switch(kind) {
            case SPLASH: return "开屏与倒计时";
            case POPUP: return "广告弹窗";
            case SHAKE: return "摇一摇广告";
            case VIDEO: return "视频与插屏广告";
            case REWARD: return "激励视频";
            case FORFEIT: return "确认放弃奖励";
            case BANNER: return "横幅广告";
            case FEED: return "信息流推广";
            case FLOATING: return "悬浮广告";
            case PROMO: return "优惠券与红包";
            case MEMBER: return "会员推广";
            case INSTALL: return "应用下载推广";
            case INTERACTIVE: return "滑动与互动广告";
            default: return "未识别";
        }
    }
    static void record(SharedPreferences prefs, String pkg, Rules.Kind k) {
        String history = prefs.getString(RECORDS, "");
        StringBuilder updated = new StringBuilder().append(System.currentTimeMillis())
                .append(',').append(k.name()).append(',').append(pkg);
        String[] rows = history.split("\n");
        for (int i=0; i<Math.min(19, rows.length); i++) {
            if (!rows[i].isEmpty()) updated.append('\n').append(rows[i]);
        }
        prefs.edit().putString(RECORDS,updated.toString()).putLong(TOTAL,prefs.getLong(TOTAL,0L)+1).apply();
    }
}
