package et.tame.statusdock;

import java.util.function.Function;

/* JADX INFO: loaded from: classes.dex */
public final class DockConfig {
    public static final String[] COLUMNS = {"enabled", "gap", "width", "height", "color", "opacity", "tl", "tr", "br", "bl", "lock", "bubble", "bubbleIcon", "bubbleSide", "bubbleSecs", "split", "splitGap", "rColor", "rOpacity", "rtl", "rtr", "rbr", "rbl", "padding", "appColors", "appAuto", "gDouble", "gLong", "gSwipe", "hideCarrier"};
    public static final int MAX_RADIUS = 32;
    public final boolean appAuto;
    public final boolean appColors;
    public final int bl;
    public final int br;
    public final boolean bubble;
    public final int bubbleIcon;
    public final int bubbleSecs;
    public final int bubbleSide;
    public final int color;
    public final boolean enabled;
    public final int gDouble;
    public final int gLong;
    public final int gSwipe;
    public final int gap;
    public final int height;
    public final boolean hideCarrier;
    public final boolean lock;
    public final int opacity;
    public final int padding;
    public final int rColor;
    public final int rOpacity;
    public final int rbl;
    public final int rbr;
    public final int rtl;
    public final int rtr;
    public final boolean split;
    public final int splitGap;
    public final int tl;
    public final int tr;
    public final int width;

    public static final class Builder {
        public boolean appAuto;
        public boolean appColors;
        public boolean bubble;
        public int bubbleIcon;
        public int bubbleSide;
        public boolean enabled;
        public int gDouble;
        public int gLong;
        public int gSwipe;
        public boolean lock;
        public boolean split;
        public int gap = 8;
        public int width = 92;
        public int height = 36;
        public boolean hideCarrier;
        public int color = 2316169;
        public int opacity = 90;
        public int tl = 18;
        public int tr = 18;
        public int br = 18;
        public int bl = 18;
        public int bubbleSecs = 6;
        public int padding = 12;
        public int splitGap = 6;
        public int rColor = 2316169;
        public int rOpacity = 90;
        public int rtl = 18;
        public int rtr = 18;
        public int rbr = 18;
        public int rbl = 18;

        public DockConfig build() {
            return new DockConfig(this);
        }
    }

    public DockConfig(Builder builder) {
        this.appColors = builder.appColors;
        this.appAuto = builder.appAuto;
        this.gDouble = clamp(builder.gDouble, 0, 4);
        this.gLong = clamp(builder.gLong, 0, 4);
        this.gSwipe = clamp(builder.gSwipe, 0, 2);
        this.enabled = builder.enabled;
        this.lock = builder.lock;
        this.hideCarrier = builder.hideCarrier;
        this.bubble = builder.bubble;
        this.split = builder.split;
        this.gap = clamp(builder.gap, 0, 80);
        this.width = clamp(builder.width, 72, 98);
        this.height = clamp(builder.height, 28, 64);
        this.color = builder.color & 16777215;
        this.opacity = clamp(builder.opacity, 15, 100);
        this.padding = clamp(builder.padding, 0, 32);
        this.tl = clamp(builder.tl, 0, 32);
        this.tr = clamp(builder.tr, 0, 32);
        this.br = clamp(builder.br, 0, 32);
        this.bl = clamp(builder.bl, 0, 32);
        this.bubbleIcon = clamp(builder.bubbleIcon, 0, 5);
        this.bubbleSide = clamp(builder.bubbleSide, 0, 2);
        this.bubbleSecs = clamp(builder.bubbleSecs, 0, 30);
        this.splitGap = clamp(builder.splitGap, 0, 24);
        this.rColor = builder.rColor & 16777215;
        this.rOpacity = clamp(builder.rOpacity, 15, 100);
        this.rtl = clamp(builder.rtl, 0, 32);
        this.rtr = clamp(builder.rtr, 0, 32);
        this.rbr = clamp(builder.rbr, 0, 32);
        this.rbl = clamp(builder.rbl, 0, 32);
    }

    public DockConfig(boolean z, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, boolean z2) {
        this(builder(z, i, i2, i3, i4, i5, i6, i7, i8, i9, z2));
    }

    public DockConfig(boolean z, int i, int i2, int i3, int i4, int i5) {
        this(builder(z, i, i2, i3, i4, i5, clamp(i3, 28, 64) / 2, clamp(i3, 28, 64) / 2, clamp(i3, 28, 64) / 2, clamp(i3, 28, 64) / 2, false));
    }

    private static Builder builder(boolean z, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, boolean z2) {
        Builder builder = new Builder();
        builder.enabled = z;
        builder.gap = i;
        builder.width = i2;
        builder.height = i3;
        builder.color = i4;
        builder.opacity = i5;
        builder.tl = i6;
        builder.tr = i7;
        builder.br = i8;
        builder.bl = i9;
        builder.lock = z2;
        builder.rColor = i4;
        builder.rOpacity = i5;
        builder.rtl = i6;
        builder.rtr = i7;
        builder.rbr = i8;
        builder.rbl = i9;
        return builder;
    }

    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.enabled = this.enabled;
        builder.lock = this.lock;
        builder.hideCarrier = this.hideCarrier;
        builder.bubble = this.bubble;
        builder.split = this.split;
        builder.gap = this.gap;
        builder.width = this.width;
        builder.height = this.height;
        builder.color = this.color;
        builder.opacity = this.opacity;
        builder.tl = this.tl;
        builder.tr = this.tr;
        builder.br = this.br;
        builder.bl = this.bl;
        builder.bubbleIcon = this.bubbleIcon;
        builder.bubbleSide = this.bubbleSide;
        builder.bubbleSecs = this.bubbleSecs;
        builder.padding = this.padding;
        builder.appColors = this.appColors;
        builder.appAuto = this.appAuto;
        builder.gDouble = this.gDouble;
        builder.gLong = this.gLong;
        builder.gSwipe = this.gSwipe;
        builder.splitGap = this.splitGap;
        builder.rColor = this.rColor;
        builder.rOpacity = this.rOpacity;
        builder.rtl = this.rtl;
        builder.rtr = this.rtr;
        builder.rbr = this.rbr;
        builder.rbl = this.rbl;
        return builder;
    }

    public static DockConfig defaults() {
        return new Builder().build();
    }

    public Object[] row() {
        return new Object[]{Integer.valueOf(this.enabled ? 1 : 0), Integer.valueOf(this.gap), Integer.valueOf(this.width), Integer.valueOf(this.height), Integer.valueOf(this.color), Integer.valueOf(this.opacity), Integer.valueOf(this.tl), Integer.valueOf(this.tr), Integer.valueOf(this.br), Integer.valueOf(this.bl), Integer.valueOf(this.lock ? 1 : 0), Integer.valueOf(this.bubble ? 1 : 0), Integer.valueOf(this.bubbleIcon), Integer.valueOf(this.bubbleSide), Integer.valueOf(this.bubbleSecs), Integer.valueOf(this.split ? 1 : 0), Integer.valueOf(this.splitGap), Integer.valueOf(this.rColor), Integer.valueOf(this.rOpacity), Integer.valueOf(this.rtl), Integer.valueOf(this.rtr), Integer.valueOf(this.rbr), Integer.valueOf(this.rbl), Integer.valueOf(this.padding), Integer.valueOf(this.appColors ? 1 : 0), Integer.valueOf(this.appAuto ? 1 : 0), Integer.valueOf(this.gDouble), Integer.valueOf(this.gLong), Integer.valueOf(this.gSwipe), Integer.valueOf(this.hideCarrier ? 1 : 0)};
    }

    public static DockConfig fromGetter(Function<String, Integer> function) {
        Builder builder = new Builder();
        builder.enabled = v(function, "enabled", 0) != 0;
        builder.gap = v(function, "gap", builder.gap);
        builder.width = v(function, "width", builder.width);
        builder.height = v(function, "height", builder.height);
        builder.color = v(function, "color", builder.color);
        builder.opacity = v(function, "opacity", builder.opacity);
        builder.tl = v(function, "tl", builder.tl);
        builder.tr = v(function, "tr", builder.tr);
        builder.br = v(function, "br", builder.br);
        builder.bl = v(function, "bl", builder.bl);
        builder.lock = v(function, "lock", 0) != 0;
        builder.hideCarrier = v(function, "hideCarrier", 0) != 0;
        builder.bubble = v(function, "bubble", 0) != 0;
        builder.bubbleIcon = v(function, "bubbleIcon", 0);
        builder.bubbleSide = v(function, "bubbleSide", 0);
        builder.bubbleSecs = v(function, "bubbleSecs", builder.bubbleSecs);
        builder.split = v(function, "split", 0) != 0;
        builder.splitGap = v(function, "splitGap", builder.splitGap);
        builder.rColor = v(function, "rColor", builder.color);
        builder.rOpacity = v(function, "rOpacity", builder.opacity);
        builder.padding = v(function, "padding", builder.padding);
        builder.appColors = v(function, "appColors", 0) != 0;
        builder.appAuto = v(function, "appAuto", 0) != 0;
        builder.gDouble = v(function, "gDouble", 0);
        builder.gLong = v(function, "gLong", 0);
        builder.gSwipe = v(function, "gSwipe", 0);
        builder.rtl = v(function, "rtl", builder.tl);
        builder.rtr = v(function, "rtr", builder.tr);
        builder.rbr = v(function, "rbr", builder.br);
        builder.rbl = v(function, "rbl", builder.bl);
        return builder.build();
    }

    private static int v(Function<String, Integer> function, String str, int i) {
        Integer numApply = function.apply(str);
        return numApply == null ? i : numApply.intValue();
    }

    public static int clamp(int i, int i2, int i3) {
        return Math.max(i2, Math.min(i3, i));
    }

    private static int lum(int i) {
        return (((i >> 16) & 255) * 299) + (((i >> 8) & 255) * 587) + ((i & 255) * 114);
    }

    public boolean darkIcons() {
        return (this.split ? (lum(this.color) + lum(this.rColor)) / 2 : lum(this.color)) > 155000;
    }

    public int argb() {
        return (((this.opacity * 255) / 100) << 24) | this.color;
    }

    public int rightArgb() {
        return (((this.rOpacity * 255) / 100) << 24) | this.rColor;
    }

    public int px(int i, float f) {
        return Math.round(i * f);
    }

    public int top(int i, float f) {
        return Math.max(0, i) + px(this.gap, f);
    }

    public int total(int i, float f) {
        return top(i, f) + px(this.height + 4, f);
    }

    public int dockTop(float f) {
        return px(this.gap, f);
    }

    public int dockTotal(int i, float f) {
        return Math.max(Math.max(0, i), px(this.gap, f) + px(this.height + 4, f));
    }

    public int side(int i) {
        return Math.max(0, Math.round((i * (100 - this.width)) / 200.0f));
    }

    public float[] radiiPx(float f) {
        return radii(this.tl, this.tr, this.br, this.bl, f);
    }

    public float[] rightRadiiPx(float f) {
        return radii(this.rtl, this.rtr, this.rbr, this.rbl, f);
    }

    private float[] radii(int i, int i2, int i3, int i4, float f) {
        float fPx = px(this.height, f) / 2.0f;
        float fMin = Math.min(i * f, fPx);
        float fMin2 = Math.min(i2 * f, fPx);
        float fMin3 = Math.min(i3 * f, fPx);
        float fMin4 = Math.min(i4 * f, fPx);
        return new float[]{fMin, fMin, fMin2, fMin2, fMin3, fMin3, fMin4, fMin4};
    }
}
