package com.example.sosintervention.utils;

import android.content.Context;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.sosintervention.R;

/** 1. كلاس مساعد يربط كل تخصص بلون مميز وفق معرف الأيقونة مع التكيف التلقائي للوضعين النهاري والليلي */
public final class PaletteSpecialite {

    /** 2. منشئ خاص لمنع إنشاء كائنات من هذا الكلاس المساعد */
    private PaletteSpecialite() {
    }

    /** 3. إرجاع قيمة اللون المناسبة للتخصص انطلاقاً من معرف الأيقونة دون أي تعديل على نموذج الخبير */
    @ColorInt
    public static int couleurPour(@NonNull Context context, @DrawableRes int iconeResId) {
        @ColorRes int couleurRes;
        if (iconeResId == R.drawable.ic_plombier) {
            couleurRes = R.color.specialite_plombier;
        } else if (iconeResId == R.drawable.ic_serrurier) {
            couleurRes = R.color.specialite_serrurier;
        } else if (iconeResId == R.drawable.ic_electricien) {
            couleurRes = R.color.specialite_electricien;
        } else if (iconeResId == R.drawable.ic_cafe) {
            couleurRes = R.color.specialite_cafe;
        } else if (iconeResId == R.drawable.ic_telecom) {
            couleurRes = R.color.specialite_telecom;
        } else if (iconeResId == R.drawable.ic_vitrier) {
            couleurRes = R.color.specialite_vitrier;
        } else if (iconeResId == R.drawable.ic_chauffagiste) {
            couleurRes = R.color.specialite_chauffagiste;
        } else if (iconeResId == R.drawable.ic_climatisation) {
            couleurRes = R.color.specialite_climatisation;
        } else if (iconeResId == R.drawable.ic_electromenager) {
            couleurRes = R.color.specialite_electromenager;
        } else if (iconeResId == R.drawable.ic_menuisier) {
            couleurRes = R.color.specialite_menuisier;
        } else {
            // 4. الرجوع إلى اللون الافتراضي للتخصصات غير المعروفة
            couleurRes = R.color.specialite_defaut;
        }
        return ContextCompat.getColor(context, couleurRes);
    }
}
