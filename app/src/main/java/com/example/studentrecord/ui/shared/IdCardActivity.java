package com.example.studentrecord.ui.shared;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentrecord.DatabaseHelper;
import com.example.studentrecord.R;
import com.example.studentrecord.Student;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class IdCardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_id_card);

        int studentId = getIntent().getIntExtra("student_id", -1);
        if (studentId == -1) { finish(); return; }

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        Student student = dbHelper.getStudentById(studentId);
        if (student == null) { finish(); return; }

        ImageView ivProfile = findViewById(R.id.ivIdProfile);
        ImageView ivQrCode  = findViewById(R.id.ivIdQrCode);
        TextView tvName     = findViewById(R.id.tvIdName);
        TextView tvRollNo   = findViewById(R.id.tvIdRollNo);
        TextView tvCourse   = findViewById(R.id.tvIdCourse);
        TextView tvDept     = findViewById(R.id.tvIdDept);
        Button btnClose     = findViewById(R.id.btnCloseId);

        tvName.setText(student.getName());
        tvRollNo.setText("Roll No: " + student.getRollNo());
        tvCourse.setText("Course: " + student.getCourse());
        tvDept.setText("Dept: " + student.getDepartment());

        if (student.getImageUri() != null) {
            ivProfile.setImageURI(Uri.parse(student.getImageUri()));
        }

        // Generate QR Code based on Roll Number
        generateQrCode(student.getRollNo(), ivQrCode);

        btnClose.setOnClickListener(v -> finish());
    }

    private void generateQrCode(String data, ImageView imageView) {
        QRCodeWriter writer = new QRCodeWriter();
        try {
            BitMatrix bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, 512, 512);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bmp.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            imageView.setImageBitmap(bmp);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }
}
