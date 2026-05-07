package com.example.studentrecord.ui.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentrecord.DatabaseHelper;
import com.example.studentrecord.Notice;
import com.example.studentrecord.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class NoticeManagementFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private RecyclerView rvNotices;
    private NoticeAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notice_management, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        rvNotices = view.findViewById(R.id.rvNotices);
        rvNotices.setLayoutManager(new LinearLayoutManager(getContext()));

        view.findViewById(R.id.btnAddNotice).setOnClickListener(v -> showAddNoticeDialog());

        loadNotices();
        return view;
    }

    private void loadNotices() {
        List<Notice> notices = dbHelper.getAllNotices();
        adapter = new NoticeAdapter(notices);
        rvNotices.setAdapter(adapter);
    }

    private void showAddNoticeDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_notice, null);
        AlertDialog dialog = new AlertDialog.Builder(requireContext(), R.style.CustomDialogTheme)
                .setView(dialogView)
                .create();

        TextInputEditText etTitle = dialogView.findViewById(R.id.etNoticeTitle);
        TextInputEditText etDesc = dialogView.findViewById(R.id.etNoticeDesc);
        TextInputEditText etDate = dialogView.findViewById(R.id.etNoticeDate);
        AutoCompleteTextView actvCategory = dialogView.findViewById(R.id.actvNoticeCategory);

        String[] categories = {"EXAM", "HOLIDAY", "EVENT", "GENERAL"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, categories);
        actvCategory.setAdapter(catAdapter);
        actvCategory.setText(categories[0], false);

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String category = actvCategory.getText().toString();

            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(date)) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.insertNotice(new Notice(category, title, desc, date));
            loadNotices();
            dialog.dismiss();
        });

        dialog.show();
    }

    private class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {
        private final List<Notice> noticeList;

        NoticeAdapter(List<Notice> list) { this.noticeList = list; }

        @NonNull
        @Override
        public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice, parent, false);
            return new NoticeViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
            Notice notice = noticeList.get(position);
            holder.tvTitle.setText(notice.getTitle());
            holder.tvDate.setText(notice.getDate());
            holder.tvCategory.setText(notice.getCategory());

            if (notice.getDescription() != null && !notice.getDescription().isEmpty()) {
                holder.tvDesc.setText(notice.getDescription());
                holder.tvDesc.setVisibility(View.VISIBLE);
            } else {
                holder.tvDesc.setVisibility(View.GONE);
            }

            int bg = R.color.notice_event_bg;
            int txt = R.color.notice_event_text;

            if ("EXAM".equals(notice.getCategory())) {
                bg = R.color.notice_exam_bg; txt = R.color.notice_exam_text;
            } else if ("HOLIDAY".equals(notice.getCategory())) {
                bg = R.color.notice_holiday_bg; txt = R.color.notice_holiday_text;
            }

            holder.card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), bg));
            holder.tvCategory.setTextColor(ContextCompat.getColor(requireContext(), txt));

            holder.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Delete Notice")
                        .setMessage("Are you sure you want to delete this notice?")
                        .setPositiveButton("Delete", (d, w) -> {
                            dbHelper.deleteNotice(notice.getId());
                            loadNotices();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() { return noticeList.size(); }

        class NoticeViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDate, tvCategory, tvDesc;
            MaterialCardView card;
            NoticeViewHolder(View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvNoticeTitle);
                tvDesc = itemView.findViewById(R.id.tvNoticeDesc);
                tvDate = itemView.findViewById(R.id.tvNoticeDate);
                tvCategory = itemView.findViewById(R.id.tvNoticeCategory);
                card = (MaterialCardView) itemView;
            }
        }
    }
}
