package com.example.quanlytaichinhcanhan.fragment;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

import java.io.OutputStream;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Locale;

public class ReportPdfFragment extends Fragment {

    private DatabaseHelper helper;
    private TextView txtTuNgay, txtDenNgay, txtXemTruoc;
    private EditText edtTenFile;
    private CheckBox cbTongQuan, cbDanhMuc, cbGiaoDich;
    private String tuNgay, denNgay;
    private long userId = 1;

    private PdfDocument pdf;
    private PdfDocument.Page trang;
    private Canvas canvas;
    private Paint paint;
    private int y;
    private int soTrang;

    private final ActivityResultLauncher<String> chonNoiLuu =
            registerForActivityResult(
                    new ActivityResultContracts.CreateDocument("application/pdf"),
                    uri -> {
                        if (uri != null) {
                            luuPdf(uri);
                        }
                    });

    public static ReportPdfFragment newInstance(int nam, int thang) {
        ReportPdfFragment fragment = new ReportPdfFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("NAM", nam);
        bundle.putInt("THANG", thang);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report_pdf, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        helper = new DatabaseHelper(requireContext());
        txtTuNgay = view.findViewById(R.id.pdfFromDate);
        txtDenNgay = view.findViewById(R.id.pdfToDate);
        txtXemTruoc = view.findViewById(R.id.pdfPreview);
        edtTenFile = view.findViewById(R.id.pdfFileName);
        cbTongQuan = view.findViewById(R.id.pdfCheckOverview);
        cbDanhMuc = view.findViewById(R.id.pdfCheckCategory);
        cbGiaoDich = view.findViewById(R.id.pdfCheckTransactions);
        Button btnXemTruoc = view.findViewById(R.id.pdfRefresh);
        Button btnLuu = view.findViewById(R.id.pdfSave);

        long id = requireActivity().getIntent().getLongExtra("USER_ID", 1);
        if (id > 0) userId = id;

        Calendar lich = Calendar.getInstance();
        if (getArguments() != null) {
            lich.set(Calendar.YEAR, getArguments().getInt("NAM"));
            lich.set(Calendar.MONTH, getArguments().getInt("THANG"));
        }

        int nam = lich.get(Calendar.YEAR);
        int thang = lich.get(Calendar.MONTH) + 1;

        tuNgay = String.format(Locale.US, "%04d-%02d-01", nam, thang);
        denNgay = String.format(Locale.US, "%04d-%02d-%02d",
                nam, thang, lich.getActualMaximum(Calendar.DAY_OF_MONTH));

        if (savedInstanceState != null) {
            tuNgay = savedInstanceState.getString("TU_NGAY", tuNgay);
            denNgay = savedInstanceState.getString("DEN_NGAY", denNgay);
        }

        edtTenFile.setText("BaoCao_" + nam + "_" + thang + ".pdf");
        hienThiNgay();

        view.findViewById(R.id.pdfBack).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());

        txtTuNgay.setOnClickListener(v -> chonNgay(true));
        txtDenNgay.setOnClickListener(v -> chonNgay(false));
        btnXemTruoc.setOnClickListener(v -> xemTruoc());

        cbTongQuan.setOnClickListener(v -> xemTruoc());
        cbDanhMuc.setOnClickListener(v -> xemTruoc());
        cbGiaoDich.setOnClickListener(v -> xemTruoc());

        btnLuu.setOnClickListener(v -> {
            if (!hopLe()) return;

            String tenFile = edtTenFile.getText().toString().trim();
            if (tenFile.isEmpty()) {
                edtTenFile.setError("Hãy nhập tên file");
                return;
            }
            if (!tenFile.toLowerCase(Locale.US).endsWith(".pdf")) {
                tenFile += ".pdf";
            }
            chonNoiLuu.launch(tenFile);
        });

        xemTruoc();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("TU_NGAY", tuNgay);
        outState.putString("DEN_NGAY", denNgay);
    }

    private void hienThiNgay() {
        txtTuNgay.setText(tuNgay.substring(8) + "/" +
                tuNgay.substring(5, 7) + "/" + tuNgay.substring(0, 4));
        txtDenNgay.setText(denNgay.substring(8) + "/" +
                denNgay.substring(5, 7) + "/" + denNgay.substring(0, 4));
    }

    private void chonNgay(boolean laNgayBatDau) {
        String ngayCu = laNgayBatDau ? tuNgay : denNgay;
        int nam = Integer.parseInt(ngayCu.substring(0, 4));
        int thang = Integer.parseInt(ngayCu.substring(5, 7)) - 1;
        int ngay = Integer.parseInt(ngayCu.substring(8, 10));

        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (picker, year, month, day) -> {
                    String ngayMoi = String.format(Locale.US,
                            "%04d-%02d-%02d", year, month + 1, day);
                    if (laNgayBatDau) {
                        tuNgay = ngayMoi;
                    } else {
                        denNgay = ngayMoi;
                    }
                    hienThiNgay();
                    xemTruoc();
                }, nam, thang, ngay);
        dialog.show();
    }

    private boolean hopLe() {
        if (tuNgay.compareTo(denNgay) > 0) {
            thongBao("Ngày bắt đầu phải trước ngày kết thúc");
            return false;
        }
        if (!cbTongQuan.isChecked() && !cbDanhMuc.isChecked()
                && !cbGiaoDich.isChecked()) {
            thongBao("Hãy chọn ít nhất một nội dung báo cáo");
            return false;
        }
        return true;
    }

    private String tien(long soTien) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        return f.format(soTien) + " đ";
    }

    private String taoNoiDung() {
        SQLiteDatabase db = helper.getReadableDatabase();
        String[] args = {String.valueOf(userId), tuNgay, denNgay};
        StringBuilder sb = new StringBuilder();

        sb.append("BÁO CÁO TÀI CHÍNH CÁ NHÂN\n");
        sb.append("Từ ngày: ").append(tuNgay);
        sb.append("    Đến ngày: ").append(denNgay).append("\n\n");

        if (cbTongQuan.isChecked()) {
            String sql = "SELECT " +
                    "COALESCE(SUM(CASE WHEN loai_giao_dich='THU' THEN so_tien ELSE 0 END),0), " +
                    "COALESCE(SUM(CASE WHEN loai_giao_dich='CHI' THEN so_tien ELSE 0 END),0), " +
                    "SUM(CASE WHEN loai_giao_dich='THU' THEN 1 ELSE 0 END), " +
                    "SUM(CASE WHEN loai_giao_dich='CHI' THEN 1 ELSE 0 END) " +
                    "FROM GIAO_DICH WHERE nguoi_dung_id=? " +
                    "AND ngay_giao_dich>=? AND ngay_giao_dich<=?";

            try (Cursor c = db.rawQuery(sql, args)) {
                if (c.moveToFirst()) {
                    long thu = c.getLong(0);
                    long chi = c.getLong(1);
                    sb.append("TỔNG QUAN THU CHI\n");
                    sb.append("Tổng thu nhập: ").append(tien(thu))
                            .append(" ( ").append(c.getInt(2)).append(" giao dịch )\n");
                    sb.append("Tổng chi tiêu: ").append(tien(chi))
                            .append(" ( ").append(c.getInt(3)).append(" giao dịch )\n");
                    sb.append("Chênh lệch: ").append(tien(thu - chi)).append("\n\n");
                }
            }
        }

        if (cbDanhMuc.isChecked()) {
            sb.append("THỐNG KÊ CHI TIÊU THEO DANH MỤC\n");

            String sql = "SELECT COALESCE(d.ten_danh_muc,'Khác'), " +
                    "SUM(g.so_tien), COUNT(*) " +
                    "FROM GIAO_DICH g LEFT JOIN DANH_MUC d " +
                    "ON g.danh_muc_id=d.danh_muc_id " +
                    "AND g.nguoi_dung_id=d.nguoi_dung_id " +
                    "WHERE g.nguoi_dung_id=? " +
                    "AND g.ngay_giao_dich>=? AND g.ngay_giao_dich<=? " +
                    "AND g.loai_giao_dich='CHI' " +
                    "GROUP BY g.danh_muc_id ORDER BY SUM(g.so_tien) DESC";

            int dem = 0;
            try (Cursor c = db.rawQuery(sql, args)) {
                while (c.moveToNext()) {
                    dem++;
                    sb.append(dem).append(". ").append(c.getString(0))
                            .append(": ").append(tien(c.getLong(1)))
                            .append(" - ").append(c.getInt(2))
                            .append(" giao dịch\n");
                }
            }
            if (dem == 0) sb.append("Không có chi tiêu trong khoảng này\n");
            sb.append("\n");
        }

        if (cbGiaoDich.isChecked()) {
            sb.append("DANH SÁCH GIAO DỊCH\n");

            String sql = "SELECT g.ngay_giao_dich, g.loai_giao_dich, " +
                    "COALESCE(NULLIF(g.tieu_de,''),d.ten_danh_muc,'Giao dịch'), " +
                    "g.so_tien FROM GIAO_DICH g " +
                    "LEFT JOIN DANH_MUC d ON g.danh_muc_id=d.danh_muc_id " +
                    "AND g.nguoi_dung_id=d.nguoi_dung_id " +
                    "WHERE g.nguoi_dung_id=? " +
                    "AND g.ngay_giao_dich>=? AND g.ngay_giao_dich<=? " +
                    "AND g.loai_giao_dich IN ('THU','CHI') " +
                    "ORDER BY g.ngay_giao_dich, g.giao_dich_id";

            int dem = 0;
            try (Cursor c = db.rawQuery(sql, args)) {
                while (c.moveToNext()) {
                    dem++;
                    String loai = "THU".equals(c.getString(1)) ? "Thu" : "Chi";
                    sb.append(dem).append(". ").append(c.getString(0))
                            .append(" | ").append(loai)
                            .append(" | ").append(c.getString(2))
                            .append(" | ").append(tien(c.getLong(3)))
                            .append("\n");
                }
            }
            if (dem == 0) sb.append("Không có giao dịch trong khoảng này\n");
        }

        return sb.toString();
    }

    private void xemTruoc() {
        if (!hopLe()) {
            txtXemTruoc.setText("Hãy chọn ngày và nội dung hợp lệ");
            return;
        }
        try {
            txtXemTruoc.setText(taoNoiDung());
        } catch (Exception e) {
            txtXemTruoc.setText("Không đọc được dữ liệu báo cáo");
        }
    }

    private void trangMoi() {
        if (trang != null) {
            pdf.finishPage(trang);
        }

        soTrang++;
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(
                595, 842, soTrang).create();
        trang = pdf.startPage(info);
        canvas = trang.getCanvas();
        canvas.drawColor(Color.WHITE);
        y = 55;
    }

    private void veDong(String dong) {
        if (dong.isEmpty()) {
            y += 12;
            return;
        }

        boolean tieuDe = dong.startsWith("BÁO CÁO") ||
                dong.startsWith("TỔNG QUAN") ||
                dong.startsWith("THỐNG KÊ") ||
                dong.startsWith("DANH SÁCH");

        paint.setTypeface(Typeface.create("sans-serif",
                tieuDe ? Typeface.BOLD : Typeface.NORMAL));
        paint.setTextSize(tieuDe ? 15 : 12);
        paint.setColor(tieuDe ? Color.rgb(20, 122, 96) : Color.BLACK);

        while (!dong.isEmpty()) {
            if (y > 790) trangMoi();

            int soKyTu = paint.breakText(dong, true, 495, null);
            if (soKyTu < 1) soKyTu = 1;

            if (soKyTu < dong.length()) {
                int viTri = dong.lastIndexOf(' ', soKyTu);
                if (viTri > 0) soKyTu = viTri;
            }

            String dongNgan = dong.substring(0, soKyTu);
            canvas.drawText(dongNgan, 50, y, paint);
            y += tieuDe ? 23 : 19;
            dong = dong.substring(soKyTu).trim();
        }
    }

    private void luuPdf(Uri uri) {
        if (!hopLe()) return;

        try {
            String noiDung = taoNoiDung();

            pdf = new PdfDocument();
            paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            trang = null;
            soTrang = 0;

            trangMoi();

            String[] cacDong = noiDung.split("\n", -1);
            for (String dong : cacDong) {
                veDong(dong);
            }

            pdf.finishPage(trang);
            trang = null;

            try (OutputStream out = requireContext()
                    .getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new Exception();
                pdf.writeTo(out);
            }

            thongBao("Đã lưu file PDF thành công");
        } catch (Exception e) {
            thongBao("Không thể xuất file PDF");
        } finally {
            if (pdf != null) {
                pdf.close();
                pdf = null;
            }
        }
    }

    private void thongBao(String s) {
        Toast.makeText(requireContext(), s, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        if (helper != null) {
            helper.close();
            helper = null;
        }
        super.onDestroyView();
    }
}
