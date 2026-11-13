package com.example.quanlytaichinhcanhan.fragment;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Locale;

public class ReportFragment extends Fragment {

    private View root;
    private DatabaseHelper helper;

    private final Calendar thang = Calendar.getInstance();
    private final NumberFormat format =
            NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    private long userId = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        root = view;
        helper = new DatabaseHelper(requireContext());

        long id = requireActivity().getIntent()
                .getLongExtra("USER_ID", 1);

        if (id > 0) {
            userId = id;
        }

        root.findViewById(R.id.btnPreviousMonth)
                .setOnClickListener(v -> doiThang(-1));

        root.findViewById(R.id.btnNextMonth)
                .setOnClickListener(v -> doiThang(1));

        root.findViewById(R.id.txtReportMonth)
                .setOnClickListener(v -> chonThang());


        root.findViewById(R.id.btnOverviewDetail)
                .setOnClickListener(v -> {

                    ReportOverviewFragment fragment =
                            ReportOverviewFragment.newInstance(
                                    thang.get(Calendar.YEAR),
                                    thang.get(Calendar.MONTH)
                            );

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer, fragment)
                            .addToBackStack(null)
                            .commit();
                });


        root.findViewById(R.id.btnChartDetail)
                .setOnClickListener(v -> {

                    ReportChartFragment fragment =
                            ReportChartFragment.newInstance(
                                    thang.get(Calendar.YEAR),
                                    thang.get(Calendar.MONTH)
                            );

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer, fragment)
                            .addToBackStack(null)
                            .commit();
                });


        root.findViewById(R.id.btnCategoryDetail)
                .setOnClickListener(v -> {

                    ReportCategoryFragment fragment =
                            ReportCategoryFragment.newInstance(
                                    thang.get(Calendar.YEAR),
                                    thang.get(Calendar.MONTH)
                            );

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer, fragment)
                            .addToBackStack(null)
                            .commit();
                });


        root.findViewById(R.id.btnExportPdf)
                .setOnClickListener(v -> {

                    ReportPdfFragment fragment =
                            ReportPdfFragment.newInstance(
                                    thang.get(Calendar.YEAR),
                                    thang.get(Calendar.MONTH)
                            );

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer, fragment)
                            .addToBackStack(null)
                            .commit();
                });


        root.findViewById(R.id.btnExportExcel)
                .setOnClickListener(v -> {

                    ReportExcelFragment fragment =
                            ReportExcelFragment.newInstance(
                                    thang.get(Calendar.YEAR),
                                    thang.get(Calendar.MONTH)
                            );

                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer, fragment)
                            .addToBackStack(null)
                            .commit();
                });
    }

    @Override
    public void onResume() {
        super.onResume();

        if (root != null && helper != null) {
            taiDuLieu();
        }
    }

    private void doiThang(int soThang) {
        thang.add(Calendar.MONTH, soThang);
        taiDuLieu();
    }

    private void chonThang() {
        int nam = thang.get(Calendar.YEAR);
        int thangHienTai = thang.get(Calendar.MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (picker, year, month, day) -> {
                    thang.set(Calendar.YEAR, year);
                    thang.set(Calendar.MONTH, month);
                    thang.set(Calendar.DAY_OF_MONTH, 1);
                    taiDuLieu();
                },
                nam,
                thangHienTai,
                1
        );

        dialog.show();
    }

    private void taiDuLieu() {
        int nam = thang.get(Calendar.YEAR);
        int soThang = thang.get(Calendar.MONTH) + 1;

        setText(R.id.txtReportMonth,
                "Tháng " + soThang + "/" + nam);

        Calendar thangSau = (Calendar) thang.clone();
        thangSau.set(Calendar.DAY_OF_MONTH, 1);
        thangSau.add(Calendar.MONTH, 1);

        String tuNgay = String.format(Locale.US,
                "%04d-%02d-01", nam, soThang);

        String denNgay = String.format(Locale.US,
                "%04d-%02d-01",
                thangSau.get(Calendar.YEAR),
                thangSau.get(Calendar.MONTH) + 1);

        try {
            SQLiteDatabase db = helper.getReadableDatabase();

            long[] thuChi = layThuChi(db, tuNgay, denNgay);
            long soDu = laySoDu(db);

            setText(R.id.txtIncome, tien(thuChi[0]));
            setText(R.id.txtExpense, tien(thuChi[1]));
            setText(R.id.txtBalance, tien(soDu));

            veBieuDo(db, tuNgay, denNgay);
            hienThiDanhMuc(db, tuNgay, denNgay, thuChi[1]);

        } catch (Exception e) {
            thongBao("Không đọc được dữ liệu thống kê");
        }
    }

    private long[] layThuChi(SQLiteDatabase db,
                             String tuNgay, String denNgay) {

        long thu = 0;
        long chi = 0;

        String sql =
                "SELECT " +
                        "SUM(CASE WHEN loai_giao_dich='THU' " +
                        "THEN so_tien ELSE 0 END), " +
                        "SUM(CASE WHEN loai_giao_dich='CHI' " +
                        "THEN so_tien ELSE 0 END) " +
                        "FROM GIAO_DICH " +
                        "WHERE nguoi_dung_id=? " +
                        "AND ngay_giao_dich>=? " +
                        "AND ngay_giao_dich<?";

        String[] args = {
                String.valueOf(userId), tuNgay, denNgay
        };

        try (Cursor cursor = db.rawQuery(sql, args)) {
            if (cursor.moveToFirst()) {
                thu = cursor.getLong(0);
                chi = cursor.getLong(1);
            }
        }

        return new long[]{thu, chi};
    }

    private long laySoDu(SQLiteDatabase db) {
        long soDu = 0;

        String sql =
                "SELECT " +
                        "COALESCE((SELECT SUM(so_du_ban_dau) " +
                        "FROM VI WHERE nguoi_dung_id=?),0) + " +
                        "COALESCE((SELECT SUM(CASE " +
                        "WHEN loai_giao_dich='THU' " +
                        "THEN so_tien-phi_giao_dich " +
                        "WHEN loai_giao_dich='CHI' " +
                        "THEN -so_tien-phi_giao_dich " +
                        "ELSE -phi_giao_dich END) " +
                        "FROM GIAO_DICH WHERE nguoi_dung_id=?),0)";

        String[] args = {
                String.valueOf(userId),
                String.valueOf(userId)
        };

        try (Cursor cursor = db.rawQuery(sql, args)) {
            if (cursor.moveToFirst()) {
                soDu = cursor.getLong(0);
            }
        }

        return soDu;
    }

    private void veBieuDo(SQLiteDatabase db,
                          String tuNgay, String denNgay) {

        long[] thu = new long[5];
        long[] chi = new long[5];

        String sql =
                "SELECT ngay_giao_dich, loai_giao_dich, so_tien " +
                        "FROM GIAO_DICH " +
                        "WHERE nguoi_dung_id=? " +
                        "AND ngay_giao_dich>=? " +
                        "AND ngay_giao_dich<? " +
                        "AND loai_giao_dich IN ('THU','CHI')";

        String[] args = {
                String.valueOf(userId), tuNgay, denNgay
        };

        try (Cursor cursor = db.rawQuery(sql, args)) {
            while (cursor.moveToNext()) {
                String ngay = cursor.getString(0);

                if (ngay == null || ngay.length() < 10) {
                    continue;
                }

                int ngayTrongThang =
                        Integer.parseInt(ngay.substring(8, 10));

                int nhom = (ngayTrongThang - 1) / 7;

                if (nhom < 0 || nhom >= 5) {
                    continue;
                }

                String loai = cursor.getString(1);
                long soTien = cursor.getLong(2);

                if ("THU".equals(loai)) {
                    thu[nhom] += soTien;
                } else {
                    chi[nhom] += soTien;
                }
            }
        }

        long lonNhat = 0;

        for (int i = 0; i < 5; i++) {
            lonNhat = Math.max(lonNhat, thu[i]);
            lonNhat = Math.max(lonNhat, chi[i]);
        }

        LinearLayout chart = root.findViewById(R.id.chartContainer);
        chart.removeAllViews();

        int soNgay = thang.getActualMaximum(Calendar.DAY_OF_MONTH);
        int soNhom = (soNgay + 6) / 7;

        for (int i = 0; i < soNhom; i++) {
            LinearLayout cot = new LinearLayout(requireContext());
            cot.setOrientation(LinearLayout.VERTICAL);
            cot.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            LinearLayout.LayoutParams cotParams =
                    new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.MATCH_PARENT, 1);

            chart.addView(cot, cotParams);

            LinearLayout thanh = new LinearLayout(requireContext());
            thanh.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            cot.addView(thanh, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(115)));

            themCot(thanh, thu[i], lonNhat,
                    Color.rgb(20, 138, 100));

            themCot(thanh, chi[i], lonNhat,
                    Color.rgb(242, 155, 139));

            int batDau = i * 7 + 1;
            int ketThuc = Math.min(batDau + 6, soNgay);

            TextView label = new TextView(requireContext());
            label.setText(batDau + "-" + ketThuc);
            label.setTextSize(11);
            label.setTextColor(Color.GRAY);
            label.setGravity(Gravity.CENTER);
            label.setPadding(0, dp(8), 0, 0);

            cot.addView(label);
        }
    }

    private void themCot(LinearLayout container,
                         long giaTri, long lonNhat, int mau) {

        int chieuCao = 0;

        if (lonNhat > 0 && giaTri > 0) {
            chieuCao = (int) (giaTri * 100.0 / lonNhat);
            chieuCao = Math.max(chieuCao, 3);
        }

        View cot = new View(requireContext());
        cot.setBackgroundColor(mau);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(dp(13), dp(chieuCao));

        params.setMargins(dp(2), 0, dp(2), 0);
        container.addView(cot, params);
    }

    private void hienThiDanhMuc(SQLiteDatabase db,
                                String tuNgay, String denNgay,
                                long tongChi) {

        LinearLayout container =
                root.findViewById(R.id.categoryContainer);

        container.removeAllViews();

        String sql =
                "SELECT COALESCE(d.ten_danh_muc,'Khác'), " +
                        "SUM(g.so_tien) " +
                        "FROM GIAO_DICH g " +
                        "LEFT JOIN DANH_MUC d " +
                        "ON g.danh_muc_id=d.danh_muc_id " +
                        "AND g.nguoi_dung_id=d.nguoi_dung_id " +
                        "WHERE g.nguoi_dung_id=? " +
                        "AND g.loai_giao_dich='CHI' " +
                        "AND g.ngay_giao_dich>=? " +
                        "AND g.ngay_giao_dich<? " +
                        "GROUP BY g.danh_muc_id " +
                        "ORDER BY SUM(g.so_tien) DESC " +
                        "LIMIT 3";

        String[] args = {
                String.valueOf(userId), tuNgay, denNgay
        };

        int soDanhMuc = 0;

        try (Cursor cursor = db.rawQuery(sql, args)) {
            while (cursor.moveToNext()) {
                String ten = cursor.getString(0);
                long soTien = cursor.getLong(1);

                themDanhMuc(container, ten, soTien, tongChi);
                soDanhMuc++;
            }
        }

        if (soDanhMuc == 0) {
            TextView txt = new TextView(requireContext());
            txt.setText("Chưa có giao dịch chi tiêu trong tháng");
            txt.setTextSize(14);
            txt.setTextColor(Color.GRAY);
            txt.setPadding(0, dp(12), 0, dp(12));
            container.addView(txt);
        }
    }

    private void themDanhMuc(LinearLayout container,
                             String ten, long soTien, long tongChi) {

        LinearLayout dong = new LinearLayout(requireContext());
        dong.setOrientation(LinearLayout.HORIZONTAL);

        TextView txtTen = new TextView(requireContext());
        txtTen.setText(ten);
        txtTen.setTextSize(14);
        txtTen.setTextColor(Color.DKGRAY);

        dong.addView(txtTen, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView txtTien = new TextView(requireContext());
        txtTien.setText(tien(soTien));
        txtTien.setTextSize(14);
        txtTien.setTextColor(Color.DKGRAY);

        dong.addView(txtTien);

        container.addView(dong);

        ProgressBar thanh = new ProgressBar(
                requireContext(),
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        thanh.setMax(100);

        int phanTram = 0;
        if (tongChi > 0) {
            phanTram = (int) (soTien * 100.0 / tongChi);
        }

        thanh.setProgress(phanTram);
        thanh.setProgressTintList(ColorStateList.valueOf(
                Color.rgb(20, 138, 100)));

        thanh.setProgressBackgroundTintList(ColorStateList.valueOf(
                Color.rgb(225, 235, 230)));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(7));

        params.setMargins(0, dp(6), 0, dp(18));
        container.addView(thanh, params);
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (value * density);
    }

    private String tien(long value) {
        return format.format(value) + " đ";
    }

    private void setText(int id, String value) {
        TextView textView = root.findViewById(id);
        textView.setText(value);
    }

    private void thongBao(String message) {
        Toast.makeText(requireContext(),
                message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        if (helper != null) {
            helper.close();
            helper = null;
        }

        root = null;
        super.onDestroyView();
    }
}
