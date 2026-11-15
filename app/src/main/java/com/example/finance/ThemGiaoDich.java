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

public class ThemGiaoDich extends AppCompatActivity {
    Button btnLuuGiaoDich;
    ImageView btnQuayLai;
    EditText edtSoTien;
    TextView tvDanhMucDaChon, tvViDaChon,tvNgayGiaoDich;
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.them_giao_dich);

            //Truyá»n dá»¯ liá»‡u
            btnQuayLai = findViewById(R.id.btnQuayLai);
            btnLuuGiaoDich = findViewById(R.id.btnLuuGiaoDich);
            edtSoTien = findViewById(R.id.edtSoTien);
            tvDanhMucDaChon = findViewById(R.id.tvDanhMucDaChon);
            tvViDaChon = findViewById(R.id.tvViDaChon);
            tvNgayGiaoDich = findViewById(R.id.tvNgayGiaoDich);
            //Quay vá» main
            btnQuayLai.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
            // LÆ°u giao dá»‹ch vÃ  thÃ´ng bÃ¡o thÃ nh cÃ´ng
            btnLuuGiaoDich.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Kiá»ƒm tra ná»™i dung nháº­p Ä‘Ã£ Ä‘áº§y Ä‘á»§ chÆ°a
                    String soTien = edtSoTien.getText().toString().trim();

                    // Náº¿u chÆ°a Ä‘á»§ thÃ´ng bÃ¡o ná»™i dung nháº­p thiáº¿u

                    // Äá»§ thÃ´ng bÃ¡o thÃ nh cÃ´ng vÃ  thoÃ¡t ra mÃ n hÃ¬nh chÃ­nh
                    Toast.makeText(ThemGiaoDich.this,"ThÃªm thÃ nh cÃ´ng ", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });


        }
    }


