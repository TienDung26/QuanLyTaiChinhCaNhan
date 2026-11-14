package com.example.quanlytaichinhcanhan;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlytaichinhcanhan.activity.DangNhap;
import androidx.appcompat.app.AppCompatDelegate;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        boolean cheDoToi = getSharedPreferences("GiaoDien", MODE_PRIVATE)
                .getBoolean("cheDoToi", false);

        AppCompatDelegate.setDefaultNightMode(
                cheDoToi
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // Chờ 2 giây rồi tự động chuyển sang LoginActivity
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(MainActivity.this, DangNhap.class);
            startActivity(intent);
            finish();
        }, 2000);
    }
}