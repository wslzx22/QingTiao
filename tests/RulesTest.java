package net.qingtiao.skip;

import java.util.EnumSet;

import static net.qingtiao.skip.Rules.Kind.*;
import static net.qingtiao.skip.Rules.RewardMode.*;

/** Standalone JVM checks. The accessibility service and its geometry guards run separately. */
public final class RulesTest {
    private static final String APP = "net.qingtiao.fixture";
    private static final String SKIP_ID = APP + ":id/tt_splash_skip_btn";
    private static final String SHAKE_PROMPT = "摇一摇 了解详情";
    private static final String REWARD_PROMPT = "观看视频可获得奖励";
    private static final String EXIT_WARNING = "提前关闭将无法获得奖励";
    private static int checks;
    private static int failures;

    public static void main(String[] args) {
        // Explicit ad controls may also be exposed only as accessibility descriptions.
        check(POPUP, later(), "关闭广告", false);
        check(POPUP, later(), "Close ad", false);
        check(SPLASH, launch(), "跳过广告", true);
        check(SPLASH, launch(), "Skip Ad", true);
        node(POPUP, later(), "", "关闭广告", "", false);
        node(SPLASH, launch(), "", "跳过广告", "", true);
        node(SPLASH, launch(), "", "", SKIP_ID, true);
        node(NONE, launch(), "", "", APP + ":id/skip_intro", true);

        // Both labels must describe the same action. Seconds may be a separate label.
        node(SPLASH, launch(), "5 秒", "跳过广告按钮", "", true);
        node(SPLASH, launch(), "Skip", "Skip ad button", "", true);
        node(SPLASH, launch(), "跳 過", "3s", "", true);
        node(SPLASH, launch(), "3秒", "跳过", "", true);
        node(SPLASH, launch(), "5s", "", SKIP_ID, true);
        node(POPUP, later(), "×", "關閉廣告按鈕", "", true);
        node(POPUP, later(), "关闭广告", "Close button", "", false);
        node(NONE, launch(), "确认", "跳过广告", "", true);
        node(NONE, launch(), "删除", "关闭广告", "", true);
        node(NONE, launch(), "跳过广告", "取消", "", true);
        node(NONE, launch(), "跳过广告", "关闭广告", "", true);
        node(NONE, launch(), "关闭", "跳过 3s", "", true);
        node(NONE, launch(), "删除", "跳过广告", SKIP_ID, true);
        node(NONE, launch(), "关闭广告", "", SKIP_ID, true);
        node(NONE, launch(), "跳过广告", "", "ad_close", true);
        node(NONE, launch(), "打开", "", SKIP_ID, true);
        node(NONE, launch(), "跳过广告", "支付按钮", "", true);
        node(NONE, launch(), "Skip Ad", "Tap here for details", "", true);

        // A short label alone is ambiguous. Countdown labels have a limited window.
        check(SPLASH, launch("广告"), "跳过", true);
        check(SPLASH, launch("广告"), "Skip", true);
        check(NONE, launch(), "跳过", true);
        check(NONE, launch(), "Skip", true);
        check(NONE, launch("广告"), "跳过", false);
        check(SPLASH, launch(), "跳过 5s", true);
        check(SPLASH, launch(), "3｜跳过", true);
        check(NONE, later(), "跳过 5s", true);
        check(NONE, later(), "3｜跳过", true);
        check(NONE, launch(), "跳过 5s", false);
        check(NONE, launch(), "3｜跳过", false);

        // Match the dismiss control, never the ad's tap or download target.
        check(SHAKE, launch(SHAKE_PROMPT), "关闭", true);
        check(SHAKE, launch("扭一扭 进入第三方应用"), "关闭", true);
        check(SHAKE, launch("广告", SHAKE_PROMPT), "关闭", true);
        check(NONE, launch("摇一摇"), "关闭", true);
        check(NONE, launch("广告", SHAKE_PROMPT), "关闭", false);
        check(NONE, launch("广告"), SHAKE_PROMPT, true);
        check(NONE, launch("广告", SHAKE_PROMPT), "立即下载", true);
        check(NONE, launch("广告", SHAKE_PROMPT), "了解详情", true);
        check(NONE, launch("摇一摇", "查看详情"), "关闭", true);
        check(NONE, launch("查看详情", "摇一摇"), "×", true);
        check(NONE, later(SHAKE_PROMPT), "×", true);
        check(NONE, later("扭一扭 进入第三方应用"), "关闭", true);
        check(SHAKE, launch("摇一摇查看详情"), "×", true);
        check(SHAKE, later("摇一摇", "广告"), "关闭", true);
        check(SHAKE, later("广告", SHAKE_PROMPT), "×", true);
        check(SHAKE, launch("摇一摇", "广告"), "跳过 3s", true);
        check(SHAKE, launch("摇一摇"), "跳过广告", true);
        check(NONE, launch("摇一摇", "查看详情"), "跳过", true);
        node(NONE, launch(SHAKE_PROMPT), "确认", "关闭", "", true);
        node(NONE, launch(SHAKE_PROMPT), "×", "立即下载", "", true);
        Rules.Screen split = launch();
        split.observe("摇一摇", "查看详情", "");
        check(NONE, split, "关闭", true);

        // A neutral parent ID is allowed, but a deceptive label cannot override a CTA.
        target(true, null);
        target(true, "");
        target(true, "com.pay.example:id/skip_wrapper");
        target(true, SKIP_ID);
        for (String key : new String[] {"btn_CTA", "download", "installNow", "pay_button",
                "btn_buy", "confirm_action", "delete", "purchase", "ad_close_settings",
                "no_ad_close", "privacy_ad_skip", "open_detail", "switch_ad_close", "ad_click_area",
                "ad_learn_more", "btn_positive", "deep_link", "ad_action", "next_step"}) {
            String raw = APP + ":id/" + key;
            target(false, raw);
            node(NONE, launch("广告"), "跳过广告", "", raw, true);
        }
        node(NONE, launch("广告"), "", "", "no_ad_close", true);
        node(NONE, launch("广告"), "", "", "ad_close_settings", true);
        node(NONE, launch("广告"), "", "", "unrelated_ad_close", true);
        node(POPUP, launch(), "", "", "ad_close", true);
        node(SPLASH, launch(), "", "", "com.byted.pangle.m:id/tt_splash_skip_btn", true);

        // Package-specific IDs must never become generic controls.
        appId(SPLASH, "com.zhihu.android", "btn_skip", true, false);
        appId(POPUP, "net.csdn.csdnplus", "vlion_ad_closed", true, false);
        appId(POPUP, "com.cainiao.wireless", "homesplash_close_fullscreen", true, false);
        appId(SPLASH, "tv.danmaku.bili", "count_down", true, true);
        appId(SPLASH, "com.smzdm.client.android", "tv_skip", true, true);
        appId(SPLASH, "io.dushu.fandengreader", "layout_skip", true, true);
        appId(SPLASH, "com.jd.app.reader", "mJumpBtn", true, true);
        appId(NONE, "tv.danmaku.bili", "count_down", true, false);
        appId(NONE, "com.smzdm.client.android", "tv_skip", true, false);
        appId(NONE, "io.dushu.fandengreader", "layout_skip", false, true);
        appId(NONE, APP, "tv_skip", true, true);
        appId(NONE, APP, "vlion_ad_closed", true, true);

        check(NONE, launch("新手引导"), "跳过", true);
        check(NONE, launch("广告"), "跳过片头", true);
        check(NONE, launch("广告"), "跳过并支付", true);
        check(NONE, launch("广告"), "广告设置", true);
        check(NONE, launch("广告设置"), "跳过", true);
        check(NONE, launch("广告"), "关闭", true);
        check(NONE, later("广告"), "关闭", false);
        check(NONE, launch("广告"), "Skip intro", true);
        node(NONE, launch(), "", "", "", true);

        // Disabling a feature must prevent a fallback through another feature.
        check(NONE, new Rules.Screen(APP, true, false, true, true), "跳过广告", true);
        node(NONE, new Rules.Screen(APP, true, false, true, true), "", "", SKIP_ID, true);
        check(NONE, new Rules.Screen(APP, true, true, false, true), "关闭广告", true);
        Rules.Screen noShake = new Rules.Screen(APP, true, true, true, false);
        noShake.observe(SHAKE_PROMPT, "", "");
        noShake.observe("广告", "", "");
        check(NONE, noShake, "关闭", true);

        videoCases();
        rewardCases();
        forfeitCases();
        transitionCases();
        localAdCases();
        scopedAdCases();
        layoutCases();
        specificButtons();

        if (failures != 0) throw new AssertionError(failures + " of " + checks + " checks failed");
        System.out.println("RulesTest passed " + checks + " checks");
    }

    private static void localAdCases() {
        for (String badge : new String[]{"广告", "赞助", "Sponsored"}) {
            closeIn(BANNER, later(), true, "×", badge);
        }
        for (String badge : new String[]{"广告", "赞助推广", "信息流广告"}) {
            closeIn(FEED, later(), false, "关闭", badge);
        }
        closeIn(BANNER, later(), false, "Close", "横幅广告");
        closeIn(FLOATING, later(), false, "×", "悬浮广告");
        closeIn(FLOATING, later(), false, "关闭", "浮窗广告");
        closeIn(PROMO, later(), false, "关闭", "新人专享优惠券", "立即领取");
        closeIn(MEMBER, later(), false, "暂不需要", "会员限时特惠", "立即开通");
        closeIn(MEMBER, later(), false, "×", "会员限时特惠", "立即开通");
        closeIn(INSTALL, later(), false, "关闭", "下载应用广告", "立即下载");
        Rules.Screen accessible = later();
        Rules.Area strip = new Rules.Area(false, true);
        observeBoth(accessible, strip, "", "Sponsored", "");
        localNode(BANNER, accessible, strip, "", "Close", "", false);

        Rules.Screen interactive = launch("广告", "上滑查看详情");
        check(INTERACTIVE, interactive, "关闭", true);
        check(NONE, launch("广告", "上滑查看详情"), "关闭", false);
        check(NONE, launch("广告", "上滑查看详情"), "上滑查看详情", true);
        check(NONE, launch("上滑查看详情"), "关闭", true);

        // Separate countdown and skip controls must share a compact corner group.
        Rules.Screen splashOff = new Rules.Screen(APP, true, false, true, true, true, OFF);
        splitClock(SPLASH, launch(), true, true);
        splitClock(NONE, splashOff, true, true);
        splitClock(NONE, later(), true, true);
        splitClock(NONE, launch(), false, true);
        splitClock(NONE, launch(), true, false);
        localNode(NONE, launch("5s"), new Rules.Area(true, false), "跳过", "", "", true);
    }

    private static void splitClock(Rules.Kind expected, Rules.Screen s, boolean compact, boolean corner) {
        Rules.Area area = new Rules.Area(compact, false);
        observeBoth(s, area, "5s", "", "");
        localNode(expected, s, area, "跳过", "", "", corner);
    }

    private static void scopedAdCases() {
        // A badge in a different card cannot authorize this close button.
        closeIn(NONE, later("广告"), true, "×", "阅读历史");
        closeIn(NONE, later("信息流广告"), false, "关闭", "编辑资料");
        closeIn(NONE, later("新人专享优惠券", "立即领取"), false, "关闭", "我的订单");
        closeIn(NONE, later("会员限时特惠", "立即开通"), false, "暂不需要", "评分");
        closeIn(NONE, later("下载应用广告", "立即下载"), false, "×", "我的下载");
        for (String text : new String[]{"我的优惠券", "会员中心", "已下载", "广告设置",
                "资讯推荐", "赞助名单", "推荐好友", "浮窗设置", "收藏夹"}) {
            closeIn(NONE, later(), false, "关闭", text);
        }
        for (String sensitive : new String[]{"确认支付", "输入密码", "用户协议", "安全验证", "账号登录"}) {
            closeIn(NONE, later(sensitive), true, "×", "广告");
            closeIn(NONE, later(sensitive), false, "关闭", "会员限时特惠", "立即开通");
        }
        for (String cta : new String[]{"立即下载", "立即安装", "立即领取", "立即开通",
                "立即购买", "查看详情", "不感兴趣", "同意", "举报", "继续观看", "领取奖励"}) {
            closeIn(NONE, later(), true, cta, "横幅广告");
        }
        for (String id : new String[]{"btn_download", "btn_delete", "ad_cta", "install_now"}) {
            Rules.Screen s = later();
            Rules.Area a = new Rules.Area(false, true);
            observeBoth(s, a, "广告", "", "");
            localNode(NONE, s, a, "关闭", "", APP + ":id/" + id, false);
        }
        Rules.Screen deceptive = later();
        Rules.Area card = new Rules.Area(false, false);
        observeBoth(deceptive, card, "信息流广告", "", "");
        localNode(NONE, deceptive, card, "×", "立即下载", "", false);
        localNode(NONE, deceptive, card, "确认", "关闭", "", false);
        for (Rules.RewardMode mode : new Rules.RewardMode[]{OFF, AFTER}) {
            closeIn(NONE, media(mode, REWARD_PROMPT), true, "关闭", "广告");
            closeIn(NONE, media(mode, REWARD_PROMPT), false, "×", "悬浮广告");
            closeIn(NONE, media(mode, REWARD_PROMPT), false, "关闭", "新人专享优惠券", "立即领取");
            Rules.Screen blocked = media(mode);
            blocked.protectReward();
            closeIn(NONE, blocked, false, "关闭", "信息流广告");
        }

        // Disabled specialized rules must not fall back to the generic feed rule.
        disabledCase(BANNER, true, "广告");
        disabledCase(FEED, false, "广告");
        disabledCase(FLOATING, false, "浮窗广告");
        disabledCase(MEMBER, false, "会员限时特惠", "立即开通");
        disabledCase(PROMO, false, "新人专享优惠券", "立即领取");
        disabledCase(INSTALL, false, "下载应用广告", "立即下载");
        Rules.Screen off = launch("广告", "上滑查看详情");
        off.setExtras(EnumSet.noneOf(Rules.Kind.class));
        check(NONE, off, "关闭", true);
        Rules.Screen classic = launch();
        classic.setExtras(EnumSet.noneOf(Rules.Kind.class));
        check(SPLASH, classic, "跳过 5s", true);
        Rules.Screen isolated = later();
        isolated.setExtras(EnumSet.of(FEED));
        closeIn(FEED, isolated, false, "×", "信息流广告");
    }

    private static void disabledCase(Rules.Kind disabled, boolean strip, String... labels) {
        Rules.Screen s = later();
        EnumSet<Rules.Kind> enabled = EnumSet.of(BANNER, FEED, FLOATING, PROMO, MEMBER, INSTALL, INTERACTIVE);
        enabled.remove(disabled);
        s.setExtras(enabled);
        closeIn(NONE, s, strip, "关闭", labels);
    }

    private static void layoutCases() {
        appLayout(BANNER, "com.zhihu.android", "ad_container", "img_close_focus");
        appLayout(FLOATING, "com.zhihu.android", "activity_img", "activity_close");
        appLayout(FEED, "com.netease.cloudmusic", "", "iv_ad_close");
        appLayout(MEMBER, "com.jingdong.app.mall", "", "com.jd.lib.cart.feature:id/plus_close");
        appLayout(BANNER, "com.baidu.netdisk", "rl_ad_root", "iv_close");
        appLayout(FLOATING, "com.sankuai.meituan", "live_float_view_container", "close_btn");
        appLayout(FLOATING, "tv.danmaku.bili", "", "live_game_card_close");
        appLayout(BANNER, "com.ximalaya.ting.android", "", "main_play_ad_close_real");
        appLayout(PROMO, "com.jingdong.app.mall", "", "iv_egg_close");
        appLayout(PROMO, "com.sankuai.meituan", "", "marking_sidebar_close");
        appId(SPLASH, "com.nn.accelerator.box", "tobid_splash_skip_ll", true, false);
        appId(NONE, APP, "tobid_splash_skip_ll", true, false);
    }

    private static void specificButtons() {
        Rules.Kind[] types = {BANNER, FEED, FLOATING, PROMO, MEMBER, INSTALL, INTERACTIVE};
        String[] buttons = {"收起横幅广告", "关闭赞助内容", "关闭广告气泡", "关闭红包弹窗",
                "关闭会员推广", "关闭下载推广", "跳过试玩广告"};
        for (int i=0; i<buttons.length; i++) {
            String label = buttons[i];
            check(types[i], later(), label, false);
            node(types[i], later(), "", label, "", true);
            Rules.Screen disabled = later();
            disabled.setExtras(EnumSet.complementOf(EnumSet.of(types[i])));
            check(NONE, disabled, label, true);
            node(NONE, later(), label, "立即下载", "", true);
            for (Rules.RewardMode mode : Rules.RewardMode.values()) {
                check(NONE, media(mode, REWARD_PROMPT), label, true);
            }
        }
        node(NONE, later(), "收起广告", "关闭会员推广", "", true);
        check(NONE, launch("广告","如何关闭互动广告"), "×", true);
        check(INTERACTIVE, launch("广告","长按查看详情"), "跳过", true);
        check(INTERACTIVE, launch("广告","Swipe up to learn more"), "Close", true);
        check(NONE, new Rules.Screen(APP,true,true,true,true,false,OFF), "关闭当前视频广告", true);
        check(NONE, later("广告反馈"), "关闭下载广告", true);
        for (String badId : new String[]{"ad_choices","ad_info","ad_feedback","report_ad","ad_dislike"}) {
            target(false, badId);
        }
    }

    private static void appLayout(Rules.Kind expected, String pkg, String container, String control) {
        String marker = container.isEmpty() ? "" : pkg + ":id/" + container;
        String id = control.contains(":id/") ? control : pkg + ":id/" + control;
        for (String actualPkg : new String[]{pkg, APP}) {
            Rules.Screen s = new Rules.Screen(actualPkg, false, true, true, true, true, OFF);
            Rules.Area area = marker.isEmpty() ? null : new Rules.Area(false, expected == BANNER);
            if (area != null) observeBoth(s, area, "", "", marker);
            localNode(actualPkg.equals(pkg) ? expected : NONE, s, area, "", "", id, false);
        }
        if (!marker.isEmpty()) {
            Rules.Screen split = new Rules.Screen(pkg, false, true, true, true, true, OFF);
            split.observe("", "", marker);
            localNode(NONE, split, new Rules.Area(false, expected == BANNER), "", "", id, false);
        }
    }

    private static void closeIn(Rules.Kind expected, Rules.Screen s, boolean strip, String action,
                                String... labels) {
        Rules.Area area = new Rules.Area(false, strip);
        for (String label : labels) observeBoth(s, area, label, "", "");
        localNode(expected, s, area, action, "", "", false);
    }

    private static void observeBoth(Rules.Screen s, Rules.Area area, String text, String desc, String id) {
        s.observe(text, desc, id);
        if (area != null) area.observe(text, desc, id);
    }

    private static void localNode(Rules.Kind expected, Rules.Screen s, Rules.Area area, String text,
                                  String desc, String id, boolean corner) {
        observeBoth(s, area, text, desc, id);
        Rules.Kind actual = s.match(text, desc, id, corner, area);
        checks++;
        if (expected != actual) {
            failures++;
            System.err.printf("Case %d local [%s | %s | %s, corner=%b] expected %s, got %s%n",
                    checks, text, desc, id, corner, expected, actual);
        }
    }

    private static void transitionCases() {
        for (Rules.RewardMode mode : new Rules.RewardMode[]{OFF, AFTER}) {
            check(NONE, media(mode,"视频广告","看完本条广告即可领取奖励"),"关闭广告",true);
            check(NONE, media(mode,"观看视频","可获得奖励"),"跳过广告",true);
            check(NONE, media(mode,"观看视频","可领取奖励","广告"),"跳过",true);
            check(NONE, media(mode,"Watch a short video to earn a reward"),"Skip ad",true);
            check(NONE, media(mode,"广告","奖励已发放","奖励发放失败"),"×",true);
            Rules.Screen moved = media(mode,"视频广告");
            moved.protectReward();
            check(NONE,moved,"跳过广告",true);
        }
        Rules.Screen onlySdk = media(OFF);
        onlySdk.observe("","","ksad_interstitial_native");
        onlySdk.observe("","","ksad_auto_close_btn");
        node(NONE,onlySdk,"×","","unrelated_close",true);
        node(VIDEO,onlySdk,"","","ksad_auto_close_btn",true);
        node(NONE,media(OFF),"","","ksad_auto_close_btn",true);
        node(NONE,media(OFF, "广告"),"","","tt_reward_video_close",true);
        node(REWARD,media(EARLY, "广告"),"","","tt_reward_video_close",true);
        check(VIDEO,media(OFF),"跳过贴片广告",true);
        check(VIDEO,media(OFF, "片头广告"),"关闭",true);
        check(NONE,media(EARLY),"跳过片头",true);
        check(NONE,new Rules.Screen(APP,true,true,true,true,false,OFF),"跳过视频广告 5s",true);
        node(NONE,new Rules.Screen(APP,true,true,true,true,false,OFF),"","关闭视频广告按钮","",true);
    }

    private static void videoCases() {
        // Later screens must work outside the launch window as well.
        check(VIDEO, media(OFF, "视频广告"), "跳过", true);
        check(VIDEO, media(OFF, "插屏广告"), "关闭", true);
        check(VIDEO, media(OFF, "广告播放结束"), "×", true);
        check(VIDEO, media(OFF), "跳过视频广告", true);
        node(VIDEO, media(OFF, "视频广告"), "", "跳过", "", true);
        Rules.Screen videoOnly = new Rules.Screen(APP, false, false, false, false, true, OFF);
        videoOnly.observe("", "插屏广告", "");
        check(VIDEO, videoOnly, "×", true);

        check(NONE, media(OFF, "视频广告"), "关闭", false);
        check(NONE, media(OFF, "插屏广告"), "跳过", false);
        check(NONE, media(OFF, "视频广告"), "5秒后可跳过", true);
        check(NONE, media(OFF, "视频广告", "安全验证"), "跳过", true);
        check(NONE, media(OFF, "视频广告"), "立即下载", true);
        node(NONE, media(OFF, "广告播放结束"), "×", "立即安装", "", true);
        for (String label : new String[] {"播放结束", "观看课程可获得积分", "短视频", "视频广告设置"}) {
            check(NONE, media(EARLY, label), "关闭", true);
            check(NONE, media(EARLY, label), "跳过", true);
        }
        // A generic ad badge must not make other rules take over a disabled video rule.
        for (String action : new String[] {"跳过", "关闭", "关闭广告", "跳过广告", "跳过视频广告"}) {
            Rules.Screen disabled = new Rules.Screen(APP, true, true, true, true, false, OFF);
            disabled.observe("视频广告", "", "");
            disabled.observe("广告", "", "");
            check(NONE, disabled, action, true);
        }
    }

    private static void rewardCases() {
        check(REWARD, media(EARLY, REWARD_PROMPT), "跳过", true);
        check(REWARD, media(EARLY, "观看完整视频可获得奖励"), "×", true);
        check(REWARD, media(EARLY, "看完广告得奖励"), "关闭", true);
        check(REWARD, media(EARLY, "Watch a video to earn a reward"), "Close", true);
        Rules.Screen rewardOnly = new Rules.Screen(APP, false, false, false, false, false, EARLY);
        rewardOnly.observe("", REWARD_PROMPT, "");
        node(REWARD, rewardOnly, "", "关闭", "", true);

        // Even when another rule would normally match, reward preferences take priority.
        for (Rules.RewardMode mode : new Rules.RewardMode[] {OFF, AFTER}) {
            check(NONE, media(mode, REWARD_PROMPT), "关闭", true);
            check(NONE, media(mode, REWARD_PROMPT, "广告"), "跳过", true);
            check(NONE, media(mode, REWARD_PROMPT, "视频广告"), "跳过广告", true);
            check(NONE, media(mode, REWARD_PROMPT, "插屏广告"), "关闭广告", true);
            check(NONE, media(mode, REWARD_PROMPT, "广告", SHAKE_PROMPT), "×", true);
            check(NONE, media(mode, REWARD_PROMPT, "广告播放结束"), "×", true);
            check(NONE, media(mode, REWARD_PROMPT, "尚未获得奖励"), "关闭广告", true);
            Rules.Screen timed = new Rules.Screen(APP, true, true, true, true, true, mode);
            timed.observe(REWARD_PROMPT, "", "");
            check(NONE, timed, "跳过 5s", true);
        }
        for (String status : new String[] {"奖励已发放", "已获得奖励"}) {
            check(NONE, media(OFF, "广告", status), "关闭广告", true);
            check(REWARD, media(AFTER, "广告", status), "关闭", true);
            check(REWARD, media(EARLY, "广告", status), "×", true);
            check(NONE, media(AFTER, "签到成功", status), "关闭", true);
            check(NONE, media(AFTER, "广告", status), "领取奖励", true);
        }
        check(NONE, media(EARLY, REWARD_PROMPT), "关闭", false);
        check(NONE, media(EARLY, REWARD_PROMPT, "确认支付"), "关闭广告", true);
        for (String action : new String[] {"立即下载", "领取奖励", "继续观看", "免费领取", "安装",
                "5秒后可跳过", "点击查看", "Continue watching", "Claim reward"}) {
            check(NONE, media(EARLY, REWARD_PROMPT), action, true);
        }
        node(NONE, media(EARLY, REWARD_PROMPT), "关闭", "领取奖励", "", true);
        node(NONE, media(EARLY, REWARD_PROMPT), "立即下载", "跳过广告", "", true);
    }

    private static void forfeitCases() {
        check(FORFEIT, media(EARLY, EXIT_WARNING), "放弃奖励", false);
        check(NONE, media(OFF, EXIT_WARNING), "放弃奖励", false);
        check(NONE, media(AFTER, EXIT_WARNING), "放弃奖励", false);
        check(NONE, media(EARLY), "放弃奖励", false);
        check(NONE, media(EARLY, "广告"), "放弃奖励", false);
        check(NONE, media(EARLY, REWARD_PROMPT), "放弃奖励", false);
        check(NONE, media(EARLY, EXIT_WARNING, "输入密码"), "放弃奖励", false);
        for (String action : new String[] {"确认", "确定", "继续观看", "领取奖励", "退出", "放弃", "取消"}) {
            check(NONE, media(EARLY, EXIT_WARNING), action, false);
        }
        node(NONE, media(EARLY, EXIT_WARNING), "放弃奖励", "继续观看", "", false);
        node(NONE, media(EARLY, EXIT_WARNING), "确认", "放弃奖励", "", false);
    }

    private static Rules.Screen media(Rules.RewardMode mode, String... labels) {
        Rules.Screen s = new Rules.Screen(APP, false, true, true, true, true, mode);
        for (String label : labels) s.observe(label, "", "");
        return s;
    }

    private static Rules.Screen launch(String... labels) {
        return screen(true, labels);
    }

    private static Rules.Screen later(String... labels) {
        return screen(false, labels);
    }

    private static Rules.Screen screen(boolean launchWindow, String[] labels) {
        Rules.Screen s = new Rules.Screen(APP, launchWindow, true, true, true);
        for (String label : labels) s.observe(label, "", "");
        return s;
    }

    private static void check(Rules.Kind expected, Rules.Screen s, String text, boolean corner) {
        node(expected, s, text, "", "", corner);
    }

    private static void target(boolean expected, String id) {
        checks++;
        if (Rules.safeTargetId(id) != expected) {
            failures++;
            System.err.printf("Case %d parent ID [%s] expected safe=%b%n", checks, id, expected);
        }
    }

    private static void appId(Rules.Kind expected, String pkg, String id, boolean launch, boolean badge) {
        Rules.Screen s = new Rules.Screen(pkg, launch, true, true, true);
        if (badge) s.observe("广告", "", "");
        node(expected, s, "", "", pkg + ":id/" + id, true);
    }

    private static void node(Rules.Kind expected, Rules.Screen s, String text,
                             String description, String id, boolean corner) {
        s.observe(text, description, id);
        Rules.Kind actual = s.match(text, description, id, corner);
        checks++;
        if (actual != expected) {
            failures++;
            System.err.printf("Case %d [%s | %s | %s, corner=%b] expected %s, got %s%n",
                    checks, text, description, id, corner, expected, actual);
        }
    }
}
