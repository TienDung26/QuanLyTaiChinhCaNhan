
package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.model.NguoiDung;

import java.text.NumberFormat;
import java.util.Locale;

public class ChiTietGiaoDich extends AppCompatActivity {

    ImageView btnQuayLai;
    Button btnSuaGiaoDich, btnXoaGiaoDich;

    TextView tvTenDanhMuc, tvSoTienTong, tvThoiGianTong;
    TextView tvChiTietDanhMuc, tvLoaiGiaoDich;
    TextView tvChiTietSoTien, tvChiTietVi;
    TextView tvChiTietNgay, tvChiTietGhiChu;

    int giaoDichId;
    int nguoiDungId;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chi_tiet_giao_dich);

        // Anh xa
        btnQuayLai = findViewById(R.id.btnQuayLai);
        btnSuaGiaoDich = findViewById(R.id.btnSuaGiaoDich);
        btnXoaGiaoDich = findViewById(R.id.btnXoaGiaoDich);

        tvTenDanhMuc = findViewById(R.id.tvTenDanhMuc);
        tvSoTienTong = findViewById(R.id.tvSoTienTong);
        tvThoiGianTong = findViewById(R.id.tvThoiGianTong);

        tvChiTietDanhMuc = findViewById(R.id.tvChiTietDanhMuc);
        tvLoaiGiaoDich = findViewById(R.id.tvLoaiGiaoDich);
        tvChiTietSoTien = findViewById(R.id.tvChiTietSoTien);
        tvChiTietVi = findViewById(R.id.tvChiTietVi);
        tvChiTietNgay = findViewById(R.id.tvChiTietNgay);
        tvChiTietGhiChu = findViewById(R.id.tvChiTietGhiChu);

        // Nhan ID giao dich
        giaoDichId = getIntent().getIntExtra("GIAO_DICH_ID", -1);

        // Lay nguoi dung dang dang nhap
        SessionManager sessionManager = new SessionManager(this);
        NguoiDung user = sessionManager.getUserDetails();

        if (user == null || giaoDichId == -1) {
            Toast.makeText(this, "Không tìm thấy giao dịch",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        nguoiDungId = user.getNguoiDungId();

        databaseHelper = new DatabaseHelper(this);

        // Quay lai
        btnQuayLai.setOnClickListener(v -> finish());

        // Sua giao dich
        btnSuaGiaoDich.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ChiTietGiaoDich.this,
                    ThemGiaoDich.class
            );

            intent.putExtra("GIAO_DICH_ID", giaoDichId);
            startActivity(intent);
        });

        // Xoa giao dich
        btnXoaGiaoDich.setOnClickListener(v -> xacNhanXoa());
    }

    // Moi lan quay lai thi tai lai thong tin
    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            loadChiTietGiaoDich();
        }
    }

    // Lay thong tin giao dich tu database
    private void loadChiTietGiaoDich() {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        String sql =
                "SELECT g.so_tien, g.loai_giao_dich, " +
                        "g.ngay_giao_dich, g.ghi_chu, " +
                        "dm.ten_danh_muc, v.ten_vi, vd.ten_vi " +
                        "FROM GIAO_DICH g " +
                        "LEFT JOIN DANH_MUC dm ON " +
                        "g.danh_muc_id = dm.danh_muc_id " +
                        "AND g.nguoi_dung_id = dm.nguoi_dung_id " +
                        "LEFT JOIN VI v ON g.vi_id = v.vi_id " +
                        "AND g.nguoi_dung_id = v.nguoi_dung_id " +
                        "LEFT JOIN VI vd ON g.vi_dich_id = vd.vi_id " +
                        "AND g.nguoi_dung_id = vd.nguoi_dung_id " +
                        "WHERE g.giao_dich_id = ? " +
                        "AND g.nguoi_dung_id = ?";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(giaoDichId),
                        String.valueOf(nguoiDungId)
                }
        );

        if (cursor.moveToFirst()) {

            long soTien = cursor.getLong(0);
            String loai = cursor.getString(1);
            String ngay = cursor.getString(2);
            String ghiChu = cursor.getString(3);
            if (ghiChu != null && ghiChu.startsWith("PLAN_GOAL:")) {
                btnSuaGiaoDich.setVisibility(android.view.View.GONE);
                btnXoaGiaoDich.setVisibility(android.view.View.GONE);
            }
            String danhMuc = cursor.getString(4);
            String tenVi = cursor.getString(5);
            String viDich = cursor.getString(6);

            NumberFormat format = NumberFormat.getInstance(
                    new Locale("vi", "VN")
            );

            String soTienText = format.format(soTien) + " đ";

            if ("CHI".equals(loai)) {

                tvTenDanhMuc.setText(
                        danhMuc != null ? danhMuc : "Chi tiêu"
                );
                tvSoTienTong.setText("-" + soTienText);
                tvSoTienTong.setTextColor(Color.rgb(214, 40, 40));

                tvLoaiGiaoDich.setText("Chi tiêu");

            } else if ("THU".equals(loai)) {

                tvTenDanhMuc.setText(
                        danhMuc != null ? danhMuc : "Thu nhập"
                );
                tvSoTienTong.setText("+" + soTienText);
                tvSoTienTong.setTextColor(Color.rgb(7, 135, 92));

                tvLoaiGiaoDich.setText("Thu nhập");

            } else {

                tvTenDanhMuc.setText("Chuyển tiền");
                tvSoTienTong.setText(soTienText);
                tvSoTienTong.setTextColor(Color.rgb(23, 43, 77));

                tvLoaiGiaoDich.setText("Chuyển tiền");
            }

            tvChiTietDanhMuc.setText(
                    danhMuc != null ? danhMuc : "Không có danh mục"
            );

            tvChiTietSoTien.setText(soTienText);

            if ("CHUYEN".equals(loai) && viDich != null) {
                tvChiTietVi.setText(tenVi + " → " + viDich);
            } else {
                tvChiTietVi.setText(
                        tenVi != null ? tenVi : "Không xác định"
                );
            }

            tvThoiGianTong.setText(ngay);
            tvChiTietNgay.setText(ngay);

            tvChiTietGhiChu.setText(
                    ghiChu != null && !ghiChu.trim().isEmpty()
                            ? ghiChu
                            : "Không có ghi chú"
            );

        } else {
            Toast.makeText(this, "Giao dịch không còn tồn tại",
                    Toast.LENGTH_SHORT).show();
            finish();
        }

        cursor.close();
    }

    // Hoi xac nhan truoc khi xoa
    private void xacNhanXoa() {

        new AlertDialog.Builder(this)
                .setTitle("Xóa giao dịch")
                .setMessage("Bạn có chắc chắn muốn xóa giao dịch này không?")
                .setNegativeButton("Hủy", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setPositiveButton("Xóa", (dialog, which) -> {
                    xoaGiaoDich();
                })
                .show();
    }

    // Xoa giao dich trong database
    private void xoaGiaoDich() {

        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        int soDongXoa = db.delete(
                "GIAO_DICH",
                "giao_dich_id = ? AND nguoi_dung_id = ?",
                new String[]{
                        String.valueOf(giaoDichId),
                        String.valueOf(nguoiDungId)
                }
        );

        if (soDongXoa > 0) {
            Toast.makeText(this, "Đã xóa giao dịch",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Không thể xóa giao dịch",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
