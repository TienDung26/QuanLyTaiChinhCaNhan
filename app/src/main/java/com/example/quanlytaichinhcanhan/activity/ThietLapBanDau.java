package com.example.quanlytaichinhcanhan.activity;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ThietLapBanDau extends AppCompatActivity {
    Spinner spinnerWalletType;
    EditText etxtWalletName, etxtInitialBalance;
    Button btnCompleteSetup;
    ImageButton btnBack;
    int nguoiDungId =-1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_thietlapbandau);
        nguoiDungId = getIntent().getIntExtra("NGUOI_DUNG_ID", 1);
        addView();
        initEvents();
    }
    private void addView() {
        etxtWalletName = findViewById(R.id.etxtWalletName);
        etxtInitialBalance = findViewById(R.id.etxtInitialBalance);
        btnCompleteSetup = findViewById(R.id.btnCompleteSetup);
        spinnerWalletType = findViewById(R.id.spinnerWalletType);
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v->{
            Intent intent = new Intent(ThietLapBanDau.this, DangNhap.class);
            startActivity(intent);
            finish();
        });
        String[] currencies = {"Tiền mặt", "Tài khoản ngân hàng", "Khác"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, currencies);
        spinnerWalletType.setAdapter(adapter);
    }
    private void initEvents() {
        btnCompleteSetup.setOnClickListener(v->{
            String walletName = etxtWalletName.getText().toString().trim();
            String balanceStr = etxtInitialBalance.getText().toString().trim();
            String selectedTypeStr = spinnerWalletType.getSelectedItem().toString();
            if(walletName.isEmpty()||balanceStr.isEmpty()){
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin ví!", Toast.LENGTH_SHORT).show();
                return;
            }
            if(nguoiDungId ==-1){
                Toast.makeText(this, "Không tìm thấy người dùng", Toast.LENGTH_SHORT).show();
                return;
            }
            String loaiVi ="TIEN_MAT";
            if(selectedTypeStr.contains("ngân hàng")){
                loaiVi="NGAN_HANG";
            }else if(selectedTypeStr.contains("Khác")){
                loaiVi = "KHAC";
            }
            //xử lý chuỗi spinner thành mã tiền tệ
            long initialBalance = Long.parseLong(balanceStr);
            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            //lưu thông tin vào bảng ví
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            // Đếm xem trong bảng VI đang có bao nhiêu ví để ra số tiếp theo
            Cursor c = db.rawQuery("SELECT COUNT(*) FROM VI", null);
            int nextId = 1;
            if (c.moveToFirst()) {
                nextId = c.getInt(0) + 1;
            }
            c.close();
            ContentValues values = new ContentValues();
            values.put("nguoi_dung_id",nguoiDungId);
            values.put("ten_vi",walletName);
            values.put("loai_vi",loaiVi);
            values.put("so_du_ban_dau",initialBalance);
            values.put("da_an", 0);
            values.put("ngay_tao",currentDate);
            long rowId = db.insert("VI",null, values);
            db.close();
            dbHelper.close();
            if(rowId != -1){
                Toast.makeText(this, "Thiết lập ban đầu thành công!", Toast.LENGTH_SHORT).show();
                //chuyển sang trang chủ
                Intent intent = new Intent(ThietLapBanDau.this, HomeActivity.class);
                intent.putExtra("NGUOI_DUNG_ID", nguoiDungId);
                startActivity(intent);
                finish();
            }else {
                Toast.makeText(this, "Lỗi! nguoiDungId đang là: " + nguoiDungId, Toast.LENGTH_LONG).show();
            }
        });
    }
}
