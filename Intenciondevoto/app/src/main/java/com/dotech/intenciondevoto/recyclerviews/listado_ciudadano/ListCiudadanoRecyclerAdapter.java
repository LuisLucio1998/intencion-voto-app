package com.dotech.intenciondevoto.recyclerviews.listado_ciudadano;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.dotech.intenciondevoto.R;
import com.dotech.intenciondevoto.recyclerviews.AccionClickListener;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ListCiudadanoRecyclerAdapter extends RecyclerView.Adapter<ListCiudadanoRecyclerAdapter.ViewHolder> {
    private final List<CiudadanoItem> mDataSet;
    private final Context context;
    private final AccionClickListener<CiudadanoItem> clickListener;

    @NonNull
    private TextView createLabel(String hint) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        TextView textView = new TextView(new ContextThemeWrapper(context, R.style.template_textViewDynamics));
        if (hint != null) textView.setText(hint);
        int margin = (int) context.getResources().getDimension(R.dimen.marginlabellistado);
        textView.setPadding(margin, margin, margin, margin);
        textView.setId(View.generateViewId());
        textView.setLayoutParams(layoutParams);
        return textView;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView materialCardView;
        private final TextView txtNombre;
        private final TextView txtGenero;
        private final TextView txtTel;
        private final TextView txtIne;
        private final TextView txtEmail;
        private final TextView txtAvatarInitials;
        private final LinearLayout lnIntenciones;

        private final ShapeableImageView imgAvatar;

        public ViewHolder(MaterialCardView materialCardView) {
            super(materialCardView);
            this.materialCardView = materialCardView;
            txtNombre = materialCardView.findViewById(R.id.txtNombre);
            txtGenero = materialCardView.findViewById(R.id.txtGenero);
            txtTel = materialCardView.findViewById(R.id.txtTel);
            txtIne = materialCardView.findViewById(R.id.txtIne);
            txtEmail = materialCardView.findViewById(R.id.txtEmail);
            lnIntenciones = materialCardView.findViewById(R.id.lnIntenciones);
            txtAvatarInitials = materialCardView.findViewById(R.id.txtAvatarInitials);
            imgAvatar = materialCardView.findViewById(R.id.imgAvatar);
        }
    }

    public ListCiudadanoRecyclerAdapter(Context context, List<CiudadanoItem> ciudadanosItemsList, AccionClickListener<CiudadanoItem> clickListener) {
        mDataSet = ciudadanosItemsList;
        this.context = context;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent,
                                         int viewType) {
        // Creamos una nueva vista
        MaterialCardView v = (MaterialCardView) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_listado_ciudadano, parent, false);
        // Aquí podemos definir tamaños, márgenes, paddings, etc
        return new ViewHolder(v);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CiudadanoItem item = mDataSet.get(position);
        holder.txtNombre.setText(String.format("%s %s", item.getNombre(), item.getApellido()));
        holder.txtGenero.setText(item.getSexo() + " / " + item.getEdad() + " años");
        holder.txtTel.setText("Tel: " + item.getTelefono());
        holder.txtIne.setText("INE: " + item.getIne());
        holder.txtEmail.setText(item.getCorreoelectronico());
        holder.lnIntenciones.removeAllViews();

        String nombre = item.getNombre();
        String[] palabras = nombre.split(" ");
        StringBuilder iniciales = new StringBuilder();

        for (int i = 0; i < Math.min(palabras.length, 2); i++) {
            if (!palabras[i].isEmpty()) {
                iniciales.append(palabras[i].charAt(0));
            }
        }
        // Color consistente
        String[] coloresText = new String[]{"#1E40AF", "#9D174D", "#92400E", "#3730A3"};
        String[] colores = new String[]{"#DBEAFE", "#FCE7F3", "#FEF3C7", "#E0E7FF"};
        int colorIndex = Math.abs(nombre.hashCode()) % colores.length;
        holder.txtAvatarInitials.setText(iniciales.toString().toUpperCase());
        holder.txtAvatarInitials.setTextColor(Color.parseColor(coloresText[colorIndex]));
        holder.imgAvatar.setBackgroundColor(Color.parseColor(colores[colorIndex]));
        // en esta parte se hace los procesos
        // Limpiar contenedor previo
        holder.lnIntenciones.removeAllViews();
        List<CiudadanoItem.IntencionItem> intenciones = new ArrayList<>(Arrays.asList(item.getIntencionesVotos()));
        if (!intenciones.isEmpty()) {
            LinearLayout row = null;
            int itemsPerRow = 2;
            for (int i = 0; i < intenciones.size(); i++) {
                // Crear una nueva fila cada 2 elementos
                if (i % itemsPerRow == 0) {
                    row = new LinearLayout(context);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT));
                    holder.lnIntenciones.addView(row);
                }
                CiudadanoItem.IntencionItem data = intenciones.get(i);
                View tag = createIntentionTag(data.getCargo(), data.getIntencionVoto(), data.isPromovido());
                row.addView(tag);
            }
            holder.materialCardView.setOnClickListener(view -> clickListener.onClickAction(item));
        }
    }

    @NonNull
    private View createIntentionTag(String cargo, String voto, boolean isPromovido) {
        // Contenedor de la etiqueta (Parecido a un Chip)
        TextView textView = new TextView(new ContextThemeWrapper(context, R.style.template_chip_intencion));

        // Configuración de texto: "Cargo: Voto"
        String status = isPromovido ? " ★" : "";
        textView.setText(String.format(Locale.getDefault(), "%s: %s %s",cargo,voto,status));

        // Diseño visual de la etiqueta
        textView.setPadding(24, 8, 24, 8);
        textView.setGravity(android.view.Gravity.CENTER);

        // Layout Params con margen entre etiquetas
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(8, 8, 8, 8);
        textView.setLayoutParams(params);
        // Colores según el voto
        if (voto.equalsIgnoreCase("Si")) {
            textView.setBackgroundResource(R.drawable.bd_tag_success); // Crear este drawable
            if (!isPromovido) {
                textView.setBackgroundTintList(ColorStateList.valueOf(context.getColor(R.color.yellow_light)));
                textView.setBackgroundTintMode(PorterDuff.Mode.MULTIPLY);
            }
        } else {
            textView.setBackgroundResource(R.drawable.bd_tag_neutral); // Crear este drawable
            textView.setTextColor(Color.DKGRAY);
        }

        // Resaltar si es promovido
        if (isPromovido) {
            textView.setTypeface(textView.getTypeface(), android.graphics.Typeface.BOLD);
            // Opcional: borde dorado o icono
        }

        return textView;
    }

    // Método que define la cantidad de elementos del RecyclerView
    // Puede ser más complejo (por ejem, si implementamos filtros o búsquedas)
    @Override
    public int getItemCount() {
        return mDataSet.size();
    }


}