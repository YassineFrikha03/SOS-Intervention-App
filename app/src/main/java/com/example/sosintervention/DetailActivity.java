package com.example.sosintervention;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

// Activite 2 : La Fiche d'Intervention (taffichi el profil el kemel w t7el les Intents implicites securises)
public class DetailActivity extends AppCompatActivity {

    // Les donnees mta3 l'expert elli jeyin men MainActivity
    private String nom;
    private String specialite;
    private double tarifHoraire;
    private String telephone;
    private String email;
    private double latitude;
    private double longitude;
    private boolean estDisponible;
    private int iconeResId;
    private int positionDansListe;
    private int totalDansListe;

    // Overlay de chargement ki n7ellou action externe
    private FrameLayout overlayPageLoader;
    private TextView tvLoaderTitle;
    private TextView tvLoaderSubtitle;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);

        // Nadhmou les marges mta3 systemBars fou9 el header
        LinearLayout detailHeader = findViewById(R.id.detailHeader);
        final int paddingTopInitial = detailHeader.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            detailHeader.setPadding(
                    detailHeader.getPaddingLeft(),
                    paddingTopInitial + systemBars.top,
                    detailHeader.getPaddingRight(),
                    detailHeader.getPaddingBottom()
            );
            return insets;
        });

        overlayPageLoader = findViewById(R.id.overlayPageLoader);
        tvLoaderTitle = findViewById(R.id.tvLoaderTitle);
        tvLoaderSubtitle = findViewById(R.id.tvLoaderSubtitle);

        // 1. Nrecuperiw les donnees el kol b les cles prefixees YFOA_
        recupererDonneesIntent();

        // 2. Naffichiw el profil el kemel + el rang fi el lista
        afficherProfilComplet();

        // 3. Animation d'entree douce lel fiche
        animerEntree();

        // 4. Navigation retour fluide
        ImageButton btnRetour = findViewById(R.id.btnRetour);
        btnRetour.setOnClickListener(v -> fermerAvecTransition());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                fermerAvecTransition();
            }
        });

        // 5. Les 3 boutons d'actions rapides (Intents implicites securises b resolveActivity)
        MaterialButton btnAppeler = findViewById(R.id.btnAppeler);
        MaterialButton btnLocaliser = findViewById(R.id.btnLocaliser);
        MaterialButton btnDemanderDevis = findViewById(R.id.btnDemanderDevis);

        btnAppeler.setOnClickListener(v -> lancerAvecMiniLoader(
                "Appel téléphonique...",
                telephone,
                this::lancerAppelTelephonique
        ));

        btnLocaliser.setOnClickListener(v -> lancerAvecMiniLoader(
                "Localisation GPS...",
                nom,
                this::lancerLocalisationGps
        ));

        btnDemanderDevis.setOnClickListener(v -> lancerAvecMiniLoader(
                "Demande de devis...",
                specialite,
                this::lancerDemandeDevisEmail
        ));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (overlayPageLoader != null) {
            overlayPageLoader.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    // Animation d'entree sobre w fluide
    private void animerEntree() {
        View cardProfil = findViewById(R.id.cardProfilExpert);
        View blocActions = findViewById(R.id.blocActionsRapides);

        View[] blocs = new View[]{cardProfil, blocActions};
        for (int i = 0; i < blocs.length; i++) {
            View b = blocs[i];
            b.setAlpha(0f);
            b.setTranslationY(28f);
            b.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(65L * i)
                    .setDuration(300)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    // Mini loading (200ms) 9bal ma n7ellou l'application externe
    private void lancerAvecMiniLoader(String titre, String sousTitre, Runnable action) {
        tvLoaderTitle.setText(titre);
        tvLoaderSubtitle.setText(sousTitre);
        overlayPageLoader.setAlpha(0f);
        overlayPageLoader.setVisibility(View.VISIBLE);
        overlayPageLoader.animate().alpha(1f).setDuration(110).start();

        uiHandler.postDelayed(() -> {
            if (isFinishing()) {
                return;
            }
            overlayPageLoader.setVisibility(View.GONE);
            action.run();
        }, 200);
    }

    // Taskir el saf7a b transition fluide
    private void fermerAvecTransition() {
        finish();
        overrideActivityTransition(
                Activity.OVERRIDE_TRANSITION_CLOSE,
                R.anim.slide_in_left,
                R.anim.slide_out_right
        );
    }

    // Methode tjib kol les informations men getIntent() b les cles YFOA_
    private void recupererDonneesIntent() {
        Intent intent = getIntent();
        if (intent != null) {
            nom = intent.getStringExtra(IntentKeys.YFOA_EXPERT_NOM);
            specialite = intent.getStringExtra(IntentKeys.YFOA_EXPERT_SPECIALITE);
            tarifHoraire = intent.getDoubleExtra(IntentKeys.YFOA_EXPERT_TARIF, 0.0);
            telephone = intent.getStringExtra(IntentKeys.YFOA_EXPERT_TELEPHONE);
            email = intent.getStringExtra(IntentKeys.YFOA_EXPERT_EMAIL);
            latitude = intent.getDoubleExtra(IntentKeys.YFOA_EXPERT_LATITUDE, 36.8065);
            longitude = intent.getDoubleExtra(IntentKeys.YFOA_EXPERT_LONGITUDE, 10.1815);
            estDisponible = intent.getBooleanExtra(IntentKeys.YFOA_EXPERT_DISPONIBLE, false);
            iconeResId = intent.getIntExtra(IntentKeys.YFOA_EXPERT_ICONE, R.drawable.ic_plombier);
            positionDansListe = intent.getIntExtra(IntentKeys.YFOA_EXPERT_POSITION, 0);
            totalDansListe = intent.getIntExtra(IntentKeys.YFOA_EXPERT_TOTAL, 12);
        }

        if (nom == null) nom = "Expert SOS";
        if (specialite == null) specialite = "Intervention d'urgence";
        if (telephone == null) telephone = "";
        if (email == null) email = "";
    }

    // Affichage mta3 el profil el kemel + rang « Intervenant n°4 sur 12 »
    private void afficherProfilComplet() {
        TextView tvRangIntervenant = findViewById(R.id.tvRangIntervenant);
        ImageView ivDetailIcone = findViewById(R.id.ivDetailIcone);
        TextView tvDetailNom = findViewById(R.id.tvDetailNom);
        TextView tvDetailSpecialite = findViewById(R.id.tvDetailSpecialite);
        LinearLayout layoutDetailBadgeDispo = findViewById(R.id.layoutDetailBadgeDispo);
        View viewDetailPastille = findViewById(R.id.viewDetailPastille);
        TextView tvDetailDisponibilite = findViewById(R.id.tvDetailDisponibilite);
        TextView tvDetailTarif = findViewById(R.id.tvDetailTarif);
        TextView tvDetailTelephone = findViewById(R.id.tvDetailTelephone);
        TextView tvDetailEmail = findViewById(R.id.tvDetailEmail);
        TextView tvDetailCoordonnees = findViewById(R.id.tvDetailCoordonnees);

        // Rang fi el lista (position + 1 : ex « Intervenant n°4 sur 12 »)
        int rang = positionDansListe + 1;
        tvRangIntervenant.setText(String.format(Locale.FRANCE, "Intervenant n°%d sur %d", rang, totalDansListe));

        ivDetailIcone.setImageResource(iconeResId);
        tvDetailNom.setText(nom);
        tvDetailSpecialite.setText(specialite);
        tvDetailTarif.setText(ExpertAdapter.formaterTarif(tarifHoraire));
        tvDetailTelephone.setText(telephone);
        tvDetailEmail.setText(email);
        tvDetailCoordonnees.setText(String.format(Locale.US, "%.4f, %.4f", latitude, longitude));

        if (estDisponible) {
            layoutDetailBadgeDispo.setBackgroundResource(R.drawable.bg_badge_disponible);
            viewDetailPastille.setBackgroundResource(R.drawable.bg_pastille_verte);
            tvDetailDisponibilite.setText("Disponible");
            tvDetailDisponibilite.setTextColor(ContextCompat.getColor(this, R.color.status_green));
        } else {
            layoutDetailBadgeDispo.setBackgroundResource(R.drawable.bg_badge_indisponible);
            viewDetailPastille.setBackgroundResource(R.drawable.bg_pastille_rouge);
            tvDetailDisponibilite.setText("Indisponible");
            tvDetailDisponibilite.setTextColor(ContextCompat.getColor(this, R.color.status_red));
        }
    }

    // Action 1 : Intent implicite ACTION_DIAL (composeur telephonique pre-rempli)
    private void lancerAppelTelephonique() {
        Intent intentAppel = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + telephone));

        // Securisation obligatoire b resolveActivity 9bal startActivity()
        if (intentAppel.resolveActivity(getPackageManager()) != null) {
            startActivity(intentAppel);
        } else {
            Toast.makeText(
                    this,
                    "Impossible de lancer l'appel : aucune application de téléphonie n'est installée.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Action 2 : Intent implicite ACTION_VIEW geo: (cartographie GPS)
    private void lancerLocalisationGps() {
        String label = Uri.encode(nom + " - " + specialite);
        String uriGeo = String.format(Locale.US, "geo:%f,%f?q=%f,%f(%s)", latitude, longitude, latitude, longitude, label);
        Intent intentCarte = new Intent(Intent.ACTION_VIEW, Uri.parse(uriGeo));

        // Securisation obligatoire b resolveActivity 9bal startActivity()
        if (intentCarte.resolveActivity(getPackageManager()) != null) {
            startActivity(intentCarte);
        } else {
            Toast.makeText(
                    this,
                    "Impossible d'ouvrir la carte : aucune application de cartographie n'est installée.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Action 3 : Intent implicite ACTION_SENDTO m3a destinataire, objet, corps w signature obligatoire
    private void lancerDemandeDevisEmail() {
        String objet = "Demande de devis - " + specialite;
        String corpsMessage = "Bonjour " + nom + ",\n\n"
                + "Je souhaite obtenir un devis pour une intervention concernant votre spécialité (" + specialite + ").\n"
                + "Merci de bien vouloir me confirmer votre disponibilité et votre tarif.\n\n"
                + "Cordialement,\n"
                + IntentKeys.YFOA_SIGNATURE_ADMINS;

        String uriMailto = "mailto:" + Uri.encode(email)
                + "?subject=" + Uri.encode(objet)
                + "&body=" + Uri.encode(corpsMessage);

        Intent intentEmail = new Intent(Intent.ACTION_SENDTO, Uri.parse(uriMailto));
        intentEmail.putExtra(Intent.EXTRA_EMAIL, new String[]{email});
        intentEmail.putExtra(Intent.EXTRA_SUBJECT, objet);
        intentEmail.putExtra(Intent.EXTRA_TEXT, corpsMessage);

        // Securisation obligatoire b resolveActivity 9bal startActivity()
        if (intentEmail.resolveActivity(getPackageManager()) != null) {
            startActivity(intentEmail);
        } else {
            Toast.makeText(
                    this,
                    "Impossible d'envoyer le devis : aucune application de messagerie n'est installée.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
