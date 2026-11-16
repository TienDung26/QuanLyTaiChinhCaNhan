package com.example.quanlytaichinhcanhan.activity;

import android.os.Bundle;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.quanlytaichinhcanhan.model.NguoiDung;
import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.fragment.CaiDat;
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

        NguoiDung user = new SessionManager(this).getUserDetails();
        if (user == null) {
            startActivity(new Intent(this, DangNhap.class));
            finish();
            return;
        }
        getIntent().putExtra("USER_ID", (long) user.getNguoiDungId());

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
                f = new CaiDat();
            } else {
                if (id == R.id.nav_trang_chu) {
                    startActivity(new Intent(HomeActivity.this,TrangChu.class));
                    return true;
                }
                return false;
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, f)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_trang_chu);
        }
    }
}
