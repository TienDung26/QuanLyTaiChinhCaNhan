package com.example.quanlytaichinhcanhan.activity;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

public class QuenMatKhau extends AppCompatActivity {
    EditText etxtResetEmail, etxtNewPass;
    Button btnResetPass, btnBackToLogin;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quenmatkhau);
        addViews();
        initEvent();
    }
    private void addViews() {
        etxtNewPass = findViewById(R.id.etxtNewPass);
        etxtResetEmail = findViewById(R.id.etxtResetEmail);
        btnResetPass = findViewById(R.id.btnResetPass);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        btnBackToLogin.setOnClickListener(v->{
            Intent intent = new Intent(QuenMatKhau.this, DangNhap.class);
            startActivity(intent);
            finish();
        });
    }
    private void initEvent() {
        btnResetPass.setOnClickListener(v->{
            String email = etxtResetEmail.getText().toString().trim();
            String newPass = etxtNewPass.getText().toString().trim();
            if(email.isEmpty()||newPass.isEmpty()){
                Toast.makeText(this, "Vui lòng nhập email và mật khẩu mới!", Toast.LENGTH_SHORT).show();
                return;
            }
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            Cursor cursor = db.rawQuery("SELECT*FROM NGUOI_DUNG WHERE email = ?", new String[]{email});
            if(cursor.getCount()>0){
                ContentValues values = new ContentValues();
                values.put("mat_khau_hash", newPass);
                int rowAffected = db.update("NGUOI_DUNG",values, "email=?", new String[]{email});
                cursor.close();
                db.close();
                dbHelper.close();
                if(rowAffected>0){
                    Toast.makeText(this, "Đổi mật khẩu thành công! Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(QuenMatKhau.this, DangNhap.class);
                    startActivity(intent);
                    finish();
                }
            }else{
                cursor.close();
                db.close();
                dbHelper.close();
                Toast.makeText(this, "Email chưa được đăng ký trong hệ thống!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
