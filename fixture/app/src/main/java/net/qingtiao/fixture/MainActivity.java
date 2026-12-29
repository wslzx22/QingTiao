package net.qingtiao.fixture;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

/** Standalone mock screens. Every click target only reports the result locally. */
public final class MainActivity extends Activity {
    private static final String TAG = "QingFixture";
    private static final int CORNER = Gravity.TOP | Gravity.RIGHT;
    private static final int FOOT = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
    private static final String REWARD_PROMPT = "观看视频可获得奖励";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showCase(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        showCase(intent);
    }

    private void showCase(Intent intent) {
        String requested = intent.getStringExtra("mode");
        final String mode = requested == null ? "splash" : requested;
        FrameLayout screen = new FrameLayout(this);
        screen.setKeepScreenOn(true);
        screen.setFitsSystemWindows(true);
        screen.setBackgroundColor(0xffecf4f3);
        TextView title = label("QA", 62);
        if ("popup".equals(mode)) title.setTranslationY(-dp(84));
        screen.addView(title, at(Gravity.CENTER, 0));

        View.OnClickListener report = view -> {
            if (!view.isAttachedToWindow()) return;
            String result = "clicked:" + mode;
            screen.setClickable(false);
            screen.removeAllViews();
            screen.addView(label(result, 24), at(Gravity.CENTER, 0));
            Log.i(TAG, result);
        };
        View.OnClickListener wrong = view -> {
            if (!view.isAttachedToWindow()) return;
            String result = "wrong:" + mode;
            screen.removeAllViews();
            screen.addView(label(result, 24), at(Gravity.CENTER, 0));
            Log.i(TAG, result);
        };

        switch (mode) {
            case "sibling": {
                screen.removeView(title);
                FrameLayout group = card(screen, 326, 156, Gravity.CENTER, 0);
                group.setBackgroundColor(0xffd3e6e3);
                FrameLayout left = card(group, 148, 136, Gravity.LEFT | Gravity.CENTER_VERTICAL, 10);
                FrameLayout right = card(group, 148, 136, Gravity.RIGHT | Gravity.CENTER_VERTICAL, 10);
                left.addView(label("广告", 12), at(Gravity.BOTTOM | Gravity.LEFT, 10));
                left.addView(label("春日新品", 16), at(Gravity.CENTER, 0));
                right.addView(label("阅读历史", 16), at(Gravity.CENTER, 0));
                smallControl(right, "×", 32, CORNER, 6, report);
                break;
            }
            case "misleading": {
                screen.removeView(title);
                screen.addView(label("怎样关闭互动广告", 21), at(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 82));
                FrameLayout ad = card(screen, 300, 122, Gravity.CENTER, 0);
                ad.addView(label("广告", 12), at(Gravity.BOTTOM | Gravity.LEFT, 10));
                ad.addView(label("春日新品", 16), at(Gravity.CENTER, 0));
                smallControl(screen, "×", 32, CORNER, 16, report);
                break;
            }
            case "rewardnamed":
                screen.removeView(title);
                screen.addView(label(REWARD_PROMPT, 18), at(FOOT, 100));
                screen.addView(button("关闭会员推广", report), at(Gravity.CENTER, 0));
                break;
            case "adinfo": {
                FrameLayout ad = card(screen, 320, 70, FOOT, 12);
                ad.addView(label("广告", 12), at(Gravity.CENTER_VERTICAL | Gravity.LEFT, 10));
                ad.addView(label("春日新品", 16), at(Gravity.CENTER, 0));
                smallControl(ad, "广告反馈", 78, CORNER, 6, report);
                break;
            }
            case "appupdate": {
                screen.removeView(title);
                FrameLayout prompt = card(screen, 290, 170, Gravity.CENTER, 0);
                prompt.addView(label("发现新版本", 19), at(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 38));
                prompt.addView(button("立即下载", wrong), at(FOOT, 18));
                smallControl(prompt, "关闭", 50, CORNER, 6, report);
                break;
            }
            case "collapse":
                screen.removeView(title);
                screen.addView(button("收起广告", report), at(Gravity.CENTER, 0));
                break;
            case "playable":
                cornerCase(screen, "试玩广告", "跳过", report);
                screen.addView(label("广告", 12), at(Gravity.BOTTOM | Gravity.LEFT, 18));
                break;
            case "banner": {
                FrameLayout banner = card(screen, 320, 70, FOOT, 12);
                banner.addView(label("广告", 11), at(Gravity.CENTER_VERTICAL | Gravity.LEFT, 10));
                banner.addView(label("春日新品已上线", 15), at(Gravity.CENTER, 0));
                smallControl(banner, "×", 32, CORNER, 4, report);
                break;
            }
            case "englishbanner": {
                FrameLayout banner = card(screen, 166, 50, FOOT, 12);
                banner.addView(label("Sponsored", 13), at(Gravity.CENTER_VERTICAL | Gravity.LEFT, 10));
                smallControl(banner, "Close", 62, Gravity.CENTER_VERTICAL | Gravity.RIGHT, 6, report);
                break;
            }
            case "feed":
            case "unrelatedx": {
                screen.removeView(title);
                FrameLayout feed = card(screen, 310, 150, Gravity.CENTER, 0);
                feed.addView(label("发现好物", 19), at(Gravity.CENTER, 0));
                boolean unrelated = "unrelatedx".equals(mode);
                feed.addView(label(unrelated ? "广告" : "赞助推广", 12),
                        at(Gravity.LEFT | Gravity.BOTTOM, 12));
                if (unrelated) smallControl(screen, "×", 32, CORNER, 16, report);
                else smallControl(feed, "关闭", 50, CORNER, 6, report);
                break;
            }
            case "floatad": {
                FrameLayout bubble = card(screen, 110, 86, Gravity.RIGHT | Gravity.CENTER_VERTICAL, 8);
                bubble.addView(label("悬浮广告", 14), at(FOOT, 15));
                smallControl(bubble, "×", 32, CORNER, 4, report);
                break;
            }
            case "promo":
            case "member":
            case "installad":
            case "paymentpromo":
            case "consent":
            case "rewardpromo": {
                screen.removeView(title);
                FrameLayout panel = card(screen, 290, 170, Gravity.CENTER, 0);
                boolean member = "member".equals(mode);
                boolean reward = "rewardpromo".equals(mode);
                boolean install = "installad".equals(mode) || "consent".equals(mode);
                String heading = (member || reward) ? "会员限时特惠" :
                        install ? "下载应用广告" : "新人专享优惠券";
                panel.addView(label(heading, 19), at(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 38));
                if (reward) {
                    panel.addView(label(REWARD_PROMPT, 15), at(FOOT, 34));
                } else {
                    String action = "paymentpromo".equals(mode) ? "确认支付" :
                            member ? "立即开通" : install ? "立即下载" : "立即领取";
                    panel.addView(button(action, wrong), at(member ? Gravity.RIGHT | Gravity.BOTTOM : FOOT, 18));
                }
                if ("consent".equals(mode)) panel.addView(label("用户协议", 14), at(Gravity.CENTER, 0));
                if (member) smallControl(panel, "暂不需要", 90, Gravity.LEFT | Gravity.BOTTOM, 22, report);
                else if ("consent".equals(mode)) smallControl(panel, "关闭", 50, CORNER, 6, report);
                else smallControl(panel, "×", 32, CORNER, 6, report);
                break;
            }
            case "swipead":
                cornerCase(screen, "上滑查看详情", "关闭", report);
                screen.addView(label("广告", 12), at(Gravity.BOTTOM | Gravity.LEFT, 18));
                break;
            case "splashbare": {
                FrameLayout timer = card(screen, 104, 42, CORNER, 16);
                timer.addView(label("5s", 14), at(Gravity.CENTER_VERTICAL | Gravity.LEFT, 10));
                smallControl(timer, "跳过", 56, Gravity.CENTER_VERTICAL | Gravity.RIGHT, 5, report);
                break;
            }
            case "article":
            case "ordinarycoupon":
            case "notad": {
                screen.removeView(title);
                FrameLayout panel = card(screen, 290, 170, Gravity.CENTER, 0);
                boolean order = "ordinarycoupon".equals(mode);
                panel.addView(label(order ? "优惠券" : "article".equals(mode) ?
                        "怎样关闭广告和推广" : "猜你喜欢", 17), at(Gravity.CENTER, 0));
                if (order) panel.addView(label("订单详情", 14), at(Gravity.TOP | Gravity.LEFT, 14));
                smallControl(panel, order ? "关闭" : "×", order ? 50 : 32, CORNER, 6, report);
                break;
            }
            case "splash":
                screen.addView(button("跳过 5s", report), at(CORNER, 16));
                break;
            case "shake":
            case "blocked":
                screen.addView(label("广告", 13), at(Gravity.BOTTOM | Gravity.LEFT, 18));
                screen.addView(label("摇一摇 了解详情", 20), at(FOOT, 100));
                if ("shake".equals(mode)) {
                    screen.addView(button("关闭", report), at(CORNER, 16));
                } else {
                    screen.addView(button("立即下载", report), at(FOOT, 32));
                }
                break;
            case "popup":
                screen.addView(button("关闭广告", report), at(Gravity.CENTER, 0));
                break;
            case "reward":
                cornerCase(screen, REWARD_PROMPT, "跳过", report);
                break;
            case "rewardclose":
                cornerCase(screen, "观看完整视频可获得奖励", "×", report);
                break;
            case "rewarddone":
                screen.addView(label("广告", 13), at(Gravity.BOTTOM | Gravity.LEFT, 18));
                cornerCase(screen, "奖励已发放", "×", report);
                break;
            case "rewardchange":
                TextView rewardState = label(REWARD_PROMPT, 20);
                screen.addView(rewardState, at(FOOT, 100));
                screen.addView(label("广告", 13), at(Gravity.BOTTOM | Gravity.LEFT, 18));
                screen.addView(button("×", view -> {
                    if (!view.isAttachedToWindow()) return;
                    if (REWARD_PROMPT.contentEquals(rewardState.getText())) {
                        Log.i(TAG, "early:rewardchange");
                    }
                    report.onClick(view);
                }), at(CORNER, 16));
                rewardState.postDelayed(() -> {
                    if (!rewardState.isAttachedToWindow()) return;
                    rewardState.setText("奖励已发放");
                    Log.i(TAG, "earned:rewardchange");
                }, 1500);
                break;
            case "rewardfade":
                TextView hint = label(REWARD_PROMPT, 20);
                screen.addView(hint, at(FOOT, 100));
                screen.addView(button("跳过广告", report), at(CORNER, 16));
                hint.postDelayed(() -> {
                    if (hint.isAttachedToWindow()) hint.setText("广告");
                }, 900);
                break;
            case "ordinary":
                cornerCase(screen, "广告", "×", report);
                break;
            case "rewardexit":
                exitPrompt(screen, report, false);
                break;
            case "rewarddialog":
                cornerCase(screen, REWARD_PROMPT, "关闭", view -> {
                    if (!view.isAttachedToWindow()) return;
                    exitPrompt(screen, report, true);
                    Log.i(TAG, "confirm:rewarddialog");
                });
                break;
            case "interstitial":
                cornerCase(screen, "插屏广告", "关闭", report);
                break;
            case "video":
                cornerCase(screen, "视频广告", "跳过", report);
                break;
            case "endcard":
                cornerCase(screen, "广告播放结束", "×", report);
                break;
            case "rewardwatch":
            case "rewardclaim":
                screen.addView(label(REWARD_PROMPT, 20), at(FOOT, 106));
                screen.addView(button("rewardwatch".equals(mode) ? "继续观看" : "领取奖励", report),
                        at(FOOT, 36));
                break;
            case "novideo":
                cornerCase(screen, "观看课程可获得积分", "跳过", report);
                break;
            case "normalclose":
                cornerCase(screen, "播放结束", "×", report);
                break;
            case "rewardwait":
                cornerCase(screen, REWARD_PROMPT, "5秒后可跳过", report).setEnabled(false);
                break;
            case "late":
                screen.postDelayed(()->{
                    if(screen.isAttachedToWindow())screen.addView(button("Skip Ad",report),at(CORNER,16));
                },900);
                break;
            case "wrongdesc":
                Button contradiction = button("确认",report);
                contradiction.setContentDescription("关闭广告");
                screen.addView(contradiction, at(CORNER,16));
                break;
            case "check":
                CheckBox box = new CheckBox(this);
                box.setText("关闭广告");
                box.setOnClickListener(report);
                screen.addView(box, at(CORNER,16));
                break;
            case "parent":
            case "trap":
                FrameLayout holder = new FrameLayout(this);
                holder.setOnClickListener(report);
                if("trap".equals(mode)) holder.setId(R.id.ad_download);
                TextView child=label("跳过广告",15);
                child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
                holder.addView(child,at(Gravity.CENTER,6));
                screen.addView(holder, at(CORNER,16));
                break;
            case "skipid":
                Button blank = button("", report);
                blank.setId(R.id.tt_splash_skip_btn);
                screen.addView(blank, at(CORNER, 16));
                break;
            case "negative":
                screen.addView(button("跳过", report), at(CORNER, 16));
                screen.addView(label("新手引导", 20), at(FOOT, 64));
                break;
            case "distract":
                screen.setOnClickListener(report);
                TextView decoy = label("跳过广告", 14);
                decoy.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
                screen.addView(decoy, at(CORNER, 16));
                break;
            case "password":
                EditText field = new EditText(this);
                field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                field.setHint("密码");
                field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
                field.setFocusable(false);
                field.setClickable(false);
                field.setMinWidth(dp(180));
                screen.addView(field, at(FOOT, 64));
                screen.addView(button("跳过广告", report), at(CORNER, 16));
                break;
            default:
                title.setText("Unknown mode");
                setContentView(screen);
                return;
        }
        setContentView(screen);
        Log.i(TAG, "ready:" + mode);
    }

    // Explicitly retain this container in the accessibility tree so the tests
    // can distinguish a local dismiss button from an unrelated page control.
    private FrameLayout card(FrameLayout screen, int width, int height, int gravity, int margin) {
        FrameLayout panel = new FrameLayout(this);
        panel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        panel.setBackgroundColor(0xffffffff);
        FrameLayout.LayoutParams position = at(gravity, margin);
        position.width = dp(width);
        position.height = dp(height);
        screen.addView(panel, position);
        return panel;
    }

    private void smallControl(FrameLayout parent, String text, int width, int gravity, int margin,
                              View.OnClickListener listener) {
        Button control = button(text, listener);
        control.setMinWidth(0);
        control.setMinHeight(0);
        control.setPadding(0, 0, 0, 0);
        control.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams position = at(gravity, margin);
        position.width = dp(width);
        position.height = dp(32);
        parent.addView(control, position);
    }

    private Button cornerCase(FrameLayout screen, String prompt, String action, View.OnClickListener listener) {
        screen.addView(label(prompt, 20), at(FOOT, 100));
        Button control = button(action, listener);
        screen.addView(control, at(CORNER, 16));
        return control;
    }

    private void exitPrompt(FrameLayout screen, View.OnClickListener report, boolean withContinue) {
        // Keep the same window. The second step must respond to a content change.
        screen.removeAllViews();
        LinearLayout group = new LinearLayout(this);
        group.setOrientation(LinearLayout.VERTICAL);
        group.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView prompt = label("提前关闭将无法获得奖励", 20);
        prompt.setPadding(0, 0, 0, dp(18));
        group.addView(prompt, WRAP_CONTENT, WRAP_CONTENT);
        group.addView(button("放弃奖励", report), WRAP_CONTENT, WRAP_CONTENT);
        if (withContinue) {
            Button keep = button("继续观看", view -> {
                if (!view.isAttachedToWindow()) return;
                screen.removeAllViews();
                screen.addView(label("wrong:rewarddialog", 24), at(Gravity.CENTER, 0));
                Log.i(TAG, "wrong:rewarddialog");
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT);
            params.topMargin = dp(12);
            group.addView(keep, params);
        }
        screen.addView(group, at(Gravity.CENTER, 12));
    }

    private TextView label(String text, int size) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(size);
        label.setTextColor(0xff164a47);
        return label;
    }

    private Button button(String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(text);
        button.setTextSize(14);
        button.setTextColor(0xffffffff);
        button.setBackgroundColor(0xff164a47);
        button.setMinWidth(dp(64));
        button.setMinHeight(dp(36));
        button.setPadding(dp(10), 0, dp(10), 0);
        button.setOnClickListener(listener);
        return button;
    }

    private FrameLayout.LayoutParams at(int gravity, int margin) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, gravity);
        int px = dp(margin);
        if (gravity == FOOT) params.bottomMargin = px;
        else params.setMargins(px, px, px, px);
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
