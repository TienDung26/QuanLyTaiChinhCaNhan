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
import android.widget.Button;
import android.widget.LinearLayout;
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

public class ReportChartFragment extends Fragment {

    private View root;
    private DatabaseHelper helper;
    private final Calendar lich = Calendar.getInstance();
    private final NumberFormat format =
            NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    private boolean theoQuy = false;
    private long userId = 1;
    private LinearLayout bieuDo;
    private TextView txtThoiGian, txtDaChon, txtThu, txtChi;
    private Button btnThang, btnQuy;
    private View cotDaChon;

    public static ReportChartFragment newInstance(int nam, int thang) {
        ReportChartFragment fragment = new ReportChartFragment();
        Bundle data = new Bundle();
        data.putInt("NAM", nam);
        data.putInt("THANG", thang);
        fragment.setArguments(data);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report_chart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        root = view;
        helper = new DatabaseHelper(requireContext());
        lich.set(Calendar.DAY_OF_MONTH, 1);

        if (getArguments() != null) {
            lich.set(Calendar.YEAR, getArguments().getInt("NAM"));
            lich.set(Calendar.MONTH, getArguments().getInt("THANG"));
        }

        if (savedInstanceState != null) {
            lich.set(Calendar.YEAR, savedInstanceState.getInt("NAM"));
            lich.set(Calendar.MONTH, savedInstanceState.getInt("THANG"));
            theoQuy = savedInstanceState.getBoolean("THEO_QUY");
        }

        long id = requireActivity().getIntent().getLongExtra("USER_ID", 1);
        if (id > 0) userId = id;

        bieuDo = view.findViewById(R.id.chartDetailColumns);
        txtThoiGian = view.findViewById(R.id.chartDetailDate);
        txtDaChon = view.findViewById(R.id.chartDetailSelected);
        txtThu = view.findViewById(R.id.chartDetailIncome);
        txtChi = view.findViewById(R.id.chartDetailExpense);
        btnThang = view.findViewById(R.id.btnChartMonth);
        btnQuy = view.findViewById(R.id.btnChartQuarter);

        view.findViewById(R.id.btnChartBack).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());

        view.findViewById(R.id.btnChartPrevious).setOnClickListener(v -> {
            lich.add(Calendar.MONTH, theoQuy ? -3 : -1);
            taiDuLieu();
        });

        view.findViewById(R.id.btnChartNext).setOnClickListener(v -> {
            lich.add(Calendar.MONTH, theoQuy ? 3 : 1);
            taiDuLieu();
        });

        txtThoiGian.setOnClickListener(v -> chonThang());

        btnThang.setOnClickListener(v -> {
            theoQuy = false;
            taiDuLieu();
        });

        btnQuy.setOnClickListener(v -> {
            theoQuy = true;
            taiDuLieu();
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("NAM", lich.get(Calendar.YEAR));
        outState.putInt("THANG", lich.get(Calendar.MONTH));
        outState.putBoolean("THEO_QUY", theoQuy);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (root != null && helper != null) taiDuLieu();
    }

    private void chonThang() {
        new DatePickerDialog(requireContext(),
                (picker, nam, thang, ngay) -> {
                    lich.set(Calendar.YEAR, nam);
                    lich.set(Calendar.MONTH, thang);
                    lich.set(Calendar.DAY_OF_MONTH, 1);
                    taiDuLieu();
                },
                lich.get(Calendar.YEAR),
                lich.get(Calendar.MONTH), 1).show();
    }

    private void taiDuLieu() {
        int nam = lich.get(Calendar.YEAR);
        int thang = lich.get(Calendar.MONTH) + 1;
        int soCot = 5;
        int thangBatDau = thang;

        if (theoQuy) {
            soCot = 3;
            thangBatDau = ((thang - 1) / 3) * 3 + 1;
            txtThoiGian.setText("Quý " + ((thang - 1) / 3 + 1) + "/" + nam);
        } else {
            txtThoiGian.setText("Tháng " + thang + "/" + nam);
            int soNgay = lich.getActualMaximum(Calendar.DAY_OF_MONTH);
            soCot = (soNgay + 6) / 7;
        }

        btnThang.setBackgroundTintList(ColorStateList.valueOf(
                Color.parseColor(theoQuy ? "#DDE9E3" : "#168564")));
        btnThang.setTextColor(theoQuy ? Color.BLACK : Color.WHITE);

        btnQuy.setBackgroundTintList(ColorStateList.valueOf(
                Color.parseColor(theoQuy ? "#168564" : "#DDE9E3")));
        btnQuy.setTextColor(theoQuy ? Color.WHITE : Color.BLACK);

        String tuNgay = String.format(Locale.US,
                "%04d-%02d-01", nam, thangBatDau);

        Calendar ketThuc = Calendar.getInstance();
        ketThuc.set(nam, thangBatDau - 1, 1);
        ketThuc.add(Calendar.MONTH, theoQuy ? 3 : 1);

        String denNgay = String.format(Locale.US, "%04d-%02d-01",
                ketThuc.get(Calendar.YEAR), ketThuc.get(Calendar.MONTH) + 1);

        long[] thu = new long[5];
        long[] chi = new long[5];

        String sql = "SELECT ngay_giao_dich, loai_giao_dich, so_tien " +
                "FROM GIAO_DICH WHERE nguoi_dung_id=? " +
                "AND ngay_giao_dich>=? AND ngay_giao_dich<? " +
                "AND loai_giao_dich IN ('THU','CHI')";

        try {
            SQLiteDatabase db = helper.getReadableDatabase();
            Cursor c = db.rawQuery(sql, new String[]{
                    String.valueOf(userId), tuNgay, denNgay
            });

            while (c.moveToNext()) {
                String ngay = c.getString(0);
                if (ngay == null || ngay.length() < 10) continue;

                int viTri;
                if (theoQuy) {
                    viTri = Integer.parseInt(ngay.substring(5, 7)) - thangBatDau;
                } else {
                    int ngayTrongThang = Integer.parseInt(ngay.substring(8, 10));
                    viTri = (ngayTrongThang - 1) / 7;
                }

                if (viTri < 0 || viTri >= soCot) continue;

                long soTien = c.getLong(2);
                String loai = c.getString(1);

                if ("THU".equals(loai)) {
                    thu[viTri] += soTien;
                } else {
                    chi[viTri] += soTien;
                }
            }
            c.close();

            veBieuDo(thu, chi, soCot, thangBatDau);

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Không đọc được dữ liệu biểu đồ", Toast.LENGTH_SHORT).show();
        }
    }

    private void veBieuDo(long[] thu, long[] chi,
                          int soCot, int thangBatDau) {
        bieuDo.removeAllViews();
        cotDaChon = null;

        long lonNhat = 1;
        for (int i = 0; i < soCot; i++) {
            lonNhat = Math.max(lonNhat, thu[i]);
            lonNhat = Math.max(lonNhat, chi[i]);
        }

        for (int i = 0; i < soCot; i++) {
            LinearLayout nhom = new LinearLayout(requireContext());
            nhom.setOrientation(LinearLayout.VERTICAL);
            nhom.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            LinearLayout.LayoutParams nhomParams =
                    new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
            nhomParams.setMargins(dp(2), 0, dp(2), 0);
            bieuDo.addView(nhom, nhomParams);

            LinearLayout haiCot = new LinearLayout(requireContext());
            haiCot.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            nhom.addView(haiCot, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(145)));

            themCot(haiCot, thu[i], lonNhat, Color.rgb(20, 138, 100));
            themCot(haiCot, chi[i], lonNhat, Color.rgb(242, 155, 139));

            String nhan;
            if (theoQuy) {
                nhan = "T" + (thangBatDau + i);
            } else {
                int dau = i * 7 + 1;
                int cuoi = Math.min(dau + 6,
                        lich.getActualMaximum(Calendar.DAY_OF_MONTH));
                nhan = dau + "-" + cuoi;
            }

            TextView tenCot = new TextView(requireContext());
            tenCot.setText(nhan);
            tenCot.setTextSize(12);
            tenCot.setTextColor(Color.DKGRAY);
            tenCot.setGravity(Gravity.CENTER);
            tenCot.setPadding(0, dp(10), 0, 0);
            nhom.addView(tenCot);

            String ky = theoQuy ? "Tháng " + (thangBatDau + i)
                    : "Ngày " + nhan + "/" + (lich.get(Calendar.MONTH) + 1);

            final long soThu = thu[i];
            final long soChi = chi[i];
            nhom.setOnClickListener(v -> chonCot(nhom, ky, soThu, soChi));

            if (i == 0) chonCot(nhom, ky, soThu, soChi);
        }
    }

    private void themCot(LinearLayout nhom, long soTien,
                         long lonNhat, int mau) {
        int chieuCao = 0;
        if (soTien > 0) {
            chieuCao = Math.max(3, (int) (soTien * 135.0 / lonNhat));
        }

        View cot = new View(requireContext());
        cot.setBackgroundColor(mau);

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(dp(14), dp(chieuCao));
        p.setMargins(dp(2), 0, dp(2), 0);
        nhom.addView(cot, p);
    }

    private void chonCot(View cot, String ky, long thu, long chi) {
        if (cotDaChon != null) cotDaChon.setBackgroundColor(Color.TRANSPARENT);
        cot.setBackgroundColor(Color.rgb(232, 245, 237));
        cotDaChon = cot;

        txtDaChon.setText(ky);
        txtThu.setText(tien(thu));
        txtChi.setText(tien(chi));
    }

    private int dp(int n) {
        return (int) (n * getResources().getDisplayMetrics().density);
    }

    private String tien(long soTien) {
        return format.format(soTien) + " đ";
    }

    @Override
    public void onDestroyView() {
        if (helper != null) helper.close();
        helper = null;
        root = null;
        cotDaChon = null;
        super.onDestroyView();
    }
}
