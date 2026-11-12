package com.example.quanlytaichinhcanhan.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.adapter.ThongKeAdapter;
import com.example.quanlytaichinhcanhan.database.CategoryDao;
import com.example.quanlytaichinhcanhan.model.Category;
import com.example.quanlytaichinhcanhan.model.ThongKeItem;
import com.example.quanlytaichinhcanhan.util.PeriodPicker;
import com.example.quanlytaichinhcanhan.util.Utils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

// Giao diện 5: Thống kê của 1 danh mục (biểu đồ cột ngang)
public class CategoryStatisticsActivity extends AppCompatActivity {

    private CategoryDao dao;
    private Category danhMuc;
    private long danhMucId;
    private String tuNgay, denNgay;
    private String nhanKy = "Tháng này";
    private ThongKeAdapter adapter;

    private TextView tvNhanTong, tvTong, tvSoGd, tvNhanChiTiet, tvRong;
    private Button btnKy;
    private RecyclerView rv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_statistics);
        dao = new CategoryDao(this);

        danhMucId = getIntent().getLongExtra(Category.EXTRA_ID, -1);
        if (danhMucId <= 0) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvNhanTong = findViewById(R.id.tvNhanTong);
        tvTong = findViewById(R.id.tvTong);
        tvSoGd = findViewById(R.id.tvSoGd);
        tvNhanChiTiet = findViewById(R.id.tvNhanChiTiet);
        tvRong = findViewById(R.id.tvRong);
        btnKy = findViewById(R.id.btnKy);
        rv = findViewById(R.id.rvThongKe);
        adapter = new ThongKeAdapter();
        rv.setAdapter(adapter);

        String[] r = PeriodPicker.tinhKhoang(2);
        tuNgay = r[0];
        denNgay = r[1];

        btnKy.setOnClickListener(v -> PeriodPicker.hien(this, (nhan, tu, den) -> {
            nhanKy = nhan;
            tuNgay = tu;
            denNgay = den;
            taiDuLieu();
        }));

        taiDuLieu();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void taiDuLieu() {
        danhMuc = dao.getDanhMuc(danhMucId);
        if (danhMuc == null) {
            finish();
            return;
        }
        getSupportActionBar().setTitle("Thống kê - " + danhMuc.ten);
        btnKy.setText(nhanKy + " ▼");

        long[] r = dao.tongVaSoGd(danhMuc, tuNgay, denNgay);
        tvNhanTong.setText(danhMuc.laChi() ? "Tổng chi" : "Tổng thu");
        tvTong.setText(Utils.formatTien(r[0]));
        tvSoGd.setText(r[1] + " giao dịch");

        tvNhanChiTiet.setText(dao.coDanhMucCon(danhMuc.id)
                ? "Chi tiết theo danh mục con" : "Chi tiết theo tiêu đề giao dịch");

        List<ThongKeItem> ds = dao.thongKe(danhMuc, tuNgay, denNgay);
        adapter.setData(ds, r[0], Utils.parseMau(danhMuc.mauSac, 0xFF2196F3));
        rv.setVisibility(ds.isEmpty() ? View.GONE : View.VISIBLE);
        tvRong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
