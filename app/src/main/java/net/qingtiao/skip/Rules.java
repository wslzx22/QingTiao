package net.qingtiao.skip;

import java.text.Normalizer;
import java.util.Locale;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.regex.Pattern;

/**
 * Offline, two-pass version of Android-Touch-Helper's keyword check (MIT, Zhengfa Dang).
 * See assets/Android-Touch-Helper-LICENSE.txt and NOTICE.md. Resource ids are cues,
 * never screen coordinates. Text is kept only for the duration of one traversal.
 */
final class Rules {
    enum Kind { NONE, SPLASH, POPUP, SHAKE, VIDEO, REWARD, FORFEIT,
        BANNER, FEED, FLOATING, PROMO, MEMBER, INSTALL, INTERACTIVE }
    enum RewardMode { OFF, AFTER, EARLY }
    private static final Pattern SPACE = Pattern.compile("[\\s\\p{Z}\\u200B-\\u200D\\uFEFF]+");
    private static final String SEC = "[|·,:/()\\-]*[0-9]{1,2}(?:秒|s|sec)?[|·,:/()\\-]*";
    private static final String SKIP = "(?:跳过|略过|skip|スキップ|건너뛰기)";
    private static final String VIDEO_TYPE = "(?:视频|全屏|插屏|贴片|片头|片中|片尾|中插|暂停)";
    private static final Pattern VIDEO_TERM = Pattern.compile(VIDEO_TYPE + "广告|videoad");
    private static final String SKIP_AD = "(?:跳过(?:此|该)?" + VIDEO_TYPE + "?广告|广告跳过|略过广告|skip(?:this)?(?:video)?ads?)";
    private static final Pattern COUNT = Pattern.compile("(?:" + SEC + SKIP + "|" + SKIP + SEC + ")");
    private static final Pattern AD_SKIP = Pattern.compile("(?:(?:" + SEC + ")?" + SKIP_AD + "|" + SKIP_AD + SEC + ")");
    private static final Pattern AD_CLOSE = Pattern.compile("关闭(?:此|该|当前|本条)?" + VIDEO_TYPE + "?广告|广告关闭|关闭广告弹窗|关闭开屏广告|広告を閉じる|광고닫기|(?:close|dismiss)(?:this)?(?:video)?ads?");
    private static final Pattern VIDEO = Pattern.compile(
            "(?:(?:跳过|关闭)(?:此|该|当前|本条)?)?" + VIDEO_TYPE + "广告(?:播放中|剩余[0-9]{1,3}秒|已结束|播放结束)?"
            + "|广告(?:播放中|已播放完毕|已结束|播放结束|播放完毕|剩余[0-9]{1,3}秒)"
            + "|(?:(?:skip|close|dismiss)(?:this)?)?(?:video|interstitial|preroll)ads?|ad(?:finished|ended)");
    private static final Pattern REWARD_PROMPT = Pattern.compile(
            "激励(?:视频|广告)|(?:观看|看完|看|再看|播放)(?:完整|全部|完|短|本条|本段|一个|一段|[0-9]{1,3}秒){0,3}(?:视频|广告|视频广告|广告视频)"
            + ".{0,12}(?:奖励|金币|翻倍|复活|解锁|红包|积分|得[0-9]{1,6}金)"
            + "|(?:再看|还需观看)?[0-9]{1,3}秒后?(?:即可|可|将)?(?:获得|领取|发放|得到)奖励"
            + "|奖励将在?[0-9]{1,3}秒后发放"
            + "|rewarded(?:video|ad)|watch(?:a|an|the)?(?:short|full)?(?:video|ad).{0,16}reward");
    // Fragments may be rendered by separate views. These guard a possible
    // reward page, but do not provide enough evidence to authorize early exit.
    private static final Pattern MAY_REWARD = Pattern.compile(
            "奖励|还需观看|继续观看|观看后解锁|看完领|再看[0-9]{1,3}秒|观看可得|reward|keepwatching|continuewatching");
    private static final Pattern EARNED = Pattern.compile(
            "(?:恭喜(?:你|您)?[,!]?)?(?:奖励已(?:成功)?(?:发放|到账|获得|领取|解锁)|已(?:成功)?(?:获得|领取)奖励|已获得本次奖励)"
            + "(?:[!。]|[,，]可(?:以)?关闭(?:广告|视频)?)?|(?:you(?:'ve|have)?)?earned(?:your|a)?reward[!]?|reward(?:earned|granted|received)[!]?");
    private static final Pattern WARNING = Pattern.compile(
            "(?:提前|现在|立即|中途)?(?:关闭|退出|跳过)(?:视频|广告|视频广告)?[,，]?(?:后|将|则|会|后将){0,2}(?:无法|不能|不可|不会|不能再)(?:获得|领取|得到)(?:本次|此次|任何)?奖励"
            + "|(?:lose|forfeit)(?:your|the)?rewardif(?:you)?(?:close|skip|exit)");
    private static final Pattern GIVE_UP = Pattern.compile("放弃(?:本次)?奖励|放弃奖励并退出|(?:forfeit|giveup)(?:my|the)?reward");
    private static final Pattern REWARD_ID = Pattern.compile("(?:tt|ksad|gdt|csj)_reward(?:ed)?(?:_video|_ad)?_(?:close|skip)(?:_btn|_button|_layout|_view)?");
    private static final Pattern SIMPLE = Pattern.compile(SKIP);
    private static final Pattern CLOSE = Pattern.compile("关闭|close|[x×✕✖✗⨯╳]|閉じる|닫기");
    private static final Pattern BUTTON_SUFFIX = Pattern.compile("[,、]?(?:按钮|button)$");
    private static final Pattern PROMPT = Pattern.compile("摇一摇|摇动手机|晃动手机|晃一晃|翻转手机|摇动设备|扭一扭|扭动手机|扭动或点击|转动手机|转一转|旋转手机|倾斜手机|摇晃手机|shake(?:yourphone)?to");
    private static final Pattern INTERACTION = Pattern.compile(
            "(?:上滑|向上滑动|滑动屏幕|滑一滑|滑动|滑到顶部|左右滑动|点击或上滑|长按|按住|擦一擦|划一划|刮一刮|轻触|拖动滑块)"
            + ".{0,6}(?:了解更多|查看详情|了解详情|跳转|前往|进入第三方|打开应用|去逛逛|进入小程序|立即体验|领取红包)"
            + "|swipeup(?:to)?(?:learnmore|shopnow|viewdetails)|互动广告|滑动广告|试玩广告");
    private static final Pattern OFFER = Pattern.compile("了解(?:更多|详情)|查看详情|跳转|进入(?:第三方|应用|详情)|前往|去逛逛|立即查看|打开(?:应用|详情|第三方)|领红包|领福利|领取奖励|learnmore|viewdetails|openapp");
    private static final Pattern UNSAFE = Pattern.compile("新手引导|新手教程|首次设置|隐私政策|用户协议|确认支付|支付密码|输入密码|输入验证码|同意并继续|账号登录|安全验证|广告设置|个性化广告|skipintro|onboarding|password|sign(in|up)"
            + "|确认订单|提交订单|确认收货|收银台|去支付|支付方式|确认付款|立即付款|自动续费协议|取消订阅|同意并使用|权限申请|申请权限|隐私保护指引|选择感兴趣|选择兴趣|广告反馈|举报广告|广告偏好|广告管理|隐私设置|paymentmethod|confirmorder|adpreferences|consentform");
    private static final Pattern BAD_TARGET_ID = Pattern.compile(
            "下载|打开|详情|安装|支付|同意|领取|登录|购买|继续|片头|教程|注册|授权|确认|删除|允许|设置"
            + "|cta|download|install|buy|pay|purchase|order|checkout|confirm|delete|remove|open|detail"
            + "|submit|send|accept|agree|allow|auth|login|sign_?in|register|continue|intro|subscribe|reward"
            + "|action|positive|next|redirect|link|click|learn_?more|reserve|shop|consent|enable"
            + "|setting|preference|privacy|toggle|switch|disable|no_?ads?|opt_?out|premium|upgrade"
            + "|ad_?choices|ad_?info|feedback|report|like_button|dislike|complaint|uninstall|permission");
    private static final String PREFIX = "(?:(?:tt|ksad|ks|gdt|csj|btn|tv|iv|img|layout|view)_)?";
    private static final Pattern SKIP_ID = Pattern.compile(PREFIX + "(?:splash_(?:ad_)?skip|skip_(?:splash_)?ad|ad_skip|skip_splash)(?:_(?:btn|button|layout|view|tv|text|container))?");
    private static final Pattern CLOSE_ID = Pattern.compile(PREFIX + "(?:ad_close[d]?|close_ad|splash_(?:ad_)?close)(?:_(?:iv|btn|button|view|icon))?");
    private static final Pattern SECONDS_ONLY = Pattern.compile(SEC);

    static String normal(String raw) {
        if (raw == null || raw.isEmpty() || raw.length() > 96) return "";
        return SPACE.matcher(Normalizer.normalize(raw, Normalizer.Form.NFKC))
                .replaceAll("").toLowerCase(Locale.ROOT).replace('過', '过').replace('廣', '广')
                .replace('閉', '闭').replace('關', '关').replace('搖', '摇').replace('機', '机')
                .replace('動', '动').replace('詳', '详').replace('轉', '转').replace('鈕', '钮')
                .replace('獎','奖').replace('勵','励').replace('獲','获').replace('視','视')
                .replace('頻','频').replace('觀','观').replace('發','发').replace('棄','弃')
                .replace('贊','赞').replace('薦','荐').replace('優','优').replace('會','会')
                .replace('員','员').replace('載','载').replace('應','应').replace('懸','悬')
                .replace('時','时').replace('當','当').replace('條','条').replace('點','点')
                .replace('擊','击').replace('頁','页').replace('雲','云');
    }

    private static String id(String raw) {
        if (raw == null || raw.length() > 160) return "";
        return raw.substring(raw.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
    }

    // The clickable wrapper and its label can have different resource names.
    // Only inspect the name, not a package name that happens to contain e.g. "pay".
    static boolean safeTargetId(String raw) {
        return raw == null || (raw.length() <= 160 &&
                (!BAD_TARGET_ID.matcher(id(raw)).find() || REWARD_ID.matcher(id(raw)).matches()));
    }

    private enum Label { EMPTY, SECONDS, SKIP, COUNTDOWN, SKIP_AD, CLOSE, CLOSE_AD, FORFEIT, LATER, OTHER }

    private static Label label(String raw) {
        String value = normal(raw);
        if (value.isEmpty()) return Label.EMPTY;
        value = BUTTON_SUFFIX.matcher(value).replaceFirst("");
        if (SIMPLE.matcher(value).matches()) return Label.SKIP;
        if (CLOSE.matcher(value).matches()) return Label.CLOSE;
        if (COUNT.matcher(value).matches()) return Label.COUNTDOWN;
        if (AD_SKIP.matcher(value).matches() || value.equals("広告をスキップ")
                || value.equals("광고건너뛰기") || value.equals("跳过开屏广告")) return Label.SKIP_AD;
        if (AD_CLOSE.matcher(value).matches() || namedDismiss(value) != Kind.NONE) return Label.CLOSE_AD;
        if (DECLINE.matcher(value).matches()) return Label.LATER;
        if (GIVE_UP.matcher(value).matches()) return Label.FORFEIT;
        if (SECONDS_ONLY.matcher(value).matches()) return Label.SECONDS;
        return Label.OTHER;
    }

    private static final Pattern DECLINE = Pattern.compile(
            "暂不需要|暂不开通|暂不领取|暂不下载|暂不安装|以后再说|暂不考虑|不用了|nothanks|notnow");
    private static final Pattern BADGE = Pattern.compile(
            "广告|广告标识|赞助|赞助推广|付费推广|赞助广告|商业推广|推广广告|赞助内容|广告推广|"
            + "推广|品牌广告|ad|ads|advertisement|sponsored|promoted|sponsoredcontent|paidpromotion|広告|광고");
    private static final Pattern CARD_CLOSE_ID = Pattern.compile(
            "(?:(?:tt|gdt|ksad|iv|btn|img|native|banner|feed|float)_)?(?:ad_close|close_ad)(?:_btn|_icon|_view)?");
    private static final Pattern SALE = Pattern.compile(
            "(?:新人|新客|新用户|专享|限时|全场|今日|新人专享|新人专属)(?:专享|专属|限时)?(?:优惠券|红包|礼包|福利|大礼包|券包|特惠|优惠大礼包|满减券)"
            + "|限时抢购|限时秒杀|领券立减|新人领券|领券中心特惠|购物领红包|大促专场|新人专享[0-9]{1,4}元优惠券"
            + "|welcomediscount|limitedtimeoffer|newusercoupon");
    private static final Pattern MEMBER_OFFER = Pattern.compile(
            "(?:vip|svip|plus|超级|大|黄金|尊享|连续包月)?(?:会员|vip)(?:开通|首月|首购|续费|限时|专属|专享|新人){0,2}"
            + "(?:优惠|特惠|限时优惠|限时特惠|促销|折扣|半价|免费试用|首月[0-9]{1,3}元|低至[0-9]{1,3}元)"
            + "|限时开通会员|会员开通特惠|免费领b站大会员|开通vip享优惠|开通会员享特权|membershipoffer|premiumtrial");
    private static final Pattern APP_OFFER = Pattern.compile(
            "下载应用广告|应用下载推广|应用推广|游戏下载广告|下载安装广告|推荐下载|下载推荐|应用推荐广告|热门应用推荐"
            + "|下载app享优惠|下载客户端领福利|打开app领红包|应用安装广告|appinstallad|sponsoredapp");

    private static Kind namedDismiss(String value) {
        switch (value) {
            case "收起广告": case "折叠广告": case "关闭横幅广告": case "关闭底部广告":
            case "关闭顶部广告": case "收起横幅广告": case "collapsead": case "closebannerad":
                return Kind.BANNER;
            case "关闭信息流广告": case "关闭推广卡片": case "隐藏此广告":
            case "关闭赞助内容": case "关闭这条广告": case "hidethisad": return Kind.FEED;
            case "关闭广告浮窗": case "关闭悬浮广告": case "关闭浮窗广告":
            case "关闭悬浮窗广告": case "关闭浮层广告": case "关闭广告气泡": return Kind.FLOATING;
            case "关闭活动推广": case "关闭优惠券弹窗": case "关闭红包弹窗": return Kind.PROMO;
            case "关闭会员推广": case "关闭vip热剧推荐": case "关闭会员广告": return Kind.MEMBER;
            case "关闭下载广告": case "关闭应用推广": case "关闭下载推广": return Kind.INSTALL;
            case "跳过互动广告": case "关闭互动广告": case "跳过试玩广告": return Kind.INTERACTIVE;
            default: return Kind.NONE;
        }
    }

    /** Evidence scoped to a small non-scrolling group of related controls.
     * There is never an Area for the entire window. */
    static final class Area {
        final boolean compact, strip;
        final HashSet<String> ids = new HashSet<>();
        boolean clock, badge, banner, feed, floating, sale, member, install;
        boolean couponAction, joinAction, getAction;
        Area(boolean compact, boolean strip) { this.compact = compact; this.strip = strip; }

        void observe(String text, String desc, String viewId) {
            collect(normal(text)); collect(normal(desc));
            String key = id(viewId);
            if (key.isEmpty()) return;
            ids.add(key);
            switch(key) {
                case "ad_logo": case "ad_tag": case "tt_ad_logo": case "ksad_ad_label":
                case "gdt_ad_logo": case "ad_badge": case "ad_label": badge = true; break;
                case "banner_ad": case "ad_banner_container": case "novelad_banner_ad_text": banner = true; break;
                case "native_ad_image": case "native_ad_title": case "item_ad_title":
                case "view_ad_title": case "feed_ad_container": feed = true; break;
                case "float_ad_img": case "index_drag_ad_iv": case "float_ad_container": floating = true; break;
            }
        }
        private void collect(String v) {
            if (v.isEmpty() || v.length() > 40) return;
            if (compact && SECONDS_ONLY.matcher(v).matches() && (v.contains("秒") || v.contains("s"))) clock = true;
            if (BADGE.matcher(v).matches()) badge = true;
            if (SALE.matcher(v).matches()) sale = true;
            if (MEMBER_OFFER.matcher(v).matches()) member = true;
            if (APP_OFFER.matcher(v).matches()) install = true;
            switch (v) {
                case "横幅广告": case "底部广告": case "顶部广告": case "通栏广告":
                case "bannerad": banner = true; break;
                case "信息流广告": case "原生广告": case "推荐广告": case "nativead": feed = true; break;
                case "悬浮广告": case "悬浮窗广告": case "浮层广告": case "浮窗广告":
                case "广告气泡": case "悬浮球广告": case "floatingad": floating = true; break;
                case "去领取": case "立即领取": case "去抢购": case "马上领取": case "立即抢购":
                case "立即领券": case "领取优惠券": case "一键领取": case "抢红包": case "claimnow": couponAction = true; break;
                case "立即开通": case "立即续费": case "立即体验": case "开通会员":
                case "开通vip": case "免费试用": case "限时开通": case "joinnow": case "startfreetrial": joinAction = true; break;
                case "立即下载": case "立即安装": case "下载安装": case "下载app": case "下载客户端":
                case "免费安装": case "下载体验": case "installnow": case "downloadnow": getAction = true; break;
            }
        }
        Kind localKind() {
            if (member && joinAction) return Kind.MEMBER;
            if (sale && couponAction) return Kind.PROMO;
            if (install && getAction) return Kind.INSTALL;
            if (floating) return Kind.FLOATING;
            if (banner) return Kind.BANNER;
            if (feed) return Kind.FEED;
            if (badge) return strip ? Kind.BANNER : Kind.FEED;
            return Kind.NONE;
        }

        boolean hasContext() {
            return clock || localKind()!=Kind.NONE || ids.contains("ad_container") || ids.contains("activity_img")
                    || ids.contains("rl_ad_root") || ids.contains("live_float_view_container")
                    || ids.contains("home_ad_dialog_pager");
        }
    }

    private static Kind layout(String pkg, String key, Area area) {
        switch(pkg) {
            case "com.zhihu.android":
                if (key.equals("tv_ad_close")) return Kind.POPUP;
                if (area!=null && key.equals("img_close_focus") && area.ids.contains("ad_container")) return Kind.BANNER;
                if (area!=null && key.equals("activity_close") && area.ids.contains("activity_img")) return Kind.FLOATING;
                break;
            case "com.netease.cloudmusic":
                if (key.equals("iv_ad_close") || key.equals("adcloseiv")) return Kind.FEED;
                break;
            case "com.jingdong.app.mall":
                if (key.equals("plus_close")) return Kind.MEMBER;
                if (key.equals("iv_egg_close")) return Kind.PROMO;
                break;
            case "com.baidu.netdisk":
                if (area!=null && key.equals("iv_close") && area.ids.contains("rl_ad_root")) return Kind.BANNER;
                break;
            case "com.sankuai.meituan":
                if (key.equals("marking_sidebar_close")) return Kind.PROMO;
                if (area!=null && key.equals("close_btn") && area.ids.contains("live_float_view_container")) return Kind.FLOATING;
                break;
            case "tv.danmaku.bili":
                if (key.equals("shopping_close") || key.equals("live_game_card_close")) return Kind.FLOATING;
                break;
            case "com.ximalaya.ting.android":
                if (key.equals("main_play_ad_close_real")) return Kind.BANNER;
                break;
        }
        if (area==null) return Kind.NONE;
        if (key.equals("close_float_ad_img") && area.ids.contains("float_ad_img")
                || key.equals("index_drag_ad_iv_close") && area.ids.contains("index_drag_ad_iv")) return Kind.FLOATING;
        if (key.equals("novel_banner_ad_close") && area.ids.contains("novelad_banner_ad_text")) return Kind.BANNER;
        if (key.equals("item_ad_close") && area.ids.contains("item_ad_title") ||
                key.equals("view_ad_close") && area.ids.contains("view_ad_title")) return Kind.FEED;
        if (key.equals("iv_home_ad_close") && area.ids.contains("home_ad_dialog_pager")) return Kind.POPUP;
        return Kind.NONE;
    }

    static final class Screen {
        private EnumSet<Kind> extras = EnumSet.range(Kind.BANNER, Kind.INTERACTIVE);
        private boolean interaction;
        void setExtras(EnumSet<Kind> enabled) {extras=enabled.clone();}
        private Kind enabled(Kind k) {
            if (k==Kind.POPUP) return popupOn?k:Kind.NONE;
            return extras.contains(k) ? k : Kind.NONE;
        }
        private final String pkg;
        private final boolean launch, splashOn, popupOn, shakeOn, videoOn;
        private final RewardMode mode;
        private boolean ad, motion, motionOffer, unsafe;
        private boolean video, reward, earned, warning, blocked, pendingReward, maybeReward;
        private boolean ksInterstitial, ksClose, ttLogo, ttClose, gdtMedia, gdtClose;

        Screen(String pkg, boolean launch, boolean splashOn, boolean popupOn, boolean shakeOn) {
            this(pkg, launch, splashOn, popupOn, shakeOn, true, RewardMode.OFF);
        }

        Screen(String pkg, boolean launch, boolean splashOn, boolean popupOn, boolean shakeOn,
               boolean videoOn, RewardMode mode) {
            this.pkg = pkg;
            this.launch = launch;
            this.splashOn = splashOn;
            this.popupOn = popupOn;
            this.shakeOn = shakeOn;
            this.videoOn = videoOn;
            this.mode = mode;
        }

        void observe(String text, String description, String viewId) {
            evidence(normal(text));
            evidence(normal(description));
            String key = id(viewId);
            ksInterstitial |= key.equals("ksad_interstitial_native");
            ksClose |= key.equals("ksad_auto_close_btn");
            ttLogo |= key.equals("tt_ad_logo");
            ttClose |= key.equals("tt_video_ad_close_layout");
            gdtMedia |= key.equals("gdt_media_view");
            gdtClose |= key.equals("gdt_btn_close");
            if (key.contains("reward_video") || key.contains("rewarded_ad")
                    || key.contains("reward_ad_") || REWARD_ID.matcher(key).matches()) reward = true;
            if (key.equals("ad_logo") || key.equals("ad_tag") || key.equals("tt_ad_logo")
                    || key.equals("splash_ad_container") || key.equals("ksad_ad_label")) ad = true;
        }

        private void evidence(String value) {
            if (value.isEmpty()) return;
            if (UNSAFE.matcher(value).find()) unsafe = true;
            if (value.length() <= 44 && INTERACTION.matcher(value).matches()) interaction = true;
            String control = BUTTON_SUFFIX.matcher(value).replaceFirst("");
            if (VIDEO.matcher(control).matches() ||
                    (AD_SKIP.matcher(control).matches() && VIDEO_TERM.matcher(control).find())) video = true;
            if (REWARD_PROMPT.matcher(value).find()) reward = true;
            if (EARNED.matcher(value).matches()) earned = true;
            if (MAY_REWARD.matcher(value).find()) maybeReward = true;
            if (WARNING.matcher(value).find()) warning = true;
            if (value.contains("未获得奖励") || value.contains("奖励发放失败") ||
                    value.contains("奖励未到账") || value.contains("奖励发放中")
                    || value.contains("rewardpending")) pendingReward = true;
            if (value.equals("广告") || value.equals("广告标识") || value.equals("advertisement")
                    || value.equals("ad") || value.equals("开屏广告") || value.equals("赞助广告")) ad = true;
            if (value.length() <= 44 && PROMPT.matcher(value).find()) {
                motion = true;
                // Unrelated "查看详情" links elsewhere on the page aren't evidence.
                motionOffer |= OFFER.matcher(value).find();
            }
        }

        private boolean videoScreen() {
            return video || (ksInterstitial && ksClose) || (ttLogo && ttClose) || (gdtMedia && gdtClose);
        }
        boolean hasRewardSignal() { return reward || warning || pendingReward || maybeReward || earned; }
        boolean mayConfirmExit() {return mode == RewardMode.EARLY && reward && !earned && !warning;}
        // Past prompts can veto generic rules, never authorize a click on a different page.
        void protectReward() { blocked = true; }

        Kind match(String text, String description, String viewId, boolean corner) {
            return match(text,description,viewId,corner,null);
        }

        Kind match(String text, String description, String viewId, boolean corner, Area area) {
            if (unsafe || tooLong(text) || tooLong(description) || !safeTargetId(viewId)) return Kind.NONE;
            Label t = label(text), d = label(description);
            if (t == Label.OTHER || d == Label.OTHER) return Kind.NONE;
            if (warning || t == Label.FORFEIT || d == Label.FORFEIT) {
                boolean giveUp = (t == Label.FORFEIT && (d == Label.EMPTY || d == Label.FORFEIT))
                        || (d == Label.FORFEIT && t == Label.EMPTY);
                return warning && giveUp && mode == RewardMode.EARLY && !earned ? Kind.FORFEIT : Kind.NONE;
            }
            boolean explicitSkip = t == Label.SKIP_AD || d == Label.SKIP_AD;
            boolean explicitClose = t == Label.CLOSE_AD || d == Label.CLOSE_AD;
            boolean later = t == Label.LATER || d == Label.LATER;
            if (later && !((t == Label.LATER || t == Label.EMPTY) && (d == Label.LATER || d == Label.EMPTY)))
                return Kind.NONE;
            boolean simple = t == Label.SKIP || d == Label.SKIP;
            boolean close = t == Label.CLOSE || d == Label.CLOSE;
            boolean timed = t == Label.COUNTDOWN || d == Label.COUNTDOWN
                    || (simple && (t == Label.SECONDS || d == Label.SECONDS));
            boolean skipLabel = explicitSkip || simple || timed;
            boolean closeLabel = explicitClose || close;
            if (skipLabel && closeLabel) return Kind.NONE;
            boolean empty = !skipLabel && !closeLabel && !later;
            String key = id(viewId);
            boolean skipId = SKIP_ID.matcher(key).matches() || appSkipId(key);
            boolean closeId = CLOSE_ID.matcher(key).matches() || (launch && (
                    ("com.cainiao.wireless".equals(pkg) && key.equals("homesplash_close_fullscreen"))
                    || ("net.csdn.csdnplus".equals(pkg) && key.equals("vlion_ad_closed"))));
            if ((skipId && closeLabel) || (closeId && skipLabel)) return Kind.NONE;
            boolean mediaId = (ksInterstitial && key.equals("ksad_auto_close_btn"))
                    || (ttLogo && key.equals("tt_video_ad_close_layout"))
                    || (gdtMedia && key.equals("gdt_btn_close"));
            boolean dismissMedia = explicitSkip || explicitClose || (corner && (simple || close || timed ||
                    ((mediaId || REWARD_ID.matcher(key).matches() || closeId || skipId)
                    && t == Label.EMPTY && d == Label.EMPTY)));
            if (explicitClose) {
                Kind named = namedDismiss(BUTTON_SUFFIX.matcher(normal(text)).replaceFirst(""));
                Kind described = namedDismiss(BUTTON_SUFFIX.matcher(normal(description)).replaceFirst(""));
                if (named != Kind.NONE && described != Kind.NONE && named != described) return Kind.NONE;
                if (named != Kind.NONE || described != Kind.NONE) {
                    if (hasRewardSignal() || blocked) return Kind.NONE;
                    return enabled(named!=Kind.NONE?named:described);
                }
            }
            if (hasRewardSignal() || blocked) {
                if (mode == RewardMode.OFF || !dismissMedia || pendingReward || later
                        || area!=null && area.localKind()!=Kind.NONE) return Kind.NONE;
                if (earned && (reward || ad || videoScreen() || explicitClose || explicitSkip)) return Kind.REWARD;
                if (mode == RewardMode.EARLY && reward) return Kind.REWARD;
                return Kind.NONE;
            }
            if (later) {
                if(area==null || videoScreen() || motion || interaction) return Kind.NONE;
                Kind local = area.localKind();
                return local==Kind.PROMO || local==Kind.MEMBER || local==Kind.INSTALL ? enabled(local) : Kind.NONE;
            }
            // A generic badge must not override a more specific disabled category.
            if (videoScreen())
                return videoOn && dismissMedia && (video || mediaId || explicitClose || explicitSkip)
                    ? Kind.VIDEO : Kind.NONE;
            if (interaction && (ad || explicitSkip || explicitClose || closeId || skipId))
                return dismissMedia ? enabled(Kind.INTERACTIVE) : Kind.NONE;
            boolean shake = motion && (ad || (launch && motionOffer) || explicitSkip || explicitClose || skipId || closeId);
            boolean blank = t == Label.EMPTY && d == Label.EMPTY;
            if (!shake && (close || explicitClose || blank) && !timed && !skipId) {
                Kind scoped = layout(pkg,key,area);
                if (scoped!=Kind.NONE) return enabled(scoped);
                if (area!=null && area.localKind()!=Kind.NONE
                        && (close || explicitClose || CARD_CLOSE_ID.matcher(key).matches()))
                    return enabled(area.localKind());
            }
            if (!shake && launch && simple && corner && area!=null && area.compact && area.clock)
                return splashOn?Kind.SPLASH:Kind.NONE;
            boolean skip = explicitSkip || (corner && ((timed && (launch || ad || shake))
                    || (simple && (ad || shake)) || (skipId && (simple || timed || empty))));
            boolean dismiss = explicitClose || (corner && ((closeId && (empty || close)) || (shake && close)));
            if (!skip && !dismiss) return Kind.NONE;
            if (shake) return shakeOn ? Kind.SHAKE : Kind.NONE;
            if (skip) return splashOn ? Kind.SPLASH : Kind.NONE;
            return popupOn ? Kind.POPUP : Kind.NONE;
        }

        // App-specific layout examples: github.com/GuoXiCheng/SKIP/blob/main/app/src/main/assets/skip_config_v3.yaml
        private boolean appSkipId(String key) {
            if (!launch) return false;
            if ("com.zhihu.android".equals(pkg) && key.equals("btn_skip")) return true;
            if ("com.xingin.xhs".equals(pkg) && key.equals("splash_count_down_view")) return true;
            if ("com.nn.accelerator.box".equals(pkg) && (key.equals("tobid_splash_skip_ll") ||
                    key.equals("ms_skipview"))) return true;
            if (!ad) return false; // Generic names, e.g. countdowns, are also used outside ads.
            return ("tv.danmaku.bili".equals(pkg) && key.equals("count_down"))
                    || ("com.smzdm.client.android".equals(pkg) && key.equals("tv_skip"))
                    || ("io.dushu.fandengreader".equals(pkg) && key.equals("layout_skip"))
                    || ("com.jd.app.reader".equals(pkg) && key.equals("mjumpbtn"));
        }

        private boolean tooLong(String raw) { return raw != null && raw.length() > 40; }
    }
}
