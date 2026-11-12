package com.example.quanlytaichinhcanhan.dialog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.CategoryDao;
import com.example.quanlytaichinhcanhan.model.Transaction;
import com.example.quanlytaichinhcanhan.util.Utils;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

// Giao diện 4: Chi tiết giao dịch (BottomSheet, không phải Activity riêng)
public class TransactionDetailBottomSheet extends BottomSheetDialogFragment {

    // Activity chứa bottom sheet implement interface này để biết khi có thay đổi
    public interface OnChangedListener {
        void onDaThayDoi();
    }

    private static final String ARG_ID = "giao_dich_id";

    public static TransactionDetailBottomSheet newInstance(long giaoDichId) {
        TransactionDetailBottomSheet f = new TransactionDetailBottomSheet();
        Bundle b = new Bundle();
        b.putLong(ARG_ID, giaoDichId);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_transaction_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        CategoryDao dao = new CategoryDao(requireContext());
        long id = getArguments() == null ? -1 : getArguments().getLong(ARG_ID, -1);
        Transaction t = dao.getGiaoDichTheoId(id);
        if (t == null) {
            dismiss();
            return;
        }

        String icon = (t.bieuTuong == null || t.bieuTuong.isEmpty()) ? "📁" : t.bieuTuong;
        String tieuDe = (t.tieuDe == null || t.tieuDe.isEmpty()) ? t.tenDanhMuc : t.tieuDe;
        ((TextView) v.findViewById(R.id.tvTieuDe)).setText(icon + " " + tieuDe);
        ((TextView) v.findViewById(R.id.tvSoTien)).setText(Utils.formatTien(t.soTien));
        ((TextView) v.findViewById(R.id.tvDanhMuc)).setText(t.tenDanhMuc);
        ((TextView) v.findViewById(R.id.tvNgay)).setText(Utils.ngayHienThi(t.ngay));
        ((TextView) v.findViewById(R.id.tvVi)).setText(t.tenVi);
        ((TextView) v.findViewById(R.id.tvGhiChu))
                .setText(t.ghiChu == null || t.ghiChu.isEmpty() ? "Không có" : t.ghiChu);

        v.findViewById(R.id.btnSua).setOnClickListener(x -> {
            // Project chưa có màn hình sửa giao dịch.
            // Khi có, mở nó ở đây: startActivity(new Intent(..., SuaGiaoDichActivity.class)
            //                          .putExtra("giao_dich_id", t.id));
            Toast.makeText(requireContext(), "Chưa có màn hình sửa giao dịch",
                    Toast.LENGTH_SHORT).show();
        });

        v.findViewById(R.id.btnXoa).setOnClickListener(x ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Xóa giao dịch")
                        .setMessage("Bạn có chắc muốn xóa giao dịch này?")
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Xóa", (d, w) -> {
                            if (dao.xoaGiaoDich(t.id)) {
                                Toast.makeText(requireContext(), "Đã xóa giao dịch",
                                        Toast.LENGTH_SHORT).show();
                                if (getActivity() instanceof OnChangedListener) {
                                    ((OnChangedListener) getActivity()).onDaThayDoi();
                                }
                                dismiss();
                            } else {
                                Toast.makeText(requireContext(), "Không xóa được giao dịch",
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                        .show());
    }
}
