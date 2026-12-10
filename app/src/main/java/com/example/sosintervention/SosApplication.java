package com.example.sosintervention;

import android.app.Application;

import com.example.sosintervention.utils.ThemeManager;

/** 1. فئة التطبيق الرئيسية لتطبيق المظهر المحفوظ فور الإقلاع وقبل إنشاء أي نشاط */
public class SosApplication extends Application {

    /** 2. دالة تهيئة التطبيق وتطبيق اختيار المستخدم للمظهر من التفضيلات المشتركة */
    @Override
    public void onCreate() {
        super.onCreate();
        // 3. استدعاء مدير المظهر لضبط الوضع النهاري أو الليلي أو وضع النظام منذ بداية التشغيل
        ThemeManager.appliquerThemeSauvegarde(this);
    }
}
