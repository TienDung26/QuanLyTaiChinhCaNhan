
package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.view.View;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.cardview.widget.CardView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.model.NguoiDung;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;


public class TrangChu extends Fragment {
    private View rootView;

    FloatingActionButton btnThemGiaoDich;

    CardView cardTongSoDu, cardTongThu, cardTongChi;

    TextView tvTongSoDu, tvTienMat, tvNganHang;
    TextView tvTenNguoiDung, tvTongThu, tvTongChi;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.trang_chu, container, false);

        btnThemGiaoDich = rootView.findViewById(R.id.btnThemGiaoDich);
        cardTongSoDu = rootView.findViewById(R.id.cardTongSoDu);

        tvTongSoDu = rootView.findViewById(R.id.tvTongSoDu);
        tvTienMat = rootView.findViewById(R.id.tvTienMat);
        tvNganHang = rootView.findViewById(R.id.tvNganHang);
        tvTenNguoiDung = rootView.findViewById(R.id.tvTenNguoiDung);

        tvTongThu = rootView.findViewById(R.id.tvTongThu);
        tvTongChi = rootView.findViewById(R.id.tvTongChi);

        cardTongThu = rootView.findViewById(R.id.cardTongThu);
        cardTongChi = rootView.findViewById(R.id.cardTongChi);

        cardTongSoDu.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ChinhSuaSoDu.class);
            startActivity(intent);
        });

        btnThemGiaoDich.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ThemGiaoDich.class);
            startActivity(intent);
        });

        TextView tvXemGiaoDich = rootView.findViewById(R.id.tvXemGiaoDich);
        tvXemGiaoDich.setOnClickListener(v -> moDanhSachGiaoDich(null));

        cardTongThu.setOnClickListener(v -> moDanhSachGiaoDich("THU"));
        cardTongChi.setOnClickListener(v -> moDanhSachGiaoDich("CHI"));

        return rootView;
    }

    // Mở danh sách giao dịch theo loại
    private void moDanhSachGiaoDich(String loai) {

        Intent intent = new Intent(
                	requireContext(),
                DanhSachGiaoDich.class
        );

        if (loai != null) {
            intent.putExtra("LOAI_GIAO_DICH", loai);
        }

        startActivity(intent);
    }

    // Tự động tải lại dữ liệu khi quay về trang chủ
    @Override
    public void onResume() {
        super.onResume();

        loadWalletData();
        loadMonthlyTotals();
        loadRecentTransactions();
        loadBudgetData();
    }

    // Lấy dữ liệu ví và người dùng
    private void loadWalletData() {
        NguoiDung user = new SessionManager(requireContext()).getUserDetails();

        if (user == null) {
            tvTenNguoiDung.setText("Người dùng");
            return;
        }

        String hoTen = user.getHoTen();
        tvTenNguoiDung.setText(
                hoTen != null && !hoTen.trim().isEmpty()
                        ? hoTen : "Người dùng"
        );

        long tienMat = 0;
        long taiKhoan = 0;

        DatabaseHelper helper = new DatabaseHelper(requireContext());
        SQLiteDatabase db = helper.getReadableDatabase();

        try {
            String sqlVi = "SELECT vi_id, loai_vi, so_du_ban_dau " +
                    "FROM VI WHERE nguoi_dung_id=?";

            try (Cursor vi = db.rawQuery(
                    sqlVi,
                    new String[]{String.valueOf(user.getNguoiDungId())}
            )) {
                while (vi.moveToNext()) {
                    long viId = vi.getLong(0);
                    String loaiVi = vi.getString(1);
                    long soDu = vi.getLong(2);
                    String maVi = String.valueOf(viId);

                    String sqlGiaoDich =
                            "SELECT COALESCE(SUM(CASE " +
                                    "WHEN loai_giao_dich='THU' AND vi_id=? " +
                                    "THEN so_tien-phi_giao_dich " +
                                    "WHEN loai_giao_dich='CHI' AND vi_id=? " +
                                    "THEN -so_tien-phi_giao_dich " +
                                    "WHEN loai_giao_dich='CHUYEN' AND vi_id=? " +
                                    "THEN -so_tien-phi_giao_dich " +
                                    "WHEN loai_giao_dich='CHUYEN' AND vi_dich_id=? " +
                                    "THEN so_tien " +
                                    "ELSE 0 END),0) " +
                                    "FROM GIAO_DICH WHERE nguoi_dung_id=? " +
                                    "AND (vi_id=? OR vi_dich_id=?)";

                    String[] args = {
                            maVi, maVi, maVi, maVi,
                            String.valueOf(user.getNguoiDungId()),
                            maVi, maVi
                    };

                    try (Cursor giaoDich = db.rawQuery(sqlGiaoDich, args)) {
                        if (giaoDich.moveToFirst()) {
                            soDu += giaoDich.getLong(0);
                        }
                    }

                    if ("TIEN_MAT".equals(loaiVi)) {
                        tienMat += soDu;
                    } else {
                        taiKhoan += soDu;
                    }
                }
            }

            NumberFormat formatter =
                    NumberFormat.getInstance(new Locale("vi", "VN"));

            tvTienMat.setText(formatter.format(tienMat) + " đ");
            tvNganHang.setText(formatter.format(taiKhoan) + " đ");
            tvTongSoDu.setText(formatter.format(tienMat + taiKhoan) + " đ");

        } finally {
            db.close();
            helper.close();
        }
    }
    // Tính tổng thu và tổng chi trong tháng
    private void loadMonthlyTotals() {

        NguoiDung user = 	new SessionManager(requireContext()).getUserDetails();

        if (user == null) {
            return;
        }

        DatabaseHelper helper = 	new DatabaseHelper(requireContext());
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

        NguoiDung user = 	new SessionManager(requireContext()).getUserDetails();

        if (user == null) {
            return;
        }

        DatabaseHelper helper = 	new DatabaseHelper(requireContext());
        SQLiteDatabase db = helper.getReadableDatabase();

        try {
            // Ẩn các dòng giao dịch cũ trước khi tải dữ liệu mới
            LinearLayout layout1 = 	rootView.findViewById(R.id.layoutGiaoDich1);
            LinearLayout layout2 = 	rootView.findViewById(R.id.layoutGiaoDich2);

            View divider = 	rootView.findViewById(R.id.dividerGiaoDich);
            TextView tvChuaCo = 	rootView.findViewById(R.id.tvChuaCoGiaoDich);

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
                            "CASE " +
                            "WHEN v.loai_vi = 'TIEN_MAT' THEN 'Tiền mặt' " +
                            "WHEN v.loai_vi = 'NGAN_HANG' THEN 'Ngân hàng' " +
                            "ELSE 'Ví khác' " +
                            "END " +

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

            layout = 	rootView.findViewById(R.id.layoutGiaoDich1);
            tvIcon = 	rootView.findViewById(R.id.tvIconGiaoDich1);
            tvTen = 	rootView.findViewById(R.id.tvTenGiaoDich1);
            tvThoiGian = 	rootView.findViewById(R.id.tvThoiGianGiaoDich1);
            tvSoTien = 	rootView.findViewById(R.id.tvSoTienGiaoDich1);

        } else {

            layout = 	rootView.findViewById(R.id.layoutGiaoDich2);
            tvIcon = 	rootView.findViewById(R.id.tvIconGiaoDich2);
            tvTen = 	rootView.findViewById(R.id.tvTenGiaoDich2);
            tvThoiGian = 	rootView.findViewById(R.id.tvThoiGianGiaoDich2);
            tvSoTien = 	rootView.findViewById(R.id.tvSoTienGiaoDich2);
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
                    	requireContext(),
                    ChiTietGiaoDich.class
            );

            intent.putExtra("GIAO_DICH_ID", giaoDichId);
            startActivity(intent);
        });
    }

    // Hiển thị ngân sách trong tháng hiện tại
    private void loadBudgetData() {

        NguoiDung user = 	new SessionManager(requireContext()).getUserDetails();

        LinearLayout layout1 = 	rootView.findViewById(R.id.layoutNganSach1);
        LinearLayout layout2 = 	rootView.findViewById(R.id.layoutNganSach2);
        TextView tvChuaCo = 	rootView.findViewById(R.id.tvChuaCoNganSach);

        // Ẩn dữ liệu cũ trước khi tải
        layout1.setVisibility(View.GONE);
        layout2.setVisibility(View.GONE);
        tvChuaCo.setVisibility(View.GONE);

        if (user == null) {
            tvChuaCo.setVisibility(View.VISIBLE);
            return;
        }

        // Lấy ngày đầu tháng và cuối tháng hiện tại
        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.DAY_OF_MONTH, 1);

        String ngayDauThang = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(calendar.getTime());

        calendar.set(Calendar.DAY_OF_MONTH,
                calendar.getActualMaximum(Calendar.DAY_OF_MONTH));

        String ngayCuoiThang = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(calendar.getTime());

        DatabaseHelper helper = 	new DatabaseHelper(requireContext());
        SQLiteDatabase db = helper.getReadableDatabase();

        try {

            /*
             * Lấy ngân sách đang có hiệu lực trong tháng hiện tại.
             * Chỉ tính giao dịch CHI thuộc khoảng thời gian ngân sách
             * giao với tháng hiện tại.
             */
            String sql =
                    "SELECT " +
                            "ns.ngan_sach_id, " +
                            "dm.ten_danh_muc, " +
                            "dm.bieu_tuong, " +
                            "dm.mau_sac, " +
                            "ns.han_muc, " +
                            "ns.nguong_canh_bao, " +
                            "ns.bat_canh_bao, " +

                            "COALESCE(SUM(gd.so_tien), 0) AS da_chi " +

                            "FROM NGAN_SACH ns " +

                            "JOIN DANH_MUC dm " +
                            "ON ns.danh_muc_id = dm.danh_muc_id " +
                            "AND ns.nguoi_dung_id = dm.nguoi_dung_id " +

                            "LEFT JOIN GIAO_DICH gd " +
                            "ON gd.danh_muc_id = ns.danh_muc_id " +
                            "AND gd.nguoi_dung_id = ns.nguoi_dung_id " +
                            "AND gd.loai_giao_dich = 'CHI' " +

                            "AND gd.ngay_giao_dich BETWEEN " +
                            "MAX(ns.tu_ngay, ?) AND MIN(ns.den_ngay, ?) " +

                            "WHERE ns.nguoi_dung_id = ? " +
                            "AND ns.tu_ngay <= ? " +
                            "AND ns.den_ngay >= ? " +

                            "GROUP BY ns.ngan_sach_id " +
                            "ORDER BY da_chi DESC " +
                            "LIMIT 2";

            try (Cursor cursor = db.rawQuery(
                    sql,
                    new String[]{
                            ngayDauThang,
                            ngayCuoiThang,
                            String.valueOf(user.getNguoiDungId()),
                            ngayCuoiThang,
                            ngayDauThang
                    }
            )) {

                int viTri = 0;

                NumberFormat formatter = NumberFormat.getInstance(
                        new Locale("vi", "VN")
                );

                while (cursor.moveToNext()) {

                    String tenDanhMuc = cursor.getString(1);
                    String bieuTuong = cursor.getString(2);
                    String mauSac = cursor.getString(3);

                    long hanMuc = cursor.getLong(4);
                    int nguongCanhBao = cursor.getInt(5);
                    int batCanhBao = cursor.getInt(6);

                    long daChi = cursor.getLong(7);

                    // Tránh chia cho 0
                    if (hanMuc <= 0) {
                        continue;
                    }

                    // Tính phần trăm đã sử dụng ngân sách
                    int phanTram = (int) Math.round(
                            (double) daChi * 100 / hanMuc
                    );

                    int tienDo = Math.min(phanTram, 100);

                    LinearLayout layout;
                    TextView tvIcon;
                    TextView tvTen;
                    TextView tvTien;
                    TextView tvPhanTram;
                    ProgressBar progressBar;

                    if (viTri == 0) {

                        layout = layout1;
                        tvIcon = 	rootView.findViewById(R.id.tvIconNganSach1);
                        tvTen = 	rootView.findViewById(R.id.tvTenNganSach1);
                        tvTien = 	rootView.findViewById(R.id.tvTienNganSach1);
                        tvPhanTram = 	rootView.findViewById(R.id.tvPhanTram1);
                        progressBar = 	rootView.findViewById(R.id.pbNganSach1);

                    } else {

                        layout = layout2;
                        tvIcon = 	rootView.findViewById(R.id.tvIconNganSach2);
                        tvTen = 	rootView.findViewById(R.id.tvTenNganSach2);
                        tvTien = 	rootView.findViewById(R.id.tvTienNganSach2);
                        tvPhanTram = 	rootView.findViewById(R.id.tvPhanTram2);
                        progressBar = 	rootView.findViewById(R.id.pbNganSach2);
                    }

                    // Hiển thị tên và biểu tượng danh mục
                    tvIcon.setText(
                            bieuTuong != null ? bieuTuong : "💰"
                    );

                    tvTen.setText(tenDanhMuc);

                    // Hiển thị số tiền đã chi và hạn mức
                    tvTien.setText(
                            formatter.format(daChi) + " / " +
                                    formatter.format(hanMuc) + " đ"
                    );

                    tvPhanTram.setText(phanTram + "%");

                    // Cập nhật thanh tiến độ
                    progressBar.setMax(100);
                    progressBar.setProgress(tienDo);

                    // Xác định màu cảnh báo
                    int mau;

                    if (phanTram >= 100) {
                        // Đã vượt hoặc chạm hạn mức
                        mau = Color.RED;

                    } else if (batCanhBao == 1 &&
                            phanTram >= nguongCanhBao) {

                        // Đã đạt ngưỡng cảnh báo
                        mau = Color.rgb(255, 152, 0);

                    } else {
                        // Ngân sách vẫn trong mức an toàn
                        mau = Color.rgb(46, 125, 50);
                    }

                    progressBar.setProgressTintList(
                            ColorStateList.valueOf(mau)
                    );

                    // Đổi màu biểu tượng nếu danh mục có màu
                    if (mauSac != null && !mauSac.trim().isEmpty()) {
                        try {
                            tvIcon.setTextColor(Color.parseColor(mauSac));
                        } catch (Exception e) {
                            tvIcon.setTextColor(Color.BLACK);
                        }
                    }

                    layout.setVisibility(View.VISIBLE);

                    viTri++;
                }

                // Không có ngân sách thì hiển thị thông báo
                if (viTri == 0) {
                    tvChuaCo.setVisibility(View.VISIBLE);
                }
            }

        } finally {
            db.close();
            helper.close();
        }
    }
}
