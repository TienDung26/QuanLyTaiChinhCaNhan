package com.example.quanlytaichinhcanhan.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.fragment.CategoryListFragment;
import com.example.quanlytaichinhcanhan.fragment.PlaceholderFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.quanlytaichinhcanhan.fragment.ReportFragment;
import com.example.quanlytaichinhcanhan.fragment.PlanFragment;

// Màn hình chính có thanh điều hướng 5 mục
public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // TẠM THỜI: chưa có đăng nhập thật nên nạp dữ liệu mẫu (chỉ nạp khi DB chưa có tài khoản)
        new DatabaseHelper(this).insertSampleData();

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment f;
            if (id == R.id.nav_danh_muc) {
                f = new CategoryListFragment();
            } else if (id == R.id.nav_ke_hoach) {
                f = new PlanFragment();
            } else if (id == R.id.nav_bao_cao) {
                f = new ReportFragment();
            } else if (id == R.id.nav_cai_dat) {
                f = PlaceholderFragment.newInstance("Cài đặt");
            } else {
                f = PlaceholderFragment.newInstance("Trang chủ");
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, f)
                    .commit();
            return true;
        });

        // Lần đầu mở app thì chọn "Trang chủ"
        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_trang_chu);
        }
    }
}
