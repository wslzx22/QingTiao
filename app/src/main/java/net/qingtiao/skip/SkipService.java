package net.qingtiao.skip;

import android.accessibilityservice.*;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.accessibility.*;
import java.util.*;

/**
 * Based on the event, foreground time window and breadth-first traversal in
 * zfdang/Android-Touch-Helper, TouchHelperServiceImpl.java (MIT, Zhengfa Dang).
 * This implementation requests only selected apps and uses node actions only.
 */
public final class SkipService extends AccessibilityService
        implements SharedPreferences.OnSharedPreferenceChangeListener {
    static volatile boolean connected;
    private static final int LIMIT = 300;
    private static final long LAUNCH_MS = 10000L;
    private SharedPreferences prefs;
    private PowerManager power;
    private KeyguardManager lock;
    private HandlerThread worker;
    private Handler handler;
    private final Handler main = new Handler(Looper.getMainLooper());
    // Only retry configuration of an existing system binding. Never start or
    // enable the accessibility service ourselves.
    private boolean bound, waitingForUnlock;
    private int retryCount;
    private final Runnable retrySetup = this::initialise;
    private final BroadcastReceiver unlockReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_USER_UNLOCKED.equals(intent.getAction())) initialise();
        }
    };
    private volatile int epoch;
    private volatile Set<String> apps = Collections.emptySet();
    private String current = "";
    private int window = -1;
    private long began;
    private volatile long lastScan;
    private volatile long cooldown;
    private volatile long scrollingUntil;
    private boolean pending, dirty;
    private long lastEvent;
    // Window ids, deadlines and flags only. Never retain screen text across scans.
    private static final class Session {
        volatile int rewardWindow = -1;
        volatile long protectUntil, transitionUntil, confirmUntil;
        long previousClick;
        int previousButton;
    }
    private volatile Session session = new Session();

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        bound = true;
        refreshConfiguration();
    }

    private void refreshConfiguration() {
        connected = false;
        resetSession();
        retryCount = 0;
        initialise();
    }

    private void stopWaitingForUnlock() {
        if (waitingForUnlock) {
            unregisterReceiver(unlockReceiver);
            waitingForUnlock = false;
        }
    }

    private void initialise() {
        main.removeCallbacks(retrySetup);
        if (!bound) return;
        UserManager users = getSystemService(UserManager.class);
        // Keep settings, app names and history in credential-encrypted storage.
        // Before the first unlock, do not start the worker or read any windows.
        if (!users.isUserUnlocked()) {
            if (!waitingForUnlock) {
                registerReceiver(unlockReceiver, new IntentFilter(Intent.ACTION_USER_UNLOCKED));
                waitingForUnlock = true;
            }
            // Unlock may have happened between the check and registration.
            if (!users.isUserUnlocked()) return;
        }
        stopWaitingForUnlock();
        try {
            if (worker == null) {
                prefs = Prefs.get(this);
                power = getSystemService(PowerManager.class);
                lock = getSystemService(KeyguardManager.class);
                worker = new HandlerThread("AdControls");
                worker.start();
                handler = new Handler(worker.getLooper());
                prefs.registerOnSharedPreferenceChangeListener(this);
            }
            AccessibilityServiceInfo info = getServiceInfo();
            if (info != null) {
                configure(info);
                connected = true;
                return;
            }
        } catch (IllegalStateException | SecurityException unavailable) {
            // Storage or the service connection may be changing during startup.
        }
        if (retryCount < 5) main.postDelayed(retrySetup, 250L << retryCount++);
    }

    private void configure(AccessibilityServiceInfo info) {
        Set<String> list = Prefs.selected(prefs);
        list.removeIf(p -> !Prefs.allowedPackage(p));
        apps = Collections.unmodifiableSet(list);
        Set<String> filter = new HashSet<>();
        if (Prefs.enabled(prefs)) filter.addAll(list);
        // An empty Android package filter means "all". Always keep our own
        // package in the filter, but scan it exclusively inside DemoActivity.
        filter.add(getPackageName());
        info.packageNames = filter.toArray(new String[0]);
        setServiceInfo(info);
    }

    @Override public void onSharedPreferenceChanged(SharedPreferences p, String key) {
        if (bound && !Prefs.RECORDS.equals(key) && !Prefs.TOTAL.equals(key) && handler != null)
            refreshConfiguration();
    }

    private void resetSession() {
        epoch++;
        session = new Session();
        pending = dirty = false;
        current = "";
        window = -1;
        lastScan = cooldown = scrollingUntil = 0;
        if (handler != null) handler.removeCallbacksAndMessages(null);
    }
    private boolean eligible(String pkg) {
        return connected && Prefs.enabled(prefs) && (pkg.equals(getPackageName()) ? DemoActivity.active : apps.contains(pkg))
                && power.isInteractive() && !lock.isKeyguardLocked();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (handler == null || event == null || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();
        if (!eligible(pkg)) {
            if (!current.isEmpty()) resetSession();
            return;
        }
        int type = event.getEventType(), id = event.getWindowId();
        if (id < 0 || (type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
                type != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
                type != AccessibilityEvent.TYPE_VIEW_SCROLLED)) return;
        long now = SystemClock.uptimeMillis();
        boolean newApp = !pkg.equals(current) || now - lastEvent > 30000;
        boolean changed = newApp || id != window;
        lastEvent = now;
        if (changed) {
            Session previous = session;
            boolean sameApp = pkg.equals(current);
            resetSession();
            if (sameApp) session = previous;
            current = pkg;
            window = id;
            if (newApp) began = now;
        }
        if(type==AccessibilityEvent.TYPE_VIEW_SCROLLED) scrollingUntil=now+210;
        if (pending) {dirty = true;return;}
        schedule(pkg, id, changed ? 2 : 0);
    }

    // Only the main thread owns pending/dirty. A burst produces at most one
    // queued scan and one trailing scan. Allow two short retries on a new window,
    // which may not yet have a root or a complete view hierarchy.
    private void schedule(String pkg, int id, int retries) {
        long now = SystemClock.uptimeMillis();
        boolean launch = now - began <= LAUNCH_MS;
        long interval = launch ? 180 : 1250;
        long delay = retries == 2 ? 15 : retries == 1 ? 220 : Math.max(0, lastScan + interval - now);
        if (now >= session.confirmUntil) delay = Math.max(delay, cooldown-now);
        delay = Math.max(delay, scrollingUntil-now);
        final int ticket = epoch;
        final long start = began;
        final Session state = session;
        pending = true;
        dirty = false;
        handler.postDelayed(() -> {
            try {
                long time = SystemClock.uptimeMillis();
                if (ticket != epoch || time < scrollingUntil ||
                        (time < cooldown && time >= state.confirmUntil) || !eligible(pkg)) return;
                lastScan = time;
                inspect(pkg, id, ticket, time - start <= LAUNCH_MS, state);
            } catch (RuntimeException ignored) {
                // A disappearing window can invalidate nodes between binder calls.
                // Do not retry on a stale node. Wait for the next window event.
            } finally {
                main.post(()->{
                    if (epoch != ticket) return;
                    pending = false;
                    if ((dirty || (retries > 0 && SystemClock.uptimeMillis() >= cooldown))
                            && handler != null && eligible(pkg))
                        schedule(pkg, id, Math.max(0, retries-1));
                });
            }
        }, delay);
    }

    @SuppressWarnings("deprecation")
    private void inspect(String pkg, int id, int ticket, boolean launch, Session state) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        ArrayList<Item> nodes = new ArrayList<>();
        nodes.add(new Item(root, null));
        try {
            if (!belongs(root, pkg, id)) return;
            Rules.Screen rules = new Rules.Screen(pkg, launch, prefs.getBoolean(Prefs.SPLASH,true),
                    prefs.getBoolean(Prefs.POPUP,true), prefs.getBoolean(Prefs.SHAKE,true),
                    prefs.getBoolean(Prefs.VIDEO,true), Prefs.rewardMode(prefs));
            rules.setExtras(Prefs.extras(prefs));
            long deadline = SystemClock.uptimeMillis() + 600;
            for (int i=0; i<nodes.size(); i++) {
                if (ticket != epoch || SystemClock.uptimeMillis() > deadline) return;
                Item item = nodes.get(i);
                AccessibilityNodeInfo n = item.node;
                if (!belongs(n, pkg, id)) return;
                if (n.isVisibleToUser()) {
                    if (n.isPassword() || (n.isEditable() && n.isFocused())) return;
                    if (!n.isEditable()) {
                        item.capture();
                        rules.observe(item.text, item.desc, item.key);
                    }
                }
                // A partial view of a complex page could miss a password field.
                int count = n.getChildCount();
                if (count > LIMIT - nodes.size()) return;
                for (int j = 0; j < count; j++) {
                    AccessibilityNodeInfo child = n.getChild(j);
                    if (child == null) return;
                    nodes.add(new Item(child, item));
                }
            }
            long now = SystemClock.uptimeMillis();
            if (ticket != epoch) return;
            if (rules.hasRewardSignal()) {
                state.rewardWindow = id;
                state.protectUntil = now + 90000;
                state.transitionUntil = now + 5000;
            } else if ((state.rewardWindow == id && now < state.protectUntil) || now < state.transitionUntil) {
                rules.protectReward();
            }
            DisplayMetrics dm = getResources().getDisplayMetrics();
            Rect frame = new Rect();
            root.getBoundsInScreen(frame);
            if (frame.isEmpty()) return;
            for (Item item : nodes) {
                if (item.bounds == null || item.node.getChildCount() != 0 || !small(item, frame, dm)) continue;
                Item target = item;
                if (!target.node.isClickable()) {
                    target = item.parent;
                    if (target == null || target.bounds == null || !target.node.isClickable()
                            || !small(target, frame, dm) || !target.bounds.contains(item.bounds)
                            || target.node.getChildCount() != 1 || !target.text.isEmpty() || !target.desc.isEmpty()) continue;
                }
                if (!Rules.safeTargetId(target.key) || !target.node.isEnabled() || !target.node.getActionList().contains(
                        AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)) continue;
                Item panel = item.findPanel(nodes,frame,dm.density);
                Rules.Kind kind = rules.match(item.text,item.desc,item.key,corner(item.bounds,frame),
                        panel==null?null:panel.area);
                if (kind == Rules.Kind.NONE) continue;
                if (panel!=null && !panel.suitable(target)) continue;
                // Only follow an early exit we initiated ourselves, for at most 5 seconds.
                if (kind == Rules.Kind.FORFEIT && now >= state.confirmUntil) continue;
                if (kind != Rules.Kind.FORFEIT && (now < cooldown || now < state.confirmUntil)) continue;
                // A dismiss action can open another overlay or leave a sticky control.
                // Recheck after the cooldown, but never hammer the same control.
                int signature=Objects.hash(id,kind,target.bounds,target.key);
                if (signature==state.previousButton && now-state.previousClick < 8500) continue;
                if (ticket != epoch || !eligible(pkg) || !stillHere(root, pkg, id)
                        || (panel!=null && !panel.validGroup())
                        || !item.unchanged() || (target != item && !target.unchanged())
                        || !target.node.isClickable() || !target.node.isEnabled() || ticket != epoch
                        || item.node.getChildCount()!=0 || (target!=item && target.node.getChildCount()!=1)
                        || !belongs(target.node,pkg,id) || !eligible(pkg)
                        || SystemClock.uptimeMillis()<scrollingUntil) return;
                if (pkg.equals(getPackageName())) DemoActivity.automatedAt = SystemClock.uptimeMillis();
                boolean early = kind == Rules.Kind.REWARD && rules.mayConfirmExit();
                if (kind == Rules.Kind.FORFEIT && SystemClock.uptimeMillis() >= state.confirmUntil) return;
                if (target.node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    state.previousClick=SystemClock.uptimeMillis();
                    state.previousButton=signature;
                    if (early) state.confirmUntil = SystemClock.uptimeMillis() + 5000;
                    if (kind == Rules.Kind.FORFEIT) state.confirmUntil = 0;
                    if (ticket == epoch) cooldown = SystemClock.uptimeMillis() + 1800;
                    if (!pkg.equals(getPackageName())) Prefs.record(prefs, pkg, kind);
                    // Some SDKs replace controls within the same window while the
                    // normal click cooldown is still active. Re-read it once.
                    if (early) main.postDelayed(()->{
                        if (epoch == ticket && handler != null && !pending && eligible(pkg)
                                && state.confirmUntil > SystemClock.uptimeMillis())
                            schedule(pkg,id,0);
                    },320);
                }
                return;
            }
        } finally {
            for (Item item : nodes) item.node.recycle();
        }
    }

    @SuppressWarnings("deprecation")
    private boolean stillHere(AccessibilityNodeInfo old, String pkg, int id) {
        AccessibilityNodeInfo now = getRootInActiveWindow();
        if (now == null) return false;
        try { return belongs(now, pkg, id) && now.equals(old); }
        finally { now.recycle(); }
    }

    private static boolean belongs(AccessibilityNodeInfo node, String pkg, int id) {
        return node.getWindowId() == id && node.getPackageName() != null && pkg.contentEquals(node.getPackageName());
    }
    private static boolean small(Item item, Rect frame, DisplayMetrics dm) {
        Rect r = item.bounds;
        return item.node.isEnabled() && !item.node.isCheckable() && !item.node.isScrollable()
                && r.width() >= 8 * dm.density && r.height() >= 8 * dm.density
                && r.width() <= Math.min(196 * dm.density, frame.width() * .60f)
                && r.height() <= 84 * dm.density && frame.contains(r);
    }
    private static boolean corner(Rect b, Rect frame) {
        float x = (b.exactCenterX()-frame.left) / frame.width();
        float y = (b.exactCenterY()-frame.top) / frame.height();
        return (x < .32f || x > .68f) && (y < .28f || y > .72f);
    }
    private static final class Item {
        final AccessibilityNodeInfo node;
        final Item parent;
        String text, desc, key;
        Rect bounds;
        boolean checked;
        Rules.Area area;
        List<Item> evidence;
        Item(AccessibilityNodeInfo n, Item p) { node=n; parent=p; }
        private static String shortText(CharSequence value) {
            if (value == null) return "";
            // Long strings cannot be button labels. Preserve their non-empty status.
            return value.length() > 96 ? "__________________________________________" : value.toString();
        }
        void capture() {
            text = shortText(node.getText());
            desc = shortText(node.getContentDescription());
            key = node.getViewIdResourceName();
            bounds = new Rect();
            node.getBoundsInScreen(bounds);
        }
        // Locate the nearest bounded ancestor shared by the dismiss control
        // and its ad markers. A list, the entire screen and other rows never
        // contribute labels to an individual card.
        Item findPanel(List<Item> all,Rect frame,float density) {
            int levels=0;
            for(Item p=parent;p!=null && p.parent!=null && ++levels<=4;p=p.parent) {
                if(p.node.isScrollable() || p.node.isEditable()) break;
                Rect b=p.bounds;
                if (b==null || b.isEmpty() || !b.contains(bounds)) continue;
                float w=b.width()/density,h=b.height()/density;
                if(h>460 || b.height()>frame.height()*.70f) break;
                if(w<44 || h<18 || w>760 || !frame.contains(b)) continue;
                if(!p.checked) {
                    p.checked=true;
                    Rules.Area a=new Rules.Area(w<=180 && h<=84, h<=120 && w>=2.15f*h);
                    List<Item> sources=new ArrayList<>();
                    int visible=0;
                    for(Item child:all) {
                        if(child.bounds==null || child.bounds.isEmpty() || !b.contains(child.bounds))continue;
                        Item ancestor=child;
                        for(int i=0;i<4 && ancestor!=null && ancestor!=p;i++) {
                            if(ancestor!=child && ancestor.node.getChildCount()>1) {ancestor=null;break;}
                            ancestor=ancestor.parent;
                        }
                        if(ancestor!=p)continue;
                        if(++visible>28 || child.node.isScrollable()) {a=null;break;}
                        a.observe(child.text,child.desc,child.key);
                        if(child!=p && (!child.text.isEmpty() || !child.desc.isEmpty() || child.key!=null))
                            sources.add(child);
                    }
                    if(a!=null && a.hasContext()) {p.area=a;p.evidence=sources;}
                }
                if(p.area!=null)return p;
                if(p.node.getChildCount()>1)break;
            }
            return null;
        }
        boolean validGroup() {
            if(!unchanged())return false;
            for(Item source:evidence)if(!source.unchanged())return false;
            return true;
        }
        boolean suitable(Item target) {
            if(!bounds.contains(target.bounds))return false;
            // Bare cross icons must sit near the edge, not over a card's content.
            String t=Rules.normal(target.text),d=Rules.normal(target.desc);
            if ((t.isEmpty() || t.length()==1) && (d.isEmpty() || d.length()==1)) {
                float x=(target.bounds.exactCenterX()-bounds.left)/bounds.width();
                float y=(target.bounds.exactCenterY()-bounds.top)/bounds.height();
                return area.compact || x<=.29 || x>=.71 || y<=.21 || y>=.79;
            }
            return true;
        }
        boolean unchanged() {
            if (!node.refresh() || !node.isVisibleToUser() || node.isPassword() || node.isEditable()
                    || node.isCheckable() || node.isScrollable()) return false;
            Rect now = new Rect();
            node.getBoundsInScreen(now);
            return now.equals(bounds) && Objects.equals(key, node.getViewIdResourceName())
                    && text.equals(shortText(node.getText())) && desc.equals(shortText(node.getContentDescription()));
        }
    }

    @Override public void onInterrupt() { resetSession(); }
    private void disconnect() {
        bound = false;
        connected = false;
        main.removeCallbacksAndMessages(null);
        stopWaitingForUnlock();
        resetSession();
        if (prefs != null) prefs.unregisterOnSharedPreferenceChangeListener(this);
        if (worker != null) worker.quitSafely();
        handler = null;
        worker = null;
    }
    @Override public boolean onUnbind(Intent intent) { disconnect(); return super.onUnbind(intent); }
    @Override public void onDestroy() { disconnect(); super.onDestroy(); }
}
