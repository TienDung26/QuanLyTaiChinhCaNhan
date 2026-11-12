package com.example.quanlytaichinhcanhan.model;

public class Budget {
    public long id;           // ngan_sach_id
    public long danhMucId;    // danh_muc_id
    public long hanMuc;       // han_muc
    public int nguong;        // nguong_canh_bao (%)
    public boolean batCanhBao; // bat_canh_bao

    // Phần trăm đã dùng so với hạn mức (hanMuc luôn > 0 do CHECK trong DB)
    public int phanTram(long daDung) {
        return (int) (daDung * 100 / hanMuc);
    }
}
