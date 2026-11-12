package com.example.quanlytaichinhcanhan.fragment;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

// Màn hình tạm cho các mục chưa làm (Trang chủ, Kế hoạch, Báo cáo, Cài đặt)
public class PlaceholderFragment extends Fragment {

    public static PlaceholderFragment newInstance(String ten) {
        PlaceholderFragment f = new PlaceholderFragment();
        Bundle b = new Bundle();
        b.putString("ten", ten);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        String ten = getArguments() == null ? "" : getArguments().getString("ten", "");
        TextView tv = new TextView(requireContext());
        tv.setText(ten + "\n(Màn hình này chưa làm)");
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(18);
        tv.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return tv;
    }
}
