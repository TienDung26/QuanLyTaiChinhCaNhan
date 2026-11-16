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
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

public class HoSo extends Fragment {

    TextView tvDetailName, tvDetailEmail, tvDetailPhone, tvDetailDob, tvDetailPassword;
    Button btnGoToEdit;
    ImageButton btnBackProfile;
    int userId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_hoso, container, false);

        tvDetailName = view.findViewById(R.id.tvDetailName);
        tvDetailEmail = view.findViewById(R.id.tvDetailEmail);
        tvDetailPhone = view.findViewById(R.id.tvDetailPhone);
        tvDetailDob = view.findViewById(R.id.tvDetailDob);
        tvDetailPassword = view.findViewById(R.id.tvDetailPassword);
        btnGoToEdit = view.findViewById(R.id.btnGoToEdit);
        btnBackProfile = view.findViewById(R.id.btnBackProfile);

        SharedPreferences pref = requireContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = pref.getInt("userId", -1);

        btnBackProfile.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        // Bấm nút này sẽ mở sang trang Chỉnh sửa thông tin
        btnGoToEdit.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new ChinhSuaThongTin())
                    .addToBackStack(null)
                    .commit();
        });

        loadUserDetails();

        return view;
    }

    private void loadUserDetails() {
        if (userId == -1) return;

        DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT ho_ten, email, so_dien_thoai, ngay_sinh, mat_khau_hash FROM NGUOI_DUNG WHERE nguoi_dung_id=?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow("ho_ten"));
            String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow("so_dien_thoai"));
            String dob = cursor.getString(cursor.getColumnIndexOrThrow("ngay_sinh"));
            String mk = cursor.getString(cursor.getColumnIndexOrThrow("mat_khau_hash"));
            tvDetailName.setText(name != null && !name.isEmpty() ? name : "Chưa cập nhật");
            tvDetailEmail.setText(email != null ? email : "");
            tvDetailPhone.setText(phone != null && !phone.isEmpty() ? phone : "Chưa cập nhật");
            tvDetailDob.setText(dob != null && !dob.isEmpty() ? dob : "Chưa cập nhật");
            tvDetailPassword.setText(mk != null ? mk : "");
        }
        cursor.close();
        db.close();
        dbHelper.close();
    }
}