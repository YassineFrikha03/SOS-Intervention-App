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

    // Les attributs mta3 l'expert elli wseltelna men MainActivity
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

    // 3adad el swaya3 fi simulateur el cout
    private int heuresEstimees = 1;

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

        // Nadhmou el padding mta3 systemBars fou9 el header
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

        // 1. Nrecuperiw les donnees el kol men l'Intent explicite b les cles prefixees YFOA_
        recupererDonneesIntent();

        // 2. Naffichiw el profil el kemel mta3 l'expert + el rang mte3ou
        afficherProfilComplet();

        // 3. N7adhrou el simulateur mta3 soum l'intervention
        configurerSimulateurCout();

        // 4. Animation cascade ndhifa lel cartes mta3 el profil ki tet7al el saf7a
        animerEntreeCartes();

        // 5. Transition retour fluide ki nenzlou bouton retour walla geste systeme
        ImageButton btnRetour = findViewById(R.id.btnRetour);
        btnRetour.setOnClickListener(v -> fermerAvecTransition());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                fermerAvecTransition();
            }
        });

        // 6. Actions rapides (Intents implicites securises b resolveActivity)
        MaterialButton btnAppeler = findViewById(R.id.btnAppeler);
        MaterialButton btnLocaliser = findViewById(R.id.btnLocaliser);
        MaterialButton btnDemanderDevis = findViewById(R.id.btnDemanderDevis);
        MaterialButton btnSmsDevis = findViewById(R.id.btnSmsDevis);

        btnAppeler.setOnClickListener(v -> lancerAvecMiniLoader(
                "Composeur téléphonique...",
                "Préparation du numéro " + telephone,
                this::lancerAppelTelephonique
        ));

        btnLocaliser.setOnClickListener(v -> lancerAvecMiniLoader(
                "Ouverture de la carte GPS...",
                "Localisation de " + nom,
                this::lancerLocalisationGps
        ));

        btnDemanderDevis.setOnClickListener(v -> lancerAvecMiniLoader(
                "Préparation du devis...",
                "Signature : Yassine Frikha et Omar Ayachi",
                this::lancerDemandeDevisEmail
        ));

        btnSmsDevis.setOnClickListener(v -> lancerAvecMiniLoader(
                "Préparation du SMS...",
                "Signature : Yassine Frikha et Omar Ayachi",
                this::lancerDemandeDevisSms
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

    // Animation cascade d'entree mta3 les cartes fi DetailActivity
    private void animerEntreeCartes() {
        View cardProfil = findViewById(R.id.cardProfilExpert);
        View cardSimu = findViewById(R.id.cardSimulateurCout);
        View blocActions = findViewById(R.id.blocActionsRapides);

        View[] blocs = new View[]{cardProfil, cardSimu, blocActions};
        for (int i = 0; i < blocs.length; i++) {
            View b = blocs[i];
            b.setAlpha(0f);
            b.setTranslationY(36f);
            b.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(70L * i)
                    .setDuration(340)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    // Mini loading visuel (220ms) 9bal ma n7ellou l'application externe
    private void lancerAvecMiniLoader(String titre, String sousTitre, Runnable action) {
        tvLoaderTitle.setText(titre);
        tvLoaderSubtitle.setText(sousTitre);
        overlayPageLoader.setAlpha(0f);
        overlayPageLoader.setVisibility(View.VISIBLE);
        overlayPageLoader.animate().alpha(1f).setDuration(120).start();

        uiHandler.postDelayed(() -> {
            if (isFinishing()) {
                return;
            }
            overlayPageLoader.setVisibility(View.GONE);
            action.run();
        }, 220);
    }

    // Taskir el saf7a b animation slide vers la droite
    private void fermerAvecTransition() {
        finish();
        overrideActivityTransition(
                Activity.OVERRIDE_TRANSITION_CLOSE,
                R.anim.slide_in_left,
                R.anim.slide_out_right
        );
    }

    // Methode tjib kol les informations men getIntent() b les constantes YFOA_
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

    // Methode t3abbi les TextViews wel ImageView bel profil el kemel mta3 l'intervenant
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

        // Rang fi el lista (position tebda men 0 donc nzidou +1 : ex « Intervenant n°4 sur 12 »)
        int rang = positionDansListe + 1;
        String texteRang = String.format(Locale.FRANCE, "Intervenant n°%d sur %d", rang, totalDansListe);
        tvRangIntervenant.setText(texteRang);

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
            tvDetailDisponibilite.setText("Disponible immédiatement");
            tvDetailDisponibilite.setTextColor(ContextCompat.getColor(this, R.color.status_green));
        } else {
            layoutDetailBadgeDispo.setBackgroundResource(R.drawable.bg_badge_indisponible);
            viewDetailPastille.setBackgroundResource(R.drawable.bg_pastille_rouge);
            tvDetailDisponibilite.setText("Actuellement indisponible");
            tvDetailDisponibilite.setTextColor(ContextCompat.getColor(this, R.color.status_red));
        }
    }

    // Simulateur interactif bech l'utilisateur ya3ref taklfet l'intervention ta9ribiyan bel DT
    private void configurerSimulateurCout() {
        MaterialButton btnMoins = findViewById(R.id.btnMoinsHeures);
        MaterialButton btnPlus = findViewById(R.id.btnPlusHeures);
        TextView tvDuree = findViewById(R.id.tvDureeEstimee);
        TextView tvCoutTotal = findViewById(R.id.tvCoutTotalEstime);

        Runnable rafraichirCout = () -> {
            tvDuree.setText(String.format(Locale.FRANCE, "%d h", heuresEstimees));
            double total = tarifHoraire * heuresEstimees;
            if (total == (long) total) {
                tvCoutTotal.setText(String.format(Locale.FRANCE, "%d DT", (long) total));
            } else {
                tvCoutTotal.setText(String.format(Locale.FRANCE, "%.1f DT", total));
            }
        };

        rafraichirCout.run();

        btnMoins.setOnClickListener(v -> {
            if (heuresEstimees > 1) {
                heuresEstimees--;
                rafraichirCout.run();
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (heuresEstimees < 12) {
                heuresEstimees++;
                rafraichirCout.run();
            }
        });
    }

    // Action 1 : Intent implicite ACTION_DIAL bech n7ellou el composeur telephonique pre-rempli
    private void lancerAppelTelephonique() {
        Uri uriTel = Uri.parse("tel:" + telephone);
        Intent intentAppel = new Intent(Intent.ACTION_DIAL, uriTel);

        // Securisation obligatoire b resolveActivity 9bal startActivity()
        if (intentAppel.resolveActivity(getPackageManager()) != null) {
            startActivity(intentAppel);
        } else {
            Toast.makeText(
                    this,
                    "Impossible de lancer l'appel : aucune application de téléphonie n'est installée sur cet appareil.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Action 2 : Intent implicite ACTION_VIEW m3a URI geo: bech n7ellou l'application de cartographie
    private void lancerLocalisationGps() {
        String labelMarqueur = Uri.encode(nom + " - " + specialite);
        String uriGeoString = String.format(
                Locale.US,
                "geo:%f,%f?q=%f,%f(%s)",
                latitude, longitude, latitude, longitude, labelMarqueur
        );
        Intent intentCarte = new Intent(Intent.ACTION_VIEW, Uri.parse(uriGeoString));

        // Securisation obligatoire b resolveActivity 9bal startActivity()
        if (intentCarte.resolveActivity(getPackageManager()) != null) {
            startActivity(intentCarte);
        } else {
            Toast.makeText(
                    this,
                    "Impossible d'ouvrir la carte : aucune application de cartographie compatible n'est installée.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Action 3 : Intent implicite ACTION_SENDTO (Email) m3a destinataire, objet, corps w signature obligatoire
    private void lancerDemandeDevisEmail() {
        String objet = "Demande de devis urgent - " + specialite;
        String corpsMessage = construirCorpsMessageDevis();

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
                    "Impossible d'envoyer l'email : aucune application de messagerie email n'est installée.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Action Bonus : Intent implicite ACTION_SENDTO (SMS) m3a nafs el signature mta3 les admins
    private void lancerDemandeDevisSms() {
        String corpsMessage = construirCorpsMessageDevis();
        Uri uriSms = Uri.parse("smsto:" + telephone);

        Intent intentSms = new Intent(Intent.ACTION_SENDTO, uriSms);
        intentSms.putExtra("subject", "Demande de devis - " + specialite);
        intentSms.putExtra("sms_body", corpsMessage);
        intentSms.putExtra(Intent.EXTRA_TEXT, corpsMessage);

        // Securisation obligatoire b resolveActivity 9bal startActivity()
        if (intentSms.resolveActivity(getPackageManager()) != null) {
            startActivity(intentSms);
        } else {
            Toast.makeText(
                    this,
                    "Impossible d'envoyer le SMS : aucune application de messagerie SMS n'est disponible.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // El message yadhkor l'isem wel specialite w youfa IMPERATIVEMENT b isem w la9ab les admins el kemlin
    private String construirCorpsMessageDevis() {
        return "Bonjour " + nom + ",\n\n"
                + "Je vous contacte via SOS Intervention pour demander un devis concernant une intervention en "
                + specialite + " (durée estimée : " + heuresEstimees + "h).\n"
                + "Merci de bien vouloir me confirmer votre disponibilité ainsi que votre tarif.\n\n"
                + "Cordialement,\n"
                + IntentKeys.YFOA_SIGNATURE_ADMINS;
    }
}
