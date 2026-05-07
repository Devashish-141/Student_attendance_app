package com.example.studentrecord.ui.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.studentrecord.DatabaseHelper;
import com.example.studentrecord.R;
import com.example.studentrecord.Student;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class UpdateStudentActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilRollNo, tilCourse, tilDepartment, tilContact, tilEmail;
    private TextInputEditText etName, etRollNo, etCourse, etDepartment, etContact, etEmail;
    private ImageView ivUpdateProfile;
    private Uri selectedImageUri, selectedSyllabusUri;
    private DatabaseHelper dbHelper;
    private int studentId;

    private final ActivityResultLauncher<String> profileLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivUpdateProfile.setImageURI(uri);
                    persistUriPermission(uri);
                }
            }
    );

    private final ActivityResultLauncher<String> syllabusLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedSyllabusUri = uri;
                    persistUriPermission(uri);
                    Toast.makeText(this, "Syllabus selected successfully", Toast.LENGTH_SHORT).show();
                }
            }
    );

    private void persistUriPermission(Uri uri) {
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_student);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Update Student");
        }

        dbHelper = new DatabaseHelper(this);
        studentId = getIntent().getIntExtra("student_id", -1);

        ivUpdateProfile = findViewById(R.id.ivUpdateProfile);
        ivUpdateProfile.setOnClickListener(v -> profileLauncher.launch("image/*"));

        tilName    = findViewById(R.id.tilName);
        tilRollNo  = findViewById(R.id.tilRollNo);
        tilCourse  = findViewById(R.id.tilCourse);
        tilDepartment = findViewById(R.id.tilDepartment);
        tilContact = findViewById(R.id.tilContact);
        tilEmail   = findViewById(R.id.tilEmail);

        etName    = findViewById(R.id.etName);
        etRollNo  = findViewById(R.id.etRollNo);
        etCourse  = findViewById(R.id.etCourse);
        etDepartment = findViewById(R.id.etDepartment);
        etContact = findViewById(R.id.etContact);
        etEmail   = findViewById(R.id.etEmail);

        loadStudentData();

        findViewById(R.id.btnUploadSyllabus).setOnClickListener(v -> syllabusLauncher.launch("*/*"));

        Button btnSave   = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);
        btnSave.setOnClickListener(v -> updateStudent());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadStudentData() {
        if (studentId == -1) { finish(); return; }
        Student student = dbHelper.getStudentById(studentId);
        if (student == null) { finish(); return; }
        etName.setText(student.getName());
        etRollNo.setText(student.getRollNo());
        etCourse.setText(student.getCourse());
        etDepartment.setText(student.getDepartment());
        etContact.setText(student.getContact());
        etEmail.setText(student.getEmail());

        if (student.getImageUri() != null) {
            selectedImageUri = Uri.parse(student.getImageUri());
            ivUpdateProfile.setImageURI(selectedImageUri);
        }
        if (student.getSyllabusUri() != null) {
            selectedSyllabusUri = Uri.parse(student.getSyllabusUri());
        }
    }

    private void updateStudent() {
        String name    = etName.getText() != null ? etName.getText().toString().trim() : "";
        String rollNo  = etRollNo.getText() != null ? etRollNo.getText().toString().trim() : "";
        String course  = etCourse.getText() != null ? etCourse.getText().toString().trim() : "";
        String department = etDepartment.getText() != null ? etDepartment.getText().toString().trim() : "";
        String contact = etContact.getText() != null ? etContact.getText().toString().trim() : "";
        String email   = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

        if (!validateInputs(name, rollNo, course, department, contact, email)) return;

        if (dbHelper.isRollNoExists(rollNo, studentId)) {
            tilRollNo.setError("Roll Number already exists for another student");
            return;
        }

        Student student = new Student(studentId, name, rollNo, course, department, contact, email,
                selectedImageUri != null ? selectedImageUri.toString() : null,
                selectedSyllabusUri != null ? selectedSyllabusUri.toString() : null);
        int rows = dbHelper.updateStudent(student);

        if (rows > 0) {
            Toast.makeText(this, "Student Updated Successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs(String name, String rollNo, String course, String department, String contact, String email) {
        boolean valid = true;
        if (TextUtils.isEmpty(name))   { tilName.setError("Full name is required"); valid = false; } else tilName.setError(null);
        if (TextUtils.isEmpty(rollNo)) { tilRollNo.setError("Roll number is required"); valid = false; } else tilRollNo.setError(null);
        if (TextUtils.isEmpty(course)) { tilCourse.setError("Course is required"); valid = false; } else tilCourse.setError(null);
        if (TextUtils.isEmpty(department)) { tilDepartment.setError("Department is required"); valid = false; } else tilDepartment.setError(null);
        if (TextUtils.isEmpty(contact) || !contact.matches("\\d{10}")) { tilContact.setError("Enter a valid 10-digit number"); valid = false; } else tilContact.setError(null);
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) { tilEmail.setError("Enter a valid email address"); valid = false; } else tilEmail.setError(null);
        return valid;
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
