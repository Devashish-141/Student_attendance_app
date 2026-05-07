package com.example.studentrecord.ui.admin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentrecord.R;
import java.util.ArrayList;
import java.util.List;

public class MediaLibraryFragment extends Fragment {

    private List<MediaFile> files = new ArrayList<>();
    private MediaAdapter adapter;

    private final ActivityResultLauncher<String> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        requireContext().getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}
                    
                    String fileName = "New File_" + (files.size() + 1);
                    String type = requireContext().getContentResolver().getType(uri);
                    String simpleType = (type != null && type.startsWith("image")) ? "image" : "doc";
                    
                    files.add(0, new MediaFile(fileName, simpleType, uri));
                    adapter.notifyItemInserted(0);
                    Toast.makeText(getContext(), "File uploaded successfully!", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_media_library, container, false);

        RecyclerView rvMediaGrid = view.findViewById(R.id.rvMediaGrid);
        int spanCount = calculateSpanCount();
        rvMediaGrid.setLayoutManager(new GridLayoutManager(getContext(), spanCount));

        if (files.isEmpty()) {
            files.add(new MediaFile("syllabus.pdf", "pdf", null));
            files.add(new MediaFile("campus.jpg", "image", null));
            files.add(new MediaFile("lecture_v1.mp4", "video", null));
            files.add(new MediaFile("notes.docx", "doc", null));
            files.add(new MediaFile("profile.png", "image", null));
            files.add(new MediaFile("rules.pdf", "pdf", null));
        }

        adapter = new MediaAdapter(files);
        rvMediaGrid.setAdapter(adapter);

        view.findViewById(R.id.uploadZone).setOnClickListener(v -> filePickerLauncher.launch("*/*"));

        return view;
    }

    private int calculateSpanCount() {
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        float dpWidth = displayMetrics.widthPixels / displayMetrics.density;
        int spanCount = (int) (dpWidth / 120);
        return Math.max(spanCount, 2);
    }

    private static class MediaFile {
        String name;
        String type;
        Uri uri;
        MediaFile(String name, String type, Uri uri) { 
            this.name = name; 
            this.type = type; 
            this.uri = uri;
        }
    }

    private class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.MediaViewHolder> {
        private final List<MediaFile> files;
        MediaAdapter(List<MediaFile> files) { this.files = files; }

        @NonNull
        @Override
        public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_file_preview, parent, false);
            return new MediaViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
            MediaFile file = files.get(position);
            holder.tvFileName.setText(file.name);
            
            if (file.uri != null && "image".equals(file.type)) {
                holder.ivFileType.setImageURI(file.uri);
                holder.ivFileType.setScaleType(ImageView.ScaleType.CENTER_CROP);
            } else {
                int icon = android.R.drawable.ic_menu_agenda;
                if ("image".equals(file.type)) icon = android.R.drawable.ic_menu_gallery;
                else if ("video".equals(file.type)) icon = android.R.drawable.ic_menu_slideshow;
                else if ("pdf".equals(file.type)) icon = android.R.drawable.ic_menu_save;
                
                holder.ivFileType.setImageResource(icon);
                holder.ivFileType.setScaleType(ImageView.ScaleType.CENTER);
            }
        }

        @Override
        public int getItemCount() { return files.size(); }

        class MediaViewHolder extends RecyclerView.ViewHolder {
            TextView tvFileName;
            ImageView ivFileType;
            MediaViewHolder(View itemView) {
                super(itemView);
                tvFileName = itemView.findViewById(R.id.tvFileName);
                ivFileType = itemView.findViewById(R.id.ivFileType);
            }
        }
    }
}
