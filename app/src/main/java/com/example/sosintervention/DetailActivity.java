package com.example.sosintervention;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.widget.ImageViewCompat;

import com.example.sosintervention.model.Expert;
import com.example.sosintervention.utils.ExtraKeys;
import com.example.sosintervention.utils.PaletteSpecialite;
import com.example.sosintervention.utils.ThemeManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

/** 1. شاشة بطاقة التدخل الكاملة للخبير بترويسة متدرجة حسب التخصص ونوايا ضمنية آمنة */
public class DetailActivity extends AppCompatActivity {

    // 2. وسم السجلات المستخدم للتحقق من استقبال البيانات الإضافية وتتبع الأخطاء
    private static final String TAG_DEBUG = "SOS_DEBUG";

    // 3. معامل تعتيم نهاية تدرج الترويسة ونصف قطر الزوايا السفلية بوحدات الكثافة
    private static final float RATIO_ASSOMBRISSEMENT_ENTETE = 0.35f;
    private static final float RAYON_ENTETE_DP = 28f;

    // 4. كائن الخبير المعاد بناؤه محلياً من الحقول المستلمة لإعادة استخدام منطق النموذج دون تكرار
    private Expert expert;

    // 5. ترتيب الخبير والعدد الإجمالي ضمن القائمة المعروضة في الشاشة الرئيسية
    private int position;
    private int total;

    // 6. أزرار الإجراءات السريعة الثلاثة التي تبقى مفعلة دائماً حتى لغير المتاحين
    private MaterialButton btnAppeler;
    private MaterialButton btnLocaliser;
    private MaterialButton btnDevis;

    /** 7. دالة إنشاء شاشة التفاصيل وقراءة الحقول الإحدى عشرة وبناء البطاقة الكاملة */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 8. ربط النشاط بملف التصميم المحدّث لبطاقة الخبير وتثبيت شريط الأدوات وضبط أشرطة النظام
        setContentView(R.layout.activity_detail);
        ThemeManager.appliquerBarresSysteme(this);
        MaterialToolbar toolbarDetail = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbarDetail);

        // 9. التحقق من وجود النية ومفتاح اسم الخبير كحارس أمان قبل متابعة العرض
        Intent intent = getIntent();
        String nom = (intent != null) ? intent.getStringExtra(ExtraKeys.KEY_NOM) : null;
        if (intent == null || nom == null) {
            Toast.makeText(this, R.string.toast_donnees_manquantes, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 10. قراءة الحقول المستلمة حقلاً بحقل عبر مفاتيح البادئة الموحدة وبقيم افتراضية آمنة
        String specialite = intent.getStringExtra(ExtraKeys.KEY_SPECIALITE);
        double tarif = intent.getDoubleExtra(ExtraKeys.KEY_TARIF, 0.0);
        String telephone = intent.getStringExtra(ExtraKeys.KEY_TELEPHONE);
        String email = intent.getStringExtra(ExtraKeys.KEY_EMAIL);
        double latitude = intent.getDoubleExtra(ExtraKeys.KEY_LATITUDE, 0.0);
        double longitude = intent.getDoubleExtra(ExtraKeys.KEY_LONGITUDE, 0.0);
        boolean estDisponible = intent.getBooleanExtra(ExtraKeys.KEY_DISPONIBLE, false);
        int iconeResId = intent.getIntExtra(ExtraKeys.KEY_ICONE, 0);
        position = intent.getIntExtra(ExtraKeys.KEY_POSITION, 0);
        total = intent.getIntExtra(ExtraKeys.KEY_TOTAL, 0);

        // 11. تصل البيانات حقلاً بحقل وفق شروط المشروع ثم نعيد بناء كائن الخبير محلياً لإعادة استخدام دوال النموذج
        expert = new Expert(
                nom,
                specialite != null ? specialite : "",
                tarif,
                telephone != null ? telephone : "",
                email != null ? email : "",
                latitude,
                longitude,
                estDisponible,
                iconeResId
        );

        // 12. تهيئة شريط الأدوات العلوي بعنوان اسم الخبير وزر الرجوع
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(expert.getNom());
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        // 13. طباعة جميع القيم الإحدى عشرة المستلمة في سجل التصحيح للتحقق من سلامة النقل
        Log.d(
                TAG_DEBUG,
                "DetailActivity extras => "
                        + "nom=" + expert.getNom()
                        + " | specialite=" + expert.getSpecialite()
                        + " | tarif=" + expert.getTarifHoraire()
                        + " | telephone=" + expert.getTelephone()
                        + " | email=" + expert.getEmail()
                        + " | lat=" + expert.getLatitude()
                        + " | lng=" + expert.getLongitude()
                        + " | disponible=" + expert.isEstDisponible()
                        + " | icone=" + expert.getIconeResId()
                        + " | position=" + position
                        + " | total=" + total
        );

        // 14. ربط عناصر الواجهة وتعبئة بطاقة التدخل بكافة بيانات الخبير والتدرج اللوني للتخصص
        afficherFicheExpert();

        // 15. ربط زر الاتصال بفتح تطبيق الهاتف المجهز بالرقم دون الحاجة لأي صلاحية
        btnAppeler.setOnClickListener(vue -> appelerExpert());

        // 16. ربط زر تحديد الموقع بفتح تطبيق الخرائط عبر الإحداثيات الجغرافية
        btnLocaliser.setOnClickListener(vue -> localiserExpert());

        // 17. ربط زر طلب عرض السعر بمربع حوار لاختيار البريد الإلكتروني أو الرسائل القصيرة
        btnDevis.setOnClickListener(vue -> afficherChoixCanalDevis());
    }

    /** 18. تعبئة جميع مكونات البطاقة وتوليد خلفية الترويسة المتدرجة بلون التخصص */
    private void afficherFicheExpert() {
        LinearLayout blocEnteteDetail = findViewById(R.id.blocEnteteDetail);
        ImageView ivIconeDetail = findViewById(R.id.ivIconeDetail);
        TextView tvNomDetail = findViewById(R.id.tvNomDetail);
        TextView tvSpecialiteDetail = findViewById(R.id.tvSpecialiteDetail);
        TextView tvRang = findViewById(R.id.tvRang);
        TextView tvBadgeDispo = findViewById(R.id.tvBadgeDispo);
        TextView tvTarifDetail = findViewById(R.id.tvTarifDetail);
        TextView tvMentionTarif = findViewById(R.id.tvMentionTarif);
        TextView tvTelephoneDetail = findViewById(R.id.tvTelephoneDetail);
        TextView tvEmailDetail = findViewById(R.id.tvEmailDetail);
        TextView tvGpsDetail = findViewById(R.id.tvGpsDetail);
        btnAppeler = findViewById(R.id.btnAppeler);
        btnLocaliser = findViewById(R.id.btnLocaliser);
        btnDevis = findViewById(R.id.btnDevis);

        // 19. توليد تدرج لوني من لون التخصص إلى نسخة أغمق منه مع تدوير الزوايا السفلية للترويسة
        int couleurSpecialite = PaletteSpecialite.couleurPour(this, expert.getIconeResId());
        int couleurFoncee = ColorUtils.blendARGB(
                couleurSpecialite,
                ContextCompat.getColor(this, R.color.black),
                RATIO_ASSOMBRISSEMENT_ENTETE
        );
        float rayonPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                RAYON_ENTETE_DP,
                getResources().getDisplayMetrics()
        );
        GradientDrawable degradeEntete = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{couleurSpecialite, couleurFoncee}
        );
        degradeEntete.setCornerRadii(new float[]{0f, 0f, 0f, 0f, rayonPx, rayonPx, rayonPx, rayonPx});
        blocEnteteDetail.setBackground(degradeEntete);
        if (getWindow() != null) {
            getWindow().setStatusBarColor(couleurFoncee);
        }

        // 20. عرض أيقونة التخصص وتظليلها بلون التخصص داخل الدائرة البيضاء إذا كان المعرف صالحاً
        if (expert.getIconeResId() != 0) {
            ivIconeDetail.setImageResource(expert.getIconeResId());
            ImageViewCompat.setImageTintList(ivIconeDetail, ColorStateList.valueOf(couleurSpecialite));
        }

        // 21. عرض الاسم والتخصص وترتيب المتدخل في القائمة المعروضة
        tvNomDetail.setText(expert.getNom());
        tvSpecialiteDetail.setText(expert.getSpecialite());
        tvRang.setText(getString(R.string.format_rang, position, total));

        // 22. تهيئة شارة التوفر الخضراء أو الحمراء حسب حالة الخبير
        if (expert.isEstDisponible()) {
            tvBadgeDispo.setText(R.string.badge_disponible);
            tvBadgeDispo.setBackgroundResource(R.drawable.badge_disponible);
        } else {
            tvBadgeDispo.setText(R.string.badge_indisponible);
            tvBadgeDispo.setBackgroundResource(R.drawable.badge_indisponible);
        }

        // 23. عرض التعريفة المنسقة وتطبيق التلوين الأحمر والتشطيب والملاحظة إذا كان غير متاح وسعره يفوق 50 ديناراً
        tvTarifDetail.setText(expert.getTarifFormate());
        if (expert.estIndisponibleEtCher()) {
            tvTarifDetail.setTextColor(ContextCompat.getColor(this, R.color.rouge_tarif));
            tvTarifDetail.setPaintFlags(tvTarifDetail.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            tvMentionTarif.setVisibility(View.VISIBLE);
        } else {
            tvTarifDetail.setTextColor(ContextCompat.getColor(this, R.color.texte_principal));
            tvTarifDetail.setPaintFlags(tvTarifDetail.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            tvMentionTarif.setVisibility(View.GONE);
        }

        // 24. عرض رقم الهاتف والبريد الإلكتروني والإحداثيات الجغرافية بنقطة عشرية قياسية
        tvTelephoneDetail.setText(expert.getTelephone());
        tvEmailDetail.setText(expert.getEmail());
        tvGpsDetail.setText(String.format(
                Locale.US,
                "%.5f, %.5f",
                expert.getLatitude(),
                expert.getLongitude()
        ));
    }

    /** 25. تنظيف رقم الهاتف من المسافات والشرطات والأقواس للحصول على رابط اتصال أو رسالة صالح */
    private String nettoyerNumeroTelephone(String numeroBrut) {
        if (numeroBrut == null) {
            return "";
        }
        return numeroBrut.replaceAll("[\\s\\-()]", "");
    }

    /** 26. فتح لوحة الاتصال الهاتفي بالرقم النظيف دون صلاحية اتصال مباشر لأن المستخدم يؤكد المكالمة بنفسه */
    private void appelerExpert() {
        // 27. إزالة المسافات والرموز من الرقم لضمان صلاحية رابط الهاتف والتحقق من عدم فراغه
        String numero = nettoyerNumeroTelephone(expert.getTelephone());
        if (numero.isEmpty()) {
            Toast.makeText(this, R.string.toast_numero_invalide, Toast.LENGTH_SHORT).show();
            return;
        }
        // 28. استخدام نية الطلب الهاتفي الآمنة التي تفتح لوحة الأرقام فقط ولا تتطلب أي صلاحية خطيرة
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + numero));
        lancerIntentSecurise(intent, R.string.toast_pas_app_appel);
    }

    /** 29. فتح أي تطبيق خرائط متوفر على موقع الخبير الجغرافي دون فرض حزمة محددة */
    private void localiserExpert() {
        // 30. تنسيق الإحداثيات بالمحلية الأمريكية لضمان النقطة العشرية بدلاً من الفاصلة مع ترميز اسم الخبير لمنع تعطل الرابط بسبب المسافات والرموز الخاصة
        String lat = String.format(Locale.US, "%.6f", expert.getLatitude());
        String lng = String.format(Locale.US, "%.6f", expert.getLongitude());
        Uri uriGeo = Uri.parse(
                "geo:" + lat + "," + lng
                        + "?q=" + lat + "," + lng + "(" + Uri.encode(expert.getNom()) + ")"
        );
        // 31. إرسال نية العرض الجغرافي عبر الدالة الآمنة لعرض التنبيه عند غياب تطبيق خرائط
        Intent intent = new Intent(Intent.ACTION_VIEW, uriGeo);
        lancerIntentSecurise(intent, R.string.toast_pas_app_carte);
    }

    /** 32. بناء موضوع رسالة طلب عرض السعر متضمناً تخصص الخبير واسمه */
    private String construireSujetDevis() {
        return getString(R.string.devis_sujet, expert.getSpecialite(), expert.getNom());
    }

    /** 33. بناء نص رسالة طلب عرض السعر مع ذكر الاسم والتخصص وإنهائها بالتوقيع الرسمي دون أي حرف بعده */
    private String construireCorpsDevis() {
        // 34. إلحاق التوقيع الموحد من ملف المفاتيح في نهاية النص مباشرة دون أي مسافة أو علامة بعده
        String corps = getString(R.string.devis_corps, expert.getNom(), expert.getSpecialite())
                + "\n"
                + ExtraKeys.SIGNATURE;
        // 35. تحقق أمان للتأكد من أن نص الرسالة ينتهي تماماً بالتوقيع المطلوب
        if (!corps.endsWith(ExtraKeys.SIGNATURE)) {
            Log.e(TAG_DEBUG, "Corps du devis invalide : signature finale absente");
        }
        return corps;
    }

    /** 36. عرض نافذة اختيار قناة إرسال طلب عرض السعر بين البريد الإلكتروني والرسالة القصيرة */
    private void afficherChoixCanalDevis() {
        CharSequence[] canaux = new CharSequence[]{
                getString(R.string.canal_email),
                getString(R.string.canal_sms)
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_choix_canal)
                .setItems(canaux, (dialogue, choix) -> {
                    if (choix == 0) {
                        envoyerDevisParEmail();
                    } else {
                        envoyerDevisParSms();
                    }
                })
                .show();
    }

    /** 37. إرسال طلب عرض السعر عبر البريد الإلكتروني باستخدام نية الإرسال الموجه مع ترميز الرابط وتمرير الإضافات */
    private void envoyerDevisParEmail() {
        // 38. التحقق من صحة وعدم فراغ البريد الإلكتروني للخبير قبل بناء النية
        String email = expert.getEmail().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, R.string.toast_email_invalide, Toast.LENGTH_SHORT).show();
            return;
        }
        String sujet = construireSujetDevis();
        String corps = construireCorpsDevis();

        // 39. تضمين الموضوع والنص داخل الرابط وفي الإضافات معاً لضمان التوافق مع جميع تطبيقات البريد دون تكرار المستلم
        String uriEmail = "mailto:" + email
                + "?subject=" + Uri.encode(sujet)
                + "&body=" + Uri.encode(corps);
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse(uriEmail));
        intent.putExtra(Intent.EXTRA_SUBJECT, sujet);
        intent.putExtra(Intent.EXTRA_TEXT, corps);
        lancerIntentSecurise(intent, R.string.toast_pas_app_message);
    }

    /** 40. إرسال طلب عرض السعر عبر رسالة قصيرة بنفس النص الموقع والرقم النظيف */
    private void envoyerDevisParSms() {
        // 41. التحقق من عدم فراغ رقم الهاتف بعد تنظيفه قبل بناء نية الرسالة القصيرة
        String numero = nettoyerNumeroTelephone(expert.getTelephone());
        if (numero.isEmpty()) {
            Toast.makeText(this, R.string.toast_numero_invalide, Toast.LENGTH_SHORT).show();
            return;
        }
        String corps = construireCorpsDevis();
        // 42. استخدام نية الإرسال الموجه للرسائل القصيرة مع تمرير نص الرسالة الموقع
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + numero));
        intent.putExtra("sms_body", corps);
        lancerIntentSecurise(intent, R.string.toast_pas_app_sms);
    }

    /** 43. الدالة الوحيدة لتشغيل جميع النوايا الضمنية بأمان بعد التحقق من وجود تطبيق متوافق */
    private void lancerIntentSecurise(@NonNull Intent intent, @StringRes int messageErreur) {
        // 44. التحقق الإلزامي من وجود تطبيق قادر على معالجة النية الضمنية قبل محاولة تشغيلها
        if (intent.resolveActivity(getPackageManager()) != null) {
            try {
                // 45. حماية مزدوجة بالتقاط الاستثناء في حال تعذر فتح التطبيق الخارجي لحظة الإطلاق
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                // 46. إعلام المستخدم برسالة واضحة ومحددة عند عدم توفر التطبيق المطلوب
                Toast.makeText(this, messageErreur, Toast.LENGTH_LONG).show();
            }
        } else {
            // 47. عرض رسالة التنبيه الصريحة دون تعطل التطبيق عند غياب أي تطبيق متوافق
            Toast.makeText(this, messageErreur, Toast.LENGTH_LONG).show();
        }
    }

    /** 48. إنهاء شاشة التفاصيل عند الضغط على زر الرجوع في الشريط العلوي للحفاظ على حالة التصفية في الشاشة الرئيسية */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
