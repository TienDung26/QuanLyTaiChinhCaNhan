package com.example.finance;


import com.example.quanlytaichinhcanhan.R;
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

        //Truyá»n dá»¯ liá»‡u
        btnQuayLai = findViewById(R.id.btnQuayLai);
        btnSuaGiaoDich = findViewById(R.id.btnSuaGiaoDich);
        btnXoaGiaoDich = findViewById(R.id.btnXoaGiaoDich);

        // Back vá» trang trÆ°á»›c Ä‘Ã³ do cÃ³ 2 options
        btnQuayLai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        // Sá»± kiá»‡n sá»­a + truyá»n dá»¯ liá»‡u

        // Sá»± kiá»‡n xÃ³a
    }
}

