package com.example.studentrecord.ui.shared;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.studentrecord.DatabaseHelper;
import com.example.studentrecord.LoginActivity;
import com.example.studentrecord.Notice;
import com.example.studentrecord.R;
import com.example.studentrecord.Student;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.List;

public class StudentProfileActivity extends AppCompatActivity {

    private int studentId;
    private DatabaseHelper dbHelper;
    private Student currentStudent;
    private LinearLayout noticeBoardContainer;

    private final ActivityResultLauncher<String> syllabusPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    persistUriPermission(uri);
                    currentStudent.setSyllabusUri(uri.toString());
                    dbHelper.updateStudent(currentStudent);
                    Toast.makeText(this, "Syllabus updated!", Toast.LENGTH_SHORT).show();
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
        setContentView(R.layout.activity_student_profile);

        studentId = getIntent().getIntExtra("student_id", -1);
        if (studentId == -1) { finish(); return; }

        dbHelper = new DatabaseHelper(this);
        currentStudent = dbHelper.getStudentById(studentId);
        if (currentStudent == null) { finish(); return; }

        noticeBoardContainer = findViewById(R.id.noticeBoardContainer);
        
        setupProfileHeader();
        setupAcademicTracker();
        setupNoticeBoard();
        setupDigitalIdCard();

        findViewById(R.id.btnProfileSyllabus).setOnClickListener(v -> {
            if (currentStudent.getSyllabusUri() != null) {
                openSyllabus(currentStudent.getSyllabusUri());
            } else {
                Toast.makeText(this, "No syllabus uploaded yet", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnUploadSyllabus).setOnClickListener(v -> syllabusPickerLauncher.launch("*/*"));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void setupProfileHeader() {
        TextView tvName = findViewById(R.id.tvProfileName);
        TextView tvCourse = findViewById(R.id.tvProfileCourseSub);
        ImageView ivProfile = findViewById(R.id.ivProfileImage);
        TextView tvAvatar = findViewById(R.id.tvProfileAvatar);

        tvName.setText(currentStudent.getName());
        tvCourse.setText(getString(R.string.profile_course_dept_format, currentStudent.getCourse(), currentStudent.getDepartment()));

        if (currentStudent.getImageUri() != null) {
            ivProfile.setImageURI(Uri.parse(currentStudent.getImageUri()));
            ivProfile.setVisibility(View.VISIBLE);
            tvAvatar.setVisibility(View.GONE);
        } else {
            ivProfile.setVisibility(View.GONE);
            tvAvatar.setVisibility(View.VISIBLE);
        }
    }

    private void setupAcademicTracker() {
        LinearProgressIndicator progress = findViewById(R.id.attendanceProgress);
        TextView tvPercent = findViewById(R.id.tvAttendancePercent);
        TextView tvGpa = findViewById(R.id.tvGpaValue);

        int attendance = 85; 
        double gpa = 3.8;

        progress.setProgress(attendance);
        tvPercent.setText(getString(R.string.attendance_label_format, attendance));
        tvGpa.setText(String.valueOf(gpa));
        
        if (gpa >= 3.5) {
            tvGpa.setTextColor(ContextCompat.getColor(this, R.color.success));
        }
    }

    private void setupNoticeBoard() {
        noticeBoardContainer.removeAllViews();
        List<Notice> notices = dbHelper.getAllNotices();
        
        if (notices.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No active notices available");
            tvEmpty.setPadding(16, 16, 16, 16);
            tvEmpty.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            noticeBoardContainer.addView(tvEmpty);
        } else {
            for (Notice notice : notices) {
                addNoticeView(notice);
            }
        }
    }

    private void addNoticeView(Notice notice) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_notice, noticeBoardContainer, false);
        
        MaterialCardView card = (MaterialCardView) view;
        TextView tvCategory = view.findViewById(R.id.tvNoticeCategory);
        TextView tvTitle = view.findViewById(R.id.tvNoticeTitle);
        TextView tvDesc = view.findViewById(R.id.tvNoticeDesc);
        TextView tvDate = view.findViewById(R.id.tvNoticeDate);

        int bg = R.color.notice_event_bg;
        int txt = R.color.notice_event_text;

        if ("EXAM".equals(notice.getCategory())) {
            bg = R.color.notice_exam_bg; txt = R.color.notice_exam_text;
        } else if ("HOLIDAY".equals(notice.getCategory())) {
            bg = R.color.notice_holiday_bg; txt = R.color.notice_holiday_text;
        }

        card.setCardBackgroundColor(ContextCompat.getColor(this, bg));
        tvCategory.setText(notice.getCategory());
        tvCategory.setTextColor(ContextCompat.getColor(this, txt));
        tvTitle.setText(notice.getTitle());

        if (notice.getDescription() != null && !notice.getDescription().isEmpty()) {
            tvDesc.setText(notice.getDescription());
            tvDesc.setVisibility(View.VISIBLE);
        } else {
            tvDesc.setVisibility(View.GONE);
        }

        tvDate.setText(notice.getDate());

        noticeBoardContainer.addView(view);
    }

    private void setupDigitalIdCard() {
        MaterialCardView cardId = findViewById(R.id.cardQuickId);
        ImageView ivIdPreview = findViewById(R.id.ivIdPreview);
        TextView tvIdName = findViewById(R.id.tvIdNamePreview);
        TextView tvIdRoll = findViewById(R.id.tvIdRollPreview);

        tvIdName.setText(currentStudent.getName());
        tvIdRoll.setText(currentStudent.getRollNo());
        
        if (currentStudent.getImageUri() != null) {
            ivIdPreview.setImageURI(Uri.parse(currentStudent.getImageUri()));
        }

        cardId.setOnClickListener(v -> {
            Intent intent = new Intent(this, IdCardActivity.class);
            intent.putExtra("student_id", studentId);
            startActivity(intent);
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
}
