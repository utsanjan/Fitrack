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
        this.mChart.setDrawBorders(true);
        this.mChart.setMarker(new CustomMarkerView(this.mChart.getContext(), R.layout.graph_markerview, this.mChart));
        this.mContext = context;
        this.mChart.getLegend().setEnabled(false);
        XAxis xAxis = this.mChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(ColorTemplate.getHoloBlue());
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
        axisLeft.setTextColor(ColorTemplate.getHoloBlue());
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
        if (Utils.getSDKInt() >= 18) {
            lineDataSet.setFillDrawable(ContextCompat.getDrawable(this.mContext, R.drawable.fade_blue));
        } else {
            lineDataSet.setFillColor(ColorTemplate.getHoloBlue());
        }
        lineDataSet.setFillAlpha(100);
        lineDataSet.setColor(this.mContext.getResources().getColor(R.color.toolbar_background));
        lineDataSet.setCircleColor(this.mContext.getResources().getColor(R.color.toolbar_background));
        LineData lineData = new LineData(lineDataSet);
        lineData.setValueFormatter(new IValueFormatter() { // from class: com.easyfitness.graph.Graph.2
            private DecimalFormat mFormat = new DecimalFormat("#.##");

            @Override // com.github.mikephil.charting.formatter.IValueFormatter
            public String getFormattedValue(float f, Entry entry, int i, ViewPortHandler viewPortHandler) {
                return this.mFormat.format(f);
            }
        });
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
}
