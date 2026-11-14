package com.example.quanlytaichinhcanhan.activity;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

public class DangKy extends AppCompatActivity {
    EditText etxtFullName, etxtEmail, etxtRegPass, etxtBackPass;
    CheckBox cbTerms;
    Button btnDangKy;
    ImageButton btnBack, btnFaceId;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dangky);
        addView();
        initEvents();
    }
    private void addView() {
        etxtFullName = findViewById(R.id.etxtFullName);
        etxtEmail = findViewById(R.id.etxtEmail);
        etxtRegPass = findViewById(R.id.etxtRegPass);
        etxtBackPass = findViewById(R.id.etxtBackPass);
        cbTerms = findViewById(R.id.cbTerms);
        btnDangKy = findViewById(R.id.btnDangKy);
        btnBack = findViewById(R.id.btnBack);
    }
    private void initEvents() {
        //nút quay lại trang đăng nhập
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(DangKy.this, DangNhap.class);
            startActivity(intent);
            finish();
        });
        //xử lý sự kiện khi bấm đăng ký
        btnDangKy.setOnClickListener(v -> {
            String fullName = etxtFullName.getText().toString().trim();
            String email = etxtEmail.getText().toString().trim();
            String pass = etxtRegPass.getText().toString().trim();
            String backpass = etxtBackPass.getText().toString().trim();
            //kiểm tra xem đã nhập đầy đủ thông tin chưa
            if (fullName.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(DangKy.this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }
            if(!pass.equals(backpass)){
                Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
                etxtBackPass.requestFocus();
                return;
            }
            //kiểm tra xem đã tích chọn đồng ý điều khoản chưa
            if (!cbTerms.isChecked()) {
                Toast.makeText(DangKy.this, "Bạn phải đồng ý với điều khoản trên!", Toast.LENGTH_SHORT).show();
                return;
            }
            //lưu thông tin vào SQLite
            DatabaseHelper dbHelper = new DatabaseHelper(DangKy.this);
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("email", email);
            values.put("mat_khau_hash", pass);
            values.put("ho_ten", fullName);
            long newRowId = db.insert("NGUOI_DUNG", null, values);
            //đóng db sau khi sd xong
            db.close();
            dbHelper.close();
            if (newRowId != -1) {
                Toast.makeText(DangKy.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(DangKy.this, DangNhap.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(DangKy.this, "Email này đã tồn tại!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
