package com.example.quanlytaichinhcanhan.model;

public class NguoiDung {
    private int nguoiDungId;
    private String email;
    private String matKhauHash;
    private String hoTen;
    private String soDienThoai;
    private String ngaySinh;
    private String anhDaiDien;
    private String ngayTao;

    // Constructor đầy đủ để map dữ liệu từ Cursor của SQLite
    public NguoiDung(int nguoiDungId, String email, String matKhauHash, String hoTen,
                     String soDienThoai, String ngaySinh, String anhDaiDien, String ngayTao) {
        this.nguoiDungId = nguoiDungId;
        this.email = email;
        this.matKhauHash = matKhauHash;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.ngaySinh = ngaySinh;
        this.anhDaiDien = anhDaiDien;
        this.ngayTao = ngayTao;
    }

    // Constructor rút gọn phục vụ cho đăng nhập (chỉ cần ID, email, họ tên)
    public NguoiDung(int nguoiDungId, String email, String hoTen) {
        this.nguoiDungId = nguoiDungId;
        this.email = email;
        this.hoTen = hoTen;
    }

    // Các Getters và Setters
    public int getNguoiDungId() { return nguoiDungId; }
    public void setNguoiDungId(int nguoiDungId) { this.nguoiDungId = nguoiDungId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMatKhauHash() { return matKhauHash; }
    public void setMatKhauHash(String matKhauHash) { this.matKhauHash = matKhauHash; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(String ngaySinh) { this.ngaySinh = ngaySinh; }

    public String getAnhDaiDien() { return anhDaiDien; }
    public void setAnhDaiDien(String anhDaiDien) { this.anhDaiDien = anhDaiDien; }

    public String getNgayTao() { return ngayTao; }
    public void setNgayTao(String ngayTao) { this.ngayTao = ngayTao; }
}
