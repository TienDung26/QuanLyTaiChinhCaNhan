package com.example.quanlytaichinhcanhan;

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

        //Truyền dữ liệu
        btnThemGiaoDich = findViewById(R.id.btnThemGiaoDich);

        //Truyền tên User

        // Ẩn hiện số tiền

        //Truyền số tiền vào tiền mặt và tiền tài khoản, tổng số tiền = tiền mặt + tiền tk

        // Bấm chuyển đổi tiền giữa các ví

        // Danh sách chi

        // Danh sách thu

        // Xem tất cả ( Ngân sách tháng này )

        // Chi tiết danh mục

        // Xem tất cả ( Giao dịch gần đây )

        // Chi tiết giao dịch gần đây

        // Thêm giao dịch +
        btnThemGiaoDich.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent themgiaodich = new Intent(TrangChu.this,ThemGiaoDich.class);
                startActivity(themgiaodich);
            }
        });

        // Navigation : Danh mục

        // Navigation: Lập kế hoạch


    }
}
