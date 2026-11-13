package com.example.quanlytaichinhcanhan.fragment;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ReportCategoryFragment extends Fragment {

    private View root;
    private DatabaseHelper helper;
    private final Calendar thang = Calendar.getInstance();
    private final NumberFormat format =
            NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    private long userId = 1;
    private String loai = "CHI";
    private String tuNgay;
    private String denNgay;

    public static ReportCategoryFragment newInstance(int nam, int thangSo) {
        ReportCategoryFragment fragment = new ReportCategoryFragment();
        Bundle data = new Bundle();
        data.putInt("NAM", nam);
        data.putInt("THANG", thangSo);
        fragment.setArguments(data);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        root = view;
        helper = new DatabaseHelper(requireContext());

        if (getArguments() != null) {
            thang.set(Calendar.YEAR, getArguments().getInt("NAM"));
            thang.set(Calendar.MONTH, getArguments().getInt("THANG"));
            thang.set(Calendar.DAY_OF_MONTH, 1);
        }

        if (savedInstanceState != null) {
            thang.set(Calendar.YEAR, savedInstanceState.getInt("NAM"));
            thang.set(Calendar.MONTH, savedInstanceState.getInt("THANG"));
            loai = savedInstanceState.getString("LOAI", "CHI");
        }

        long id = requireActivity().getIntent().getLongExtra("USER_ID", 1);
        if (id > 0) {
            userId = id;
        }

        root.findViewById(R.id.btnCategoryBack).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());

        root.findViewById(R.id.btnCategoryPrevious).setOnClickListener(v -> {
            thang.add(Calendar.MONTH, -1);
            taiDuLieu();
        });

        root.findViewById(R.id.btnCategoryNext).setOnClickListener(v -> {
            thang.add(Calendar.MONTH, 1);
            taiDuLieu();
        });

        root.findViewById(R.id.txtCategoryMonth).setOnClickListener(v -> chonThang());

        root.findViewById(R.id.btnCategoryExpense).setOnClickListener(v -> {
            loai = "CHI";
            taiDuLieu();
        });

        root.findViewById(R.id.btnCategoryIncome).setOnClickListener(v -> {
            loai = "THU";
            taiDuLieu();
        });

        TextView hinhTron = root.findViewById(R.id.txtCategoryCircle);
        GradientDrawable vien = new GradientDrawable();
        vien.setShape(GradientDrawable.OVAL);
        vien.setColor(Color.WHITE);
        vien.setStroke(dp(4), Color.rgb(20, 138, 100));
        hinhTron.setBackground(vien);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("NAM", thang.get(Calendar.YEAR));
        outState.putInt("THANG", thang.get(Calendar.MONTH));
        outState.putString("LOAI", loai);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (root != null && helper != null) {
            taiDuLieu();
        }
    }

    private void chonThang() {
        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (picker, nam, thangSo, ngay) -> {
                    thang.set(Calendar.YEAR, nam);
                    thang.set(Calendar.MONTH, thangSo);
                    thang.set(Calendar.DAY_OF_MONTH, 1);
                    taiDuLieu();
                },
                thang.get(Calendar.YEAR),
                thang.get(Calendar.MONTH), 1);
        dialog.show();
    }

    private void taiDuLieu() {
        int nam = thang.get(Calendar.YEAR);
        int thangSo = thang.get(Calendar.MONTH) + 1;

        setText(R.id.txtCategoryMonth, "Tháng " + thangSo + "/" + nam);

        tuNgay = String.format(Locale.US, "%04d-%02d-01", nam, thangSo);

        Calendar thangSau = (Calendar) thang.clone();
        thangSau.set(Calendar.DAY_OF_MONTH, 1);
        thangSau.add(Calendar.MONTH, 1);

        denNgay = String.format(Locale.US, "%04d-%02d-01",
                thangSau.get(Calendar.YEAR), thangSau.get(Calendar.MONTH) + 1);

        Button btnChi = root.findViewById(R.id.btnCategoryExpense);
        Button btnThu = root.findViewById(R.id.btnCategoryIncome);

        if (loai.equals("CHI")) {
            doiMauNut(btnChi, true);
            doiMauNut(btnThu, false);
            setText(R.id.txtCategoryTitle, "Danh mục chi tiêu");
        } else {
            doiMauNut(btnChi, false);
            doiMauNut(btnThu, true);
            setText(R.id.txtCategoryTitle, "Danh mục thu nhập");
        }

        try {
            SQLiteDatabase db = helper.getReadableDatabase();

            String sqlTong = "SELECT COUNT(*), IFNULL(SUM(so_tien),0) " +
                    "FROM GIAO_DICH WHERE nguoi_dung_id=? " +
                    "AND loai_giao_dich=? " +
                    "AND ngay_giao_dich>=? AND ngay_giao_dich<?";

            String[] args = {
                    String.valueOf(userId), loai, tuNgay, denNgay
            };

            long tongTien = 0;
            int soGiaoDich = 0;

            try (Cursor c = db.rawQuery(sqlTong, args)) {
                if (c.moveToFirst()) {
                    soGiaoDich = c.getInt(0);
                    tongTien = c.getLong(1);
                }
            }

            setText(R.id.txtCategoryTotal, tien(tongTien));
            setText(R.id.txtCategoryTransactions, soGiaoDich + " giao dịch");
            setText(R.id.txtCategoryCircle, tongTien > 0 ? "100%" : "0%");

            LinearLayout danhSach = root.findViewById(R.id.categoryDetailList);
            danhSach.removeAllViews();

            String sqlDanhMuc =
                    "SELECT g.danh_muc_id, IFNULL(d.ten_danh_muc,'Khác'), " +
                            "SUM(g.so_tien) " +
                            "FROM GIAO_DICH g LEFT JOIN DANH_MUC d " +
                            "ON g.danh_muc_id=d.danh_muc_id " +
                            "AND g.nguoi_dung_id=d.nguoi_dung_id " +
                            "WHERE g.nguoi_dung_id=? AND g.loai_giao_dich=? " +
                            "AND g.ngay_giao_dich>=? AND g.ngay_giao_dich<? " +
                            "GROUP BY g.danh_muc_id " +
                            "ORDER BY SUM(g.so_tien) DESC";

            int soDanhMuc = 0;

            try (Cursor c = db.rawQuery(sqlDanhMuc, args)) {
                while (c.moveToNext()) {
                    long ma = c.getLong(0);
                    String ten = c.getString(1);
                    if (ten == null || ten.isEmpty()) ten = "Khác";
                    long soTien = c.getLong(2);

                    hienThiDanhMuc(danhSach, ma, ten, soTien, tongTien);
                    soDanhMuc++;
                }
            }

            setText(R.id.txtCategoryCount, soDanhMuc + " danh mục");

            if (soDanhMuc == 0) {
                TextView rong = new TextView(requireContext());
                rong.setText("Chưa có giao dịch trong tháng này");
                rong.setTextSize(14);
                rong.setTextColor(Color.GRAY);
                rong.setPadding(dp(10), dp(24), dp(10), dp(24));
                danhSach.addView(rong);
            }

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Không đọc được dữ liệu", Toast.LENGTH_SHORT).show();
        }
    }

    private void hienThiDanhMuc(LinearLayout danhSach,
                                long ma, String ten, long soTien, long tongTien) {

        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(10));
        danhSach.addView(card, params);

        LinearLayout dong = new LinearLayout(requireContext());
        dong.setOrientation(LinearLayout.HORIZONTAL);
        dong.setGravity(android.view.Gravity.CENTER_VERTICAL);
        card.addView(dong);

        TextView kyTu = new TextView(requireContext());
        kyTu.setText(ten.substring(0, 1).toUpperCase());
        kyTu.setTextSize(19);
        kyTu.setTextColor(Color.WHITE);
        kyTu.setGravity(android.view.Gravity.CENTER);
        kyTu.setBackgroundColor(loai.equals("CHI")
                ? Color.rgb(212, 106, 81) : Color.rgb(20, 138, 100));
        dong.addView(kyTu, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout thongTin = new LinearLayout(requireContext());
        thongTin.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams thongTinParams =
                new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        thongTinParams.setMargins(dp(12), 0, dp(8), 0);
        dong.addView(thongTin, thongTinParams);

        TextView txtTen = new TextView(requireContext());
        txtTen.setText(ten);
        txtTen.setTextSize(15);
        txtTen.setTextColor(Color.DKGRAY);
        thongTin.addView(txtTen);

        int phanTram = 0;
        if (tongTien > 0) {
            phanTram = (int) (soTien * 100.0 / tongTien);
        }

        ProgressBar thanh = new ProgressBar(requireContext(), null,
                android.R.attr.progressBarStyleHorizontal);
        thanh.setMax(100);
        thanh.setProgress(phanTram);
        thanh.setProgressTintList(ColorStateList.valueOf(
                loai.equals("CHI")
                        ? Color.rgb(212, 106, 81) : Color.rgb(20, 138, 100)));

        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(7));
        barParams.setMargins(0, dp(7), 0, 0);
        thongTin.addView(thanh, barParams);

        LinearLayout tienVaPhanTram = new LinearLayout(requireContext());
        tienVaPhanTram.setOrientation(LinearLayout.VERTICAL);
        tienVaPhanTram.setGravity(android.view.Gravity.END);
        dong.addView(tienVaPhanTram);

        TextView txtTien = new TextView(requireContext());
        txtTien.setText(tien(soTien));
        txtTien.setTextColor(Color.DKGRAY);
        txtTien.setTextSize(14);
        tienVaPhanTram.addView(txtTien);

        TextView txtPhanTram = new TextView(requireContext());
        txtPhanTram.setText(phanTram + "%  ›");
        txtPhanTram.setTextColor(Color.GRAY);
        txtPhanTram.setTextSize(13);
        tienVaPhanTram.addView(txtPhanTram);

        card.setOnClickListener(v -> xemGiaoDich(ma, ten));
    }

    private void xemGiaoDich(long ma, String ten) {
        ArrayList<String> danhSach = new ArrayList<>();

        String sql = "SELECT IFNULL(tieu_de,''), so_tien, ngay_giao_dich " +
                "FROM GIAO_DICH WHERE nguoi_dung_id=? " +
                "AND danh_muc_id=? AND loai_giao_dich=? " +
                "AND ngay_giao_dich>=? AND ngay_giao_dich<? " +
                "ORDER BY ngay_giao_dich DESC";

        String[] args = {
                String.valueOf(userId), String.valueOf(ma),
                loai, tuNgay, denNgay
        };

        try {
            SQLiteDatabase db = helper.getReadableDatabase();

            try (Cursor c = db.rawQuery(sql, args)) {
                while (c.moveToNext()) {
                    String tieuDe = c.getString(0);
                    if (tieuDe.isEmpty()) {
                        tieuDe = ten;
                    }

                    long soTien = c.getLong(1);
                    String ngay = c.getString(2);
                    danhSach.add(tieuDe + " - " + tien(soTien) + "\n" + ngay);
                }
            }

            new AlertDialog.Builder(requireContext())
                    .setTitle(ten + " - Tháng " +
                            (thang.get(Calendar.MONTH) + 1))
                    .setItems(danhSach.toArray(new String[0]), null)
                    .setPositiveButton("Đóng", null)
                    .show();

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Không đọc được giao dịch", Toast.LENGTH_SHORT).show();
        }
    }

    private void doiMauNut(Button nut, boolean dangChon) {
        if (dangChon) {
            nut.setBackgroundTintList(ColorStateList.valueOf(
                    Color.rgb(20, 138, 100)));
            nut.setTextColor(Color.WHITE);
        } else {
            nut.setBackgroundTintList(ColorStateList.valueOf(
                    Color.rgb(230, 240, 235)));
            nut.setTextColor(Color.DKGRAY);
        }
    }

    private void setText(int id, String noiDung) {
        TextView tv = root.findViewById(id);
        tv.setText(noiDung);
    }

    private String tien(long soTien) {
        return format.format(soTien) + " đ";
    }

    private int dp(int n) {
        return (int) (n * getResources().getDisplayMetrics().density);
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
