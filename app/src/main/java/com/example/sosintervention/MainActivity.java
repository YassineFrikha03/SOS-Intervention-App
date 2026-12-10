package com.example.sosintervention;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.AnticipateInterpolator;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.example.sosintervention.adapter.ExpertAdapter;
import com.example.sosintervention.data.ExpertData;
import com.example.sosintervention.model.Expert;
import com.example.sosintervention.utils.AnimationHelper;

import java.util.ArrayList;

/** 1. النشاط الرئيسي لتطبيق SOS Intervention */
public class MainActivity extends AppCompatActivity {

    // 2. وسم السجلات المستخدم للتحقق من تحميل البيانات أثناء التطوير
    private static final String TAG_DEBUG = "SOS_DEBUG";

    // 3. مدة إبقاء شاشة البداية بالميلي ثانية وهي مطابقة تماماً لمدة حركة الشعار المتجهي
    private static final long DUREE_ANIMATION_SPLASH_MS = 1000L;

    // 4. مدة حركة خروج الشعار بالتكبير والاختفاء التدريجي
    private static final long DUREE_SORTIE_SPLASH_MS = 450L;

    // 5. التأخير الزمني قبل بدء اختفاء خلفية شاشة البداية تدريجياً
    private static final long DECALAGE_FOND_SORTIE_MS = 100L;

    // 6. مدة اختفاء خلفية شاشة البداية تدريجياً
    private static final long DUREE_FONDU_FOND_MS = 350L;

    // 7. معامل تكبير الشعار أثناء حركة الخروج
    private static final float FACTEUR_ZOOM_SORTIE = 1.6f;

    // 8. القائمة الرئيسية المرجعية لجميع الخبراء والتي لن يتم تفريغها أبداً ولا تُمرر للمحول مباشرة
    private ArrayList<Expert> listeComplete;

    // 9. نسخة مستقلة من القائمة مخصصة للعرض والتحديث داخل المحول دون المساس بالقائمة الرئيسية
    private ArrayList<Expert> listeAffichee;

    // 10. المحول الوحيد طوال دورة حياة النشاط المسؤول عن عرض صفوف الخبراء
    private ExpertAdapter expertAdapter;

    // 11. مراجع عناصر الواجهة الرئيسية في الشاشة الأولى
    private ListView lvExperts;
    private CheckBox cbDisponibles;
    private TextView tvCompteur;
    private TextView tvListeVide;

    // 12. مؤشر منطقي يحدد انتهاء مدة حركة شعار البداية للسماح بالانتقال إلى الواجهة الرئيسية
    private volatile boolean animationSplashTerminee = false;

    // 13. معالج ومهمة مؤجلة لإغلاق شاشة البداية فور انتهاء حركة الشعار دون أي حظر للخيط الرئيسي
    private Handler gestionnaireSplash;
    private Runnable tacheFinSplash;

    /** 14. دالة إنشاء النشاط وتثبيت شاشة البداية وتحميل القائمة وربط المحول الوحيد */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 15. تثبيت شاشة البداية الرسمية للنظام وجوباً قبل استدعاء دالة الأب
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        // 16. التحقق من إعادة إنشاء النشاط أو تعطيل الحركات على الجهاز لتفادي أي تأخير أو حركة غير مرغوبة
        final boolean estRecreation = (savedInstanceState != null);
        final boolean animationsActives = AnimationHelper.animationsActivees(this);
        if (estRecreation || !animationsActives) {
            // 17. إنهاء شاشة البداية فوراً عند إعادة إنشاء النشاط أو عند تعطيل الحركات في النظام
            animationSplashTerminee = true;
        } else {
            // 18. إبقاء شاشة البداية ظاهرة فقط ريثما تكتمل حركة الشعار دون محاكاة أي تحميل وهمي
            splashScreen.setKeepOnScreenCondition(() -> !animationSplashTerminee);
            gestionnaireSplash = new Handler(Looper.getMainLooper());
            tacheFinSplash = () -> animationSplashTerminee = true;
            gestionnaireSplash.postDelayed(tacheFinSplash, DUREE_ANIMATION_SPLASH_MS);
        }

        // 19. إعداد حركة خروج مخصصة لشاشة البداية بتكبير الشعار وتلاشي الخلفية
        splashScreen.setOnExitAnimationListener(provider -> {
            // 20. إزالة شاشة البداية مباشرة عند إعادة الإنشاء أو عند تعطيل الحركات على الجهاز
            if (estRecreation || !animationsActives) {
                provider.remove();
                return;
            }

            // 21. استخراج عرض الخلفية ومحاولة استخراج عرض الشعار بأمان لتفادي الأخطاء في بعض إصدارات النظام
            View vueFond = provider.getView();
            View vueIcone = null;
            try {
                vueIcone = provider.getIconView();
            } catch (Exception ignored) {
                vueIcone = null;
            }

            // 22. تحضير حركة تلاشي خلفية شاشة البداية مع تأخير بسيط لبداية سلسة
            ObjectAnimator animFondAlpha = ObjectAnimator.ofFloat(vueFond, View.ALPHA, 1f, 0f);
            animFondAlpha.setStartDelay(DECALAGE_FOND_SORTIE_MS);
            animFondAlpha.setDuration(DUREE_FONDU_FOND_MS);

            // 23. تجميع حركات الخروج في مجموعة واحدة متزامنة
            AnimatorSet ensembleSortie = new AnimatorSet();
            if (vueIcone != null) {
                // 24. تحريك الشعار بالتكبير والاختفاء باستخدام منحنى تسارع استباقي سلس
                ObjectAnimator animScaleX = ObjectAnimator.ofFloat(vueIcone, View.SCALE_X, 1f, FACTEUR_ZOOM_SORTIE);
                ObjectAnimator animScaleY = ObjectAnimator.ofFloat(vueIcone, View.SCALE_Y, 1f, FACTEUR_ZOOM_SORTIE);
                ObjectAnimator animIconeAlpha = ObjectAnimator.ofFloat(vueIcone, View.ALPHA, 1f, 0f);

                AnticipateInterpolator interpolateurSortie = new AnticipateInterpolator();
                animScaleX.setDuration(DUREE_SORTIE_SPLASH_MS);
                animScaleY.setDuration(DUREE_SORTIE_SPLASH_MS);
                animIconeAlpha.setDuration(DUREE_SORTIE_SPLASH_MS);
                animScaleX.setInterpolator(interpolateurSortie);
                animScaleY.setInterpolator(interpolateurSortie);
                animIconeAlpha.setInterpolator(interpolateurSortie);

                ensembleSortie.playTogether(animScaleX, animScaleY, animIconeAlpha, animFondAlpha);
            } else {
                // 25. في حال غياب عرض الشعار نكتفي بتلاشي الخلفية فقط ثم الإزالة
                ensembleSortie.play(animFondAlpha);
            }

            // 26. ضمان استدعاء دالة إزالة شاشة البداية مرة واحدة عند انتهاء الحركة أو إلغائها
            final boolean[] dejaRetire = {false};
            ensembleSortie.addListener(new AnimatorListenerAdapter() {
                /** 27. إزالة شاشة البداية فور انتهاء حركة الخروج */
                @Override
                public void onAnimationEnd(@NonNull Animator animation) {
                    if (!dejaRetire[0]) {
                        dejaRetire[0] = true;
                        provider.remove();
                    }
                }

                /** 28. إزالة شاشة البداية إذا تم إلغاء الحركة لضمان عدم بقاء الشاشة عالقة */
                @Override
                public void onAnimationCancel(@NonNull Animator animation) {
                    if (!dejaRetire[0]) {
                        dejaRetire[0] = true;
                        provider.remove();
                    }
                }
            });

            // 29. تشغيل حركة خروج شاشة البداية
            ensembleSortie.start();
        });

        // 30. ربط النشاط بملف التصميم الرئيسي واستخراج عناصر الواجهة
        setContentView(R.layout.activity_main);
        cbDisponibles = findViewById(R.id.cbDisponibles);
        tvCompteur = findViewById(R.id.tvCompteur);
        lvExperts = findViewById(R.id.lvExperts);
        tvListeVide = findViewById(R.id.tvListeVide);

        // 31. تحميل قائمة الخبراء الكاملة من مصدر البيانات الثابت ثم إنشاء نسخة العرض
        listeComplete = ExpertData.chargerExperts();
        listeAffichee = new ArrayList<>(listeComplete);

        // 32. إنشاء النسخة الوحيدة من المحول في المشروع بأكمله وربطها بقائمة العرض وعرض الفراغ
        expertAdapter = new ExpertAdapter(this, listeAffichee);
        lvExperts.setAdapter(expertAdapter);
        lvExperts.setEmptyView(tvListeVide);

        // 33. تحديث نص العداد ليعرض العدد الأولي للخبراء الظاهرين
        mettreAJourCompteur();

        // 34. ربط خانة التصفية بمستمع فوري يعيد تصفية القائمة دون أي زر تأكيد إضافي
        cbDisponibles.setOnCheckedChangeListener((bouton, estCoche) -> appliquerFiltre(estCoche));

        // 35. TODO الجزء 3: إضافة مستمع النقر على سطر الخبير لفتح شاشة التفاصيل عبر نية صريحة

        // 36. حساب عدد الخبراء المتاحين وعدد حالات غير المتاح ذي التعريفة الأكبر من 50 ديناراً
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

        // 37. طباعة ملخص التحقق في سجل التصحيح للتأكد من سلامة البيانات وحالات الاختبار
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

    /** 38. بناء قائمة جديدة ومستقلة انطلاقاً من القائمة الرئيسية المرجعية مع الحفاظ التام على الترتيب الأصلي */
    private ArrayList<Expert> construireListeFiltree(boolean uniquementDisponibles) {
        // 39. إنشاء قائمة جديدة في كل مرة دون تعديل أو تفريغ القائمة الرئيسية أبداً
        ArrayList<Expert> resultat = new ArrayList<>();
        for (Expert expert : listeComplete) {
            if (!uniquementDisponibles || expert.isEstDisponible()) {
                resultat.add(expert);
            }
        }
        return resultat;
    }

    /** 40. تطبيق التصفية بتحديث المحول الموجود نفسه دون إنشاء نسخة جديدة منه ودون تمرير قائمة العرض الداخلية */
    private void appliquerFiltre(boolean uniquementDisponibles) {
        // 41. تحديث المحول الحالي بقائمة جديدة تماماً لتجنب تفريغ القائمة الداخلية قبل الإضافة والالتزام بعدم إعادة إنشاء المحول
        expertAdapter.mettreAJourListe(construireListeFiltree(uniquementDisponibles));
        mettreAJourCompteur();
        // 42. إعادة موضع التمرير إلى أعلى القائمة بعد كل عملية تصفية
        lvExperts.setSelection(0);
    }

    /** 43. تحديث نص عداد الخبراء المعروضين حالياً في القائمة */
    private void mettreAJourCompteur() {
        int nbAffiches = expertAdapter.getCount();
        tvCompteur.setText(getResources().getQuantityString(R.plurals.compteur_experts, nbAffiches, nbAffiches));
    }

    /** 44. إلغاء المهمة المؤجلة عند تدمير النشاط لمنع أي تسرب في الذاكرة */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gestionnaireSplash != null && tacheFinSplash != null) {
            gestionnaireSplash.removeCallbacks(tacheFinSplash);
        }
    }
}
