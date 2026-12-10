package com.example.sosintervention.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.sosintervention.R;

/** 1. مدير مركزي لتخزين وتطبيق مظهر التطبيق بين الوضع النهاري والليلي ووضع النظام */
public final class ThemeManager {

    // 2. ثوابت أوضاع المظهر الثلاثة المتاحة للمستخدم
    public static final int MODE_CLAIR = 0;
    public static final int MODE_SOMBRE = 1;
    public static final int MODE_SYSTEME = 2;

    // 3. اسم ملف التفضيلات ومفتاح حفظ المظهر ببادئة الأحرف الأولى
    private static final String PREFS_NOM = "OE_PREFS";
    private static final String CLE_THEME = "OE_PREF_THEME";

    /** 4. منشئ خاص لمنع إنشاء كائنات من هذا الكلاس المساعد */
    private ThemeManager() {
    }

    /** 5. قراءة وضع المظهر المحفوظ مع اعتماد الوضع النهاري افتراضياً لمطابقة شرط الخلفية الرمادية الفاتحة */
    public static int getModeSauvegarde(@NonNull Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NOM, Context.MODE_PRIVATE);
        return prefs.getInt(CLE_THEME, MODE_CLAIR);
    }

    /** 6. التحقق مما إذا كان الوضع الليلي مفعلاً فعلياً في الإعدادات الجارية للواجهة */
    public static boolean estThemeSombreActif(@NonNull Context context) {
        int masqueNuit = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return masqueNuit == Configuration.UI_MODE_NIGHT_YES;
    }

    /** 7. تطبيق المظهر المحفوظ عند إقلاع التطبيق قبل إنشاء أي نشاط */
    public static void appliquerThemeSauvegarde(@NonNull Context context) {
        int mode = getModeSauvegarde(context);
        AppCompatDelegate.setDefaultNightMode(versModeAppCompat(mode));
    }

    /** 8. حفظ المظهر الجديد وتطبيقه بتلاشي ناعم دون استدعاء إعادة الإنشاء يدوياً لتفادي الازدواجية والوميض */
    public static void changerTheme(@NonNull AppCompatActivity activite, int nouveauMode) {
        // 9. عدم تنفيذ أي تغيير إذا اختار المستخدم الوضع المفعل حالياً بالفعل
        if (nouveauMode == getModeSauvegarde(activite)) {
            return;
        }

        // 10. حفظ الاختيار في التفضيلات المشتركة بشكل غير متزامن ليبقى بعد إغلاق التطبيق
        SharedPreferences prefs = activite.getSharedPreferences(PREFS_NOM, Context.MODE_PRIVATE);
        prefs.edit().putInt(CLE_THEME, nouveauMode).apply();

        // 11. تفعيل تلاشي ناعم للنافذة عند تبديل المظهر إذا كانت الحركات مفعلة على الجهاز
        Window fenetre = activite.getWindow();
        if (fenetre != null && AnimationHelper.animationsActivees(activite)) {
            fenetre.setWindowAnimations(R.style.AnimationFonduTheme);
        }

        // 12. نعتمد على دالة مكتبة التوافق وحدها لأنها تعيد إنشاء النشاط تلقائياً وتمنع تكرار إعادة الإنشاء
        AppCompatDelegate.setDefaultNightMode(versModeAppCompat(nouveauMode));
    }

    /** 13. ضبط ألوان أيقونات شريط الحالة وشريط التنقل لتتناسق مع الترويسة الحمراء والمظهر الحالي */
    public static void appliquerBarresSysteme(@NonNull AppCompatActivity activite) {
        Window fenetre = activite.getWindow();
        if (fenetre == null) {
            return;
        }
        WindowInsetsControllerCompat controleur = new WindowInsetsControllerCompat(fenetre, fenetre.getDecorView());
        // 14. أيقونات شريط الحالة بيضاء دائماً فوق الترويسة الحمراء المتدرجة
        controleur.setAppearanceLightStatusBars(false);
        // 15. أيقونات شريط التنقل داكنة في الوضع النهاري وفاتحة في الوضع الليلي
        controleur.setAppearanceLightNavigationBars(!estThemeSombreActif(activite));
    }

    /** 16. تحويل ثابت المظهر الداخلي إلى قيمة الوضع الليلي القياسية لمكتبة التوافق */
    private static int versModeAppCompat(int mode) {
        if (mode == MODE_SOMBRE) {
            return AppCompatDelegate.MODE_NIGHT_YES;
        }
        if (mode == MODE_SYSTEME) {
            return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
        return AppCompatDelegate.MODE_NIGHT_NO;
    }
}
