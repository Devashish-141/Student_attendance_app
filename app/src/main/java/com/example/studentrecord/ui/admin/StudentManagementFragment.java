package com.example.studentrecord.ui.admin;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentrecord.DatabaseHelper;
import com.example.studentrecord.R;
import com.example.studentrecord.Student;
import com.example.studentrecord.ui.shared.StudentAdapter;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentManagementFragment extends Fragment implements StudentAdapter.OnStudentClickListener {

    private DatabaseHelper dbHelper;
    private StudentAdapter adapter;
    private RecyclerView recyclerView;
    private PieChart pieChart;
    private EditText etSearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_student_management, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        recyclerView = view.findViewById(R.id.rvStudents);
        pieChart = view.findViewById(R.id.pieChart);
        etSearch = view.findViewById(R.id.etSearch);

        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        
        view.findViewById(R.id.btnAddStudent).setOnClickListener(v -> {
            AddStudentDialogFragment dialog = new AddStudentDialogFragment();
            dialog.setOnStudentAddedListener(this::loadData);
            dialog.show(getChildFragmentManager(), "AddStudent");
        });

        setupSearch();
        setupPieChart();
        loadData();

        return view;
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStudents(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterStudents(String query) {
        List<Student> filtered = dbHelper.searchStudents(query);
        adapter.updateList(filtered);
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(10, 10, 10, 10);
        
        // Neat Donut Chart styling
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setTransparentCircleRadius(55f);
        pieChart.setHoleRadius(52f);
        
        pieChart.setDrawCenterText(false);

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

    private void loadData() {
        List<Student> list = dbHelper.getAllStudents();
        adapter = new StudentAdapter(getContext(), list, this);
        recyclerView.setAdapter(adapter);

        // Chart Data
        Map<String, Integer> counts = dbHelper.getStudentCountByDepartment();
        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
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
    }

    @Override
    public void onEditClick(Student student) {
        Intent intent = new Intent(getActivity(), UpdateStudentActivity.class);
        intent.putExtra("student_id", student.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Student student) {
        dbHelper.deleteStudent(student.getId());
        loadData();
    }

    @Override
    public void onItemClick(Student student) {
        Intent intent = new Intent(getActivity(), StudentDetailActivity.class);
        intent.putExtra("student_id", student.getId());
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }
}
