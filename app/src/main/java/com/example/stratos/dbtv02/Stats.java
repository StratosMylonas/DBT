package com.example.stratos.dbtv02;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.XAxis.XAxisPosition;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;
import com.github.mikephil.charting.interfaces.datasets.IDataSet;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.List;

public class Stats extends DemoBase {

    private BarChart chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_stats);
        setTitle(getString(R.string.txt_statistics));

        chart = findViewById(R.id.chart1);
        chart.getDescription().setEnabled(false);
        chart.setMaxVisibleValueCount(60);
        chart.setPinchZoom(false);
        chart.setDrawBarShadow(false);
        chart.setDrawGridBackground(false);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        chart.getAxisLeft().setDrawGridLines(false);
        chart.getLegend().setEnabled(false);
        chart.animateY(1500);

        List<MeasurementRecord> rows = new DatabaseHelper(this).getLast24Hours();
        if (rows.isEmpty()) {
            Toast.makeText(this, "No Measurements", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ArrayList<BarEntry> values = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            values.add(new BarEntry(i, rows.get(i).value));
        }
        BarDataSet set = new BarDataSet(values, "Data Set");
        set.setColors(ColorTemplate.VORDIPLOM_COLORS);
        set.setValueTextSize(10f);
        set.setDrawValues(true);
        ArrayList<IBarDataSet> dataSets = new ArrayList<>();
        dataSets.add(set);
        BarData data = new BarData(dataSets);
        chart.setData(data);
        chart.setFitBars(true);
        chart.invalidate();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.bar, menu);
        menu.removeItem(R.id.actionToggleIcons);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (chart.getData() == null) {
            return true;
        }
        int itemId = item.getItemId();
        if (itemId == R.id.actionToggleValues) {
            for (IDataSet set : chart.getData().getDataSets()) {
                set.setDrawValues(!set.isDrawValuesEnabled());
            }
            chart.invalidate();
        } else if (itemId == R.id.actionToggleHighlight) {
            chart.getData().setHighlightEnabled(!chart.getData().isHighlightEnabled());
            chart.invalidate();
        } else if (itemId == R.id.actionTogglePinch) {
            chart.setPinchZoom(!chart.isPinchZoomEnabled());
            chart.invalidate();
        } else if (itemId == R.id.actionToggleAutoScaleMinMax) {
            chart.setAutoScaleMinMaxEnabled(!chart.isAutoScaleMinMaxEnabled());
            chart.notifyDataSetChanged();
        } else if (itemId == R.id.actionToggleBarBorders) {
            for (IBarDataSet set : chart.getData().getDataSets()) {
                ((BarDataSet) set).setBarBorderWidth(set.getBarBorderWidth() == 1.f ? 0.f : 1.f);
            }
            chart.invalidate();
        } else if (itemId == R.id.animateX) {
            chart.animateX(2000);
        } else if (itemId == R.id.animateY) {
            chart.animateY(2000);
        } else if (itemId == R.id.animateXY) {
            chart.animateXY(2000, 2000);
        } else if (itemId == R.id.actionSave) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                saveToGallery();
            } else {
                requestStoragePermission(chart);
            }
        }
        return true;
    }

    @Override
    protected void saveToGallery() {
        saveToGallery(chart, "Statistics");
    }
}
