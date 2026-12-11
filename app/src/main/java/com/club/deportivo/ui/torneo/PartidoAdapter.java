package com.club.deportivo.ui.torneo;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemPartidoBinding;
import com.club.deportivo.model.Partido;

import java.util.ArrayList;
import java.util.List;

public class PartidoAdapter extends RecyclerView.Adapter<PartidoAdapter.VH> {

    private final List<Partido> lista = new ArrayList<>();

    public void actualizar(List<Partido> nuevaLista) {
        lista.clear();
        if (nuevaLista != null) lista.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPartidoBinding b = ItemPartidoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Partido p = lista.get(position);
        holder.b.tvJornada.setText(p.jornada + " - Fecha: " + p.fecha);
        holder.b.tvEncuentro.setText(p.equipoLocal + "  " + p.golesLocal + " vs " + p.golesVisitante + "  " + p.equipoVisitante);
        holder.b.tvDetalle.setText("Estado: " + p.estado);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemPartidoBinding b;

        VH(ItemPartidoBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
