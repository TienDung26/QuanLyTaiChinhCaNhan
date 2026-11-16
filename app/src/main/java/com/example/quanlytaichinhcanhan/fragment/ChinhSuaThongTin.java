package com.example.quanlytaichinhcanhan.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.ViewTreeOnBackPressedDispatcherOwner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

public class ChinhSuaThongTin extends Fragment {
    EditText edtFullName, edtEmail, edtPhone, edtNgaysinh;
    Button btnSave;
    ImageButton btnBack;
    int userId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_chinhsuathongtin, container, false);

        edtFullName = view.findViewById(R.id.edtFullName);
        edtEmail = view.findViewById(R.id.edtEmail);
        edtPhone = view.findViewById(R.id.edtPhone);
        edtNgaysinh = view.findViewById(R.id.edtNgaysinh);
        btnSave = view.findViewById(R.id.btnSave);
        btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v->{
            // Dùng lệnh này để "quay lại" (pop) Fragment hiện tại ra khỏi màn hình
            requireActivity().getSupportFragmentManager().popBackStack();
        });
        // Lấy userId từ SharedPreferences
        SharedPreferences pref = requireContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = pref.getInt("userId", -1);

        // Load dữ liệu cũ lên form
        loadCurrentData();

        // Xử lý sự kiện bấm Lưu
        btnSave.setOnClickListener(v -> updateUserData());

        return view;
    }

    private void loadCurrentData() {
        if (userId == -1) return;

        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Giả sử bảng NGUOI_DUNG có các cột ho_ten, email, so_dien_thoai
        Cursor cursor = db.rawQuery("SELECT ho_ten, email, so_dien_thoai, ngay_sinh FROM NGUOI_DUNG WHERE nguoi_dung_id=?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow("ho_ten"));
            String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            String ngaysinh ="";
            try{
                ngaysinh = cursor.getString(cursor.getColumnIndexOrThrow("ngay_sinh"));
            }catch (Exception e){
                ngaysinh = "";
            }
            String phone = "";
            try {
                cursor.getString(cursor.getColumnIndexOrThrow("so_dien_thoai"));
            }catch (Exception e){
                phone ="";
            }
            edtFullName.setText(name);
            edtEmail.setText(email);
            edtPhone.setText(phone);
            edtNgaysinh.setText(ngaysinh);
        }
        cursor.close();
        db.close();
        dbHelper.close();
    }

    private void updateUserData() {
        String newName = edtFullName.getText().toString().trim();
        String newEmail = edtEmail.getText().toString().trim();
        String newphone = edtPhone.getText().toString().trim();
        String newNgaysinh = edtNgaysinh.getText().toString().trim();
        if (newName.isEmpty() || newEmail.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        android.content.ContentValues values = new android.content.ContentValues();
        values.put("ho_ten", newName);
        values.put("email", newEmail);
        values.put("so_dien_thoai", newphone);
        values.put("ngay_sinh", newNgaysinh);
        int rows = db.update("NGUOI_DUNG", values, "nguoi_dung_id=?", new String[]{String.valueOf(userId)});
        db.close();
        dbHelper.close();

        if (rows > 0) {
            Toast.makeText(requireContext(), "Cập nhật thông tin thành công!", Toast.LENGTH_SHORT).show();
            // Quay lại màn hình hồ sơ cá nhân sau khi lưu thành công
            requireActivity().getSupportFragmentManager().popBackStack();
        } else {
            Toast.makeText(requireContext(), "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
        }
    }
}
