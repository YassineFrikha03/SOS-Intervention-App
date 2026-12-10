package com.example.sosintervention.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;

/** 1. كلاس مساعد للتحقق من تفعيل الحركات على مستوى إعدادات النظام بشكل متوافق مع الإصدار 24 فما فوق */
public final class AnimationHelper {

    /** 2. منشئ خاص لمنع إنشاء كائنات من هذا الكلاس المساعد */
    private AnimationHelper() {
    }

    /** 3. إرجاع قيمة منطقية تبين ما إذا كانت الحركات مفعلة في إعدادات إمكانية الوصول والمطورين */
    public static boolean animationsActivees(Context context) {
        // 4. في حال كان السياق فارغاً نفترض أن الحركات مفعلة افتراضياً
        if (context == null) {
            return true;
        }

        // 5. قراءة مقياس مدة الحركات من إعدادات النظام العامة لتفادي الاعتماد على دوال الإصدار 26 فما فوق
        ContentResolver resolver = context.getContentResolver();
        float echelleAnimation = Settings.Global.getFloat(
                resolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
        );

        // 6. إذا كانت القيمة تساوي الصفر أو أقل فهذا يعني أن المستخدم عطّل الحركات على الجهاز
        return echelleAnimation > 0.0f;
    }
}
