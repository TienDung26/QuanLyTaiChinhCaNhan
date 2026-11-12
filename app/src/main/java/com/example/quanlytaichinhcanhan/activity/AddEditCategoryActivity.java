package com.example.quanlytaichinhcanhan.activity;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.CategoryDao;
import com.example.quanlytaichinhcanhan.model.Category;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

// Giao diện 2: Thêm / Sửa danh mục (dùng chung 1 Activity)
// Không có extra EXTRA_ID => Thêm. Có EXTRA_ID => Sửa danh mục đó.
public class AddEditCategoryActivity extends AppCompatActivity {

    private static final String[] ICONS = {"🍜", "🏠", "🚗", "🛒", "🎮", "💊", "☕", "💰",
            "🎁", "✈️", "📚", "👕", "💼", "📈"};
    private static final String[] MAUS = {"#F44336", "#E91E63", "#9C27B0", "#3F51B5",
            "#2196F3", "#009688", "#4CAF50", "#FF9800", "#795548", "#607D8B"};

    private CategoryDao dao;
    private long editId = -1;
    private Category dangSua;
    private final List<Long> chaIds = new ArrayList<>(); // danh_muc_id của từng dòng trong Spinner

    private TextInputLayout tilTen;
    private TextInputEditText edtTen;
    private RadioGroup rgLoai;
    private RadioButton rbThu, rbChi;
    private TextView tvGhiChuLoai;
    private View layoutCha;
    private Spinner spnCha;
    private ChipGroup cgIcon, cgMau;
    private MaterialSwitch swHoatDong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_category);
        dao = new CategoryDao(this);
        editId = getIntent().getLongExtra(Category.EXTRA_ID, -1);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(editId > 0 ? "Chỉnh sửa danh mục" : "Thêm danh mục");

        tilTen = findViewById(R.id.tilTen);
        edtTen = findViewById(R.id.edtTen);
        rgLoai = findViewById(R.id.rgLoai);
        rbThu = findViewById(R.id.rbThu);
        rbChi = findViewById(R.id.rbChi);
        tvGhiChuLoai = findViewById(R.id.tvGhiChuLoai);
        layoutCha = findViewById(R.id.layoutCha);
        spnCha = findViewById(R.id.spnCha);
        cgIcon = findViewById(R.id.cgIcon);
        cgMau = findViewById(R.id.cgMau);
        swHoatDong = findViewById(R.id.swHoatDong);
        Button btnLuu = findViewById(R.id.btnLuu);

        taoChipIcon();
        taoChipMau();

        if (editId > 0) {
            dangSua = dao.getDanhMuc(editId);
            if (dangSua == null) {
                Toast.makeText(this, "Không tìm thấy danh mục", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            edtTen.setText(dangSua.ten);
            rgLoai.check(dangSua.laChi() ? R.id.rbChi : R.id.rbThu);
            swHoatDong.setChecked(!dangSua.daAn);
            chonChip(cgIcon, dangSua.bieuTuong);
            chonChip(cgMau, dangSua.mauSac);

            // Đã có giao dịch / danh mục con thì không cho đổi loại (tránh sai dữ liệu)
            if (dao.lyDoKhongXoa(editId) != null) {
                rbThu.setEnabled(false);
                rbChi.setEnabled(false);
                tvGhiChuLoai.setVisibility(View.VISIBLE);
            }
            // Danh mục đang là cha của danh mục khác thì không được làm con
            if (dao.coDanhMucCon(editId)) layoutCha.setVisibility(View.GONE);
        }

        napDanhSachCha(layLoai(), dangSua == null ? 0 : dangSua.chaId);
        // Đổi loại thì nạp lại danh sách cha (cha phải cùng loại)
        rgLoai.setOnCheckedChangeListener((g, id) -> napDanhSachCha(layLoai(), 0));

        btnLuu.setOnClickListener(v -> luu());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private String layLoai() {
        return rgLoai.getCheckedRadioButtonId() == R.id.rbThu ? "THU" : "CHI";
    }

    private void taoChipIcon() {
        for (String icon : ICONS) {
            Chip chip = new Chip(this);
            chip.setText(icon);
            chip.setTextSize(20);
            chip.setCheckable(true);
            chip.setTag(icon);
            cgIcon.addView(chip);
        }
    }

    private void taoChipMau() {
        for (String mau : MAUS) {
            Chip chip = new Chip(this);
            chip.setText("    ");
            chip.setTextColor(Color.WHITE);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor(mau)));
            chip.setTag(mau);
            // Chip được chọn thì hiện dấu ✓
            chip.setOnCheckedChangeListener((b, checked) -> chip.setText(checked ? " ✓ " : "    "));
            cgMau.addView(chip);
        }
    }

    private void chonChip(ChipGroup g, String giaTri) {
        if (giaTri == null) return;
        for (int i = 0; i < g.getChildCount(); i++) {
            Chip c = (Chip) g.getChildAt(i);
            if (giaTri.equals(c.getTag())) c.setChecked(true);
        }
    }

    private String layGiaTri(ChipGroup g, String macDinh) {
        View v = g.findViewById(g.getCheckedChipId());
        if (v == null || v.getTag() == null) return macDinh;
        return v.getTag().toString();
    }

    // Nạp Spinner "Danh mục cha": các danh mục gốc cùng loại (trừ chính nó)
    private void napDanhSachCha(String loai, long chonId) {
        List<Category> ds = dao.getDanhMucCha(loai, editId > 0 ? editId : 0);
        chaIds.clear();
        List<String> ten = new ArrayList<>();
        chaIds.add(0L);
        ten.add("Không có (danh mục gốc)");
        int viTri = 0;
        for (Category c : ds) {
            chaIds.add(c.id);
            ten.add(c.ten);
            if (c.id == chonId) viTri = chaIds.size() - 1;
        }
        ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ten);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCha.setAdapter(ad);
        spnCha.setSelection(viTri);
    }

    private void luu() {
        tilTen.setError(null);
        String ten = edtTen.getText() == null ? "" : edtTen.getText().toString().trim();

        // --- Validation ---
        if (ten.isEmpty()) {
            tilTen.setError("Vui lòng nhập tên danh mục");
            return;
        }
        if (rgLoai.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Vui lòng chọn loại danh mục", Toast.LENGTH_SHORT).show();
            return;
        }
        String loai = layLoai();
        if (dao.trungTen(ten, loai, editId > 0 ? editId : 0)) {
            tilTen.setError("Tên danh mục đã tồn tại");
            return;
        }

        // Không chọn icon/màu thì giữ giá trị cũ (khi sửa) hoặc dùng mặc định (khi thêm)
        String iconCu = (dangSua != null && dangSua.bieuTuong != null && !dangSua.bieuTuong.isEmpty())
                ? dangSua.bieuTuong : "📁";
        String mauCu = (dangSua != null && dangSua.mauSac != null && !dangSua.mauSac.isEmpty())
                ? dangSua.mauSac : "#9E9E9E";
        String icon = layGiaTri(cgIcon, iconCu);
        String mau = layGiaTri(cgMau, mauCu);

        int vt = spnCha.getSelectedItemPosition();
        long chaId = (vt >= 0 && vt < chaIds.size()) ? chaIds.get(vt) : 0;
        boolean daAn = !swHoatDong.isChecked();

        boolean ok = editId > 0
                ? dao.sua(editId, ten, loai, icon, mau, chaId, daAn)
                : dao.them(ten, loai, icon, mau, chaId, daAn);

        if (ok) {
            Toast.makeText(this, "Đã lưu danh mục", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish(); // quay lại danh sách (danh sách tự tải lại ở onResume)
        } else {
            Toast.makeText(this, "Không lưu được, vui lòng thử lại", Toast.LENGTH_SHORT).show();
        }
    }
}
