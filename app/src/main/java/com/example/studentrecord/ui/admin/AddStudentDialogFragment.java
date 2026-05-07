package com.example.studentrecord.ui.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.studentrecord.DatabaseHelper;
import com.example.studentrecord.R;
import com.example.studentrecord.Student;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddStudentDialogFragment extends DialogFragment {

    private TextInputLayout tilName, tilRollNo, tilCourse, tilDepartment, tilContact, tilEmail;
    private TextInputEditText etName, etRollNo, etCourse, etDepartment, etContact, etEmail;
    private AutoCompleteTextView actvStatus;
    private ImageView ivStudentProfile;
    private Uri selectedImageUri, selectedSyllabusUri;
    private DatabaseHelper dbHelper;

    public interface OnStudentAddedListener {
        void onStudentAdded();
    }

    private OnStudentAddedListener listener;

    public void setOnStudentAddedListener(OnStudentAddedListener listener) {
        this.listener = listener;
    }

    private final ActivityResultLauncher<String> profileLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivStudentProfile.setImageURI(uri);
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
                    Toast.makeText(requireContext(), "Syllabus attached", Toast.LENGTH_SHORT).show();
                }
            }
    );

    private void persistUriPermission(Uri uri) {
        try {
            requireContext().getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) {}
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.CustomDialogTheme);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_add_student, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());

        ivStudentProfile = view.findViewById(R.id.ivStudentProfile);
        view.findViewById(R.id.rlImagePicker).setOnClickListener(v -> profileLauncher.launch("image/*"));
        view.findViewById(R.id.btnClose).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnCancel).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btnSave).setOnClickListener(v -> saveStudent());
        view.findViewById(R.id.btnUploadSyllabus).setOnClickListener(v -> syllabusLauncher.launch("*/*"));

        tilName = view.findViewById(R.id.tilName);
        tilRollNo = view.findViewById(R.id.tilRollNo);
        tilCourse = view.findViewById(R.id.tilCourse);
        tilDepartment = view.findViewById(R.id.tilDepartment);
        tilContact = view.findViewById(R.id.tilContact);
        tilEmail = view.findViewById(R.id.tilEmail);

        etName = view.findViewById(R.id.etName);
        etRollNo = view.findViewById(R.id.etRollNo);
        etCourse = view.findViewById(R.id.etCourse);
        etDepartment = view.findViewById(R.id.etDepartment);
        etContact = view.findViewById(R.id.etContact);
        etEmail = view.findViewById(R.id.etEmail);
        actvStatus = view.findViewById(R.id.actvStatus);

        String[] statusOptions = {"Active", "Inactive"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, statusOptions);
        actvStatus.setAdapter(adapter);
        actvStatus.setText(statusOptions[0], false);
    }

    private void saveStudent() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String rollNo = etRollNo.getText() != null ? etRollNo.getText().toString().trim() : "";
        String course = etCourse.getText() != null ? etCourse.getText().toString().trim() : "";
        String department = etDepartment.getText() != null ? etDepartment.getText().toString().trim() : "";
        String contact = etContact.getText() != null ? etContact.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

        if (!validate(name, rollNo, course, department, contact, email)) return;

        if (dbHelper.isRollNoExists(rollNo, -1)) {
            tilRollNo.setError("Roll number already exists");
            return;
        }

        Student student = new Student(name, rollNo, course, department, contact, email, 
                selectedImageUri != null ? selectedImageUri.toString() : null,
                selectedSyllabusUri != null ? selectedSyllabusUri.toString() : null);
        
        long id = dbHelper.insertStudent(student);
        if (id != -1) {
            Toast.makeText(getContext(), "Student added successfully", Toast.LENGTH_SHORT).show();
            if (listener != null) listener.onStudentAdded();
            dismiss();
        } else {
            Toast.makeText(getContext(), "Error adding student", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validate(String name, String roll, String course, String dept, String phone, String email) {
        boolean valid = true;
        if (TextUtils.isEmpty(name)) { tilName.setError("Required"); valid = false; }
        if (TextUtils.isEmpty(roll)) { tilRollNo.setError("Required"); valid = false; }
        if (TextUtils.isEmpty(course)) { tilCourse.setError("Required"); valid = false; }
        if (TextUtils.isEmpty(dept)) { tilDepartment.setError("Required"); valid = false; }
        if (phone.length() != 10) { tilContact.setError("Invalid number"); valid = false; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { tilEmail.setError("Invalid email"); valid = false; }
        return valid;
    }
}
