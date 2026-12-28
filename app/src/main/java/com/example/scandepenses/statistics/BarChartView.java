package com.example.scandepenses.statistics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Graphique en barres dessiné à la main (aucune bibliothèque externe).
 * Usage : barChart.setBars(result.getBars());
 */
public class BarChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();
    private final float density;

    private List<StatsResult.Bar> bars = new ArrayList<>();

    public BarChartView(Context context) {
        this(context, null);
    }

    public BarChartView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BarChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        density = getResources().getDisplayMetrics().density;

        barPaint.setColor(0xFF1FA463);            // vert de la maquette
        barPaint.setStyle(Paint.Style.FILL);

        gridPaint.setColor(0xFFE0E0E0);
        gridPaint.setStrokeWidth(density);

        float textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11,
                getResources().getDisplayMetrics());
        axisTextPaint.setColor(0xFF666666);
        axisTextPaint.setTextSize(textSize);
        axisTextPaint.setTextAlign(Paint.Align.RIGHT);

        labelPaint.setColor(0xFF444444);
        labelPaint.setTextSize(textSize);
        labelPaint.setTextAlign(Paint.Align.CENTER);
    }

    /** Remplace les barres affichées. */
    public void setBars(List<StatsResult.Bar> newBars) {
        this.bars = newBars != null ? newBars : new ArrayList<StatsResult.Bar>();
        invalidate();
    }

    public void setBarColor(int color) {
        barPaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec);
        int h = resolveSize((int) (200 * density), heightMeasureSpec);   // 200 dp par défaut
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float left = 40 * density;                  // place pour les valeurs de l'axe
        float right = getWidth() - 8 * density;
        float top = 8 * density;
        float bottom = getHeight() - 24 * density;  // place pour les étiquettes
        float height = bottom - top;
        if (right <= left || height <= 0) return;

        double max = 0;
        for (StatsResult.Bar b : bars) max = Math.max(max, b.getValue());

        double step = StatsFormat.niceStep(max);
        int lines = Math.max(1, (int) Math.ceil(max / step));
        double axisTop = step * lines;

        // Lignes de repère et valeurs de l'axe vertical
        float textOffset = (axisTextPaint.descent() + axisTextPaint.ascent()) / 2f;
        for (int i = 0; i <= lines; i++) {
            float y = bottom - (float) ((step * i) / axisTop) * height;
            canvas.drawLine(left, y, right, y, gridPaint);
            canvas.drawText(StatsFormat.axisLabel(step * i), left - 6 * density,
                    y - textOffset, axisTextPaint);
        }

        // Barres et étiquettes
        int n = bars.size();
        if (n == 0) return;
        float slot = (right - left) / n;
        float barWidth = slot * 0.55f;
        float radius = 3 * density;
        for (int i = 0; i < n; i++) {
            StatsResult.Bar b = bars.get(i);
            float cx = left + slot * (i + 0.5f);
            float barHeight = (float) (b.getValue() / axisTop) * height;
            if (barHeight > 0) {
                barRect.set(cx - barWidth / 2f, bottom - barHeight, cx + barWidth / 2f, bottom);
                canvas.drawRoundRect(barRect, radius, radius, barPaint);
            }
            canvas.drawText(b.getLabel(), cx, bottom + 16 * density, labelPaint);
        }
    }
}
