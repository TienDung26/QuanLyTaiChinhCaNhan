package com.example.quanlytaichinhcanhan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class ThemGiaoDich extends AppCompatActivity {
    Button btnChiTieu,btnThuNhap,btnLuuGiaoDich;
    EditText edtSoTien, edtGhiChu;
    TextView tvDanhMucDaChon,tvViDaChon,tvNgayGiaoDich;
    ImageView imgChonDanhMuc,imgChonVi,imgChonNgay;

    // Khoi tao chuyen man
    ActivityResultLauncher<Intent> launcherChonVi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.them_giao_dich);

        // Truyen du lieu
        btnChiTieu = findViewById(R.id.btnChiTieu);
        btnThuNhap = findViewById(R.id.btnThuNhap);
        edtSoTien = findViewById(R.id.edtSoTien);
        tvDanhMucDaChon = findViewById(R.id.tvDanhMucDaChon);
        imgChonDanhMuc = findViewById(R.id.imgChonDanhMuc);
        tvViDaChon = findViewById(R.id.tvViDaChon);
        imgChonVi = findViewById(R.id.imgChonVi);
        tvNgayGiaoDich = findViewById(R.id.tvNgayGiaoDich);
        imgChonNgay = findViewById(R.id.imgChonNgay);
        edtGhiChu = findViewById(R. id.edtGhiChu);
        btnLuuGiaoDich = findViewById(R.id.btnLuuGiaoDich);


        // Neu bam vao chi tieu hien xanh so tien nhap vao la -, bam vao thu nhap thi thu nhap hien xanh
        // Kiem tra du lieu
        // Danh muc so ra tat ca cac danh muc hien co
        // Chon vi va chuyen sang trang chon vi
        launcherChonVi = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result ->{
            if(result.getResultCode()== RESULT_OK){
                Intent intent = result.getData();
                String tenVi = intent.getStringExtra("ten");
                tvViDaChon.setText(tenVi);
            }
        });
        imgChonVi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ThemGiaoDich.this, ChonVi.class);
                launcherChonVi.launch(intent);
            }
        });
        // Ngay default la today co the chon
        // Hien thi du lieu da nhap
        // Them du lieu vao database
        // Thong bao thanh cong va quay ve man hinh chinh
        //Su kien button
        btnLuuGiaoDich.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
            // Neu bam vao chi tieu hien xanh so tien nhap vao la -, bam vao thu nhap thi thu nhap hien xanh
            // Kiem tra du lieu
            // Danh muc so ra tat ca cac danh muc hien co
            // Chon vi va chuyen sang trang chon vi
            // Ngay default la today co the chon
            // Hien thi du lieu da nhap
            // Them du lieu vao database
            // Thong bao thanh cong va quay ve man hinh chinh
    }
}
