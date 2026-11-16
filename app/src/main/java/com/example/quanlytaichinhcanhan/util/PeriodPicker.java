package com.example.quanlytaichinhcanhan.util;

import android.app.DatePickerDialog;
import android.content.Context;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.Calendar;
import java.util.Locale;

// Hộp chọn khoảng thời gian dùng chung cho màn Chi tiết và màn Thống kê
public class PeriodPicker {

    public interface OnPicked {
        void onPicked(String nhan, String tuNgay, String denNgay);
    }

    public static final String[] TUY_CHON = {
            "Hôm nay", "Tuần này", "Tháng này", "Tháng trước", "Năm nay",
            "Khoảng thời gian tùy chọn"
    };

    // Trả về {từ ngày, đến ngày} dạng yyyy-MM-dd cho lựa chọn 0..4
    public static String[] tinhKhoang(int viTri) {
        Calendar a = Calendar.getInstance();
        Calendar b = Calendar.getInstance();
        switch (viTri) {
            case 1: // Tuần này: thứ 2 -> chủ nhật
                int thu = a.get(Calendar.DAY_OF_WEEK); // CN = 1, T2 = 2 ...
                int lui = (thu == Calendar.SUNDAY) ? 6 : thu - Calendar.MONDAY;
                a.add(Calendar.DAY_OF_MONTH, -lui);
                b = (Calendar) a.clone();
                b.add(Calendar.DAY_OF_MONTH, 6);
                break;
            case 2: // Tháng này
                a.set(Calendar.DAY_OF_MONTH, 1);
                b.set(Calendar.DAY_OF_MONTH, b.getActualMaximum(Calendar.DAY_OF_MONTH));
                break;
            case 3: // Tháng trước
                a.add(Calendar.MONTH, -1);
                a.set(Calendar.DAY_OF_MONTH, 1);
                b = (Calendar) a.clone();
                b.set(Calendar.DAY_OF_MONTH, b.getActualMaximum(Calendar.DAY_OF_MONTH));
                break;
            case 4: // Năm nay
                a.set(Calendar.MONTH, Calendar.JANUARY);
                a.set(Calendar.DAY_OF_MONTH, 1);
                b.set(Calendar.MONTH, Calendar.DECEMBER);
                b.set(Calendar.DAY_OF_MONTH, 31);
                break;
            default: // 0: Hôm nay
                break;
        }
        return new String[]{Utils.dinhDang(a), Utils.dinhDang(b)};
    }

    public static void hien(Context ctx, OnPicked cb) {
        new AlertDialog.Builder(ctx)
                .setTitle("Chọn khoảng thời gian")
                .setItems(TUY_CHON, (d, which) -> {
                    if (which < 5) {
                        String[] r = tinhKhoang(which);
                        cb.onPicked(TUY_CHON[which], r[0], r[1]);
                    } else {
                        chonTuyChinh(ctx, cb);
                    }
                })
                .show();
    }

    // Chọn ngày bắt đầu, rồi chọn ngày kết thúc
    private static void chonTuyChinh(Context ctx, OnPicked cb) {
        Calendar now = Calendar.getInstance();
        Toast.makeText(ctx, "Chọn ngày bắt đầu", Toast.LENGTH_SHORT).show();
        new DatePickerDialog(ctx, (v1, y1, m1, d1) -> {
            String tu = String.format(Locale.US, "%04d-%02d-%02d", y1, m1 + 1, d1);
            Toast.makeText(ctx, "Chọn ngày kết thúc", Toast.LENGTH_SHORT).show();
            new DatePickerDialog(ctx, (v2, y2, m2, d2) -> {
                String den = String.format(Locale.US, "%04d-%02d-%02d", y2, m2 + 1, d2);
                if (den.compareTo(tu) < 0) {
                    Toast.makeText(ctx, "Ngày kết thúc phải sau ngày bắt đầu",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                cb.onPicked(Utils.ngayHienThi(tu) + " - " + Utils.ngayHienThi(den), tu, den);
            }, y1, m1, d1).show();
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)).show();
    }
}
