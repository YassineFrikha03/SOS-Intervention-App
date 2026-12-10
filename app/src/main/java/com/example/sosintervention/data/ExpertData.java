package com.example.sosintervention.data;

import com.example.sosintervention.R;
import com.example.sosintervention.model.Expert;

import java.util.ArrayList;

/** 1. كلاس نهائي يوفر مصدر البيانات الثابت لقائمة الخبراء في تونس الكبرى */
public final class ExpertData {

    /** 2. منشئ خاص لمنع إنشاء كائنات من هذا الكلاس المساعد */
    private ExpertData() {
    }

    /** 3. إنشاء وإرجاع قائمة جديدة تحتوي على أربعة عشر خبيراً مع جميع حالات الاختبار المطلوبة */
    public static ArrayList<Expert> chargerExperts() {
        // 4. تهيئة القائمة الجديدة التي ستحفظ بيانات الخبراء
        ArrayList<Expert> experts = new ArrayList<>();

        // 5. حالة اختبار: غير متاح وتعريفة تفوق 50 ديناراً (55 ديناراً، سيتحول السطر إلى رمادي مع سعر أحمر مشطوب) - وسط العاصمة
        experts.add(new Expert(
                "Mohamed Ben Salah",
                "Plombier",
                55.0,
                "+216 98 412 305",
                "mohamed.bensalah@sosintervention.tn",
                36.8008,
                10.1800,
                false,
                R.drawable.ic_plombier
        ));

        // 6. حالة اختبار: غير متاح وتعريفة تفوق 50 ديناراً (65 ديناراً، سطر رمادي وسعر أحمر مشطوب) - المرسى
        experts.add(new Expert(
                "Sami Trabelsi",
                "Serrurier",
                65.0,
                "+216 55 723 819",
                "sami.trabelsi@sosintervention.tn",
                36.8780,
                10.2995,
                false,
                R.drawable.ic_serrurier
        ));

        // 7. حالة اختبار: غير متاح وتعريفة تفوق 50 ديناراً (80 ديناراً، سطر رمادي وسعر أحمر مشطوب) - المنزه
        experts.add(new Expert(
                "Karim Jebali",
                "Chauffagiste",
                80.0,
                "+216 22 640 912",
                "karim.jebali@sosintervention.tn",
                36.8390,
                10.1710,
                false,
                R.drawable.ic_chauffagiste
        ));

        // 8. حالة اختبار حدية: غير متاح وتعريفة تساوي 50.0 ديناراً تماماً (عرض عادي لأن الشرط أكبر بشكل صارم من 50) - أريانة
        experts.add(new Expert(
                "Leila Gharbi",
                "Électricienne",
                50.0,
                "+216 97 518 240",
                "leila.gharbi@sosintervention.tn",
                36.8625,
                10.1956,
                false,
                R.drawable.ic_electricien
        ));

        // 9. حالة اختبار: غير متاح وتعريفة أقل من أو تساوي 50 ديناراً (35 ديناراً، عرض عادي) - باردو
        experts.add(new Expert(
                "Youssef Mansouri",
                "Réparateur machine à café",
                35.0,
                "+216 24 831 607",
                "youssef.mansouri@sosintervention.tn",
                36.8092,
                10.1406,
                false,
                R.drawable.ic_cafe
        ));

        // 10. حالة اختبار: غير متاح وتعريفة أقل من أو تساوي 50 ديناراً (45 ديناراً، عرض عادي) - بن عروس
        experts.add(new Expert(
                "Amira Khelifi",
                "Technicienne Télécom",
                45.0,
                "+216 52 904 173",
                "amira.khelifi@sosintervention.tn",
                36.7531,
                10.2189,
                false,
                R.drawable.ic_telecom
        ));

        // 11. حالة اختبار: متاح وتعريفة تفوق 50 ديناراً (60 ديناراً، عرض عادي رغم ارتفاع السعر) - البحيرة 1
        experts.add(new Expert(
                "Nizar Bouazizi",
                "Technicien climatisation",
                60.0,
                "+216 99 310 584",
                "nizar.bouazizi@sosintervention.tn",
                36.8345,
                10.2382,
                true,
                R.drawable.ic_climatisation
        ));

        // 12. حالة اختبار: متاح وتعريفة تفوق 50 ديناراً (70 ديناراً، عرض عادي رغم ارتفاع السعر) - النصر
        experts.add(new Expert(
                "Hatem Dridi",
                "Vitrier",
                70.0,
                "+216 58 214 769",
                "hatem.dridi@sosintervention.tn",
                36.8648,
                10.1636,
                true,
                R.drawable.ic_vitrier
        ));

        // 13. حالة اختبار: متاح وتعريفة عشرية أقل من 50 ديناراً (37.5 ديناراً للتحقق من تنسيق الرقم العشري) - المنار
        experts.add(new Expert(
                "Ines Mejri",
                "Réparatrice électroménager",
                37.5,
                "+216 21 475 930",
                "ines.mejri@sosintervention.tn",
                36.8336,
                10.1489,
                true,
                R.drawable.ic_electromenager
        ));

        // 14. حالة اختبار: متاح وتعريفة قياسية أقل من 50 ديناراً (40 ديناراً، عرض عادي) - سكرة
        experts.add(new Expert(
                "Mehdi Ayari",
                "Menuisier",
                40.0,
                "+216 95 628 411",
                "mehdi.ayari@sosintervention.tn",
                36.8856,
                10.2442,
                true,
                R.drawable.ic_menuisier
        ));

        // 15. حالة اختبار: متاح وتعريفة قياسية أقل من 50 ديناراً (45 ديناراً، عرض عادي) - رادس
        experts.add(new Expert(
                "Faten Chaabane",
                "Plombière",
                45.0,
                "+216 50 382 146",
                "faten.chaabane@sosintervention.tn",
                36.7681,
                10.2753,
                true,
                R.drawable.ic_plombier
        ));

        // 16. حالة اختبار: متاح وتعريفة اقتصادية أقل من 50 ديناراً (30 ديناراً، عرض عادي) - منوبة
        experts.add(new Expert(
                "Bilel Hamdi",
                "Électricien",
                30.0,
                "+216 29 715 280",
                "bilel.hamdi@sosintervention.tn",
                36.8081,
                10.1011,
                true,
                R.drawable.ic_electricien
        ));

        // 17. حالة اختبار: متاح وتعريفة تساوي 50 ديناراً تماماً (عرض عادي) - مقرين
        experts.add(new Expert(
                "Sonia Rezgui",
                "Serrurière",
                50.0,
                "+216 92 846 503",
                "sonia.rezgui@sosintervention.tn",
                36.7717,
                10.2367,
                true,
                R.drawable.ic_serrurier
        ));

        // 18. حالة اختبار: متاح وأقل تعريفة في القائمة (25 ديناراً، عرض عادي) - مونبليزير
        experts.add(new Expert(
                "Walid Kacem",
                "Technicien Télécom",
                25.0,
                "+216 54 193 827",
                "walid.kacem@sosintervention.tn",
                36.8188,
                10.1869,
                true,
                R.drawable.ic_telecom
        ));

        // 19. إرجاع القائمة المكتملة للأربعة عشر خبيراً
        return experts;
    }
}
