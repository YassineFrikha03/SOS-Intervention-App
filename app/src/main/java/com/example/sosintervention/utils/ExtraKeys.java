package com.example.sosintervention.utils;

/** 1. كلاس نهائي يحتوي على مفاتيح نقل البيانات بين الأنشطة ببادئة الأحرف الأولى */
public final class ExtraKeys {

    // 2. مفتاح نقل اسم الخبير
    public static final String KEY_NOM = "OE_EXPERT_NOM";

    // 3. مفتاح نقل تخصص الخبير
    public static final String KEY_SPECIALITE = "OE_EXPERT_SPECIALITE";

    // 4. مفتاح نقل التعريفة الساعية للخبير
    public static final String KEY_TARIF = "OE_EXPERT_TARIF";

    // 5. مفتاح نقل رقم هاتف الخبير
    public static final String KEY_TELEPHONE = "OE_EXPERT_TELEPHONE";

    // 6. مفتاح نقل البريد الإلكتروني للخبير
    public static final String KEY_EMAIL = "OE_EXPERT_EMAIL";

    // 7. مفتاح نقل خط العرض الجغرافي لموقع الخبير
    public static final String KEY_LATITUDE = "OE_EXPERT_LATITUDE";

    // 8. مفتاح نقل خط الطول الجغرافي لموقع الخبير
    public static final String KEY_LONGITUDE = "OE_EXPERT_LONGITUDE";

    // 9. مفتاح نقل حالة توفر الخبير
    public static final String KEY_DISPONIBLE = "OE_EXPERT_DISPONIBLE";

    // 10. مفتاح نقل معرف أيقونة تخصص الخبير
    public static final String KEY_ICONE = "OE_EXPERT_ICONE";

    // 11. مفتاح نقل ترتيب الخبير الحالي داخل القائمة المعروضة
    public static final String KEY_POSITION = "OE_EXPERT_POSITION";

    // 12. مفتاح نقل العدد الإجمالي للخبراء المعروضين
    public static final String KEY_TOTAL = "OE_EXPERT_TOTAL";

    // 13. التوقيع الشخصي الذي سيُضاف في نهاية رسالة طلب عرض السعر
    public static final String SIGNATURE = "EL AYACHI Omar";

    /** 14. منشئ خاص لمنع إنشاء كائنات من هذا الكلاس المساعد */
    private ExtraKeys() {
    }
}
