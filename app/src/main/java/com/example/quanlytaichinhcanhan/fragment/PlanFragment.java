package com.example.quanlytaichinhcanhan.fragment;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.quanlytaichinhcanhan.R;
import com.example.quanlytaichinhcanhan.database.DatabaseHelper;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PlanFragment extends Fragment {

    private DatabaseHelper helper;
    private LinearLayout danhSach;
    private TextView txtTongTien, txtSoMucTieu, txtTongCan, txtPhanTram;
    private ProgressBar thanhTong;

    private long userId = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_plan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        helper = new DatabaseHelper(requireContext());

        long id = requireActivity().getIntent()
                .getLongExtra("USER_ID", 1);

        if (id > 0) {
            userId = id;
        }

        danhSach = view.findViewById(R.id.planGoalList);
        txtTongTien = view.findViewById(R.id.txtPlanSaved);
        txtSoMucTieu = view.findViewById(R.id.txtPlanCount);
        txtTongCan = view.findViewById(R.id.txtPlanTarget);
        txtPhanTram = view.findViewById(R.id.txtPlanPercent);
        thanhTong = view.findViewById(R.id.planTotalProgress);

        Button btnThem = view.findViewById(R.id.btnAddGoal);

        btnThem.setOnClickListener(v ->
                moForm(0, "", 0, 0, ngayHomNay(), ""));
    }

    @Override
    public void onResume() {
        super.onResume();

        if (helper != null) {
            taiDanhSach();
        }
    }

    private void taiDanhSach() {
        danhSach.removeAllViews();

        long tongDa = 0;
        long tongCan = 0;
        int soMucTieu = 0;

        String sql =
                "SELECT m.muc_tieu_id, m.ten_muc_tieu, " +
                        "m.so_tien_can, " +
                        "m.so_tien_ban_dau + IFNULL((" +
                        "SELECT SUM(so_tien) FROM DONG_GOP_MUC_TIEU " +
                        "WHERE muc_tieu_id=m.muc_tieu_id),0), " +
                        "m.ngay_bat_dau, m.han_hoan_thanh " +
                        "FROM MUC_TIEU m " +
                        "WHERE m.nguoi_dung_id=? " +
                        "ORDER BY m.muc_tieu_id DESC";

        try {
            SQLiteDatabase db = helper.getReadableDatabase();

            Cursor c = db.rawQuery(sql,
                    new String[]{String.valueOf(userId)});

            while (c.moveToNext()) {
                long ma = c.getLong(0);
                String ten = c.getString(1);
                long can = c.getLong(2);
                long da = c.getLong(3);
                String ngay = c.getString(4);
                String han = c.getString(5);

                tongDa += da;
                tongCan += can;
                soMucTieu++;

                hienThiMucTieu(ma, ten, can, da, ngay, han);
            }

            c.close();

            if (soMucTieu == 0) {
                TextView rong = new TextView(requireContext());
                rong.setText("Chưa có mục tiêu nào");
                rong.setTextSize(15);
                rong.setPadding(dp(10), dp(20), dp(10), dp(20));
                danhSach.addView(rong);
            }

            txtTongTien.setText(tien(tongDa));
            txtTongCan.setText("Mục tiêu: " + tien(tongCan));
            txtSoMucTieu.setText(soMucTieu + " mục tiêu");
            txtPhanTram.setText(phanTram(tongDa, tongCan) + "%");
            thanhTong.setProgress(phanTram(tongDa, tongCan));

        } catch (Exception e) {
            thongBao("Không đọc được dữ liệu mục tiêu");
        }
    }

    private void hienThiMucTieu(long ma, String ten,
                                long can, long da,
                                String ngay, String han) {
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        card.setBackgroundColor(Color.WHITE);
        card.setElevation(dp(2));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);

        params.setMargins(0, 0, 0, dp(12));
        danhSach.addView(card, params);

        TextView txtTen = new TextView(requireContext());
        txtTen.setText(ten);
        txtTen.setTextSize(18);
        txtTen.setTextColor(Color.BLACK);
        card.addView(txtTen);

        TextView txtNgay = new TextView(requireContext());
        txtNgay.setText("Từ " + ngay +
                (han == null ? "" : " đến " + han));
        txtNgay.setTextSize(12);
        txtNgay.setTextColor(Color.GRAY);
        card.addView(txtNgay);

        TextView txtTien = new TextView(requireContext());
        txtTien.setText(tien(da) + " / " + tien(can));
        txtTien.setTextSize(15);
        txtTien.setPadding(0, dp(12), 0, dp(6));
        card.addView(txtTien);

        ProgressBar progress = new ProgressBar(
                requireContext(),
                null,
                android.R.attr.progressBarStyleHorizontal);

        progress.setMax(100);
        progress.setProgress(phanTram(da, can));

        card.addView(progress, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(10)));

        TextView txtTienDo = new TextView(requireContext());

        if (da >= can) {
            txtTienDo.setText("Đã hoàn thành");
        } else {
            txtTienDo.setText("Tiến độ: " + phanTram(da, can) + "%");
        }

        txtTienDo.setTextColor(Color.rgb(20, 130, 90));
        txtTienDo.setPadding(0, dp(8), 0, dp(8));
        card.addView(txtTienDo);

        LinearLayout dongNut = new LinearLayout(requireContext());
        dongNut.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(dongNut);

        Button btnTien = new Button(requireContext());
        btnTien.setText("+ Tiền");
        btnTien.setTextSize(12);
        btnTien.setAllCaps(false);

        dongNut.addView(btnTien, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button btnSua = new Button(requireContext());
        btnSua.setText("Sửa");
        btnSua.setTextSize(12);
        btnSua.setAllCaps(false);

        dongNut.addView(btnSua, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button btnXoa = new Button(requireContext());
        btnXoa.setText("Xóa");
        btnXoa.setTextSize(12);
        btnXoa.setAllCaps(false);

        dongNut.addView(btnXoa, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        btnTien.setOnClickListener(v -> themTien(ma, da, can));

        btnSua.setOnClickListener(v ->
                moForm(ma, ten, can, da, ngay, han));

        btnXoa.setOnClickListener(v -> xoaMucTieu(ma, ten));
    }

    private void moForm(long ma, String tenCu, long canCu, long da,
                        String ngayBatDauCu, String hanCu) {
        LinearLayout form = new LinearLayout(requireContext());
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(10), dp(20), 0);

        EditText edtTen = new EditText(requireContext());
        edtTen.setHint("Tên mục tiêu");
        edtTen.setSingleLine(true);
        edtTen.setText(tenCu);
        form.addView(edtTen);

        EditText edtTien = new EditText(requireContext());
        edtTien.setHint("Số tiền cần đạt");
        edtTien.setInputType(InputType.TYPE_CLASS_NUMBER);

        if (canCu > 0) {
            edtTien.setText(String.valueOf(canCu));
        }

        form.addView(edtTien);

        Button btnBatDau = new Button(requireContext());
        btnBatDau.setText(ngayBatDauCu);
        btnBatDau.setAllCaps(false);
        btnBatDau.setOnClickListener(v -> chonNgay(btnBatDau));
        form.addView(btnBatDau);

        Button btnKetThuc = new Button(requireContext());
        btnKetThuc.setText(hanCu == null || hanCu.isEmpty()
                ? "Chọn ngày kết thúc" : hanCu);
        btnKetThuc.setAllCaps(false);
        btnKetThuc.setOnClickListener(v -> chonNgay(btnKetThuc));
        form.addView(btnKetThuc);

        String tieuDe = ma == 0 ? "Thêm mục tiêu" : "Sửa mục tiêu";

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(tieuDe)
                .setView(form)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String ten = edtTen.getText().toString().trim();
                    String chuoiTien = edtTien.getText().toString().trim();

                    if (ten.isEmpty()) {
                        edtTen.setError("Nhập tên mục tiêu");
                        return;
                    }

                    long soTien;

                    try {
                        soTien = Long.parseLong(chuoiTien);
                    } catch (Exception e) {
                        edtTien.setError("Nhập số tiền hợp lệ");
                        return;
                    }

                    if (soTien <= 0) {
                        edtTien.setError("Số tiền phải lớn hơn 0");
                        return;
                    }

                    String batDau = btnBatDau.getText().toString();
                    String ketThuc = btnKetThuc.getText().toString();

                    if (ketThuc.equals("Chọn ngày kết thúc")) {
                        thongBao("Bạn cần chọn ngày kết thúc");
                        return;
                    }

                    if (ketThuc.compareTo(batDau) < 0) {
                        thongBao("Ngày kết thúc phải từ ngày bắt đầu trở đi");
                        return;
                    }

                    try {
                        SQLiteDatabase db = helper.getWritableDatabase();
                        ContentValues values = new ContentValues();

                        values.put("ten_muc_tieu", ten);
                        values.put("so_tien_can", soTien);
                        values.put("ngay_bat_dau", batDau);
                        values.put("han_hoan_thanh", ketThuc);

                        if (ma == 0) {
                            values.put("nguoi_dung_id", userId);

                            long kq = db.insert("MUC_TIEU", null, values);

                            if (kq == -1) {
                                thongBao("Không thêm được mục tiêu");
                                return;
                            }

                        } else {
                            if (da >= soTien) {
                                values.put("trang_thai", "HOAN_THANH");
                            } else {
                                values.put("trang_thai", "DANG_THUC_HIEN");
                            }

                            int kq = db.update(
                                    "MUC_TIEU",
                                    values,
                                    "muc_tieu_id=? AND nguoi_dung_id=?",
                                    new String[]{
                                            String.valueOf(ma),
                                            String.valueOf(userId)
                                    });

                            if (kq == 0) {
                                thongBao("Không sửa được mục tiêu");
                                return;
                            }
                        }

                        dialog.dismiss();
                        taiDanhSach();

                    } catch (Exception e) {
                        thongBao("Không lưu được mục tiêu");
                    }
                });
    }

    private void themTien(long ma, long da, long can) {
        EditText edtTien = new EditText(requireContext());
        edtTien.setHint("Nhập số tiền muốn tiết kiệm");
        edtTien.setInputType(InputType.TYPE_CLASS_NUMBER);
        edtTien.setPadding(dp(20), dp(12), dp(20), dp(12));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Thêm tiền vào mục tiêu")
                .setView(edtTien)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Tiếp tục", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    long soTien;

                    try {
                        soTien = Long.parseLong(
                                edtTien.getText().toString().trim());
                    } catch (Exception e) {
                        edtTien.setError("Nhập số tiền hợp lệ");
                        return;
                    }

                    if (soTien <= 0) {
                        edtTien.setError("Số tiền phải lớn hơn 0");
                        return;
                    }

                    try {
                        SQLiteDatabase db = helper.getReadableDatabase();

                        Cursor c = db.rawQuery(
                                "SELECT vi_id, ten_vi FROM VI " +
                                        "WHERE nguoi_dung_id=? AND da_an=0",
                                new String[]{String.valueOf(userId)});

                        long[] maVi = new long[c.getCount()];
                        String[] tenVi = new String[c.getCount()];

                        int i = 0;

                        while (c.moveToNext()) {
                            maVi[i] = c.getLong(0);
                            tenVi[i] = c.getString(1);
                            i++;
                        }

                        c.close();

                        if (tenVi.length == 0) {
                            thongBao("Bạn cần tạo ví trước");
                            return;
                        }

                        dialog.dismiss();

                        new AlertDialog.Builder(requireContext())
                                .setTitle("Chọn ví để trừ tiền")
                                .setItems(tenVi, (d, viTri) ->
                                        luuTienMucTieu(
                                                ma, da, can,
                                                soTien, maVi[viTri]))
                                .show();

                    } catch (Exception e) {
                        thongBao("Không đọc được danh sách ví");
                    }
                });
    }

    private long taoDanhMucTietKiem(SQLiteDatabase db) {
        String sql =
                "SELECT danh_muc_id FROM DANH_MUC " +
                        "WHERE nguoi_dung_id=? " +
                        "AND loai_danh_muc='CHI' " +
                        "AND ten_danh_muc='Tiết kiệm mục tiêu' " +
                        "LIMIT 1";

        Cursor c = db.rawQuery(sql,
                new String[]{String.valueOf(userId)});

        if (c.moveToFirst()) {
            long ma = c.getLong(0);
            c.close();
            return ma;
        }

        c.close();

        ContentValues values = new ContentValues();
        values.put("nguoi_dung_id", userId);
        values.put("ten_danh_muc", "Tiết kiệm mục tiêu");
        values.put("loai_danh_muc", "CHI");

        return db.insert("DANH_MUC", null, values);
    }

    private void luuTienMucTieu(long ma, long da, long can,
                                long soTien, long maVi) {
        boolean thanhCong = false;

        try {
            SQLiteDatabase db = helper.getWritableDatabase();
            db.beginTransaction();

            try {
                long maDanhMuc = taoDanhMucTietKiem(db);

                if (maDanhMuc == -1) {
                    throw new Exception();
                }

                ContentValues gopTien = new ContentValues();
                gopTien.put("muc_tieu_id", ma);
                gopTien.put("so_tien", soTien);
                gopTien.put("ngay_dong_gop", ngayHomNay());

                long maDongGop = db.insert(
                        "DONG_GOP_MUC_TIEU", null, gopTien);

                if (maDongGop == -1) {
                    throw new Exception();
                }

                ContentValues giaoDich = new ContentValues();

                giaoDich.put("nguoi_dung_id", userId);
                giaoDich.put("vi_id", maVi);
                giaoDich.put("danh_muc_id", maDanhMuc);
                giaoDich.put("loai_giao_dich", "CHI");
                giaoDich.put("so_tien", soTien);
                giaoDich.put("ngay_giao_dich", ngayHomNay());
                giaoDich.put("tieu_de", "Tiết kiệm mục tiêu");
                giaoDich.put("ghi_chu",
                        "PLAN_GOAL:" + ma + "|DEPOSIT:" + maDongGop);

                long maGiaoDich = db.insert(
                        "GIAO_DICH", null, giaoDich);

                if (maGiaoDich == -1) {
                    throw new Exception();
                }

                ContentValues trangThai = new ContentValues();

                if (da + soTien >= can) {
                    trangThai.put("trang_thai", "HOAN_THANH");
                } else {
                    trangThai.put("trang_thai", "DANG_THUC_HIEN");
                }

                int kq = db.update(
                        "MUC_TIEU",
                        trangThai,
                        "muc_tieu_id=? AND nguoi_dung_id=?",
                        new String[]{
                                String.valueOf(ma),
                                String.valueOf(userId)
                        });

                if (kq == 0) {
                    throw new Exception();
                }

                db.setTransactionSuccessful();
                thanhCong = true;

            } finally {
                db.endTransaction();
            }

        } catch (Exception e) {
            thongBao("Không lưu được số tiền");
        }

        if (thanhCong) {
            thongBao("Đã thêm " + tien(soTien));
            taiDanhSach();
        }
    }

    private void xoaMucTieu(long ma, String ten) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa mục tiêu")
                .setMessage("Xóa mục tiêu " + ten +
                        " và các khoản chi tiết kiệm liên quan?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    boolean thanhCong = false;

                    try {
                        SQLiteDatabase db = helper.getWritableDatabase();
                        db.beginTransaction();

                        try {
                            db.delete(
                                    "GIAO_DICH",
                                    "nguoi_dung_id=? " +
                                            "AND loai_giao_dich='CHI' " +
                                            "AND ghi_chu LIKE ?",
                                    new String[]{
                                            String.valueOf(userId),
                                            "PLAN_GOAL:" + ma + "|%"
                                    });

                            int kq = db.delete(
                                    "MUC_TIEU",
                                    "muc_tieu_id=? AND nguoi_dung_id=?",
                                    new String[]{
                                            String.valueOf(ma),
                                            String.valueOf(userId)
                                    });

                            if (kq == 0) {
                                throw new Exception();
                            }

                            db.setTransactionSuccessful();
                            thanhCong = true;

                        } finally {
                            db.endTransaction();
                        }

                    } catch (Exception e) {
                        thongBao("Không xóa được mục tiêu");
                    }

                    if (thanhCong) {
                        thongBao("Đã xóa mục tiêu");
                        taiDanhSach();
                    }
                })
                .show();
    }

    private int phanTram(long da, long can) {
        if (can <= 0) {
            return 0;
        }

        return (int) Math.min(100, da * 100.0 / can);
    }

    private void chonNgay(Button nut) {
        Calendar lich = Calendar.getInstance();
        String giaTri = nut.getText().toString();

        if (giaTri.matches("\\d{4}-\\d{2}-\\d{2}")) {
            String[] p = giaTri.split("-");
            lich.set(Integer.parseInt(p[0]),
                    Integer.parseInt(p[1]) - 1,
                    Integer.parseInt(p[2]));
        }

        new DatePickerDialog(requireContext(),
                (view, nam, thang, ngay) ->
                        nut.setText(String.format(Locale.US,
                                "%04d-%02d-%02d",
                                nam, thang + 1, ngay)),
                lich.get(Calendar.YEAR),
                lich.get(Calendar.MONTH),
                lich.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private String ngayHomNay() {
        return new SimpleDateFormat(
                "yyyy-MM-dd", Locale.US).format(new Date());
    }

    private String tien(long soTien) {
        NumberFormat f = NumberFormat.getNumberInstance(
                new Locale("vi", "VN"));

        return f.format(soTien) + " đ";
    }

    private int dp(int n) {
        return (int) (n * getResources().getDisplayMetrics().density);
    }

    private void thongBao(String noiDung) {
        Toast.makeText(requireContext(),
                noiDung, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        if (helper != null) {
            helper.close();
            helper = null;
        }

        danhSach = null;
        super.onDestroyView();
    }
}