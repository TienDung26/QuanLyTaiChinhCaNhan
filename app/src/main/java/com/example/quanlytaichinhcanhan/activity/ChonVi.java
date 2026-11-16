package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.View;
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

        // Lay so du tu Database
        loadSoDuVi();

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

            String tenVi;

            if (rbTienMat.isChecked()) {
                tenVi = "Tiền mặt";
            } else if (rbTaiKhoan.isChecked()) {
                tenVi = "Tài khoản";
            } else {
                Toast.makeText(
                        ChonVi.this,
                        "Hãy chọn nơi thanh toán/ nhận vào",
                        Toast.LENGTH_LONG
                ).show();
                return;
            }

            Intent intent = new Intent();
            intent.putExtra("tenVi", tenVi);
            setResult(RESULT_OK, intent);
            finish();
        });

        // Dong trang
        btnDong.setOnClickListener(v -> finish());
    }

    // Ham lay so du
    private void loadSoDuVi() {

        NguoiDung user = new SessionManager(this).getUserDetails();

        if (user == null) {
            Toast.makeText(this, "Không tìm thấy người dùng", Toast.LENGTH_SHORT).show();
            return;
        }

        int nguoiDungId = user.getNguoiDungId();

        DatabaseHelper helper = new DatabaseHelper(this);
        SQLiteDatabase db = helper.getReadableDatabase();

        // Tien mat
        Cursor c1 = db.rawQuery(
                "SELECT COALESCE(SUM(so_du_ban_dau), 0) " +
                        "FROM VI WHERE nguoi_dung_id = ? " +
                        "AND loai_vi = ? AND da_an = 0",
                new String[]{
                        String.valueOf(nguoiDungId), "TIEN_MAT"
                }
        );

        long tienMat = 0;
        if (c1.moveToFirst()) {
            tienMat = c1.getLong(0);
        }
        c1.close();

        // Ngan hang
        Cursor c2 = db.rawQuery(
                "SELECT COALESCE(SUM(so_du_ban_dau), 0) " +
                        "FROM VI WHERE nguoi_dung_id = ? " +
                        "AND loai_vi = ? AND da_an = 0",
                new String[]{
                        String.valueOf(nguoiDungId), "NGAN_HANG"
                }
        );

        long taiKhoan = 0;
        if (c2.moveToFirst()) {
            taiKhoan = c2.getLong(0);
        }
        c2.close();

        // Dinh dang tien
        NumberFormat format = NumberFormat.getInstance(
                new Locale("vi", "VN")
        );

        tvSoDuTienMat.setText(format.format(tienMat) + " đ");
        tvSoDuTaiKhoan.setText(format.format(taiKhoan) + " đ");

        db.close();
        helper.close();
    }
}
