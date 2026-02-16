package com.dotech.intenciondevoto.recyclerviews.listado_ciudadano;

import android.annotation.SuppressLint;
import android.content.Context;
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
        private final ConstraintLayout constraintLayout;
        private final TextView txtNombre;
        private final TextView txtGenero;
        private final TextView txtTel;
        private final TextView txtIne;
        private final TextView txtEmail;
        private final LinearLayout lnIntenciones;

        public ViewHolder(ConstraintLayout constraintLayout) {
            super(constraintLayout);
            this.constraintLayout = constraintLayout;
            txtNombre = constraintLayout.findViewById(R.id.txtNombre);
            txtGenero = constraintLayout.findViewById(R.id.txtGenero);
            txtTel = constraintLayout.findViewById(R.id.txtTel);
            txtIne = constraintLayout.findViewById(R.id.txtIne);
            txtEmail = constraintLayout.findViewById(R.id.txtEmail);
            lnIntenciones = constraintLayout.findViewById(R.id.lnIntenciones);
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
        ConstraintLayout v = (ConstraintLayout) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_listado_ciudadano, parent, false);
        // Aquí podemos definir tamaños, márgenes, paddings, etc
        return new ViewHolder(v);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CiudadanoItem item = mDataSet.get(position);
        holder.txtNombre.setText(String.format("%s %s", item.getNombre(), item.getApellido()));
        holder.txtGenero.setText(item.getSexo() +" / " + item.getEdad() + " años");
        holder.txtTel.setText("Tel: " + item.getTelefono());
        holder.txtIne.setText("INE: " + item.getIne());
        holder.txtEmail.setText(item.getCorreoelectronico());
        holder.lnIntenciones.removeAllViews();
        LinearLayout tmp = new LinearLayout(context);
        tmp.setId(View.generateViewId());
        tmp.setOrientation(LinearLayout.HORIZONTAL);
        tmp.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        int maxLine = 2;
        tmp.setWeightSum(maxLine);
        int j = 1;
        for (CiudadanoItem.IntencionItem intencion : item.getIntencionesVotos()) {
            String promText = "";
            if(intencion.getIntencionVoto().equals("Si")) {
                promText = (intencion.isPromovido() ? "(Prom)": "(No Prom)");
            }
            TextView textView = createLabel(String.format(Locale.getDefault(), "%s: %s %s", intencion.getCargo(), intencion.getIntencionVoto(), promText));
            if(intencion.isPromovido()) {
                textView.setTextColor(ContextCompat.getColor(context, R.color.yellow));
            }
            tmp.addView(textView);
            if (j == maxLine) {
                holder.lnIntenciones.addView(tmp);
                tmp = new LinearLayout(context);
                tmp.setId(View.generateViewId());
                tmp.setOrientation(LinearLayout.HORIZONTAL);
                tmp.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                tmp.setWeightSum(maxLine);
                j = 0;
            }
            j++;
        }
        if (j != 0) {
            holder.lnIntenciones.addView(tmp);
        }
        holder.constraintLayout.setOnClickListener(view -> clickListener.onClickAction(item));
    }


    // Método que define la cantidad de elementos del RecyclerView
    // Puede ser más complejo (por ejem, si implementamos filtros o búsquedas)
    @Override
    public int getItemCount() {
        return mDataSet.size();
    }


}