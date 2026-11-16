
package com.example.quanlytaichinhcanhan.fragment;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class ReportOverviewFragment extends Fragment {

    private View root;
    private DatabaseHelper helper;
    private final Calendar thang = Calendar.getInstance();
    private final NumberFormat format =
            NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    private long userId = 1;

    public static ReportOverviewFragment newInstance(int nam, int thangSo) {
        ReportOverviewFragment fragment = new ReportOverviewFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("NAM", nam);
        bundle.putInt("THANG", thangSo);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report_overview, container, false);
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
        }

        long id = requireActivity().getIntent().getLongExtra("USER_ID", 1);
        if (id > 0) userId = id;

        root.findViewById(R.id.detailBack).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());

        root.findViewById(R.id.detailPrevious).setOnClickListener(v -> {
            thang.add(Calendar.MONTH, -1);
            taiThongKe();
        });

        root.findViewById(R.id.detailNext).setOnClickListener(v -> {
            thang.add(Calendar.MONTH, 1);
            taiThongKe();
        });

        root.findViewById(R.id.detailMonth).setOnClickListener(v -> chonThang());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("NAM", thang.get(Calendar.YEAR));
        outState.putInt("THANG", thang.get(Calendar.MONTH));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (root != null && helper != null) taiThongKe();
    }

    private void chonThang() {
        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (picker, nam, thangSo, ngay) -> {
                    thang.set(Calendar.YEAR, nam);
                    thang.set(Calendar.MONTH, thangSo);
                    thang.set(Calendar.DAY_OF_MONTH, 1);
                    taiThongKe();
                }, thang.get(Calendar.YEAR), thang.get(Calendar.MONTH), 1);
        dialog.show();
    }

    private void taiThongKe() {
        int nam = thang.get(Calendar.YEAR);
        int thangSo = thang.get(Calendar.MONTH) + 1;

        setText(R.id.detailMonth, "Tháng " + thangSo + "/" + nam);

        String tuNgay = String.format(Locale.US, "%04d-%02d-01", nam, thangSo);

        Calendar thangSau = (Calendar) thang.clone();
        thangSau.set(Calendar.DAY_OF_MONTH, 1);
        thangSau.add(Calendar.MONTH, 1);

        String denNgay = String.format(Locale.US, "%04d-%02d-01",
                thangSau.get(Calendar.YEAR),
                thangSau.get(Calendar.MONTH) + 1);

        try {
            SQLiteDatabase db = helper.getReadableDatabase();
            String[] args = {String.valueOf(userId), tuNgay, denNgay};

            long thu = 0;
            long chi = 0;
            int soThu = 0;
            int soChi = 0;

            String sql = "SELECT loai_giao_dich, SUM(so_tien), COUNT(*) " +
                    "FROM GIAO_DICH WHERE nguoi_dung_id=? " +
                    "AND ngay_giao_dich>=? AND ngay_giao_dich<? " +
                    "AND loai_giao_dich IN ('THU','CHI') " +
                    "GROUP BY loai_giao_dich";

            try (Cursor c = db.rawQuery(sql, args)) {
                while (c.moveToNext()) {
                    if ("THU".equals(c.getString(0))) {
                        thu = c.getLong(1);
                        soThu = c.getInt(2);
                    } else {
                        chi = c.getLong(1);
                        soChi = c.getInt(2);
                    }
                }
            }

            setText(R.id.detailIncome, tien(thu));
            setText(R.id.detailExpense, tien(chi));
            setText(R.id.detailIncomeCount, soThu + " giao dịch");
            setText(R.id.detailExpenseCount, soChi + " giao dịch");

            long chenhLech = thu - chi;
            setText(R.id.detailDifference,
                    (chenhLech > 0 ? "+" : "") + tien(chenhLech));

            hienThiSoDu(db);
            hienThiKhoanChiLonNhat(db, args);

            int soNgay = thang.getActualMaximum(Calendar.DAY_OF_MONTH);
            setText(R.id.detailDailyAverage, tien(chi / soNgay));
            setText(R.id.detailTotalTransactions, String.valueOf(soThu + soChi));

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Lỗi đọc dữ liệu thống kê", Toast.LENGTH_SHORT).show();
        }
    }

    private void hienThiSoDu(SQLiteDatabase db) {
        long tienMat = 0;
        long taiKhoan = 0;

        String sqlVi = "SELECT vi_id, loai_vi, so_du_ban_dau " +
                "FROM VI WHERE nguoi_dung_id=?";

        try (Cursor vi = db.rawQuery(sqlVi,
                new String[]{String.valueOf(userId)})) {

            while (vi.moveToNext()) {
                long viId = vi.getLong(0);
                String loaiVi = vi.getString(1);
                long soDu = vi.getLong(2);

                String sqlGiaoDich =
                        "SELECT COALESCE(SUM(CASE " +
                                "WHEN loai_giao_dich='THU' AND vi_id=? THEN so_tien-phi_giao_dich " +
                                "WHEN loai_giao_dich='CHI' AND vi_id=? THEN -so_tien-phi_giao_dich " +
                                "WHEN loai_giao_dich='CHUYEN' AND vi_id=? THEN -so_tien-phi_giao_dich " +
                                "WHEN loai_giao_dich='CHUYEN' AND vi_dich_id=? THEN so_tien " +
                                "ELSE 0 END),0) " +
                                "FROM GIAO_DICH WHERE nguoi_dung_id=? " +
                                "AND (vi_id=? OR vi_dich_id=?)";

                String maVi = String.valueOf(viId);
                String[] args = {
                        maVi, maVi, maVi, maVi,
                        String.valueOf(userId), maVi, maVi
                };

                try (Cursor c = db.rawQuery(sqlGiaoDich, args)) {
                    if (c.moveToFirst()) {
                        soDu += c.getLong(0);
                    }
                }

                if ("TIEN_MAT".equals(loaiVi)) {
                    tienMat += soDu;
                } else {
                    taiKhoan += soDu;
                }
            }
        }

        setText(R.id.detailBalance, tien(tienMat + taiKhoan));
        setText(R.id.detailCash, tien(tienMat));
        setText(R.id.detailAccount, tien(taiKhoan));
    }

    private void hienThiKhoanChiLonNhat(SQLiteDatabase db, String[] args) {
        String sql =
                "SELECT g.so_tien, " +
                        "COALESCE(NULLIF(g.tieu_de,''),d.ten_danh_muc,'Khoản chi'), " +
                        "g.ngay_giao_dich, COALESCE(v.ten_vi,'') " +
                        "FROM GIAO_DICH g " +
                        "LEFT JOIN DANH_MUC d ON g.danh_muc_id=d.danh_muc_id " +
                        "AND g.nguoi_dung_id=d.nguoi_dung_id " +
                        "LEFT JOIN VI v ON g.vi_id=v.vi_id " +
                        "AND g.nguoi_dung_id=v.nguoi_dung_id " +
                        "WHERE g.nguoi_dung_id=? AND g.ngay_giao_dich>=? " +
                        "AND g.ngay_giao_dich<? AND g.loai_giao_dich='CHI' " +
                        "ORDER BY g.so_tien DESC, g.giao_dich_id DESC LIMIT 1";

        try (Cursor c = db.rawQuery(sql, args)) {
            if (c.moveToFirst()) {
                setText(R.id.detailLargestExpense, tien(c.getLong(0)));

                String ngay = c.getString(2);
                if (ngay != null && ngay.length() >= 10) {
                    ngay = ngay.substring(8, 10) + "/" +
                            ngay.substring(5, 7) + "/" +
                            ngay.substring(0, 4);
                }

                setText(R.id.detailLargestDescription,
                        c.getString(1) + " · " + ngay);
                setText(R.id.detailLargestWallet, c.getString(3));
            } else {
                setText(R.id.detailLargestExpense, "0 đ");
                setText(R.id.detailLargestDescription, "Chưa có khoản chi");
                setText(R.id.detailLargestWallet, "");
            }
        }
    }

    private String tien(long soTien) {
        return format.format(soTien) + " đ";
    }

    private void setText(int id, String text) {
        TextView view = root.findViewById(id);
        view.setText(text);
    }

    @Override
    public void onDestroyView() {
        if (helper != null) helper.close();
        helper = null;
        root = null;
        super.onDestroyView();
    }
}
