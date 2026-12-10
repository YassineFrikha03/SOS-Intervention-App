package com.example.sosintervention;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

// ExpertAdapter ywareth obligatoirement men ArrayAdapter<Expert> kima matloub fi l'enonce
public class ExpertAdapter extends ArrayAdapter<Expert> {

    // Constructeur yekhou el context wel lista mta3 les experts
    public ExpertAdapter(@NonNull Context context, @NonNull List<Expert> experts) {
        super(context, 0, experts);
    }

    // ViewHolder bech el scroll fi ListView yabda khfif w sari3
    private static class ViewHolder {
        MaterialCardView cardLigneExpert;
        ImageView ivSpecialiteIcone;
        TextView tvExpertNom;
        TextView tvExpertSpecialite;
        View viewPastilleDisponibilite;
        TextView tvStatutDisponibilite;
        TextView tvExpertTarif;
    }

    // Methode t7ayyen el lista fou9 nafs l'instance blech reinstanciation mta3 ExpertAdapter
    public void mettreAJourListe(@NonNull List<Expert> nouvelleListe) {
        setNotifyOnChange(false);
        clear();
        addAll(nouvelleListe);
        notifyDataSetChanged();
    }

    // Formatage ndhif mta3 soum el se3a bel DT (ex: 45 DT/h)
    public static String formaterTarif(double tarif) {
        if (tarif == (long) tarif) {
            return String.format(Locale.FRANCE, "%d DT/h", (long) tarif);
        } else {
            return String.format(Locale.FRANCE, "%.1f DT/h", tarif);
        }
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        // Nthabtou ken convertView mawjouda (recyclage) walla na3mlou inflate l item_expert.xml
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_expert, parent, false);
            holder = new ViewHolder();
            holder.cardLigneExpert = convertView.findViewById(R.id.cardLigneExpert);
            holder.ivSpecialiteIcone = convertView.findViewById(R.id.ivSpecialiteIcone);
            holder.tvExpertNom = convertView.findViewById(R.id.tvExpertNom);
            holder.tvExpertSpecialite = convertView.findViewById(R.id.tvExpertSpecialite);
            holder.viewPastilleDisponibilite = convertView.findViewById(R.id.viewPastilleDisponibilite);
            holder.tvStatutDisponibilite = convertView.findViewById(R.id.tvStatutDisponibilite);
            holder.tvExpertTarif = convertView.findViewById(R.id.tvExpertTarif);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Expert expert = getItem(position);
        if (expert == null) {
            return convertView;
        }

        Context context = getContext();

        // 1. Icone, isem en gras, specialite w tarif
        holder.ivSpecialiteIcone.setImageResource(expert.getIconeResId());
        holder.tvExpertNom.setText(expert.getNom());
        holder.tvExpertSpecialite.setText(expert.getSpecialite());
        holder.tvExpertTarif.setText(formaterTarif(expert.getTarifHoraire()));

        // 2. Pastille verte ken disponible, pastille rouge sinon
        if (expert.isEstDisponible()) {
            holder.viewPastilleDisponibilite.setBackgroundResource(R.drawable.bg_pastille_verte);
            holder.tvStatutDisponibilite.setText(R.string.statut_disponible);
            holder.tvStatutDisponibilite.setTextColor(ContextCompat.getColor(context, R.color.status_green));
        } else {
            holder.viewPastilleDisponibilite.setBackgroundResource(R.drawable.bg_pastille_rouge);
            holder.tvStatutDisponibilite.setText(R.string.statut_indisponible);
            holder.tvStatutDisponibilite.setTextColor(ContextCompat.getColor(context, R.color.status_red));
        }

        // 3. Regle conditionnelle obligatoire fi getView() :
        // Ken l'expert indisponible W tarifHoraire > 50 DT -> fond gris clair + tarif rouge barre
        if (!expert.isEstDisponible() && expert.getTarifHoraire() > 50.0) {
            holder.cardLigneExpert.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.bg_row_gris_clair)
            );
            holder.cardLigneExpert.setStrokeColor(
                    ContextCompat.getColor(context, R.color.stroke_card_gris)
            );

            holder.tvExpertTarif.setBackgroundResource(R.drawable.bg_tarif_pill_alert);
            holder.tvExpertTarif.setTextColor(
                    ContextCompat.getColor(context, R.color.tarif_rouge_barre)
            );
            holder.tvExpertTarif.setPaintFlags(
                    holder.tvExpertTarif.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
            );
        } else {
            // Style par defaut (mouhem m3a recyclage mta3 ListView)
            holder.cardLigneExpert.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.bg_card_default)
            );
            holder.cardLigneExpert.setStrokeColor(
                    ContextCompat.getColor(context, R.color.stroke_card_default)
            );

            holder.tvExpertTarif.setBackgroundResource(R.drawable.bg_tarif_pill_default);
            holder.tvExpertTarif.setTextColor(
                    ContextCompat.getColor(context, R.color.tarif_default)
            );
            holder.tvExpertTarif.setPaintFlags(
                    holder.tvExpertTarif.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG)
            );
        }

        return convertView;
    }
}
