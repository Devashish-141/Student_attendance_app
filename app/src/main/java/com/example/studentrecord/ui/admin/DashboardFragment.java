package com.example.studentrecord.ui.admin;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import com.example.studentrecord.DatabaseHelper;
import com.example.studentrecord.R;
import com.example.studentrecord.Student;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardFragment extends Fragment {

    private PieChart pieChart;
    private DatabaseHelper dbHelper;
    private TextView tvTotalCount, tvActiveCount, tvInactiveCount, tvDeptCount;
    private LinearLayout recentActivityContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        
        // Initialize views
        tvTotalCount = view.findViewById(R.id.tvTotalCount);
        tvActiveCount = view.findViewById(R.id.tvActiveCount);
        tvInactiveCount = view.findViewById(R.id.tvInactiveCount);
        tvDeptCount = view.findViewById(R.id.tvDeptCount);
        recentActivityContainer = view.findViewById(R.id.recentActivityContainer);
        pieChart = view.findViewById(R.id.pieChart);

        setupPieChart();
        loadDashboardData();
        
        view.findViewById(R.id.btnExportCsv).setOnClickListener(v -> exportToCSV());
        view.findViewById(R.id.btnExportPdf).setOnClickListener(v -> exportToPDF());

        return view;
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(10, 10, 10, 10);
        pieChart.setDragDecelerationFrictionCoef(0.95f);

        // Neat Donut Chart styling
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setTransparentCircleRadius(55f);
        pieChart.setHoleRadius(52f);
        
        pieChart.setDrawCenterText(false);

        pieChart.setRotationAngle(0);
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);
        
        // Disable labels inside slices to keep it neat
        pieChart.setDrawEntryLabels(false);
        
        com.github.mikephil.charting.components.Legend l = pieChart.getLegend();
        l.setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        l.setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
        l.setOrientation(com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
        l.setDrawInside(false);
        l.setYOffset(10f);
        l.setEnabled(true);
        
        pieChart.animateY(1200, com.github.mikephil.charting.animation.Easing.EaseInOutQuad);
    }

    private void loadDashboardData() {
        List<Student> students = dbHelper.getAllStudents();
        Map<String, Integer> departmentCounts = dbHelper.getStudentCountByDepartment();

        tvTotalCount.setText(String.valueOf(students.size()));
        tvActiveCount.setText(String.valueOf(students.size())); 
        tvInactiveCount.setText("0");
        tvDeptCount.setText(String.valueOf(departmentCounts.size()));

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : departmentCounts.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        if (entries.isEmpty()) {
            entries.add(new PieEntry(1, "No Data"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.VORDIPLOM_COLORS);
        dataSet.setSliceSpace(4f);
        dataSet.setSelectionShift(8f);

        PieData data = new PieData(dataSet);
        data.setValueTextSize(11f);
        data.setValueTextColor(Color.DKGRAY);
        data.setValueFormatter(new com.github.mikephil.charting.formatter.PercentFormatter(pieChart));

        pieChart.setData(data);
        pieChart.invalidate();

        loadRecentActivity(students);
    }

    private void loadRecentActivity(List<Student> students) {
        recentActivityContainer.removeAllViews();
        int count = 0;
        for (int i = students.size() - 1; i >= 0 && count < 5; i--) {
            Student s = students.get(i);
            addActivityItem(s.getName(), s.getRollNo(), "Just now");
            count++;
        }
    }

    private void addActivityItem(String name, String detail, String time) {
        View item = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, null);
        TextView text1 = item.findViewById(android.R.id.text1);
        TextView text2 = item.findViewById(android.R.id.text2);
        
        text1.setText(name + " - " + detail);
        text1.setTextColor(getResources().getColor(R.color.text_primary));
        text1.setTextSize(14);
        
        text2.setText(time);
        text2.setTextSize(12);
        
        recentActivityContainer.addView(item);
    }

    private void exportToCSV() {
        List<Student> students = dbHelper.getAllStudents();
        StringBuilder csvData = new StringBuilder();
        csvData.append("ID,Name,Roll No,Course,Department,Contact,Email\n");
        
        for (Student s : students) {
            csvData.append(s.getId()).append(",")
                  .append(s.getName()).append(",")
                  .append(s.getRollNo()).append(",")
                  .append(s.getCourse()).append(",")
                  .append(s.getDepartment()).append(",")
                  .append(s.getContact()).append(",")
                  .append(s.getEmail()).append("\n");
        }

        try {
            File cachePath = new File(requireContext().getCacheDir(), "exports");
            cachePath.mkdirs();
            File file = new File(cachePath, "student_records.csv");
            FileOutputStream stream = new FileOutputStream(file);
            stream.write(csvData.toString().getBytes());
            stream.close();

            shareFile(file, "text/csv");
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Export failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void exportToPDF() {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        
        paint.setTextSize(18f);
        paint.setFakeBoldText(true);
        canvas.drawText("Student Records Report", 50, 50, paint);
        
        paint.setTextSize(12f);
        paint.setFakeBoldText(false);
        int y = 100;
        
        List<Student> students = dbHelper.getAllStudents();
        for (Student s : students) {
            if (y > 800) break; // Simple page limit for now
            String text = s.getRollNo() + " | " + s.getName() + " | " + s.getCourse();
            canvas.drawText(text, 50, y, paint);
            y += 20;
        }
        
        document.finishPage(page);

        try {
            File cachePath = new File(requireContext().getCacheDir(), "exports");
            cachePath.mkdirs();
            File file = new File(cachePath, "student_records.pdf");
            FileOutputStream stream = new FileOutputStream(file);
            document.writeTo(stream);
            document.close();
            stream.close();

            shareFile(file, "application/pdf");
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Export failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareFile(File file, String mimeType) {
        Uri contentUri = FileProvider.getUriForFile(requireContext(), requireContext().getPackageName() + ".fileprovider", file);
        
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, contentUri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, "Export Report"));
    }
}
