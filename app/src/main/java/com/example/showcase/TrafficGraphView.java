package com.example.showcase;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TrafficGraphView extends View {

    private final Paint paintDown = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintUp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintGrid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintText = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path pathDown = new Path();
    private final Path pathUp = new Path();

    private final List<Double> downHistory = new ArrayList<>();
    private final List<Double> upHistory = new ArrayList<>();
    private static final int MAX_SAMPLES = 30;

    public TrafficGraphView(Context context) {
        super(context);
        init();
    }

    public TrafficGraphView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public TrafficGraphView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paintDown.setColor(Color.parseColor("#00E676"));
        paintDown.setStrokeWidth(4f);
        paintDown.setStyle(Paint.Style.STROKE);

        paintUp.setColor(Color.parseColor("#00B4D8"));
        paintUp.setStrokeWidth(4f);
        paintUp.setStyle(Paint.Style.STROKE);

        paintGrid.setColor(Color.parseColor("#1A3A5C"));
        paintGrid.setStrokeWidth(1.5f);

        paintText.setColor(Color.parseColor("#78909C"));
        paintText.setTextSize(24f);

        for (int i = 0; i < MAX_SAMPLES; i++) {
            downHistory.add(0.0);
            upHistory.add(0.0);
        }
    }

    public void addSample(double downKbps, double upKbps) {
        if (downHistory.size() >= MAX_SAMPLES) {
            downHistory.remove(0);
        }
        if (upHistory.size() >= MAX_SAMPLES) {
            upHistory.remove(0);
        }
        downHistory.add(downKbps);
        upHistory.add(upKbps);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        double maxSpeed = 100.0;
        for (double d : downHistory) if (d > maxSpeed) maxSpeed = d;
        for (double u : upHistory) if (u > maxSpeed) maxSpeed = u;

        for (int i = 1; i <= 3; i++) {
            float y = height - (height * (i / 4f));
            canvas.drawLine(0, y, width, y, paintGrid);
            double speedVal = maxSpeed * (i / 4.0);
            String label = speedVal >= 1024 ? String.format(Locale.US, "%.1f MB/s", speedVal / 1024.0) : String.format(Locale.US, "%.0f KB/s", speedVal);
            canvas.drawText(label, 10f, y - 6f, paintText);
        }

        float stepX = (float) width / (MAX_SAMPLES - 1);

        pathDown.reset();
        for (int i = 0; i < downHistory.size(); i++) {
            float x = i * stepX;
            float y = (float) (height - (height * 0.85 * (downHistory.get(i) / maxSpeed)));
            if (i == 0) pathDown.moveTo(x, y);
            else pathDown.lineTo(x, y);
        }
        canvas.drawPath(pathDown, paintDown);

        pathUp.reset();
        for (int i = 0; i < upHistory.size(); i++) {
            float x = i * stepX;
            float y = (float) (height - (height * 0.85 * (upHistory.get(i) / maxSpeed)));
            if (i == 0) pathUp.moveTo(x, y);
            else pathUp.lineTo(x, y);
        }
        canvas.drawPath(pathUp, paintUp);
    }
}