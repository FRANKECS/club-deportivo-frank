package com.club.deportivo.ui.inscripcion;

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
import com.club.deportivo.data.InscripcionEquipoDao;
import com.club.deportivo.databinding.FragmentInscripcionBinding;
import com.club.deportivo.ui.campeonatos.CampeonatoAdapter;
import com.club.deportivo.ui.equipos.EquipoAdapter;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

public class InscripcionFragment extends Fragment {

    private FragmentInscripcionBinding b;
    private InscripcionEquipoDao inscripcionDao;
    private CampeonatoDao campeonatoDao;
    private CampeonatoAdapter campeonatoAdapter;
    private EquipoAdapter equipoAdapter;
    private long selectedCampeonatoId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentInscripcionBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        inscripcionDao = new InscripcionEquipoDao(requireContext());
        campeonatoDao = new CampeonatoDao(requireContext());

        campeonatoAdapter = new CampeonatoAdapter(c -> {
            selectedCampeonatoId = c.id;
            b.etIdCampeonato.setText(String.valueOf(c.id));
            Toast.makeText(requireContext(), "Campeonato seleccionado: " + c.denominacion, Toast.LENGTH_SHORT).show();
            cargarInscritos(c.id);
        });

        equipoAdapter = new EquipoAdapter();

        b.rvCampeonatosSeleccion.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvCampeonatosSeleccion.setAdapter(campeonatoAdapter);

        b.rvInscritos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvInscritos.setAdapter(equipoAdapter);

        b.toolbar.setNavigationOnClickListener(v -> requireActivity().onBackPressed());

        b.btnInscribir.setOnClickListener(v -> inscribirEquipo());

        cargarCampeonatos();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarCampeonatos();
        if (selectedCampeonatoId != -1) {
            cargarInscritos(selectedCampeonatoId);
        }
    }

    private void cargarCampeonatos() {
        AppExecutors.ejecutar(this, () -> campeonatoDao.listar(), lista -> campeonatoAdapter.actualizar(lista), e -> {});
    }

    private void cargarInscritos(long idCamp) {
        AppExecutors.ejecutar(this, () -> inscripcionDao.listarEquiposInscritos(idCamp), lista -> equipoAdapter.actualizar(lista), ex -> {
            Toast.makeText(requireContext(), "Error al cargar inscritos: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void inscribirEquipo() {
        String campIdStr = b.etIdCampeonato.getText() != null ? b.etIdCampeonato.getText().toString().trim() : "";
        String eqIdStr = b.etIdEquipo.getText() != null ? b.etIdEquipo.getText().toString().trim() : "";

        if (campIdStr.isEmpty() || eqIdStr.isEmpty()) {
            Toast.makeText(requireContext(), "Ingrese o seleccione un campeonato e ingrese el ID del equipo", Toast.LENGTH_SHORT).show();
            return;
        }

        long idCamp = Long.parseLong(campIdStr);
        long idEq = Long.parseLong(eqIdStr);
        long usuarioId = new SessionManager(requireContext()).getUsuarioId();

        AppExecutors.ejecutar(this, () -> {
            inscripcionDao.inscribir(idCamp, idEq, usuarioId);
            return true;
        }, ok -> {
            Toast.makeText(requireContext(), "Equipo inscrito correctamente", Toast.LENGTH_SHORT).show();
            b.etIdEquipo.setText("");
            selectedCampeonatoId = idCamp;
            cargarInscritos(idCamp);
        }, ex -> Toast.makeText(requireContext(), "Error al inscribir (¿Ya está inscrito o ID inválido?): " + ex.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
