package com.example.studentrecord;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentrecord.ui.admin.StudentDetailActivity;
import com.example.studentrecord.ui.admin.UpdateStudentActivity;
import com.example.studentrecord.ui.shared.StudentAdapter;
import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity implements StudentAdapter.OnStudentClickListener {

    private DatabaseHelper dbHelper;
    private StudentAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvNoResults;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Search Student");
        }

        dbHelper    = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        tvNoResults  = findViewById(R.id.tvNoResults);
        etSearch     = findViewById(R.id.etSearch);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(this, new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Show all on open
        performSearch("");
    }

    private void performSearch(String query) {
        List<Student> results;
        if (query.isEmpty()) {
            results = dbHelper.getAllStudents();
        } else {
            results = dbHelper.searchStudents(query);
        }

        adapter.updateList(results);

        if (results.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvNoResults.setVisibility(View.VISIBLE);
            tvNoResults.setText(query.isEmpty() ? "No students found" : "No results for \"" + query + "\"");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvNoResults.setVisibility(View.GONE);
        }
    }

    @Override
    public void onItemClick(Student student) {
        Intent intent = new Intent(this, StudentDetailActivity.class);
        intent.putExtra("student_id", student.getId());
        startActivity(intent);
    }

    @Override
    public void onEditClick(Student student) {
        Intent intent = new Intent(this, UpdateStudentActivity.class);
        intent.putExtra("student_id", student.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Student student) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Student")
            .setMessage("Are you sure you want to delete \"" + student.getName() + "\"?")
            .setPositiveButton("Delete", (dialog, which) -> {
                dbHelper.deleteStudent(student.getId());
                Toast.makeText(this, "Student Deleted Successfully", Toast.LENGTH_SHORT).show();
                performSearch(etSearch.getText().toString().trim());
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        performSearch(etSearch.getText().toString().trim());
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
