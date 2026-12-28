package et.tame.statusdock;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Insets;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class AppColorsActivity extends Activity {
    private static final int ACCENT = -7616001;
    private static final int BG = -15920096;
    private static final int CARD = -15129806;
    private static final int MUTED = -5917239;
    private static final int[] PALETTE = {2316169, 1402304, 166097, 33679, 31083, 3046706, 5606191, 16361509, 15690752, 14172949, 12986408, 11342935, 6953882, 4532128, 2635155, 2107187, 0, 7697781, 12434877, 16777215};
    private static final int TEXT = -1116932;
    private BaseAdapter adapter;
    private Map<String, int[]> rules;
    private final List<App> all = new ArrayList();
    private final List<App> shown = new ArrayList();

    /* JADX INFO: Access modifiers changed from: private */
    static final class App {
        Drawable icon;
        String label;
        String pkg;

        private App() {
        }
    }

    int dp(int i) {
        return Math.round(getResources().getDisplayMetrics().density * i);
    }

    GradientDrawable shape(int i, int i2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(i2));
        return gradientDrawable;
    }

    TextView text(String str, int i, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        return textView;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.rules = ConfigProvider.loadRules(this);
        PackageManager packageManager = getPackageManager();
        Iterator<ResolveInfo> it = packageManager.queryIntentActivities(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LAUNCHER"), 0).iterator();
        while (true) {
            boolean z = true;
            if (it.hasNext()) {
                ResolveInfo next = it.next();
                App app = new App();
                app.pkg = next.activityInfo.packageName;
                if (!app.pkg.equals(getPackageName())) {
                    app.label = String.valueOf(next.loadLabel(packageManager));
                    app.icon = next.loadIcon(packageManager);
                    Iterator<App> it2 = this.all.iterator();
                    do {
                        if (!it2.hasNext()) {
                            z = false;
                            break;
                        }
                    } while (!it2.next().pkg.equals(app.pkg));
                    if (!z) {
                        this.all.add(app);
                    }
                }
            } else {
                Collections.sort(this.all, new Comparator() { // from class: et.tame.statusdock.AppColorsActivity$$ExternalSyntheticLambda2
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        return ((AppColorsActivity.App) obj).label.compareToIgnoreCase(((AppColorsActivity.App) obj2).label);
                    }
                });
                LinearLayout linearLayout = new LinearLayout(this);
                linearLayout.setOrientation(1);
                linearLayout.setBackgroundColor(BG);
                linearLayout.setPadding(dp(20), dp(16), dp(20), dp(8));
                setContentView(linearLayout);
                linearLayout.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: et.tame.statusdock.AppColorsActivity$$ExternalSyntheticLambda3
                    @Override // android.view.View.OnApplyWindowInsetsListener
                    public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                        return AppColorsActivity.this.m1lambda$onCreate$1$ettamestatusdockAppColorsActivity(view, windowInsets);
                    }
                });
                TextView textViewText = text("APP COLOURS", 11, ACCENT);
                textViewText.setLetterSpacing(0.18f);
                linearLayout.addView(textViewText);
                linearLayout.addView(text("Dock colour per app", 26, TEXT));
                TextView textViewText2 = text("Tap an app to choose Default, Auto (from its icon) or a fixed colour. Needs “Dock colour follows the app” on the Smart page.", 12, MUTED);
                textViewText2.setPadding(0, dp(4), 0, dp(10));
                linearLayout.addView(textViewText2);
                EditText editText = new EditText(this);
                editText.setHint("Search apps");
                editText.setHintTextColor(MUTED);
                editText.setTextColor(TEXT);
                editText.setSingleLine(true);
                editText.setBackground(shape(CARD, 16));
                editText.setPadding(dp(16), dp(12), dp(16), dp(12));
                linearLayout.addView(editText, new LinearLayout.LayoutParams(-1, -2));
                ListView listView = new ListView(this);
                listView.setDivider(null);
                listView.setVerticalScrollBarEnabled(false);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
                layoutParams.topMargin = dp(10);
                linearLayout.addView(listView, layoutParams);
                this.adapter = new BaseAdapter() { // from class: et.tame.statusdock.AppColorsActivity.1
                    @Override // android.widget.Adapter
                    public int getCount() {
                        return AppColorsActivity.this.shown.size();
                    }

                    @Override // android.widget.Adapter
                    public Object getItem(int i) {
                        return AppColorsActivity.this.shown.get(i);
                    }

                    @Override // android.widget.Adapter
                    public long getItemId(int i) {
                        return i;
                    }

                    @Override // android.widget.Adapter
                    public View getView(int i, View view, ViewGroup viewGroup) {
                        int i2;
                        App app2 = (App) AppColorsActivity.this.shown.get(i);
                        LinearLayout linearLayout2 = new LinearLayout(AppColorsActivity.this);
                        linearLayout2.setGravity(16);
                        linearLayout2.setPadding(AppColorsActivity.this.dp(14), AppColorsActivity.this.dp(10), AppColorsActivity.this.dp(14), AppColorsActivity.this.dp(10));
                        linearLayout2.setBackground(AppColorsActivity.this.shape(AppColorsActivity.CARD, 16));
                        ImageView imageView = new ImageView(AppColorsActivity.this);
                        imageView.setImageDrawable(app2.icon);
                        linearLayout2.addView(imageView, new LinearLayout.LayoutParams(AppColorsActivity.this.dp(40), AppColorsActivity.this.dp(40)));
                        LinearLayout linearLayout3 = new LinearLayout(AppColorsActivity.this);
                        linearLayout3.setOrientation(1);
                        linearLayout3.setPadding(AppColorsActivity.this.dp(14), 0, AppColorsActivity.this.dp(8), 0);
                        linearLayout3.addView(AppColorsActivity.this.text(app2.label, 15, AppColorsActivity.TEXT));
                        linearLayout3.addView(AppColorsActivity.this.text(AppColorsActivity.this.describe(app2.pkg), 12, AppColorsActivity.MUTED));
                        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
                        View view2 = new View(AppColorsActivity.this);
                        int[] iArr = (int[]) AppColorsActivity.this.rules.get(app2.pkg);
                        AppColorsActivity appColorsActivity = AppColorsActivity.this;
                        if (iArr == null || iArr[0] != 1) {
                            i2 = (iArr == null || iArr[0] != 2) ? 0 : -10785920;
                        } else {
                            i2 = iArr[1] | (-16777216);
                        }
                        GradientDrawable gradientDrawableShape = appColorsActivity.shape(i2, 12);
                        gradientDrawableShape.setStroke(AppColorsActivity.this.dp(1), -10785920);
                        view2.setBackground(gradientDrawableShape);
                        linearLayout2.addView(view2, new LinearLayout.LayoutParams(AppColorsActivity.this.dp(24), AppColorsActivity.this.dp(24)));
                        linearLayout2.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
                        FrameLayout frameLayout = new FrameLayout(AppColorsActivity.this);
                        frameLayout.setPadding(0, 0, 0, AppColorsActivity.this.dp(8));
                        frameLayout.addView(linearLayout2);
                        return frameLayout;
                    }
                };
                listView.setAdapter((ListAdapter) this.adapter);
                listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: et.tame.statusdock.AppColorsActivity$$ExternalSyntheticLambda4
                    @Override // android.widget.AdapterView.OnItemClickListener
                    public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                        AppColorsActivity.this.m2lambda$onCreate$2$ettamestatusdockAppColorsActivity(adapterView, view, i, j);
                    }
                });
                editText.addTextChangedListener(new TextWatcher() { // from class: et.tame.statusdock.AppColorsActivity.2
                    @Override // android.text.TextWatcher
                    public void afterTextChanged(Editable editable) {
                    }

                    @Override // android.text.TextWatcher
                    public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                    }

                    @Override // android.text.TextWatcher
                    public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                        AppColorsActivity.this.filter(charSequence.toString());
                    }
                });
                filter("");
                return;
            }
        }
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$et-tame-statusdock-AppColorsActivity, reason: not valid java name */
    /* synthetic */ WindowInsets m1lambda$onCreate$1$ettamestatusdockAppColorsActivity(View view, WindowInsets windowInsets) {
        Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        view.setPadding(dp(20) + insets.left, dp(16) + insets.top, dp(20) + insets.right, dp(8) + insets.bottom);
        return WindowInsets.CONSUMED;
    }

    /* JADX INFO: renamed from: lambda$onCreate$2$et-tame-statusdock-AppColorsActivity, reason: not valid java name */
    /* synthetic */ void m2lambda$onCreate$2$ettamestatusdockAppColorsActivity(AdapterView adapterView, View view, int i, long j) {
        choose(this.shown.get(i));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String describe(String str) {
        int[] iArr = this.rules.get(str);
        if (iArr == null) {
            return "Default";
        }
        if (iArr[0] == 1) {
            return String.format(Locale.US, "Fixed  #%06X", Integer.valueOf(iArr[1]));
        }
        return iArr[0] == 2 ? "Auto (from icon)" : "Default";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void filter(String str) {
        this.shown.clear();
        String lowerCase = str.trim().toLowerCase(Locale.US);
        for (App app : this.all) {
            if (lowerCase.isEmpty() || app.label.toLowerCase(Locale.US).contains(lowerCase) || app.pkg.contains(lowerCase)) {
                this.shown.add(app);
            }
        }
        this.adapter.notifyDataSetChanged();
    }

    private void save() {
        ConfigProvider.saveRules(this, this.rules);
        this.adapter.notifyDataSetChanged();
    }

    private void choose(final App app) {
        new AlertDialog.Builder(this).setTitle(app.label).setItems(new String[]{"Default colour", "Auto (from app icon)", "Pick a colour…"}, new DialogInterface.OnClickListener() { // from class: et.tame.statusdock.AppColorsActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                AppColorsActivity.this.m0lambda$choose$3$ettamestatusdockAppColorsActivity(app, dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: renamed from: lambda$choose$3$et-tame-statusdock-AppColorsActivity, reason: not valid java name */
    /* synthetic */ void m0lambda$choose$3$ettamestatusdockAppColorsActivity(App app, DialogInterface dialogInterface, int i) {
        if (i != 0) {
            if (i != 1) {
                pickColour(app);
                return;
            } else {
                this.rules.put(app.pkg, new int[]{2, 0});
                save();
                return;
            }
        }
        this.rules.remove(app.pkg);
        save();
    }

    private void pickColour(final App app) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(20), dp(12), dp(20), dp(4));
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        LinearLayout linearLayout2 = null;
        for (int i = 0; i < PALETTE.length; i++) {
            if (i % 5 == 0) {
                linearLayout2 = new LinearLayout(this);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(44));
                layoutParams.bottomMargin = dp(8);
                linearLayout.addView(linearLayout2, layoutParams);
            }
            final int i2 = PALETTE[i];
            View view = new View(this);
            GradientDrawable gradientDrawableShape = shape((-16777216) | i2, 12);
            gradientDrawableShape.setStroke(dp(1), -10785920);
            view.setBackground(gradientDrawableShape);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 1.0f);
            layoutParams2.setMargins(dp(3), 0, dp(3), 0);
            linearLayout2.addView(view, layoutParams2);
            view.setOnClickListener(new View.OnClickListener() { // from class: et.tame.statusdock.AppColorsActivity$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    AppColorsActivity.this.m3lambda$pickColour$4$ettamestatusdockAppColorsActivity(app, i2, alertDialogArr, view2);
                }
            });
        }
        alertDialogArr[0] = new AlertDialog.Builder(this).setTitle("Colour for " + app.label).setView(linearLayout).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: renamed from: lambda$pickColour$4$et-tame-statusdock-AppColorsActivity, reason: not valid java name */
    /* synthetic */ void m3lambda$pickColour$4$ettamestatusdockAppColorsActivity(App app, int i, AlertDialog[] alertDialogArr, View view) {
        this.rules.put(app.pkg, new int[]{1, i});
        save();
        alertDialogArr[0].dismiss();
    }
}
