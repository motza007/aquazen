package com.pmdeveloper.aquazen;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

import com.pmdeveloper.aquazen.PuzzleModels.GameState;
import com.pmdeveloper.aquazen.PuzzleModels.Tube;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Canvas View rendering pastel aurora backdrop + interactive frosted glass potion vials.
 */
public class AquaBoardView extends View {

    public interface OnTubeTapListener {
        void onTubeTapped(int index);
    }

    private final boolean dark;
    private GameState gameState;
    private int selectedIdx = -1;
    private int hintFromIdx = -1;
    private int hintToIdx = -1;
    private int paletteIdx = 0;
    private OnTubeTapListener listener;

    private final List<RectF> tubeBounds = new ArrayList<>();
    private final Paint orbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glassBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glassRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint liquidPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public AquaBoardView(Context ctx, boolean dark) {
        super(ctx);
        this.dark = dark;
        glassBgPaint.setColor(dark ? 0x33FFFFFF : 0xB3FFFFFF);
        glassRimPaint.setStyle(Paint.Style.STROKE);
        glassRimPaint.setStrokeWidth(4f);
        glassRimPaint.setColor(dark ? 0x55BAE6FD : 0xFFFFFFFF);

        selectedRimPaint.setStyle(Paint.Style.STROKE);
        selectedRimPaint.setStrokeWidth(6f);
        selectedRimPaint.setColor(0xFF06B6D4);

        hintRimPaint.setStyle(Paint.Style.STROKE);
        hintRimPaint.setStrokeWidth(6f);
        hintRimPaint.setColor(0xFFF59E0B);

        shinePaint.setColor(0x44FFFFFF);
    }

    public void bind(GameState state, int selectedIdx, int hintFrom, int hintTo, int paletteIdx,
                     OnTubeTapListener listener) {
        this.gameState = state;
        this.selectedIdx = selectedIdx;
        this.hintFromIdx = hintFrom;
        this.hintToIdx = hintTo;
        this.paletteIdx = Math.max(0, Math.min(AquaTheme.PALETTES.length - 1, paletteIdx));
        this.listener = listener;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // Ambient 3D orbs behind board
        float r1 = w * 0.45f;
        orbPaint.setShader(new RadialGradient(w * 0.16f, h * 0.22f, r1,
                new int[]{dark ? 0x4406B6D4 : 0x3838BDF8, 0x0006B6D4}, null, Shader.TileMode.CLAMP));
        c.drawCircle(w * 0.16f, h * 0.22f, r1, orbPaint);

        float r2 = w * 0.42f;
        orbPaint.setShader(new RadialGradient(w * 0.85f, h * 0.72f, r2,
                new int[]{dark ? 0x3D8B5CF6 : 0x33A78BFA, 0x008B5CF6}, null, Shader.TileMode.CLAMP));
        c.drawCircle(w * 0.85f, h * 0.72f, r2, orbPaint);

        if (gameState == null || gameState.tubes.isEmpty()) return;

        tubeBounds.clear();
        int count = gameState.tubes.size();
        int row1Count = count <= 5 ? count : (count + 1) / 2;
        int row2Count = count - row1Count;

        float topPad = h * 0.08f;
        float rowGap = h * 0.08f;
        float tubeH = row2Count == 0 ? Math.min(h * 0.64f, w * 0.56f) : (h - topPad * 2f - rowGap) * 0.5f;
        float maxCols = Math.max(row1Count, row2Count);
        float maxTubeW = (w * 0.86f) / Math.max(1f, maxCols * 1.28f);
        float tubeW = Math.min(maxTubeW, tubeH * 0.29f);
        float lipH = tubeW * 0.16f;

        drawRow(c, 0, row1Count, w, row2Count == 0 ? (h - tubeH) * 0.5f : topPad, tubeW, tubeH, lipH);
        if (row2Count > 0) {
            drawRow(c, row1Count, count, w, topPad + tubeH + rowGap, tubeW, tubeH, lipH);
        }
    }

    private void drawRow(Canvas c, int startIdx, int endIdx, float w, float rowY,
                         float tubeW, float tubeH, float lipH) {
        int n = endIdx - startIdx;
        if (n <= 0) return;
        float spacing = Math.min(tubeW * 0.44f, (w - n * tubeW) / (n + 1f));
        float totalW = n * tubeW + (n - 1) * spacing;
        float startX = (w - totalW) * 0.5f;
        int[] palette = AquaTheme.PALETTES[paletteIdx];

        for (int i = 0; i < n; i++) {
            int idx = startIdx + i;
            Tube tube = gameState.tubes.get(idx);
            float lift = (idx == selectedIdx) ? -tubeH * 0.09f : 0f;
            float x = startX + i * (tubeW + spacing);
            float y = rowY + lift;

            RectF body = new RectF(x, y, x + tubeW, y + tubeH);
            tubeBounds.add(new RectF(x - spacing * 0.25f, rowY - 24f, x + tubeW + spacing * 0.25f, rowY + tubeH + 24f));

            float radius = tubeW * 0.45f;
            c.drawRoundRect(body, radius, radius, glassBgPaint);

            // Draw liquid layers bottom-up
            float innerPad = tubeW * 0.10f;
            float usableH = tubeH - innerPad * 2.6f;
            float slotH = usableH / PuzzleModels.TUBE_CAPACITY;
            for (int k = 0; k < tube.layers.size(); k++) {
                int colIdx = Math.abs(tube.layers.get(k)) % palette.length;
                liquidPaint.setColor(palette[colIdx]);
                float lyBot = y + tubeH - innerPad - k * slotH;
                float lyTop = lyBot - slotH + 3f;
                RectF seg = new RectF(x + innerPad, lyTop, x + tubeW - innerPad, lyBot);
                c.drawRoundRect(seg, k == 0 ? radius * 0.72f : 8f, k == 0 ? radius * 0.72f : 8f, liquidPaint);
            }

            // Glass rim + subtle specular highlight
            c.drawRoundRect(new RectF(x + tubeW * 0.18f, y + tubeH * 0.14f, x + tubeW * 0.26f, y + tubeH * 0.80f),
                    6f, 6f, shinePaint);

            Paint rim = glassRimPaint;
            if (idx == selectedIdx) rim = selectedRimPaint;
            else if (idx == hintFromIdx || idx == hintToIdx) rim = hintRimPaint;
            c.drawRoundRect(body, radius, radius, rim);

            // Vial neck lip
            RectF neck = new RectF(x - 6f, y - lipH * 0.45f, x + tubeW + 6f, y + lipH * 0.65f);
            c.drawRoundRect(neck, lipH * 0.5f, lipH * 0.5f, glassBgPaint);
            c.drawRoundRect(neck, lipH * 0.5f, lipH * 0.5f, rim);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (ev.getActionMasked() == MotionEvent.ACTION_UP && listener != null) {
            float x = ev.getX();
            float y = ev.getY();
            for (int i = 0; i < tubeBounds.size(); i++) {
                if (tubeBounds.get(i).contains(x, y)) {
                    listener.onTubeTapped(i);
                    return true;
                }
            }
        }
        return ev.getActionMasked() == MotionEvent.ACTION_DOWN || super.onTouchEvent(ev);
    }
}
