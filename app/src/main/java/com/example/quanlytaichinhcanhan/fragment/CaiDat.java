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
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.activity.DangNhap;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import androidx.appcompat.app.AlertDialog;
import com.example.quanlytaichinhcanhan.activity.SessionManager;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

public class CaiDat extends Fragment {

    ImageButton btnBack;
    TextView tvProfileName, tvProfileEmail, tvAccountInfo, tvWalletInfo;
    Button btnEditProfile, btnLogout;

    // Các mục menu danh sách
    LinearLayout menuAccount, menuWallet, menuSetting1, menuSetting2, menuSetting3, menuInfo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Nạp giao diện XML của trang hồ sơ cá nhân vào Fragment này
        View view = inflater.inflate(R.layout.activity_caidat, container, false);

        addViews(view);
        loadUserData();

        return view;
    }

    private void addViews(View view) {
        // Ánh xạ cácView từ file XML thông qua biến view
        btnBack = view.findViewById(R.id.btnBack);
        // Vì đã chuyển thành Fragment nằm trong BottomNav, nút Back có thể ẩn đi hoặc chuyển về trang chủ
        btnBack.setVisibility(View.GONE);

        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvAccountInfo = view.findViewById(R.id.tvAccountInfo);
        tvWalletInfo = view.findViewById(R.id.tvWalletInfo);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnEditProfile.setOnClickListener(v->{
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new ChinhSuaThongTin())
                    .addToBackStack(null) // Giúp bấm nút Back quay lại được trang cũ
                    .commit();
        });
        btnLogout = view.findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setTitle("Đăng xuất?")
                    .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi tài khoản?")
                    .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Đăng xuất", (dialog, which) -> {
                        new SessionManager(requireContext()).logoutUser();

                        Intent intent = new Intent(requireActivity(), DangNhap.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .show();
        });

        menuAccount = view.findViewById(R.id.menuAccount);
        menuWallet = view.findViewById(R.id.menuWallet);
        menuSetting1 = view.findViewById(R.id.menuSetting1);
        menuSetting2 = view.findViewById(R.id.menuSetting2);
        menuSetting3 = view.findViewById(R.id.menuSetting3);
        SwitchCompat switchDarkMode = view.findViewById(R.id.switchDarkMode);

        SharedPreferences giaoDien = requireContext()
                .getSharedPreferences("GiaoDien", Context.MODE_PRIVATE);

        switchDarkMode.setChecked(giaoDien.getBoolean("cheDoToi", false));

        switchDarkMode.setOnCheckedChangeListener((button, batCheDoToi) -> {
            giaoDien.edit().putBoolean("cheDoToi", batCheDoToi).apply();

            AppCompatDelegate.setDefaultNightMode(
                    batCheDoToi
                            ? AppCompatDelegate.MODE_NIGHT_YES
                            : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        menuSetting3.setOnClickListener(v ->
                switchDarkMode.setChecked(!switchDarkMode.isChecked())
        );
        menuInfo = view.findViewById(R.id.menuInfo);
        menuInfo.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new GioiThieuFragment())
                        .addToBackStack(null)
                        .commit()
        );

        // Đã xóa toàn bộ các biến và ánh xạ navHome, navCategory, ... theo yêu cầu
    }

    private void loadUserData() {
        // Dùng requireContext() để lấy SharedPreferences trong Fragment
        SharedPreferences pref = requireContext().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = pref.getInt("userId", -1);

        if (userId != -1) {
            DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            Cursor cursor = db.rawQuery("SELECT ho_ten, email FROM NGUOI_DUNG WHERE nguoi_dung_id=?", new String[]{String.valueOf(userId)});
            if (cursor.moveToFirst()) {
                String fullName = cursor.getString(cursor.getColumnIndexOrThrow("ho_ten"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                tvProfileName.setText(fullName);
                tvProfileEmail.setText(email);
                tvAccountInfo.setText("Tài khoản : " + email);
            }
            cursor.close();

            Cursor cursor1 = db.rawQuery("SELECT ten_vi FROM VI WHERE nguoi_dung_id=?", new String[]{String.valueOf(userId)});
            if (cursor1.moveToFirst()) {
                String walletName = cursor1.getString(0);
                tvWalletInfo.setText("Ví chính : " + walletName);
            } else {
                tvWalletInfo.setText("Chưa có ví nào");
            }
            cursor1.close();

            db.close();
            dbHelper.close();
        } else {
            tvProfileName.setText("Khách");
            tvProfileEmail.setText("Chưa đăng nhập");
        }
    }
}