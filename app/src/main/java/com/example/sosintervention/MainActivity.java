package com.example.sosintervention;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.AnticipateInterpolator;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;

import com.example.sosintervention.adapter.ExpertAdapter;
import com.example.sosintervention.data.ExpertData;
import com.example.sosintervention.model.Expert;
import com.example.sosintervention.utils.AnimationHelper;
import com.example.sosintervention.utils.ExtraKeys;
import com.example.sosintervention.utils.ThemeManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

/** 1. النشاط الرئيسي لتطبيق SOS Intervention */
public class MainActivity extends AppCompatActivity {

    // 2. وسم السجلات المستخدم للتحقق من تحميل البيانات أثناء التطوير
    private static final String TAG_DEBUG = "SOS_DEBUG";

    // 3. مفتاح حفظ حالة خانة التصفية عند تدوير الشاشة ببادئة الأحرف الأولى
    private static final String ETAT_FILTRE = "OE_ETAT_FILTRE";

    // 4. المدة الدنيا بالميلي ثانية لمنع فتح بطاقتين عند النقر المزدوج السريع
    private static final long DELAI_ANTI_DOUBLE_CLIC_MS = 600L;

    // 5. مدة إبقاء شاشة البداية بالميلي ثانية وهي مطابقة تماماً لمدة حركة الشعار المتجهي
    private static final long DUREE_ANIMATION_SPLASH_MS = 1000L;

    // 6. مدة حركة خروج الشعار بالتكبير والاختفاء التدريجي
    private static final long DUREE_SORTIE_SPLASH_MS = 450L;

    // 7. التأخير الزمني قبل بدء اختفاء خلفية شاشة البداية تدريجياً
    private static final long DECALAGE_FOND_SORTIE_MS = 100L;

    // 8. مدة اختفاء خلفية شاشة البداية تدريجياً
    private static final long DUREE_FONDU_FOND_MS = 350L;

    // 9. معامل تكبير الشعار أثناء حركة الخروج
    private static final float FACTEUR_ZOOM_SORTIE = 1.6f;

    // 10. مدد الحركات الزخرفية للترويسة والتصفية والعداد ودوران أيقونة المظهر
    private static final long DUREE_ENTREE_ENTETE_MS = 300L;
    private static final float DECALAGE_ENTREE_ENTETE_DP = 24f;
    private static final long DUREE_ROTATION_THEME_MS = 250L;
    private static final long DUREE_ANIM_FILTRE_MS = 220L;
    private static final float DECALAGE_ANIM_FILTRE_DP = 10f;
    private static final long DUREE_ANIM_COMPTEUR_MS = 300L;

    // 11. القائمة الرئيسية المرجعية لجميع الخبراء والتي لن يتم تفريغها أبداً ولا تُمرر للمحول مباشرة
    private ArrayList<Expert> listeComplete;

    // 12. نسخة مستقلة من القائمة مخصصة للعرض والتحديث داخل المحول دون المساس بالقائمة الرئيسية
    private ArrayList<Expert> listeAffichee;

    // 13. المحول الوحيد طوال دورة حياة النشاط المسؤول عن عرض صفوف الخبراء
    private ExpertAdapter expertAdapter;

    // 14. مراجع شريط الأدوات وعناصر الواجهة الرئيسية في الشاشة الأولى
    private MaterialToolbar toolbarPrincipale;
    private ListView lvExperts;
    private CheckBox cbDisponibles;
    private TextView tvCompteur;
    private TextView tvListeVide;

    // 15. محرك حركة عداد الخبراء المخزن لإلغاء أي حركة سابقة قبل تشغيل حركة جديدة
    private ValueAnimator animateurCompteur;

    // 16. طابع زمني لآخر نقرة مقبولة على صف من القائمة للحماية من النقر المزدوج
    private long dernierClicMs = 0L;

    // 17. مؤشر يضمن تشغيل حركة دخول الترويسة وتدرج القائمة مرة واحدة فقط في التشغيل الأول
    private boolean animationEntreeJouee = false;

    // 18. مؤشر منطقي يحدد انتهاء مدة حركة شعار البداية للسماح بالانتقال إلى الواجهة الرئيسية
    private volatile boolean animationSplashTerminee = false;

    // 19. معالج ومهمة مؤجلة لإغلاق شاشة البداية فور انتهاء حركة الشعار دون أي حظر للخيط الرئيسي
    private Handler gestionnaireSplash;
    private Runnable tacheFinSplash;

    /** 20. دالة إنشاء النشاط وتثبيت شاشة البداية وتحميل القائمة وربط المحول الوحيد */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 21. تثبيت شاشة البداية الرسمية للنظام وجوباً قبل استدعاء دالة الأب
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        // 22. التحقق من إعادة إنشاء النشاط أو تعطيل الحركات على الجهاز لتفادي أي تأخير أو حركة غير مرغوبة
        final boolean estRecreation = (savedInstanceState != null);
        final boolean animationsActives = AnimationHelper.animationsActivees(this);
        if (estRecreation || !animationsActives) {
            // 23. إنهاء شاشة البداية فوراً عند إعادة إنشاء النشاط أو عند تعطيل الحركات في النظام
            animationSplashTerminee = true;
        } else {
            // 24. إبقاء شاشة البداية ظاهرة فقط ريثما تكتمل حركة الشعار دون محاكاة أي تحميل وهمي
            splashScreen.setKeepOnScreenCondition(() -> !animationSplashTerminee);
            gestionnaireSplash = new Handler(Looper.getMainLooper());
            tacheFinSplash = () -> animationSplashTerminee = true;
            gestionnaireSplash.postDelayed(tacheFinSplash, DUREE_ANIMATION_SPLASH_MS);
        }

        // 25. إعداد حركة خروج مخصصة لشاشة البداية بتكبير الشعار وتلاشي الخلفية
        splashScreen.setOnExitAnimationListener(provider -> {
            // 26. إزالة شاشة البداية مباشرة عند إعادة الإنشاء أو عند تعطيل الحركات على الجهاز
            if (estRecreation || !animationsActives) {
                provider.remove();
                neutraliserAnimationCascade(true, false);
                return;
            }

            // 27. استخراج عرض الخلفية ومحاولة استخراج عرض الشعار بأمان لتفادي الأخطاء في بعض إصدارات النظام
            View vueFond = provider.getView();
            View vueIcone = null;
            try {
                vueIcone = provider.getIconView();
            } catch (Exception ignored) {
                vueIcone = null;
            }

            // 28. تحضير حركة تلاشي خلفية شاشة البداية مع تأخير بسيط لبداية سلسة
            ObjectAnimator animFondAlpha = ObjectAnimator.ofFloat(vueFond, View.ALPHA, 1f, 0f);
            animFondAlpha.setStartDelay(DECALAGE_FOND_SORTIE_MS);
            animFondAlpha.setDuration(DUREE_FONDU_FOND_MS);

            // 29. تجميع حركات الخروج في مجموعة واحدة متزامنة
            AnimatorSet ensembleSortie = new AnimatorSet();
            if (vueIcone != null) {
                // 30. تحريك الشعار بالتكبير والاختفاء باستخدام منحنى تسارع استباقي سلس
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
                // 31. في حال غياب عرض الشعار نكتفي بتلاشي الخلفية فقط ثم الإزالة
                ensembleSortie.play(animFondAlpha);
            }

            // 32. ضمان استدعاء دالة إزالة شاشة البداية وإطلاق حركة الدخول مرة واحدة عند الانتهاء أو الإلغاء
            final boolean[] dejaRetire = {false};
            ensembleSortie.addListener(new AnimatorListenerAdapter() {
                /** 33. إزالة شاشة البداية وإطلاق حركة دخول الشاشة الرئيسية في التشغيل الأول فقط */
                @Override
                public void onAnimationEnd(@NonNull Animator animation) {
                    if (!dejaRetire[0]) {
                        dejaRetire[0] = true;
                        provider.remove();
                        jouerAnimationEntree();
                    }
                }

                /** 34. إزالة شاشة البداية إذا تم إلغاء الحركة مع ضمان استقرار حالة العناصر */
                @Override
                public void onAnimationCancel(@NonNull Animator animation) {
                    if (!dejaRetire[0]) {
                        dejaRetire[0] = true;
                        provider.remove();
                        garantirEtatFinalEntete();
                        neutraliserAnimationCascade(true, false);
                    }
                }
            });

            // 35. تشغيل حركة خروج شاشة البداية
            ensembleSortie.start();
        });

        // 36. ربط النشاط بملف التصميم الرئيسي وتثبيت شريط الأدوات وضبط أشرطة النظام
        setContentView(R.layout.activity_main);
        ThemeManager.appliquerBarresSysteme(this);
        toolbarPrincipale = findViewById(R.id.toolbarPrincipale);
        setSupportActionBar(toolbarPrincipale);
        cbDisponibles = findViewById(R.id.cbDisponibles);
        tvCompteur = findViewById(R.id.tvCompteur);
        lvExperts = findViewById(R.id.lvExperts);
        tvListeVide = findViewById(R.id.tvListeVide);

        // 37. تحميل قائمة الخبراء الكاملة من مصدر البيانات الثابت ثم إنشاء نسخة العرض
        listeComplete = ExpertData.chargerExperts();
        listeAffichee = new ArrayList<>(listeComplete);

        // 38. إنشاء النسخة الوحيدة من المحول في المشروع بأكمله وربطها بقائمة العرض وعرض الفراغ
        expertAdapter = new ExpertAdapter(this, listeAffichee);
        lvExperts.setAdapter(expertAdapter);
        lvExperts.setEmptyView(tvListeVide);

        // 39. تعطيل حركة التدرج مباشرة عند التدوير أو تعطيل الحركات في النظام
        if (estRecreation || !animationsActives) {
            garantirEtatFinalEntete();
            neutraliserAnimationCascade(estRecreation, animationsActives);
        }

        // 40. استرجاع حالة التصفية وتعيين خانة الاختيار قبل تسجيل المستمع لمنع حدوث تحديث مزدوج للقائمة
        boolean etatFiltre = (savedInstanceState != null) && savedInstanceState.getBoolean(ETAT_FILTRE, false);
        cbDisponibles.setChecked(etatFiltre);
        if (etatFiltre) {
            // 41. تطبيق التصفية مباشرة دون حركة عند الاسترجاع بعد التدوير أو تبديل المظهر
            appliquerFiltre(true, false);
        } else {
            // 42. تحديث العداد بالعدد الكامل مباشرة عند عدم تفعيل التصفية
            mettreAJourCompteur(expertAdapter.getCount(), false);
        }

        // 43. ربط خانة التصفية بمستمع فوري بعد الاسترجاع مع تفعيل الحركة الزخرفية اللاحقة للتحديث
        cbDisponibles.setOnCheckedChangeListener((bouton, estCoche) -> appliquerFiltre(estCoche, true));

        // 44. ربط النقر على أي صف في القائمة بفتح شاشة تفاصيل الخبير مع تمرير عرض الصف للانتقال المشترك
        lvExperts.setOnItemClickListener((parent, vue, position, id) -> ouvrirFicheExpert(vue, position));

        // 45. حساب عدد الخبراء المتاحين وعدد حالات غير المتاح ذي التعريفة الأكبر من 50 ديناراً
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

        // 46. طباعة ملخص التحقق في سجل التصحيح للتأكد من سلامة البيانات وحالات الاختبار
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

    /** 47. حفظ حالة خانة التصفية عند تدوير الشاشة أو إعادة إنشاء النشاط */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (cbDisponibles != null) {
            outState.putBoolean(ETAT_FILTRE, cbDisponibles.isChecked());
        }
    }

    /** 48. تشغيل حركة دخول الترويسة وتدرج سطور القائمة مرة واحدة فقط بعد خروج شاشة البداية */
    private void jouerAnimationEntree() {
        if (animationEntreeJouee || lvExperts == null || cbDisponibles == null || tvCompteur == null) {
            return;
        }
        animationEntreeJouee = true;

        // 49. التحقق مجدداً من تفعيل الحركات على الجهاز قبل تشغيل التدرج
        if (!AnimationHelper.animationsActivees(this)) {
            garantirEtatFinalEntete();
            neutraliserAnimationCascade(true, false);
            return;
        }

        // 50. تحويل الإزاحة العمودية من وحدات الكثافة المستقلة إلى بكسل لتحريك الترويسة بنعومة
        float decalagePx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                DECALAGE_ENTREE_ENTETE_DP,
                getResources().getDisplayMetrics()
        );
        animerVueEntete(cbDisponibles, decalagePx);
        animerVueEntete(tvCompteur, decalagePx);

        // 51. تحميل حركة التدرج برمجياً وتشغيلها مرة واحدة ثم تحييدها تلقائياً عند الانتهاء
        lvExperts.setLayoutAnimation(AnimationUtils.loadLayoutAnimation(this, R.anim.layout_entree_liste));
        neutraliserAnimationCascade(false, true);
        lvExperts.scheduleLayoutAnimation();
    }

    /** 52. تحريك عنصر من الترويسة بالظهور التدريجي والانزلاق نحو موضعه مع ضمان الحالة النهائية حتى عند الإلغاء */
    private void animerVueEntete(@NonNull View vue, float decalagePx) {
        vue.setAlpha(0f);
        vue.setTranslationY(-decalagePx);
        vue.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(DUREE_ENTREE_ENTETE_MS)
                .setListener(new AnimatorListenerAdapter() {
                    /** 53. تثبيت الظهور الكامل والموضع الصفري عند انتهاء حركة الترويسة */
                    @Override
                    public void onAnimationEnd(@NonNull Animator animation) {
                        vue.setAlpha(1f);
                        vue.setTranslationY(0f);
                    }

                    /** 54. تثبيت الظهور الكامل إذا أُلغيت الحركة لمنع بقاء العنصر شفافاً */
                    @Override
                    public void onAnimationCancel(@NonNull Animator animation) {
                        vue.setAlpha(1f);
                        vue.setTranslationY(0f);
                    }
                })
                .start();
    }

    /** 55. ضمان الحالة المرئية النهائية لعناصر الترويسة دون شفافية أو إزاحة متبقية */
    private void garantirEtatFinalEntete() {
        if (cbDisponibles != null) {
            cbDisponibles.animate().cancel();
            cbDisponibles.setAlpha(1f);
            cbDisponibles.setTranslationY(0f);
        }
        if (tvCompteur != null) {
            tvCompteur.animate().cancel();
            tvCompteur.setAlpha(1f);
            tvCompteur.setTranslationY(0f);
        }
    }

    /** 56. فتح شاشة تفاصيل الخبير عبر نية صريحة مع نقل جميع الحقول والانتقال المشترك لأيقونة التخصص */
    private void ouvrirFicheExpert(View vueLigne, int position) {
        // 57. تجاهل أي نقرة ثانية سريعة تقع ضمن مهلة 600 ميلي ثانية لتفادي فتح بطاقتين
        long maintenant = SystemClock.elapsedRealtime();
        if (maintenant - dernierClicMs < DELAI_ANTI_DOUBLE_CLIC_MS) {
            return;
        }
        dernierClicMs = maintenant;

        // 58. قراءة الخبير من المحول المعروض حالياً وليس من القائمة الرئيسية لأن الترتيب يتغير عند تفعيل التصفية
        Expert expert = expertAdapter.getItem(position);
        if (expert == null) {
            return;
        }

        // 59. إنشاء نية صريحة نحو شاشة التفاصيل ونقل الحقول الإحدى عشرة بثوابت المفاتيح مع إضافة واحد للترتيب لأن الفهرس يبدأ من الصفر وتمرير العدد المعروض حالياً بدلاً من رقم ثابت
        Intent intent = new Intent(MainActivity.this, DetailActivity.class);
        intent.putExtra(ExtraKeys.KEY_NOM, expert.getNom());
        intent.putExtra(ExtraKeys.KEY_SPECIALITE, expert.getSpecialite());
        intent.putExtra(ExtraKeys.KEY_TARIF, expert.getTarifHoraire());
        intent.putExtra(ExtraKeys.KEY_TELEPHONE, expert.getTelephone());
        intent.putExtra(ExtraKeys.KEY_EMAIL, expert.getEmail());
        intent.putExtra(ExtraKeys.KEY_LATITUDE, expert.getLatitude());
        intent.putExtra(ExtraKeys.KEY_LONGITUDE, expert.getLongitude());
        intent.putExtra(ExtraKeys.KEY_DISPONIBLE, expert.isEstDisponible());
        intent.putExtra(ExtraKeys.KEY_ICONE, expert.getIconeResId());
        intent.putExtra(ExtraKeys.KEY_POSITION, position + 1);
        intent.putExtra(ExtraKeys.KEY_TOTAL, expertAdapter.getCount());

        // 60. لا نحتاج هنا إلى التحقق من توفر تطبيق خارجي لأن النية صريحة وموجهة إلى نشاط داخلي تابع لتطبيقنا
        if (vueLigne != null && AnimationHelper.animationsActivees(this)) {
            View icone = vueLigne.findViewById(R.id.ivIconeSpecialite);
            if (icone != null) {
                // 61. تفعيل الانتقال المشترك لأيقونة التخصص نحو شاشة التفاصيل عند تفعيل الحركات
                String nomTransition = getString(R.string.transition_icone_expert);
                ViewCompat.setTransitionName(icone, nomTransition);
                ActivityOptionsCompat options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                        this,
                        icone,
                        nomTransition
                );
                startActivity(intent, options.toBundle());
                return;
            }
        }
        startActivity(intent);
    }

    /** 62. تحييد حركة تدرج القائمة فور انتهائها أو مباشرة عند التدوير وتعطيل الحركات لمنع تكرارها عند التصفية */
    private void neutraliserAnimationCascade(boolean estRecreation, boolean animationsActives) {
        if (estRecreation || !animationsActives || lvExperts.getLayoutAnimation() == null) {
            // 63. إزالة حركة التخطيط مباشرة لضمان عدم تشغيلها أبداً أثناء عمليات التصفية
            lvExperts.setLayoutAnimation(null);
            return;
        }
        // 64. إزالة حركة التخطيط تلقائياً فور انتهاء عرض التدرج الأولي
        lvExperts.setLayoutAnimationListener(new Animation.AnimationListener() {
            /** 65. استدعاء عند بداية حركة التدرج دون إجراء إضافي */
            @Override
            public void onAnimationStart(Animation animation) {
            }

            /** 66. إزالة حركة التخطيط عند الانتهاء لضمان عدم إعادتها أثناء التصفية */
            @Override
            public void onAnimationEnd(Animation animation) {
                lvExperts.setLayoutAnimation(null);
            }

            /** 67. استدعاء عند تكرار الحركة دون إجراء إضافي */
            @Override
            public void onAnimationRepeat(Animation animation) {
            }
        });
    }

    /** 68. بناء قائمة جديدة ومستقلة انطلاقاً من القائمة الرئيسية المرجعية مع الحفاظ التام على الترتيب الأصلي */
    private ArrayList<Expert> construireListeFiltree(boolean uniquementDisponibles) {
        // 69. إنشاء قائمة جديدة في كل مرة دون تعديل أو تفريغ القائمة الرئيسية أبداً
        ArrayList<Expert> resultat = new ArrayList<>();
        for (Expert expert : listeComplete) {
            if (!uniquementDisponibles || expert.isEstDisponible()) {
                resultat.add(expert);
            }
        }
        return resultat;
    }

    /** 70. تطبيق التصفية بتحديث البيانات بشكل متزامن وفوري أولاً ثم تشغيل حركة زخرفية خفيفة عند الطلب */
    private void appliquerFiltre(boolean uniquementDisponibles, boolean anime) {
        // 71. حفظ العدد السابق وتحديث المحول الحالي فوراً بقائمة جديدة دون إعادة إنشائه ودون أي تأخير داخل رد نداء
        int ancienTotal = expertAdapter.getCount();
        expertAdapter.mettreAJourListe(construireListeFiltree(uniquementDisponibles));
        mettreAJourCompteur(ancienTotal, anime);
        // 72. إعادة موضع التمرير إلى أعلى القائمة دون جدولة أي حركة تدرج
        lvExperts.setSelection(0);

        // 73. تشغيل حركة بصرية زخرفية خفيفة على القائمة بعد اكتمال التحديث الفعلي للبيانات فقط
        lvExperts.animate().cancel();
        if (anime && AnimationHelper.animationsActivees(this)) {
            float decalagePx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    DECALAGE_ANIM_FILTRE_DP,
                    getResources().getDisplayMetrics()
            );
            lvExperts.setAlpha(0.4f);
            lvExperts.setTranslationY(decalagePx);
            lvExperts.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(DUREE_ANIM_FILTRE_MS)
                    .setListener(new AnimatorListenerAdapter() {
                        /** 74. تثبيت الظهور الكامل للقائمة عند نهاية حركة التصفية */
                        @Override
                        public void onAnimationEnd(@NonNull Animator animation) {
                            lvExperts.setAlpha(1f);
                            lvExperts.setTranslationY(0f);
                        }

                        /** 75. تثبيت الظهور الكامل عند الإلغاء لمنع بقاء القائمة شبه شفافة */
                        @Override
                        public void onAnimationCancel(@NonNull Animator animation) {
                            lvExperts.setAlpha(1f);
                            lvExperts.setTranslationY(0f);
                        }
                    })
                    .start();
        } else {
            lvExperts.setAlpha(1f);
            lvExperts.setTranslationY(0f);
        }
    }

    /** 76. تحديث عداد الخبراء بحركة عد رقمية سلسة مع إلغاء أي حركة سابقة وضمان القيمة النهائية */
    private void mettreAJourCompteur(int ancienNombre, boolean anime) {
        if (animateurCompteur != null) {
            animateurCompteur.cancel();
        }
        final int nouveauNombre = expertAdapter.getCount();
        if (!anime || ancienNombre == nouveauNombre || !AnimationHelper.animationsActivees(this)) {
            afficherTexteCompteur(nouveauNombre);
            return;
        }
        animateurCompteur = ValueAnimator.ofInt(ancienNombre, nouveauNombre);
        animateurCompteur.setDuration(DUREE_ANIM_COMPTEUR_MS);
        animateurCompteur.addUpdateListener(anim -> {
            int valeur = (int) anim.getAnimatedValue();
            afficherTexteCompteur(valeur);
        });
        animateurCompteur.addListener(new AnimatorListenerAdapter() {
            /** 77. تثبيت النص النهائي الصحيح للعداد عند انتهاء الحركة */
            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                afficherTexteCompteur(nouveauNombre);
            }

            /** 78. تثبيت النص النهائي الصحيح للعداد حتى في حالة إلغاء الحركة */
            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
                afficherTexteCompteur(nouveauNombre);
            }
        });
        animateurCompteur.start();
    }

    /** 79. تنسيق وعرض نص العداد باستخدام مورد المفرد والجمع في ملف النصوص */
    private void afficherTexteCompteur(int nbAffiches) {
        tvCompteur.setText(getResources().getQuantityString(R.plurals.compteur_experts, nbAffiches, nbAffiches));
    }

    /** 80. تحميل قائمة شريط الأدوات المحتوية على زر تبديل المظهر */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /** 81. تحديث أيقونة زر المظهر بين الهلال والشمس بحسب الوضع الفعلي للواجهة */
    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem itemTheme = menu.findItem(R.id.action_theme);
        if (itemTheme != null) {
            boolean estSombre = ThemeManager.estThemeSombreActif(this);
            itemTheme.setIcon(estSombre ? R.drawable.ic_theme_soleil : R.drawable.ic_theme_lune);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    /** 82. معالجة النقر على زر المظهر لفتح نافذة اختيار الوضع النهاري أو الليلي أو وضع النظام */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_theme) {
            afficherSelecteurTheme();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** 83. عرض مربع حوار Material لاختيار المظهر مع تدوير الأيقونة قبل التطبيق */
    private void afficherSelecteurTheme() {
        int modeActuel = ThemeManager.getModeSauvegarde(this);
        CharSequence[] options = new CharSequence[]{
                getString(R.string.theme_clair),
                getString(R.string.theme_sombre),
                getString(R.string.theme_systeme)
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.theme_titre_dialogue)
                .setSingleChoiceItems(options, modeActuel, (dialogue, choix) -> {
                    dialogue.dismiss();
                    if (choix == modeActuel) {
                        return;
                    }
                    // 84. تدوير أيقونة المظهر 180 درجة مع التلاشي قبل تبديل الوضع إذا كانت الحركات مفعلة
                    View vueIconeTheme = (toolbarPrincipale != null)
                            ? toolbarPrincipale.findViewById(R.id.action_theme)
                            : null;
                    if (vueIconeTheme != null && AnimationHelper.animationsActivees(this)) {
                        vueIconeTheme.animate()
                                .rotationBy(180f)
                                .scaleX(0.6f)
                                .scaleY(0.6f)
                                .alpha(0f)
                                .setDuration(DUREE_ROTATION_THEME_MS)
                                .withEndAction(() -> ThemeManager.changerTheme(this, choix))
                                .start();
                    } else {
                        ThemeManager.changerTheme(this, choix);
                    }
                })
                .show();
    }

    /** 85. إلغاء المهمة المؤجلة وحركات العداد والقائمة عند تدمير النشاط لمنع أي تسرب في الذاكرة */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gestionnaireSplash != null && tacheFinSplash != null) {
            gestionnaireSplash.removeCallbacks(tacheFinSplash);
        }
        if (animateurCompteur != null) {
            animateurCompteur.cancel();
        }
        if (lvExperts != null) {
            lvExperts.animate().cancel();
        }
    }
}
