package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.TextView;
import com.example.quanlytaichinhcanhan.activity.ThemGiaoDich;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.model.NguoiDung;

import java.text.NumberFormat;
import java.util.Locale;

public class TrangChu extends AppCompatActivity {

    FloatingActionButton btnThemGiaoDich;

    TextView tvTongSoDu, tvTienMat, tvNganHang;
    TextView tvTenNguoiDung;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trang_chu);

        // Liên kết giao diện
        btnThemGiaoDich = findViewById(R.id.btnThemGiaoDich);

        tvTongSoDu = findViewById(R.id.tvTongSoDu);
        tvTienMat = findViewById(R.id.tvTienMat);
        tvNganHang = findViewById(R.id.tvNganHang);
        tvTenNguoiDung = findViewById(R.id.tvTenNguoiDung);

        // Lấy dữ liệu từ Database
        loadWalletData();

        // Nút thêm giao dịch
        btnThemGiaoDich.setOnClickListener(v -> {
            Intent themgiaodich = new Intent(
                    TrangChu.this, ThemGiaoDich.class
            );
            startActivity(themgiaodich);
        });
    }

    // Phương thức lấy dữ liệu ví và người dùng
    private void loadWalletData() {

        // Lấy người dùng hiện tại
        NguoiDung user = new SessionManager(this).getUserDetails();

        if (user == null) {
            tvTenNguoiDung.setText("Người dùng");
            return;
        }

        // Hiển thị tên người dùng
        String hoTen = user.getHoTen();

        if (hoTen != null && !hoTen.trim().isEmpty()) {
            tvTenNguoiDung.setText(hoTen);
        } else {
            tvTenNguoiDung.setText("Người dùng");
        }

        int nguoiDungId = user.getNguoiDungId();

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Lấy tổng tiền mặt
        Cursor c1 = db.rawQuery(
                "SELECT COALESCE(SUM(so_du_ban_dau), 0) " +
                        "FROM VI WHERE nguoi_dung_id = ? " +
                        "AND loai_vi = ? AND da_an = 0",
                new String[]{
                        String.valueOf(nguoiDungId), "TIEN_MAT"
                }
        );

        long tienMat = 0;

        if (c1.moveToFirst()) {
            tienMat = c1.getLong(0);
        }
        c1.close();

        // Lấy tổng tiền ngân hàng
        Cursor c2 = db.rawQuery(
                "SELECT COALESCE(SUM(so_du_ban_dau), 0) " +
                        "FROM VI WHERE nguoi_dung_id = ? " +
                        "AND loai_vi = ? AND da_an = 0",
                new String[]{
                        String.valueOf(nguoiDungId), "NGAN_HANG"
                }
        );

        long nganHang = 0;

        if (c2.moveToFirst()) {
            nganHang = c2.getLong(0);
        }
        c2.close();

        // Tính tổng số dư
        long tongSoDu = tienMat + nganHang;

        // Định dạng tiền Việt Nam
        NumberFormat formatter = NumberFormat.getInstance(
                new Locale("vi", "VN")
        );

        // Hiển thị lên giao diện
        tvTienMat.setText(formatter.format(tienMat) + " đ");
        tvNganHang.setText(formatter.format(nganHang) + " đ");
        tvTongSoDu.setText(formatter.format(tongSoDu) + " đ");

        db.close();
        dbHelper.close();
    }
}
