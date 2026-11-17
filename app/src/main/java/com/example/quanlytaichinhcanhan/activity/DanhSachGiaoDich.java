
package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.model.NguoiDung;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DanhSachGiaoDich extends AppCompatActivity {

    ImageView btnQuayLai;
    TextView tvTongGiaoDich, tvChuaCoGiaoDich;
    LinearLayout layoutDanhSachGiaoDich;

    DatabaseHelper helper;
    String loaiGiaoDich;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.danh_sach_giao_dich);

        btnQuayLai = findViewById(R.id.btnQuayLai);
        tvTongGiaoDich = findViewById(R.id.tvTongGiaoDich);
        tvChuaCoGiaoDich = findViewById(R.id.tvChuaCoGiaoDich);
        layoutDanhSachGiaoDich = findViewById(R.id.layoutDanhSachGiaoDich);

        loaiGiaoDich = getIntent().getStringExtra("LOAI_GIAO_DICH");

        btnQuayLai.setOnClickListener(v -> finish());

        helper = new DatabaseHelper(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGiaoDich();
    }

    private void loadGiaoDich() {

        NguoiDung user = new SessionManager(this).getUserDetails();

        if (user == null) {
            return;
        }

        SQLiteDatabase db = helper.getReadableDatabase();

        String sql =
                "SELECT g.giao_dich_id, g.so_tien, g.loai_giao_dich, " +
                        "g.ngay_tao, dm.ten_danh_muc, dm.bieu_tuong, " +
                        "CASE " +
                        "WHEN v.loai_vi = 'TIEN_MAT' THEN 'Tiền mặt' " +
                        "WHEN v.loai_vi = 'NGAN_HANG' THEN 'Ngân hàng' " +
                        "ELSE 'Ví khác' " +
                        "END " +
                        "FROM GIAO_DICH g " +
                        "LEFT JOIN DANH_MUC dm ON g.danh_muc_id = dm.danh_muc_id " +
                        "AND g.nguoi_dung_id = dm.nguoi_dung_id " +
                        "LEFT JOIN VI v ON g.vi_id = v.vi_id " +
                        "AND g.nguoi_dung_id = v.nguoi_dung_id " +
                        "WHERE g.nguoi_dung_id = ? ";

        if (loaiGiaoDich != null) {
            sql += "AND g.loai_giao_dich = ? ";
        }

        sql += "ORDER BY g.ngay_tao DESC";

        Cursor cursor;

        if (loaiGiaoDich != null) {
            cursor = db.rawQuery(sql, new String[]{
                    String.valueOf(user.getNguoiDungId()),
                    loaiGiaoDich
            });
        } else {
            cursor = db.rawQuery(sql, new String[]{
                    String.valueOf(user.getNguoiDungId())
            });
        }

        layoutDanhSachGiaoDich.removeAllViews();

        tvTongGiaoDich.setText(cursor.getCount() + " giao dịch");

        if (cursor.getCount() == 0) {
            tvChuaCoGiaoDich.setVisibility(View.VISIBLE);
        } else {
            tvChuaCoGiaoDich.setVisibility(View.GONE);
        }

        while (cursor.moveToNext()) {

            int giaoDichId = cursor.getInt(0);
            long soTien = cursor.getLong(1);
            String loai = cursor.getString(2);
            String ngayTao = cursor.getString(3);
            String tenDanhMuc = cursor.getString(4);
            String bieuTuong = cursor.getString(5);
            String tenVi = cursor.getString(6);

            themGiaoDich(
                    giaoDichId,
                    soTien,
                    loai,
                    ngayTao,
                    tenDanhMuc,
                    bieuTuong,
                    tenVi
            );
        }

        cursor.close();
        db.close();
    }

    private void themGiaoDich(
            int giaoDichId,
            long soTien,
            String loai,
            String ngayTao,
            String tenDanhMuc,
            String bieuTuong,
            String tenVi
    ) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(18), dp(18), dp(18), dp(18));

        // Icon
        TextView tvIcon = new TextView(this);
        tvIcon.setText(bieuTuong == null ? "💰" : bieuTuong);
        tvIcon.setTextSize(24);
        tvIcon.setGravity(Gravity.CENTER);

        row.addView(tvIcon, new LinearLayout.LayoutParams(dp(56), dp(56)));

        // Thông tin giao dịch
        LinearLayout thongTin = new LinearLayout(this);
        thongTin.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams thongTinParams =
                new LinearLayout.LayoutParams(0, -2, 1);

        thongTinParams.setMargins(dp(14), 0, 0, 0);
        row.addView(thongTin, thongTinParams);

        TextView tvTen = new TextView(this);
        tvTen.setText(tenDanhMuc == null ? "Giao dịch" : tenDanhMuc);
        tvTen.setTextSize(17);
        tvTen.setTextColor(Color.BLACK);
        tvTen.setTypeface(null, Typeface.BOLD);
        thongTin.addView(tvTen);

        TextView tvThoiGian = new TextView(this);
        tvThoiGian.setText(ngayTao + " · " + (tenVi == null ? "" : tenVi));
        tvThoiGian.setTextSize(14);
        tvThoiGian.setTextColor(Color.GRAY);
        thongTin.addView(tvThoiGian);

        // Số tiền
        TextView tvTien = new TextView(this);

        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));

        if ("CHI".equals(loai)) {
            tvTien.setText("-" + formatter.format(soTien) + " đ");
            tvTien.setTextColor(Color.RED);
        } else {
            tvTien.setText("+" + formatter.format(soTien) + " đ");
            tvTien.setTextColor(Color.rgb(7, 135, 92));
        }

        tvTien.setTextSize(16);
        tvTien.setTypeface(null, Typeface.BOLD);
        row.addView(tvTien);

        // Thêm dòng vào danh sách
        layoutDanhSachGiaoDich.addView(row);

        // Bấm để mở chi tiết giao dịch
        row.setOnClickListener(v -> {
            Intent intent = new Intent(
                    DanhSachGiaoDich.this,
                    ChiTietGiaoDich.class
            );
            intent.putExtra("GIAO_DICH_ID", giaoDichId);
            startActivity(intent);
        });

        // Đường ngăn cách
        View divider = new View(this);
        divider.setBackgroundColor(Color.LTGRAY);

        layoutDanhSachGiaoDich.addView(divider,
                new LinearLayout.LayoutParams(-1, dp(1)));
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        helper.close();
    }
}
