package tn.fsegt.sosintervention;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    public static final String XX_EXPERT_NOM = "XX_EXPERT_NOM";
    public static final String XX_EXPERT_SPECIALITE = "XX_EXPERT_SPECIALITE";
    public static final String XX_EXPERT_TARIF = "XX_EXPERT_TARIF";
    public static final String XX_EXPERT_TELEPHONE = "XX_EXPERT_TELEPHONE";
    public static final String XX_EXPERT_EMAIL = "XX_EXPERT_EMAIL";
    public static final String XX_EXPERT_LATITUDE = "XX_EXPERT_LATITUDE";
    public static final String XX_EXPERT_LONGITUDE = "XX_EXPERT_LONGITUDE";
    public static final String XX_EXPERT_DISPONIBLE = "XX_EXPERT_DISPONIBLE";
    public static final String XX_EXPERT_ICONE = "XX_EXPERT_ICONE";
    public static final String XX_EXPERT_RANG = "XX_EXPERT_RANG";
    public static final String XX_EXPERT_TOTAL_LISTE = "XX_EXPERT_TOTAL_LISTE";

    private final List<Expert> allExperts = new ArrayList<>();
    private final List<Expert> displayedExperts = new ArrayList<>();
    private ExpertAdapter adapter;
    private CheckBox cbDisponiblesUniquement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cbDisponiblesUniquement = findViewById(R.id.cbDisponiblesUniquement);
        ListView lvExperts = findViewById(R.id.lvExperts);

        chargerExpertsInitialement();
        displayedExperts.addAll(allExperts);

        adapter = new ExpertAdapter(this, displayedExperts);
        lvExperts.setAdapter(adapter);

        cbDisponiblesUniquement.setOnCheckedChangeListener((buttonView, isChecked) -> appliquerFiltre(isChecked));

        lvExperts.setOnItemClickListener((parent, view, position, id) -> {
            Expert selected = displayedExperts.get(position);
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra(XX_EXPERT_NOM, selected.getNom());
            intent.putExtra(XX_EXPERT_SPECIALITE, selected.getSpecialite());
            intent.putExtra(XX_EXPERT_TARIF, selected.getTarifHoraire());
            intent.putExtra(XX_EXPERT_TELEPHONE, selected.getTelephone());
            intent.putExtra(XX_EXPERT_EMAIL, selected.getEmail());
            intent.putExtra(XX_EXPERT_LATITUDE, selected.getLatitude());
            intent.putExtra(XX_EXPERT_LONGITUDE, selected.getLongitude());
            intent.putExtra(XX_EXPERT_DISPONIBLE, selected.isEstDisponible());
            intent.putExtra(XX_EXPERT_ICONE, selected.getIconeResId());
            intent.putExtra(XX_EXPERT_RANG, position + 1);
            intent.putExtra(XX_EXPERT_TOTAL_LISTE, displayedExperts.size());
            startActivity(intent);
        });
    }

    private void appliquerFiltre(boolean uniquementDisponibles) {
        displayedExperts.clear();
        for (Expert expert : allExperts) {
            if (!uniquementDisponibles || expert.isEstDisponible()) {
                displayedExperts.add(expert);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void chargerExpertsInitialement() {
        allExperts.clear();
        allExperts.add(new Expert("Karim Ben Ali", "Plombier", 40.0, "+21620100101", "karim.plombier@sos.tn", 36.8065, 10.1815, true, android.R.drawable.ic_menu_manage));
        allExperts.add(new Expert("Sonia Trabelsi", "Serrurier", 65.0, "+21621100102", "sonia.serrurier@sos.tn", 36.8665, 10.1647, false, android.R.drawable.ic_lock_lock));
        allExperts.add(new Expert("Mehdi Gharbi", "Réparateur de machine à café", 35.0, "+21622100103", "mehdi.cafe@sos.tn", 36.8189, 10.1658, true, android.R.drawable.ic_menu_compass));
        allExperts.add(new Expert("Nadia Mansouri", "Réparateur Telecom", 55.0, "+21623100104", "nadia.telecom@sos.tn", 36.7992, 10.1706, false, android.R.drawable.ic_menu_call));
        allExperts.add(new Expert("Youssef Mejri", "Électricien", 48.0, "+21624100105", "youssef.elec@sos.tn", 36.8350, 10.2400, true, android.R.drawable.ic_menu_preferences));
        allExperts.add(new Expert("Ines Khelifi", "Technicien Climatisation", 75.0, "+21625100106", "ines.clim@sos.tn", 36.8900, 10.1900, false, android.R.drawable.ic_menu_info_details));
        allExperts.add(new Expert("Hichem Jebali", "Vitrier", 50.0, "+21626100107", "hichem.vitrier@sos.tn", 36.7538, 10.2189, true, android.R.drawable.ic_menu_view));
        allExperts.add(new Expert("Amira Bouazizi", "Réparateur Électroménager", 60.0, "+21627100108", "amira.electro@sos.tn", 36.8450, 10.1550, false, android.R.drawable.ic_menu_edit));
        allExperts.add(new Expert("Walid Chaabane", "Plombier", 30.0, "+21628100109", "walid.plombier@sos.tn", 36.7800, 10.1200, true, android.R.drawable.ic_menu_myplaces));
        allExperts.add(new Expert("Salma Dridi", "Serrurier", 45.0, "+21629100110", "salma.serrurier@sos.tn", 36.8512, 10.2072, false, android.R.drawable.ic_secure));
        allExperts.add(new Expert("Rami Tounsi", "Réparateur Telecom", 42.0, "+21650100111", "rami.telecom@sos.tn", 36.8100, 10.2900, true, android.R.drawable.ic_menu_send));
        allExperts.add(new Expert("Leila Haddad", "Réparateur de machine à café", 80.0, "+21651100112", "leila.cafe@sos.tn", 36.8250, 10.1800, false, android.R.drawable.ic_menu_help));
    }
}