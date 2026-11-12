package com.example.quanlytaichinhcanhan.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlytaichinhcanhan.model.Budget;
import com.example.quanlytaichinhcanhan.model.Category;
import com.example.quanlytaichinhcanhan.model.ThongKeItem;
import com.example.quanlytaichinhcanhan.model.Transaction;
import com.example.quanlytaichinhcanhan.util.Utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Chứa toàn bộ câu SQL của module Quản lý danh mục.
 * Dùng lại DatabaseHelper có sẵn, KHÔNG thay đổi cấu trúc database.
 * Bảng dùng: DANH_MUC, GIAO_DICH, NGAN_SACH, VI.
 */
public class CategoryDao {

    // Chưa có đăng nhập thật nên tạm dùng người dùng demo (nguoi_dung_id = 1).
    // Khi có đăng nhập thì chỉ cần sửa lại chỗ này.
    public static final long USER_ID = 1;

    private final DatabaseHelper helper;

    public CategoryDao(Context context) {
        helper = new DatabaseHelper(context.getApplicationContext());
    }

    private SQLiteDatabase db() {
        return helper.openDatabase();
    }

    private static String[] args(Object... a) {
        String[] s = new String[a.length];
        for (int i = 0; i < a.length; i++) s[i] = String.valueOf(a[i]);
        return s;
    }

    private int dem(String sql, Object... a) {
        try (Cursor c = db().rawQuery(sql, args(a))) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // Điều kiện "giao dịch thuộc danh mục này HOẶC các danh mục con của nó".
    // Cần 3 tham số: nguoi_dung_id, danh_muc_id, danh_muc_id
    private static final String NHOM =
            "(SELECT c.danh_muc_id FROM DANH_MUC c " +
                    "WHERE c.nguoi_dung_id = ? AND (c.danh_muc_id = ? OR c.danh_muc_cha_id = ?))";

    // =====================================================================
    // DANH MỤC
    // =====================================================================

    // Câu SELECT chung: thông tin danh mục + tên cha + tổng tiền
    private List<Category> truyVan(String them, String... thamSo) {
        String sql =
                "SELECT d.danh_muc_id, d.ten_danh_muc, d.loai_danh_muc, d.bieu_tuong, " +
                        "d.mau_sac, d.da_an, IFNULL(d.danh_muc_cha_id, 0), IFNULL(p.ten_danh_muc, ''), " +
                        // Tổng tiền = tổng so_tien các giao dịch cùng loại của danh mục (gộp cả con)
                        "IFNULL((SELECT SUM(g.so_tien) FROM GIAO_DICH g " +
                        "  WHERE g.nguoi_dung_id = d.nguoi_dung_id " +
                        "  AND g.loai_giao_dich = d.loai_danh_muc " +
                        "  AND g.danh_muc_id IN (SELECT c.danh_muc_id FROM DANH_MUC c " +
                        "    WHERE c.nguoi_dung_id = d.nguoi_dung_id " +
                        "    AND (c.danh_muc_id = d.danh_muc_id OR c.danh_muc_cha_id = d.danh_muc_id))" +
                        "), 0) " +
                        "FROM DANH_MUC d " +
                        "LEFT JOIN DANH_MUC p ON p.nguoi_dung_id = d.nguoi_dung_id " +
                        "  AND p.danh_muc_id = d.danh_muc_cha_id " +
                        "WHERE d.nguoi_dung_id = ?" + them +
                        // Danh mục đang hoạt động trước, con nằm ngay dưới cha
                        " ORDER BY d.da_an, d.loai_danh_muc DESC, " +
                        "IFNULL(p.ten_danh_muc, d.ten_danh_muc), " +
                        "d.danh_muc_cha_id IS NOT NULL, d.ten_danh_muc";

        String[] a = new String[thamSo.length + 1];
        a[0] = String.valueOf(USER_ID);
        System.arraycopy(thamSo, 0, a, 1, thamSo.length);

        List<Category> ds = new ArrayList<>();
        try (Cursor cs = db().rawQuery(sql, a)) {
            while (cs.moveToNext()) {
                Category c = new Category();
                c.id = cs.getLong(0);
                c.ten = cs.getString(1);
                c.loai = cs.getString(2);
                c.bieuTuong = cs.getString(3);
                c.mauSac = cs.getString(4);
                c.daAn = cs.getInt(5) == 1;
                c.chaId = cs.getLong(6);
                c.tenCha = cs.getString(7);
                c.tong = cs.getLong(8);
                ds.add(c);
            }
        }
        return ds;
    }

    // loai = null -> tất cả; "THU" / "CHI" -> lọc theo loai_danh_muc
    // tuKhoa: tìm theo tên (không phân biệt hoa thường, không cần gõ dấu)
    public List<Category> getDanhSach(String loai, String tuKhoa) {
        List<Category> ds = (loai == null)
                ? truyVan("")
                : truyVan(" AND d.loai_danh_muc = ?", loai);
        if (tuKhoa == null || tuKhoa.trim().isEmpty()) return ds;

        String k = Utils.boDau(tuKhoa.trim());
        List<Category> kq = new ArrayList<>();
        for (Category c : ds) {
            if (Utils.boDau(c.ten).contains(k)) kq.add(c);
        }
        return kq;
    }

    public Category getDanhMuc(long id) {
        List<Category> ds = truyVan(" AND d.danh_muc_id = ?", String.valueOf(id));
        return ds.isEmpty() ? null : ds.get(0);
    }

    // Các danh mục gốc (không có cha) cùng loại, dùng để chọn "danh mục cha"
    public List<Category> getDanhMucCha(String loai, long boQuaId) {
        return truyVan(" AND d.loai_danh_muc = ? AND d.danh_muc_cha_id IS NULL " +
                "AND d.danh_muc_id <> ?", loai, String.valueOf(boQuaId));
    }

    public boolean coDanhMucCon(long id) {
        return dem("SELECT COUNT(*) FROM DANH_MUC WHERE nguoi_dung_id = ? " +
                "AND danh_muc_cha_id = ?", USER_ID, id) > 0;
    }

    // Kiểm tra trùng tên (cùng loại, không phân biệt hoa thường)
    public boolean trungTen(String ten, String loai, long boQuaId) {
        return dem("SELECT COUNT(*) FROM DANH_MUC WHERE nguoi_dung_id = ? " +
                "AND loai_danh_muc = ? AND ten_danh_muc = ? COLLATE NOCASE " +
                "AND danh_muc_id <> ?", USER_ID, loai, ten, boQuaId) > 0;
    }

    private ContentValues taoValues(String ten, String loai, String bieuTuong,
                                    String mau, long chaId, boolean daAn) {
        ContentValues v = new ContentValues();
        v.put("ten_danh_muc", ten);
        v.put("loai_danh_muc", loai);
        v.put("bieu_tuong", bieuTuong);
        v.put("mau_sac", mau);
        v.put("da_an", daAn ? 1 : 0);
        if (chaId > 0) v.put("danh_muc_cha_id", chaId);
        else v.putNull("danh_muc_cha_id");
        return v;
    }

    public boolean them(String ten, String loai, String bieuTuong,
                        String mau, long chaId, boolean daAn) {
        try {
            ContentValues v = taoValues(ten, loai, bieuTuong, mau, chaId, daAn);
            v.put("nguoi_dung_id", USER_ID);
            return db().insert("DANH_MUC", null, v) != -1;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean sua(long id, String ten, String loai, String bieuTuong,
                       String mau, long chaId, boolean daAn) {
        try {
            ContentValues v = taoValues(ten, loai, bieuTuong, mau, chaId, daAn);
            return db().update("DANH_MUC", v,
                    "nguoi_dung_id = ? AND danh_muc_id = ?", args(USER_ID, id)) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // Ẩn / hiện danh mục: chỉ đổi cột da_an, không đụng tới giao dịch cũ
    public boolean capNhatAn(long id, boolean an) {
        ContentValues v = new ContentValues();
        v.put("da_an", an ? 1 : 0);
        return db().update("DANH_MUC", v,
                "nguoi_dung_id = ? AND danh_muc_id = ?", args(USER_ID, id)) > 0;
    }

    // null = xóa được; khác null = lý do không xóa được.
    // GIAO_DICH và DANH_MUC (danh mục con) tham chiếu tới DANH_MUC mà không có
    // ON DELETE nên DB sẽ chặn xóa -> ta kiểm tra trước và gợi ý dùng "Ẩn".
    public String lyDoKhongXoa(long id) {
        int gd = dem("SELECT COUNT(*) FROM GIAO_DICH WHERE nguoi_dung_id = ? " +
                "AND danh_muc_id = ?", USER_ID, id);
        if (gd > 0) return "Danh mục đang có " + gd + " giao dịch.";
        int con = dem("SELECT COUNT(*) FROM DANH_MUC WHERE nguoi_dung_id = ? " +
                "AND danh_muc_cha_id = ?", USER_ID, id);
        if (con > 0) return "Danh mục đang có " + con + " danh mục con.";
        return null;
    }

    // Bộ danh mục mặc định cho người dùng MỚI: {tên, loại, biểu tượng, màu}
    private static final String[][] MAC_DINH = {
            {"Lương", "THU", "💰", "#4CAF50"},
            {"Thưởng", "THU", "🎁", "#009688"},
            {"Thu nhập khác", "THU", "📈", "#2196F3"},
            {"Ăn uống", "CHI", "🍜", "#FF9800"},
            {"Đi lại", "CHI", "🚗", "#3F51B5"},
            {"Mua sắm", "CHI", "🛒", "#E91E63"},
            {"Tiền nhà", "CHI", "🏠", "#795548"},
            {"Giải trí", "CHI", "🎮", "#9C27B0"},
            {"Sức khỏe", "CHI", "💊", "#F44336"},
            {"Học tập", "CHI", "📚", "#607D8B"},
            {"Chi tiêu khác", "CHI", "📦", "#9E9E9E"}
    };

    // Tạo danh mục mặc định cho 1 người dùng mới. GỌI NGAY SAU KHI ĐĂNG KÝ THÀNH CÔNG.
    // Chỉ tạo khi người đó chưa có danh mục nào; trả về true nếu đã tạo.
    public boolean taoDanhMucMacDinh(long nguoiDungId) {
        if (dem("SELECT COUNT(*) FROM DANH_MUC WHERE nguoi_dung_id = ?", nguoiDungId) > 0) {
            return false;
        }
        SQLiteDatabase d = db();
        d.beginTransaction();
        try {
            for (String[] m : MAC_DINH) {
                ContentValues v = new ContentValues();
                v.put("nguoi_dung_id", nguoiDungId);
                v.put("ten_danh_muc", m[0]);
                v.put("loai_danh_muc", m[1]);
                v.put("bieu_tuong", m[2]);
                v.put("mau_sac", m[3]);
                v.put("da_an", 0);
                if (d.insert("DANH_MUC", null, v) == -1) return false; // lỗi -> hủy hết
            }
            d.setTransactionSuccessful();
            return true;
        } catch (SQLException e) {
            return false;
        } finally {
            d.endTransaction();
        }
    }

    public boolean coNganSach(long id) {
        return dem("SELECT COUNT(*) FROM NGAN_SACH WHERE nguoi_dung_id = ? " +
                "AND danh_muc_id = ?", USER_ID, id) > 0;
    }

    // Xóa danh mục (và ngân sách của nó) trong 1 transaction
    public boolean xoa(long id) {
        SQLiteDatabase d = db();
        d.beginTransaction();
        try {
            d.delete("NGAN_SACH", "nguoi_dung_id = ? AND danh_muc_id = ?", args(USER_ID, id));
            int n = d.delete("DANH_MUC", "nguoi_dung_id = ? AND danh_muc_id = ?",
                    args(USER_ID, id));
            d.setTransactionSuccessful();
            return n > 0;
        } catch (SQLException e) {
            return false;
        } finally {
            d.endTransaction();
        }
    }

    // =====================================================================
    // GIAO DỊCH THEO DANH MỤC
    // =====================================================================

    private static final String SELECT_GD =
            "SELECT g.giao_dich_id, g.so_tien, g.ngay_giao_dich, IFNULL(g.tieu_de, ''), " +
                    "IFNULL(g.ghi_chu, ''), g.danh_muc_id, IFNULL(d.ten_danh_muc, ''), " +
                    "IFNULL(d.bieu_tuong, ''), IFNULL(v.ten_vi, ''), g.loai_giao_dich " +
                    "FROM GIAO_DICH g " +
                    "LEFT JOIN DANH_MUC d ON d.nguoi_dung_id = g.nguoi_dung_id " +
                    "  AND d.danh_muc_id = g.danh_muc_id " +
                    "LEFT JOIN VI v ON v.nguoi_dung_id = g.nguoi_dung_id AND v.vi_id = g.vi_id ";

    private Transaction docGiaoDich(Cursor cs) {
        Transaction t = new Transaction();
        t.id = cs.getLong(0);
        t.soTien = cs.getLong(1);
        t.ngay = cs.getString(2);
        t.tieuDe = cs.getString(3);
        t.ghiChu = cs.getString(4);
        t.danhMucId = cs.getLong(5);
        t.tenDanhMuc = cs.getString(6);
        t.bieuTuong = cs.getString(7);
        t.tenVi = cs.getString(8);
        t.loai = cs.getString(9);
        return t;
    }

    // Giao dịch của 1 danh mục (gộp cả danh mục con) trong khoảng ngày [tu, den]
    // Lọc theo danh_muc_id (khóa ngoại), KHÔNG so sánh theo tên.
    public List<Transaction> getGiaoDich(Category c, String tu, String den) {
        String sql = SELECT_GD +
                "WHERE g.nguoi_dung_id = ? AND g.loai_giao_dich = ? " +
                "AND g.danh_muc_id IN " + NHOM + " " +
                "AND date(g.ngay_giao_dich) BETWEEN ? AND ? " +
                "ORDER BY date(g.ngay_giao_dich) DESC, g.giao_dich_id DESC";
        List<Transaction> ds = new ArrayList<>();
        try (Cursor cs = db().rawQuery(sql,
                args(USER_ID, c.loai, USER_ID, c.id, c.id, tu, den))) {
            while (cs.moveToNext()) ds.add(docGiaoDich(cs));
        }
        return ds;
    }

    public Transaction getGiaoDichTheoId(long id) {
        String sql = SELECT_GD + "WHERE g.nguoi_dung_id = ? AND g.giao_dich_id = ?";
        try (Cursor cs = db().rawQuery(sql, args(USER_ID, id))) {
            return cs.moveToFirst() ? docGiaoDich(cs) : null;
        }
    }

    public boolean xoaGiaoDich(long id) {
        try {
            return db().delete("GIAO_DICH", "nguoi_dung_id = ? AND giao_dich_id = ?",
                    args(USER_ID, id)) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // {tổng tiền, số giao dịch} của danh mục trong khoảng ngày [tu, den]
    public long[] tongVaSoGd(Category c, String tu, String den) {
        String sql = "SELECT IFNULL(SUM(so_tien), 0), COUNT(*) FROM GIAO_DICH " +
                "WHERE nguoi_dung_id = ? AND loai_giao_dich = ? " +
                "AND danh_muc_id IN " + NHOM + " " +
                "AND date(ngay_giao_dich) BETWEEN ? AND ?";
        try (Cursor cs = db().rawQuery(sql,
                args(USER_ID, c.loai, USER_ID, c.id, c.id, tu, den))) {
            if (cs.moveToFirst()) return new long[]{cs.getLong(0), cs.getLong(1)};
        }
        return new long[]{0, 0};
    }

    // =====================================================================
    // THỐNG KÊ
    // =====================================================================

    // Có danh mục con -> chia theo danh mục con; không có -> chia theo tiêu đề giao dịch
    public List<ThongKeItem> thongKe(Category c, String tu, String den) {
        List<ThongKeItem> ds = new ArrayList<>();
        if (coDanhMucCon(c.id)) {
            String sql = "SELECT c.danh_muc_id, c.ten_danh_muc, IFNULL(SUM(g.so_tien), 0), " +
                    "COUNT(g.giao_dich_id) FROM DANH_MUC c " +
                    "LEFT JOIN GIAO_DICH g ON g.nguoi_dung_id = c.nguoi_dung_id " +
                    "  AND g.danh_muc_id = c.danh_muc_id " +
                    "  AND g.loai_giao_dich = c.loai_danh_muc " +
                    "  AND date(g.ngay_giao_dich) BETWEEN ? AND ? " +
                    "WHERE c.nguoi_dung_id = ? AND (c.danh_muc_id = ? OR c.danh_muc_cha_id = ?) " +
                    "GROUP BY c.danh_muc_id, c.ten_danh_muc ORDER BY 3 DESC";
            try (Cursor cs = db().rawQuery(sql, args(tu, den, USER_ID, c.id, c.id))) {
                while (cs.moveToNext()) {
                    if (cs.getInt(3) == 0) continue;
                    ThongKeItem t = new ThongKeItem();
                    // Giao dịch ghi thẳng vào danh mục cha được gom thành 1 dòng riêng
                    t.ten = (cs.getLong(0) == c.id) ? "Khác (" + c.ten + ")" : cs.getString(1);
                    t.tien = cs.getLong(2);
                    t.soGd = cs.getInt(3);
                    ds.add(t);
                }
            }
        } else {
            String sql = "SELECT IFNULL(NULLIF(TRIM(tieu_de), ''), ?), SUM(so_tien), COUNT(*) " +
                    "FROM GIAO_DICH WHERE nguoi_dung_id = ? AND loai_giao_dich = ? " +
                    "AND danh_muc_id = ? AND date(ngay_giao_dich) BETWEEN ? AND ? " +
                    "GROUP BY 1 ORDER BY 2 DESC";
            try (Cursor cs = db().rawQuery(sql,
                    args("(Không có tiêu đề)", USER_ID, c.loai, c.id, tu, den))) {
                while (cs.moveToNext()) {
                    ThongKeItem t = new ThongKeItem();
                    t.ten = cs.getString(0);
                    t.tien = cs.getLong(1);
                    t.soGd = cs.getInt(2);
                    ds.add(t);
                }
            }
        }
        return ds;
    }

    // =====================================================================
    // NGÂN SÁCH (bảng NGAN_SACH)
    // =====================================================================

    // Ngân sách của danh mục cho đúng khoảng [tu, den] (ở đây là 1 tháng)
    public Budget getNganSach(long danhMucId, String tu, String den) {
        String sql = "SELECT ngan_sach_id, han_muc, nguong_canh_bao, bat_canh_bao " +
                "FROM NGAN_SACH WHERE nguoi_dung_id = ? AND danh_muc_id = ? " +
                "AND tu_ngay = ? AND den_ngay = ? LIMIT 1";
        try (Cursor cs = db().rawQuery(sql, args(USER_ID, danhMucId, tu, den))) {
            if (!cs.moveToFirst()) return null;
            Budget b = new Budget();
            b.id = cs.getLong(0);
            b.danhMucId = danhMucId;
            b.hanMuc = cs.getLong(1);
            b.nguong = cs.getInt(2);
            b.batCanhBao = cs.getInt(3) == 1;
            return b;
        }
    }

    // Đã có ngân sách tháng đó -> cập nhật, chưa có -> thêm mới
    public boolean luuNganSach(long danhMucId, String tu, String den,
                               long hanMuc, int nguong, boolean batCanhBao) {
        try {
            ContentValues v = new ContentValues();
            v.put("han_muc", hanMuc);
            v.put("nguong_canh_bao", nguong);
            v.put("bat_canh_bao", batCanhBao ? 1 : 0);

            Budget cu = getNganSach(danhMucId, tu, den);
            if (cu != null) {
                return db().update("NGAN_SACH", v,
                        "nguoi_dung_id = ? AND ngan_sach_id = ?", args(USER_ID, cu.id)) > 0;
            }
            v.put("nguoi_dung_id", USER_ID);
            v.put("danh_muc_id", danhMucId);
            v.put("tu_ngay", tu);
            v.put("den_ngay", den);
            return db().insert("NGAN_SACH", null, v) != -1;
        } catch (SQLException e) {
            return false;
        }
    }
}