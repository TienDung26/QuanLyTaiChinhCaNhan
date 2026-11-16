package com.example.quanlytaichinhcanhan.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlytaichinhcanhan.R;

import java.util.Calendar;
import java.util.Locale;

public class ThemGiaoDich extends AppCompatActivity {
    Button btnChiTieu,btnThuNhap,btnLuuGiaoDich;
    EditText edtSoTien, edtGhiChu;
    TextView tvDanhMucDaChon,tvViDaChon,tvNgayGiaoDich;
    ImageView imgChonDanhMuc,imgChonVi,imgChonNgay, btnQuayLai;

    // Khoi tao chuyen man
    ActivityResultLauncher<Intent> launcherChonVi;
    String loaiGiaoDich = "Chi tiêu";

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
        edtGhiChu = findViewById(R.id.edtGhiChu);
        btnLuuGiaoDich = findViewById(R.id.btnLuuGiaoDich);
        btnQuayLai = findViewById(R.id.btnQuayLai);

        // Danh muc so ra tat ca cac danh muc hien co
        imgChonDanhMuc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
        // Chon vi va chuyen sang trang chon vi
        launcherChonVi = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result ->{
            if(result.getResultCode()== RESULT_OK){
                Intent intent = result.getData();
                String tenVi = intent.getStringExtra("tenVi");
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
        Calendar calendar = Calendar.getInstance();
        imgChonNgay.setOnClickListener(v -> {

            int nam = calendar.get(Calendar.YEAR);
            int thang = calendar.get(Calendar.MONTH);
            int ngay = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    ThemGiaoDich.this,
                    (view, year, month, dayOfMonth) -> {

                        String ngayChon = String.format(Locale.getDefault(), "%02d/%02d/%04d",
                                dayOfMonth,
                                month + 1,
                                year
                        );

                        tvNgayGiaoDich.setText(ngayChon);
                    },
                    nam, thang, ngay
            );

            dialog.show();
        });

        // Bam chuyen mau
        btnChiTieu.setOnClickListener(v -> {
            loaiGiaoDich = "Chi tiêu";
            btnChiTieu.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.parseColor("#07875C")
                    )
            );
            btnThuNhap.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.LTGRAY
                    )
            );
        });
        btnThuNhap.setOnClickListener(v -> {
            loaiGiaoDich = "Thu nhập";
            btnThuNhap.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.parseColor("#07875C")
                    )
            );
            btnChiTieu.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            android.graphics.Color.LTGRAY
                    )
            );
        });


        //Su kien button
        btnLuuGiaoDich.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Kiem tra du lieu
                String soTien = edtSoTien.getText().toString().trim();
                String danhMuc = tvDanhMucDaChon.getText().toString().trim();
                String vi = tvViDaChon.getText().toString().trim();
                String ngay = tvNgayGiaoDich.getText().toString().trim();
                String ghiChu = edtGhiChu.getText().toString().trim();

                    // Kiem tra so tien
                if (soTien.isEmpty()) {
                    edtSoTien.setError("Vui lòng nhập số tiền !");
                    edtSoTien.requestFocus();
                    return;
                }

                double tien;
                try {
                    tien = Double.parseDouble(soTien);
                } catch (NumberFormatException e) {
                    edtSoTien.setError("Số tiền không hợp lệ");
                    edtSoTien.requestFocus();
                    return;
                }

                if (tien <= 0) {
                    edtSoTien.setError("Số tiền phải lớn hơn 0");
                    edtSoTien.requestFocus();
                    return;
                }

                    // Kiem tra vi
                if (vi.isEmpty()) {
                    Toast.makeText(ThemGiaoDich.this, "Vui lòng chọn ví",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                // Neu bam vao chi tieu hien xanh so tien nhap vao la -, bam vao thu nhap thi thu nhap hien xanh
                if (loaiGiaoDich.equals("Chi tiêu")) {
                    tien = -tien;
                }
                // Them du lieu vao database xu ly giao dich


                // Thong bao thanh cong va quay ve man hinh chinh
                Toast.makeText(ThemGiaoDich.this, "Lưu thành công", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        // Img Back
        btnQuayLai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


    }
}
