
package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.model.NguoiDung;

import java.text.NumberFormat;
import java.util.Locale;

public class ChonVi extends AppCompatActivity {

    RadioButton rbTienMat, rbTaiKhoan;
    TextView tvSoDuTienMat, tvSoDuTaiKhoan;
    Button btnXacNhan;
    ImageView btnDong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chon_vi);

        // Anh xa
        rbTienMat = findViewById(R.id.rbTienMat);
        tvSoDuTienMat = findViewById(R.id.tvSoDuTienMat);

        rbTaiKhoan = findViewById(R.id.rbTaiKhoan);
        tvSoDuTaiKhoan = findViewById(R.id.tvSoDuTaiKhoan);

        btnXacNhan = findViewById(R.id.btnXacNhan);
        btnDong = findViewById(R.id.btnDong);

        // Mac dinh chon tien mat
        rbTienMat.setChecked(true);

        // Chi cho phep chon mot vi
        rbTienMat.setOnClickListener(v -> {
            rbTienMat.setChecked(true);
            rbTaiKhoan.setChecked(false);
        });

        rbTaiKhoan.setOnClickListener(v -> {
            rbTaiKhoan.setChecked(true);
            rbTienMat.setChecked(false);
        });

        // Xac nhan vi
        btnXacNhan.setOnClickListener(v -> {

            String loaiVi;

            if (rbTienMat.isChecked()) {
                loaiVi = "TIEN_MAT";
            } else if (rbTaiKhoan.isChecked()) {
                loaiVi = "NGAN_HANG";
            } else {
                Toast.makeText(
                        ChonVi.this,
                        "Hãy chọn nơi thanh toán/ nhận vào",
                        Toast.LENGTH_LONG
                ).show();
                return;
            }

            // Lay nguoi dung dang dang nhap
            NguoiDung user = new SessionManager(this).getUserDetails();

            if (user == null) {
                Toast.makeText(this, "Không tìm thấy người dùng",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Tim hoac tao vi trong database
            DatabaseHelper helper = new DatabaseHelper(this);
            SQLiteDatabase db = helper.getWritableDatabase();

            Cursor cursor = db.rawQuery(
                    "SELECT vi_id FROM VI " +
                            "WHERE nguoi_dung_id = ? AND loai_vi = ? AND da_an = 0 LIMIT 1",
                    new String[]{
                            String.valueOf(user.getNguoiDungId()),
                            loaiVi
                    }
            );

            long viId = -1;

            // Neu da co vi thi lay ID
            if (cursor.moveToFirst()) {
                viId = cursor.getLong(0);
            }

            cursor.close();

            // Neu chua co vi thi tao vi moi voi so du 0
            if (viId == -1) {

                ContentValues values = new ContentValues();

                values.put("nguoi_dung_id", user.getNguoiDungId());

                if (loaiVi.equals("TIEN_MAT")) {
                    values.put("ten_vi", "Tiền mặt");
                } else {
                    values.put("ten_vi", "Ngân hàng");
                }

                values.put("loai_vi", loaiVi);
                values.put("so_du_ban_dau", 0);
                values.put("da_an", 0);

                viId = db.insert("VI", null, values);
            }

            db.close();
            helper.close();

            // Kiem tra tao vi thanh cong
            if (viId != -1) {

                Intent intent = new Intent();
                intent.putExtra("viId", viId);

                if (loaiVi.equals("TIEN_MAT")) {
                    intent.putExtra("tenVi", "Tiền mặt");
                } else {
                    intent.putExtra("tenVi", "Tài khoản");
                }

                setResult(RESULT_OK, intent);
                finish();

            } else {
                Toast.makeText(this, "Không thể tạo hoặc tìm ví",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Dong trang
        btnDong.setOnClickListener(v -> finish());
    }

    // Cap nhat so du moi khi quay lai trang
    @Override
    protected void onResume() {
        super.onResume();
        loadSoDuVi();
    }

    // Ham lay so du tu Database
    private void loadSoDuVi() {

        NguoiDung user = new SessionManager(this).getUserDetails();

        if (user == null) {
            Toast.makeText(this, "Không tìm thấy người dùng",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int nguoiDungId = user.getNguoiDungId();

        DatabaseHelper helper = new DatabaseHelper(this);
        SQLiteDatabase db = helper.getReadableDatabase();

        // Lay so du tien mat
        long tienMat = getSoDuTheoLoai(db, nguoiDungId, "TIEN_MAT");

        // Lay so du ngan hang
        long taiKhoan = getSoDuTheoLoai(db, nguoiDungId, "NGAN_HANG");

        // Dinh dang tien
        NumberFormat format = NumberFormat.getInstance(
                new Locale("vi", "VN")
        );

        tvSoDuTienMat.setText(format.format(tienMat) + " đ");
        tvSoDuTaiKhoan.setText(format.format(taiKhoan) + " đ");

        db.close();
        helper.close();
    }

    // Tinh so du cua cac vi theo loai
    private long getSoDuTheoLoai(
            SQLiteDatabase db,
            int nguoiDungId,
            String loaiVi
    ) {

        String sql =
                "SELECT COALESCE(SUM(v.so_du_ban_dau + " +
                        "COALESCE((" +
                        "SELECT SUM(CASE " +
                        "WHEN g.loai_giao_dich = 'THU' THEN g.so_tien " +
                        "WHEN g.loai_giao_dich = 'CHI' THEN -g.so_tien " +
                        "ELSE 0 END) " +
                        "FROM GIAO_DICH g " +
                        "WHERE g.vi_id = v.vi_id " +
                        "AND g.nguoi_dung_id = v.nguoi_dung_id" +
                        "), 0)), 0) " +
                        "FROM VI v " +
                        "WHERE v.nguoi_dung_id = ? " +
                        "AND v.loai_vi = ? " +
                        "AND v.da_an = 0";

        Cursor cursor = db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(nguoiDungId),
                        loaiVi
                }
        );

        long soDu = 0;

        if (cursor.moveToFirst()) {
            soDu = cursor.getLong(0);
        }

        cursor.close();

        return soDu;
    }
}
