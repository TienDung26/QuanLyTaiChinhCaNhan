package com.example.quanlytaichinhcanhan.fragment;

import android.content.Context;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

public class DoiMatKhau extends Fragment {

    // Khai báo các ô nhập liệu
    EditText edtOldPassword, edtNewPassword, edtConfirmPassword;
    Button btnSavePassword;
    ImageButton btnBack;
    int userId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_doimatkhau, container, false);

        edtOldPassword = view.findViewById(R.id.edtOldPassword);
        edtNewPassword = view.findViewById(R.id.edtNewPassword);
        edtConfirmPassword = view.findViewById(R.id.edtConfirmPassword);
        btnSavePassword = view.findViewById(R.id.btnSavePassword);
        btnBack = view.findViewById(R.id.btnBack);

        SharedPreferences pref = requireContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = pref.getInt("userId", -1);

        btnBack.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        btnSavePassword.setOnClickListener(v -> handleChangePassword());

        return view;
    }

    private void handleChangePassword() {
        String oldPass = edtOldPassword.getText().toString().trim();
        String newPass = edtNewPassword.getText().toString().trim();
        String confirmPass = edtConfirmPassword.getText().toString().trim();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            Toast.makeText(requireContext(), "Mật khẩu mới không trùng khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userId == -1) {
            Toast.makeText(requireContext(), "Lỗi phiên đăng nhập!", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT mat_khau_hash FROM NGUOI_DUNG WHERE nguoi_dung_id=?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            String currentPassInDB = cursor.getString(cursor.getColumnIndexOrThrow("mat_khau_hash"));
            if (!oldPass.equals(currentPassInDB)) {
                Toast.makeText(requireContext(), "Mật khẩu hiện tại không chính xác!", Toast.LENGTH_SHORT).show();
                cursor.close();
                db.close();
                dbHelper.close();
                return;
            }
        }
        cursor.close();
        db.close();

        // Cập nhật mật khẩu mới xuống SQLite
        SQLiteDatabase writableDb = dbHelper.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put("mat_khau_hash", newPass);

        int rows = writableDb.update("NGUOI_DUNG", values, "nguoi_dung_id=?", new String[]{String.valueOf(userId)});
        writableDb.close();
        dbHelper.close();

        if (rows > 0) {
            Toast.makeText(requireContext(), "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        } else {
            Toast.makeText(requireContext(), "Đổi mật khẩu thất bại!", Toast.LENGTH_SHORT).show();
        }
    }
}
