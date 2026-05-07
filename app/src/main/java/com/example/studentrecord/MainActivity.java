package com.example.studentrecord;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import com.example.studentrecord.ui.admin.DashboardFragment;
import com.example.studentrecord.ui.admin.MediaLibraryFragment;
import com.example.studentrecord.ui.admin.StudentManagementFragment;
import com.example.studentrecord.ui.admin.NoticeManagementFragment;
import com.example.studentrecord.ui.shared.StudentProfileActivity;
import com.google.android.material.button.MaterialButton;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String userRole = getIntent().getStringExtra("USER_ROLE");

        if ("ADMIN".equals(userRole)) {
            setupAdminUI();
        } else if ("STUDENT".equals(userRole)) {
            setupStudentUI();
        } else {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    private void setupAdminUI() {
        setTheme(R.style.AdminTheme);
        setContentView(R.layout.activity_admin);
        
        drawerLayout = findViewById(R.id.drawer_layout);
        Toolbar toolbar = findViewById(R.id.admin_toolbar);
        setSupportActionBar(toolbar);

        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        setupAdminNavigation();

        if (getSupportFragmentManager().findFragmentById(R.id.admin_fragment_container) == null) {
            showAdminFragment(new DashboardFragment(), "Overview");
        }
    }

    private void setupAdminNavigation() {
        findViewById(R.id.btnNavOverview).setOnClickListener(v -> {
            showAdminFragment(new DashboardFragment(), "Overview");
            drawerLayout.closeDrawer(GravityCompat.START);
        });
        findViewById(R.id.btnNavStudents).setOnClickListener(v -> {
            showAdminFragment(new StudentManagementFragment(), "Student Management");
            drawerLayout.closeDrawer(GravityCompat.START);
        });
        findViewById(R.id.btnNavMedia).setOnClickListener(v -> {
            showAdminFragment(new MediaLibraryFragment(), "Media Library");
            drawerLayout.closeDrawer(GravityCompat.START);
        });
        findViewById(R.id.btnNavNotices).setOnClickListener(v -> {
            showAdminFragment(new NoticeManagementFragment(), "Notice Board");
            drawerLayout.closeDrawer(GravityCompat.START);
        });
        findViewById(R.id.btnNavLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void showAdminFragment(Fragment fragment, String title) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.admin_fragment_container, fragment)
                .commit();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
        updateAdminButtonSelection(title);
    }

    private void updateAdminButtonSelection(String activeTitle) {
        int[] ids = {R.id.btnNavOverview, R.id.btnNavStudents, R.id.btnNavMedia, R.id.btnNavNotices};
        String[] titles = {"Overview", "Student Management", "Media Library", "Notice Board"};
        
        for (int i = 0; i < ids.length; i++) {
            MaterialButton btn = findViewById(ids[i]);
            if (Objects.equals(activeTitle, titles[i])) {
                btn.setAlpha(1.0f);
                btn.setBackgroundColor(getResources().getColor(R.color.primary_dark));
            } else {
                btn.setAlpha(0.7f);
                btn.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            }
        }
    }

    private void setupStudentUI() {
        Intent intent = new Intent(this, StudentProfileActivity.class);
        intent.putExtra("student_id", getIntent().getIntExtra("student_id", -1));
        startActivity(intent);
        finish();
    }
}
