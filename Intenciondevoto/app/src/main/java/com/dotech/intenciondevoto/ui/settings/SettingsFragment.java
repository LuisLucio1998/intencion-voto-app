package com.dotech.intenciondevoto.ui.settings;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Intent;
import android.os.Bundle;
import android.transition.Visibility;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.dotech.intenciondevoto.AddCandidatosActivity;
import com.dotech.intenciondevoto.LoginActivity;
import com.dotech.intenciondevoto.MainActivity;
import com.dotech.intenciondevoto.R;
import com.dotech.intenciondevoto.SegmentosActivity;
import com.dotech.intenciondevoto.databinding.FragmentSettingsBinding;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.utils.Common;
import com.dotech.intenciondevoto.utils.GlobalVariables;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final MaterialButton btnLogout = binding.btnLogout;
        btnLogout.setOnClickListener(view -> {
            MaterialAlertDialogBuilder builder = Common.createAlertDialogBuilder(requireContext(), "Aviso", "¿Estás seguro de salir de la aplicación?");
            builder.setPositiveButton(getString(R.string.si), (dialogInterface, i) -> {
                // al ir a iniciar sesion, se borrara el usuario registrado
                Common.deleteAllCredentials(requireContext());
                GlobalVariables.setUsuario(null);
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);                startActivity(intent);
                requireActivity().finish();
            }).setNegativeButton(getString(R.string.no), (dialogInterface, i) -> {}).show();
        });
        LinearLayout btnAddCandidatos = binding.btnAddCandidatos;
        Usuario usuario = GlobalVariables.getUsuario();
        btnAddCandidatos.setVisibility(usuario.getIsadmin() ? VISIBLE : GONE);
        btnAddCandidatos.setOnClickListener(v -> {
            if(usuario.getIsadmin()) {
                Intent intent = new Intent(requireActivity(), AddCandidatosActivity.class);
                startActivity(intent);
            }
        });
        LinearLayout btnAddSegmentos = binding.btnAddSegmentos;
        btnAddSegmentos.setVisibility(usuario.getIsadmin() ? VISIBLE : GONE);
        btnAddSegmentos.setOnClickListener(v -> {
            if(usuario.getIsadmin()) {
                Intent intent = new Intent(requireActivity(), SegmentosActivity.class);
                startActivity(intent);
            }
        });
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}