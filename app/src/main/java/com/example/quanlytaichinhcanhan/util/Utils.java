package com.example.quanlytaichinhcanhan.util;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Utils {

    // 2350000 -> "2.350.000đ"
    public static String formatTien(long soTien) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.US);
        s.setGroupingSeparator('.');
        return new DecimalFormat("#,###", s).format(soTien) + "đ";
    }

    // "2026-11-12" -> "12/11/2026"
    public static String ngayHienThi(String iso) {
        if (iso == null) return "";
        if (iso.length() < 10) return iso;
        return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
    }

    // Calendar -> "yyyy-MM-dd" (đúng định dạng lưu trong ngay_giao_dich)
    public static String dinhDang(Calendar c) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    // Bỏ dấu tiếng Việt + chữ thường, dùng cho tìm kiếm: "Ăn uống" -> "an uong"
    public static String boDau(String s) {
        if (s == null) return "";
        String t = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return t.replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
    }

    public static int parseMau(String hex, int macDinh) {
        try {
            return Color.parseColor(hex);
        } catch (Exception e) {
            return macDinh;
        }
    }

    // Nền tròn màu nhạt cho icon danh mục
    public static GradientDrawable nenTron(String mau) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        int m = parseMau(mau, 0xFF9E9E9E);
        g.setColor((m & 0x00FFFFFF) | 0x33000000);
        return g;
    }
}
