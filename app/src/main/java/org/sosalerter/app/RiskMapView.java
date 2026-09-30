package org.sosalerter.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import org.sosalerter.app.util.CrimeHotspot;
import org.sosalerter.app.util.CrimeHotspotData;
import org.sosalerter.app.util.RiskAssessment;

import java.util.List;
import java.util.Locale;

/**
 * Offline risk-map visualization for the bundled NCRB city-level dataset.
 * The view auto-fits all available cities so it remains useful even when the
 * current GPS position is far away from the nearest city record.
 */
public class RiskMapView extends View {
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint panelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint highPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mediumPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint userPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint smallTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private double userLat = 17.3850;
    private double userLng = 78.4867;
    private boolean hasUserLocation = false;
    private final List<CrimeHotspot> hotspots = CrimeHotspotData.getHotspots();

    public RiskMapView(Context context) { super(context); init(); }
    public RiskMapView(Context context, AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        gridPaint.setColor(0x224A5568);
        gridPaint.setStrokeWidth(1f);
        panelPaint.setColor(0xEE111827);
        highPaint.setColor(0xFFEF4444);
        mediumPaint.setColor(0xFFF59E0B);
        lowPaint.setColor(0xFF22C55E);
        userPaint.setColor(0xFF38BDF8);
        textPaint.setColor(0xFFFFFFFF);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        smallTextPaint.setColor(0xFFD1D5DB);
        setBackgroundColor(0xFF0B0F19);
    }

    public void setUserLocation(double latitude, double longitude) {
        userLat = latitude;
        userLng = longitude;
        hasUserLocation = true;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        canvas.drawColor(0xFF0B0F19);

        // Fixed India-region bounds keep the 19 NCRB city points visible together.
        double minLat = 8.0, maxLat = 30.5, minLng = 68.0, maxLng = 90.5;
        double padX = 36, padY = 50;
        double mapW = Math.max(1, w - padX * 2);
        double mapH = Math.max(1, h - 135 - padY);

        // Grid
        for (int i = 0; i <= 8; i++) {
            float x = (float) (padX + mapW * i / 8.0);
            canvas.drawLine(x, (float)padY, x, (float)(padY + mapH), gridPaint);
        }
        for (int i = 0; i <= 6; i++) {
            float y = (float) (padY + mapH * i / 6.0);
            canvas.drawLine((float)padX, y, (float)(padX + mapW), y, gridPaint);
        }

        // Title and source panel.
        panelPaint.setColor(0xDD111827);
        canvas.drawRoundRect(new RectF(12, 10, w - 12, 42), 12, 12, panelPaint);
        textPaint.setTextSize(15);
        canvas.drawText("NCRB 2023 CITY RISK MAP", 24, 31, textPaint);
        smallTextPaint.setTextSize(11);
        canvas.drawText("Historical city-level statistics • not individual incident locations", 24, 58, smallTextPaint);

        // City points.
        for (CrimeHotspot hotspot : hotspots) {
            float x = projectX(hotspot.getLongitude(), minLng, maxLng, padX, mapW);
            float y = projectY(hotspot.getLatitude(), minLat, maxLat, padY, mapH);
            Paint fill = hotspot.getRiskLevel() == RiskAssessment.RiskLevel.HIGH ? highPaint
                    : hotspot.getRiskLevel() == RiskAssessment.RiskLevel.MEDIUM ? mediumPaint : lowPaint;
            fill.setAlpha(70);
            canvas.drawCircle(x, y, hotspot.getRiskLevel() == RiskAssessment.RiskLevel.HIGH ? 22 : 17, fill);
            fill.setAlpha(255);
            canvas.drawCircle(x, y, 5, fill);

            smallTextPaint.setTextSize(9);
            canvas.drawText(shortName(hotspot.getAreaName()), x + 7, y - 6, smallTextPaint);
        }

        // Current user marker.
        if (hasUserLocation) {
            float x = projectX(userLng, minLng, maxLng, padX, mapW);
            float y = projectY(userLat, minLat, maxLat, padY, mapH);
            userPaint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(x, y, 11, userPaint);
            userPaint.setColor(0xFFFFFFFF);
            canvas.drawCircle(x, y, 4, userPaint);
            userPaint.setColor(0xFF38BDF8);
            textPaint.setTextSize(11);
            canvas.drawText("YOU", x + 9, y + 4, textPaint);
        }

        // Legend.
        float legendTop = h - 70;
        panelPaint.setColor(0xEE111827);
        canvas.drawRoundRect(new RectF(12, legendTop, w - 12, h - 10), 14, 14, panelPaint);
        smallTextPaint.setTextSize(11);
        smallTextPaint.setColor(0xFF22C55E); canvas.drawCircle(30, legendTop + 19, 5, smallTextPaint); canvas.drawText("LOW", 42, legendTop + 23, smallTextPaint);
        smallTextPaint.setColor(0xFFF59E0B); canvas.drawCircle(95, legendTop + 19, 5, smallTextPaint); canvas.drawText("MEDIUM", 107, legendTop + 23, smallTextPaint);
        smallTextPaint.setColor(0xFFEF4444); canvas.drawCircle(184, legendTop + 19, 5, smallTextPaint); canvas.drawText("HIGH", 196, legendTop + 23, smallTextPaint);
        smallTextPaint.setColor(0xFFD1D5DB);
        canvas.drawText(String.format(Locale.getDefault(), "%d city records", hotspots.size()), 255, legendTop + 23, smallTextPaint);
        canvas.drawText("Risk bands are app classifications from the bundled NCRB data.", 24, legendTop + 45, smallTextPaint);
    }

    private float projectX(double lng, double minLng, double maxLng, double left, double width) {
        return (float)(left + ((lng - minLng) / (maxLng - minLng)) * width);
    }

    private float projectY(double lat, double minLat, double maxLat, double top, double height) {
        return (float)(top + ((maxLat - lat) / (maxLat - minLat)) * height);
    }

    private String shortName(String name) {
        int idx = name.indexOf('(');
        return idx > 0 ? name.substring(0, idx).trim() : name.replace(" City", "");
    }
}
