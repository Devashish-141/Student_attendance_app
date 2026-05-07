package com.example.studentrecord.ui.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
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

public class AddStudentActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilRollNo, tilCourse, tilDepartment, tilContact, tilEmail;
    private TextInputEditText etName, etRollNo, etCourse, etDepartment, etContact, etEmail;
    private ImageView ivStudentProfile;
    private Uri selectedImageUri;
    private DatabaseHelper dbHelper;

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivStudentProfile.setImageURI(uri);
                    // Persist permission if needed (especially for long-term storage access)
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Student");
        }

        dbHelper = new DatabaseHelper(this);

        ivStudentProfile = findViewById(R.id.ivStudentProfile);
        ivStudentProfile.setOnClickListener(v -> galleryLauncher.launch("image/*"));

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

        setupTextWatchers();

        Button btnSubmit = findViewById(R.id.btnSubmit);
        Button btnClear  = findViewById(R.id.btnClear);

        btnSubmit.setOnClickListener(v -> addStudent());
        btnClear.setOnClickListener(v -> clearForm());
    }

    private void setupTextWatchers() {
        etName.addTextChangedListener(new SimpleTextWatcher(tilName));
        etRollNo.addTextChangedListener(new SimpleTextWatcher(tilRollNo));
        etCourse.addTextChangedListener(new SimpleTextWatcher(tilCourse));
        etDepartment.addTextChangedListener(new SimpleTextWatcher(tilDepartment));
        etContact.addTextChangedListener(new SimpleTextWatcher(tilContact));
        etEmail.addTextChangedListener(new SimpleTextWatcher(tilEmail));
    }

    private static class SimpleTextWatcher implements TextWatcher {
        private final TextInputLayout layout;
        public SimpleTextWatcher(TextInputLayout layout) { this.layout = layout; }
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { layout.setError(null); }
        @Override public void afterTextChanged(Editable s) {}
    }

    private void addStudent() {
        String name    = etName.getText() != null ? etName.getText().toString().trim() : "";
        String rollNo  = etRollNo.getText() != null ? etRollNo.getText().toString().trim() : "";
        String course  = etCourse.getText() != null ? etCourse.getText().toString().trim() : "";
        String department = etDepartment.getText() != null ? etDepartment.getText().toString().trim() : "";
        String contact = etContact.getText() != null ? etContact.getText().toString().trim() : "";
        String email   = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

        if (!validateInputs(name, rollNo, course, department, contact, email)) return;

        // Check roll number uniqueness
        if (dbHelper.isRollNoExists(rollNo, -1)) {
            tilRollNo.setError("Roll Number already exists");
            return;
        }

        Student student = new Student(name, rollNo, course, department, contact, email, 
                selectedImageUri != null ? selectedImageUri.toString() : null);
        long result = dbHelper.insertStudent(student);

        if (result != -1) {
            Toast.makeText(this, "Student Added Successfully!", Toast.LENGTH_SHORT).show();
            clearForm();
            finish();
        } else {
            Toast.makeText(this, "Failed to add student. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs(String name, String rollNo, String course, String department, String contact, String email) {
        boolean valid = true;

        if (TextUtils.isEmpty(name)) {
            tilName.setError("Name cannot be empty");
            valid = false;
        }

        if (TextUtils.isEmpty(rollNo)) {
            tilRollNo.setError("Roll number is required");
            valid = false;
        }

        if (TextUtils.isEmpty(course)) {
            tilCourse.setError("Course is required");
            valid = false;
        }

        if (TextUtils.isEmpty(department)) {
            tilDepartment.setError("Department is required");
            valid = false;
        }

        if (contact.length() != 10 || !contact.matches("\\d+")) {
            tilContact.setError("Phone number must be exactly 10 digits");
            valid = false;
        }

        if (!email.contains("@") || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address (must contain @)");
            valid = false;
        }

        return valid;
    }

    private void clearForm() {
        etName.setText("");
        etRollNo.setText("");
        etCourse.setText("");
        etDepartment.setText("");
        etContact.setText("");
        etEmail.setText("");
        ivStudentProfile.setImageResource(R.drawable.circle_bg);
        selectedImageUri = null;
        tilName.setError(null);
        tilRollNo.setError(null);
        tilCourse.setError(null);
        tilDepartment.setError(null);
        tilContact.setError(null);
        tilEmail.setError(null);
        etName.requestFocus();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
