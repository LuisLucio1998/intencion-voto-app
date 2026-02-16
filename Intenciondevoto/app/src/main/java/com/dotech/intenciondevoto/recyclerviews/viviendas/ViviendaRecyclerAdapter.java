package com.dotech.intenciondevoto.recyclerviews.viviendas;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.dotech.intenciondevoto.R;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.recyclerviews.AccionClickListener;

import java.util.List;

public class ViviendaRecyclerAdapter extends RecyclerView.Adapter<ViviendaRecyclerAdapter.ViewHolder> {
    private final List<Vivienda> mDataSet;
    private final Context context;
    private final AccionClickListener<Vivienda> clickListener;
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final TextView txtCalle;
        private final TextView txtColoniaCod;
        private final TextView txtMunEstado;
        private final TextView txtNumPersonas;
        private final ImageView imgStatus;
        public ViewHolder(CardView cardView) {
            super(cardView);
            this.cardView = cardView;
            txtCalle = cardView.findViewById(R.id.txtCalle);
            imgStatus = cardView.findViewById(R.id.imgStatus);
            txtColoniaCod = cardView.findViewById(R.id.txtColoniaCod);
            txtMunEstado = cardView.findViewById(R.id.txtMunEstado);
            txtNumPersonas = cardView.findViewById(R.id.txtNumPersonas);
        }
    }

    public ViviendaRecyclerAdapter(Context context, List<Vivienda> viviendaMenuList, AccionClickListener<Vivienda> clickListener) {
        mDataSet = viviendaMenuList;
        this.context = context;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent,
                                                         int viewType) {
        // Creamos una nueva vista
        CardView v = (CardView) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_accion, parent, false);
        // Aquí podemos definir tamaños, márgenes, paddings, etc
        return new ViewHolder(v);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Vivienda viviendaMenu = mDataSet.get(position);
        holder.txtCalle.setText(viviendaMenu.getCalle() + " " + viviendaMenu.getNumero());
        holder.txtColoniaCod.setText(viviendaMenu.getColonia() + " " + viviendaMenu.getCodigopostal());
        holder.txtMunEstado.setText(viviendaMenu.getMunicipio() + ", " + viviendaMenu.getEstado());
        Drawable drawable;
        if(viviendaMenu.isSincronizado()) {
            drawable = ContextCompat.getDrawable(context, R.drawable.baseline_check_circle_24);
        } else {
            drawable = ContextCompat.getDrawable(context, R.drawable.baseline_cloud_sync_24);
        }
        holder.cardView.setOnClickListener(view -> clickListener.onClickAction(viviendaMenu));

        holder.imgStatus.setImageDrawable(drawable);
        holder.txtNumPersonas.setText(context.getString(R.string.personas_num, viviendaMenu.getPersonas()));
    }



    // Método que define la cantidad de elementos del RecyclerView
    // Puede ser más complejo (por ejem, si implementamos filtros o búsquedas)
    @Override
    public int getItemCount() {
        return mDataSet.size();
    }
}