package com.example.sosintervention;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

// ExpertAdapter ywareth (herite) obligatoirement men ArrayAdapter<Expert> kima matloub fi l'enonce
public class ExpertAdapter extends ArrayAdapter<Expert> {

    // Constructeur yekhou el context wel lista mta3 les experts elli bech naffichiwhom
    public ExpertAdapter(@NonNull Context context, @NonNull List<Expert> experts) {
        super(context, 0, experts);
    }

    // ViewHolder bech n7assnou el fluidite mta3 el scroll fi ListView
    private static class ViewHolder {
        MaterialCardView cardLigneExpert;
        View viewAccentDispo;
        ImageView ivSpecialiteIcone;
        TextView tvExpertNom;
        TextView tvExpertSpecialite;
        View viewPastilleDisponibilite;
        LinearLayout layoutBadgeDisponibilite;
        TextView tvStatutDisponibilite;
        TextView tvExpertTarif;
    }

    // Methode t7ayyen (rafraichit) el lista fou9 nafs l'instance blech ma nasn3ou ExpertAdapter jdid
    public void mettreAJourListe(@NonNull List<Expert> nouvelleListe) {
        setNotifyOnChange(false);
        clear();
        addAll(nouvelleListe);
        // Rafraichissement direct 3la l'adaptateur el mawjoud
        notifyDataSetChanged();
    }

    // Methode utilitaire bech nformatiw el tarif bel Dinar Tounsi (ex: 45 DT/h)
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
            holder.viewAccentDispo = convertView.findViewById(R.id.viewAccentDispo);
            holder.ivSpecialiteIcone = convertView.findViewById(R.id.ivSpecialiteIcone);
            holder.tvExpertNom = convertView.findViewById(R.id.tvExpertNom);
            holder.tvExpertSpecialite = convertView.findViewById(R.id.tvExpertSpecialite);
            holder.viewPastilleDisponibilite = convertView.findViewById(R.id.viewPastilleDisponibilite);
            holder.layoutBadgeDisponibilite = convertView.findViewById(R.id.layoutBadgeDisponibilite);
            holder.tvStatutDisponibilite = convertView.findViewById(R.id.tvStatutDisponibilite);
            holder.tvExpertTarif = convertView.findViewById(R.id.tvExpertTarif);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        // Njibou l'objet Expert mta3 el star hetha
        Expert expert = getItem(position);
        if (expert == null) {
            return convertView;
        }

        Context context = getContext();

        // 1. N3abbiw l'icone, l'isem en gras, el specialite wel tarif
        holder.ivSpecialiteIcone.setImageResource(expert.getIconeResId());
        holder.tvExpertNom.setText(expert.getNom());
        holder.tvExpertSpecialite.setText(expert.getSpecialite());
        holder.tvExpertTarif.setText(formaterTarif(expert.getTarifHoraire()));

        // 2. Pastille verte ken disponible, pastille rouge sinon
        if (expert.isEstDisponible()) {
            holder.viewAccentDispo.setBackgroundColor(ContextCompat.getColor(context, R.color.status_green));
            holder.viewPastilleDisponibilite.setBackgroundResource(R.drawable.bg_pastille_verte);
            holder.layoutBadgeDisponibilite.setBackgroundResource(R.drawable.bg_badge_disponible);
            holder.tvStatutDisponibilite.setText(R.string.statut_disponible);
            holder.tvStatutDisponibilite.setTextColor(ContextCompat.getColor(context, R.color.status_green));
        } else {
            holder.viewAccentDispo.setBackgroundColor(ContextCompat.getColor(context, R.color.status_red));
            holder.viewPastilleDisponibilite.setBackgroundResource(R.drawable.bg_pastille_rouge);
            holder.layoutBadgeDisponibilite.setBackgroundResource(R.drawable.bg_badge_indisponible);
            holder.tvStatutDisponibilite.setText(R.string.statut_indisponible);
            holder.tvStatutDisponibilite.setTextColor(ContextCompat.getColor(context, R.color.status_red));
        }

        // 3. Regle d'affichage conditionnel obligatoire fi getView() :
        // Ken l'expert INDISPONIBLE W tarifHoraire AKTHER strictement men 50 DT (> 50)
        if (!expert.isEstDisponible() && expert.getTarifHoraire() > 50.0) {
            // Fond mta3 el ligne ywalli gris clair
            holder.cardLigneExpert.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.bg_row_gris_clair)
            );
            holder.cardLigneExpert.setStrokeColor(
                    ContextCompat.getColor(context, R.color.stroke_card_gris)
            );

            // Texte mta3 el tarif ywalli rouge barre (mchattab bel a7mar)
            holder.tvExpertTarif.setBackgroundResource(R.drawable.bg_tarif_pill_alert);
            holder.tvExpertTarif.setTextColor(
                    ContextCompat.getColor(context, R.color.tarif_rouge_barre)
            );
            holder.tvExpertTarif.setPaintFlags(
                    holder.tvExpertTarif.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
            );
        } else {
            // Fi kol el 7alet lokhrin, nraj3ou el style par defaut (mouhem m3a recyclage mta3 ListView)
            holder.cardLigneExpert.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.bg_card_default)
            );
            holder.cardLigneExpert.setStrokeColor(
                    ContextCompat.getColor(context, R.color.stroke_card_default)
            );

            // Nna77iw el khat el mchattab w nraj3ou el couleur bleue par defaut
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
