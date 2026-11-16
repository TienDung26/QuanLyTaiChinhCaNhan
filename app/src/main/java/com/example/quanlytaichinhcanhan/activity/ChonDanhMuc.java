
package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.CategoryDao;
import com.example.quanlytaichinhcanhan.model.Category;
import com.example.quanlytaichinhcanhan.model.NguoiDung;

import java.util.ArrayList;
import java.util.List;

public class ChonDanhMuc extends AppCompatActivity {

    LinearLayout layoutDanhMuc;
    ImageView btnDong;
    Button btnXacNhan;

    List<Category> danhSach = new ArrayList<>();

    int viTriChon = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chon_danh_muc);

        layoutDanhMuc = findViewById(R.id.layoutDanhMuc);
        btnDong = findViewById(R.id.btnDong);
        btnXacNhan = findViewById(R.id.btnXacNhan);

        // Nhận loại giao dịch
        String loai = getIntent().getStringExtra("LOAI_GIAO_DICH");

        if (loai == null) {
            loai = "CHI";
        }

        // Khởi tạo danh mục mặc định
        CategoryDao dao = new CategoryDao(this);

        NguoiDung user = new SessionManager(this).getUserDetails();

        if (user != null) {
            dao.taoDanhMucMacDinh(user.getNguoiDungId());
        }

        // Lấy danh mục từ database
        List<Category> ketQua = dao.getDanhSach(loai, null);

        // Chỉ lấy danh mục chưa bị ẩn
        for (Category c : ketQua) {
            if (!c.daAn) {
                danhSach.add(c);
            }
        }

        // Hiển thị danh mục
        hienThiDanhMuc();

        // Đóng trang
        btnDong.setOnClickListener(v -> finish());

        // Xác nhận
        btnXacNhan.setOnClickListener(v -> {

            if (danhSach.isEmpty()) {
                Toast.makeText(this, "Không có danh mục",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Category c = danhSach.get(viTriChon);

            Intent intent = new Intent();
            intent.putExtra(Category.EXTRA_ID, c.id);
            intent.putExtra("TEN_DANH_MUC", c.ten);

            setResult(RESULT_OK, intent);
            finish();
        });
    }

    // Hiển thị danh sách danh mục
    private void hienThiDanhMuc() {

        layoutDanhMuc.removeAllViews();

        for (int i = 0; i < danhSach.size(); i++) {

            Category c = danhSach.get(i);

            View item = getLayoutInflater().inflate(
                    R.layout.item_danh_muc,
                    layoutDanhMuc,
                    false
            );

            CardView card = item.findViewById(R.id.cardDanhMuc);
            TextView tvIcon = item.findViewById(R.id.tvIconDanhMuc);
            TextView tvTen = item.findViewById(R.id.tvTenDanhMuc);
            RadioButton rb = item.findViewById(R.id.rbChonDanhMuc);

            tvIcon.setText(c.bieuTuong);
            tvTen.setText(c.ten);

            // Kiểm tra danh mục được chọn
            rb.setChecked(i == viTriChon);

            if (i == viTriChon) {
                card.setCardBackgroundColor(Color.parseColor("#DDF5EA"));
            } else {
                card.setCardBackgroundColor(Color.WHITE);
            }

            // Khi bấm vào danh mục
            final int viTri = i;

            card.setOnClickListener(v -> {
                viTriChon = viTri;
                hienThiDanhMuc();
            });

            layoutDanhMuc.addView(item);
        }
    }
}
