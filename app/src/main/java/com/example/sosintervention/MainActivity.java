package com.example.sosintervention;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

// Activite 1 : L'Annuaire principal mta3 les intervenants SOS Intervention
public class MainActivity extends AppCompatActivity {

    // Lista el kemla fi el memoire (fiha 14 experts mnaww3in >= 12 matloubin)
    private ArrayList<Expert> listeCompleteExperts;

    // Instance WA7IDA mta3 ExpertAdapter (ma n3awdouch nasn3ou new ExpertAdapter jemla)
    private ExpertAdapter expertAdapter;

    // Composants graphiques mta3 l'interface
    private ListView listViewExperts;
    private MaterialSwitch switchFiltreDisponibles;
    private EditText etRechercheExpert;
    private TextView btnEffacerRecherche;
    private ChipGroup chipGroupTri;
    private LinearProgressIndicator progressFiltreRapide;
    private TextView tvStatTotal;
    private TextView tvStatDisponibles;
    private TextView tvStatMoyenne;

    // Overlay de chargement ki nemchiw men MainActivity le DetailActivity
    private FrameLayout overlayPageLoader;
    private MaterialCardView cardPageLoader;
    private TextView tvLoaderTitle;
    private TextView tvLoaderSubtitle;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private boolean transitionEnCours = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Nadhmou les marges mta3 systemBars fou9 el header
        LinearLayout headerContainer = findViewById(R.id.headerContainer);
        final int paddingTopInitial = headerContainer.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            headerContainer.setPadding(
                    headerContainer.getPaddingLeft(),
                    paddingTopInitial + systemBars.top,
                    headerContainer.getPaddingRight(),
                    headerContainer.getPaddingBottom()
            );
            return insets;
        });

        // 1. Nrabtou les composants XML m3a el code Java
        listViewExperts = findViewById(R.id.listViewExperts);
        switchFiltreDisponibles = findViewById(R.id.switchFiltreDisponibles);
        etRechercheExpert = findViewById(R.id.etRechercheExpert);
        btnEffacerRecherche = findViewById(R.id.btnEffacerRecherche);
        chipGroupTri = findViewById(R.id.chipGroupTri);
        progressFiltreRapide = findViewById(R.id.progressFiltreRapide);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatDisponibles = findViewById(R.id.tvStatDisponibles);
        tvStatMoyenne = findViewById(R.id.tvStatMoyenne);
        LinearLayout layoutEmptyState = findViewById(R.id.layoutEmptyState);
        ExtendedFloatingActionButton fabAjouterExpert = findViewById(R.id.fabAjouterExpert);

        // Composants mta3 el loading overlay bin les pages
        overlayPageLoader = findViewById(R.id.overlayPageLoader);
        cardPageLoader = findViewById(R.id.cardPageLoader);
        tvLoaderTitle = findViewById(R.id.tvLoaderTitle);
        tvLoaderSubtitle = findViewById(R.id.tvLoaderSubtitle);

        listViewExperts.setEmptyView(layoutEmptyState);

        // 2. N3abbiw fi el memoire ArrayList<Expert> fiha 14 experts mnaww3in
        listeCompleteExperts = new ArrayList<>();
        chargerExpertsInitiaux();

        // 3. Nasn3ou instance WA7IDA men ExpertAdapter w n7ottouha lel ListView
        ArrayList<Expert> copieInitiale = new ArrayList<>(listeCompleteExperts);
        expertAdapter = new ExpertAdapter(this, copieInitiale);
        listViewExperts.setAdapter(expertAdapter);

        mettreAJourStatistiques(copieInitiale);

        // 4. Filtre dynamique : rafraichissement fou9 nafs l'instance expertAdapter blech reinstanciation
        switchFiltreDisponibles.setOnCheckedChangeListener((buttonView, isChecked) -> {
            animerBarreChargementFiltre();
            appliquerFiltresEtTri(true);
        });

        // 5. Recherche en direct b l'isem walla el specialite + bouton effacer ✕
        btnEffacerRecherche.setOnClickListener(v -> etRechercheExpert.setText(""));
        etRechercheExpert.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnEffacerRecherche.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
                appliquerFiltresEtTri(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // 6. Tri rapide b soum el se3a fou9 nafs l'adapter
        chipGroupTri.setOnCheckedStateChangeListener((group, checkedIds) -> {
            animerBarreChargementFiltre();
            appliquerFiltresEtTri(true);
        });

        // 7. Navigation : clic 3la ligne yaffichi el loader el moderne w y7el DetailActivity b Intent explicite
        listViewExperts.setOnItemClickListener((parent, view, position, id) -> {
            if (transitionEnCours) {
                return;
            }
            Expert expertSelectionne = expertAdapter.getItem(position);
            if (expertSelectionne != null) {
                ouvrirFicheAvecLoading(expertSelectionne, position, expertAdapter.getCount());
            }
        });

        // 8. Fonctionnalite Admin (Yassine Frikha & Omar Ayachi) bech yzidou expert jdid
        fabAjouterExpert.setOnClickListener(v -> afficherDialogueAjoutAdmin());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ki narj3ou men DetailActivity, nkhobbiw l'overlay de chargement bech el saf7a tabda ndhifa
        transitionEnCours = false;
        if (overlayPageLoader != null) {
            overlayPageLoader.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    // Animation khfifa mta3 barre de chargement ki nbadlou el filtre walla el tri
    private void animerBarreChargementFiltre() {
        progressFiltreRapide.setVisibility(View.VISIBLE);
        progressFiltreRapide.setAlpha(1f);
        uiHandler.postDelayed(() -> {
            progressFiltreRapide.animate()
                    .alpha(0f)
                    .setDuration(180)
                    .withEndAction(() -> progressFiltreRapide.setVisibility(View.INVISIBLE))
                    .start();
        }, 240);
    }

    // Methode t3abbi 14 experts mnaww3in fi Tounis (disponibles w indisponibles, soum <= 50 w > 50 DT)
    private void chargerExpertsInitiaux() {
        // 1. Disponible, tarif <= 50 DT -> style par defaut + pastille khadhra
        listeCompleteExperts.add(new Expert(
                "Youssef Kammoun",
                "Plombier d'urgence",
                45.0,
                "+21652340112",
                "youssef.kammoun@sos-intervention.tn",
                36.8065, 10.1815,
                true,
                R.drawable.ic_plombier
        ));

        // 2. Indisponible ET tarif > 50 DT (65 DT) -> fond gris clair + tarif rouge barre !
        listeCompleteExperts.add(new Expert(
                "Mahdi Frikha",
                "Serrurier & Blindage",
                65.0,
                "+21698412330",
                "mahdi.frikha@sos-intervention.tn",
                36.8190, 10.1658,
                false,
                R.drawable.ic_serrurier
        ));

        // 3. Disponible, tarif <= 50 DT
        listeCompleteExperts.add(new Expert(
                "Aziz Ayachi",
                "Réparateur de machine à café",
                40.0,
                "+21622789450",
                "aziz.ayachi@sos-intervention.tn",
                36.8782, 10.3247,
                true,
                R.drawable.ic_cafe
        ));

        // 4. Disponible ET tarif > 50 DT (55 DT) -> style par defaut (khater disponible !)
        listeCompleteExperts.add(new Expert(
                "Med Amine Frikha",
                "Réparateur Télécom & Fibre",
                55.0,
                "+21655601920",
                "medamine.frikha@sos-intervention.tn",
                36.8442, 10.1967,
                true,
                R.drawable.ic_telecom
        ));

        // 5. Indisponible ET tarif > 50 DT (75 DT) -> fond gris clair + tarif rouge barre !
        listeCompleteExperts.add(new Expert(
                "Zakaria Ben Hassana",
                "Électricien Haute Tension",
                75.0,
                "+21697334810",
                "zakaria.benhassana@sos-intervention.tn",
                36.8515, 10.1840,
                false,
                R.drawable.ic_electricien
        ));

        // 6. Indisponible MAIS tarif == 50 DT (mouch > 50 strictement) -> style par defaut !
        listeCompleteExperts.add(new Expert(
                "Houssem Moala",
                "Climatisation & Froid",
                50.0,
                "+21624910345",
                "houssem.moala@sos-intervention.tn",
                36.8665, 10.1647,
                false,
                R.drawable.ic_climatisation
        ));

        // 7. Disponible, tarif > 50 DT (60 DT)
        listeCompleteExperts.add(new Expert(
                "Salma Khelifi",
                "Alarme & Domotique",
                60.0,
                "+21650887612",
                "salma.khelifi@sos-intervention.tn",
                36.8326, 10.2338,
                true,
                R.drawable.ic_domotique
        ));

        // 8. Indisponible ET tarif > 50 DT (80 DT) -> fond gris clair + tarif rouge barre !
        listeCompleteExperts.add(new Expert(
                "Walid Chaabane",
                "Chaudière & Urgence Gaz",
                80.0,
                "+21699120543",
                "walid.chaabane@sos-intervention.tn",
                36.7948, 10.1732,
                false,
                R.drawable.ic_chauffage
        ));

        // 9. Disponible, tarif <= 50 DT
        listeCompleteExperts.add(new Expert(
                "Rim Mejri",
                "Réparateur Électroménager",
                35.0,
                "+21627456980",
                "rim.mejri@sos-intervention.tn",
                36.8624, 10.1956,
                true,
                R.drawable.ic_electromenager
        ));

        // 10. Indisponible MAIS tarif < 50 DT (42 DT) -> style par defaut + pastille 7amra
        listeCompleteExperts.add(new Expert(
                "Bilel Oueslati",
                "Vitrier d'urgence",
                42.0,
                "+21654223790",
                "bilel.oueslati@sos-intervention.tn",
                36.7531, 10.2189,
                false,
                R.drawable.ic_vitrier
        ));

        // 11. Disponible, tarif <= 50 DT
        listeCompleteExperts.add(new Expert(
                "Youssef Hammami",
                "Plombier Chauffagiste",
                48.0,
                "+21621654320",
                "youssef.hammami@sos-intervention.tn",
                36.8254, 10.1415,
                true,
                R.drawable.ic_plombier
        ));

        // 12. Indisponible ET tarif > 50 DT (90 DT) -> fond gris clair + tarif rouge barre !
        listeCompleteExperts.add(new Expert(
                "Anis Ferjani",
                "Serrurier Coffre-Fort",
                90.0,
                "+21695778120",
                "anis.ferjani@sos-intervention.tn",
                36.8891, 10.3120,
                false,
                R.drawable.ic_serrurier
        ));

        // 13. Disponible, tarif > 50 DT (52 DT)
        listeCompleteExperts.add(new Expert(
                "Ines Mabrouk",
                "Réparateur Machine à Café Pro",
                52.0,
                "+21658903214",
                "ines.mabrouk@sos-intervention.tn",
                36.8453, 10.1683,
                true,
                R.drawable.ic_cafe
        ));

        // 14. Disponible, tarif <= 50 DT
        listeCompleteExperts.add(new Expert(
                "Tarek Zouari",
                "Électricien Dépannage 24/7",
                38.0,
                "+21626309871",
                "tarek.zouari@sos-intervention.tn",
                36.8081, 10.0972,
                true,
                R.drawable.ic_electricien
        ));
    }

    // Methode tfiltri w trattab el lista w t7ayyen nafs l'instance mta3 ExpertAdapter (blech reinstanciation)
    private void appliquerFiltresEtTri(boolean relancerAnimationCascade) {
        boolean uniquementDisponibles = switchFiltreDisponibles.isChecked();
        String texteRecherche = etRechercheExpert.getText() != null
                ? etRechercheExpert.getText().toString().trim().toLowerCase(Locale.ROOT)
                : "";

        ArrayList<Expert> listeFiltree = new ArrayList<>();

        for (Expert expert : listeCompleteExperts) {
            if (uniquementDisponibles && !expert.isEstDisponible()) {
                continue;
            }

            if (!texteRecherche.isEmpty()) {
                boolean matchNom = expert.getNom().toLowerCase(Locale.ROOT).contains(texteRecherche);
                boolean matchSpec = expert.getSpecialite().toLowerCase(Locale.ROOT).contains(texteRecherche);
                if (!matchNom && !matchSpec) {
                    continue;
                }
            }

            listeFiltree.add(expert);
        }

        int checkedChipId = chipGroupTri.getCheckedChipId();
        if (checkedChipId == R.id.chipTriTarifCroissant) {
            Collections.sort(listeFiltree, Comparator.comparingDouble(Expert::getTarifHoraire));
        } else if (checkedChipId == R.id.chipTriTarifDecroissant) {
            Collections.sort(listeFiltree, (e1, e2) -> Double.compare(e2.getTarifHoraire(), e1.getTarifHoraire()));
        }

        // Mise a jour fou9 l'adaptateur el mawjoud blech new ExpertAdapter !
        expertAdapter.mettreAJourListe(listeFiltree);

        if (relancerAnimationCascade) {
            listViewExperts.scheduleLayoutAnimation();
        }

        mettreAJourStatistiques(listeFiltree);
    }

    // Methode t7ayyen les compteurs KPI fi el header
    private void mettreAJourStatistiques(ArrayList<Expert> listeCourante) {
        int total = listeCourante.size();
        int nbDisponibles = 0;
        double sommeTarifs = 0.0;

        for (Expert e : listeCourante) {
            if (e.isEstDisponible()) {
                nbDisponibles++;
            }
            sommeTarifs += e.getTarifHoraire();
        }

        tvStatTotal.setText(String.valueOf(total));
        tvStatDisponibles.setText(String.valueOf(nbDisponibles));

        if (total > 0) {
            double moyenne = sommeTarifs / total;
            tvStatMoyenne.setText(String.format(Locale.FRANCE, "%.0f DT/h", moyenne));
        } else {
            tvStatMoyenne.setText("0 DT/h");
        }
    }

    // Affiche l'overlay de loading anime m3a el logo 9bal ma y7el DetailActivity b transition slide fluide
    private void ouvrirFicheAvecLoading(Expert expert, int positionDansListe, int totalDansListe) {
        transitionEnCours = true;
        tvLoaderTitle.setText("Fiche de " + expert.getNom());
        tvLoaderSubtitle.setText(expert.getSpecialite() + " • Chargement...");

        overlayPageLoader.setAlpha(0f);
        overlayPageLoader.setVisibility(View.VISIBLE);
        overlayPageLoader.animate()
                .alpha(1f)
                .setDuration(150)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        cardPageLoader.setScaleX(0.86f);
        cardPageLoader.setScaleY(0.86f);
        cardPageLoader.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();

        // Ba3d 340ms mta3 loading fluide, n7ellou DetailActivity b Intent explicite
        uiHandler.postDelayed(() -> {
            if (isFinishing()) {
                return;
            }
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);

            // Kol les cles mta3 putExtra yabdew b YFOA_ (Yassine Frikha & Omar Ayachi)
            intent.putExtra(IntentKeys.YFOA_EXPERT_NOM, expert.getNom());
            intent.putExtra(IntentKeys.YFOA_EXPERT_SPECIALITE, expert.getSpecialite());
            intent.putExtra(IntentKeys.YFOA_EXPERT_TARIF, expert.getTarifHoraire());
            intent.putExtra(IntentKeys.YFOA_EXPERT_TELEPHONE, expert.getTelephone());
            intent.putExtra(IntentKeys.YFOA_EXPERT_EMAIL, expert.getEmail());
            intent.putExtra(IntentKeys.YFOA_EXPERT_LATITUDE, expert.getLatitude());
            intent.putExtra(IntentKeys.YFOA_EXPERT_LONGITUDE, expert.getLongitude());
            intent.putExtra(IntentKeys.YFOA_EXPERT_DISPONIBLE, expert.isEstDisponible());
            intent.putExtra(IntentKeys.YFOA_EXPERT_ICONE, expert.getIconeResId());
            intent.putExtra(IntentKeys.YFOA_EXPERT_POSITION, positionDansListe);
            intent.putExtra(IntentKeys.YFOA_EXPERT_TOTAL, totalDansListe);

            startActivity(intent);
            overrideActivityTransition(
                    Activity.OVERRIDE_TRANSITION_OPEN,
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
            );
        }, 340);
    }

    // Dialogue moderne khass bel Admins (Yassine Frikha & Omar Ayachi) bech yzidou expert jdid
    private void afficherDialogueAjoutAdmin() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_expert, null);

        TextInputEditText etNom = dialogView.findViewById(R.id.etAdminNom);
        Spinner spinnerSpecialite = dialogView.findViewById(R.id.spinnerAdminSpecialite);
        TextInputEditText etTarif = dialogView.findViewById(R.id.etAdminTarif);
        TextInputEditText etTel = dialogView.findViewById(R.id.etAdminTelephone);
        TextInputEditText etEmail = dialogView.findViewById(R.id.etAdminEmail);
        MaterialSwitch switchDispo = dialogView.findViewById(R.id.switchAdminDisponible);

        String[] specialites = new String[]{
                "Plombier d'urgence",
                "Serrurier & Blindage",
                "Réparateur de machine à café",
                "Réparateur Télécom & Fibre",
                "Électricien Dépannage 24/7",
                "Climatisation & Froid",
                "Chaudière & Urgence Gaz",
                "Réparateur Électroménager",
                "Vitrier d'urgence",
                "Alarme & Domotique"
        };

        int[] iconesAssociees = new int[]{
                R.drawable.ic_plombier,
                R.drawable.ic_serrurier,
                R.drawable.ic_cafe,
                R.drawable.ic_telecom,
                R.drawable.ic_electricien,
                R.drawable.ic_climatisation,
                R.drawable.ic_chauffage,
                R.drawable.ic_electromenager,
                R.drawable.ic_vitrier,
                R.drawable.ic_domotique
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                specialites
        );
        spinnerSpecialite.setAdapter(spinnerAdapter);

        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Ajouter", (dialog, which) -> {
                    String nom = etNom.getText() != null ? etNom.getText().toString().trim() : "";
                    String tarifStr = etTarif.getText() != null ? etTarif.getText().toString().trim() : "";
                    String tel = etTel.getText() != null ? etTel.getText().toString().trim() : "";
                    String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(nom) || TextUtils.isEmpty(tarifStr)
                            || TextUtils.isEmpty(tel) || TextUtils.isEmpty(email)) {
                        Toast.makeText(
                                MainActivity.this,
                                "Veuillez remplir tous les champs de l'intervenant.",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    double tarif;
                    try {
                        tarif = Double.parseDouble(tarifStr.replace(',', '.'));
                    } catch (NumberFormatException e) {
                        Toast.makeText(
                                MainActivity.this,
                                "Le tarif horaire saisi est invalide.",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    int indexSpec = spinnerSpecialite.getSelectedItemPosition();
                    String specialiteChoisie = specialites[indexSpec];
                    int iconeChoisie = iconesAssociees[indexSpec];
                    boolean disponible = switchDispo.isChecked();

                    Expert nouvelExpert = new Expert(
                            nom,
                            specialiteChoisie,
                            tarif,
                            tel,
                            email,
                            36.8189,
                            10.1658,
                            disponible,
                            iconeChoisie
                    );
                    listeCompleteExperts.add(0, nouvelExpert);

                    // N7aynou nafs l'instance mta3 ExpertAdapter m3a animation
                    animerBarreChargementFiltre();
                    appliquerFiltresEtTri(true);

                    Toast.makeText(
                            MainActivity.this,
                            "Intervenant " + nom + " ajouté par l'admin !",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
    }
}
