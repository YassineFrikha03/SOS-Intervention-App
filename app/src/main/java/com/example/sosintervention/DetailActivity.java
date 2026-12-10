package com.example.sosintervention;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sosintervention.utils.ExtraKeys;

import java.util.Locale;

/** 1. شاشة تفاصيل الخبير المؤقتة للتحقق من استقبال جميع البيانات والترتيب بدقة */
public class DetailActivity extends AppCompatActivity {

    // 2. وسم السجلات المستخدم للتحقق من استقبال البيانات الإضافية
    private static final String TAG_DEBUG = "SOS_DEBUG";

    /** 3. دالة إنشاء شاشة التفاصيل وقراءة جميع البيانات المستلمة عبر ثوابت المفاتيح */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 4. ربط النشاط بملف التصميم المؤقت لشاشة التفاصيل
        setContentView(R.layout.activity_detail);

        // 5. التحقق من وجود النية ومفتاح اسم الخبير كحارس أمان قبل العرض
        Intent intent = getIntent();
        String nom = (intent != null) ? intent.getStringExtra(ExtraKeys.KEY_NOM) : null;
        if (intent == null || nom == null) {
            Toast.makeText(this, R.string.toast_donnees_manquantes, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 6. قراءة بقية البيانات الإضافية الأحد عشر بنفس الثوابت وبقيم افتراضية آمنة
        String specialite = intent.getStringExtra(ExtraKeys.KEY_SPECIALITE);
        double tarif = intent.getDoubleExtra(ExtraKeys.KEY_TARIF, 0.0);
        String telephone = intent.getStringExtra(ExtraKeys.KEY_TELEPHONE);
        String email = intent.getStringExtra(ExtraKeys.KEY_EMAIL);
        double latitude = intent.getDoubleExtra(ExtraKeys.KEY_LATITUDE, 0.0);
        double longitude = intent.getDoubleExtra(ExtraKeys.KEY_LONGITUDE, 0.0);
        boolean estDisponible = intent.getBooleanExtra(ExtraKeys.KEY_DISPONIBLE, false);
        int iconeResId = intent.getIntExtra(ExtraKeys.KEY_ICONE, 0);
        int position = intent.getIntExtra(ExtraKeys.KEY_POSITION, 0);
        int total = intent.getIntExtra(ExtraKeys.KEY_TOTAL, 0);

        // 7. تهيئة شريط الإجراءات العلوي بعنوان اسم الخبير وزر الرجوع
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(nom);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        // 8. استخراج عناصر الواجهة المؤقتة لعرض الأيقونة والترتيب وتفاصيل التحقق
        ImageView ivDetailIcone = findViewById(R.id.ivDetailIcone);
        TextView tvRang = findViewById(R.id.tvRang);
        TextView tvDebugExtras = findViewById(R.id.tvDebugExtras);

        // 9. تعيين أيقونة التخصص فقط إذا كان معرف المورد صالحاً وغير صفري
        if (iconeResId != 0) {
            ivDetailIcone.setImageResource(iconeResId);
        }

        // 10. عرض الترتيب باستخدام الصيغة المعرفة في ملف النصوص
        tvRang.setText(getString(R.string.format_rang, position, total));

        // 11. تنسيق نص التحقق المؤقت لعرض كافة القيم المستقبَلة للمستخدم
        String etatTexte = getString(estDisponible ? R.string.cd_disponible : R.string.cd_indisponible);
        String texteDebug = String.format(
                Locale.US,
                getString(R.string.format_debug_extras),
                nom,
                specialite != null ? specialite : "",
                tarif,
                telephone != null ? telephone : "",
                email != null ? email : "",
                latitude,
                longitude,
                etatTexte,
                iconeResId,
                position,
                total
        );
        tvDebugExtras.setText(texteDebug);

        // 12. طباعة جميع القيم الإحدى عشرة المستلمة في سجل التصحيح للتحقق من أنواعها ودقتها
        Log.d(
                TAG_DEBUG,
                "DetailActivity extras => "
                        + "nom=" + nom
                        + " | specialite=" + specialite
                        + " | tarif=" + tarif
                        + " | telephone=" + telephone
                        + " | email=" + email
                        + " | lat=" + latitude
                        + " | lng=" + longitude
                        + " | disponible=" + estDisponible
                        + " | icone=" + iconeResId
                        + " | position=" + position
                        + " | total=" + total
        );

        // 13. TODO الجزء 4: تصميم البطاقة النهائية وإضافة أزرار الاتصال وتحديد الموقع وطلب عرض السعر عبر النوايا الضمنية
    }

    /** 14. إنهاء شاشة التفاصيل عند الضغط على زر الرجوع في الشريط العلوي للحفاظ على حالة التصفية في الشاشة الرئيسية دون إعادة إنشائها */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
