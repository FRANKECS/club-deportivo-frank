package com.club.deportivo.ui.campeonatos;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemCampeonatoBinding;
import com.club.deportivo.model.Campeonato;

import java.util.ArrayList;
import java.util.List;

public class CampeonatoAdapter extends RecyclerView.Adapter<CampeonatoAdapter.VH> {

    public interface OnCampeonatoClick {
        void onClick(Campeonato c);
    }

    private final List<Campeonato> lista = new ArrayList<>();
    private final OnCampeonatoClick listener;

    public CampeonatoAdapter() {
        this.listener = null;
    }

    public CampeonatoAdapter(OnCampeonatoClick listener) {
        this.listener = listener;
    }

    public void actualizar(List<Campeonato> nuevaLista) {
        lista.clear();
        if (nuevaLista != null) lista.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCampeonatoBinding b = ItemCampeonatoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Campeonato c = lista.get(position);
        holder.b.tvDenominacion.setText("ID: " + c.id + " - " + c.denominacion);
        holder.b.tvDetalle.setText("Temporada: " + c.temporada + " | Año: " + c.anio + " | Estado: " + c.estado);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(c);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemCampeonatoBinding b;

        VH(ItemCampeonatoBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
