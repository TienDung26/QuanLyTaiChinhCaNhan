package com.example.quanlytaichinhcanhan;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;

public class ChiTietGiaoDich extends AppCompatActivity {
    ImageView btnQuayLai;
    Button btnSuaGiaoDich, btnXoaGiaoDich;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chi_tiet_giao_dich);

        //Truyền dữ liệu
        btnQuayLai = findViewById(R.id.btnQuayLai);
        btnSuaGiaoDich = findViewById(R.id.btnSuaGiaoDich);
        btnXoaGiaoDich = findViewById(R.id.btnXoaGiaoDich);

        // Back về trang trước đó do có 2 options
        btnQuayLai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        // Sự kiện sửa + truyền dữ liệu

        // Sự kiện xóa
    }
}
