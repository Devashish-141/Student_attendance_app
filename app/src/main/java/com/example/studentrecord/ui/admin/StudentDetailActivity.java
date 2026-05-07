package com.example.studentrecord.ui.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.studentrecord.DatabaseHelper;
import com.example.studentrecord.ui.shared.IdCardActivity;
import com.example.studentrecord.R;
import com.example.studentrecord.Student;

public class StudentDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Student Details");
        }

        int studentId = getIntent().getIntExtra("student_id", -1);
        if (studentId == -1) { finish(); return; }

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        Student student = dbHelper.getStudentById(studentId);
        if (student == null) { finish(); return; }

        TextView tvId      = findViewById(R.id.tvDetailId);
        TextView tvName    = findViewById(R.id.tvDetailName);
        TextView tvRollNo  = findViewById(R.id.tvDetailRollNo);
        TextView tvCourse  = findViewById(R.id.tvDetailCourse);
        TextView tvDepartment = findViewById(R.id.tvDetailDepartment);
        TextView tvContact = findViewById(R.id.tvDetailContact);
        TextView tvEmail   = findViewById(R.id.tvDetailEmail);
        ImageView ivProfile = findViewById(R.id.ivDetailProfile);
        TextView tvAvatar   = findViewById(R.id.tvDetailAvatar);
        Button btnViewSyllabus = findViewById(R.id.btnViewSyllabus);
        Button btnViewIdCard   = findViewById(R.id.btnViewIdCard);
        Button btnEdit     = findViewById(R.id.btnEdit);

        tvId.setText(getString(R.string.student_id_format, student.getId()));
        tvName.setText(student.getName());
        tvRollNo.setText(student.getRollNo());
        tvCourse.setText(student.getCourse());
        tvDepartment.setText(student.getDepartment());
        tvContact.setText(student.getContact());
        tvEmail.setText(student.getEmail());

        if (student.getImageUri() != null) {
            ivProfile.setImageURI(Uri.parse(student.getImageUri()));
            ivProfile.setVisibility(View.VISIBLE);
            tvAvatar.setVisibility(View.GONE);
        }

        // Click to Call
        tvContact.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + student.getContact()));
            startActivity(intent);
        });

        // Click to Email
        tvEmail.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:" + student.getEmail()));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Student Record Inquiry");
            try {
                startActivity(Intent.createChooser(intent, "Send Email..."));
            } catch (Exception e) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
            }
        });

        // Click to View Syllabus
        btnViewSyllabus.setOnClickListener(v -> {
            if (student.getSyllabusUri() != null) {
                openSyllabus(student.getSyllabusUri());
            } else {
                Toast.makeText(this, "No syllabus uploaded for this student", Toast.LENGTH_SHORT).show();
            }
        });

        // Click to View ID Card
        btnViewIdCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, IdCardActivity.class);
            intent.putExtra("student_id", studentId);
            startActivity(intent);
        });

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, UpdateStudentActivity.class);
            intent.putExtra("student_id", studentId);
            startActivity(intent);
            finish();
        });
    }

    private void openSyllabus(String uriString) {
        Uri uri = Uri.parse(uriString);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(Intent.createChooser(intent, "View Syllabus"));
        } catch (Exception e) {
            Toast.makeText(this, "No app found to open syllabus", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
