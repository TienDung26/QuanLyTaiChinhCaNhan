package com.example.quanlytaichinhcanhan.fragment;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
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
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ReportExcelFragment extends Fragment {

    private DatabaseHelper helper;
    private TextView txtTuNgay, txtDenNgay, txtXemTruoc;
    private EditText edtTenFile;
    private CheckBox cbTongQuan, cbDanhMuc, cbGiaoDich;
    private RadioButton rbExcel, rbCsv;
    private String tuNgay, denNgay;
    private long userId = 1;

    private final ActivityResultLauncher<String> luuExcel =
            registerForActivityResult(
                    new ActivityResultContracts.CreateDocument(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
                    uri -> {
                        if (uri != null) xuatFile(uri, true);
                    });

    private final ActivityResultLauncher<String> luuCsv =
            registerForActivityResult(
                    new ActivityResultContracts.CreateDocument("text/csv"),
                    uri -> {
                        if (uri != null) xuatFile(uri, false);
                    });

    public static ReportExcelFragment newInstance(int nam, int thang) {
        ReportExcelFragment fragment = new ReportExcelFragment();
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
        return inflater.inflate(R.layout.fragment_report_excel, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        helper = new DatabaseHelper(requireContext());
        txtTuNgay = view.findViewById(R.id.excelFromDate);
        txtDenNgay = view.findViewById(R.id.excelToDate);
        txtXemTruoc = view.findViewById(R.id.excelPreview);
        edtTenFile = view.findViewById(R.id.excelFileName);
        cbTongQuan = view.findViewById(R.id.excelCheckOverview);
        cbDanhMuc = view.findViewById(R.id.excelCheckCategory);
        cbGiaoDich = view.findViewById(R.id.excelCheckTransactions);
        rbExcel = view.findViewById(R.id.excelFormatXlsx);
        rbCsv = view.findViewById(R.id.excelFormatCsv);
        Button btnLuu = view.findViewById(R.id.excelSave);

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

        edtTenFile.setText("BaoCao_" + nam + "_" + thang);
        hienThiNgay();

        view.findViewById(R.id.excelBack).setOnClickListener(v ->
                getParentFragmentManager().popBackStack());
        txtTuNgay.setOnClickListener(v -> chonNgay(true));
        txtDenNgay.setOnClickListener(v -> chonNgay(false));
        cbTongQuan.setOnClickListener(v -> xemTruoc());
        cbDanhMuc.setOnClickListener(v -> xemTruoc());
        cbGiaoDich.setOnClickListener(v -> xemTruoc());
        view.findViewById(R.id.excelRefresh).setOnClickListener(v -> xemTruoc());

        btnLuu.setOnClickListener(v -> {
            if (!hopLe()) return;

            String ten = edtTenFile.getText().toString().trim();
            if (ten.isEmpty()) {
                edtTenFile.setError("Nhập tên file");
                return;
            }

            if (ten.toLowerCase(Locale.US).endsWith(".xlsx")) {
                ten = ten.substring(0, ten.length() - 5);
            } else if (ten.toLowerCase(Locale.US).endsWith(".csv")) {
                ten = ten.substring(0, ten.length() - 4);
            }

            if (rbCsv.isChecked()) {
                luuCsv.launch(ten + ".csv");
            } else {
                luuExcel.launch(ten + ".xlsx");
            }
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
        txtTuNgay.setText(hienNgay(tuNgay));
        txtDenNgay.setText(hienNgay(denNgay));
    }

    private String hienNgay(String ngay) {
        return ngay.substring(8, 10) + "/" + ngay.substring(5, 7)
                + "/" + ngay.substring(0, 4);
    }

    private void chonNgay(boolean batDau) {
        String ngayCu = batDau ? tuNgay : denNgay;
        int nam = Integer.parseInt(ngayCu.substring(0, 4));
        int thang = Integer.parseInt(ngayCu.substring(5, 7)) - 1;
        int ngay = Integer.parseInt(ngayCu.substring(8, 10));

        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (picker, year, month, day) -> {
                    String ngayMoi = String.format(Locale.US,
                            "%04d-%02d-%02d", year, month + 1, day);
                    if (batDau) {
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
            thongBao("Hãy chọn ít nhất một nội dung");
            return false;
        }
        return true;
    }

    private ArrayList<String[]> layDuLieu() {
        ArrayList<String[]> ds = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        String[] args = {String.valueOf(userId), tuNgay, denNgay};

        ds.add(new String[]{"BÁO CÁO TÀI CHÍNH CÁ NHÂN"});
        ds.add(new String[]{"Từ ngày", hienNgay(tuNgay),
                "Đến ngày", hienNgay(denNgay)});
        ds.add(new String[]{});

        if (cbTongQuan.isChecked()) {
            ds.add(new String[]{"TỔNG QUAN THU CHI"});
            ds.add(new String[]{"Nội dung", "Số tiền (VND)", "Số giao dịch"});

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
                    ds.add(new String[]{"Tổng thu nhập", "" + thu, "" + c.getInt(2)});
                    ds.add(new String[]{"Tổng chi tiêu", "" + chi, "" + c.getInt(3)});
                    ds.add(new String[]{"Chênh lệch thu chi", "" + (thu - chi)});
                }
            }
            ds.add(new String[]{});
        }

        if (cbDanhMuc.isChecked()) {
            ds.add(new String[]{"THỐNG KÊ THEO DANH MỤC"});
            ds.add(new String[]{"Loại", "Danh mục", "Số tiền (VND)",
                    "Số giao dịch"});

            String sql = "SELECT g.loai_giao_dich, " +
                    "COALESCE(d.ten_danh_muc,'Khác'), " +
                    "SUM(g.so_tien), COUNT(*) " +
                    "FROM GIAO_DICH g LEFT JOIN DANH_MUC d " +
                    "ON g.danh_muc_id=d.danh_muc_id " +
                    "AND g.nguoi_dung_id=d.nguoi_dung_id " +
                    "WHERE g.nguoi_dung_id=? AND g.ngay_giao_dich>=? " +
                    "AND g.ngay_giao_dich<=? " +
                    "AND g.loai_giao_dich IN ('THU','CHI') " +
                    "GROUP BY g.loai_giao_dich, g.danh_muc_id " +
                    "ORDER BY g.loai_giao_dich, SUM(g.so_tien) DESC";

            try (Cursor c = db.rawQuery(sql, args)) {
                while (c.moveToNext()) {
                    ds.add(new String[]{c.getString(0), c.getString(1),
                            "" + c.getLong(2), "" + c.getInt(3)});
                }
            }
            ds.add(new String[]{});
        }

        if (cbGiaoDich.isChecked()) {
            ds.add(new String[]{"DANH SÁCH GIAO DỊCH"});
            ds.add(new String[]{"Ngày", "Loại", "Danh mục", "Tiêu đề",
                    "Ví", "Số tiền (VND)", "Ghi chú"});

            String sql = "SELECT g.ngay_giao_dich, g.loai_giao_dich, " +
                    "COALESCE(d.ten_danh_muc,'Chuyển ví'), " +
                    "COALESCE(g.tieu_de,''), COALESCE(v.ten_vi,''), " +
                    "g.so_tien, COALESCE(g.ghi_chu,'') " +
                    "FROM GIAO_DICH g LEFT JOIN DANH_MUC d " +
                    "ON g.danh_muc_id=d.danh_muc_id " +
                    "AND g.nguoi_dung_id=d.nguoi_dung_id " +
                    "LEFT JOIN VI v ON g.vi_id=v.vi_id " +
                    "AND g.nguoi_dung_id=v.nguoi_dung_id " +
                    "WHERE g.nguoi_dung_id=? AND g.ngay_giao_dich>=? " +
                    "AND g.ngay_giao_dich<=? " +
                    "ORDER BY g.ngay_giao_dich DESC, g.giao_dich_id DESC";

            try (Cursor c = db.rawQuery(sql, args)) {
                while (c.moveToNext()) {
                    String ghiChu = c.getString(6);
                    if (ghiChu != null && ghiChu.startsWith("PLAN_GOAL:")) {
                        ghiChu = "Đóng góp mục tiêu tiết kiệm";
                    }
                    ds.add(new String[]{c.getString(0), c.getString(1),
                            c.getString(2), c.getString(3), c.getString(4),
                            String.valueOf(c.getLong(5)), ghiChu});
                }
            }
        }

        return ds;
    }

    private void xemTruoc() {
        if (tuNgay.compareTo(denNgay) > 0) {
            txtXemTruoc.setText("Ngày bắt đầu phải trước ngày kết thúc");
            return;
        }
        if (!cbTongQuan.isChecked() && !cbDanhMuc.isChecked()
                && !cbGiaoDich.isChecked()) {
            txtXemTruoc.setText("Chưa chọn nội dung báo cáo");
            return;
        }

        try {
            ArrayList<String[]> ds = layDuLieu();
            StringBuilder sb = new StringBuilder();
            int soDong = Math.min(ds.size(), 24);

            for (int i = 0; i < soDong; i++) {
                String[] dong = ds.get(i);
                for (int j = 0; j < dong.length; j++) {
                    if (j > 0) sb.append("  |  ");
                    sb.append(dong[j]);
                }
                sb.append("\n");
            }

            if (ds.size() > soDong) {
                sb.append("\n... Còn ").append(ds.size() - soDong)
                        .append(" dòng trong file Excel");
            }

            txtXemTruoc.setText(sb.toString());

        } catch (Exception e) {
            txtXemTruoc.setText("Không xem trước được dữ liệu");
        }
    }

    private void xuatFile(Uri uri, boolean xlsx) {
        if (!hopLe()) return;

        try (OutputStream out = requireContext()
                .getContentResolver().openOutputStream(uri)) {

            if (out == null) throw new Exception();
            ArrayList<String[]> ds = layDuLieu();

            if (xlsx) {
                taoExcel(out, ds);
            } else {
                String csv = taoCsv(ds);
                out.write(csv.getBytes(StandardCharsets.UTF_8));
            }

            thongBao("Đã lưu báo cáo thành công");

        } catch (Exception e) {
            thongBao("Không xuất được file");
        }
    }

    private String taoCsv(ArrayList<String[]> ds) {
        StringBuilder sb = new StringBuilder("\uFEFFsep=;\r\n");

        for (String[] dong : ds) {
            for (int i = 0; i < dong.length; i++) {
                if (i > 0) sb.append(";");
                String noiDung = dong[i].replace("\"", "\"\"");
                if (noiDung.startsWith("=") || noiDung.startsWith("+")
                        || noiDung.startsWith("@")) {
                    noiDung = "'" + noiDung;
                }
                sb.append("\"").append(noiDung).append("\"");
            }
            sb.append("\r\n");
        }
        return sb.toString();
    }

    private void taoExcel(OutputStream out, ArrayList<String[]> ds)
            throws Exception {

        StringBuilder bang = new StringBuilder();
        bang.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        bang.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        bang.append("<dimension ref=\"A1:G").append(Math.max(1, ds.size())).append("\"/>");
        bang.append("<sheetViews><sheetView workbookViewId=\"0\"/></sheetViews>");
        bang.append("<sheetFormatPr defaultRowHeight=\"15\"/>");
        bang.append("<cols>");

        int[] doRong = {18, 22, 25, 28, 21, 18, 34};
        for (int i = 0; i < doRong.length; i++) {
            bang.append("<col min=\"").append(i + 1).append("\" max=\"")
                    .append(i + 1).append("\" width=\"")
                    .append(doRong[i]).append("\" customWidth=\"1\"/>");
        }

        bang.append("</cols><sheetData>");

        for (int i = 0; i < ds.size(); i++) {
            String[] dong = ds.get(i);
            bang.append("<row r=\"").append(i + 1).append("\">");

            for (int j = 0; j < dong.length; j++) {
                String o = "" + (char) ('A' + j) + (i + 1);
                String value = dong[j] == null ? "" : dong[j];

                if (value.matches("-?[0-9]+")) {
                    bang.append("<c r=\"").append(o).append("\"><v>")
                            .append(value).append("</v></c>");
                } else {
                    bang.append("<c r=\"").append(o)
                            .append("\" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                            .append(xml(value)).append("</t></is></c>");
                }
            }

            bang.append("</row>");
        }

        bang.append("</sheetData></worksheet>");

        String types = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
                "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
                "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
                "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>" +
                "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>" +
                "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>" +
                "</Types>";

        String rels = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>" +
                "</Relationships>";

        String workbook = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" " +
                "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">" +
                "<bookViews><workbookView/></bookViews>" +
                "<sheets><sheet name=\"Bao cao\" sheetId=\"1\" r:id=\"rId1\"/></sheets>" +
                "</workbook>";

        String workbookRels = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>" +
                "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>" +
                "</Relationships>";

        String styles = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">" +
                "<fonts count=\"1\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts>" +
                "<fills count=\"2\"><fill><patternFill patternType=\"none\"/></fill>" +
                "<fill><patternFill patternType=\"gray125\"/></fill></fills>" +
                "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>" +
                "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>" +
                "<cellXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/></cellXfs>" +
                "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>" +
                "</styleSheet>";

        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            themFile(zip, "[Content_Types].xml", types);
            themFile(zip, "_rels/.rels", rels);
            themFile(zip, "xl/workbook.xml", workbook);
            themFile(zip, "xl/_rels/workbook.xml.rels", workbookRels);
            themFile(zip, "xl/styles.xml", styles);
            themFile(zip, "xl/worksheets/sheet1.xml", bang.toString());
        }
    }

    private void themFile(ZipOutputStream zip, String ten, String noiDung)
            throws Exception {
        zip.putNextEntry(new ZipEntry(ten));
        zip.write(noiDung.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private String xml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private void thongBao(String s) {
        Toast.makeText(requireContext(), s, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        if (helper != null) helper.close();
        helper = null;
        super.onDestroyView();
    }
}
