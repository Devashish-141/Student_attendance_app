package com.example.studentrecord;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.List;

public class LoginActivity extends AppCompatActivity {

    private Spinner spinnerRole;
    private TextInputEditText etIdentifier;
    private TextInputLayout tilIdentifier;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        spinnerRole = findViewById(R.id.spinnerRole);
        etIdentifier = findViewById(R.id.etIdentifier);
        tilIdentifier = findViewById(R.id.tilIdentifier);
        Button btnLogin = findViewById(R.id.btnLogin);

        String[] roles = {"Admin", "Student"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles);
        spinnerRole.setAdapter(adapter);

        btnLogin.setOnClickListener(v -> performLogin());
    }

    private void performLogin() {
        String role = spinnerRole.getSelectedItem().toString();
        String identifier = etIdentifier.getText() != null ? etIdentifier.getText().toString().trim() : "";

        if (identifier.isEmpty()) {
            tilIdentifier.setError("Identifier is required");
            return;
        }

        if (role.equals("Admin")) {
            if ("admin".equalsIgnoreCase(identifier)) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("USER_ROLE", "ADMIN");
                startActivity(intent);
                finish();
            } else {
                tilIdentifier.setError("Invalid Admin credentials");
            }
        } else {
            List<Student> students = dbHelper.searchStudents(identifier);
            if (!students.isEmpty()) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("USER_ROLE", "STUDENT");
                intent.putExtra("student_id", students.get(0).getId());
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Student record not found", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
