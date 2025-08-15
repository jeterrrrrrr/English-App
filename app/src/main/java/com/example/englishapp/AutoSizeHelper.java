package com.example.englishapp;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.core.widget.TextViewCompat;

public class AutoSizeHelper {
    public static ArrayAdapter<String> getAutoSizeAdapter(Context context, int src, String[] arr){
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(context, src, arr) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);

                TextView textView = view.findViewById(R.id.spinnerText); // 改為你 spinner_item.xml 的 ID
                if (textView == null && view instanceof TextView) {
                    textView = (TextView) view;
                }

                if (textView != null) {
                    TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                            textView,
                            12, // 最小字體 sp
                            18, // 最大字體 sp
                            1,  // 步進值 sp
                            TypedValue.COMPLEX_UNIT_SP
                    );
                }

                return view;
            }
        };
        return adapter;
    }

    public static void autoSize(TextView textView,int minTextSize, int maxTextSize){
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                textView,
                minTextSize,
                maxTextSize,
                1,
                TypedValue.COMPLEX_UNIT_SP
        );
    }
}
