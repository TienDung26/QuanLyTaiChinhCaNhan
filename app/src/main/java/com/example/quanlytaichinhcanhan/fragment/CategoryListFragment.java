package com.example.quanlytaichinhcanhan.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.activity.AddEditCategoryActivity;
import com.example.quanlytaichinhcanhan.activity.CategoryDetailActivity;
import com.example.quanlytaichinhcanhan.adapter.CategoryAdapter;
import com.example.quanlytaichinhcanhan.database.CategoryDao;
import com.example.quanlytaichinhcanhan.model.Category;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

// Giao diện 1: Danh sách danh mục (nằm trong mục "Danh mục" của thanh điều hướng)
public class CategoryListFragment extends Fragment implements CategoryAdapter.Listener {

    private CategoryDao dao;
    private CategoryAdapter adapter;
    private String loai = null;   // null = tất cả, "THU", "CHI"
    private String tuKhoa = "";

    private RecyclerView rv;
    private View layoutEmpty;
    private TextView tvEmpty;
    private Button btnEmptyAdd;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_category_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        dao = new CategoryDao(requireContext());

        MaterialToolbar toolbar = v.findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_category_list);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_them) {
                moThem();
                return true;
            }
            return false;
        });

        rv = v.findViewById(R.id.rvDanhMuc);
        layoutEmpty = v.findViewById(R.id.layoutEmpty);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        btnEmptyAdd = v.findViewById(R.id.btnEmptyAdd);
        adapter = new CategoryAdapter(this);
        rv.setAdapter(adapter);
        btnEmptyAdd.setOnClickListener(x -> moThem());

        // Tìm kiếm theo tên
        SearchView sv = v.findViewById(R.id.searchView);
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                tuKhoa = query;
                taiDanhSach();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                tuKhoa = newText;
                taiDanhSach();
                return true;
            }
        });

        // Lọc Tất cả / Thu nhập / Chi tiêu
        ChipGroup cgLoc = v.findViewById(R.id.cgLoc);
        cgLoc.setOnCheckedStateChangeListener((group, ids) -> {
            int id = ids.isEmpty() ? R.id.chipTatCa : ids.get(0);
            if (id == R.id.chipThu) loai = "THU";
            else if (id == R.id.chipChi) loai = "CHI";
            else loai = null;
            taiDanhSach();
        });
    }

    // Quay lại từ màn thêm/sửa/chi tiết thì tải lại danh sách
    @Override
    public void onResume() {
        super.onResume();
        taiDanhSach();
    }

    private void taiDanhSach() {
        List<Category> ds = dao.getDanhSach(loai, tuKhoa);
        adapter.setData(ds);

        boolean rong = ds.isEmpty();
        rv.setVisibility(rong ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(rong ? View.VISIBLE : View.GONE);
        if (rong) {
            boolean dangLoc = loai != null || !tuKhoa.trim().isEmpty();
            if (dangLoc) {
                tvEmpty.setText("Không tìm thấy danh mục.");
                btnEmptyAdd.setVisibility(View.GONE);
            } else {
                tvEmpty.setText("Chưa có danh mục");
                btnEmptyAdd.setVisibility(View.VISIBLE);
            }
        }
    }

    private void moThem() {
        startActivity(new Intent(requireContext(), AddEditCategoryActivity.class));
    }

    @Override
    public void onXem(Category c) {
        Intent i = new Intent(requireContext(), CategoryDetailActivity.class);
        i.putExtra(Category.EXTRA_ID, c.id);   // truyền danh_muc_id sang màn chi tiết
        startActivity(i);
    }

    @Override
    public void onSua(Category c) {
        Intent i = new Intent(requireContext(), AddEditCategoryActivity.class);
        i.putExtra(Category.EXTRA_ID, c.id);   // có id => màn thêm/sửa chạy ở chế độ Sửa
        startActivity(i);
    }

    @Override
    public void onAnHien(Category c) {
        if (dao.capNhatAn(c.id, !c.daAn)) {
            Toast.makeText(requireContext(),
                    c.daAn ? "Đã hiện danh mục" : "Đã ẩn danh mục", Toast.LENGTH_SHORT).show();
        }
        taiDanhSach();
    }

    @Override
    public void onXoa(Category c) {
        String lyDo = dao.lyDoKhongXoa(c.id);
        if (lyDo != null) {
            // Có giao dịch / danh mục con: không xóa, gợi ý ẩn
            AlertDialog.Builder b = new AlertDialog.Builder(requireContext())
                    .setTitle("Không thể xóa")
                    .setMessage(lyDo + "\nBạn có thể ẩn danh mục này thay vì xóa.")
                    .setNegativeButton("Đóng", null);
            if (!c.daAn) b.setPositiveButton("Ẩn danh mục", (d, w) -> onAnHien(c));
            b.show();
            return;
        }

        String msg = "Bạn có chắc muốn xóa danh mục này?";
        if (dao.coNganSach(c.id)) msg += "\nNgân sách của danh mục cũng sẽ bị xóa.";
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa danh mục")
                .setMessage(msg)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (d, w) -> {
                    boolean ok = dao.xoa(c.id);
                    Toast.makeText(requireContext(),
                            ok ? "Đã xóa danh mục" : "Không xóa được danh mục",
                            Toast.LENGTH_SHORT).show();
                    taiDanhSach();
                })
                .show();
    }
}
