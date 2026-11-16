package com.example.quanlytaichinhcanhan.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.model.ThongKeItem;
import com.example.quanlytaichinhcanhan.util.Utils;

import java.util.ArrayList;
import java.util.List;

public class ThongKeAdapter extends RecyclerView.Adapter<ThongKeAdapter.VH> {

    private final List<ThongKeItem> ds = new ArrayList<>();
    private long tong;
    private int mau;

    public void setData(List<ThongKeItem> moi, long tong, int mau) {
        ds.clear();
        ds.addAll(moi);
        this.tong = tong;
        this.mau = mau;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_thong_ke, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ThongKeItem t = ds.get(position);
        int pt = tong > 0 ? (int) (t.tien * 100 / tong) : 0;
        h.tvTen.setText(t.ten + " (" + t.soGd + " GD)");
        h.tvTien.setText(Utils.formatTien(t.tien));
        h.tvPhanTram.setText(pt + "%");
        h.progress.setProgress(pt);
        h.progress.setProgressTintList(ColorStateList.valueOf(mau));
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTen, tvTien, tvPhanTram;
        ProgressBar progress;

        VH(@NonNull View v) {
            super(v);
            tvTen = v.findViewById(R.id.tvTen);
            tvTien = v.findViewById(R.id.tvTien);
            tvPhanTram = v.findViewById(R.id.tvPhanTram);
            progress = v.findViewById(R.id.progress);
        }
    }
}