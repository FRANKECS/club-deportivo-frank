package com.club.deportivo.ui.equipos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.PersonaDao;
import com.club.deportivo.databinding.FragmentEquiposBinding;
import com.club.deportivo.model.Persona;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.util.AppExecutors;

public class EquiposFragment extends Fragment {

    private FragmentEquiposBinding b;
    private EquipoAdapter adapter;
    private EquipoDao dao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentEquiposBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        dao = new EquipoDao(requireContext());
        adapter = new EquipoAdapter();

        b.rvEquipos.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvEquipos.setAdapter(adapter);

        b.toolbar.setNavigationOnClickListener(v -> requireActivity().onBackPressed());

        b.btnCrearEquipo.setOnClickListener(v -> registrarEquipo());

        cargarEquipos();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarEquipos();
    }

    private void cargarEquipos() {
        AppExecutors.ejecutar(this, () -> dao.listar(), lista -> adapter.actualizar(lista), e -> {});
    }

    private void registrarEquipo() {
        String nombre = b.etNombreEquipo.getText() != null ? b.etNombreEquipo.getText().toString().trim() : "";
        String dni = b.etDniDelegado.getText() != null ? b.etDniDelegado.getText().toString().trim() : "";

        if (nombre.isEmpty() || dni.isEmpty()) {
            Toast.makeText(requireContext(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dni.length() != 8) {
            Toast.makeText(requireContext(), "El DNI debe tener 8 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }

        Equipo e = new Equipo();
        e.nombre = nombre;
        e.dniDelegado = dni;

        AppExecutors.ejecutar(this, () -> {
            PersonaDao personaDao = new PersonaDao(requireContext());
            Persona delegada = personaDao.obtenerPorDni(dni);
            if (delegada == null) {
                return -1L; // DNI no existe en personas
            }
            if (!delegada.esDelegado) {
                return -2L; // La persona existe pero no es delegado
            }
            dao.insertar(e);
            return 1L; // Éxito
        }, resultado -> {
            if (resultado == -1L) {
                Toast.makeText(requireContext(), "El DNI ingresado no corresponde a ninguna persona registrada", Toast.LENGTH_LONG).show();
                b.etDniDelegado.requestFocus();
                return;
            }
            if (resultado == -2L) {
                Toast.makeText(requireContext(), "La persona con ese DNI no está registrada como Delegado", Toast.LENGTH_LONG).show();
                b.etDniDelegado.requestFocus();
                return;
            }
            Toast.makeText(requireContext(), "Equipo registrado con éxito", Toast.LENGTH_SHORT).show();
            b.etNombreEquipo.setText("");
            b.etDniDelegado.setText("");
            cargarEquipos();
        }, ex -> {
            Toast.makeText(requireContext(), "Error al registrar equipo (¿DNI de delegado ya tiene equipo asignado?)", Toast.LENGTH_LONG).show();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
