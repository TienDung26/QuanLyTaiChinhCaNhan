
package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.view.View;
import android.widget.TextView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.model.NguoiDung;

import java.text.NumberFormat;
import java.util.Locale;

public class TrangChu extends AppCompatActivity {

    FloatingActionButton btnThemGiaoDich;

    CardView cardTongSoDu, cardTongThu, cardTongChi;

    TextView tvTongSoDu, tvTienMat, tvNganHang;
    TextView tvTenNguoiDung, tvTongThu, tvTongChi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trang_chu);

        // Liên kết giao diện
        btnThemGiaoDich = findViewById(R.id.btnThemGiaoDich);

        cardTongSoDu = findViewById(R.id.cardTongSoDu);

        tvTongSoDu = findViewById(R.id.tvTongSoDu);
        tvTienMat = findViewById(R.id.tvTienMat);
        tvNganHang = findViewById(R.id.tvNganHang);
        tvTenNguoiDung = findViewById(R.id.tvTenNguoiDung);

        tvTongThu = findViewById(R.id.tvTongThu);
        tvTongChi = findViewById(R.id.tvTongChi);

        cardTongThu = findViewById(R.id.cardTongThu);
        cardTongChi = findViewById(R.id.cardTongChi);

        // Bấm thẻ tổng số dư để mở trang chuyển tiền
        cardTongSoDu.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TrangChu.this,
                    ChinhSuaSoDu.class
            );
            startActivity(intent);
        });

        // Nút thêm giao dịch
        btnThemGiaoDich.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TrangChu.this,
                    ThemGiaoDich.class
            );
            startActivity(intent);
        });

        // Xem tất cả giao dịch
        TextView tvXemGiaoDich = findViewById(R.id.tvXemGiaoDich);

        tvXemGiaoDich.setOnClickListener(v -> {
            moDanhSachGiaoDich(null);
        });

        // Bấm tổng thu để xem giao dịch thu
        cardTongThu.setOnClickListener(v -> {
            moDanhSachGiaoDich("THU");
        });

        // Bấm tổng chi để xem giao dịch chi
        cardTongChi.setOnClickListener(v -> {
            moDanhSachGiaoDich("CHI");
        });
    }

    // Mở danh sách giao dịch theo loại
    private void moDanhSachGiaoDich(String loai) {

        Intent intent = new Intent(
                TrangChu.this,
                DanhSachGiaoDich.class
        );

        if (loai != null) {
            intent.putExtra("LOAI_GIAO_DICH", loai);
        }

        startActivity(intent);
    }

    // Tự động tải lại dữ liệu khi quay về trang chủ
    @Override
    protected void onResume() {
        super.onResume();

        loadWalletData();
        loadMonthlyTotals();
        loadRecentTransactions();
    }

    // Lấy dữ liệu ví và người dùng
    private void loadWalletData() {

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

        try {
            // Công thức số dư:
            // Số dư ban đầu + Thu - Chi - Chuyển đi + Chuyển đến
            String sql =
                    "SELECT " +
                            "COALESCE(SUM(v.so_du_ban_dau), 0) " +

                            "+ COALESCE((SELECT SUM(g.so_tien) " +
                            "FROM GIAO_DICH g " +
                            "WHERE g.vi_id = v.vi_id " +
                            "AND g.nguoi_dung_id = v.nguoi_dung_id " +
                            "AND g.loai_giao_dich = 'THU'), 0) " +

                            "- COALESCE((SELECT SUM(g.so_tien) " +
                            "FROM GIAO_DICH g " +
                            "WHERE g.vi_id = v.vi_id " +
                            "AND g.nguoi_dung_id = v.nguoi_dung_id " +
                            "AND g.loai_giao_dich = 'CHI'), 0) " +

                            "- COALESCE((SELECT SUM(g.so_tien) " +
                            "FROM GIAO_DICH g " +
                            "WHERE g.vi_id = v.vi_id " +
                            "AND g.nguoi_dung_id = v.nguoi_dung_id " +
                            "AND g.loai_giao_dich = 'CHUYEN'), 0) " +

                            "+ COALESCE((SELECT SUM(g.so_tien) " +
                            "FROM GIAO_DICH g " +
                            "WHERE g.vi_dich_id = v.vi_id " +
                            "AND g.nguoi_dung_id = v.nguoi_dung_id " +
                            "AND g.loai_giao_dich = 'CHUYEN'), 0) " +

                            "FROM VI v " +
                            "WHERE v.nguoi_dung_id = ? " +
                            "AND v.loai_vi = ? " +
                            "AND v.da_an = 0";

            // Lấy số dư tiền mặt
            long tienMat = 0;

            try (Cursor c1 = db.rawQuery(
                    sql,
                    new String[]{
                            String.valueOf(nguoiDungId),
                            "TIEN_MAT"
                    }
            )) {
                if (c1.moveToFirst()) {
                    tienMat = c1.getLong(0);
                }
            }

            // Lấy số dư ngân hàng
            long nganHang = 0;

            try (Cursor c2 = db.rawQuery(
                    sql,
                    new String[]{
                            String.valueOf(nguoiDungId),
                            "NGAN_HANG"
                    }
            )) {
                if (c2.moveToFirst()) {
                    nganHang = c2.getLong(0);
                }
            }

            // Tính tổng số dư
            long tongSoDu = tienMat + nganHang;

            NumberFormat formatter = NumberFormat.getInstance(
                    new Locale("vi", "VN")
            );

            // Hiển thị lên giao diện
            tvTienMat.setText(formatter.format(tienMat) + " đ");
            tvNganHang.setText(formatter.format(nganHang) + " đ");
            tvTongSoDu.setText(formatter.format(tongSoDu) + " đ");

        } finally {
            db.close();
            dbHelper.close();
        }
    }

    // Tính tổng thu và tổng chi trong tháng
    private void loadMonthlyTotals() {

        NguoiDung user = new SessionManager(this).getUserDetails();

        if (user == null) {
            return;
        }

        DatabaseHelper helper = new DatabaseHelper(this);
        SQLiteDatabase db = helper.getReadableDatabase();

        try {
            String sql =
                    "SELECT " +

                            "COALESCE(SUM(CASE " +
                            "WHEN loai_giao_dich = 'THU' " +
                            "THEN so_tien ELSE 0 END), 0), " +

                            "COALESCE(SUM(CASE " +
                            "WHEN loai_giao_dich = 'CHI' " +
                            "THEN so_tien ELSE 0 END), 0) " +

                            "FROM GIAO_DICH " +

                            "WHERE nguoi_dung_id = ? " +

                            "AND strftime('%Y-%m', ngay_giao_dich) = " +
                            "strftime('%Y-%m', 'now', 'localtime')";

            long tongThu = 0;
            long tongChi = 0;

            try (Cursor cursor = db.rawQuery(
                    sql,
                    new String[]{
                            String.valueOf(user.getNguoiDungId())
                    }
            )) {
                if (cursor.moveToFirst()) {
                    tongThu = cursor.getLong(0);
                    tongChi = cursor.getLong(1);
                }
            }

            NumberFormat formatter = NumberFormat.getInstance(
                    new Locale("vi", "VN")
            );

            // Hiển thị tổng thu và tổng chi
            tvTongThu.setText(formatter.format(tongThu) + " đ");
            tvTongChi.setText(formatter.format(tongChi) + " đ");

            // Màu sắc
            tvTongThu.setTextColor(Color.parseColor("#07875C"));
            tvTongChi.setTextColor(Color.parseColor("#E65C5C"));

        } finally {
            db.close();
            helper.close();
        }
    }

    // Hiển thị giao dịch gần đây
    private void loadRecentTransactions() {

        NguoiDung user = new SessionManager(this).getUserDetails();

        if (user == null) {
            return;
        }

        DatabaseHelper helper = new DatabaseHelper(this);
        SQLiteDatabase db = helper.getReadableDatabase();

        try {
            // Ẩn các dòng giao dịch cũ trước khi tải dữ liệu mới
            LinearLayout layout1 = findViewById(R.id.layoutGiaoDich1);
            LinearLayout layout2 = findViewById(R.id.layoutGiaoDich2);

            View divider = findViewById(R.id.dividerGiaoDich);
            TextView tvChuaCo = findViewById(R.id.tvChuaCoGiaoDich);

            layout1.setVisibility(View.GONE);
            layout2.setVisibility(View.GONE);
            divider.setVisibility(View.GONE);
            tvChuaCo.setVisibility(View.VISIBLE);

            // Truy vấn 2 giao dịch mới nhất
            String sql =
                    "SELECT " +
                            "g.giao_dich_id, " +
                            "COALESCE(d.ten_danh_muc, 'Giao dịch'), " +
                            "COALESCE(d.bieu_tuong, '💰'), " +
                            "d.mau_sac, " +

                            "CASE " +
                            "WHEN date(g.ngay_tao, 'localtime') = date('now', 'localtime') " +
                            "THEN 'Hôm nay, ' || strftime('%H:%M', g.ngay_tao, 'localtime') " +

                            "WHEN date(g.ngay_tao, 'localtime') = date('now', 'localtime', '-1 day') " +
                            "THEN 'Hôm qua, ' || strftime('%H:%M', g.ngay_tao, 'localtime') " +

                            "ELSE strftime('%d/%m, %H:%M', g.ngay_tao, 'localtime') " +
                            "END, " +

                            "g.so_tien, " +
                            "g.loai_giao_dich, " +
                            "v.ten_vi " +

                            "FROM GIAO_DICH g " +

                            "LEFT JOIN DANH_MUC d " +
                            "ON g.danh_muc_id = d.danh_muc_id " +
                            "AND g.nguoi_dung_id = d.nguoi_dung_id " +

                            "LEFT JOIN VI v " +
                            "ON g.vi_id = v.vi_id " +
                            "AND g.nguoi_dung_id = v.nguoi_dung_id " +

                            "WHERE g.nguoi_dung_id = ? " +
                            "AND g.loai_giao_dich IN ('THU', 'CHI') " +

                            "ORDER BY g.ngay_tao DESC, g.giao_dich_id DESC " +
                            "LIMIT 2";

            try (Cursor cursor = db.rawQuery(
                    sql,
                    new String[]{
                            String.valueOf(user.getNguoiDungId())
                    }
            )) {

                int viTri = 1;

                NumberFormat formatter = NumberFormat.getInstance(
                        new Locale("vi", "VN")
                );

                while (cursor.moveToNext()) {

                    int giaoDichId = cursor.getInt(0);

                    String tenDanhMuc = cursor.getString(1);
                    String bieuTuong = cursor.getString(2);
                    String mauSac = cursor.getString(3);
                    String thoiGian = cursor.getString(4);

                    long soTien = cursor.getLong(5);
                    String loaiGiaoDich = cursor.getString(6);
                    String tenVi = cursor.getString(7);

                    // Thêm thông tin ví vào thời gian
                    thoiGian = thoiGian + " · " + tenVi;

                    // Định dạng số tiền
                    String tienHienThi;

                    if (loaiGiaoDich.equals("CHI")) {
                        tienHienThi = "-" + formatter.format(soTien) + " đ";
                    } else {
                        tienHienThi = "+" + formatter.format(soTien) + " đ";
                    }

                    // Hiển thị từng giao dịch
                    hienThiGiaoDich(
                            viTri,
                            giaoDichId,
                            bieuTuong,
                            tenDanhMuc,
                            thoiGian,
                            tienHienThi,
                            loaiGiaoDich,
                            mauSac
                    );

                    viTri++;
                }

                // Nếu có giao dịch thì ẩn thông báo chưa có
                if (viTri > 1) {
                    tvChuaCo.setVisibility(View.GONE);
                }

                // Chỉ hiện đường ngăn cách khi có 2 giao dịch
                if (viTri > 2) {
                    divider.setVisibility(View.VISIBLE);
                }
            }

        } finally {
            db.close();
            helper.close();
        }
    }

    // Hiển thị một dòng giao dịch
    private void hienThiGiaoDich(
            int viTri,
            int giaoDichId,
            String bieuTuong,
            String tenDanhMuc,
            String thoiGian,
            String tienHienThi,
            String loaiGiaoDich,
            String mauSac
    ) {

        LinearLayout layout;
        TextView tvIcon;
        TextView tvTen;
        TextView tvThoiGian;
        TextView tvSoTien;

        if (viTri == 1) {

            layout = findViewById(R.id.layoutGiaoDich1);
            tvIcon = findViewById(R.id.tvIconGiaoDich1);
            tvTen = findViewById(R.id.tvTenGiaoDich1);
            tvThoiGian = findViewById(R.id.tvThoiGianGiaoDich1);
            tvSoTien = findViewById(R.id.tvSoTienGiaoDich1);

        } else {

            layout = findViewById(R.id.layoutGiaoDich2);
            tvIcon = findViewById(R.id.tvIconGiaoDich2);
            tvTen = findViewById(R.id.tvTenGiaoDich2);
            tvThoiGian = findViewById(R.id.tvThoiGianGiaoDich2);
            tvSoTien = findViewById(R.id.tvSoTienGiaoDich2);
        }

        // Hiển thị thông tin
        tvIcon.setText(bieuTuong);
        tvTen.setText(tenDanhMuc);
        tvThoiGian.setText(thoiGian);
        tvSoTien.setText(tienHienThi);

        // Màu tiền theo loại giao dịch
        if (loaiGiaoDich.equals("CHI")) {
            tvSoTien.setTextColor(Color.parseColor("#E65C5C"));
        } else {
            tvSoTien.setTextColor(Color.parseColor("#07875C"));
        }

        // Màu icon theo danh mục nếu có
        if (mauSac != null && !mauSac.trim().isEmpty()) {
            try {
                tvIcon.setTextColor(Color.parseColor(mauSac));
            } catch (Exception e) {
                tvIcon.setTextColor(Color.BLACK);
            }
        }

        layout.setVisibility(View.VISIBLE);

        // Bấm vào giao dịch để mở trang chi tiết
        layout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TrangChu.this,
                    ChiTietGiaoDich.class
            );

            intent.putExtra("GIAO_DICH_ID", giaoDichId);
            startActivity(intent);
        });
    }
}
