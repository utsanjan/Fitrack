package com.easyfitness.graph;

import android.content.Context;
import androidx.core.content.ContextCompat;
import com.easyfitness.R;
import com.easyfitness.utils.DateConverter;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;
import com.github.mikephil.charting.formatter.IValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.github.mikephil.charting.utils.EntryXComparator;
import com.github.mikephil.charting.utils.Utils;
import com.github.mikephil.charting.utils.ViewPortHandler;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class Graph {
    private LineChart mChart;
    private String mChartName;
    private Context mContext;

    public enum zoomType {
        ZOOM_ALL,
        ZOOM_YEAR,
        ZOOM_MONTH,
        ZOOM_WEEK
    }

    private android.graphics.Typeface appFont;
    private int axisTextColor;

    public Graph(Context context, LineChart lineChart, String str) {
        this.mChart = null;
        this.mChartName = null;
        this.mContext = null;
        this.mChart = lineChart;
        this.mChartName = str;
        lineChart.setDoubleTapToZoomEnabled(true);
        this.mChart.setHorizontalScrollBarEnabled(true);
        this.mChart.setVerticalScrollBarEnabled(true);
        this.mChart.setAutoScaleMinMaxEnabled(true);
        this.mChart.setDrawBorders(false);
        this.mChart.setNoDataText(context.getString(R.string.chart_empty));
        this.mChart.setNoDataTextColor(themeColor(com.google.android.material.R.attr.colorOnSurfaceVariant));
        this.mChart.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        this.mChart.setGridBackgroundColor(android.graphics.Color.TRANSPARENT);
        final int axisText = themeColor(com.google.android.material.R.attr.colorOnSurfaceVariant);
        final int gridColor = themeColor(com.google.android.material.R.attr.colorOutlineVariant);
        this.axisTextColor = axisText;
        this.mChart.setMarker(new CustomMarkerView(this.mChart.getContext(), R.layout.graph_markerview, this.mChart));
        this.mContext = context;
        this.mChart.getLegend().setEnabled(false);
        // Charts draw their own text: give them the app typeface too.
        android.graphics.Typeface appFont = androidx.core.content.res.ResourcesCompat.getFont(context, R.font.google_sans_flex);
        if (appFont != null) {
            this.mChart.setNoDataTextTypeface(appFont);
            this.mChart.getXAxis().setTypeface(appFont);
            this.mChart.getAxisLeft().setTypeface(appFont);
        }
        this.appFont = appFont;
        XAxis xAxis = this.mChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(axisText);
        xAxis.setGridColor(gridColor);
        xAxis.setAxisLineColor(gridColor);
        xAxis.setDrawAxisLine(true);
        xAxis.setDrawGridLines(true);
        xAxis.setCenterAxisLabels(false);
        xAxis.setGranularity(1.0f);
        xAxis.setValueFormatter(new IAxisValueFormatter() { // from class: com.easyfitness.graph.Graph.1
            private SimpleDateFormat mFormat = new SimpleDateFormat("dd-MMM");

            @Override // com.github.mikephil.charting.formatter.IAxisValueFormatter
            public String getFormattedValue(float f, AxisBase axisBase) {
                this.mFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
                return this.mFormat.format(new Date((long) DateConverter.nbMilliseconds(f)));
            }
        });
        YAxis axisLeft = this.mChart.getAxisLeft();
        axisLeft.setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART);
        axisLeft.setTextColor(axisText);
        axisLeft.setGridColor(gridColor);
        axisLeft.setAxisLineColor(gridColor);
        axisLeft.setDrawGridLines(true);
        axisLeft.setGranularityEnabled(true);
        axisLeft.setGranularity(0.5f);
        axisLeft.resetAxisMinimum();
        this.mChart.getAxisRight().setEnabled(false);
    }

    public void draw(ArrayList<Entry> arrayList) {
        this.mChart.clear();
        if (arrayList.isEmpty()) {
            return;
        }
        Collections.sort(arrayList, new EntryXComparator());
        LineDataSet lineDataSet = new LineDataSet(arrayList, this.mChartName);
        lineDataSet.setLineWidth(3.0f);
        lineDataSet.setCircleRadius(4.0f);
        lineDataSet.setDrawFilled(true);
        int primary = themeColor(androidx.appcompat.R.attr.colorPrimary);
        // Primary-tinted fade under the line (M3 chart style).
        lineDataSet.setFillDrawable(new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{androidx.core.graphics.ColorUtils.setAlphaComponent(primary, 0x66), android.graphics.Color.TRANSPARENT}));
        lineDataSet.setColor(primary);
        lineDataSet.setCircleColor(primary);
        lineDataSet.setCircleColorHole(themeColor(com.google.android.material.R.attr.colorSurfaceContainerLow));
        lineDataSet.setValueTextColor(themeColor(com.google.android.material.R.attr.colorOnSurface));
        if (this.appFont != null) lineDataSet.setValueTypeface(this.appFont);
        lineDataSet.setHighLightColor(themeColor(com.google.android.material.R.attr.colorTertiary));
        LineData lineData = new LineData(lineDataSet);
        // Label a point only where the value changes (and the last point): runs of equal values sit side by side
        // at the same height, so their labels would run into each other.
        final java.util.Set<Entry> labelled = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (int i = 0; i < arrayList.size(); i++) {
            if (i == 0 || i == arrayList.size() - 1 || arrayList.get(i).getY() != arrayList.get(i - 1).getY()) {
                labelled.add(arrayList.get(i));
            }
        }
        lineData.setValueFormatter(new IValueFormatter() { // from class: com.easyfitness.graph.Graph.2
            private DecimalFormat mFormat = new DecimalFormat("#.##");

            @Override // com.github.mikephil.charting.formatter.IValueFormatter
            public String getFormattedValue(float f, Entry entry, int i, ViewPortHandler viewPortHandler) {
                return labelled.contains(entry) ? this.mFormat.format(f) : "";
            }
        });
        lineData.setValueTextSize(11f);
        // One value (or all equal): the auto range would be a meaningless 49.5-51, so show it from 0 with some headroom.
        YAxis y = this.mChart.getAxisLeft();
        float min = lineDataSet.getYMin(), max = lineDataSet.getYMax();
        if (max - min < 0.0001f && min >= 0f) {
            y.setAxisMinimum(0f);
            y.setAxisMaximum(max > 0f ? max * 1.25f : 1f);
        } else {
            y.resetAxisMinimum();
            y.resetAxisMaximum();
            y.setSpaceTop(15f);
            y.setSpaceBottom(15f);
        }
        // Pad the x range so the first and last value labels don't sit on the axis or get clipped.
        float xPad = Math.max((lineDataSet.getXMax() - lineDataSet.getXMin()) * 0.04f, 0.5f);
        this.mChart.getXAxis().setSpaceMin(xPad);
        this.mChart.getXAxis().setSpaceMax(xPad);
        // The caption is set by the caller after construction: theme it here so it is readable in dark mode.
        if (this.mChart.getDescription() != null) {
            this.mChart.getDescription().setTextColor(this.axisTextColor);
        }
        this.mChart.setData(lineData);
        this.mChart.invalidate();
    }

    private String arrayToString(ArrayList<Entry> arrayList) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arrayList.size(); i++) {
            sb.append(arrayList.get(i).getY());
            sb.append(" / ");
            sb.append(arrayList.get(i).getX());
            sb.append("\n");
        }
        return sb.toString();
    }

    public LineChart getLineChart() {
        return this.mChart;
    }

    /* renamed from: com.easyfitness.graph.Graph$3, reason: invalid class name */
    static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] $SwitchMap$com$easyfitness$graph$Graph$zoomType;

        static {
            int[] iArr = new int[zoomType.values().length];
            $SwitchMap$com$easyfitness$graph$Graph$zoomType = iArr;
            try {
                iArr[zoomType.ZOOM_ALL.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$easyfitness$graph$Graph$zoomType[zoomType.ZOOM_WEEK.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$easyfitness$graph$Graph$zoomType[zoomType.ZOOM_MONTH.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$easyfitness$graph$Graph$zoomType[zoomType.ZOOM_YEAR.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    public void setZoom(zoomType zoomtype) {
        int i = AnonymousClass3.$SwitchMap$com$easyfitness$graph$Graph$zoomType[zoomtype.ordinal()];
        if (i == 1) {
            this.mChart.fitScreen();
        } else if (i == 2) {
            this.mChart.fitScreen();
            if (this.mChart.getData() != null) {
                this.mChart.setVisibleXRangeMaximum(7.0f);
                this.mChart.moveViewToX(((LineData) this.mChart.getData()).getXMax() - 6.0f);
            }
        } else if (i == 3) {
            this.mChart.fitScreen();
            if (this.mChart.getData() != null) {
                this.mChart.setVisibleXRangeMaximum(30.0f);
                this.mChart.moveViewToX(((LineData) this.mChart.getData()).getXMax() - 29.0f);
            }
        } else if (i == 4) {
            this.mChart.fitScreen();
            if (this.mChart.getData() != null) {
                this.mChart.setVisibleXRangeMaximum(365.0f);
                this.mChart.moveViewToX(((LineData) this.mChart.getData()).getXMax() - 364.0f);
            }
        }
        this.mChart.invalidate();
    }

    private int themeColor(int attr) {
        return com.google.android.material.color.MaterialColors.getColor(this.mChart, attr);
    }
}
