package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.example.quanlytaichinhcanhan.MainActivity;
import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;
import com.example.quanlytaichinhcanhan.model.NguoiDung;


public class DangNhap extends AppCompatActivity {
    EditText etxtEmail, etxtPass;
    Button btnDangnhap;
    ImageButton btnVantay;
    TextView tvGoToRegister, tvForgotPassword;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dangnhap);
        addView();
    }

    private void addView() {
        sessionManager = new SessionManager(this);
        etxtEmail = findViewById(R.id.etxtEmail);
        etxtPass = findViewById(R.id.etxtPass);
        btnDangnhap = findViewById(R.id.btnDangnhap);
        btnVantay = findViewById(R.id.btnVantay);
        btnVantay.setOnClickListener(v->{
            XuLyVanTay(v);
        });
        tvGoToRegister = findViewById(R.id.tvGoToRegister);
        tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(DangNhap.this, DangKy.class));
        });

        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(DangNhap.this, QuenMatKhau.class);
            startActivity(intent);
            finish();
        });
    }

    public void XuLyDangNhap(View view) {
        String email = etxtEmail.getText().toString().trim();
        String pass = etxtPass.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ Email và Mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM NGUOI_DUNG WHERE email = ? AND mat_khau_hash = ?", new String[]{email, pass});

        if (cursor.moveToFirst()) {
            int userId = cursor.getInt(cursor.getColumnIndexOrThrow("nguoi_dung_id"));
            String fullName = cursor.getString(cursor.getColumnIndexOrThrow("ho_ten"));

            // Khởi tạo Model NguoiDung từ kết quả truy vấn cơ sở dữ liệu
            NguoiDung currentUser = new NguoiDung(userId, email, fullName);

            // Kiểm tra số lượng ví của user
            Cursor cursorVi = db.rawQuery("SELECT COUNT(*) FROM VI WHERE nguoi_dung_id = ?", new String[]{String.valueOf(userId)});
            int walletCount = 0;
            if (cursorVi.moveToFirst()) {
                walletCount = cursorVi.getInt(0);
            }
            cursorVi.close();
            cursor.close();
            db.close();
            // Lưu phiên đăng nhập thông qua SessionManager bằng đối tượng Model
            sessionManager.createLoginSession(currentUser);
            Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

            Intent intent;
            if (walletCount > 0) {
                intent = new Intent(DangNhap.this, HomeActivity.class);
            } else {
                intent = new Intent(DangNhap.this, ThietLapBanDau.class);
                intent.putExtra("NGUOI_DUNG_ID", userId);
            }
            startActivity(intent);
            finish();
        } else {
            cursor.close();
            db.close();
            Toast.makeText(this, "Sai Email hoặc Mật khẩu!", Toast.LENGTH_SHORT).show();
        }
    }

    public void XuLyVanTay(View view) {
        // Tự động lấy email đã được lưu ngầm trên thiết bị từ lần đăng nhập trước
        String email = sessionManager.getSavedEmail();
        // Nếu máy chưa từng đăng nhập tài khoản nào trước đó
        if (email.isEmpty()) {
            Toast.makeText(this, "Chưa có tài khoản ghi nhớ! Vui lòng đăng nhập bằng mật khẩu ở lần đầu tiên.", Toast.LENGTH_LONG).show();
            return;
        }
        // Tiến hành mở CSDL và xác thực tài khoản tự động bằng email đã lưu
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM NGUOI_DUNG WHERE email = ?", new String[]{email});

        int userId = -1;
        String fullName = email.contains("@") ? email.split("@")[0] : email;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow("nguoi_dung_id"));
            fullName = cursor.getString(cursor.getColumnIndexOrThrow("ho_ten"));
        }
        cursor.close();

        if (userId == -1) {
            Toast.makeText(this, "Tài khoản lưu trữ không còn tồn tại trong hệ thống!", Toast.LENGTH_SHORT).show();
            db.close();
            dbHelper.close();
            return;
        }

        NguoiDung currentUser = new NguoiDung(userId, email, fullName);

        // Kiểm tra xem tài khoản này đã có ví chưa để chuyển hướng phù hợp
        Cursor cursorVi = db.rawQuery("SELECT COUNT(*) FROM VI WHERE nguoi_dung_id = ?", new String[]{String.valueOf(userId)});
        int walletCount = 0;
        if (cursorVi.moveToFirst()) {
            walletCount = cursorVi.getInt(0);
        }
        cursorVi.close();
        db.close();
        dbHelper.close();

        // Cập nhật lại phiên làm việc
        sessionManager.createLoginSession(currentUser);
        Toast.makeText(this, "Đăng nhập vân tay thành công!", Toast.LENGTH_SHORT).show();
        // Chuyển màn hình mà không cần nhập liệu
        Intent intent;
        if (walletCount > 0) {
            intent = new Intent(DangNhap.this, HomeActivity.class);
        } else {
            intent = new Intent(DangNhap.this, ThietLapBanDau.class);
            intent.putExtra("NGUOI_DUNG_ID", userId);
        }
        startActivity(intent);
        finish();
    }
}
