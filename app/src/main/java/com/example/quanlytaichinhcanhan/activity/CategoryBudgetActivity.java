package com.example.quanlytaichinhcanhan.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.CategoryDao;
import com.example.quanlytaichinhcanhan.model.Budget;
import com.example.quanlytaichinhcanhan.model.Category;
import com.example.quanlytaichinhcanhan.util.PeriodPicker;
import com.example.quanlytaichinhcanhan.util.Utils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Giao diện 6: Ngân sách THÁNG HIỆN TẠI của 1 danh mục (bảng NGAN_SACH)
public class CategoryBudgetActivity extends AppCompatActivity {

    private CategoryDao dao;
    private Category danhMuc;
    private String tuNgay, denNgay;   // ngày đầu và ngày cuối của tháng này

    private TextView tvThang, tvDaDung, tvConLai, tvPhanTram, tvCanhBao;
    private TextInputLayout tilHanMuc, tilNguong;
    private TextInputEditText edtHanMuc, edtNguong;
    private MaterialSwitch swCanhBao;
    private ProgressBar progress;
    private Button btnLuu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_budget);
        dao = new CategoryDao(this);

        long id = getIntent().getLongExtra(Category.EXTRA_ID, -1);
        danhMuc = id > 0 ? dao.getDanhMuc(id) : null;
        if (danhMuc == null) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Ngân sách - " + danhMuc.ten);

        tvThang = findViewById(R.id.tvThang);
        tvDaDung = findViewById(R.id.tvDaDung);
        tvConLai = findViewById(R.id.tvConLai);
        tvPhanTram = findViewById(R.id.tvPhanTram);
        tvCanhBao = findViewById(R.id.tvCanhBao);
        tilHanMuc = findViewById(R.id.tilHanMuc);
        tilNguong = findViewById(R.id.tilNguong);
        edtHanMuc = findViewById(R.id.edtHanMuc);
        edtNguong = findViewById(R.id.edtNguong);
        swCanhBao = findViewById(R.id.swCanhBao);
        progress = findViewById(R.id.progress);
        btnLuu = findViewById(R.id.btnLuu);

        // Tháng hiện tại: từ ngày 1 đến ngày cuối tháng
        String[] thang = PeriodPicker.tinhKhoang(2);
        tuNgay = thang[0];
        denNgay = thang[1];
        tvThang.setText("Ngân sách tháng " + tuNgay.substring(5, 7) + "/" + tuNgay.substring(0, 4));

        // Chỉ đặt ngân sách cho danh mục Chi tiêu
        if (!danhMuc.laChi()) {
            edtHanMuc.setEnabled(false);
            edtNguong.setEnabled(false);
            swCanhBao.setEnabled(false);
            btnLuu.setEnabled(false);
            tvCanhBao.setText("Chỉ đặt ngân sách cho danh mục Chi tiêu.");
            return;
        }

        // Đổ dữ liệu ngân sách đã lưu (nếu có) vào form
        Budget b = dao.getNganSach(danhMuc.id, tuNgay, denNgay);
        if (b != null) {
            edtHanMuc.setText(String.valueOf(b.hanMuc));
            edtNguong.setText(String.valueOf(b.nguong));
            swCanhBao.setChecked(b.batCanhBao);
        } else {
            edtNguong.setText("80");   // mặc định giống cột nguong_canh_bao trong DB
            swCanhBao.setChecked(true);
        }
        hienThi(b);

        btnLuu.setOnClickListener(v -> luu());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void luu() {
        tilHanMuc.setError(null);
        tilNguong.setError(null);

        // Cho phép gõ "3.000.000": bỏ mọi ký tự không phải số
        String so = edtHanMuc.getText() == null ? ""
                : edtHanMuc.getText().toString().replaceAll("[^0-9]", "");
        if (so.isEmpty() || so.length() > 12 || Long.parseLong(so) <= 0) {
            tilHanMuc.setError("Nhập ngân sách lớn hơn 0 (tối đa 12 chữ số)");
            return;
        }
        long hanMuc = Long.parseLong(so);

        int nguong;
        try {
            nguong = Integer.parseInt(edtNguong.getText() == null ? ""
                    : edtNguong.getText().toString().trim());
        } catch (NumberFormatException e) {
            tilNguong.setError("Nhập số từ 1 đến 100");
            return;
        }
        if (nguong < 1 || nguong > 100) {
            tilNguong.setError("Nhập số từ 1 đến 100");
            return;
        }

        boolean ok = dao.luuNganSach(danhMuc.id, tuNgay, denNgay, hanMuc, nguong,
                swCanhBao.isChecked());
        if (ok) {
            Toast.makeText(this, "Đã lưu ngân sách", Toast.LENGTH_SHORT).show();
            hienThi(dao.getNganSach(danhMuc.id, tuNgay, denNgay));
        } else {
            Toast.makeText(this, "Không lưu được ngân sách", Toast.LENGTH_SHORT).show();
        }
    }

    // Hiện: đã dùng, còn lại, % tiến độ và dòng cảnh báo
    private void hienThi(Budget b) {
        // Đã dùng = tổng chi của danh mục (gộp con) trong tháng này, lấy từ GIAO_DICH
        long daDung = dao.tongVaSoGd(danhMuc, tuNgay, denNgay)[0];
        tvDaDung.setText(Utils.formatTien(daDung));

        if (b == null) {
            tvConLai.setText("-");
            progress.setProgress(0);
            tvPhanTram.setText("0%");
            tvCanhBao.setText("Chưa đặt ngân sách cho tháng này.");
            tvCanhBao.setTextColor(0xFF757575);
            return;
        }

        tvConLai.setText(Utils.formatTien(b.hanMuc - daDung));
        int pt = b.phanTram(daDung);
        progress.setProgress(Math.min(pt, 100));
        tvPhanTram.setText(pt + "%");

        if (daDung >= b.hanMuc) {
            tvCanhBao.setText("Bạn đã vượt ngân sách danh mục " + danhMuc.ten + ".");
            tvCanhBao.setTextColor(0xFFD32F2F);
        } else {
            tvCanhBao.setText("Bạn đã sử dụng " + pt + "% ngân sách.");
            // Đạt ngưỡng cảnh báo (nếu đang bật) thì đổi sang màu cam
            tvCanhBao.setTextColor(b.batCanhBao && pt >= b.nguong ? 0xFFEF6C00 : 0xFF2E7D32);
        }
    }
}
