package com.example.sosintervention.adapter;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.view.ViewCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.sosintervention.R;
import com.example.sosintervention.model.Expert;
import com.example.sosintervention.utils.AnimationHelper;
import com.example.sosintervention.utils.PaletteSpecialite;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

/** 1. محول مخصص لعرض بطاقات الخبراء الملونة داخل القائمة العمودية مع إعادة تدوير العناصر ونبض التوفر */
public class ExpertAdapter extends ArrayAdapter<Expert> {

    // 2. شفافية تظليل دائرة الأيقونة بنسبة خمسة عشر بالمئة من لون التخصص
    private static final int ALPHA_FOND_ICONE = 38;

    // 3. مدة دورة النبض اللطيف لهالة مؤشر التوفر بالميلي ثانية
    private static final long DUREE_HALO_MS = 1400L;

    // 4. أداة تحميل وتضخيم ملف تخطيط البطاقة المخزنة مرة واحدة لتحسين الأداء
    private final LayoutInflater inflater;

    // 5. الألوان المحملة مسبقاً من سياق النشاط للتكيف التلقائي مع الوضعين النهاري والليلي
    private final int couleurSurfaceCarte;
    private final int couleurGrisClair;
    private final int couleurRougeTarif;
    private final int couleurTextePrincipal;

    /** 6. منشئ المحول الذي يهيئ قائمة العرض والألوان المرجعية وأداة التضخيم */
    public ExpertAdapter(@NonNull Context context, @NonNull List<Expert> experts) {
        // 7. تمرير الصفر كمعرف تخطيط لأننا نتولى تضخيم البطاقة المخصصة يدوياً
        super(context, 0, experts);
        this.inflater = LayoutInflater.from(context);
        this.couleurSurfaceCarte = ContextCompat.getColor(context, R.color.surface_carte);
        this.couleurGrisClair = ContextCompat.getColor(context, R.color.gris_clair_ligne);
        this.couleurRougeTarif = ContextCompat.getColor(context, R.color.rouge_tarif);
        this.couleurTextePrincipal = ContextCompat.getColor(context, R.color.texte_principal);
    }

    /** 8. فئة داخلية ثابتة لحفظ مراجع عناصر البطاقة ومحرك نبض الهالة لمنع تسرب الحركات عند التدوير */
    private static class ViewHolder {
        // 9. مراجع البطاقة والشريط الجانبي والدائرة ومكونات عرض بيانات الخبير
        final MaterialCardView carteExpert;
        final View vLisereSpecialite;
        final FrameLayout flFondIcone;
        final ImageView ivIconeSpecialite;
        final TextView tvNomExpert;
        final TextView tvSpecialite;
        final TextView tvTarif;
        final ImageView ivPastilleDispo;

        // 10. محرك نبض الهالة ومؤشر حالة التوفر الخاص بهذا السطر المعروض
        ObjectAnimator animateurHalo;
        boolean doitPulser = false;

        /** 11. منشئ حامل العناصر لربط المكونات مرة واحدة فقط عند إنشاء البطاقة */
        ViewHolder(@NonNull View vueLigne) {
            this.carteExpert = vueLigne.findViewById(R.id.carteExpert);
            this.vLisereSpecialite = vueLigne.findViewById(R.id.vLisereSpecialite);
            this.flFondIcone = vueLigne.findViewById(R.id.flFondIcone);
            this.ivIconeSpecialite = vueLigne.findViewById(R.id.ivIconeSpecialite);
            this.tvNomExpert = vueLigne.findViewById(R.id.tvNomExpert);
            this.tvSpecialite = vueLigne.findViewById(R.id.tvSpecialite);
            this.tvTarif = vueLigne.findViewById(R.id.tvTarif);
            this.ivPastilleDispo = vueLigne.findViewById(R.id.ivPastilleDispo);
        }

        /** 12. إيقاف نبض الهالة وإرجاع مؤشر التوفر إلى مقياسه وشفافيته الافتراضيين */
        void arreterHalo() {
            if (animateurHalo != null) {
                animateurHalo.cancel();
            }
            ivPastilleDispo.setScaleX(1f);
            ivPastilleDispo.setScaleY(1f);
            ivPastilleDispo.setAlpha(1f);
        }

        /** 13. تشغيل نبض هالة ناعم ومستمر على مؤشر الخبير المتاح فقط */
        void demarrerHalo() {
            arreterHalo();
            PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.3f, 1f);
            PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.3f, 1f);
            PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat(View.ALPHA, 1f, 0.6f, 1f);
            animateurHalo = ObjectAnimator.ofPropertyValuesHolder(ivPastilleDispo, scaleX, scaleY, alpha);
            animateurHalo.setDuration(DUREE_HALO_MS);
            animateurHalo.setRepeatCount(ObjectAnimator.INFINITE);
            animateurHalo.start();
        }
    }

    /** 14. بناء أو إعادة تدوير بطاقة الخبير وملؤها بالبيانات والألوان المناسبة للموضع المطلوب */
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        // 15. التحقق من وجود بطاقة قابلة لإعادة التدوير وإلا نضخم تخطيطاً جديداً مع الأب دون إرفاق فوري
        View vueLigne = convertView;
        ViewHolder holder;
        if (vueLigne == null) {
            vueLigne = inflater.inflate(R.layout.item_expert, parent, false);
            holder = new ViewHolder(vueLigne);
            vueLigne.setTag(holder);

            // 16. تسجيل مستمع ارتباط واحد فقط بالنافذة لإيقاف الهالة عند الانفصال وإعادة تشغيلها عند العودة
            final ViewHolder holderFixe = holder;
            vueLigne.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                /** 17. إعادة تشغيل الهالة عند عودة البطاقة للظهور إذا كان الخبير متاحاً والحركات مفعلة */
                @Override
                public void onViewAttachedToWindow(@NonNull View v) {
                    if (holderFixe.doitPulser && AnimationHelper.animationsActivees(getContext())) {
                        holderFixe.demarrerHalo();
                    }
                }

                /** 18. إيقاف الهالة فوراً عند خروج البطاقة من النافذة لتجنب استهلاك الموارد وتسرب الحركات */
                @Override
                public void onViewDetachedFromWindow(@NonNull View v) {
                    holderFixe.arreterHalo();
                }
            });
        } else {
            // 19. استرجاع حامل العناصر المحفوظ مسبقاً دون استدعاء جديد للبحث عن المكونات
            holder = (ViewHolder) vueLigne.getTag();
        }

        // 20. إيقاف أي هالة سابقة في بداية كل ربط لمنع ظهورها بالخطأ على خبير غير متاح بعد التمرير السريع
        holder.arreterHalo();
        holder.doitPulser = false;

        // 21. استخراج كائن الخبير في الموضع الحالي مع حارس أمان في حالة القيمة الفارغة
        Expert expert = getItem(position);
        if (expert == null) {
            return vueLigne;
        }

        // 22. مسح اسم الانتقال المشترك عند كل ربط حتى لا يحمل الاسم إلا الصف الذي نُقر عليه فعلياً
        ViewCompat.setTransitionName(holder.ivIconeSpecialite, null);

        // 23. تطبيق لون التخصص على الشريط الجانبي وخلفية الدائرة الشفافة وتظليل الأيقونة
        int couleurSpecialite = PaletteSpecialite.couleurPour(getContext(), expert.getIconeResId());
        holder.vLisereSpecialite.setBackgroundColor(couleurSpecialite);
        ViewCompat.setBackgroundTintList(
                holder.flFondIcone,
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(couleurSpecialite, ALPHA_FOND_ICONE))
        );
        holder.ivIconeSpecialite.setImageResource(expert.getIconeResId());
        ImageViewCompat.setImageTintList(holder.ivIconeSpecialite, ColorStateList.valueOf(couleurSpecialite));

        // 24. تعبئة الاسم والتخصص والتعريفة المنسقة من نموذج الخبير
        holder.tvNomExpert.setText(expert.getNom());
        holder.tvSpecialite.setText(expert.getSpecialite());
        holder.tvTarif.setText(expert.getTarifFormate());

        // 25. تحديث مؤشر التوفر الأخضر أو الأحمر وتشغيل الهالة حصرياً للخبير المتاح عند تفعيل الحركات
        if (expert.isEstDisponible()) {
            holder.ivPastilleDispo.setImageResource(R.drawable.pastille_disponible);
            holder.ivPastilleDispo.setContentDescription(getContext().getString(R.string.cd_disponible));
            holder.doitPulser = true;
            if (AnimationHelper.animationsActivees(getContext())) {
                holder.demarrerHalo();
            }
        } else {
            holder.ivPastilleDispo.setImageResource(R.drawable.pastille_indisponible);
            holder.ivPastilleDispo.setContentDescription(getContext().getString(R.string.cd_indisponible));
        }

        // 26. تطبيق قاعدة العرض الشرطية باستخدام دالة النموذج المركزية للخبير غير المتاح بسعر يفوق 50 ديناراً
        if (expert.estIndisponibleEtCher()) {
            // 27. تلوين خلفية البطاقة بالرمادي الفاتح وتلوين التعريفة بالأحمر مع وضع خط شطب عليها
            holder.carteExpert.setCardBackgroundColor(couleurGrisClair);
            holder.tvTarif.setTextColor(couleurRougeTarif);
            holder.tvTarif.setPaintFlags(holder.tvTarif.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            // 28. إعادة تهيئة كاملة للنمط الافتراضي لأن البطاقة قد تكون معادة التدوير من عنصر سابق رمادي ومشطوب
            holder.carteExpert.setCardBackgroundColor(couleurSurfaceCarte);
            holder.tvTarif.setTextColor(couleurTextePrincipal);
            holder.tvTarif.setPaintFlags(holder.tvTarif.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }

        // 29. إرجاع البطاقة الجاهزة للعرض داخل القائمة
        return vueLigne;
    }

    /** 30. تحديث بيانات القائمة دون إعادة إنشاء المحول مع تحذير بعدم تمرير نفس مرجع القائمة الداخلية للمحول لأن التنظيف سيفرغها قبل الإضافة */
    public void mettreAJourListe(@NonNull List<Expert> nouvelleListe) {
        // 31. إيقاف التحديث التلقائي المؤقت لتجنب إعادة رسم الواجهة مرتين متتاليتين وتحديث المحول نفسه دون إنشاء نسخة جديدة
        setNotifyOnChange(false);
        clear();
        addAll(nouvelleListe);
        // 32. إطلاق تحديث واحد للواجهة مع إعادة تفعيل الإشعار التلقائي تلقائياً
        notifyDataSetChanged();
    }
}
