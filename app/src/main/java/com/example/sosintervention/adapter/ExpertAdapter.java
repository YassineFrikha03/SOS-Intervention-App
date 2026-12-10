package com.example.sosintervention.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.sosintervention.R;
import com.example.sosintervention.model.Expert;

import java.util.List;

/** 1. محول مخصص لعرض قائمة الخبراء داخل القائمة العمودية مع إعادة تدوير العناصر */
public class ExpertAdapter extends ArrayAdapter<Expert> {

    // 2. أداة تحميل وتضخيم ملف تخطيط السطر المخزنة مرة واحدة لتحسين الأداء
    private final LayoutInflater inflater;

    // 3. الألوان المحملة مسبقاً مرة واحدة في المنشئ لتجنب قراءتها المتكررة عند كل عرض سطر
    private final int couleurGrisClair;
    private final int couleurRougeTarif;
    private final int couleurTextePrincipal;

    /** 4. منشئ المحول الذي يهيئ قائمة العرض والألوان المرجعية وأداة التضخيم */
    public ExpertAdapter(@NonNull Context context, @NonNull List<Expert> experts) {
        // 5. تمرير الصفر كمعرف تخطيط لأننا نتولى تضخيم السطر المخصص يدوياً
        super(context, 0, experts);
        this.inflater = LayoutInflater.from(context);
        this.couleurGrisClair = ContextCompat.getColor(context, R.color.gris_clair_ligne);
        this.couleurRougeTarif = ContextCompat.getColor(context, R.color.rouge_tarif);
        this.couleurTextePrincipal = ContextCompat.getColor(context, R.color.texte_principal);
    }

    /** 6. فئة داخلية ثابتة لحفظ مراجع عناصر السطر وتفادي استدعاء البحث عن العناصر عند التمرير */
    private static class ViewHolder {
        // 7. مراجع مكونات الواجهة الخمسة في سطر الخبير
        final ImageView ivIconeSpecialite;
        final TextView tvNomExpert;
        final TextView tvSpecialite;
        final TextView tvTarif;
        final ImageView ivPastilleDispo;

        /** 8. منشئ حامل العناصر لربط المكونات مرة واحدة فقط عند إنشاء السطر */
        ViewHolder(@NonNull View vueLigne) {
            this.ivIconeSpecialite = vueLigne.findViewById(R.id.ivIconeSpecialite);
            this.tvNomExpert = vueLigne.findViewById(R.id.tvNomExpert);
            this.tvSpecialite = vueLigne.findViewById(R.id.tvSpecialite);
            this.tvTarif = vueLigne.findViewById(R.id.tvTarif);
            this.ivPastilleDispo = vueLigne.findViewById(R.id.ivPastilleDispo);
        }
    }

    /** 9. بناء أو إعادة تدوير سطر الخبير وملؤه بالبيانات المناسبة للموضع المطلوب */
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        // 10. التحقق من وجود سطر قابل لإعادة التدوير وإلا نضخم تخطيطاً جديداً مع الأب دون إرفاق فوري
        View vueLigne = convertView;
        ViewHolder holder;
        if (vueLigne == null) {
            vueLigne = inflater.inflate(R.layout.item_expert, parent, false);
            holder = new ViewHolder(vueLigne);
            vueLigne.setTag(holder);
        } else {
            // 11. استرجاع حامل العناصر المحفوظ مسبقاً دون استدعاء جديد للبحث عن المكونات
            holder = (ViewHolder) vueLigne.getTag();
        }

        // 12. استخراج كائن الخبير في الموضع الحالي مع حارس أمان في حالة القيمة الفارغة
        Expert expert = getItem(position);
        if (expert == null) {
            return vueLigne;
        }

        // 13. تعبئة الأيقونة والاسم والتخصص والتعريفة المنسقة من نموذج الخبير
        holder.ivIconeSpecialite.setImageResource(expert.getIconeResId());
        holder.tvNomExpert.setText(expert.getNom());
        holder.tvSpecialite.setText(expert.getSpecialite());
        holder.tvTarif.setText(expert.getTarifFormate());

        // 14. تحديث مؤشر التوفر الأخضر أو الأحمر مع وصف إمكانية الوصول المناسب
        if (expert.isEstDisponible()) {
            holder.ivPastilleDispo.setImageResource(R.drawable.pastille_disponible);
            holder.ivPastilleDispo.setContentDescription(getContext().getString(R.string.cd_disponible));
        } else {
            holder.ivPastilleDispo.setImageResource(R.drawable.pastille_indisponible);
            holder.ivPastilleDispo.setContentDescription(getContext().getString(R.string.cd_indisponible));
        }

        // 15. تطبيق قاعدة العرض الشرطية باستخدام دالة النموذج المركزية للخبير غير المتاح بسعر يفوق 50 ديناراً
        if (expert.estIndisponibleEtCher()) {
            // 16. تلوين خلفية السطر بالرمادي الفاتح وتلوين التعريفة بالأحمر مع وضع خط شطب عليها
            vueLigne.setBackgroundColor(couleurGrisClair);
            holder.tvTarif.setTextColor(couleurRougeTarif);
            holder.tvTarif.setPaintFlags(holder.tvTarif.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            // 17. إعادة تهيئة كاملة للنمط الافتراضي لأن السطر قد يكون معاد التدوير من عنصر سابق رمادي ومشطوب
            vueLigne.setBackgroundColor(Color.TRANSPARENT);
            holder.tvTarif.setTextColor(couleurTextePrincipal);
            holder.tvTarif.setPaintFlags(holder.tvTarif.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }

        // 18. إرجاع السطر الجاهز للعرض داخل القائمة
        return vueLigne;
    }

    /** 19. تحديث بيانات القائمة دون إعادة إنشاء المحول مع تحذير بعدم تمرير نفس مرجع القائمة الداخلية للمحول لأن التنظيف سيفرغها قبل الإضافة */
    public void mettreAJourListe(@NonNull List<Expert> nouvelleListe) {
        // 20. إيقاف التحديث التلقائي المؤقت لتجنب إعادة رسم الواجهة مرتين متتاليتين وتحديث المحول نفسه دون إنشاء نسخة جديدة
        setNotifyOnChange(false);
        clear();
        addAll(nouvelleListe);
        // 21. إطلاق تحديث واحد للواجهة مع إعادة تفعيل الإشعار التلقائي تلقائياً
        notifyDataSetChanged();
    }
}
