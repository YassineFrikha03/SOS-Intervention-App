package tn.fsegt.sosintervention;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Locale;


public class ExpertAdapter extends ArrayAdapter<Expert> {

    private final LayoutInflater inflater;

    public ExpertAdapter(@NonNull Context context, @NonNull List<Expert> experts) {

        super(context, R.layout.item_expert, experts);
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View rowView = convertView;
        if (rowView == null) {

            rowView = inflater.inflate(R.layout.item_expert, parent, false);
        }

        LinearLayout container = rowView.findViewById(R.id.itemContainer);
        ImageView ivIcone = rowView.findViewById(R.id.ivIconeSpecialite);
        TextView tvNom = rowView.findViewById(R.id.tvNomExpert);
        TextView tvSpecialite = rowView.findViewById(R.id.tvSpecialiteExpert);
        TextView tvTarif = rowView.findViewById(R.id.tvTarifHoraire);
        View vIndicateur = rowView.findViewById(R.id.vIndicateurDispo);

        Expert expert = getItem(position);
        if (expert != null) {
            ivIcone.setImageResource(expert.getIconeResId());
            tvNom.setText(expert.getNom());
            tvSpecialite.setText(expert.getSpecialite());


            String tarifTexte = String.format(Locale.FRANCE, "%.0f DT/h", expert.getTarifHoraire());
            tvTarif.setText(tarifTexte);


            GradientDrawable pastille = (GradientDrawable) vIndicateur.getBackground();
            if (expert.isEstDisponible()) {
                pastille.setColor(Color.parseColor("#2E7D32"));
            } else {
                pastille.setColor(Color.parseColor("#C62828"));
            }


            boolean conditionSpeciale = !expert.isEstDisponible() && expert.getTarifHoraire() > 50.0;
            if (conditionSpeciale) {
                container.setBackgroundColor(Color.parseColor("#E0E0E0"));
                tvTarif.setTextColor(Color.RED);
                tvTarif.setTextColor(Color.RED);
                tvTarif.setPaintFlags(tvTarif.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {

                container.setBackgroundColor(Color.TRANSPARENT);
                tvTarif.setTextColor(Color.parseColor("#212121"));
                tvTarif.setPaintFlags(tvTarif.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }
        }

        return rowView;
    }
}