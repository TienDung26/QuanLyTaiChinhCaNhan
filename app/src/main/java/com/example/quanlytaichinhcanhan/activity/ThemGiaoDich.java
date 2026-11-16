
package com.example.quanlytaichinhcanhan.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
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
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.model.Category;
import com.example.quanlytaichinhcanhan.model.NguoiDung;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ThemGiaoDich extends AppCompatActivity {

    Button btnChiTieu, btnThuNhap, btnLuuGiaoDich;
    EditText edtSoTien, edtGhiChu;
    TextView tvDanhMucDaChon, tvViDaChon, tvNgayGiaoDich;
    ImageView imgChonDanhMuc, imgChonVi, imgChonNgay, btnQuayLai;

    // Chuyển trang chọn ví và danh mục
    ActivityResultLauncher<Intent> launcherChonVi;
    ActivityResultLauncher<Intent> launcherChonDanhMuc;

    String loaiGiaoDich = "Chi tiêu";

    // Lưu ID và tên danh mục được chọn
    long danhMucId = -1;
    String tenDanhMuc = "";

    // Lưu ID ví được chọn
    long viId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.them_giao_dich);

        // Ánh xạ các thành phần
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

        // Nhận danh mục được chọn
        launcherChonDanhMuc = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();

                        if (data != null) {
                            danhMucId = data.getLongExtra(Category.EXTRA_ID, -1);
                            tenDanhMuc = data.getStringExtra("TEN_DANH_MUC");

                            tvDanhMucDaChon.setText(tenDanhMuc);
                        }
                    }
                }
        );

        // Mở trang chọn danh mục
        imgChonDanhMuc.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ThemGiaoDich.this,
                    ChonDanhMuc.class
            );

            if (loaiGiaoDich.equals("Chi tiêu")) {
                intent.putExtra("LOAI_GIAO_DICH", "CHI");
            } else {
                intent.putExtra("LOAI_GIAO_DICH", "THU");
            }

            launcherChonDanhMuc.launch(intent);
        });

        // Nhận ví được chọn
        launcherChonVi = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent intent = result.getData();

                        if (intent != null) {
                            viId = intent.getLongExtra("viId", -1);

                            String tenVi = intent.getStringExtra("tenVi");
                            tvViDaChon.setText(tenVi);
                        }
                    }
                }
        );

        // Mở trang chọn ví
        imgChonVi.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ThemGiaoDich.this,
                    ChonVi.class
            );

            launcherChonVi.launch(intent);
        });

        // Ngày mặc định là hôm nay
        Calendar calendar = Calendar.getInstance();

        String ngayHomNay = String.format(
                Locale.getDefault(),
                "%02d/%02d/%04d",
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR)
        );

        tvNgayGiaoDich.setText(ngayHomNay);

        // Chọn ngày giao dịch
        imgChonNgay.setOnClickListener(v -> {
            int nam = calendar.get(Calendar.YEAR);
            int thang = calendar.get(Calendar.MONTH);
            int ngay = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    ThemGiaoDich.this,
                    (view, year, month, dayOfMonth) -> {
                        String ngayChon = String.format(
                                Locale.getDefault(),
                                "%02d/%02d/%04d",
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

        // Chọn chi tiêu
        btnChiTieu.setOnClickListener(v -> {
            loaiGiaoDich = "Chi tiêu";

            danhMucId = -1;
            tenDanhMuc = "";
            tvDanhMucDaChon.setText("Chọn danh mục");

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

        // Chọn thu nhập
        btnThuNhap.setOnClickListener(v -> {
            loaiGiaoDich = "Thu nhập";

            danhMucId = -1;
            tenDanhMuc = "";
            tvDanhMucDaChon.setText("Chọn danh mục");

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

        // Lưu giao dịch
        btnLuuGiaoDich.setOnClickListener(v -> {

            String soTien = edtSoTien.getText().toString().trim();
            String ghiChu = edtGhiChu.getText().toString().trim();
            String ngayGiaoDich = tvNgayGiaoDich.getText().toString().trim();

            // Kiểm tra số tiền
            if (soTien.isEmpty()) {
                edtSoTien.setError("Vui lòng nhập số tiền!");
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

            // Kiểm tra danh mục
            if (danhMucId == -1) {
                Toast.makeText(this, "Vui lòng chọn danh mục",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Kiểm tra ví
            if (viId == -1) {
                Toast.makeText(this, "Vui lòng chọn ví",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Kiểm tra ngày
            if (ngayGiaoDich.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ngày giao dịch",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Chuyển loại giao dịch sang giá trị lưu trong database
            String loaiDB;

            if (loaiGiaoDich.equals("Chi tiêu")) {
                loaiDB = "CHI";
            } else {
                loaiDB = "THU";
            }

            // Lấy người dùng đang đăng nhập
            NguoiDung user = new SessionManager(this).getUserDetails();

            if (user == null) {
                Toast.makeText(this, "Không tìm thấy người dùng",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Chuyển ngày dd/MM/yyyy thành yyyy-MM-dd
            String ngayLuu;

            try {
                SimpleDateFormat dinhDangCu = new SimpleDateFormat(
                        "dd/MM/yyyy", Locale.getDefault()
                );

                SimpleDateFormat dinhDangMoi = new SimpleDateFormat(
                        "yyyy-MM-dd", Locale.getDefault()
                );

                dinhDangCu.setLenient(false);

                Date date = dinhDangCu.parse(ngayGiaoDich);
                ngayLuu = dinhDangMoi.format(date);

            } catch (Exception e) {
                Toast.makeText(this, "Ngày giao dịch không hợp lệ",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Lưu giao dịch vào database
            DatabaseHelper helper = new DatabaseHelper(this);
            SQLiteDatabase db = helper.getWritableDatabase();

            ContentValues values = new ContentValues();

            values.put("nguoi_dung_id", user.getNguoiDungId());
            values.put("vi_id", viId);
            values.put("danh_muc_id", danhMucId);
            values.put("loai_giao_dich", loaiDB);
            values.put("so_tien", (long) tien);
            values.put("ngay_giao_dich", ngayLuu);
            values.put("ghi_chu", ghiChu);

            long result = db.insert("GIAO_DICH", null, values);

            db.close();
            helper.close();

            // Kiểm tra kết quả lưu
            if (result != -1) {

                Toast.makeText(this, "Lưu giao dịch thành công",
                        Toast.LENGTH_SHORT).show();

                // Báo cho màn hình trước biết đã lưu thành công
                setResult(RESULT_OK);

                // Đóng màn hình thêm giao dịch
                finish();

            } else {
                Toast.makeText(this, "Lưu giao dịch thất bại",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Quay lại
        btnQuayLai.setOnClickListener(v -> finish());
    }
}
