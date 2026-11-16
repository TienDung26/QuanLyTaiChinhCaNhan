package com.example.quanlytaichinhcanhan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.model.Transaction;
import com.example.quanlytaichinhcanhan.util.Utils;

import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.VH> {

    public interface Listener {
        void onClick(Transaction t);
    }

    private final List<Transaction> ds = new ArrayList<>();
    private final Listener listener;

    public TransactionAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Transaction> moi) {
        ds.clear();
        ds.addAll(moi);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Transaction t = ds.get(position);

        // Chỉ hiện dòng ngày khi khác ngày của giao dịch phía trên
        boolean hienNgay = position == 0 || !ds.get(position - 1).ngay.equals(t.ngay);
        h.tvNgay.setVisibility(hienNgay ? View.VISIBLE : View.GONE);
        h.tvNgay.setText(Utils.ngayHienThi(t.ngay));

        h.tvIcon.setText(t.bieuTuong == null || t.bieuTuong.isEmpty() ? "📁" : t.bieuTuong);
        h.tvTieuDe.setText(t.tieuDe == null || t.tieuDe.isEmpty() ? t.tenDanhMuc : t.tieuDe);
        h.tvSoTien.setText(Utils.formatTien(t.soTien));
        h.tvSoTien.setTextColor("CHI".equals(t.loai) ? 0xFFD32F2F : 0xFF2E7D32);

        h.itemView.setOnClickListener(v -> listener.onClick(t));
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvNgay, tvIcon, tvTieuDe, tvSoTien;

        VH(@NonNull View v) {
            super(v);
            tvNgay = v.findViewById(R.id.tvNgay);
            tvIcon = v.findViewById(R.id.tvIcon);
            tvTieuDe = v.findViewById(R.id.tvTieuDe);
            tvSoTien = v.findViewById(R.id.tvSoTien);
        }
    }
}
