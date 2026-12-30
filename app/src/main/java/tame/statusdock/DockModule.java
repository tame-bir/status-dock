package et.tame.statusdock;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.AndroidAppHelper;
import android.app.Application;
import android.app.Instrumentation;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.TrafficStats;
import android.net.TransportInfo;
import android.net.wifi.WifiInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.DisplayCutout;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

/* JADX INFO: loaded from: classes.dex */
public final class DockModule implements IXposedHookLoadPackage {
    private static final String SYS = "com.android.systemui";
    private boolean applied;
    private boolean applying;
    private Class<?> barUtils;
    private volatile boolean battCharging;
    private volatile float battTemp;
    private BubbleView bubble;
    private boolean bubbleTouch;
    private boolean childrenHidden;
    private View container;
    private Snapshot containerOriginal;
    private ViewGroup contents;
    private Snapshot contentsOriginal;
    private Context context;
    private volatile Bitmap customBitmap;
    private View cutout;
    private Snapshot cutoutOriginal;
    private volatile boolean disabledByError;
    private volatile boolean expanded;
    private GestureDetector gd;
    private boolean gestureOn;
    private volatile boolean hasMedia;
    private volatile boolean hookFatal;
    private volatile boolean hooksInstalled;
    private boolean kApplied;
    private boolean kApplying;
    private volatile boolean kBroken;
    private View kCarrier;
    private InPlace kCarrierS;
    private ViewGroup kContents;
    private InPlace kContentsS;
    private View kEnd;
    private InPlace kEndS;
    private View kLeft;
    private InPlace kLeftS;
    private InPlace kRootS;
    private boolean kScheduled;
    private volatile boolean keyguard;
    private View keyguardIconOnlyContainer;
    private final WeakHashMap<View, Float> keyguardIconOriginalTranslationX = new WeakHashMap<>();
    private final WeakHashMap<View, Float> keyguardIconOriginalTranslationY = new WeakHashMap<>();
    private boolean lastDark;
    private long lastFedTime;
    private volatile long lastRx;
    private volatile long lastRxAt;
    private volatile boolean layoutReady;
    private View left;
    private Snapshot leftOriginal;
    private Handler mainHandler;
    private volatile Bitmap mediaArt;
    private volatile boolean mediaPlaying;
    private float nativeIntensity;
    private ValueAnimator ovAnim;
    private boolean receiverRegistered;
    private boolean refreshingTint;
    private Snapshot rootOriginal;
    private volatile long rxSpeed;
    private boolean scheduled;
    private float swipeAcc;
    private long tapAt;
    private boolean tapTracking;
    private float tapX;
    private float tapY;
    private Object tintDispatcher;
    private String torchId;
    private boolean torchOn;
    private volatile int wifiLevel;
    private volatile boolean wifiOn;
    private volatile DockConfig config = DockConfig.defaults();
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final ThreadLocal<Boolean> nativeCall = new ThreadLocal<>();
    private WeakReference<Object> controller = new WeakReference<>(null);
    private WeakReference<ViewGroup> phone = new WeakReference<>(null);
    private ArrayList<?> nativeAreas = new ArrayList<>();
    private final WeakHashMap<View, Boolean> darkStatusIcons = new WeakHashMap<>();
    private volatile String lastReport = "";
    private final ArrayList<String> hookErrors = new ArrayList<>();
    private volatile Map<String, int[]> rules = new HashMap();
    private final ConcurrentHashMap<String, Integer> autoCache = new ConcurrentHashMap<>();
    private volatile String foreground = "";
    private volatile int shownOv = -1;
    private int lastFedAction = -1;
    private final GestureDetector.SimpleOnGestureListener gestureListener = new GestureDetector.SimpleOnGestureListener() { // from class: et.tame.statusdock.DockModule.19
        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onDown(MotionEvent motionEvent) {
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
        public boolean onDoubleTap(MotionEvent motionEvent) {
            if (DockModule.this.config.gDouble == 0) {
                return false;
            }
            DockModule.this.runAction(DockModule.this.config.gDouble);
            return true;
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public void onLongPress(MotionEvent motionEvent) {
            if (DockModule.this.config.gLong != 0) {
                DockModule.this.runAction(DockModule.this.config.gLong);
            }
        }

        @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
        public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent2, float f, float f2) {
            if (DockModule.this.config.gSwipe == 0 || DockModule.this.contents == null || motionEvent == null || motionEvent2 == null || Math.abs(motionEvent2.getX() - motionEvent.getX()) < Math.abs(motionEvent2.getY() - motionEvent.getY())) {
                return false;
            }
            DockModule.access$1216(DockModule.this, -f);
            float fMax = Math.max(1.0f, DockModule.this.contents.getWidth() / 20.0f);
            while (DockModule.this.swipeAcc >= fMax) {
                DockModule.this.swipeStep(1);
                DockModule.access$1224(DockModule.this, fMax);
            }
            while (DockModule.this.swipeAcc <= (-fMax)) {
                DockModule.this.swipeStep(-1);
                DockModule.access$1216(DockModule.this, fMax);
            }
            return true;
        }
    };
    private volatile String mediaTitle = "";
    private final Runnable ticker = new Runnable() { // from class: et.tame.statusdock.DockModule.21
        @Override // java.lang.Runnable
        public void run() {
            BubbleView bubbleView = DockModule.this.bubble;
            if (bubbleView == null) {
                return;
            }
            if (DockModule.this.config.bubbleIcon == 3) {
                long jElapsedRealtime = SystemClock.elapsedRealtime();
                long totalRxBytes = TrafficStats.getTotalRxBytes();
                if (DockModule.this.lastRxAt > 0 && jElapsedRealtime > DockModule.this.lastRxAt && totalRxBytes >= DockModule.this.lastRx) {
                    DockModule.this.rxSpeed = ((totalRxBytes - DockModule.this.lastRx) * 1000) / (jElapsedRealtime - DockModule.this.lastRxAt);
                }
                DockModule.this.lastRx = totalRxBytes;
                DockModule.this.lastRxAt = jElapsedRealtime;
            } else if (DockModule.this.config.bubbleIcon == 5) {
                DockModule.this.pollMedia();
            }
            bubbleView.invalidate();
            if (DockModule.this.config.bubbleIcon == 3 || DockModule.this.config.bubbleIcon == 5) {
                DockModule.this.main().postDelayed(this, 1000L);
            }
        }
    };
    private volatile int battLevel = -1;
    private final Runnable collapse = new Runnable() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda9
        @Override // java.lang.Runnable
        public final void run() {
            DockModule.this.m15lambda$new$18$ettamestatusdockDockModule();
        }
    };
    private WeakReference<ViewGroup> kRoot = new WeakReference<>(null);

    /* JADX INFO: Access modifiers changed from: private */
    interface Step {
        void run() throws Throwable;
    }

    static /* synthetic */ float access$1216(DockModule dockModule, float f) {
        float f2 = dockModule.swipeAcc + f;
        dockModule.swipeAcc = f2;
        return f2;
    }

    static /* synthetic */ float access$1224(DockModule dockModule, float f) {
        float f2 = dockModule.swipeAcc - f;
        dockModule.swipeAcc = f2;
        return f2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized Handler main() {
        if (this.mainHandler == null) {
            this.mainHandler = new Handler(Looper.getMainLooper());
        }
        return this.mainHandler;
    }

    private boolean step(String str, boolean z, Step step) {
        try {
            step.run();
            return true;
        } catch (Throwable th) {
            Log.e("TameDock", "hook failed: " + str + " " + th);
            this.hookErrors.add(str);
            if (z) {
                this.hookFatal = true;
            }
            XposedBridge.log("TameDock: hook failed: " + str);
            XposedBridge.log(th);
            return false;
        }
    }

    private String hookMessage() {
        return (this.hookFatal ? "Dock inactive: this SystemUI is not compatible. Failed: " : "Dock running; optional parts failed: ") + this.hookErrors;
    }

    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam loadPackageParam) throws Throwable {
        if (!SYS.equals(loadPackageParam.packageName) || !SYS.equals(loadPackageParam.processName)) {
            return;
        }
        Log.i("TameDock", "handleLoadPackage in " + loadPackageParam.processName);
        if (this.hooksInstalled) {
            return;
        }
        try {
            loadPackageParam.classLoader.loadClass("com.android.systemui.statusbar.phone.PhoneStatusBarView");
            this.hookErrors.clear();
            this.hookFatal = false;
            final ClassLoader classLoader = loadPackageParam.classLoader;
            final Class[] clsArr = new Class[3];
            step("SystemBarUtils", true, new Step() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda12
                @Override // et.tame.statusdock.DockModule.Step
                public final void run() throws Throwable {
                    DockModule.this.m7lambda$handleLoadPackage$0$ettamestatusdockDockModule(classLoader);
                }
            });
            step("StatusBarWindowController", false, new Step() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda13
                @Override // et.tame.statusdock.DockModule.Step
                public final void run() throws Throwable {
                    DockModule.this.m8lambda$handleLoadPackage$1$ettamestatusdockDockModule(clsArr, classLoader);
                }
            });
            step("PhoneStatusBarView", true, new Step() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda14
                @Override // et.tame.statusdock.DockModule.Step
                public final void run() throws Throwable {
                    DockModule.this.m9lambda$handleLoadPackage$2$ettamestatusdockDockModule(clsArr, classLoader);
                }
            });
            step("DarkIconDispatcherImpl", false, new Step() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda15
                @Override // et.tame.statusdock.DockModule.Step
                public final void run() throws Throwable {
                    DockModule.this.m10lambda$handleLoadPackage$3$ettamestatusdockDockModule(clsArr, classLoader);
                }
            });
            step("StatusBarIconView", false, new Step() {
                @Override
                public void run() throws Throwable {
                    DockModule.this.hookStatusBarIcons(classLoader);
                }
            });
            step("KeyguardStatusBarView", false, new Step() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda16
                @Override // et.tame.statusdock.DockModule.Step
                public final void run() throws Throwable {
                    DockModule.this.m11lambda$handleLoadPackage$4$ettamestatusdockDockModule(classLoader);
                }
            });
            step("CommandQueue", false, new Step() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda17
                @Override // et.tame.statusdock.DockModule.Step
                public final void run() throws Throwable {
                    DockModule.this.m12lambda$handleLoadPackage$5$ettamestatusdockDockModule(classLoader);
                }
            });
            step("AppStart", false, new Step() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda18
                @Override // et.tame.statusdock.DockModule.Step
                public final void run() throws Throwable {
                    DockModule.this.m13lambda$handleLoadPackage$6$ettamestatusdockDockModule();
                }
            });
            this.hooksInstalled = !this.hookFatal;
            XposedBridge.log("TameDock: hooks registered; problems=" + this.hookErrors);
            Log.i("TameDock", "hooks registered; problems=" + this.hookErrors);
            try {
                Application applicationCurrentApplication = AndroidAppHelper.currentApplication();
                if (applicationCurrentApplication != null) {
                    setup(applicationCurrentApplication);
                }
            } catch (Throwable th) {
            }
        } catch (Throwable th2) {
            Log.i("TameDock", "skipping class loader without SystemUI classes");
        }
    }

    /* JADX INFO: renamed from: lambda$handleLoadPackage$0$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m7lambda$handleLoadPackage$0$ettamestatusdockDockModule(ClassLoader classLoader) throws Throwable {
        this.barUtils = XposedHelpers.findClass("com.android.internal.policy.SystemBarUtils", classLoader);
    }

    /* JADX INFO: renamed from: lambda$handleLoadPackage$1$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m8lambda$handleLoadPackage$1$ettamestatusdockDockModule(Class[] clsArr, ClassLoader classLoader) throws Throwable {
        clsArr[0] = XposedHelpers.findClass("com.android.systemui.statusbar.window.StatusBarWindowController", classLoader);
        XposedBridge.hookAllConstructors(clsArr[0], new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.1
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                DockModule.this.controller = new WeakReference(methodHookParam.thisObject);
                try {
                    DockModule.this.setup((Context) XposedHelpers.getObjectField(methodHookParam.thisObject, "mContext"));
                } catch (Throwable th) {
                }
            }
        });
        XposedBridge.hookAllMethods(clsArr[0], "apply", new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.2
            protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    Context context = (Context) XposedHelpers.getObjectField(methodHookParam.thisObject, "mContext");
                    int iNativeHeight = DockModule.this.nativeHeight(context, DockModule.this.rotation(context));
                    if (DockModule.this.active(context)) {
                        iNativeHeight = DockModule.this.config.dockTotal(iNativeHeight, context.getResources().getDisplayMetrics().density);
                    }
                    XposedHelpers.setIntField(methodHookParam.thisObject, "mBarHeight", iNativeHeight);
                } catch (Throwable th) {
                    DockModule.this.fail(th);
                }
            }
        });
    }

    /* JADX INFO: renamed from: lambda$handleLoadPackage$2$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m9lambda$handleLoadPackage$2$ettamestatusdockDockModule(Class[] clsArr, ClassLoader classLoader) throws Throwable {
        clsArr[1] = XposedHelpers.findClass("com.android.systemui.statusbar.phone.PhoneStatusBarView", classLoader);
        XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.3
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    DockModule.this.bind((ViewGroup) methodHookParam.thisObject);
                } catch (Throwable th) {
                    DockModule.this.fail(th);
                }
            }
        };
        String[] strArr = {"onFinishInflate", "onAttachedToWindow", "onConfigurationChanged", "onApplyWindowInsets"};
        for (int i = 0; i < 4; i++) {
            XposedBridge.hookAllMethods(clsArr[1], strArr[i], xC_MethodHook);
        }
        XposedBridge.hookAllMethods(clsArr[1], "onDetachedFromWindow", new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.4
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                if (DockModule.this.phone.get() == methodHookParam.thisObject) {
                    DockModule.this.restore();
                    DockModule.this.phone.clear();
                    DockModule.this.contents = null;
                    DockModule.this.contentsOriginal = null;
                    DockModule.this.layoutReady = false;
                }
            }
        });
        XC_MethodHook xC_MethodHook2 = new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.5
            protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    DockModule.this.onBarTouch(methodHookParam);
                } catch (Throwable th) {
                    Log.w("TameDock", "touch: " + th);
                }
            }
        };
        XposedBridge.hookAllMethods(clsArr[1], "onInterceptTouchEvent", xC_MethodHook2);
        XposedBridge.hookAllMethods(clsArr[1], "onTouchEvent", xC_MethodHook2);
        XposedBridge.hookAllMethods(clsArr[1], "setVisibility", new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.6
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                DockModule.this.refreshTint();
            }
        });
    }

    /* JADX INFO: renamed from: lambda$handleLoadPackage$3$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m10lambda$handleLoadPackage$3$ettamestatusdockDockModule(Class[] clsArr, ClassLoader classLoader) throws Throwable {
        clsArr[2] = XposedHelpers.findClass("com.android.systemui.statusbar.phone.DarkIconDispatcherImpl", classLoader);
        XposedBridge.hookAllConstructors(clsArr[2], new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.7
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                DockModule.this.tintDispatcher = methodHookParam.thisObject;
            }
        });
        XposedBridge.hookAllMethods(clsArr[2], "applyDarkIntensity", new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.8
            protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                DockModule.this.tintDispatcher = methodHookParam.thisObject;
                if (!DockModule.this.refreshingTint) {
                    DockModule.this.nativeIntensity = ((Float) methodHookParam.args[0]).floatValue();
                }
            }
        });
        XposedBridge.hookAllMethods(clsArr[2], "setIconsDarkArea", new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.9
            protected void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                DockModule.this.tintDispatcher = methodHookParam.thisObject;
                if (!DockModule.this.refreshingTint) {
                    DockModule.this.nativeAreas = methodHookParam.args[0] == null ? new ArrayList() : new ArrayList((ArrayList) methodHookParam.args[0]);
                }
            }
        });
    }

    private void hookStatusBarIcons(ClassLoader classLoader) throws Throwable {
        Class<?> statusBarIconView = XposedHelpers.findClass(
                "com.android.systemui.statusbar.StatusBarIconView", classLoader);
        XposedHelpers.findAndHookMethod(statusBarIconView, "onDarkChanged",
                ArrayList.class, float.class, int.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        if (!(param.thisObject instanceof ImageView)
                                || !(param.thisObject instanceof View)) {
                            return;
                        }
                        View icon = (View) param.thisObject;
                        ColorStateList tint = ((ImageView) param.thisObject).getImageTintList();
                        if (tint == null) {
                            return;
                        }
                        int iconTint = tint.getColorForState(icon.getDrawableState(),
                                tint.getDefaultColor());
                        boolean darkTint = lum(iconTint) < 155000;
                        synchronized (darkStatusIcons) {
                            darkStatusIcons.put(icon, Boolean.valueOf(darkTint));
                        }
                        if (isLockScreenIcon(icon)) {
                            kSchedule();
                        } else if (isStatusBarIcon(icon)) {
                            schedule();
                        }
                    }
                });
        XposedBridge.hookAllMethods(statusBarIconView, "onLayout", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (param.thisObject instanceof View
                        && isLockScreenIcon((View) param.thisObject)) {
                    kSchedule();
                }
            }
        });
    }

    private boolean isLockScreenIcon(View icon) {
        return this.config.enabled && this.config.lock && this.kApplied && !this.kBroken
                && isDescendantOf(icon, this.kRoot.get());
    }

    private boolean isStatusBarIcon(View icon) {
        ViewGroup statusBar = this.phone.get();
        return statusBar != null && active(statusBar.getContext())
                && isDescendantOf(icon, statusBar);
    }

    private boolean isDescendantOf(View view, ViewGroup root) {
        if (root == null) {
            return false;
        }
        View current = view;
        while (current != null) {
            if (current == root) {
                return true;
            }
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return false;
    }

    private boolean hasDarkIconIn(ViewGroup root) {
        if (root == null) {
            return false;
        }
        synchronized (this.darkStatusIcons) {
            for (Map.Entry<View, Boolean> entry : this.darkStatusIcons.entrySet()) {
                if (Boolean.TRUE.equals(entry.getValue())
                        && isDescendantOf(entry.getKey(), root)) {
                    return true;
                }
            }
        }
        return false;
    }

    /* JADX INFO: renamed from: lambda$handleLoadPackage$4$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m11lambda$handleLoadPackage$4$ettamestatusdockDockModule(ClassLoader classLoader) throws Throwable {
        Class clsFindClass = XposedHelpers.findClass("com.android.systemui.statusbar.phone.KeyguardStatusBarView", classLoader);
        XC_MethodHook xC_MethodHook = new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.10
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    DockModule.this.kBind((ViewGroup) methodHookParam.thisObject);
                } catch (Throwable th) {
                    DockModule.this.kFail(th);
                }
            }
        };
        String[] strArr = {"onFinishInflate", "onConfigurationChanged", "updateWindowInsets", "updateVisibilities", "loadDimens"};
        for (int i = 0; i < 5; i++) {
            XposedBridge.hookAllMethods(clsFindClass, strArr[i], xC_MethodHook);
        }
        XposedBridge.hookAllMethods(clsFindClass, "onLayout", new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.11
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                if (DockModule.this.kApplying || methodHookParam.thisObject != DockModule.this.kRoot.get()) {
                    return;
                }
                DockModule.this.kSchedule();
            }
        });
        XposedBridge.hookAllMethods(clsFindClass, "onDetachedFromWindow", new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.12
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                if (methodHookParam.thisObject == DockModule.this.kRoot.get()) {
                    DockModule.this.kRestore();
                    DockModule.this.kRoot.clear();
                    DockModule.this.kContents = null;
                }
            }
        });
    }

    /* JADX INFO: renamed from: lambda$handleLoadPackage$5$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m12lambda$handleLoadPackage$5$ettamestatusdockDockModule(ClassLoader classLoader) throws Throwable {
        XposedBridge.hookAllMethods(XposedHelpers.findClass("com.android.systemui.statusbar.CommandQueue", classLoader), "onSystemBarAttributesChanged", new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.13
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    if (methodHookParam.args.length >= 7 && (methodHookParam.args[6] instanceof String)) {
                        DockModule.this.foregroundChanged((String) methodHookParam.args[6]);
                    }
                } catch (Throwable th) {
                    Log.w("TameDock", "fg: " + th);
                }
            }
        });
    }

    /* JADX INFO: renamed from: lambda$handleLoadPackage$6$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m13lambda$handleLoadPackage$6$ettamestatusdockDockModule() throws Throwable {
        XposedHelpers.findAndHookMethod(Instrumentation.class, "callApplicationOnCreate", new Object[]{Application.class, new XC_MethodHook() { // from class: et.tame.statusdock.DockModule.14
            protected void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                try {
                    DockModule.this.setup((Context) methodHookParam.args[0]);
                    DockModule.this.lastReport = "";
                    DockModule.this.report("Module loaded in SystemUI, waiting for status bar…");
                } catch (Throwable th) {
                    XposedBridge.log(th);
                }
            }
        }});
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int rotation(Context context) {
        if (context.getDisplay() == null) {
            return 0;
        }
        return context.getDisplay().getRotation();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean active(Context context) {
        return this.layoutReady && !this.disabledByError && this.config.enabled && !this.keyguard;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int nativeHeight(Context context, int i) {
        Boolean bool = this.nativeCall.get();
        this.nativeCall.set(true);
        try {
            return ((Integer) XposedHelpers.callStaticMethod(this.barUtils, "getStatusBarHeightForRotation", new Object[]{context, Integer.valueOf(i)})).intValue();
        } finally {
            ThreadLocal<Boolean> threadLocal = this.nativeCall;
            if (bool == null) {
                threadLocal.remove();
            } else {
                threadLocal.set(bool);
            }
        }
    }

    private View find(View view, String str) {
        int identifier = view.getResources().getIdentifier(str, "id", SYS);
        if (identifier == 0) {
            return null;
        }
        return view.findViewById(identifier);
    }

    private ViewGroup structuralContents(ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt instanceof ViewGroup) {
                ViewGroup viewGroup2 = (ViewGroup) childAt;
                if (viewGroup2.getChildCount() >= 2 && (childAt.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
                    return viewGroup2;
                }
            }
        }
        return null;
    }

    private String describe(ViewGroup viewGroup) {
        StringBuilder sbAppend = new StringBuilder(viewGroup.getClass().getSimpleName()).append(":");
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View childAt = viewGroup.getChildAt(i);
            sbAppend.append(' ').append(childAt.getClass().getSimpleName()).append('/').append(childAt.getLayoutParams() == null ? "null" : childAt.getLayoutParams().getClass().getSimpleName());
        }
        return sbAppend.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bind(ViewGroup viewGroup) {
        if (this.phone.get() != viewGroup) {
            restore();
            this.layoutReady = false;
            this.phone = new WeakReference<>(viewGroup);
            this.context = viewGroup.getContext();
            this.contents = (ViewGroup) find(viewGroup, "status_bar_contents");
            if (this.contents == null) {
                this.contents = structuralContents(viewGroup);
            }
            if (this.contents == null || !(this.contents.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
                report("Unsupported status layout (" + describe(viewGroup) + "). Dock remains off.");
                return;
            }
            this.layoutReady = true;
            this.rootOriginal = new Snapshot(viewGroup);
            this.contentsOriginal = new Snapshot(this.contents);
            this.left = find(viewGroup, "status_bar_left_container");
            if (this.left == null && this.contents.getChildCount() > 0) {
                this.left = this.contents.getChildAt(0);
            }
            this.cutout = find(viewGroup, "cutout_space_view");
            this.leftOriginal = this.left == null ? null : new Snapshot(this.left);
            this.cutoutOriginal = this.cutout == null ? null : new Snapshot(this.cutout);
            this.container = null;
            this.containerOriginal = null;
            viewGroup.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda5
                @Override // android.view.View.OnLayoutChangeListener
                public final void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                    DockModule.this.m5lambda$bind$7$ettamestatusdockDockModule(view, i, i2, i3, i4, i5, i6, i7, i8);
                }
            });
            this.contents.addOnLayoutChangeListener(new View.OnLayoutChangeListener() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda6
                @Override // android.view.View.OnLayoutChangeListener
                public final void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
                    DockModule.this.m6lambda$bind$8$ettamestatusdockDockModule(view, i, i2, i3, i4, i5, i6, i7, i8);
                }
            });
        }
        if (this.context != null) {
            setup(this.context);
        }
        schedule();
    }

    /* JADX INFO: renamed from: lambda$bind$7$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m5lambda$bind$7$ettamestatusdockDockModule(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        schedule();
    }

    /* JADX INFO: renamed from: lambda$bind$8$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m6lambda$bind$8$ettamestatusdockDockModule(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        if (this.applying) {
            return;
        }
        schedule();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void setup(Context context) {
        if (context != null) {
            if (!this.receiverRegistered) {
                if (this.context == null) {
                    this.context = context;
                }
                boolean z = true;
                this.receiverRegistered = true;
                Log.i("TameDock", "setup in " + context.getPackageName());
                startSensors(context);
                try {
                    context.registerReceiver(new BroadcastReceiver() { // from class: et.tame.statusdock.DockModule.15
                        @Override // android.content.BroadcastReceiver
                        public void onReceive(Context context2, Intent intent) {
                            DockModule.this.reload();
                        }
                    }, new IntentFilter(ConfigProvider.ACTION), 2);
                } catch (Throwable th) {
                    XposedBridge.log("TameDock: broadcast receiver failed");
                    XposedBridge.log(th);
                }
                try {
                    KeyguardManager keyguardManager = (KeyguardManager) context.getSystemService("keyguard");
                    if (keyguardManager == null || !keyguardManager.isKeyguardLocked()) {
                        z = false;
                    }
                    this.keyguard = z;
                    IntentFilter intentFilter = new IntentFilter();
                    intentFilter.addAction("android.intent.action.SCREEN_OFF");
                    intentFilter.addAction("android.intent.action.SCREEN_ON");
                    intentFilter.addAction("android.intent.action.USER_PRESENT");
                    intentFilter.addAction(Intent.ACTION_USER_UNLOCKED);
                    context.registerReceiver(new AnonymousClass16(keyguardManager), intentFilter, 2);
                } catch (Throwable th2) {
                    XposedBridge.log("TameDock: lock-screen tracking failed");
                    XposedBridge.log(th2);
                }
                try {
                    context.getContentResolver().registerContentObserver(ConfigProvider.URI, false, new ContentObserver(main()) { // from class: et.tame.statusdock.DockModule.17
                        @Override // android.database.ContentObserver
                        public void onChange(boolean z2) {
                            DockModule.this.reload();
                        }
                    });
                } catch (Throwable th3) {
                    XposedBridge.log("TameDock: observer failed");
                    XposedBridge.log(th3);
                }
                reload();
            }
        }
    }

    /* JADX INFO: renamed from: et.tame.statusdock.DockModule$16, reason: invalid class name */
    class AnonymousClass16 extends BroadcastReceiver {
        final /* synthetic */ KeyguardManager val$km;

        AnonymousClass16(KeyguardManager keyguardManager) {
            this.val$km = keyguardManager;
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (Intent.ACTION_USER_UNLOCKED.equals(action)
                    || Intent.ACTION_USER_PRESENT.equals(action)) {
                DockModule.this.reload();
            }
            if ("android.intent.action.SCREEN_OFF".equals(action)) {
                DockModule.this.keyguard = true;
            } else if ("android.intent.action.USER_PRESENT".equals(action)) {
                DockModule.this.keyguard = false;
            } else {
                DockModule.this.keyguard = this.val$km != null && this.val$km.isKeyguardLocked();
            }
            DockModule.this.main().post(new Runnable() { // from class: et.tame.statusdock.DockModule$16$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass16.this.m24lambda$onReceive$0$ettamestatusdockDockModule$16();
                }
            });
            Handler handlerMain = DockModule.this.main();
            final KeyguardManager keyguardManager = this.val$km;
            handlerMain.postDelayed(new Runnable() { // from class: et.tame.statusdock.DockModule$16$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass16.this.m25lambda$onReceive$1$ettamestatusdockDockModule$16(keyguardManager);
                }
            }, 600L);
        }

        /* JADX INFO: renamed from: lambda$onReceive$0$et-tame-statusdock-DockModule$16, reason: not valid java name */
        /* synthetic */ void m24lambda$onReceive$0$ettamestatusdockDockModule$16() {
            DockModule.this.apply(true);
        }

        /* JADX INFO: renamed from: lambda$onReceive$1$et-tame-statusdock-DockModule$16, reason: not valid java name */
        /* synthetic */ void m25lambda$onReceive$1$ettamestatusdockDockModule$16(KeyguardManager keyguardManager) {
            DockModule.this.keyguard = keyguardManager != null && keyguardManager.isKeyguardLocked();
            DockModule.this.apply(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reload() {
        final Context context = this.context;
        if (context == null) {
            return;
        }
        this.io.execute(new Runnable() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda19
            @Override // java.lang.Runnable
            public final void run() {
                DockModule.this.m18lambda$reload$11$ettamestatusdockDockModule(context);
            }
        });
    }

    /* JADX WARN: Code duplicated, block: B:36:0x0091 A[Catch: all -> 0x00a7, TRY_LEAVE, TryCatch #3 {all -> 0x00a7, blocks: (B:34:0x008b, B:36:0x0091), top: B:76:0x008b, outer: #6 }] */
    /* JADX WARN: Code duplicated, block: B:48:0x00b7 A[Catch: all -> 0x00bb, TRY_LEAVE, TryCatch #6 {all -> 0x00bb, blocks: (B:32:0x007b, B:46:0x00b4, B:45:0x00b1, B:48:0x00b7, B:34:0x008b, B:36:0x0091, B:41:0x00ab), top: B:82:0x007b, outer: #2, inners: #3, #8 }] */
    /* JADX WARN: Code duplicated, block: B:55:0x00e1 A[Catch: all -> 0x0100, TRY_ENTER, TRY_LEAVE, TryCatch #0 {all -> 0x0100, blocks: (B:6:0x0010, B:55:0x00e1, B:61:0x00f1, B:68:0x00ff, B:67:0x00fc, B:8:0x0020, B:11:0x0028, B:14:0x0039, B:30:0x005f, B:31:0x0075, B:53:0x00d3, B:52:0x00bd, B:59:0x00e8, B:64:0x00f7), top: B:72:0x0010, inners: #2, #5 }] */
    /* JADX WARN: Code duplicated, block: B:76:0x008b A[EXC_TOP_SPLITTER, LOOP:0: B:76:0x008b->B:87:?, LOOP_START, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:95:? A[RETURN, SYNTHETIC] */
    /* JADX INFO: renamed from: lambda$reload$11$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m18lambda$reload$11$ettamestatusdockDockModule(Context context) {
        if (this.hookFatal) {
            this.lastReport = "";
            report(hookMessage());
            return;
        }
        try {
            Cursor settings = context.getContentResolver().query(ConfigProvider.URI, null, null, null, null);
            if (settings == null) {
                this.lastReport = "";
                report("Connected to SystemUI, but the settings app returned nothing. Open the app once.");
                return;
            }
            if (!settings.moveToFirst()) {
                settings.close();
                this.lastReport = "";
                report("Connected to SystemUI, but the settings app returned nothing. Open the app once.");
                return;
            }

            final DockConfig dockConfig = DockConfig.fromGetter(new Function() {
                @Override
                public final Object apply(Object obj) {
                    return DockModule.lambda$reload$9(settings, (String) obj);
                }
            });
            settings.close();

            final Bitmap[] icon = {null};
            if (dockConfig.bubble && dockConfig.bubbleIcon == 2) {
                try (InputStream input = context.getContentResolver().openInputStream(ConfigProvider.ICON_URI)) {
                    icon[0] = input == null ? null : BitmapFactory.decodeStream(input);
                } catch (Throwable th) {
                    Log.w("TameDock", "custom icon unavailable: " + th);
                }
            }

            final HashMap<String, int[]> map = new HashMap<>();
            try (Cursor apps = context.getContentResolver().query(ConfigProvider.APPS_URI, null, null, null, null)) {
                if (apps != null) {
                    while (apps.moveToNext()) {
                        map.put(apps.getString(0), new int[]{apps.getInt(1), apps.getInt(2)});
                    }
                }
            } catch (Throwable th) {
                Log.w("TameDock", "app rules unavailable: " + th);
            }

            main().post(new Runnable() {
                @Override
                public final void run() {
                    DockModule.this.m17lambda$reload$10$ettamestatusdockDockModule(dockConfig, icon[0], map);
                }
            });
        } catch (Throwable th) {
            XposedBridge.log("TameDock: settings unavailable");
            XposedBridge.log(th);
            this.lastReport = "";
            report("Could not read settings from the app: " + th.getClass().getSimpleName());
        }
    }

    static /* synthetic */ Integer lambda$reload$9(Cursor cursor, String str) {
        int columnIndex = cursor.getColumnIndex(str);
        if (columnIndex < 0) {
            return null;
        }
        return Integer.valueOf(cursor.getInt(columnIndex));
    }

    /* JADX INFO: renamed from: lambda$reload$10$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m17lambda$reload$10$ettamestatusdockDockModule(DockConfig dockConfig, Bitmap bitmap, Map map) {
        this.config = dockConfig;
        this.customBitmap = bitmap;
        this.rules = map;
        updateOverride();
        if (this.bubble != null) {
            startTicker();
        }
        this.expanded = false;
        main().removeCallbacks(this.collapse);
        this.disabledByError = false;
        this.kBroken = false;
        this.lastReport = "";
        apply(true);
        kSchedule();
        if (this.hookErrors.isEmpty()) {
            return;
        }
        report(hookMessage());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void schedule() {
        if (this.scheduled) {
            return;
        }
        this.scheduled = true;
        main().post(new Runnable() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                DockModule.this.m19lambda$schedule$12$ettamestatusdockDockModule();
            }
        });
    }

    /* JADX INFO: renamed from: lambda$schedule$12$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m19lambda$schedule$12$ettamestatusdockDockModule() {
        this.scheduled = false;
        apply(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void apply(boolean z) {
        Rect boundingRectTop;
        String str;
        ViewGroup viewGroup = this.phone.get();
        if (viewGroup == null || this.contents == null || this.contentsOriginal == null || this.applying) {
            return;
        }
        this.applying = true;
        try {
            if (!active(viewGroup.getContext())) {
                boolean z2 = this.applied;
                restore();
                if (z2) {
                    ViewGroup.LayoutParams layoutParams = viewGroup.getLayoutParams();
                    int iNativeHeight = nativeHeight(viewGroup.getContext(), rotation(viewGroup.getContext()));
                    if (layoutParams.height != iNativeHeight) {
                        layoutParams.height = iNativeHeight;
                        viewGroup.setLayoutParams(layoutParams);
                    }
                }
                if (z || z2) {
                    refreshWindow();
                    refreshTint();
                }
                if (this.disabledByError) {
                    str = "Dock disabled after a layout error; see Vector logs.";
                } else {
                    str = "Connected to SystemUI · Dock disabled.";
                }
                report(str);
                this.applying = false;
                return;
            }
            if (!(viewGroup.getParent() instanceof View)) {
                this.applying = false;
                return;
            }
            if (this.container == null) {
                View view = (View) viewGroup.getParent();
                String resourceEntryName = "";
                try {
                    resourceEntryName = view.getResources().getResourceEntryName(view.getId());
                } catch (Exception e) {
                }
                if ("status_bar_container".equals(resourceEntryName)) {
                    this.container = view;
                    this.containerOriginal = new Snapshot(view);
                }
            }
            this.applied = true;
            float f = viewGroup.getResources().getDisplayMetrics().density;
            int iNativeHeight2 = nativeHeight(viewGroup.getContext(), rotation(viewGroup.getContext()));
            int iDockTop = this.config.dockTop(f);
            int iPx = this.config.px(this.config.height, f);
            int iDockTotal = this.config.dockTotal(iNativeHeight2, f);
            WindowInsets rootWindowInsets = viewGroup.getRootWindowInsets();
            DisplayCutout displayCutout = rootWindowInsets == null ? null : rootWindowInsets.getDisplayCutout();
            Rect rect = (displayCutout == null || (boundingRectTop = displayCutout.getBoundingRectTop()) == null || boundingRectTop.isEmpty()) ? null : boundingRectTop;
            ViewGroup.LayoutParams layoutParams2 = viewGroup.getLayoutParams();
            if (layoutParams2.height != iDockTotal) {
                layoutParams2.height = iDockTotal;
                viewGroup.setLayoutParams(layoutParams2);
            }
            int width = viewGroup.getWidth();
            if (width == 0) {
                width = viewGroup.getResources().getDisplayMetrics().widthPixels;
            }
            int i = width;
            int iSide = this.config.side(i);
            boolean z3 = this.config.bubble && !this.expanded;
            int i2 = z3 ? iPx : -1;
            int i3 = 49;
            if (z3) {
                if (this.config.bubbleSide == 1) {
                    i3 = 8388659;
                } else if (this.config.bubbleSide != 2) {
                    i3 = 8388661;
                }
            }
            int i4 = i3;
            int i5 = (!z3 || this.config.bubbleSide == 1) ? iSide : 0;
            int i6 = (!z3 || this.config.bubbleSide == 0) ? iSide : 0;
            FrameLayout.LayoutParams layoutParams3 = (FrameLayout.LayoutParams) this.contents.getLayoutParams();
            if (layoutParams3.height != iPx || layoutParams3.width != i2 || layoutParams3.topMargin != iDockTop || layoutParams3.leftMargin != i5 || layoutParams3.rightMargin != i6 || layoutParams3.bottomMargin != 0 || layoutParams3.gravity != i4) {
                layoutParams3.height = iPx;
                layoutParams3.width = i2;
                layoutParams3.topMargin = iDockTop;
                layoutParams3.leftMargin = i5;
                layoutParams3.rightMargin = i6;
                layoutParams3.bottomMargin = 0;
                layoutParams3.gravity = i4;
                this.contents.setLayoutParams(layoutParams3);
            }
            int iPx2 = z3 ? 0 : this.config.px(this.config.padding, f);
            if (this.contents.getPaddingLeft() != iPx2 || this.contents.getPaddingRight() != iPx2 || this.contents.getPaddingTop() != 0 || this.contents.getPaddingBottom() != 0) {
                this.contents.setPadding(iPx2, 0, iPx2, 0);
            }
            setChildrenHidden(z3);
            int i7 = i5;
            updateBubble(viewGroup, z3, iPx, iDockTop, i7, i6, i4);
            boolean z4 = this.config.split && !z3;
            float f2 = rect != null ? rect.left - i7 : (i / 2.0f) - i7;
            float f3 = rect != null ? rect.right - i7 : (i / 2.0f) - i7;
            float fPx = this.config.px(this.config.splitGap, f);
            Object tag = this.contents.getTag(2113994753);
            int i8 = iPx2;
            Rect rect2 = rect;
            boolean z5 = z3;
            int iHashCode = Arrays.hashCode(new int[]{leftArgb(), rightArgbNow(), iPx, this.config.tl, this.config.tr, this.config.br, this.config.bl, this.config.rtl, this.config.rtr, this.config.rbr, this.config.rbl, z5 ? 1 : 0, z4 ? 1 : 0, Math.round(f2), Math.round(f3), Math.round(fPx)});
            if (!(tag instanceof Integer) || ((Integer) tag).intValue() != iHashCode) {
                if (z4) {
                    this.contents.setBackground(new SplitDrawable(leftArgb(), rightArgbNow(), f2 - fPx, f3 + fPx, this.config.radiiPx(f), this.config.rightRadiiPx(f)));
                } else {
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setColor(leftArgb());
                    if (z5) {
                        gradientDrawable.setCornerRadius(iPx / 2.0f);
                    } else {
                        gradientDrawable.setCornerRadii(this.config.radiiPx(f));
                    }
                    this.contents.setBackground(gradientDrawable);
                }
                this.contents.setTag(2113994753, Integer.valueOf(iHashCode));
            }
            if (this.container != null && this.container.getBackground() != null) {
                this.container.setBackground(null);
            }
            View viewFind = find(viewGroup, "system_icon_area");
            if (viewFind == null && this.contents.getChildCount() > 1) {
                viewFind = this.contents.getChildAt(this.contents.getChildCount() - 1);
            }
            if (!z5 && this.left != null && viewFind != null && viewFind.getMeasuredWidth() > 0) {
                int i9 = i8 * 2;
                int iMax = Math.max(0, (((i - (iSide * 2)) - i9) - viewFind.getMeasuredWidth()) - this.config.px(8, f));
                if (rect2 != null && iDockTop < rect2.bottom && iDockTop + iPx > rect2.top) {
                    iMax = Math.min(iMax, Math.max(0, ((rect2.left - iSide) - i8) - this.config.px(6, f)));
                }
                if (z4) {
                    iMax = Math.min(iMax, Math.max(0, Math.round(f2 - fPx) - i9));
                }
                ViewGroup.LayoutParams layoutParams4 = this.left.getLayoutParams();
                if (layoutParams4.width != iMax) {
                    layoutParams4.width = iMax;
                    this.left.setLayoutParams(layoutParams4);
                }
            }
            if (z) {
                refreshWindow();
                refreshTint();
            }
            report("Connected to SystemUI · Dock applied");
            this.applying = false;
        } catch (Throwable th) {
            try {
                fail(th);
                restore();
                if (z) {
                    refreshWindow();
                }
            } finally {
                this.applying = false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshTint() {
        if (this.tintDispatcher == null || this.refreshingTint) {
            return;
        }
        this.refreshingTint = true;
        try {
            XposedHelpers.callMethod(this.tintDispatcher, "setIconsDarkArea", new Object[]{this.nativeAreas});
            XposedHelpers.callMethod(this.tintDispatcher, "applyDarkIntensity", new Object[]{Float.valueOf(this.nativeIntensity)});
        } catch (Throwable th) {
            try {
                XposedBridge.log("TameDock: icon tint refresh unavailable");
            } finally {
                this.refreshingTint = false;
            }
        }
    }

    private void refreshWindow() {
        Object obj = this.controller.get();
        if (obj == null) {
            return;
        }
        try {
            XposedHelpers.callMethod(obj, "apply", new Object[]{XposedHelpers.getObjectField(obj, "mCurrentState")});
        } catch (Throwable th) {
            fail(th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restore() {
        if (this.applied) {
            this.applied = false;
            setChildrenHidden(false);
            removeBubble();
            if (this.contentsOriginal != null) {
                this.contentsOriginal.restore();
            }
            if (this.rootOriginal != null) {
                this.rootOriginal.restore();
            }
            if (this.leftOriginal != null) {
                this.leftOriginal.restore();
            }
            if (this.cutoutOriginal != null) {
                this.cutoutOriginal.restore();
            }
            if (this.containerOriginal != null) {
                this.containerOriginal.restore();
            }
            if (this.cutout != null && this.cutoutOriginal != null) {
                this.cutout.setVisibility(this.cutoutOriginal.visibility);
            }
            if (this.contents != null) {
                this.contents.setTag(2113994753, null);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fail(Throwable th) {
        if (this.disabledByError) {
            return;
        }
        this.disabledByError = true;
        XposedBridge.log("TameDock: layout disabled after error");
        XposedBridge.log(th);
        report("Dock disabled after a layout error; see Vector logs.");
    }

    static /* synthetic */ void lambda$report$13(Context context, String str) {
        try {
            context.getContentResolver().call(ConfigProvider.URI, "report", str, (Bundle) null);
        } catch (Throwable th) {
            XposedBridge.log("TameDock: report failed: " + th);
            Log.w("TameDock", "report failed: " + th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void report(final String str) {
        if (this.context == null || str.equals(this.lastReport)) {
            return;
        }
        this.lastReport = str;
        final Context context = this.context;
        this.io.execute(new Runnable() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                DockModule.lambda$report$13(context, str);
            }
        });
    }

    private static final class SplitDrawable extends Drawable {
        private final float leftEdge;
        private final float[] lr;
        private final float rightEdge;
        private final float[] rr;
        private final Paint lp = new Paint(1);
        private final Paint rp = new Paint(1);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        SplitDrawable(int i, int i2, float f, float f2, float[] fArr, float[] fArr2) {
            this.lp.setColor(i);
            this.rp.setColor(i2);
            this.leftEdge = f;
            this.rightEdge = f2;
            this.lr = fArr;
            this.rr = fArr2;
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float fWidth = bounds.width();
            float fMax = Math.max(0.0f, Math.min(fWidth, this.leftEdge));
            float fMax2 = Math.max(0.0f, Math.min(fWidth, this.rightEdge));
            if (fMax > 0.0f) {
                this.rect.set(bounds.left, bounds.top, bounds.left + fMax, bounds.bottom);
                this.path.reset();
                this.path.addRoundRect(this.rect, this.lr, Path.Direction.CW);
                canvas.drawPath(this.path, this.lp);
            }
            if (fMax2 < fWidth) {
                this.rect.set(bounds.left + fMax2, bounds.top, bounds.right, bounds.bottom);
                this.path.reset();
                this.path.addRoundRect(this.rect, this.rr, Path.Direction.CW);
                canvas.drawPath(this.path, this.rp);
            }
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }
    }

    private int leftArgb() {
        int i = this.shownOv;
        int argb = i >= 0 ? i | (((this.config.opacity * 255) / 100) << 24) : this.config.argb();
        return hasDarkIconIn(this.phone.get()) ? argb & 16777215 : argb;
    }

    private int rightArgbNow() {
        int i = this.shownOv;
        int argb = i >= 0 ? i | (((this.config.rOpacity * 255) / 100) << 24) : this.config.rightArgb();
        return hasDarkIconIn(this.phone.get()) ? argb & 16777215 : argb;
    }

    private int lockScreenArgb() {
        int argb = this.config.argb();
        return hasDarkIconIn(this.kRoot.get()) ? argb & 16777215 : argb;
    }

    private static int lum(int color) {
        return (Color.red(color) * 299) + (Color.green(color) * 587) + (Color.blue(color) * 114);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean dark() {
        // Keep icon contrast tied to the dock color, not wallpaper-derived SystemUI tint.
        int i = this.shownOv;
        if (i < 0) {
            return this.config.darkIcons();
        }
        return lum(i) > 155000;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void foregroundChanged(String str) {
        if (str == null || str.isEmpty() || str.equals(this.foreground)) {
            return;
        }
        this.foreground = str;
        updateOverride();
    }

    private void updateOverride() {
        final String str = this.foreground;
        final DockConfig dockConfig = this.config;
        if (!dockConfig.appColors || this.context == null) {
            main().post(new Runnable() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda20
                @Override // java.lang.Runnable
                public final void run() {
                    DockModule.this.m21lambda$updateOverride$14$ettamestatusdockDockModule();
                }
            });
        } else {
            if (SYS.equals(str)) {
                return;
            }
            this.io.execute(new Runnable() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda21
                @Override // java.lang.Runnable
                public final void run() {
                    DockModule.this.m23lambda$updateOverride$16$ettamestatusdockDockModule(str, dockConfig);
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$updateOverride$14$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m21lambda$updateOverride$14$ettamestatusdockDockModule() {
        m22lambda$updateOverride$15$ettamestatusdockDockModule(-1);
    }

    /* JADX INFO: renamed from: lambda$updateOverride$16$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m23lambda$updateOverride$16$ettamestatusdockDockModule(String str, DockConfig dockConfig) {
        int iIconColor = -1;
        try {
            int[] iArr = this.rules.get(str);
            if (iArr != null && iArr[0] == 1) {
                iIconColor = iArr[1] & 16777215;
            } else if ((iArr != null && iArr[0] == 2) || (iArr == null && dockConfig.appAuto)) {
                iIconColor = iconColor(str);
            }
        } catch (Throwable th) {
            Log.w("TameDock", "override: " + th);
        }
        final int resolvedIconColor = iIconColor;
        main().post(new Runnable() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                DockModule.this.m22lambda$updateOverride$15$ettamestatusdockDockModule(resolvedIconColor);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: animateOv, reason: merged with bridge method [inline-methods] */
    public void m22lambda$updateOverride$15$ettamestatusdockDockModule(final int i) {
        int i2 = this.shownOv >= 0 ? this.shownOv : this.config.color & 16777215;
        int i3 = i >= 0 ? i : 16777215 & this.config.color;
        if (this.ovAnim != null) {
            this.ovAnim.removeAllListeners();
            this.ovAnim.cancel();
        }
        if (this.shownOv >= 0 || i >= 0) {
            this.ovAnim = ValueAnimator.ofObject(new ArgbEvaluator(), Integer.valueOf(i2 | (-16777216)), Integer.valueOf(i3 | (-16777216)));
            this.ovAnim.setDuration(240L);
            this.ovAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda1
                @Override // android.animation.ValueAnimator.AnimatorUpdateListener
                public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                    DockModule.this.m4lambda$animateOv$17$ettamestatusdockDockModule(valueAnimator);
                }
            });
            this.ovAnim.addListener(new AnimatorListenerAdapter() { // from class: et.tame.statusdock.DockModule.18
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    if (i < 0) {
                        DockModule.this.shownOv = -1;
                    }
                    DockModule.this.lastDark = DockModule.this.dark();
                    DockModule.this.refreshTint();
                    DockModule.this.schedule();
                }
            });
            this.ovAnim.start();
        }
    }

    /* JADX INFO: renamed from: lambda$animateOv$17$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m4lambda$animateOv$17$ettamestatusdockDockModule(ValueAnimator valueAnimator) {
        this.shownOv = ((Integer) valueAnimator.getAnimatedValue()).intValue() & 16777215;
        boolean zDark = dark();
        if (zDark != this.lastDark) {
            this.lastDark = zDark;
            refreshTint();
        }
        schedule();
    }

    private int iconColor(String str) {
        int iHSVToColor;
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        Integer num = this.autoCache.get(str);
        if (num != null) {
            return num.intValue();
        }
        try {
            Drawable applicationIcon = this.context.getPackageManager().getApplicationIcon(str);
            int i6 = 48;
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmapCreateBitmap);
            int i7 = 0;
            applicationIcon.setBounds(0, 0, 48, 48);
            applicationIcon.draw(canvas);
            float[] fArr = new float[3];
            int i8 = 12;
            double[] dArr = new double[12];
            long[] jArr = new long[12];
            long[] jArr2 = new long[12];
            long[] jArr3 = new long[12];
            long[] jArr4 = new long[12];
            int i9 = 0;
            long j = 0;
            long j2 = 0;
            long j3 = 0;
            long j4 = 0;
            while (i9 < i6) {
                int i10 = i7;
                while (i7 < i6) {
                    int pixel = bitmapCreateBitmap.getPixel(i7, i9);
                    if (Color.alpha(pixel) < 200) {
                        i4 = i8;
                        i5 = i7;
                    } else {
                        int iRed = Color.red(pixel);
                        int iGreen = Color.green(pixel);
                        int iBlue = Color.blue(pixel);
                        i4 = i8;
                        i5 = i7;
                        long j5 = iRed;
                        j2 += j5;
                        long j6 = iGreen;
                        j3 += j6;
                        long j7 = iBlue;
                        j4 += j7;
                        j++;
                        Color.RGBToHSV(iRed, iGreen, iBlue, fArr);
                        if (fArr[1] >= 0.25f && fArr[2] >= 0.25f) {
                            int i11 = ((int) (fArr[i10] / 30.0f)) % 12;
                            dArr[i11] = dArr[i11] + ((double) (fArr[1] * fArr[2]));
                            jArr[i11] = jArr[i11] + j5;
                            jArr2[i11] = jArr2[i11] + j6;
                            jArr3[i11] = jArr3[i11] + j7;
                            jArr4[i11] = jArr4[i11] + 1;
                        }
                    }
                    i7 = i5 + 1;
                    i8 = i4;
                    bitmapCreateBitmap = bitmapCreateBitmap;
                    i6 = 48;
                }
                i9++;
                i7 = i10;
                i6 = 48;
            }
            int i12 = i8;
            int i13 = 1;
            while (true) {
                int i14 = i12;
                if (i13 >= i14) {
                    break;
                }
                if (dArr[i13] > dArr[i7]) {
                    i7 = i13;
                }
                i13++;
                i12 = i14;
            }
            if (dArr[i7] > 0.0d && jArr4[i7] > 0) {
                i = (int) (jArr[i7] / jArr4[i7]);
                i2 = (int) (jArr2[i7] / jArr4[i7]);
                i3 = (int) (jArr3[i7] / jArr4[i7]);
            } else if (j > 0) {
                i = (int) (j2 / j);
                i2 = (int) (j3 / j);
                i3 = (int) (j4 / j);
            } else {
                i = 35;
                i2 = 87;
                i3 = 137;
            }
            Color.RGBToHSV(i, i2, i3, fArr);
            fArr[2] = Math.min(fArr[2], 0.85f);
            iHSVToColor = Color.HSVToColor(fArr) & 16777215;
        } catch (Throwable th) {
            Log.w("TameDock", "icon colour for " + str + ": " + th);
            iHSVToColor = -1;
        }
        if (iHSVToColor >= 0) {
            this.autoCache.put(str, Integer.valueOf(iHSVToColor));
        }
        return iHSVToColor;
    }

    private void feedGestures(ViewGroup viewGroup, MotionEvent motionEvent) {
        if (this.contents != null) {
            if (this.config.bubble && !this.expanded) {
                return;
            }
            int actionMasked = motionEvent.getActionMasked();
            if (motionEvent.getEventTime() == this.lastFedTime && actionMasked == this.lastFedAction) {
                return;
            }
            this.lastFedTime = motionEvent.getEventTime();
            this.lastFedAction = actionMasked;
            if (actionMasked == 0) {
                this.gestureOn = motionEvent.getX() >= ((float) this.contents.getLeft()) && motionEvent.getX() <= ((float) this.contents.getRight()) && motionEvent.getY() >= ((float) this.contents.getTop()) && motionEvent.getY() <= ((float) this.contents.getBottom());
                this.swipeAcc = 0.0f;
            }
            if (this.gestureOn) {
                if (this.gd == null) {
                    this.gd = new GestureDetector(viewGroup.getContext(), this.gestureListener, main());
                }
                this.gd.onTouchEvent(motionEvent);
                if (actionMasked == 1 || actionMasked == 3) {
                    this.gestureOn = false;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void runAction(int i) {
        Context context = this.context;
        if (context == null) {
            return;
        }
        try {
            ViewGroup viewGroup = this.phone.get();
            if (viewGroup != null) {
                viewGroup.performHapticFeedback(0);
            }
            int i2 = 1;
            if (i != 1) {
                if (i != 2) {
                    if (i != 3) {
                        if (i == 4) {
                            AudioManager audioManager = (AudioManager) context.getSystemService("audio");
                            if (audioManager.getRingerMode() != 2) {
                                i2 = 2;
                            }
                            audioManager.setRingerMode(i2);
                            return;
                        }
                        return;
                    }
                    XposedHelpers.callMethod(context.getSystemService("statusbar"), "expandSettingsPanel", new Object[0]);
                    return;
                }
                toggleTorch(context);
                return;
            }
            XposedHelpers.callMethod((PowerManager) context.getSystemService("power"), "goToSleep", new Object[]{Long.valueOf(SystemClock.uptimeMillis())});
        } catch (Throwable th) {
            Log.w("TameDock", "action " + i + " failed: " + th);
        }
    }

    private void toggleTorch(Context context) throws Exception {
        CameraManager cameraManager = (CameraManager) context.getSystemService("camera");
        if (this.torchId == null) {
            for (String str : cameraManager.getCameraIdList()) {
                CameraCharacteristics cameraCharacteristics = cameraManager.getCameraCharacteristics(str);
                Boolean bool = (Boolean) cameraCharacteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                Integer num = (Integer) cameraCharacteristics.get(CameraCharacteristics.LENS_FACING);
                if (Boolean.TRUE.equals(bool) && num != null && num.intValue() == 1) {
                    this.torchId = str;
                    break;
                }
            }
            cameraManager.registerTorchCallback(new CameraManager.TorchCallback() { // from class: et.tame.statusdock.DockModule.20
                @Override // android.hardware.camera2.CameraManager.TorchCallback
                public void onTorchModeChanged(String str2, boolean z) {
                    if (str2.equals(DockModule.this.torchId)) {
                        DockModule.this.torchOn = z;
                    }
                }
            }, main());
        }
        if (this.torchId != null) {
            cameraManager.setTorchMode(this.torchId, true ^ this.torchOn);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void swipeStep(int i) {
        Context context = this.context;
        if (context == null) {
            return;
        }
        try {
            int i2 = 1;
            if (this.config.gSwipe == 1) {
                ContentResolver contentResolver = context.getContentResolver();
                Settings.System.putInt(contentResolver, "screen_brightness_mode", 0);
                Settings.System.putInt(contentResolver, "screen_brightness", Math.max(1, Math.min(255, Settings.System.getInt(contentResolver, "screen_brightness", 128) + (i * 10))));
            } else if (this.config.gSwipe == 2) {
                AudioManager audioManager = (AudioManager) context.getSystemService("audio");
                if (i <= 0) {
                    i2 = -1;
                }
                audioManager.adjustStreamVolume(3, i2, 0);
            }
        } catch (Throwable th) {
            Log.w("TameDock", "swipe failed: " + th);
        }
    }

    private void startTicker() {
        main().removeCallbacks(this.ticker);
        this.lastRxAt = 0L;
        if (this.bubble != null) {
            main().post(this.ticker);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pollMedia() {
        MediaController next;
        String string = "";
        try {
            List<MediaController> activeSessions = ((MediaSessionManager) this.context.getSystemService("media_session")).getActiveSessions(null);
            Iterator<MediaController> it = activeSessions.iterator();
            while (true) {
                if (!it.hasNext()) {
                    next = null;
                    break;
                }
                next = it.next();
                PlaybackState playbackState = next.getPlaybackState();
                if (playbackState != null && playbackState.getState() == 3) {
                    break;
                }
            }
            if (next == null && !activeSessions.isEmpty()) {
                next = activeSessions.get(0);
            }
            boolean z = true;
            this.hasMedia = next != null;
            this.mediaPlaying = false;
            this.mediaArt = null;
            this.mediaTitle = "";
            if (next != null) {
                PlaybackState playbackState2 = next.getPlaybackState();
                if (playbackState2 == null || playbackState2.getState() != 3) {
                    z = false;
                }
                this.mediaPlaying = z;
                MediaMetadata metadata = next.getMetadata();
                if (metadata != null) {
                    Bitmap bitmap = metadata.getBitmap("android.media.metadata.ALBUM_ART");
                    if (bitmap == null) {
                        bitmap = metadata.getBitmap("android.media.metadata.ART");
                    }
                    this.mediaArt = bitmap;
                    CharSequence text = metadata.getText("android.media.metadata.TITLE");
                    if (text != null) {
                        string = text.toString();
                    }
                    this.mediaTitle = string;
                }
            }
        } catch (Throwable th) {
            this.hasMedia = false;
            this.mediaPlaying = false;
            this.mediaArt = null;
        }
    }

    /* JADX INFO: renamed from: lambda$new$18$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m15lambda$new$18$ettamestatusdockDockModule() {
        this.expanded = false;
        schedule();
    }

    private void scheduleCollapse() {
        main().removeCallbacks(this.collapse);
        if (this.config.bubbleSecs > 0) {
            main().postDelayed(this.collapse, ((long) this.config.bubbleSecs) * 1000);
        }
    }

    private void setChildrenHidden(boolean z) {
        if (this.contents == null || this.childrenHidden == z) {
            return;
        }
        this.childrenHidden = z;
        for (int i = 0; i < this.contents.getChildCount(); i++) {
            this.contents.getChildAt(i).setAlpha(z ? 0.0f : 1.0f);
        }
    }

    private void removeBubble() {
        main().removeCallbacks(this.ticker);
        BubbleView bubbleView = this.bubble;
        if (bubbleView != null) {
            this.bubble = null;
            ViewParent parent = bubbleView.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(bubbleView);
            }
        }
    }

    private void updateBubble(ViewGroup viewGroup, boolean z, int i, int i2, int i3, int i4, int i5) {
        if (!z) {
            removeBubble();
            return;
        }
        if (this.bubble == null || this.bubble.getParent() != viewGroup) {
            removeBubble();
            this.bubble = new BubbleView(viewGroup.getContext());
            this.bubble.setClickable(true);
            this.bubble.setContentDescription("Expand status bar");
            this.bubble.setOnClickListener(new View.OnClickListener() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda10
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    DockModule.this.m20lambda$updateBubble$19$ettamestatusdockDockModule(view);
                }
            });
            viewGroup.addView(this.bubble, new FrameLayout.LayoutParams(i, i, i5));
            startTicker();
        }
        FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.bubble.getLayoutParams();
        if (layoutParams.width != i || layoutParams.height != i || layoutParams.topMargin != i2 || layoutParams.leftMargin != i3 || layoutParams.rightMargin != i4 || layoutParams.gravity != i5) {
            layoutParams.width = i;
            layoutParams.height = i;
            layoutParams.topMargin = i2;
            layoutParams.leftMargin = i3;
            layoutParams.rightMargin = i4;
            layoutParams.gravity = i5;
            this.bubble.setLayoutParams(layoutParams);
        }
        this.bubble.bringToFront();
        this.bubble.invalidate();
    }

    /* JADX INFO: renamed from: lambda$updateBubble$19$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m20lambda$updateBubble$19$ettamestatusdockDockModule(View view) {
        this.expanded = true;
        scheduleCollapse();
        schedule();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onBarTouch(XC_MethodHook.MethodHookParam methodHookParam) {
        ViewGroup viewGroup = (ViewGroup) methodHookParam.thisObject;
        if (viewGroup != this.phone.get() || !active(viewGroup.getContext())) {
            return;
        }
        MotionEvent motionEvent = (MotionEvent) methodHookParam.args[0];
        int actionMasked = motionEvent.getActionMasked();
        boolean zEquals = "onInterceptTouchEvent".equals(methodHookParam.method.getName());
        if (this.config.gDouble != 0 || this.config.gLong != 0 || this.config.gSwipe != 0) {
            feedGestures(viewGroup, motionEvent);
        }
        if (this.config.bubble) {
            if (!this.expanded) {
                BubbleView bubbleView = this.bubble;
                if (bubbleView != null && bubbleView.getParent() == viewGroup) {
                    if (actionMasked == 0) {
                        this.bubbleTouch = motionEvent.getX() >= ((float) bubbleView.getLeft()) && motionEvent.getX() <= ((float) bubbleView.getRight()) && motionEvent.getY() >= ((float) bubbleView.getTop()) && motionEvent.getY() <= ((float) bubbleView.getBottom());
                    }
                    if (this.bubbleTouch) {
                        methodHookParam.setResult(zEquals ? Boolean.FALSE : Boolean.TRUE);
                    }
                    if (actionMasked == 1 || actionMasked == 3) {
                        this.bubbleTouch = false;
                        return;
                    }
                    return;
                }
                return;
            }
            float scaledTouchSlop = ViewConfiguration.get(viewGroup.getContext()).getScaledTouchSlop();
            if (actionMasked != 0) {
                if (actionMasked != 2 || !this.tapTracking || (Math.abs(motionEvent.getX() - this.tapX) <= scaledTouchSlop && Math.abs(motionEvent.getY() - this.tapY) <= scaledTouchSlop)) {
                    if (actionMasked != 1 || !this.tapTracking) {
                        if (actionMasked == 3) {
                            this.tapTracking = false;
                            return;
                        }
                        return;
                    }
                    this.tapTracking = false;
                    if (motionEvent.getEventTime() - this.tapAt >= 350 || this.contents == null || motionEvent.getY() < this.contents.getTop() || motionEvent.getY() > this.contents.getBottom()) {
                        return;
                    }
                    main().removeCallbacks(this.collapse);
                    main().post(this.collapse);
                    return;
                }
                this.tapTracking = false;
                return;
            }
            this.tapTracking = true;
            this.tapX = motionEvent.getX();
            this.tapY = motionEvent.getY();
            this.tapAt = motionEvent.getEventTime();
        }
    }

    private void startSensors(Context context) {
        try {
            readBattery(context.registerReceiver(new BroadcastReceiver() { // from class: et.tame.statusdock.DockModule.22
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context2, Intent intent) {
                    DockModule.this.readBattery(intent);
                }
            }, new IntentFilter("android.intent.action.BATTERY_CHANGED"), 2));
        } catch (Throwable th) {
            Log.w("TameDock", "battery sensor failed: " + th);
        }
        try {
            ((ConnectivityManager) context.getSystemService("connectivity")).registerNetworkCallback(new NetworkRequest.Builder().addTransportType(1).build(), new ConnectivityManager.NetworkCallback() { // from class: et.tame.statusdock.DockModule.23
                @Override // android.net.ConnectivityManager.NetworkCallback
                public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
                    int i;
                    DockModule.this.wifiOn = true;
                    try {
                        TransportInfo transportInfo = networkCapabilities.getTransportInfo();
                        if (transportInfo instanceof WifiInfo) {
                            int rssi = ((WifiInfo) transportInfo).getRssi();
                            DockModule dockModule = DockModule.this;
                            if (rssi <= -100) {
                                i = 0;
                            } else {
                                i = rssi >= -55 ? 4 : (int) (((rssi + 100) * 4.0f) / 45.0f);
                            }
                            dockModule.wifiLevel = i;
                        }
                    } catch (Throwable th2) {
                    }
                    DockModule.this.redrawBubble();
                }

                @Override // android.net.ConnectivityManager.NetworkCallback
                public void onLost(Network network) {
                    DockModule.this.wifiOn = false;
                    DockModule.this.redrawBubble();
                }
            });
        } catch (Throwable th2) {
            Log.w("TameDock", "wifi sensor failed: " + th2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void readBattery(Intent intent) {
        if (intent == null) {
            return;
        }
        int intExtra = intent.getIntExtra("level", -1);
        int intExtra2 = intent.getIntExtra("scale", 100);
        int intExtra3 = intent.getIntExtra("status", -1);
        boolean z = true;
        this.battLevel = intExtra >= 0 ? Math.round((intExtra * 100.0f) / Math.max(1, intExtra2)) : -1;
        if (intExtra3 != 2 && intExtra3 != 5) {
            z = false;
        }
        this.battCharging = z;
        this.battTemp = intent.getIntExtra("temperature", 0) / 10.0f;
        redrawBubble();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void redrawBubble() {
        main().post(new Runnable() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda11
            @Override // java.lang.Runnable
            public final void run() {
                DockModule.this.m16lambda$redrawBubble$20$ettamestatusdockDockModule();
            }
        });
    }

    /* JADX INFO: renamed from: lambda$redrawBubble$20$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m16lambda$redrawBubble$20$ettamestatusdockDockModule() {
        BubbleView bubbleView = this.bubble;
        if (bubbleView != null) {
            bubbleView.invalidate();
        }
    }

    private final class BubbleView extends View {
        private final Paint p;
        private final RectF r;

        BubbleView(Context context) {
            super(context);
            this.p = new Paint(1);
            this.r = new RectF();
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            String strValueOf;
            String str;
            float width = getWidth();
            float height = getHeight();
            float f = width / 2.0f;
            float f2 = height / 2.0f;
            float f3 = getResources().getDisplayMetrics().density;
            int i = DockModule.this.dark() ? -15658735 : -1;
            int i2 = 70;
            if (DockModule.this.config.bubbleIcon != 0) {
                if (DockModule.this.config.bubbleIcon == 1) {
                    int iMin = DockModule.this.wifiOn ? Math.min(2, DockModule.this.wifiLevel / 2) + 1 : 0;
                    float f4 = height * 0.7f;
                    this.p.setStyle(Paint.Style.FILL);
                    this.p.setColor(i);
                    this.p.setAlpha(DockModule.this.wifiOn ? 255 : 70);
                    canvas.drawCircle(f, f4, 0.055f * height, this.p);
                    this.p.setStyle(Paint.Style.STROKE);
                    this.p.setStrokeWidth(Math.max(f3 * 2.0f, 0.075f * height));
                    this.p.setStrokeCap(Paint.Cap.ROUND);
                    int i3 = 1;
                    while (i3 <= 3) {
                        float f5 = ((i3 * 0.13f) + 0.13f) * height;
                        this.r.set(f - f5, f4 - f5, f + f5, f5 + f4);
                        this.p.setColor(i);
                        this.p.setAlpha(i3 <= iMin ? 255 : i2);
                        canvas.drawArc(this.r, -135.0f, 90.0f, false, this.p);
                        i3++;
                        i2 = 70;
                    }
                    if (!DockModule.this.wifiOn) {
                        this.p.setAlpha(255);
                        float f6 = height * 0.22f;
                        canvas.drawLine(f - f6, f2 - f6, f + f6, f2 + f6, this.p);
                        return;
                    }
                    return;
                }
                if (DockModule.this.config.bubbleIcon == 3) {
                    long j = DockModule.this.rxSpeed;
                    if (j >= 1000000) {
                        strValueOf = String.format(Locale.US, j >= 10000000 ? "%.0f" : "%.1f", Double.valueOf(j / 1000000.0d));
                        str = "MB/s";
                    } else {
                        strValueOf = String.valueOf(j / 1000);
                        str = "KB/s";
                    }
                    this.p.setStyle(Paint.Style.FILL);
                    this.p.setColor(i);
                    this.p.setTextAlign(Paint.Align.CENTER);
                    this.p.setTypeface(Typeface.create("sans-serif-medium", 0));
                    this.p.setTextSize((strValueOf.length() > 3 ? 0.27f : 0.33f) * height);
                    canvas.drawText(strValueOf, f, (0.04f * height) + f2, this.p);
                    this.p.setTextSize(0.17f * height);
                    this.p.setAlpha(190);
                    canvas.drawText("↓ " + str, f, f2 + (height * 0.3f), this.p);
                    return;
                }
                if (DockModule.this.config.bubbleIcon != 4) {
                    if (DockModule.this.config.bubbleIcon == 5) {
                        Bitmap bitmap = DockModule.this.mediaArt;
                        float fMin = (Math.min(width, height) / 2.0f) - (f3 * 3.0f);
                        if (bitmap != null) {
                            BitmapShader bitmapShader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                            Matrix matrix = new Matrix();
                            float fMin2 = (fMin * 2.0f) / Math.min(bitmap.getWidth(), bitmap.getHeight());
                            matrix.setScale(fMin2, fMin2);
                            matrix.postTranslate(f - ((bitmap.getWidth() * fMin2) / 2.0f), f2 - ((bitmap.getHeight() * fMin2) / 2.0f));
                            bitmapShader.setLocalMatrix(matrix);
                            this.p.setStyle(Paint.Style.FILL);
                            this.p.setShader(bitmapShader);
                            canvas.drawCircle(f, f2, fMin, this.p);
                            this.p.setShader(null);
                            this.p.setColor(1711276032);
                            canvas.drawCircle(f, f2, fMin, this.p);
                        }
                        int i4 = bitmap != null ? -1 : i;
                        this.p.setStyle(Paint.Style.FILL);
                        this.p.setColor(i4);
                        if (DockModule.this.hasMedia) {
                            if (DockModule.this.mediaPlaying) {
                                float f7 = 0.07f * height;
                                float f8 = 1.6f * f7;
                                float f9 = (height * 0.26f) / 2.0f;
                                float f10 = f2 - f9;
                                float f11 = 0.6f * f7;
                                float f12 = f2 + f9;
                                this.r.set(f - f8, f10, f - f11, f12);
                                float f13 = f7 / 2.0f;
                                canvas.drawRoundRect(this.r, f13, f13, this.p);
                                this.r.set(f11 + f, f10, f + f8, f12);
                                canvas.drawRoundRect(this.r, f13, f13, this.p);
                                return;
                            }
                            Path path = new Path();
                            float f14 = height * 0.15f;
                            float f15 = f - (0.7f * f14);
                            path.moveTo(f15, f2 - f14);
                            path.lineTo(f + (1.1f * f14), f2);
                            path.lineTo(f15, f2 + f14);
                            path.close();
                            canvas.drawPath(path, this.p);
                            return;
                        }
                        this.p.setTextAlign(Paint.Align.CENTER);
                        this.p.setTextSize(height * 0.42f);
                        canvas.drawText("♪", f, f2 - ((this.p.ascent() + this.p.descent()) / 2.0f), this.p);
                        return;
                    }
                    Bitmap bitmap2 = DockModule.this.customBitmap;
                    if (bitmap2 != null) {
                        BitmapShader bitmapShader2 = new BitmapShader(bitmap2, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                        Matrix matrix2 = new Matrix();
                        float fMin3 = (Math.min(width, height) / 2.0f) - (f3 * 3.0f);
                        float fMin4 = (fMin3 * 2.0f) / Math.min(bitmap2.getWidth(), bitmap2.getHeight());
                        matrix2.setScale(fMin4, fMin4);
                        matrix2.postTranslate(f - ((bitmap2.getWidth() * fMin4) / 2.0f), f2 - ((bitmap2.getHeight() * fMin4) / 2.0f));
                        bitmapShader2.setLocalMatrix(matrix2);
                        this.p.setStyle(Paint.Style.FILL);
                        this.p.setShader(bitmapShader2);
                        canvas.drawCircle(f, f2, fMin3, this.p);
                        this.p.setShader(null);
                        return;
                    }
                    this.p.setStyle(Paint.Style.FILL);
                    this.p.setColor(i);
                    this.p.setTextAlign(Paint.Align.CENTER);
                    this.p.setTextSize(height * 0.4f);
                    canvas.drawText("?", f, f2 - ((this.p.ascent() + this.p.descent()) / 2.0f), this.p);
                    return;
                }
                this.p.setStyle(Paint.Style.FILL);
                this.p.setColor(DockModule.this.battTemp >= 40.0f ? -36797 : i);
                this.p.setTextAlign(Paint.Align.CENTER);
                this.p.setTypeface(Typeface.create("sans-serif-medium", 0));
                this.p.setTextSize(0.34f * height);
                canvas.drawText(String.format(Locale.US, "%.0f°", Float.valueOf(DockModule.this.battTemp)), f, (0.06f * height) + f2, this.p);
                this.p.setColor(i);
                this.p.setAlpha(170);
                this.p.setTextSize(0.16f * height);
                canvas.drawText("BATTERY", f, f2 + (height * 0.3f), this.p);
                return;
            }
            float fMax = Math.max(f3 * 2.0f, 0.08f * height);
            float f16 = (fMax / 2.0f) + (0.12f * height);
            this.r.set(f16, f16, width - f16, height - f16);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(fMax);
            this.p.setColor(i);
            this.p.setAlpha(70);
            canvas.drawArc(this.r, 0.0f, 360.0f, false, this.p);
            int i5 = DockModule.this.battLevel < 0 ? 0 : DockModule.this.battLevel;
            this.p.setColor(DockModule.this.battCharging ? -10693028 : i);
            this.p.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawArc(this.r, -90.0f, (i5 * 360.0f) / 100.0f, false, this.p);
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(i);
            this.p.setTextAlign(Paint.Align.CENTER);
            this.p.setTextSize(height * 0.28f);
            this.p.setTypeface(Typeface.create("sans-serif-medium", 0));
            canvas.drawText(DockModule.this.battLevel < 0 ? "–" : String.valueOf(DockModule.this.battLevel), f, f2 - ((this.p.ascent() + this.p.descent()) / 2.0f), this.p);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void kFail(Throwable th) {
        if (this.kBroken) {
            return;
        }
        this.kBroken = true;
        XposedBridge.log("TameDock: lock-screen dock error");
        XposedBridge.log(th);
        Log.e("TameDock", "lock-screen dock error: " + th);
        try {
            kRestore();
            refreshTint();
        } catch (Throwable th2) {
        }
        report("Lock-screen dock disabled after an error; normal dock unaffected.");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void kBind(ViewGroup viewGroup) {
        if (this.kRoot.get() != viewGroup) {
            kRestore();
            this.kRoot = new WeakReference<>(viewGroup);
            this.kContents = null;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View childAt = viewGroup.getChildAt(i);
                if (childAt instanceof ViewGroup) {
                    ViewGroup viewGroup2 = (ViewGroup) childAt;
                    if (viewGroup2.getChildCount() >= 2 && (childAt.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
                        this.kContents = viewGroup2;
                        break;
                    }
                }
            }
            if (this.kContents == null) {
                Log.w("TameDock", "lock-screen layout not recognised: " + describe(viewGroup));
                return;
            }
            this.kLeft = this.kContents.getChildAt(0);
            this.kEnd = null;
            for (int childCount = this.kContents.getChildCount() - 1; childCount > 0; childCount--) {
                View childAt2 = this.kContents.getChildAt(childCount);
                if (childAt2 instanceof LinearLayout) {
                    this.kEnd = childAt2;
                    break;
                }
            }
            this.kCarrier = find(viewGroup, "keyguard_carrier_text");
            this.kRootS = new InPlace(viewGroup);
            this.kContentsS = new InPlace(this.kContents);
            this.kLeftS = this.kLeft == null ? null : new InPlace(this.kLeft);
            this.kEndS = this.kEnd == null ? null : new InPlace(this.kEnd);
            this.kCarrierS = this.kCarrier != null ? new InPlace(this.kCarrier) : null;
            Log.i("TameDock", "lock-screen bar bound: " + describe(viewGroup));
        }
        kSchedule();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void kSchedule() {
        if (this.kScheduled) {
            return;
        }
        this.kScheduled = true;
        main().postDelayed(new Runnable() { // from class: et.tame.statusdock.DockModule$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                DockModule.this.m14lambda$kSchedule$21$ettamestatusdockDockModule();
            }
        }, 50L);
    }

    /* JADX INFO: renamed from: lambda$kSchedule$21$et-tame-statusdock-DockModule, reason: not valid java name */
    /* synthetic */ void m14lambda$kSchedule$21$ettamestatusdockDockModule() {
        this.kScheduled = false;
        kApply();
    }

    private void kApply() {
        ViewGroup viewGroup = this.kRoot.get();
        if (viewGroup == null || this.kContents == null || this.kApplying || this.kBroken) {
            return;
        }
        boolean wasApplied = this.kApplied;
        this.kApplying = true;
        try {
            Context context = viewGroup.getContext();
            if (this.config.enabled && this.config.lock) {
                float f = viewGroup.getResources().getDisplayMetrics().density;
                int iDockTop = this.config.dockTop(f);
                int iPx = this.config.px(this.config.height, f);
                int width = viewGroup.getWidth();
                if (width == 0) {
                    width = viewGroup.getResources().getDisplayMetrics().widthPixels;
                }
                int iSide = this.config.side(width);
                int iPx2 = this.config.px(this.config.padding, f);
                this.kApplied = true;
                ViewGroup.LayoutParams layoutParams = viewGroup.getLayoutParams();
                int i = iDockTop + iPx;
                int iMax = Math.max(Math.max(0, this.kRootS.h), this.config.px(4, f) + i);
                if (this.kRootS.h > 0 && layoutParams.height != iMax) {
                    layoutParams.height = iMax;
                    viewGroup.setLayoutParams(layoutParams);
                }
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) this.kContents.getLayoutParams();
                if (marginLayoutParams.height != iPx || marginLayoutParams.width != -1 || marginLayoutParams.topMargin != iDockTop || marginLayoutParams.leftMargin != iSide || marginLayoutParams.rightMargin != iSide || marginLayoutParams.bottomMargin != 0) {
                    marginLayoutParams.height = iPx;
                    marginLayoutParams.width = -1;
                    marginLayoutParams.topMargin = iDockTop;
                    marginLayoutParams.leftMargin = iSide;
                    marginLayoutParams.rightMargin = iSide;
                    marginLayoutParams.bottomMargin = 0;
                    this.kContents.setLayoutParams(marginLayoutParams);
                }
                if (this.kContents.getPaddingLeft() != iPx2 || this.kContents.getPaddingRight() != iPx2 || this.kContents.getPaddingTop() != 0 || this.kContents.getPaddingBottom() != 0) {
                    this.kContents.setPadding(iPx2, 0, iPx2, 0);
                }
                if (this.kEnd != null && this.kEnd.getPaddingTop() != 0) {
                    this.kEnd.setPadding(this.kEnd.getPaddingLeft(), 0, this.kEnd.getPaddingRight(), 0);
                }
                if (this.kCarrier != null && this.kCarrier.getPaddingTop() != 0) {
                    this.kCarrier.setPadding(this.kCarrier.getPaddingLeft(), 0, this.kCarrier.getPaddingRight(), 0);
                }
                if (this.kCarrier != null && this.kCarrierS != null) {
                    this.kCarrier.setVisibility(this.config.hideCarrier ? View.GONE : this.kCarrierS.visibility);
                }
                Object tag = this.kContents.getTag(2113994754);
                int lockScreenArgb = lockScreenArgb();
                int iHashCode = Arrays.hashCode(new int[]{lockScreenArgb, iPx, this.config.tl, this.config.tr, this.config.br, this.config.bl});
                if (!(tag instanceof Integer) || ((Integer) tag).intValue() != iHashCode) {
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setColor(lockScreenArgb);
                    gradientDrawable.setCornerRadii(this.config.radiiPx(f));
                    this.kContents.setBackground(gradientDrawable);
                    this.kContents.setTag(2113994754, Integer.valueOf(iHashCode));
                }
                if (this.kLeft != null && this.kEnd != null && this.kEnd.getMeasuredWidth() > 0) {
                    int iMax2 = Math.max(0, (((width - (iSide * 2)) - (iPx2 * 2)) - this.kEnd.getMeasuredWidth()) - this.config.px(8, f));
                    Rect rectCameraRect = cameraRect(viewGroup);
                    if (rectCameraRect != null && iDockTop < rectCameraRect.bottom && i > rectCameraRect.top) {
                        iMax2 = Math.min(iMax2, Math.max(0, ((rectCameraRect.left - iSide) - iPx2) - this.config.px(6, f)));
                    }
                    ViewGroup.LayoutParams layoutParams2 = this.kLeft.getLayoutParams();
                    if (layoutParams2.width != iMax2) {
                        layoutParams2.width = iMax2;
                        this.kLeft.setLayoutParams(layoutParams2);
                    }
                }
                if (this.kLeft != null) {
                    int[] leftLocation = new int[2];
                    int[] contentsLocation = new int[2];
                    this.kLeft.getLocationOnScreen(leftLocation);
                    this.kContents.getLocationOnScreen(contentsLocation);
                    float alignedTranslationX = this.kLeft.getTranslationX()
                            + contentsLocation[0] + this.kContents.getPaddingLeft()
                            - leftLocation[0];
                    if (this.kLeft.getTranslationX() != alignedTranslationX) {
                        this.kLeft.setTranslationX(alignedTranslationX);
                    }
                }
                if (this.kLeft != null && this.kLeftS != null && this.kLeft.getHeight() > 0
                        && this.kContents.getHeight() > 0) {
                    float centeredTranslationY = this.kLeftS.translationY
                            + ((this.kContents.getHeight() - this.kLeft.getHeight()) / 2.0f)
                            - this.kLeft.getTop();
                    if (this.kLeft.getTranslationY() != centeredTranslationY) {
                        this.kLeft.setTranslationY(centeredTranslationY);
                    }
                }
                if (this.kLeft != null && this.kContents.getHeight() > 0) {
                    int[] contentsLocation = new int[2];
                    this.kContents.getLocationOnScreen(contentsLocation);
                    View keyguardWindow = topmostView(this.kRoot.get());
                    View statusBarWindow = topmostView(this.phone.get());
                    float targetLeft = contentsLocation[0] + this.kContents.getPaddingLeft();
                    float leftAreaRight = contentsLocation[0] + (this.kContents.getWidth() / 2.0f);
                    float iconCenterY = contentsLocation[1] + (this.kContents.getHeight() / 2.0f);
                    View iconOnlyContainer = findKeyguardIconOnlyContainer(keyguardWindow);
                    if (iconOnlyContainer == null) {
                        iconOnlyContainer = findKeyguardIconOnlyContainer(statusBarWindow);
                    }
                    if (iconOnlyContainer != null) {
                        bindKeyguardIconOnlyContainer(iconOnlyContainer);
                        alignKeyguardIconOnlyContainer(iconOnlyContainer, targetLeft, iconCenterY);
                    } else {
                        alignKeyguardNotificationIcons(keyguardWindow, statusBarWindow,
                                targetLeft, leftAreaRight);
                        centerKeyguardNotificationIcons(this.kLeft, iconCenterY);
                    }
                }
                if (!wasApplied) {
                    refreshTint();
                }
                this.kApplying = false;
                return;
            }
            kRestore();
            this.kApplying = false;
        } catch (Throwable th) {
            try {
                kFail(th);
            } finally {
                this.kApplying = false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void kRestore() {
        if (this.kApplied) {
            this.kApplied = false;
            if (this.kRootS != null) {
                this.kRootS.restore();
            }
            if (this.kContentsS != null) {
                this.kContentsS.restore();
            }
            if (this.kLeftS != null) {
                this.kLeftS.restore();
            }
            for (Map.Entry<View, Float> entry : this.keyguardIconOriginalTranslationX.entrySet()) {
                entry.getKey().setTranslationX(entry.getValue().floatValue());
            }
            this.keyguardIconOriginalTranslationX.clear();
            for (Map.Entry<View, Float> entry : this.keyguardIconOriginalTranslationY.entrySet()) {
                entry.getKey().setTranslationY(entry.getValue().floatValue());
            }
            this.keyguardIconOriginalTranslationY.clear();
            this.keyguardIconOnlyContainer = null;
            if (this.kEndS != null) {
                this.kEndS.restore();
            }
            if (this.kCarrierS != null) {
                this.kCarrierS.restore();
            }
            if (this.kContents != null) {
                this.kContents.setTag(2113994754, null);
            }
        }
    }

    private View topmostView(View view) {
        View topmost = view;
        ViewParent parent = topmost == null ? null : topmost.getParent();
        while (parent instanceof View) {
            topmost = (View) parent;
            parent = topmost.getParent();
        }
        return topmost;
    }

    private View findKeyguardIconOnlyContainer(View view) {
        if (view == null) {
            return null;
        }
        if (view.getId() != View.NO_ID) {
            try {
                if ("keyguard_icononly_container_view".equals(
                        view.getResources().getResourceEntryName(view.getId()))
                        && view.isShown() && view.getWidth() > 0 && view.getHeight() > 0) {
                    return view;
                }
            } catch (Resources.NotFoundException ignored) {
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findKeyguardIconOnlyContainer(group.getChildAt(i));
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    private void bindKeyguardIconOnlyContainer(View view) {
        if (this.keyguardIconOnlyContainer == view) {
            return;
        }
        this.keyguardIconOnlyContainer = view;
        view.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View changedView, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (changedView == DockModule.this.keyguardIconOnlyContainer
                        && !DockModule.this.kApplying) {
                    DockModule.this.kSchedule();
                }
            }
        });
    }

    private void alignKeyguardIconOnlyContainer(View view, float targetLeft, float centerY) {
        if (!this.keyguardIconOriginalTranslationX.containsKey(view)) {
            this.keyguardIconOriginalTranslationX.put(view, Float.valueOf(view.getTranslationX()));
        }
        if (!this.keyguardIconOriginalTranslationY.containsKey(view)) {
            this.keyguardIconOriginalTranslationY.put(view, Float.valueOf(view.getTranslationY()));
        }
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        float baseLeft = location[0] - view.getTranslationX();
        float baseCenterY = location[1] + (view.getHeight() / 2.0f) - view.getTranslationY();
        float targetTranslationX = this.keyguardIconOriginalTranslationX.get(view).floatValue()
                + targetLeft - baseLeft;
        float targetTranslationY = this.keyguardIconOriginalTranslationY.get(view).floatValue()
                + centerY - baseCenterY;
        if (view.getTranslationX() != targetTranslationX) {
            view.setTranslationX(targetTranslationX);
        }
        if (view.getTranslationY() != targetTranslationY) {
            view.setTranslationY(targetTranslationY);
        }
    }

    private void alignKeyguardNotificationIcons(View firstRoot, View secondRoot, float targetLeft,
            float leftAreaRight) {
        float currentLeft = Math.min(findKeyguardNotificationIconLeft(firstRoot, leftAreaRight),
                findKeyguardNotificationIconLeft(secondRoot, leftAreaRight));
        if (Float.isInfinite(currentLeft)) {
            return;
        }
        float deltaX = targetLeft - currentLeft;
        translateKeyguardNotificationIcons(firstRoot, deltaX, leftAreaRight);
        if (secondRoot != firstRoot) {
            translateKeyguardNotificationIcons(secondRoot, deltaX, leftAreaRight);
        }
    }

    private float findKeyguardNotificationIconLeft(View view, float leftAreaRight) {
        if (view == null) {
            return Float.POSITIVE_INFINITY;
        }
        float left = Float.POSITIVE_INFINITY;
        if ("com.android.systemui.statusbar.StatusBarIconView".equals(view.getClass().getName())
                && view.isShown() && view.getWidth() > 0) {
            int[] location = new int[2];
            view.getLocationOnScreen(location);
            left = location[0] - view.getTranslationX();
            if (left >= leftAreaRight) {
                left = Float.POSITIVE_INFINITY;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                left = Math.min(left, findKeyguardNotificationIconLeft(group.getChildAt(i), leftAreaRight));
            }
        }
        return left;
    }

    private void translateKeyguardNotificationIcons(View view, float deltaX, float leftAreaRight) {
        if (view == null) {
            return;
        }
        if ("com.android.systemui.statusbar.StatusBarIconView".equals(view.getClass().getName())
                && view.isShown() && view.getWidth() > 0) {
            int[] location = new int[2];
            view.getLocationOnScreen(location);
            float left = location[0] - view.getTranslationX();
            if (left < leftAreaRight) {
                if (!this.keyguardIconOriginalTranslationX.containsKey(view)) {
                    this.keyguardIconOriginalTranslationX.put(view, Float.valueOf(view.getTranslationX()));
                }
                Float originalTranslationX = this.keyguardIconOriginalTranslationX.get(view);
                if (originalTranslationX != null) {
                    float targetTranslationX = originalTranslationX.floatValue() + deltaX;
                    if (view.getTranslationX() != targetTranslationX) {
                        view.setTranslationX(targetTranslationX);
                    }
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                translateKeyguardNotificationIcons(group.getChildAt(i), deltaX, leftAreaRight);
            }
        }
    }

    private void centerKeyguardNotificationIcons(View view, float centerY) {
        if ("com.android.systemui.statusbar.StatusBarIconView".equals(view.getClass().getName())
                && view.getHeight() > 0) {
            if (!this.keyguardIconOriginalTranslationY.containsKey(view)) {
                this.keyguardIconOriginalTranslationY.put(view, Float.valueOf(view.getTranslationY()));
            }
            int[] location = new int[2];
            view.getLocationOnScreen(location);
            float baseCenterY = location[1] + (view.getHeight() / 2.0f) - view.getTranslationY();
            float targetTranslationY = centerY - baseCenterY;
            if (view.getTranslationY() != targetTranslationY) {
                view.setTranslationY(targetTranslationY);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                centerKeyguardNotificationIcons(group.getChildAt(i), centerY);
            }
        }
    }

    private Rect cameraRect(View view) {
        Rect boundingRectTop;
        WindowInsets rootWindowInsets = view.getRootWindowInsets();
        DisplayCutout displayCutout = rootWindowInsets == null ? null : rootWindowInsets.getDisplayCutout();
        if (displayCutout == null || (boundingRectTop = displayCutout.getBoundingRectTop()) == null || boundingRectTop.isEmpty()) {
            return null;
        }
        return boundingRectTop;
    }

    private static class InPlace {
        final Drawable bg;
        final int h;
        final int mb;
        final int ml;
        final int mr;
        final int mt;
        final int pb;
        final int pl;
        final int pr;
        final int pt;
        final float translationX;
        final float translationY;
        final View v;
        final int visibility;
        final int w;

        InPlace(View view) {
            this.v = view;
            this.visibility = view.getVisibility();
            this.translationX = view.getTranslationX();
            this.translationY = view.getTranslationY();
            ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            this.w = layoutParams.width;
            this.h = layoutParams.height;
            if (layoutParams instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
                this.ml = marginLayoutParams.leftMargin;
                this.mt = marginLayoutParams.topMargin;
                this.mr = marginLayoutParams.rightMargin;
                this.mb = marginLayoutParams.bottomMargin;
            } else {
                this.mb = 0;
                this.mr = 0;
                this.mt = 0;
                this.ml = 0;
            }
            this.pl = view.getPaddingLeft();
            this.pt = view.getPaddingTop();
            this.pr = view.getPaddingRight();
            this.pb = view.getPaddingBottom();
            this.bg = view.getBackground();
        }

        /* JADX WARN: Code duplicated, block: B:20:0x004a  */
        void restore() {
            boolean z;
            ViewGroup.LayoutParams layoutParams = this.v.getLayoutParams();
            boolean z2 = true;
            if (layoutParams.width != this.w) {
                layoutParams.width = this.w;
                z = true;
            } else {
                z = false;
            }
            if (layoutParams.height != this.h) {
                layoutParams.height = this.h;
                z = true;
            }
            if (layoutParams instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
                if (marginLayoutParams.leftMargin == this.ml && marginLayoutParams.topMargin == this.mt && marginLayoutParams.rightMargin == this.mr && marginLayoutParams.bottomMargin == this.mb) {
                    z2 = z;
                } else {
                    marginLayoutParams.setMargins(this.ml, this.mt, this.mr, this.mb);
                }
            } else {
                z2 = z;
            }
            if (z2) {
                this.v.setLayoutParams(layoutParams);
            }
            if (this.v.getPaddingLeft() != this.pl || this.v.getPaddingTop() != this.pt || this.v.getPaddingRight() != this.pr || this.v.getPaddingBottom() != this.pb) {
                this.v.setPadding(this.pl, this.pt, this.pr, this.pb);
            }
            if (this.v.getBackground() != this.bg) {
                this.v.setBackground(this.bg);
            }
            if (this.v.getVisibility() != this.visibility) {
                this.v.setVisibility(this.visibility);
            }
            if (this.v.getTranslationX() != this.translationX) {
                this.v.setTranslationX(this.translationX);
            }
            if (this.v.getTranslationY() != this.translationY) {
                this.v.setTranslationY(this.translationY);
            }
        }
    }

    private static class Snapshot {
        final int b;
        final Drawable bg;
        final int l;
        final ViewGroup.LayoutParams lp;
        final int r;
        final int t;
        final View view;
        final int visibility;

        Snapshot(View view) {
            this.view = view;
            this.lp = copy(view.getLayoutParams());
            this.l = view.getPaddingLeft();
            this.t = view.getPaddingTop();
            this.r = view.getPaddingRight();
            this.b = view.getPaddingBottom();
            this.visibility = view.getVisibility();
            this.bg = view.getBackground();
        }

        void restore() {
            ViewGroup.LayoutParams layoutParams = this.view.getLayoutParams();
            boolean z = (layoutParams.width == this.lp.width && layoutParams.height == this.lp.height) ? false : true;
            if ((layoutParams instanceof ViewGroup.MarginLayoutParams) && (this.lp instanceof ViewGroup.MarginLayoutParams)) {
                ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
                ViewGroup.MarginLayoutParams marginLayoutParams2 = (ViewGroup.MarginLayoutParams) this.lp;
                z |= (marginLayoutParams.leftMargin == marginLayoutParams2.leftMargin && marginLayoutParams.topMargin == marginLayoutParams2.topMargin && marginLayoutParams.rightMargin == marginLayoutParams2.rightMargin && marginLayoutParams.bottomMargin == marginLayoutParams2.bottomMargin) ? false : true;
            }
            if ((layoutParams instanceof FrameLayout.LayoutParams) && (this.lp instanceof FrameLayout.LayoutParams)) {
                z |= ((FrameLayout.LayoutParams) layoutParams).gravity != ((FrameLayout.LayoutParams) this.lp).gravity;
            }
            if (z) {
                this.view.setLayoutParams(copy(this.lp));
            }
            if (this.view.getPaddingLeft() != this.l || this.view.getPaddingTop() != this.t || this.view.getPaddingRight() != this.r || this.view.getPaddingBottom() != this.b) {
                this.view.setPadding(this.l, this.t, this.r, this.b);
            }
            if (this.view.getBackground() != this.bg) {
                this.view.setBackground(this.bg);
            }
        }

        static ViewGroup.LayoutParams copy(ViewGroup.LayoutParams layoutParams) {
            if (layoutParams instanceof FrameLayout.LayoutParams) {
                return new FrameLayout.LayoutParams((FrameLayout.LayoutParams) layoutParams);
            }
            if (layoutParams instanceof RelativeLayout.LayoutParams) {
                return new RelativeLayout.LayoutParams((RelativeLayout.LayoutParams) layoutParams);
            }
            if (layoutParams instanceof LinearLayout.LayoutParams) {
                return new LinearLayout.LayoutParams((LinearLayout.LayoutParams) layoutParams);
            }
            return layoutParams instanceof ViewGroup.MarginLayoutParams ? new ViewGroup.MarginLayoutParams((ViewGroup.MarginLayoutParams) layoutParams) : new ViewGroup.LayoutParams(layoutParams);
        }
    }
}
