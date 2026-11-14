package com.example.quanlytaichinhcanhan.activity;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.quanlytaichinhcanhan.model.NguoiDung;

public class SessionManager {
    private static final String PREF_NAME = "UserSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_FULL_NAME = "fullName";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }
    // Lấy email đã được lưu ngầm trên thiết bị
    public String getSavedEmail() {

        return pref.getString(KEY_EMAIL, "");
    }
    // Hàm tạo/lưu phiên đăng nhập nhận trực tiếp đối tượng NguoiDung
    public void createLoginSession(NguoiDung user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, user.getNguoiDungId());
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putString(KEY_FULL_NAME, user.getHoTen());
        editor.apply();
    }
    // Lấy thông tin user hiện tại dưới dạng Model NguoiDung nếu cần dùng nhanh
    public NguoiDung getUserDetails() {
        if (!isLoggedIn()) {
            return null;
        }
        int id = pref.getInt(KEY_USER_ID, -1);
        String email = pref.getString(KEY_EMAIL, "");
        String fullName = pref.getString(KEY_FULL_NAME, "");
        return new NguoiDung(id, email, fullName);
    }
    // Kiểm tra trạng thái đăng nhập
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    // Đăng xuất
    public void logoutUser() {
        editor.remove(KEY_IS_LOGGED_IN);
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_FULL_NAME);
        editor.apply();
    }
}
