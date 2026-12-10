package com.example.sosintervention;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/** 1. النشاط الرئيسي لتطبيق SOS Intervention */
public class MainActivity extends AppCompatActivity {

    /** 2. دالة إنشاء النشاط الرئيسي وربطه بالواجهة */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 3. ربط النشاط بملف التصميم الرئيسي
        setContentView(R.layout.activity_main);
    }
}
