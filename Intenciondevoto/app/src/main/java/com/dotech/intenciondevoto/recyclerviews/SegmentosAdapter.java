package com.dotech.intenciondevoto.recyclerviews;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dotech.intenciondevoto.R;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;

import java.util.List;

public class SegmentosAdapter extends RecyclerView.Adapter<SegmentosAdapter.ViewHolder> {
    private List<SegmentoCategorias> mList;
    private OnSegmentoClickListener listener;

    public interface OnSegmentoClickListener {
        void onEdit(SegmentoCategorias segmento);
        void onDelete(SegmentoCategorias segmento);
    }

    public SegmentosAdapter(List<SegmentoCategorias> list, OnSegmentoClickListener listener) {
        this.mList = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Usando el item_segmento.xml que definimos antes
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_segmento, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SegmentoCategorias item = mList.get(position);
        holder.txtNombre.setText(item.getDescripcion());
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() { return mList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNombre;
        ImageButton btnEdit, btnDelete;
        public ViewHolder(@NonNull View v) {
            super(v);
            txtNombre = v.findViewById(R.id.txt_nombre_segmento);
            btnEdit = v.findViewById(R.id.btn_edit);
            btnDelete = v.findViewById(R.id.btn_delete);
        }
    }
}