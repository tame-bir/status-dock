package et.tame.statusdock;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final int ACCENT = -7616001;
    private static final int BG = -15920096;
    private static final int CARD = -15129806;
    private static final int MUTED = -5917239;
    private static final int TEXT = -1116932;
    private long appliedAt;
    private int bIcon;
    private boolean bOn;
    private int bSide;
    private LinearLayout controls;
    private DockConfig draft;
    private boolean editRight;
    private Switch enabled;
    private EditText hex;
    private Switch lockSwitch;
    private int page;
    private Preview preview;
    private ScrollView scroll;
    private TextView status;
    private TextView[] tabViews;
    private LinearLayout target;
    private ColorField colorField;
    private final Runnable timeout = new Runnable() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda32
        @Override // java.lang.Runnable
        public final void run() {
            MainActivity.this.m26lambda$new$0$ettamestatusdockMainActivity();
        }
    };
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ContentObserver observer = new ContentObserver(this.main) { // from class: et.tame.statusdock.MainActivity.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            MainActivity.this.showStatus();
        }
    };
    private final ArrayList<View> swatchViews = new ArrayList<>();
    private final ArrayList<Integer> swatchColors = new ArrayList<>();
    private final float[] hsv = new float[3];
    private int bSecs = 6;

    interface Pick {
        void on(int i);
    }

    interface Value {
        void set(int i);
    }

    /* JADX INFO: renamed from: lambda$new$0$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m26lambda$new$0$ettamestatusdockMainActivity() {
        if (this.appliedAt <= 0 || ConfigProvider.prefs(this).getLong("statusAt", 0L) >= this.appliedAt) {
            return;
        }
        this.status.setText("No reply from SystemUI. In Vector/LSPosed enable Tame Status Dock with System UI ticked in its scope, then reboot.");
    }

    int dp(int i) {
        return Math.round(getResources().getDisplayMetrics().density * i);
    }

    TextView text(String str, int i, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        return textView;
    }

    GradientDrawable shape(int i, int i2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(i2));
        return gradientDrawable;
    }

    LinearLayout vertical() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        return linearLayout;
    }

    void space(LinearLayout linearLayout, int i) {
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(1, dp(i)));
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.draft = ConfigProvider.load(this);
        this.bOn = this.draft.bubble;
        this.bIcon = this.draft.bubbleIcon;
        this.bSide = this.draft.bubbleSide;
        this.bSecs = this.draft.bubbleSecs;
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        LinearLayout linearLayoutVertical = vertical();
        linearLayoutVertical.setBackgroundColor(BG);
        linearLayoutVertical.setPadding(dp(20), dp(16), dp(20), dp(12));
        setContentView(linearLayoutVertical);
        linearLayoutVertical.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnApplyWindowInsetsListener
            public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                return MainActivity.this.m27lambda$onCreate$1$ettamestatusdockMainActivity(view, windowInsets);
            }
        });
        linearLayoutVertical.requestApplyInsets();
        TextView textViewText = text("TAME  /  M14", 11, ACCENT);
        textViewText.setLetterSpacing(0.18f);
        linearLayoutVertical.addView(textViewText);
        space(linearLayoutVertical, 5);
        linearLayoutVertical.addView(text("Status Dock", 30, TEXT));
        int i = 4;
        space(linearLayoutVertical, 4);
        int i2 = 14;
        int i3 = MUTED;
        linearLayoutVertical.addView(text("A little space. Your own colours.", 14, MUTED));
        space(linearLayoutVertical, 16);
        this.preview = new Preview();
        linearLayoutVertical.addView(this.preview, new LinearLayout.LayoutParams(-1, dp(170)));
        space(linearLayoutVertical, 10);
        this.status = text("", 12, MUTED);
        linearLayoutVertical.addView(this.status);
        space(linearLayoutVertical, 10);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setBackground(shape(CARD, 20));
        linearLayout.setPadding(dp(4), dp(4), dp(4), dp(4));
        String[] strArr = {"Layout", "Style", "Modes", "Smart"};
        this.tabViews = new TextView[4];
        int i4 = 0;
        while (i4 < i) {
            TextView textViewText2 = text(strArr[i4], i2, i3);
            textViewText2.setGravity(17);
            textViewText2.setPadding(0, dp(11), 0, dp(11));
            textViewText2.setTypeface(Typeface.create("sans-serif-medium", 0));
            this.tabViews[i4] = textViewText2;
            linearLayout.addView(textViewText2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            final int tabIndex = i4;
            textViewText2.setOnClickListener(new View.OnClickListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m28lambda$onCreate$2$ettamestatusdockMainActivity(tabIndex, view);
                }
            });
            i4++;
            i = 4;
            i2 = 14;
            i3 = MUTED;
        }
        linearLayoutVertical.addView(linearLayout);
        space(linearLayoutVertical, 12);
        updateTabs();
        this.scroll = new ScrollView(this);
        this.scroll.setFillViewport(false);
        linearLayoutVertical.addView(this.scroll, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.controls = vertical();
        this.scroll.addView(this.controls);
        buildControls();
        space(linearLayoutVertical, 10);
        LinearLayout linearLayout2 = new LinearLayout(this);
        Button button = new Button(this);
        button.setText("Reset");
        button.setTextColor(TEXT);
        button.setBackground(shape(CARD, 16));
        Button button2 = new Button(this);
        button2.setText("Apply to status bar");
        button2.setTextColor(BG);
        button2.setBackground(shape(ACCENT, 16));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(90), dp(50));
        layoutParams.rightMargin = dp(10);
        linearLayout2.addView(button, layoutParams);
        linearLayout2.addView(button2, new LinearLayout.LayoutParams(0, dp(50), 1.0f));
        linearLayoutVertical.addView(linearLayout2);
        button.setOnClickListener(new View.OnClickListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m29lambda$onCreate$3$ettamestatusdockMainActivity(view);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m30lambda$onCreate$4$ettamestatusdockMainActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ WindowInsets m27lambda$onCreate$1$ettamestatusdockMainActivity(View view, WindowInsets windowInsets) {
        Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        view.setPadding(dp(20) + insets.left, dp(12) + insets.top, dp(20) + insets.right, dp(12) + insets.bottom);
        return windowInsets;
    }

    /* JADX INFO: renamed from: lambda$onCreate$2$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m28lambda$onCreate$2$ettamestatusdockMainActivity(int i, View view) {
        selectTab(i);
    }

    /* JADX INFO: renamed from: lambda$onCreate$3$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m29lambda$onCreate$3$ettamestatusdockMainActivity(View view) {
        this.draft = DockConfig.defaults();
        this.editRight = false;
        this.bOn = false;
        this.bIcon = 0;
        this.bSide = 0;
        this.bSecs = 6;
        buildControls();
        this.preview.invalidate();
    }

    /* JADX INFO: renamed from: lambda$onCreate$4$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m30lambda$onCreate$4$ettamestatusdockMainActivity(View view) {
        if (this.page == 1 && this.hex != null) {
            String strTrim = this.hex.getText().toString().replace("#", "").trim();
            if (!strTrim.matches("[0-9a-fA-F]{6}")) {
                this.hex.setError("Use six hex digits, such as 235789");
                this.hex.requestFocus();
                Toast.makeText(this, "Invalid hex colour", 0).show();
                return;
            }
            setColor(Integer.parseInt(strTrim, 16));
        }
        this.appliedAt = System.currentTimeMillis();
        ConfigProvider.save(this, this.draft);
        this.status.setText("Settings saved. Waiting for SystemUI…");
        Toast.makeText(this, "Applied" + (this.draft.enabled ? "" : " (dock is switched off)"), 0).show();
        this.main.removeCallbacks(this.timeout);
        this.main.postDelayed(this.timeout, 4000L);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        getContentResolver().registerContentObserver(ConfigProvider.STATUS_URI, false, this.observer);
        showStatus();
    }

    @Override // android.app.Activity
    protected void onPause() {
        getContentResolver().unregisterContentObserver(this.observer);
        super.onPause();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showStatus() {
        if (this.appliedAt <= 0 || ConfigProvider.prefs(this).getLong("statusAt", 0L) >= this.appliedAt) {
            this.main.removeCallbacks(this.timeout);
            String string = ConfigProvider.prefs(this).getString("status", "Enable this module for SystemUI in Vector / LSPosed, then reboot.");
            long j = ConfigProvider.prefs(this).getLong("statusAt", 0L);
            this.status.setText(string + (j > 0 ? " · " + ((Object) DateFormat.format("HH:mm", j)) : ""));
        }
    }

    private void mix() {
        this.hex.setText(String.format(Locale.US, "%06X", Integer.valueOf(Color.HSVToColor(this.hsv) & 16777215)));
        if (this.colorField != null) {
            this.colorField.invalidate();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshSwatches() {
        for (int i = 0; i < this.swatchViews.size(); i++) {
            boolean z = this.swatchColors.get(i).intValue() == curColor();
            GradientDrawable gradientDrawableShape = shape(this.swatchColors.get(i).intValue() | (-16777216), 12);
            gradientDrawableShape.setStroke(dp(z ? 3 : 1), z ? -1 : -10785920);
            this.swatchViews.get(i).setBackground(gradientDrawableShape);
        }
    }

    private boolean editingRight() {
        return this.editRight && this.draft.split;
    }

    private int curColor() {
        return editingRight() ? this.draft.rColor : this.draft.color;
    }

    private int curOpacity() {
        return editingRight() ? this.draft.rOpacity : this.draft.opacity;
    }

    private int curRadius(int i) {
        return editingRight() ? new int[]{this.draft.rtl, this.draft.rtr, this.draft.rbr, this.draft.rbl}[i] : new int[]{this.draft.tl, this.draft.tr, this.draft.br, this.draft.bl}[i];
    }

    private void edit(Consumer<DockConfig.Builder> consumer) {
        DockConfig.Builder builder = this.draft.toBuilder();
        builder.bubble = this.bOn;
        builder.bubbleIcon = this.bIcon;
        builder.bubbleSide = this.bSide;
        builder.bubbleSecs = this.bSecs;
        consumer.accept(builder);
        this.draft = builder.build();
        if (this.preview != null) {
            this.preview.invalidate();
        }
    }

    private void change(final int i, final int i2, final int i3, int i4, int i5) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda29
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MainActivity.lambda$change$5(i, i2, i3, (DockConfig.Builder) obj);
            }
        });
    }

    static /* synthetic */ void lambda$change$5(int i, int i2, int i3, DockConfig.Builder builder) {
        builder.gap = i;
        builder.width = i2;
        builder.height = i3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setColor(final int i) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda27
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MainActivity.this.m61lambda$setColor$6$ettamestatusdockMainActivity(i, (DockConfig.Builder) obj);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setColor$6$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m61lambda$setColor$6$ettamestatusdockMainActivity(int i, DockConfig.Builder builder) {
        if (editingRight()) {
            builder.rColor = i;
        } else {
            builder.color = i;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: setOpacity, reason: merged with bridge method [inline-methods] */
    public void m59lambda$pageStyle$28$ettamestatusdockMainActivity(final int i) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda24
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MainActivity.this.m62lambda$setOpacity$7$ettamestatusdockMainActivity(i, (DockConfig.Builder) obj);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setOpacity$7$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m62lambda$setOpacity$7$ettamestatusdockMainActivity(int i, DockConfig.Builder builder) {
        if (editingRight()) {
            builder.rOpacity = i;
        } else {
            builder.opacity = i;
        }
    }

    private void setRadius(final int i, final int i2) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda6
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                MainActivity.this.m63lambda$setRadius$8$ettamestatusdockMainActivity(i, i2, (DockConfig.Builder) obj);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setRadius$8$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m63lambda$setRadius$8$ettamestatusdockMainActivity(int i, int i2, DockConfig.Builder builder) {
        if (editingRight()) {
            if (i == 0) {
                builder.rtl = i2;
                return;
            }
            if (i == 1) {
                builder.rtr = i2;
                return;
            } else if (i == 2) {
                builder.rbr = i2;
                return;
            } else {
                builder.rbl = i2;
                return;
            }
        }
        if (i == 0) {
            builder.tl = i2;
            return;
        }
        if (i == 1) {
            builder.tr = i2;
        } else if (i == 2) {
            builder.br = i2;
        } else {
            builder.bl = i2;
        }
    }

    private void rebuildKeepingScroll() {
        final int scrollY = this.scroll == null ? 0 : this.scroll.getScrollY();
        buildControls();
        if (this.scroll != null) {
            this.scroll.post(new Runnable() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda28
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.m60lambda$rebuildKeepingScroll$9$ettamestatusdockMainActivity(scrollY);
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$rebuildKeepingScroll$9$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m60lambda$rebuildKeepingScroll$9$ettamestatusdockMainActivity(int i) {
        this.scroll.scrollTo(0, i);
    }

    private LinearLayout section(String str, String str2) {
        LinearLayout linearLayoutVertical = vertical();
        linearLayoutVertical.setPadding(dp(18), dp(16), dp(18), dp(10));
        linearLayoutVertical.setBackground(shape(CARD, 22));
        TextView textViewText = text(str.toUpperCase(Locale.US), 11, ACCENT);
        textViewText.setLetterSpacing(0.14f);
        textViewText.setTypeface(Typeface.create("sans-serif-medium", 0));
        linearLayoutVertical.addView(textViewText);
        if (str2 != null) {
            space(linearLayoutVertical, 4);
            linearLayoutVertical.addView(text(str2, 12, MUTED));
        }
        space(linearLayoutVertical, 8);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(14);
        this.controls.addView(linearLayoutVertical, layoutParams);
        this.target = linearLayoutVertical;
        return linearLayoutVertical;
    }

    private Switch toggle(String str, boolean z) {
        Switch r0 = new Switch(this);
        r0.setText(str);
        r0.setTextColor(TEXT);
        r0.setTextSize(16.0f);
        r0.setChecked(z);
        r0.setPadding(0, dp(8), 0, dp(8));
        this.target.addView(r0);
        return r0;
    }

    private void note(String str) {
        TextView textViewText = text(str, 12, MUTED);
        textViewText.setPadding(0, dp(2), 0, dp(8));
        this.target.addView(textViewText);
    }

    private void updateTabs() {
        int i = 0;
        while (i < this.tabViews.length) {
            boolean z = i == this.page;
            this.tabViews[i].setTextColor(z ? BG : MUTED);
            this.tabViews[i].setBackground(z ? shape(ACCENT, 16) : null);
            i++;
        }
    }

    private void selectTab(int i) {
        if (i == this.page) {
            return;
        }
        this.page = i;
        updateTabs();
        this.tabViews[i].performHapticFeedback(4);
        this.controls.setAlpha(0.0f);
        this.controls.setTranslationY(dp(12));
        buildControls();
        this.scroll.scrollTo(0, 0);
        this.controls.animate().alpha(1.0f).translationY(0.0f).setDuration(200L).start();
    }

    private void buildControls() {
        this.controls.removeAllViews();
        if (this.page == 0) {
            pageLayout();
        } else if (this.page == 1) {
            pageStyle();
        } else if (this.page == 2) {
            pageModes();
        } else {
            pageSmart();
        }
        TextView textViewText = text("Portrait status bar only. The preview uses sample icons; your real indicators stay managed by Samsung.", 12, MUTED);
        textViewText.setPadding(dp(4), 0, dp(4), dp(16));
        this.controls.addView(textViewText);
    }

    private void pageLayout() {
        section("Dock", null);
        this.enabled = toggle("Enable floating dock", this.draft.enabled);
        this.enabled.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda33
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.m31lambda$pageLayout$11$ettamestatusdockMainActivity(compoundButton, z);
            }
        });
        this.lockSwitch = toggle("Show dock on lock screen (beta)", this.draft.lock);
        this.lockSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda34
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.m32lambda$pageLayout$13$ettamestatusdockMainActivity(compoundButton, z);
            }
        });
        toggle("Hide carrier names on lock screen", this.draft.hideCarrier)
                .setOnCheckedChangeListener((button, checked) -> edit(
                        builder -> builder.hideCarrier = checked));
        note("Hides carrier labels such as network operator names on the lock screen.");
        section("Position and size", "Apps keep their full size and run behind the dock.");
        slider("Top gap", 0, 80, this.draft.gap, " dp", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda35
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i) {
                MainActivity.this.m33lambda$pageLayout$14$ettamestatusdockMainActivity(i);
            }
        });
        note("Measured from the top of the screen. At 0 the dock sits at the camera and icons route around it.");
        slider("Dock width", 72, 98, this.draft.width, "%", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda36
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i) {
                MainActivity.this.m34lambda$pageLayout$15$ettamestatusdockMainActivity(i);
            }
        });
        slider("Dock height", 28, 64, this.draft.height, " dp", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda37
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i) {
                MainActivity.this.m35lambda$pageLayout$16$ettamestatusdockMainActivity(i);
            }
        });
        slider("Inner padding", 0, 32, this.draft.padding, " dp", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda38
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i) {
                MainActivity.this.m36lambda$pageLayout$18$ettamestatusdockMainActivity(i);
            }
        });
        note("Space between the dock edge and its icons.");
    }

    /* JADX INFO: renamed from: lambda$pageLayout$11$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m31lambda$pageLayout$11$ettamestatusdockMainActivity(CompoundButton compoundButton, final boolean z) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda21
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).enabled = z;
            }
        });
    }

    /* JADX INFO: renamed from: lambda$pageLayout$13$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m32lambda$pageLayout$13$ettamestatusdockMainActivity(CompoundButton compoundButton, final boolean z) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda5
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).lock = z;
            }
        });
    }

    /* JADX INFO: renamed from: lambda$pageLayout$14$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m33lambda$pageLayout$14$ettamestatusdockMainActivity(int i) {
        change(i, this.draft.width, this.draft.height, 0, 0);
    }

    /* JADX INFO: renamed from: lambda$pageLayout$15$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m34lambda$pageLayout$15$ettamestatusdockMainActivity(int i) {
        change(this.draft.gap, i, this.draft.height, 0, 0);
    }

    /* JADX INFO: renamed from: lambda$pageLayout$16$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m35lambda$pageLayout$16$ettamestatusdockMainActivity(int i) {
        change(this.draft.gap, this.draft.width, i, 0, 0);
    }

    /* JADX INFO: renamed from: lambda$pageLayout$18$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m36lambda$pageLayout$18$ettamestatusdockMainActivity(final int i) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda31
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).padding = i;
            }
        });
    }

    private void pageStyle() {
        LinearLayout linearLayout = null;
        if (this.draft.split) {
            section("Editing", null);
            this.target.addView(choice("Which pill do you want to style?", new String[]{"Left pill", "Right pill"}, this.editRight ? 1 : 0, new Pick() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda40
                @Override // et.tame.statusdock.MainActivity.Pick
                public final void on(int i) {
                    MainActivity.this.m50lambda$pageStyle$19$ettamestatusdockMainActivity(i);
                }
            }));
            note("Colour, opacity and corners below apply to the pill you pick here.");
        }
        String str = "Editing the right pill";
        section("Corner radius", this.draft.split ? editingRight() ? "Editing the right pill" : "Editing the left pill" : "Each corner is limited to half the dock height.");
        slider("Top-left", 0, 32, curRadius(0), " dp", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda41
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i) {
                MainActivity.this.m51lambda$pageStyle$20$ettamestatusdockMainActivity(i);
            }
        });
        slider("Top-right", 0, 32, curRadius(1), " dp", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda42
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i) {
                MainActivity.this.m52lambda$pageStyle$21$ettamestatusdockMainActivity(i);
            }
        });
        slider("Bottom-right", 0, 32, curRadius(2), " dp", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda43
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i) {
                MainActivity.this.m53lambda$pageStyle$22$ettamestatusdockMainActivity(i);
            }
        });
        slider("Bottom-left", 0, 32, curRadius(3), " dp", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda44
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i) {
                MainActivity.this.m54lambda$pageStyle$23$ettamestatusdockMainActivity(i);
            }
        });
        if (!this.draft.split) {
            str = null;
        } else if (!editingRight()) {
            str = "Editing the left pill";
        }
        section("Colour", str);
        this.swatchViews.clear();
        this.swatchColors.clear();
        int[] iArr = {2316169, 1402304, 166097, 33679, 31083, 3046706, 5606191, 10394916, 16361509, 15690752, 14172949, 12986408, 11342935, 6953882, 4532128, 2635155, 3622735, 2107187, 0, 4342338, 7697781, 12434877, 14737632, 16777215};
        for (int i = 0; i < 24; i++) {
            int i2 = i % 6;
            if (i2 == 0) {
                linearLayout = new LinearLayout(this);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(44));
                layoutParams.setMargins(0, 0, 0, dp(8));
                this.target.addView(linearLayout, layoutParams);
            }
            final int i3 = iArr[i];
            View view = new View(this);
            view.setContentDescription(String.format("Colour #%06X", Integer.valueOf(i3)));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 1.0f);
            layoutParams2.setMargins(i2 == 0 ? 0 : dp(4), 0, i2 == 5 ? 0 : dp(4), 0);
            linearLayout.addView(view, layoutParams2);
            this.swatchViews.add(view);
            this.swatchColors.add(Integer.valueOf(i3));
            view.setOnClickListener(new View.OnClickListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda45
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    MainActivity.this.m55lambda$pageStyle$24$ettamestatusdockMainActivity(i3, view2);
                }
            });
        }
        space(this.target, 6);
        this.target.addView(text("Mix your own", 14, TEXT));
        space(this.target, 4);
        Color.colorToHSV((-16777216) | curColor(), this.hsv);
        slider("Hue", 0, 360, Math.round(this.hsv[0]), " °", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda46
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i4) {
                MainActivity.this.m56lambda$pageStyle$25$ettamestatusdockMainActivity(i4);
            }
        });
        this.target.addView(text("Saturation and brightness", 13, MUTED));
        this.colorField = new ColorField();
        LinearLayout.LayoutParams colorFieldParams = new LinearLayout.LayoutParams(-1, dp(190));
        colorFieldParams.topMargin = dp(8);
        colorFieldParams.bottomMargin = dp(12);
        this.target.addView(this.colorField, colorFieldParams);
        this.hex = new EditText(this);
        this.hex.setTextColor(TEXT);
        this.hex.setSingleLine(true);
        this.hex.setHintTextColor(MUTED);
        this.hex.setHint("Or type a hex code, e.g. 235789");
        this.hex.setText(String.format(Locale.US, "%06X", Integer.valueOf(curColor())));
        this.hex.setInputType(4097);
        this.target.addView(this.hex);
        this.hex.addTextChangedListener(new TextWatcher() { // from class: et.tame.statusdock.MainActivity.2
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i4, int i5, int i6) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i4, int i5, int i6) {
                String strTrim = charSequence.toString().replace("#", "").trim();
                if (strTrim.matches("[0-9a-fA-F]{6}")) {
                    int color = Integer.parseInt(strTrim, 16);
                    MainActivity.this.setColor(color);
                    Color.colorToHSV(Color.rgb((color >> 16) & 255, (color >> 8) & 255, color & 255),
                            MainActivity.this.hsv);
                    if (MainActivity.this.colorField != null) {
                        MainActivity.this.colorField.invalidate();
                    }
                    MainActivity.this.refreshSwatches();
                }
            }
        });
        space(this.target, 6);
        slider("Opacity", 15, 100, curOpacity(), "%", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda49
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i4) {
                MainActivity.this.m59lambda$pageStyle$28$ettamestatusdockMainActivity(i4);
            }
        });
        refreshSwatches();
    }

    /* JADX INFO: renamed from: lambda$pageStyle$19$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m50lambda$pageStyle$19$ettamestatusdockMainActivity(int i) {
        this.editRight = i == 1;
        rebuildKeepingScroll();
    }

    /* JADX INFO: renamed from: lambda$pageStyle$20$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m51lambda$pageStyle$20$ettamestatusdockMainActivity(int i) {
        setRadius(0, i);
    }

    /* JADX INFO: renamed from: lambda$pageStyle$21$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m52lambda$pageStyle$21$ettamestatusdockMainActivity(int i) {
        setRadius(1, i);
    }

    /* JADX INFO: renamed from: lambda$pageStyle$22$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m53lambda$pageStyle$22$ettamestatusdockMainActivity(int i) {
        setRadius(2, i);
    }

    /* JADX INFO: renamed from: lambda$pageStyle$23$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m54lambda$pageStyle$23$ettamestatusdockMainActivity(int i) {
        setRadius(3, i);
    }

    /* JADX INFO: renamed from: lambda$pageStyle$24$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m55lambda$pageStyle$24$ettamestatusdockMainActivity(int i, View view) {
        this.hex.setText(String.format(Locale.US, "%06X", Integer.valueOf(i)));
    }

    /* JADX INFO: renamed from: lambda$pageStyle$25$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m56lambda$pageStyle$25$ettamestatusdockMainActivity(int i) {
        this.hsv[0] = i;
        mix();
    }

    /* JADX INFO: renamed from: lambda$pageStyle$26$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m57lambda$pageStyle$26$ettamestatusdockMainActivity(int i) {
        this.hsv[1] = i / 100.0f;
        mix();
    }

    /* JADX INFO: renamed from: lambda$pageStyle$27$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m58lambda$pageStyle$27$ettamestatusdockMainActivity(int i) {
        this.hsv[2] = i / 100.0f;
        mix();
    }

    private void pageModes() {
        MainActivity mainActivity;
        section("Split at the camera", "Two pills, one either side of the camera.");
        toggle("Split into left and right", this.draft.split).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda8
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.m37lambda$pageModes$30$ettamestatusdockMainActivity(compoundButton, z);
            }
        });
        if (!this.draft.split) {
            mainActivity = this;
        } else {
            mainActivity = this;
            mainActivity.slider("Space around camera", 0, 24, this.draft.splitGap, " dp", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda9
                @Override // et.tame.statusdock.MainActivity.Value
                public final void set(int i) {
                    MainActivity.this.m38lambda$pageModes$32$ettamestatusdockMainActivity(i);
                }
            });
            note("Left = clock and notifications. Right = signal, Wi-Fi and battery. Split is ignored in Bubble mode and on the lock screen. If the right pill is too narrow for its icons, widen the dock or reduce the camera space.");
        }
        section("Bubble mode", "Collapse the dock to a small circle; tap it to expand.");
        toggle("Collapse to a circle", mainActivity.bOn).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda10
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.m39lambda$pageModes$33$ettamestatusdockMainActivity(compoundButton, z);
            }
        });
        mainActivity.target.addView(choice("Circle shows", new String[]{"Battery", "Wi-Fi", "Custom image", "Net speed", "Temperature"}, mainActivity.bIcon, new Pick() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda11
            @Override // et.tame.statusdock.MainActivity.Pick
            public final void on(int i) {
                MainActivity.this.m40lambda$pageModes$34$ettamestatusdockMainActivity(i);
            }
        }));
        Button button = new Button(this);
        button.setText("Choose custom image…");
        button.setAllCaps(false);
        button.setTextColor(TEXT);
        button.setBackground(shape(-14536630, 14));
        button.setOnClickListener(new View.OnClickListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m41lambda$pageModes$35$ettamestatusdockMainActivity(view);
            }
        });
        mainActivity.target.addView(button, new LinearLayout.LayoutParams(-1, dp(46)));
        space(mainActivity.target, 8);
        mainActivity.target.addView(choice("Circle position", new String[]{"Right", "Left", "Centre"}, mainActivity.bSide, new Pick() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda13
            @Override // et.tame.statusdock.MainActivity.Pick
            public final void on(int i) {
                MainActivity.this.m42lambda$pageModes$36$ettamestatusdockMainActivity(i);
            }
        }));
        mainActivity.slider("Auto-collapse", 0, 30, mainActivity.bSecs, " s", new Value() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda14
            @Override // et.tame.statusdock.MainActivity.Value
            public final void set(int i) {
                MainActivity.this.m43lambda$pageModes$37$ettamestatusdockMainActivity(i);
            }
        });
        note("0 s = stays open until you tap the dock again.");
    }

    /* JADX INFO: renamed from: lambda$pageModes$30$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m37lambda$pageModes$30$ettamestatusdockMainActivity(CompoundButton compoundButton, final boolean z) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda22
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).split = z;
            }
        });
        rebuildKeepingScroll();
    }

    /* JADX INFO: renamed from: lambda$pageModes$32$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m38lambda$pageModes$32$ettamestatusdockMainActivity(final int i) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda7
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).splitGap = i;
            }
        });
    }

    /* JADX INFO: renamed from: lambda$pageModes$33$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m39lambda$pageModes$33$ettamestatusdockMainActivity(CompoundButton compoundButton, boolean z) {
        this.bOn = z;
        change(this.draft.gap, this.draft.width, this.draft.height, 0, 0);
    }

    /* JADX INFO: renamed from: lambda$pageModes$34$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m40lambda$pageModes$34$ettamestatusdockMainActivity(int i) {
        this.bIcon = i;
        change(this.draft.gap, this.draft.width, this.draft.height, 0, 0);
    }

    /* JADX INFO: renamed from: lambda$pageModes$35$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m41lambda$pageModes$35$ettamestatusdockMainActivity(View view) {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("image/*");
        startActivityForResult(intent, 7);
    }

    /* JADX INFO: renamed from: lambda$pageModes$36$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m42lambda$pageModes$36$ettamestatusdockMainActivity(int i) {
        this.bSide = i;
        change(this.draft.gap, this.draft.width, this.draft.height, 0, 0);
    }

    /* JADX INFO: renamed from: lambda$pageModes$37$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m43lambda$pageModes$37$ettamestatusdockMainActivity(int i) {
        this.bSecs = i;
        change(this.draft.gap, this.draft.width, this.draft.height, 0, 0);
    }

    private void pageSmart() {
        section("App colours", "The dock changes colour to match the app you are using.");
        toggle("Dock colour follows the app", this.draft.appColors).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda15
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.m44lambda$pageSmart$39$ettamestatusdockMainActivity(compoundButton, z);
            }
        });
        toggle("Pick automatically from the app icon", this.draft.appAuto).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda16
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.m45lambda$pageSmart$41$ettamestatusdockMainActivity(compoundButton, z);
            }
        });
        note("Apps you set yourself always win. Apps with no setting use the automatic colour if it is on, otherwise your normal dock colour.");
        Button button = new Button(this);
        button.setText("Choose colours per app…");
        button.setAllCaps(false);
        button.setTextColor(TEXT);
        button.setBackground(shape(-14536630, 14));
        button.setOnClickListener(new View.OnClickListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m46lambda$pageSmart$42$ettamestatusdockMainActivity(view);
            }
        });
        this.target.addView(button, new LinearLayout.LayoutParams(-1, dp(46)));
        space(this.target, 8);
        section("Gestures", "Touch the dock itself. Pulling the shade down still works as usual.");
        String[] strArr = {"Nothing", "Lock the screen", "Flashlight on/off", "Open quick settings", "Silent / sound toggle"};
        dropdown("Double-tap", strArr, this.draft.gDouble, new Pick() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda18
            @Override // et.tame.statusdock.MainActivity.Pick
            public final void on(int i) {
                MainActivity.this.m47lambda$pageSmart$44$ettamestatusdockMainActivity(i);
            }
        });
        dropdown("Long-press", strArr, this.draft.gLong, new Pick() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda19
            @Override // et.tame.statusdock.MainActivity.Pick
            public final void on(int i) {
                MainActivity.this.m48lambda$pageSmart$46$ettamestatusdockMainActivity(i);
            }
        });
        dropdown("Swipe left / right", new String[]{"Nothing", "Change brightness", "Change volume"}, this.draft.gSwipe, new Pick() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda20
            @Override // et.tame.statusdock.MainActivity.Pick
            public final void on(int i) {
                MainActivity.this.m49lambda$pageSmart$48$ettamestatusdockMainActivity(i);
            }
        });
        note("Gestures work on the full dock, not on the collapsed circle. Brightness switches the screen to manual brightness.");
    }

    /* JADX INFO: renamed from: lambda$pageSmart$39$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m44lambda$pageSmart$39$ettamestatusdockMainActivity(CompoundButton compoundButton, final boolean z) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda25
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).appColors = z;
            }
        });
    }

    /* JADX INFO: renamed from: lambda$pageSmart$41$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m45lambda$pageSmart$41$ettamestatusdockMainActivity(CompoundButton compoundButton, final boolean z) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).appAuto = z;
            }
        });
    }

    /* JADX INFO: renamed from: lambda$pageSmart$42$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m46lambda$pageSmart$42$ettamestatusdockMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) AppColorsActivity.class));
    }

    /* JADX INFO: renamed from: lambda$pageSmart$44$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m47lambda$pageSmart$44$ettamestatusdockMainActivity(final int i) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda23
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).gDouble = i;
            }
        });
    }

    /* JADX INFO: renamed from: lambda$pageSmart$46$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m48lambda$pageSmart$46$ettamestatusdockMainActivity(final int i) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda30
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).gLong = i;
            }
        });
    }

    /* JADX INFO: renamed from: lambda$pageSmart$48$et-tame-statusdock-MainActivity, reason: not valid java name */
    /* synthetic */ void m49lambda$pageSmart$48$ettamestatusdockMainActivity(final int i) {
        edit(new Consumer() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda39
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                ((DockConfig.Builder) obj).gSwipe = i;
            }
        });
    }

    private void dropdown(String str, String[] strArr, final int i, final Pick pick) {
        LinearLayout linearLayoutVertical = vertical();
        linearLayoutVertical.setPadding(0, dp(6), 0, dp(6));
        linearLayoutVertical.addView(text(str, 14, TEXT));
        Spinner spinner = new Spinner(this);
        spinner.setAdapter((SpinnerAdapter) new ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, strArr));
        spinner.setSelection(i, false);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: et.tame.statusdock.MainActivity.3
            int current;

            {
                this.current = i;
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int i2, long j) {
                if (i2 == this.current) {
                    return;
                }
                this.current = i2;
                pick.on(i2);
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        linearLayoutVertical.addView(spinner, new LinearLayout.LayoutParams(-1, dp(48)));
        this.target.addView(linearLayoutVertical);
    }

    private View choice(String str, String[] strArr, int i, final Pick pick) {
        LinearLayout linearLayoutVertical = vertical();
        linearLayoutVertical.setPadding(0, dp(6), 0, dp(4));
        linearLayoutVertical.addView(text(str, 14, TEXT));
        RadioGroup radioGroup = new RadioGroup(this);
        radioGroup.setOrientation(strArr.length > 3 ? 1 : 0);
        for (int i2 = 0; i2 < strArr.length; i2++) {
            RadioButton radioButton = new RadioButton(this);
            radioButton.setText(strArr[i2]);
            radioButton.setTextColor(TEXT);
            radioButton.setId(i2 + 1000);
            radioGroup.addView(radioButton);
            if (i2 == i) {
                radioButton.setChecked(true);
            }
        }
        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: et.tame.statusdock.MainActivity$$ExternalSyntheticLambda26
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public final void onCheckedChanged(RadioGroup radioGroup2, int i3) {
                pick.on(i3 - 1000);
            }
        });
        linearLayoutVertical.addView(radioGroup);
        LinearLayout linearLayoutVertical2 = vertical();
        linearLayoutVertical2.addView(linearLayoutVertical);
        space(linearLayoutVertical2, 8);
        return linearLayoutVertical2;
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i != 7 || i2 != -1 || intent == null || intent.getData() == null) {
            return;
        }
        try {
            InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(intent.getData());
            try {
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpenInputStream);
                if (bitmapDecodeStream == null) {
                    throw new IOException("not an image");
                }
                int iMin = Math.min(256, Math.min(bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight()));
                Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmapDecodeStream, (bitmapDecodeStream.getWidth() - iMin) / 2, (bitmapDecodeStream.getHeight() - iMin) / 2, iMin, iMin);
                FileOutputStream fileOutputStream = new FileOutputStream(new File(getFilesDir(), "bubble.png"));
                try {
                    bitmapCreateBitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
                    fileOutputStream.close();
                    this.bIcon = 2;
                    buildControls();
                    Toast.makeText(this, "Custom image saved. Press Apply.", 0).show();
                    if (inputStreamOpenInputStream != null) {
                        inputStreamOpenInputStream.close();
                        return;
                    }
                    return;
                } catch (Throwable th) {
                    try {
                        fileOutputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (Throwable th3) {
                if (inputStreamOpenInputStream != null) {
                    try {
                        inputStreamOpenInputStream.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                }
                throw th3;
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not read that image", 0).show();
        }
    }

    private void slider(final String str, final int i, int i2, int i3, final String str2, final Value value) {
        LinearLayout linearLayoutVertical = vertical();
        linearLayoutVertical.setPadding(0, dp(6), 0, dp(2));
        final TextView textViewText = text(str + "   " + i3 + str2, 14, TEXT);
        linearLayoutVertical.addView(textViewText);
        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(i2 - i);
        seekBar.setProgress(i3 - i);
        seekBar.setProgressTintList(ColorStateList.valueOf(ACCENT));
        seekBar.setThumbTintList(ColorStateList.valueOf(ACCENT));
        linearLayoutVertical.addView(seekBar, new LinearLayout.LayoutParams(-1, dp(36)));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: et.tame.statusdock.MainActivity.4
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i4, boolean z) {
                textViewText.setText(str + "   " + (i + i4) + str2);
                if (z) {
                    value.set(i4 + i);
                }
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar2) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar2) {
            }
        });
        this.target.addView(linearLayoutVertical);
    }

    private final class ColorField extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();

        ColorField() {
            super(MainActivity.this);
            setContentDescription("Color picker: drag horizontally to change saturation and vertically to change brightness");
            setFocusable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float radius = dp(14);
            bounds.set(0, 0, getWidth(), getHeight());
            int save = canvas.save();
            canvas.clipRect(bounds);
            paint.setShader(new LinearGradient(0, 0, getWidth(), 0,
                    Color.WHITE, Color.HSVToColor(new float[]{hsv[0], 1f, 1f}),
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(bounds, radius, radius, paint);
            paint.setShader(new LinearGradient(0, 0, 0, getHeight(),
                    0x00000000, Color.BLACK, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(bounds, radius, radius, paint);
            paint.setShader(null);

            float x = Math.max(0, Math.min(getWidth(), hsv[1] * getWidth()));
            float y = Math.max(0, Math.min(getHeight(), (1f - hsv[2]) * getHeight()));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setColor(Color.BLACK);
            canvas.drawCircle(x, y, dp(10), paint);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x, y, dp(8), paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.restoreToCount(save);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() != MotionEvent.ACTION_DOWN
                    && event.getAction() != MotionEvent.ACTION_MOVE
                    && event.getAction() != MotionEvent.ACTION_UP) {
                return false;
            }
            if (getWidth() > 0 && getHeight() > 0) {
                hsv[1] = Math.max(0f, Math.min(1f, event.getX() / getWidth()));
                hsv[2] = 1f - Math.max(0f, Math.min(1f, event.getY() / getHeight()));
                mix();
            }
            return true;
        }
    }

    private class Preview extends View {
        private final Paint p;
        private final RectF r;

        Preview() {
            super(MainActivity.this);
            this.p = new Paint(3);
            this.r = new RectF();
            setContentDescription("Live dock appearance preview with sample clock, signals and battery");
            setBackground(MainActivity.this.shape(-14272950, 22));
            setClipToOutline(true);
        }

        private void pill(Canvas canvas, int i, float f, float f2, float f3, float f4, float f5) {
            this.p.setColor(i);
            float fMin = Math.min(f2, f);
            float fMin2 = Math.min(f3, f);
            float fMin3 = Math.min(f4, f);
            float fMin4 = Math.min(f5, f);
            Path path = new Path();
            path.addRoundRect(this.r, new float[]{fMin, fMin, fMin2, fMin2, fMin3, fMin3, fMin4, fMin4}, Path.Direction.CW);
            canvas.drawPath(path, this.p);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float f;
            Canvas canvas2;
            super.onDraw(canvas);
            float fDp = MainActivity.this.dp(MainActivity.this.draft.gap) * 0.72f;
            float fDp2 = MainActivity.this.dp(MainActivity.this.draft.height) * 0.72f;
            float width = (getWidth() * (100 - MainActivity.this.draft.width)) / 200.0f;
            this.p.setColor(-15722460);
            this.r.set((getWidth() / 2.0f) - MainActivity.this.dp(15), 0.0f, (getWidth() / 2.0f) + MainActivity.this.dp(15), MainActivity.this.dp(20));
            canvas.drawRoundRect(this.r, MainActivity.this.dp(12), MainActivity.this.dp(12), this.p);
            this.p.setColor(-12495244);
            canvas.drawCircle(getWidth() / 2.0f, MainActivity.this.dp(9), MainActivity.this.dp(3), this.p);
            float f2 = fDp2 / 2.0f;
            if (MainActivity.this.draft.split) {
                float width2 = ((getWidth() / 2.0f) - MainActivity.this.dp(15)) - (MainActivity.this.dp(MainActivity.this.draft.splitGap) * 0.72f);
                float width3 = (getWidth() / 2.0f) + MainActivity.this.dp(15) + (MainActivity.this.dp(MainActivity.this.draft.splitGap) * 0.72f);
                float f3 = fDp2 + fDp;
                this.r.set(width, fDp, Math.max(width, width2), f3);
                f = 0.72f;
                pill(canvas, MainActivity.this.draft.argb(), f2, MainActivity.this.dp(MainActivity.this.draft.tl) * 0.72f, MainActivity.this.dp(MainActivity.this.draft.tr) * 0.72f, MainActivity.this.dp(MainActivity.this.draft.br) * 0.72f, MainActivity.this.dp(MainActivity.this.draft.bl) * 0.72f);
                this.r.set(Math.min(getWidth() - width, width3), fDp, getWidth() - width, f3);
                canvas2 = canvas;
                pill(canvas2, MainActivity.this.draft.rightArgb(), f2, MainActivity.this.dp(MainActivity.this.draft.rtl) * 0.72f, MainActivity.this.dp(MainActivity.this.draft.rtr) * 0.72f, MainActivity.this.dp(MainActivity.this.draft.rbr) * 0.72f, MainActivity.this.dp(MainActivity.this.draft.rbl) * 0.72f);
            } else {
                f = 0.72f;
                this.r.set(width, fDp, getWidth() - width, fDp2 + fDp);
                canvas2 = canvas;
                pill(canvas2, MainActivity.this.draft.argb(), f2, MainActivity.this.dp(MainActivity.this.draft.tl) * 0.72f, MainActivity.this.dp(MainActivity.this.draft.tr) * 0.72f, MainActivity.this.dp(MainActivity.this.draft.br) * 0.72f, MainActivity.this.dp(MainActivity.this.draft.bl) * 0.72f);
            }
            this.p.setColor(-1);
            int i = 0;
            this.p.setTypeface(Typeface.create("sans-serif-medium", 0));
            this.p.setTextSize(MainActivity.this.dp(12));
            float f4 = fDp + f2;
            canvas2.drawText("11:24", (MainActivity.this.dp(MainActivity.this.draft.padding) * f) + width + MainActivity.this.dp(2), f4 - ((this.p.ascent() + this.p.descent()) / 2.0f), this.p);
            float width4 = (getWidth() - width) - MainActivity.this.dp(72);
            int i2 = 0;
            while (true) {
                if (i2 < 2) {
                    int i3 = i;
                    for (int i4 = 4; i3 < i4; i4 = 4) {
                        canvas.drawRect((MainActivity.this.dp(3) * i3) + width4, MainActivity.this.dp(5 - (i3 * 2)) + f4, (MainActivity.this.dp(3) * i3) + width4 + MainActivity.this.dp(2), MainActivity.this.dp(7) + f4, this.p);
                        canvas2 = canvas;
                        i3++;
                    }
                    width4 += MainActivity.this.dp(17);
                    i2++;
                    i = 0;
                } else {
                    this.p.setStyle(Paint.Style.STROKE);
                    this.p.setStrokeWidth(MainActivity.this.dp(1));
                    this.r.set(MainActivity.this.dp(4) + width4, f4 - MainActivity.this.dp(5), width4 + MainActivity.this.dp(24), MainActivity.this.dp(5) + f4);
                    canvas2.drawRoundRect(this.r, MainActivity.this.dp(3), MainActivity.this.dp(3), this.p);
                    this.p.setStyle(Paint.Style.FILL);
                    this.r.inset(MainActivity.this.dp(2), MainActivity.this.dp(2));
                    this.r.right -= MainActivity.this.dp(4);
                    canvas2.drawRoundRect(this.r, MainActivity.this.dp(1), MainActivity.this.dp(1), this.p);
                    canvas2.drawCircle(width + MainActivity.this.dp(59), f4, MainActivity.this.dp(2), this.p);
                    this.p.setColor(MainActivity.MUTED);
                    this.p.setTextSize(MainActivity.this.dp(10));
                    canvas2.drawText("LIVE PREVIEW  /  SAMPLE ICONS", MainActivity.this.dp(15), getHeight() - MainActivity.this.dp(14), this.p);
                    return;
                }
            }
        }
    }
}
