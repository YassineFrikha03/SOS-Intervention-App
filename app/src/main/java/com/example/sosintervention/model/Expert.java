package com.example.sosintervention.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.Locale;

/** 1. كلاس يمثل خبير التدخل المنزلي العاجل وخصائصه الكاملة */
public class Expert implements Serializable {

    // 2. معرف النسخة الخاص بعملية التسلسل وحفظ الكائن
    private static final long serialVersionUID = 1L;

    // 3. العتبة المرجعية للتعريفة الساعية التي يُعتبر فوقها السعر مرتفعاً
    public static final double SEUIL_TARIF = 50.0;

    // 4. تعريف خصائص الخبير التسع الإلزامية
    private String nom;
    private String specialite;
    private double tarifHoraire;
    private String telephone;
    private String email;
    private double latitude;
    private double longitude;
    private boolean estDisponible;
    @DrawableRes
    private int iconeResId;

    /** 5. منشئ الكلاس لتهيئة جميع خصائص الخبير بالترتيب المطلوب */
    public Expert(
            String nom,
            String specialite,
            double tarifHoraire,
            String telephone,
            String email,
            double latitude,
            double longitude,
            boolean estDisponible,
            @DrawableRes int iconeResId
    ) {
        this.nom = nom;
        this.specialite = specialite;
        this.tarifHoraire = tarifHoraire;
        this.telephone = telephone;
        this.email = email;
        this.latitude = latitude;
        this.longitude = longitude;
        this.estDisponible = estDisponible;
        this.iconeResId = iconeResId;
    }

    /** 6. إرجاع الاسم الكامل للخبير */
    public String getNom() {
        return nom;
    }

    /** 7. تعديل الاسم الكامل للخبير */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /** 8. إرجاع تخصص الخبير */
    public String getSpecialite() {
        return specialite;
    }

    /** 9. تعديل تخصص الخبير */
    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    /** 10. إرجاع التعريفة الساعية للخبير بالدينار التونسي */
    public double getTarifHoraire() {
        return tarifHoraire;
    }

    /** 11. تعديل التعريفة الساعية للخبير */
    public void setTarifHoraire(double tarifHoraire) {
        this.tarifHoraire = tarifHoraire;
    }

    /** 12. إرجاع رقم هاتف الخبير */
    public String getTelephone() {
        return telephone;
    }

    /** 13. تعديل رقم هاتف الخبير */
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    /** 14. إرجاع البريد الإلكتروني للخبير */
    public String getEmail() {
        return email;
    }

    /** 15. تعديل البريد الإلكتروني للخبير */
    public void setEmail(String email) {
        this.email = email;
    }

    /** 16. إرجاع خط العرض الجغرافي لموقع الخبير */
    public double getLatitude() {
        return latitude;
    }

    /** 17. تعديل خط العرض الجغرافي لموقع الخبير */
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    /** 18. إرجاع خط الطول الجغرافي لموقع الخبير */
    public double getLongitude() {
        return longitude;
    }

    /** 19. تعديل خط الطول الجغرافي لموقع الخبير */
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    /** 20. التحقق من حالة توفر الخبير حالياً */
    public boolean isEstDisponible() {
        return estDisponible;
    }

    /** 21. تعديل حالة توفر الخبير */
    public void setEstDisponible(boolean estDisponible) {
        this.estDisponible = estDisponible;
    }

    /** 22. إرجاع معرف مورد الأيقونة المرتبطة بتخصص الخبير */
    @DrawableRes
    public int getIconeResId() {
        return iconeResId;
    }

    /** 23. تعديل معرف مورد الأيقونة المرتبطة بتخصص الخبير */
    public void setIconeResId(@DrawableRes int iconeResId) {
        this.iconeResId = iconeResId;
    }

    /** 24. تنسيق التعريفة الساعية كعدد صحيح أو برقم عشري واحد مع وحدة الدينار التونسي */
    public String getTarifFormate() {
        // 25. إذا كان السعر عدداً صحيحاً نعرضه دون فاصلة عشرية وإلا نعرض رقماً عشرياً واحداً بنقطة
        if (Math.abs(tarifHoraire - Math.rint(tarifHoraire)) < 1e-9) {
            return String.format(Locale.US, "%d DT/h", Math.round(tarifHoraire));
        }
        return String.format(Locale.US, "%.1f DT/h", tarifHoraire);
    }

    /** 26. التحقق مما إذا كان الخبير غير متاح وتعريفته الساعية تفوق العتبة بشكل صارم */
    public boolean estIndisponibleEtCher() {
        return !estDisponible && tarifHoraire > SEUIL_TARIF;
    }

    /** 27. إرجاع تمثيل نصي مقروء لبيانات الخبير لأغراض التصحيح والمتابعة */
    @NonNull
    @Override
    public String toString() {
        return "Expert{"
                + "nom='" + nom + '\''
                + ", specialite='" + specialite + '\''
                + ", tarifHoraire=" + getTarifFormate()
                + ", telephone='" + telephone + '\''
                + ", email='" + email + '\''
                + ", latitude=" + latitude
                + ", longitude=" + longitude
                + ", estDisponible=" + estDisponible
                + ", iconeResId=" + iconeResId
                + '}';
    }
}
