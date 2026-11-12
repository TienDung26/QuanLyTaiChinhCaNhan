package com.example.quanlytaichinhcanhan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.model.Category;
import com.example.quanlytaichinhcanhan.util.Utils;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    public interface Listener {
        void onXem(Category c);     // nhấn vào item hoặc menu "Xem chi tiết"
        void onSua(Category c);
        void onAnHien(Category c);
        void onXoa(Category c);
    }

    private final List<Category> ds = new ArrayList<>();
    private final Listener listener;

    public CategoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Category> moi) {
        ds.clear();
        ds.addAll(moi);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Category c = ds.get(position);

        h.tvIcon.setText(c.bieuTuong == null || c.bieuTuong.isEmpty() ? "📁" : c.bieuTuong);
        h.tvIcon.setBackground(Utils.nenTron(c.mauSac));
        h.tvTen.setText(c.ten);

        String loai = c.tenLoai();
        if (c.tenCha != null && !c.tenCha.isEmpty()) loai += " • thuộc " + c.tenCha;
        h.tvLoai.setText(loai);

        h.tvTong.setText(Utils.formatTien(c.tong));
        h.tvTrangThai.setText(c.daAn ? "Đã ẩn" : "Đang hoạt động");
        h.doiMauTrangThai(c.daAn);
        h.itemView.setAlpha(c.daAn ? 0.5f : 1f);

        h.itemView.setOnClickListener(v -> listener.onXem(c));

        // Menu "⋮"
        h.btnMenu.setOnClickListener(v -> {
            PopupMenu pm = new PopupMenu(v.getContext(), v);
            pm.inflate(R.menu.menu_category_item);
            pm.getMenu().findItem(R.id.menu_an_hien).setTitle(c.daAn ? "Hiện" : "Ẩn");
            pm.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.menu_sua) listener.onSua(c);
                else if (id == R.id.menu_an_hien) listener.onAnHien(c);
                else if (id == R.id.menu_xoa) listener.onXoa(c);
                else if (id == R.id.menu_xem) listener.onXem(c);
                return true;
            });
            pm.show();
        });
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvIcon, tvTen, tvLoai, tvTong, tvTrangThai, btnMenu;

        VH(@NonNull View v) {
            super(v);
            tvIcon = v.findViewById(R.id.tvIcon);
            tvTen = v.findViewById(R.id.tvTen);
            tvLoai = v.findViewById(R.id.tvLoai);
            tvTong = v.findViewById(R.id.tvTong);
            tvTrangThai = v.findViewById(R.id.tvTrangThai);
            btnMenu = v.findViewById(R.id.btnMenu);
        }

        void doiMauTrangThai(boolean daAn) {
            tvTrangThai.setTextColor(daAn ? 0xFF9E9E9E : 0xFF2E7D32);
        }
    }
}
