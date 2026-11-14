package com.example.finance;


import com.example.quanlytaichinhcanhan.R;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.Button;
public class TrangChu extends AppCompatActivity {
    Button btnThemGiaoDich;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trang_chu);

        //Truyá»n dá»¯ liá»‡u
        btnThemGiaoDich = findViewById(R.id.btnThemGiaoDich);

        //Truyá»n tÃªn User

        // áº¨n hiá»‡n sá»‘ tiá»n

        // Báº¥m chuyá»ƒn Ä‘á»•i tiá»n giá»¯a cÃ¡c vÃ­

        // Danh sÃ¡ch chi

        // Danh sÃ¡ch thu

        // Xem táº¥t cáº£ ( NgÃ¢n sÃ¡ch thÃ¡ng nÃ y )

        // Chi tiáº¿t danh má»¥c

        // Xem táº¥t cáº£ ( Giao dá»‹ch gáº§n Ä‘Ã¢y )

        // Chi tiáº¿t giao dá»‹ch gáº§n Ä‘Ã¢y

        // ThÃªm giao dá»‹ch +
        btnThemGiaoDich.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent themgiaodich = new Intent(TrangChu.this,ThemGiaoDich.class);
                startActivity(themgiaodich);
            }
        });

        // Navigation : Danh má»¥c

        // Navigation: Láº­p káº¿ hoáº¡ch


    }
}
