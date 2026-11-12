package com.example.quanlytaichinhcanhan.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.adapter.TransactionAdapter;
import com.example.quanlytaichinhcanhan.database.CategoryDao;
import com.example.quanlytaichinhcanhan.dialog.TransactionDetailBottomSheet;
import com.example.quanlytaichinhcanhan.model.Budget;
import com.example.quanlytaichinhcanhan.model.Category;
import com.example.quanlytaichinhcanhan.model.Transaction;
import com.example.quanlytaichinhcanhan.util.PeriodPicker;
import com.example.quanlytaichinhcanhan.util.Utils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

// Giao diện 3: Chi tiết danh mục
// Nhận danh_muc_id qua Intent (Category.EXTRA_ID), chỉ hiện giao dịch của danh mục đó.
public class CategoryDetailActivity extends AppCompatActivity
        implements TransactionDetailBottomSheet.OnChangedListener {

    private CategoryDao dao;
    private Category danhMuc;
    private long danhMucId;
    private String tuNgay, denNgay;
    private String nhanKy = "Tháng này";
    private TransactionAdapter adapter;

    private TextView tvIcon, tvTen, tvLoai, tvNhanTong, tvTong, tvSoGd, tvCanhBao, tvRong;
    private Button btnKy, btnNganSach;
    private RecyclerView rv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_detail);
        dao = new CategoryDao(this);

        // Lấy danh_muc_id do màn danh sách truyền sang
        danhMucId = getIntent().getLongExtra(Category.EXTRA_ID, -1);
        if (danhMucId <= 0) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvIcon = findViewById(R.id.tvIcon);
        tvTen = findViewById(R.id.tvTen);
        tvLoai = findViewById(R.id.tvLoai);
        tvNhanTong = findViewById(R.id.tvNhanTong);
        tvTong = findViewById(R.id.tvTong);
        tvSoGd = findViewById(R.id.tvSoGd);
        tvCanhBao = findViewById(R.id.tvCanhBao);
        tvRong = findViewById(R.id.tvRong);
        btnKy = findViewById(R.id.btnKy);
        btnNganSach = findViewById(R.id.btnNganSach);
        Button btnThongKe = findViewById(R.id.btnThongKe);
        rv = findViewById(R.id.rvGiaoDich);

        // Nhấn vào giao dịch -> mở bottom sheet chi tiết giao dịch
        adapter = new TransactionAdapter((Transaction t) ->
                TransactionDetailBottomSheet.newInstance(t.id)
                        .show(getSupportFragmentManager(), "chi_tiet_giao_dich"));
        rv.setAdapter(adapter);

        // Mặc định: tháng này
        String[] r = PeriodPicker.tinhKhoang(2);
        tuNgay = r[0];
        denNgay = r[1];

        btnKy.setOnClickListener(v -> PeriodPicker.hien(this, (nhan, tu, den) -> {
            nhanKy = nhan;
            tuNgay = tu;
            denNgay = den;
            taiDuLieu();
        }));

        btnThongKe.setOnClickListener(v -> {
            Intent i = new Intent(this, CategoryStatisticsActivity.class);
            i.putExtra(Category.EXTRA_ID, danhMucId);
            startActivity(i);
        });
        btnNganSach.setOnClickListener(v -> {
            Intent i = new Intent(this, CategoryBudgetActivity.class);
            i.putExtra(Category.EXTRA_ID, danhMucId);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (danhMucId > 0) taiDuLieu();   // tải lại khi quay về từ màn ngân sách...
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // Được gọi từ TransactionDetailBottomSheet sau khi xóa giao dịch
    @Override
    public void onDaThayDoi() {
        taiDuLieu();
    }

    private void taiDuLieu() {
        danhMuc = dao.getDanhMuc(danhMucId);
        if (danhMuc == null) {   // danh mục đã bị xóa
            finish();
            return;
        }
        getSupportActionBar().setTitle(danhMuc.ten);

        tvIcon.setText(danhMuc.bieuTuong == null || danhMuc.bieuTuong.isEmpty()
                ? "📁" : danhMuc.bieuTuong);
        tvIcon.setBackground(Utils.nenTron(danhMuc.mauSac));
        tvTen.setText(danhMuc.ten);
        tvLoai.setText(danhMuc.tenLoai());
        btnNganSach.setVisibility(danhMuc.laChi() ? View.VISIBLE : View.GONE);
        btnKy.setText(nhanKy + " ▼");

        // Tổng tiền + số giao dịch trong khoảng thời gian đang chọn
        long[] r = dao.tongVaSoGd(danhMuc, tuNgay, denNgay);
        tvNhanTong.setText(danhMuc.laChi() ? "Tổng chi" : "Tổng thu");
        tvTong.setText(Utils.formatTien(r[0]));
        tvSoGd.setText(r[1] + " giao dịch");

        List<Transaction> ds = dao.getGiaoDich(danhMuc, tuNgay, denNgay);
        adapter.setData(ds);
        rv.setVisibility(ds.isEmpty() ? View.GONE : View.VISIBLE);
        tvRong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);

        hienCanhBao();
    }

    // Cảnh báo ngân sách THÁNG NÀY (không phụ thuộc bộ lọc thời gian)
    private void hienCanhBao() {
        tvCanhBao.setVisibility(View.GONE);
        if (!danhMuc.laChi()) return;

        String[] thang = PeriodPicker.tinhKhoang(2);
        Budget b = dao.getNganSach(danhMuc.id, thang[0], thang[1]);
        if (b == null) return;

        long daDung = dao.tongVaSoGd(danhMuc, thang[0], thang[1])[0];
        if (daDung >= b.hanMuc) {
            tvCanhBao.setText("Bạn đã vượt ngân sách danh mục " + danhMuc.ten + " tháng này.");
            tvCanhBao.setTextColor(0xFFD32F2F);
            tvCanhBao.setVisibility(View.VISIBLE);
        } else if (b.batCanhBao && b.phanTram(daDung) >= b.nguong) {
            tvCanhBao.setText("Bạn đã sử dụng " + b.phanTram(daDung) + "% ngân sách tháng này.");
            tvCanhBao.setTextColor(0xFFEF6C00);
            tvCanhBao.setVisibility(View.VISIBLE);
        }
    }
}
