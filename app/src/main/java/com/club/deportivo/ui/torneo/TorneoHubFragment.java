package com.club.deportivo.ui.torneo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.club.deportivo.R;
import com.club.deportivo.databinding.FragmentTorneoHubBinding;

public class TorneoHubFragment extends Fragment {

    private FragmentTorneoHubBinding b;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentTorneoHubBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        b.btnCampeonatos.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.campeonatosFragment));
        b.btnEquipos.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.equiposFragment));
        b.btnInscripcion.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.inscripcionFragment));
        b.btnPartidos.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.partidosFragment));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
