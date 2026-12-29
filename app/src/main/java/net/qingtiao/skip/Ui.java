package net.qingtiao.skip;

import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import static android.view.ViewGroup.LayoutParams.*;

abstract class Ui extends Activity {
    static final int PAPER=0xfff4f6f5, WHITE=0xffffffff, INK=0xff152c27, SUB=0xff586d66,
        GREEN=0xff116e53, DEEP=0xff103e35, LIME=0xffd5fa81, LINE=0xffe7edea, MINT=0xffe3f5eb;
    SharedPreferences prefs;
    LinearLayout shell, page;
    ScrollView scroll;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=Prefs.get(this);
        shell=col();
        shell.setBackgroundColor(PAPER);
        shell.setFitsSystemWindows(true);
        shell.setGravity(Gravity.CENTER_HORIZONTAL);
        setContentView(shell);
    }
    int dp(float n) { return Math.round(getResources().getDisplayMetrics().density * n); }
    int maxWidth() { return getResources().getConfiguration().screenWidthDp > 580 ? dp(560) : MATCH_PARENT; }
    LinearLayout box(int o) {
        LinearLayout v=new LinearLayout(this);
        v.setOrientation(o);
        if(o==LinearLayout.HORIZONTAL) {v.setGravity(Gravity.CENTER_VERTICAL); v.setBaselineAligned(false);}
        return v;
    }
    LinearLayout row(){return box(LinearLayout.HORIZONTAL);}
    LinearLayout col(){return box(LinearLayout.VERTICAL);}
    LinearLayout.LayoutParams lp(int w,int h) { return new LinearLayout.LayoutParams(w,h); }
    LinearLayout.LayoutParams stretch(){return new LinearLayout.LayoutParams(0,WRAP_CONTENT,1);}
    void add(LinearLayout parent,View v,int margin) {
        LinearLayout.LayoutParams p=lp(MATCH_PARENT,WRAP_CONTENT);
        p.topMargin=dp(margin);
        parent.addView(v,p);
    }
    void pad(View v,int l,int t,int r,int b){v.setPadding(dp(l),dp(t),dp(r),dp(b));}
    void gap(LinearLayout p,int w) { p.addView(new Space(this),lp(dp(w),1)); }
    TextView text(String s,float size,int color,boolean bold) {
        TextView t=new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setIncludeFontPadding(false); t.setGravity(Gravity.CENTER_VERTICAL);
        if(bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    GradientDrawable round(int color,int radius){
        GradientDrawable g=new GradientDrawable();
        g.setColor(color);g.setCornerRadius(dp(radius));return g;
    }
    void touch(View v,int color,int radius,View.OnClickListener action) {
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x20176750),
                round(color,radius),round(WHITE,radius)));
        v.setOnClickListener(action);
    }
    TextView button(String s,int background,int color,View.OnClickListener action) {
        TextView t=text(s,15,color,true);
        t.setGravity(Gravity.CENTER);t.setMinHeight(dp(48));
        touch(t,background,16,action);pad(t,17,10,17,10);
        return t;
    }
    void scrolling(){
        scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        shell.addView(scroll,new LinearLayout.LayoutParams(maxWidth(),0,1));
        page=col();pad(page,18,0,18,28);scroll.addView(page);
    }
    void header(String s) {
        LinearLayout bar=row();pad(bar,6,8,18,6);
        ImageView back=image(R.drawable.back,INK);
        back.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        back.setContentDescription("返回");pad(back,11,11,11,11);
        touch(back,0x00000000,24,v->finish());bar.addView(back,lp(dp(48),dp(48)));
        gap(bar,4);bar.addView(text(s,21,INK,true),stretch());
        shell.addView(bar,lp(maxWidth(),WRAP_CONTENT));
    }
    ImageView image(int res,int color) {
        ImageView v=new ImageView(this);v.setImageResource(res);
        if(color!=0) v.setColorFilter(color);
        v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return v;
    }
    ImageView badge(int icon,int bg,int fg) {
        ImageView v=image(icon,fg);v.setBackground(round(bg,13));pad(v,9,9,9,9);return v;
    }
    LinearLayout card() {
        LinearLayout v=col();v.setBackground(round(WHITE,20));return v;
    }
    void line(LinearLayout c,int start){
        View v=new View(this);v.setBackgroundColor(LINE);
        LinearLayout.LayoutParams p=lp(MATCH_PARENT,Math.max(1,dp(.65f)));
        p.leftMargin=dp(start);p.rightMargin=dp(16);c.addView(v,p);
    }
    TextView section(String s) {TextView t=text(s,17,INK,true);pad(t,3,0,0,0);return t;}
    LinearLayout titles(String title,String subtitle) {
        LinearLayout label=col();
        add(label,text(title,16,INK,true),0);
        if(subtitle!=null && !subtitle.isEmpty()) {
            TextView second=text(subtitle,13,SUB,false);
            second.setLineSpacing(dp(1),1);add(label,second,4);
        }
        return label;
    }
    LinearLayout entry(int icon,int bg,int fg,String title,String desc) {
        LinearLayout r=row();pad(r,15,14,15,14);r.setMinimumHeight(dp(68));
        r.addView(badge(icon,bg,fg),lp(dp(40),dp(40)));gap(r,13);
        r.addView(titles(title,desc),stretch());gap(r,6);
        return r;
    }
    void link(LinearLayout r,View.OnClickListener action) {
        r.addView(image(R.drawable.next,0xff779089),lp(dp(20),dp(20)));
        touch(r,Color.TRANSPARENT,18,action);
    }
    void toast(String msg) {Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}
    void go(Class<?> activity) { startActivity(new Intent(this,activity)); }
    void settings(String action,String pkg){
        try {
            Intent i=new Intent(action);
            if(pkg!=null) i.setData(Uri.fromParts("package",pkg,null));
            startActivity(i);
        } catch(ActivityNotFoundException | SecurityException e) {
            toast("请从系统设置中手动打开");
        }
    }
    enum ServiceState { OFF, WAITING, CONNECTED, UNKNOWN }
    ServiceState serviceState() {
        if(SkipService.connected) return ServiceState.CONNECTED;
        // A saved system grant and a live service connection are distinct.
        ComponentName self=new ComponentName(this,SkipService.class);
        try {
            String enabled=Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if(enabled!=null) for(String name:enabled.split(":")){
                if(self.equals(ComponentName.unflattenFromString(name))) return ServiceState.WAITING;
            }
            return ServiceState.OFF;
        } catch(SecurityException unavailable) {
            return ServiceState.UNKNOWN;
        }
    }
    void access() {
        if(serviceState()!=ServiceState.OFF) {settings(Settings.ACTION_ACCESSIBILITY_SETTINGS,null);return;}
        new AlertDialog.Builder(this)
            .setTitle("开启轻跳无障碍服务")
            .setMessage("系统会授予读取界面和执行操作的权限。轻跳只在生效应用与自测页中识别控件，点击符合规则的跳过或关闭按钮。自动判断有误点风险。\n\n不联网、不截图。本机只记录点击时间、应用和规则，可随时清除。\n\n在系统的「已安装的应用」或「已下载的服务」中找到「轻跳」，打开服务并确认。")
            .setNegativeButton("取消",null)
            .setPositiveButton("前往设置",(d,w)->settings(Settings.ACTION_ACCESSIBILITY_SETTINGS,null)).show();
    }
    Switch toggle(boolean on,String label) {
        Switch s=new Switch(this);
        s.setShowText(false);s.setSwitchMinWidth(dp(44));s.setMinHeight(dp(40));
        s.setContentDescription(label);s.setChecked(on);
        int[][] states={{android.R.attr.state_checked},{}};
        s.setThumbTintList(new ColorStateList(states,new int[]{GREEN,0xfffdfefd}));
        s.setTrackTintList(new ColorStateList(states,new int[]{0xff92d8b8,0xffa8b6b1}));
        return s;
    }
    void ellipsize(TextView t){ t.setSingleLine(true);t.setEllipsize(TextUtils.TruncateAt.END); }
}
