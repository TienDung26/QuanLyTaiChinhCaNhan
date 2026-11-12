package com.example.quanlytaichinhcanhan.model;

// Ứng với 1 dòng của bảng GIAO_DICH (kèm tên danh mục và tên ví)
public class Transaction {
    public long id;            // giao_dich_id
    public long soTien;        // so_tien
    public String ngay;        // ngay_giao_dich (yyyy-MM-dd)
    public String tieuDe;      // tieu_de
    public String ghiChu;      // ghi_chu
    public long danhMucId;     // danh_muc_id
    public String tenDanhMuc;  // lấy từ DANH_MUC
    public String bieuTuong;   // lấy từ DANH_MUC
    public String tenVi;       // lấy từ VI
    public String loai;        // loai_giao_dich: THU / CHI
}
