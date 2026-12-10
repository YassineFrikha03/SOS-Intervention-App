package com.example.sosintervention;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sosintervention.data.ExpertData;
import com.example.sosintervention.model.Expert;

import java.util.ArrayList;

/** 1. النشاط الرئيسي لتطبيق SOS Intervention */
public class MainActivity extends AppCompatActivity {

    // 2. وسم السجلات المستخدم للتحقق من تحميل البيانات أثناء التطوير
    private static final String TAG_DEBUG = "SOS_DEBUG";

    // 3. القائمة الرئيسية المرجعية لجميع الخبراء والتي لن يتم تفريغها أبداً للحفاظ على البيانات عند التصفية دون إعادة إنشاء المحول
    private ArrayList<Expert> listeComplete;

    /** 4. دالة إنشاء النشاط وتحميل القائمة المرجعية للخبراء عند بدء التشغيل */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 5. ربط النشاط بملف التصميم الرئيسي
        setContentView(R.layout.activity_main);

        // 6. تحميل قائمة الخبراء الكاملة من مصدر البيانات الثابت
        listeComplete = ExpertData.chargerExperts();

        // 7. حساب عدد الخبراء المتاحين وعدد حالات غير المتاح ذي التعريفة الأكبر من 50 ديناراً
        int nbDisponibles = 0;
        int nbIndisponiblesEtChers = 0;
        for (Expert expert : listeComplete) {
            if (expert.isEstDisponible()) {
                nbDisponibles++;
            }
            if (expert.estIndisponibleEtCher()) {
                nbIndisponiblesEtChers++;
            }
        }

        // 8. طباعة ملخص التحقق في سجل التصحيح للتأكد من سلامة البيانات وحالات الاختبار
        Log.d(
                TAG_DEBUG,
                "Chargement : "
                        + listeComplete.size()
                        + " experts | "
                        + nbDisponibles
                        + " disponibles | "
                        + nbIndisponiblesEtChers
                        + " indisponibles ET tarif > 50"
        );
    }
}
