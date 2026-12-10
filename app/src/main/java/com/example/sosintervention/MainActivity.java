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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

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

    // 8. القائمة الرئيسية المرجعية لجميع الخبراء والتي لن يتم تفريغها أبداً للحفاظ على البيانات عند التصفية دون إعادة إنشاء المحول
    private ArrayList<Expert> listeComplete;

    // 9. مؤشر منطقي يحدد انتهاء مدة حركة شعار البداية للسماح بالانتقال إلى الواجهة الرئيسية
    private volatile boolean animationSplashTerminee = false;

    // 10. معالج ومهمة مؤجلة لإغلاق شاشة البداية فور انتهاء حركة الشعار دون أي حظر للخيط الرئيسي
    private Handler gestionnaireSplash;
    private Runnable tacheFinSplash;

    /** 11. دالة إنشاء النشاط وتثبيت شاشة البداية وتحميل القائمة المرجعية للخبراء */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 12. تثبيت شاشة البداية الرسمية للنظام وجوباً قبل استدعاء دالة الأب
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        // 13. التحقق من إعادة إنشاء النشاط أو تعطيل الحركات على الجهاز لتفادي أي تأخير أو حركة غير مرغوبة
        final boolean estRecreation = (savedInstanceState != null);
        final boolean animationsActives = AnimationHelper.animationsActivees(this);
        if (estRecreation || !animationsActives) {
            // 14. إنهاء شاشة البداية فوراً عند إعادة إنشاء النشاط أو عند تعطيل الحركات في النظام
            animationSplashTerminee = true;
        } else {
            // 15. إبقاء شاشة البداية ظاهرة فقط ريثما تكتمل حركة الشعار دون محاكاة أي تحميل وهمي
            splashScreen.setKeepOnScreenCondition(() -> !animationSplashTerminee);
            gestionnaireSplash = new Handler(Looper.getMainLooper());
            tacheFinSplash = () -> animationSplashTerminee = true;
            gestionnaireSplash.postDelayed(tacheFinSplash, DUREE_ANIMATION_SPLASH_MS);
        }

        // 16. إعداد حركة خروج مخصصة لشاشة البداية بتكبير الشعار وتلاشي الخلفية
        splashScreen.setOnExitAnimationListener(provider -> {
            // 17. إزالة شاشة البداية مباشرة عند إعادة الإنشاء أو عند تعطيل الحركات على الجهاز
            if (estRecreation || !animationsActives) {
                provider.remove();
                return;
            }

            // 18. استخراج عرض الخلفية ومحاولة استخراج عرض الشعار بأمان لتفادي الأخطاء في بعض إصدارات النظام
            View vueFond = provider.getView();
            View vueIcone = null;
            try {
                vueIcone = provider.getIconView();
            } catch (Exception ignored) {
                vueIcone = null;
            }

            // 19. تحضير حركة تلاشي خلفية شاشة البداية مع تأخير بسيط لبداية سلسة
            ObjectAnimator animFondAlpha = ObjectAnimator.ofFloat(vueFond, View.ALPHA, 1f, 0f);
            animFondAlpha.setStartDelay(DECALAGE_FOND_SORTIE_MS);
            animFondAlpha.setDuration(DUREE_FONDU_FOND_MS);

            // 20. تجميع حركات الخروج في مجموعة واحدة متزامنة
            AnimatorSet ensembleSortie = new AnimatorSet();
            if (vueIcone != null) {
                // 21. تحريك الشعار بالتكبير والاختفاء باستخدام منحنى تسارع استباقي سلس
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
                // 22. في حال غياب عرض الشعار نكتفي بتلاشي الخلفية فقط ثم الإزالة
                ensembleSortie.play(animFondAlpha);
            }

            // 23. ضمان استدعاء دالة إزالة شاشة البداية مرة واحدة عند انتهاء الحركة أو إلغائها
            final boolean[] dejaRetire = {false};
            ensembleSortie.addListener(new AnimatorListenerAdapter() {
                /** 24. إزالة شاشة البداية فور انتهاء حركة الخروج */
                @Override
                public void onAnimationEnd(@NonNull Animator animation) {
                    if (!dejaRetire[0]) {
                        dejaRetire[0] = true;
                        provider.remove();
                    }
                }

                /** 25. إزالة شاشة البداية إذا تم إلغاء الحركة لضمان عدم بقاء الشاشة عالقة */
                @Override
                public void onAnimationCancel(@NonNull Animator animation) {
                    if (!dejaRetire[0]) {
                        dejaRetire[0] = true;
                        provider.remove();
                    }
                }
            });

            // 26. تشغيل حركة خروج شاشة البداية
            ensembleSortie.start();
        });

        // 27. ربط النشاط بملف التصميم الرئيسي
        setContentView(R.layout.activity_main);

        // 28. تحميل قائمة الخبراء الكاملة من مصدر البيانات الثابت
        listeComplete = ExpertData.chargerExperts();

        // 29. حساب عدد الخبراء المتاحين وعدد حالات غير المتاح ذي التعريفة الأكبر من 50 ديناراً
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

        // 30. طباعة ملخص التحقق في سجل التصحيح للتأكد من سلامة البيانات وحالات الاختبار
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

    /** 31. إلغاء المهمة المؤجلة عند تدمير النشاط لمنع أي تسرب في الذاكرة */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gestionnaireSplash != null && tacheFinSplash != null) {
            gestionnaireSplash.removeCallbacks(tacheFinSplash);
        }
    }
}
