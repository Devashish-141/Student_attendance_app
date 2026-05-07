package com.example.studentrecord.ui.shared;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentrecord.R;
import com.example.studentrecord.Student;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private final Context context;
    private List<Student> studentList;
    private final OnStudentClickListener listener;

    public interface OnStudentClickListener {
        void onEditClick(Student student);
        void onDeleteClick(Student student);
        void onItemClick(Student student);
    }

    public StudentAdapter(Context context, List<Student> studentList, OnStudentClickListener listener) {
        this.context = context;
        this.studentList = studentList;
        this.listener = listener;
    }

    public void updateList(List<Student> newList) {
        this.studentList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.tvName.setText(student.getName());
        holder.tvRollNo.setText(student.getRollNo());
        holder.tvDept.setText(student.getDepartment());
        holder.tvEmail.setText(student.getEmail());

        if (student.getImageUri() != null) {
            holder.ivAvatar.setImageURI(Uri.parse(student.getImageUri()));
        } else {
            holder.ivAvatar.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(student));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(student));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(student));
    }

    @Override
    public int getItemCount() { return studentList.size(); }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRollNo, tvDept, tvEmail;
        ImageView ivAvatar;
        View btnEdit, btnDelete;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName    = itemView.findViewById(R.id.tvStudentName);
            tvRollNo  = itemView.findViewById(R.id.tvRollNo);
            tvDept    = itemView.findViewById(R.id.tvDept);
            tvEmail   = itemView.findViewById(R.id.tvEmail);
            ivAvatar  = itemView.findViewById(R.id.ivStudentAvatar);
            btnEdit   = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
