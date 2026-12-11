package com.club.deportivo.ui.equipos;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemEquipoBinding;
import com.club.deportivo.model.Equipo;

import java.util.ArrayList;
import java.util.List;

public class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.VH> {

    private final List<Equipo> lista = new ArrayList<>();

    public void actualizar(List<Equipo> nuevaLista) {
        lista.clear();
        if (nuevaLista != null) lista.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEquipoBinding b = ItemEquipoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Equipo e = lista.get(position);
        holder.b.tvNombreEquipo.setText("ID: " + e.id + " - " + e.nombre);
        holder.b.tvDniDelegado.setText("Delegado (DNI): " + e.dniDelegado + " | Estado: " + e.estado);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemEquipoBinding b;

        VH(ItemEquipoBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
