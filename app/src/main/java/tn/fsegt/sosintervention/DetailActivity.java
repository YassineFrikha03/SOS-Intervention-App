package tn.fsegt.sosintervention;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;


public class DetailActivity extends AppCompatActivity {

    private String nom;
    private String specialite;
    private double tarifHoraire;
    private String telephone;
    private String email;
    private double latitude;
    private double longitude;
    private boolean estDisponible;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Intent receivedIntent = getIntent();

        nom = receivedIntent.getStringExtra(MainActivity.XX_EXPERT_NOM);
        specialite = receivedIntent.getStringExtra(MainActivity.XX_EXPERT_SPECIALITE);
        tarifHoraire = receivedIntent.getDoubleExtra(MainActivity.XX_EXPERT_TARIF, 0.0);
        telephone = receivedIntent.getStringExtra(MainActivity.XX_EXPERT_TELEPHONE);
        email = receivedIntent.getStringExtra(MainActivity.XX_EXPERT_EMAIL);
        latitude = receivedIntent.getDoubleExtra(MainActivity.XX_EXPERT_LATITUDE, 0.0);
        longitude = receivedIntent.getDoubleExtra(MainActivity.XX_EXPERT_LONGITUDE, 0.0);
        estDisponible = receivedIntent.getBooleanExtra(MainActivity.XX_EXPERT_DISPONIBLE, false);
        int iconeResId = receivedIntent.getIntExtra(MainActivity.XX_EXPERT_ICONE, android.R.drawable.ic_menu_info_details);
        int rang = receivedIntent.getIntExtra(MainActivity.XX_EXPERT_RANG, 1);
        int totalListe = receivedIntent.getIntExtra(MainActivity.XX_EXPERT_TOTAL_LISTE, 1);

        TextView tvRangListe = findViewById(R.id.tvRangListe);
        ImageView ivDetailIcone = findViewById(R.id.ivDetailIcone);
        TextView tvDetailNom = findViewById(R.id.tvDetailNom);
        TextView tvDetailSpecialite = findViewById(R.id.tvDetailSpecialite);
        TextView tvDetailTarif = findViewById(R.id.tvDetailTarif);
        TextView tvDetailDisponibilite = findViewById(R.id.tvDetailDisponibilite);
        TextView tvDetailTelephone = findViewById(R.id.tvDetailTelephone);
        TextView tvDetailEmail = findViewById(R.id.tvDetailEmail);
        TextView tvDetailCoordonnees = findViewById(R.id.tvDetailCoordonnees);

        Button btnAppeler = findViewById(R.id.btnAppeler);
        Button btnLocaliser = findViewById(R.id.btnLocaliser);
        Button btnDemanderDevis = findViewById(R.id.btnDemanderDevis);

        tvRangListe.setText(String.format(Locale.FRANCE, "Intervenant n°%d sur %d", rang, totalListe));
        ivDetailIcone.setImageResource(iconeResId);
        tvDetailNom.setText(nom);
        tvDetailSpecialite.setText(specialite);
        tvDetailTarif.setText(String.format(Locale.FRANCE, "Tarif horaire : %.0f DT/h", tarifHoraire));
        tvDetailDisponibilite.setText(estDisponible ? "Statut : Disponible" : "Statut : Indisponible");
        tvDetailTelephone.setText("Téléphone : " + telephone);
        tvDetailEmail.setText("Email : " + email);
        tvDetailCoordonnees.setText(String.format(Locale.US, "GPS : %.4f, %.4f", latitude, longitude));


        btnAppeler.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + telephone));
            lancerIntentSecurise(callIntent, "Aucune application de téléphone n'est disponible pour passer cet appel.");
        });


        btnLocaliser.setOnClickListener(v -> {
            String uriStr = String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(%s)",
                    latitude, longitude, latitude, longitude, Uri.encode(nom));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            lancerIntentSecurise(mapIntent, "Aucune application de cartographie n'est installée pour afficher la position.");
        });


        btnDemanderDevis.setOnClickListener(v -> {
            Intent mailIntent = new Intent(Intent.ACTION_SENDTO);
            mailIntent.setData(Uri.parse("mailto:" + Uri.encode(email)));
            mailIntent.putExtra(Intent.EXTRA_SUBJECT, "Demande de devis - " + specialite);


            String corpsMessage = "Bonjour " + nom + ",\n\n"
                    + "Je souhaiterais obtenir un devis pour une intervention en tant que " + specialite + ".\n"
                    + "Tarif horaire indiqué : " + String.format(Locale.FRANCE, "%.0f DT/h", tarifHoraire) + ".\n\n"
                    + "Cordialement,\nPrénom Nom";
            mailIntent.putExtra(Intent.EXTRA_TEXT, corpsMessage);

            lancerIntentSecurise(mailIntent, "Aucune application de messagerie n'est configurée pour envoyer cette demande de devis.");
        });
    }


    private void lancerIntentSecurise(Intent intent, String messageErreur) {
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, messageErreur, Toast.LENGTH_LONG).show();
        }
    }
}