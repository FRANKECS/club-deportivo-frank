package com.club.deportivo.ui.torneo;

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
import com.club.deportivo.data.PartidoDao;
import com.club.deportivo.databinding.FragmentPartidosBinding;
import com.club.deportivo.model.Partido;
import com.club.deportivo.ui.campeonatos.CampeonatoAdapter;
import com.club.deportivo.util.AppExecutors;

import java.time.LocalDate;

public class PartidosFragment extends Fragment {

    private FragmentPartidosBinding b;
    private PartidoDao partidoDao;
    private CampeonatoDao campeonatoDao;
    private CampeonatoAdapter campeonatoAdapter;
    private PartidoAdapter partidoAdapter;
    private long selectedCampeonatoId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentPartidosBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        partidoDao = new PartidoDao(requireContext());
        campeonatoDao = new CampeonatoDao(requireContext());

        campeonatoAdapter = new CampeonatoAdapter(c -> {
            selectedCampeonatoId = c.id;
            Toast.makeText(requireContext(), "Campeonato seleccionado: " + c.denominacion, Toast.LENGTH_SHORT).show();
            cargarPartidos(c.id);
        });
        partidoAdapter = new PartidoAdapter();

        b.rvCampeonatosSeleccion.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvCampeonatosSeleccion.setAdapter(campeonatoAdapter);

        b.rvPartidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvPartidos.setAdapter(partidoAdapter);

        b.toolbar.setNavigationOnClickListener(v -> requireActivity().onBackPressed());

        b.btnProgramar.setOnClickListener(v -> programarPartido());

        b.etFecha.setText(LocalDate.now().toString());

        cargarCampeonatos();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarCampeonatos();
        if (selectedCampeonatoId != -1) {
            cargarPartidos(selectedCampeonatoId);
        }
    }

    private void cargarCampeonatos() {
        AppExecutors.ejecutar(this, () -> campeonatoDao.listar(), lista -> campeonatoAdapter.actualizar(lista), e -> {});
    }

    private void cargarPartidos(long idCamp) {
        AppExecutors.ejecutar(this, () -> partidoDao.listarPorCampeonato(idCamp), lista -> partidoAdapter.actualizar(lista), ex -> {
            Toast.makeText(requireContext(), "Error al cargar partidos: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void programarPartido() {
        if (selectedCampeonatoId == -1) {
            Toast.makeText(requireContext(), "Seleccione primero un campeonato de la lista superior", Toast.LENGTH_SHORT).show();
            return;
        }

        String jornada = b.etJornada.getText() != null ? b.etJornada.getText().toString().trim() : "";
        String local = b.etLocal.getText() != null ? b.etLocal.getText().toString().trim() : "";
        String visitante = b.etVisitante.getText() != null ? b.etVisitante.getText().toString().trim() : "";
        String fecha = b.etFecha.getText() != null ? b.etFecha.getText().toString().trim() : "";

        if (jornada.isEmpty() || local.isEmpty() || visitante.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(requireContext(), "Complete todos los campos del partido", Toast.LENGTH_SHORT).show();
            return;
        }

        Partido p = new Partido();
        p.idCampeonato = selectedCampeonatoId;
        p.jornada = jornada;
        p.equipoLocal = local;
        p.equipoVisitante = visitante;
        p.fecha = fecha;
        p.golesLocal = 0;
        p.golesVisitante = 0;
        p.estado = "PROGRAMADO";

        AppExecutors.ejecutar(this, () -> {
            partidoDao.insertar(p);
            return true;
        }, ok -> {
            Toast.makeText(requireContext(), "Partido programado con éxito", Toast.LENGTH_SHORT).show();
            b.etJornada.setText("");
            b.etLocal.setText("");
            b.etVisitante.setText("");
            cargarPartidos(selectedCampeonatoId);
        }, ex -> {
            Toast.makeText(requireContext(), "Error al programar partido: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
