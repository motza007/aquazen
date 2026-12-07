package com.pmdeveloper.aquazen;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class AquaTheme {

    public static final int[][] PALETTES = {
            // 0: Zen Lagoon (Free)
            {0xFF38BDF8, 0xFFA78BFA, 0xFF34D399, 0xFFFB7185, 0xFFFBBF24, 0xFF2DD4BF, 0xFFF472B6, 0xFF818CF8},
            // 1: Sakura Matcha (Pro/Rewarded)
            {0xFFF472B6, 0xFF4ADE80, 0xFFFDE047, 0xFFC084FC, 0xFF60A5FA, 0xFFFB923C, 0xFF2DD4BF, 0xFFE879F9},
            // 2: Sunset Amber (Pro/Rewarded)
            {0xFFF59E0B, 0xFFEF4444, 0xFF8B5CF6, 0xFF06B6D4, 0xFF10B981, 0xFFEC4899, 0xFF6366F1, 0xFF84CC16},
            // 3: Nordic Pearl (Pro/Rewarded)
            {0xFF0EA5E9, 0xFF14B8A6, 0xFF6366F1, 0xFFF43F5E, 0xFFEAB308, 0xFF64748B, 0xFFA855F7, 0xFF22C55E}
    };

    public static final String[] PALETTE_NAMES = {
            "Zen Lagoon", "Sakura Matcha", "Sunset Amber", "Nordic Pearl"
    };

    public final boolean dark;
    public final int surfaceBg;
    public final int frostedCard;
    public final int pillBg;
    public final int rimColor;
    public final int ink;
    public final int muted;
    public final int accentStart;
    public final int accentEnd;
    public final int accentLip;
    public final int neutralStart;
    public final int neutralEnd;
    public final int neutralLip;

    public AquaTheme(boolean dark) {
        this.dark = dark;
        if (dark) {
            surfaceBg = 0xFF07111A;
            frostedCard = 0xD80E1B28;
            pillBg = 0xCC16293C;
            rimColor = 0x29FFFFFF;
            ink = 0xFFF0F9FF;
            muted = 0xFF8FB0C9;
            accentStart = 0xFF06B6D4;
            accentEnd = 0xFF0891B2;
            accentLip = 0xFF0E7490;
            neutralStart = 0xFF192F42;
            neutralEnd = 0xFF112231;
            neutralLip = 0xFF08141F;
        } else {
            surfaceBg = 0xFFEEFAFF;
            frostedCard = 0xDAFFFFFF;
            pillBg = 0xEAFFFFFF;
            rimColor = 0xFFFFFFFF;
            ink = 0xFF0F172A;
            muted = 0xFF475569;
            accentStart = 0xFF06B6D4;
            accentEnd = 0xFF0891B2;
            accentLip = 0xFF0E7490;
            neutralStart = 0xFFFFFFFF;
            neutralEnd = 0xFFE6F6FD;
            neutralLip = 0xFFC1E4F5;
        }
    }

    public static int dp(Context ctx, float dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    public Drawable cardDrawable(Context ctx, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(ctx, radiusDp));
        d.setColor(frostedCard);
        d.setStroke(dp(ctx, 1f), rimColor);
        return d;
    }

    public Drawable satinSlabDrawable(Context ctx, boolean primary, float radiusDp) {
        int r = dp(ctx, radiusDp);
        int lipPx = dp(ctx, 2f);

        GradientDrawable lip = new GradientDrawable();
        lip.setShape(GradientDrawable.RECTANGLE);
        lip.setCornerRadius(r);
        lip.setColor(primary ? accentLip : neutralLip);

        GradientDrawable face = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{primary ? accentStart : neutralStart, primary ? accentEnd : neutralEnd}
        );
        face.setShape(GradientDrawable.RECTANGLE);
        face.setCornerRadius(r);
        face.setStroke(dp(ctx, 0.75f), primary ? 0x33FFFFFF : (dark ? 0x24FFFFFF : 0xCCFFFFFF));

        LayerDrawable layers = new LayerDrawable(new Drawable[]{lip, face});
        layers.setLayerInset(1, 0, 0, 0, lipPx);
        return layers;
    }

    public Drawable pillDrawable(Context ctx, boolean active) {
        if (active) return satinSlabDrawable(ctx, true, 20f);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(ctx, 20f));
        d.setColor(pillBg);
        d.setStroke(dp(ctx, 0.75f), rimColor);
        return d;
    }

    public LinearLayout buildSatinButton(Context ctx, int iconRes, String label, boolean primary) {
        LinearLayout btn = new LinearLayout(ctx);
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(satinSlabDrawable(ctx, primary, 14f));
        int pxH = dp(ctx, 8f);
        int pxV = dp(ctx, 9f);
        btn.setPadding(pxH, pxV, pxH, pxV + dp(ctx, 1.5f));
        btn.setMinimumHeight(dp(ctx, 48f));
        btn.setClickable(true);
        btn.setFocusable(true);

        int fg = primary ? Color.WHITE : ink;
        if (iconRes != 0) {
            ImageView iv = new ImageView(ctx);
            iv.setImageResource(iconRes);
            iv.setColorFilter(fg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(ctx, 16f), dp(ctx, 16f));
            lp.rightMargin = dp(ctx, 5f);
            btn.addView(iv, lp);
        }

        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(fg);
        tv.setTextSize(12.5f);
        tv.setMaxLines(1);
        tv.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        btn.addView(tv);
        return btn;
    }
}
