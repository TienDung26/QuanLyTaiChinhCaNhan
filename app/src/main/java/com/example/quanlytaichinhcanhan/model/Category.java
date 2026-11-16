package com.example.quanlytaichinhcanhan.model;

// Ứng với 1 dòng của bảng DANH_MUC
public class Category {
    // Tên extra dùng để truyền danh_muc_id giữa các Activity
    public static final String EXTRA_ID = "category_id";

    public long id;          // danh_muc_id
    public String ten;       // ten_danh_muc
    public String loai;      // loai_danh_muc: "THU" hoặc "CHI"
    public String bieuTuong; // bieu_tuong (emoji)
    public String mauSac;    // mau_sac (dạng #RRGGBB)
    public boolean daAn;     // da_an
    public long chaId;       // danh_muc_cha_id (0 = không có cha)
    public String tenCha;    // tên danh mục cha (rỗng nếu không có)
    public long tong;        // tổng tiền các giao dịch (tính từ GIAO_DICH)

    public boolean laChi() {
        return "CHI".equals(loai);
    }

    public String tenLoai() {
        return laChi() ? "Chi tiêu" : "Thu nhập";
    }
}
