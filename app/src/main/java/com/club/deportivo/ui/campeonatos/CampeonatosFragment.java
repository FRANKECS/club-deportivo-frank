package com.club.deportivo.ui.campeonatos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.databinding.FragmentCampeonatosBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.util.AppExecutors;

import java.time.LocalDate;

public class CampeonatosFragment extends Fragment {

    private FragmentCampeonatosBinding b;
    private CampeonatoAdapter adapter;
    private CampeonatoDao dao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentCampeonatosBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        dao = new CampeonatoDao(requireContext());
        adapter = new CampeonatoAdapter();

        b.rvCampeonatos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvCampeonatos.setAdapter(adapter);

        b.toolbar.setNavigationOnClickListener(v -> requireActivity().onBackPressed());

        b.btnCrearCampeonato.setOnClickListener(v -> crearCampeonato());

        cargarCampeonatos();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarCampeonatos();
    }

    private void cargarCampeonatos() {
        AppExecutors.ejecutar(this, () -> dao.listar(), lista -> adapter.actualizar(lista), e -> {});
    }

    private void crearCampeonato() {
        String denom = b.etDenominacion.getText() != null ? b.etDenominacion.getText().toString().trim() : "";
        String temp = b.etTemporada.getText() != null ? b.etTemporada.getText().toString().trim() : "";
        String anioStr = b.etAnio.getText() != null ? b.etAnio.getText().toString().trim() : "";

        if (denom.isEmpty() || temp.isEmpty() || anioStr.isEmpty()) {
            Toast.makeText(requireContext(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Campeonato c = new Campeonato();
        c.denominacion = denom;
        c.temporada = temp;
        c.anio = Integer.parseInt(anioStr);
        c.fechaInicio = LocalDate.now().toString();
        c.fechaFin = LocalDate.now().plusMonths(3).toString();

        AppExecutors.ejecutar(this, () -> {
            dao.insertar(c);
            return true;
        }, ok -> {
            Toast.makeText(requireContext(), "Campeonato creado", Toast.LENGTH_SHORT).show();
            b.etDenominacion.setText("");
            b.etTemporada.setText("");
            cargarCampeonatos();
        }, e -> Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
