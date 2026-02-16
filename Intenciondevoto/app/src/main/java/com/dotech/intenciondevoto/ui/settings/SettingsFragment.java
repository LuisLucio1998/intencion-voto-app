package com.dotech.intenciondevoto.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.dotech.intenciondevoto.LoginActivity;
import com.dotech.intenciondevoto.MainActivity;
import com.dotech.intenciondevoto.R;
import com.dotech.intenciondevoto.databinding.FragmentSettingsBinding;
import com.dotech.intenciondevoto.db.serviceimpl.CandidatoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.CargoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.CatalogosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.DistritoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.EstadoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.MunicipioServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ParametrosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.PartidoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.SegmentoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioCandidatosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ViviendaServiceImpl;
import com.dotech.intenciondevoto.utils.Common;
import com.dotech.intenciondevoto.utils.GlobalVariables;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        SettingsViewModel settingsViewModel =
                new ViewModelProvider(this).get(SettingsViewModel.class);

        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textDashboard;
        final MaterialButton btnLogout = binding.btnLogout;
        btnLogout.setOnClickListener(view -> {
            MaterialAlertDialogBuilder builder = Common.createAlertDialogBuilder(requireContext(), "Aviso", "¿Estás seguro de salir de la aplicación?");
            builder.setPositiveButton(getString(R.string.si), (dialogInterface, i) -> {
                // al ir a iniciar sesion, se borrara el usuario registrado
                Common.deleteAllCredentials(requireContext());
                requireActivity().finish();
                Intent intent = new Intent(requireContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }).setNegativeButton(getString(R.string.no), (dialogInterface, i) -> {}).show();
        });
        settingsViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}