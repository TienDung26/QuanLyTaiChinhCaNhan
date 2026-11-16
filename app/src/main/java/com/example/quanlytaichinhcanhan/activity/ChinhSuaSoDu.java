
package com.example.quanlytaichinhcanhan.activity;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.model.NguoiDung;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChinhSuaSoDu extends AppCompatActivity {

    Spinner spinnerViNguon, spinnerViDich;
    TextView txtSoDuNguon, txtSoDuDich;
    EditText edtSoTienChuyen, edtNoiDung;
    MaterialButton btnChuyenTien;
    TextView btnBack;

    DatabaseHelper helper;
    SQLiteDatabase db;

    long nguoiDungId;

    long idTienMat = -1;
    long idNganHang = -1;

    long soDuTienMat = 0;
    long soDuNganHang = 0;

    NumberFormat dinhDangTien =
            NumberFormat.getInstance(new Locale("vi", "VN"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chinh_sua_so_du);

        spinnerViNguon = findViewById(R.id.spinnerViNguon);
        spinnerViDich = findViewById(R.id.spinnerViDich);

        txtSoDuNguon = findViewById(R.id.txtSoDuNguon);
        txtSoDuDich = findViewById(R.id.txtSoDuDich);

        edtSoTienChuyen = findViewById(R.id.edtSoTienChuyen);
        edtNoiDung = findViewById(R.id.edtNoiDung);

        btnChuyenTien = findViewById(R.id.btnChuyenTien);
        btnBack = findViewById(R.id.btnBack);

        helper = new DatabaseHelper(this);
        db = helper.getWritableDatabase();

        NguoiDung user = new SessionManager(this).getUserDetails();

        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        nguoiDungId = user.getNguoiDungId();

        // Hai chiều chuyển tiền cố định
        String[] danhSachChieu = {
                "Tiền mặt",
                "Ngân hàng"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachChieu
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerViNguon.setAdapter(adapter);
        spinnerViDich.setAdapter(adapter);

        // Mặc định nguồn là Tiền mặt, đích là Ngân hàng
        spinnerViNguon.setSelection(0);
        spinnerViDich.setSelection(1);

        loadDanhSachVi();

        btnBack.setOnClickListener(v -> finish());

        spinnerViNguon.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {

                        // Nguồn Tiền mặt thì đích Ngân hàng và ngược lại
                        spinnerViDich.setSelection(position == 0 ? 1 : 0);
                        hienThiSoDu();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                });

        btnChuyenTien.setOnClickListener(v -> chuyenTien());
    }

    // Lấy đúng hai ví Tiền mặt và Ngân hàng
    private void loadDanhSachVi() {

        String sql =
                "SELECT vi_id, loai_vi, " +
                        "(so_du_ban_dau " +

                        "+ COALESCE((SELECT SUM(g.so_tien) FROM GIAO_DICH g " +
                        "WHERE g.vi_id = VI.vi_id " +
                        "AND g.nguoi_dung_id = VI.nguoi_dung_id " +
                        "AND g.loai_giao_dich = 'THU'), 0) " +

                        "- COALESCE((SELECT SUM(g.so_tien) FROM GIAO_DICH g " +
                        "WHERE g.vi_id = VI.vi_id " +
                        "AND g.nguoi_dung_id = VI.nguoi_dung_id " +
                        "AND g.loai_giao_dich = 'CHI'), 0) " +

                        "- COALESCE((SELECT SUM(g.so_tien) FROM GIAO_DICH g " +
                        "WHERE g.vi_id = VI.vi_id " +
                        "AND g.nguoi_dung_id = VI.nguoi_dung_id " +
                        "AND g.loai_giao_dich = 'CHUYEN'), 0) " +

                        "+ COALESCE((SELECT SUM(g.so_tien) FROM GIAO_DICH g " +
                        "WHERE g.vi_dich_id = VI.vi_id " +
                        "AND g.nguoi_dung_id = VI.nguoi_dung_id " +
                        "AND g.loai_giao_dich = 'CHUYEN'), 0)) AS so_du " +

                        "FROM VI " +
                        "WHERE nguoi_dung_id = ? AND da_an = 0";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{String.valueOf(nguoiDungId)}
        );

        while (cursor.moveToNext()) {

            long viId = cursor.getLong(0);
            String loaiVi = cursor.getString(1);
            long soDu = cursor.getLong(2);

            if ("TIEN_MAT".equals(loaiVi)) {
                idTienMat = viId;
                soDuTienMat = soDu;
            }

            if ("NGAN_HANG".equals(loaiVi)) {
                idNganHang = viId;
                soDuNganHang = soDu;
            }
        }

        cursor.close();

        if (idTienMat == -1 || idNganHang == -1) {
            Toast.makeText(this,
                    "Bạn cần có cả ví Tiền mặt và Ngân hàng",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        hienThiSoDu();
    }

    // Hiển thị số dư theo chiều chuyển
    private void hienThiSoDu() {

        if (idTienMat == -1 || idNganHang == -1) return;

        if (spinnerViNguon.getSelectedItemPosition() == 0) {

            txtSoDuNguon.setText(
                    "Số dư: " + dinhDangTien.format(soDuTienMat) + " đ"
            );

            txtSoDuDich.setText(
                    "Số dư: " + dinhDangTien.format(soDuNganHang) + " đ"
            );

        } else {

            txtSoDuNguon.setText(
                    "Số dư: " + dinhDangTien.format(soDuNganHang) + " đ"
            );

            txtSoDuDich.setText(
                    "Số dư: " + dinhDangTien.format(soDuTienMat) + " đ"
            );
        }
    }

    // Thực hiện chuyển tiền
    private void chuyenTien() {

        if (idTienMat == -1 || idNganHang == -1) {
            Toast.makeText(this, "Không tìm thấy hai ví",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int viNguon = spinnerViNguon.getSelectedItemPosition();

        long idNguon;
        long idDich;
        long soDuNguon;

        if (viNguon == 0) {
            idNguon = idTienMat;
            idDich = idNganHang;
            soDuNguon = soDuTienMat;
        } else {
            idNguon = idNganHang;
            idDich = idTienMat;
            soDuNguon = soDuNganHang;
        }

        String tien = edtSoTienChuyen.getText().toString().trim();

        if (tien.isEmpty()) {
            edtSoTienChuyen.setError("Vui lòng nhập số tiền");
            return;
        }

        long soTien;

        try {
            soTien = Long.parseLong(tien);
        } catch (NumberFormatException e) {
            edtSoTienChuyen.setError("Số tiền không hợp lệ");
            return;
        }

        if (soTien <= 0) {
            edtSoTienChuyen.setError("Số tiền phải lớn hơn 0");
            return;
        }

        if (soTien > soDuNguon) {
            edtSoTienChuyen.setError("Số dư không đủ");
            return;
        }

        String ngayHienTai = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        String noiDung = edtNoiDung.getText().toString().trim();

        ContentValues values = new ContentValues();

        values.put("nguoi_dung_id", nguoiDungId);
        values.put("vi_id", idNguon);
        values.put("vi_dich_id", idDich);
        values.putNull("danh_muc_id");

        values.put("loai_giao_dich", "CHUYEN");
        values.put("so_tien", soTien);
        values.put("phi_giao_dich", 0);

        values.put("ngay_giao_dich", ngayHienTai);
        values.put("tieu_de", "Chuyển tiền");
        values.put("ghi_chu", noiDung);

        long ketQua = db.insert("GIAO_DICH", null, values);

        if (ketQua != -1) {

            Toast.makeText(this,
                    "Chuyển tiền thành công",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Chuyển tiền thất bại",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (helper != null) {
            helper.close();
        }
    }
}
