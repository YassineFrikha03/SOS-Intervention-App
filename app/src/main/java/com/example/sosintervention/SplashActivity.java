package com.example.sosintervention;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Locale;

// Ecran d'ouverture (Splash Screen) m3a animation mta3 el logo w barre de chargement 9bal MainActivity
public class SplashActivity extends AppCompatActivity {

    // Les animateurs bech ennajmou nwa9fouhom ndhaf fi onDestroy ken l'utilisateur khraj
    private ValueAnimator haloAnimator;
    private ValueAnimator progressAnimator;
    private boolean navigationLancee = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        // Nadhmou les marges mta3 l'ecran kemel (systemBars)
        View root = findViewById(R.id.splashRoot);
        final int padLeft = root.getPaddingLeft();
        final int padTop = root.getPaddingTop();
        final int padRight = root.getPaddingRight();
        final int padBottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(padLeft + bars.left, padTop + bars.top, padRight + bars.right, padBottom + bars.bottom);
            return insets;
        });

        // Nrabtou les vues mta3 el logo wel loading
        View viewHalo = findViewById(R.id.viewSplashHalo);
        ImageView ivLogo = findViewById(R.id.ivSplashLogo);
        TextView tvTitle = findViewById(R.id.tvSplashTitle);
        TextView tvSubtitle = findViewById(R.id.tvSplashSubtitle);
        TextView tvBadge = findViewById(R.id.tvSplashBadge);
        TextView tvStatus = findViewById(R.id.tvSplashLoadingStatus);
        TextView tvPercent = findViewById(R.id.tvSplashPercent);
        LinearProgressIndicator progressBar = findViewById(R.id.progressSplashBar);

        // 1. Animation d'entree mta3 el logo (zoom + rebond khfif b OvershootInterpolator)
        ivLogo.setScaleX(0.55f);
        ivLogo.setScaleY(0.55f);
        ivLogo.setAlpha(0f);
        ivLogo.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(650)
                .setInterpolator(new OvershootInterpolator(1.35f))
                .start();

        // Animation fade + tl3a khfifa lel titre wel badge
         animerTexteEntree(tvBadge, 150);
         animerTexteEntree(tvTitle, 240);
         animerTexteEntree(tvSubtitle, 330);

        // 2. Animation pulsation mta3 el halo lumineux wra el logo
        haloAnimator = ValueAnimator.ofFloat(0.88f, 1.16f);
        haloAnimator.setDuration(900);
        haloAnimator.setRepeatMode(ValueAnimator.REVERSE);
        haloAnimator.setRepeatCount(ValueAnimator.INFINITE);
        haloAnimator.addUpdateListener(anim -> {
            float val = (float) anim.getAnimatedValue();
            viewHalo.setScaleX(val);
            viewHalo.setScaleY(val);
            viewHalo.setAlpha(1.45f - (val * 0.65f));
        });
        haloAnimator.start();

        // 3. Animation mta3 barre de progression men 0% lel 100% m3a messages dynamiques
        progressAnimator = ValueAnimator.ofInt(0, 100);
        progressAnimator.setDuration(1650);
        progressAnimator.setInterpolator(new DecelerateInterpolator());
        progressAnimator.addUpdateListener(anim -> {
            int valeur = (int) anim.getAnimatedValue();
            progressBar.setProgressCompat(valeur, false);
            tvPercent.setText(String.format(Locale.FRANCE, "%d%%", valeur));

            // Nbadlou el message 7asb mar7let el chargement
            if (valeur < 40) {
                tvStatus.setText("Chargement de l'annuaire des experts...");
            } else if (valeur < 80) {
                tvStatus.setText("Vérification des disponibilités & tarifs DT...");
            } else {
                tvStatus.setText("Annuaire prêt • Ouverture...");
            }
        });

        progressAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                ouvrirAnnuairePrincipal();
            }
        });
        progressAnimator.start();
    }

    // Methode sghira t7arrek el ktiba b souhoula mel louta lel fou9
    private void animerTexteEntree(View vue, long delaiMs) {
        vue.setAlpha(0f);
        vue.setTranslationY(24f);
        vue.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delaiMs)
                .setDuration(420)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    // Ki youfa el loading, n7ellou MainActivity b transition fluide w nsakkrou SplashActivity
    private void ouvrirAnnuairePrincipal() {
        if (navigationLancee || isFinishing()) {
            return;
        }
        navigationLancee = true;

        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        // Transition moderne (API 34+) entre SplashActivity w MainActivity
        overrideActivityTransition(
                Activity.OVERRIDE_TRANSITION_OPEN,
                R.anim.fade_scale_in,
                R.anim.fade_out_short
        );
        finish();
    }

    @Override
    protected void onDestroy() {
        // Nwa9fou les animateurs bech ma ysirch fuite memoire
        if (haloAnimator != null) {
            haloAnimator.cancel();
        }
        if (progressAnimator != null) {
            progressAnimator.cancel();
        }
        super.onDestroy();
    }
}
