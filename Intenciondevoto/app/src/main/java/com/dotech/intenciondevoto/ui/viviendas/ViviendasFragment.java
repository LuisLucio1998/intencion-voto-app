package com.dotech.intenciondevoto.ui.viviendas;

import static com.dotech.intenciondevoto.utils.Common.checkConnectInternet;
import static com.dotech.intenciondevoto.utils.Common.showPopupProgressSpinner;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dotech.intenciondevoto.AddViviendaActivity;
import com.dotech.intenciondevoto.ListadoCiudadanoActivity;
import com.dotech.intenciondevoto.R;
import com.dotech.intenciondevoto.databinding.FragmentViviendasBinding;
import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ViviendaServiceImpl;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.models.NetworkResult;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.recyclerviews.AccionClickListener;
import com.dotech.intenciondevoto.recyclerviews.viviendas.ViviendaRecyclerAdapter;
import com.dotech.intenciondevoto.utils.Common;
import com.dotech.intenciondevoto.utils.GlobalVariables;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class ViviendasFragment extends Fragment implements AccionClickListener<Vivienda>, SearchView.OnQueryTextListener {
    public static final String TAG = ViviendasFragment.class.getName();
    private FragmentViviendasBinding binding;
    private RecyclerView recyclerView;
    private ViviendaServiceImpl viviendaService;
    private CiudadanoServiceImpl ciudadanoService;
    private ViviendasViewModel mViviendasModel;
    TextView txtCiudadanos;
    ActivityResultLauncher<Intent> someActivityResultLauncher;
    private IntencionCiudadanoServiceImpl intencionCiudadano;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentViviendasBinding.inflate(inflater, container, false);
        txtCiudadanos = binding.txtCiudadanos;
        // You can do the assignment inside onAttach or onCreate, i.e, before the activity is displayed
        someActivityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // There are no request codes
                        Intent data = result.getData();
                        if (data != null) {
                            if (data.getBooleanExtra("syncData", false)) {
                                mViviendasModel.addMutableData(viviendaService.getAll());
                                mViviendasModel.setSyncDataToNetwork(false);
                            }
                        }
                    }
                });
        boolean syncFirst = requireActivity().getIntent().getBooleanExtra("loginSync", false);
        viviendaService = new ViviendaServiceImpl(requireContext());
        ciudadanoService = new CiudadanoServiceImpl(requireContext());
        intencionCiudadano = new IntencionCiudadanoServiceImpl(requireContext());
        if (GlobalVariables.getUsuario() == null) {
            UsuarioServiceImpl usuarioService = new UsuarioServiceImpl(requireContext());
            GlobalVariables.setUsuario(usuarioService.getUser());
        }
        View root = binding.getRoot();
        recyclerView = binding.recyclerViviendas;
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(requireContext());
        recyclerView.setLayoutManager(linearLayoutManager);
        FloatingActionButton fabAddRegistro = binding.fabAddRegistro;
        fabAddRegistro.setOnClickListener(view -> openViviendasActivity());
        mViviendasModel = new ViewModelProvider(this, new ViviendaViewModelFactory(viviendaService.getAll(), syncFirst)).get(ViviendasViewModel.class);
        mViviendasModel.getSyncDataToNetwork().observe(requireActivity(), s -> {
            if (s) {// sincroniza los datos de network a local
                Toast.makeText(requireContext(), "Sincroniza por request", Toast.LENGTH_SHORT).show();
                sincronizarDatos();
            } else { // solo obtiene los datos locales
                List<Vivienda> viviendaList = mViviendasModel.getmViviendaList().getValue();
                if (viviendaList != null) {
                    setRecyclerView(viviendaList);
                }
            }
        });
        mViviendasModel.getmViviendaList().observe(getViewLifecycleOwner(), viviendaList -> {
            if (viviendaList != null) {
                int totalGlobalCiudadanos = 0; // Variable para el acumulado
                // Actualizar los conteos antes de mandar al RecyclerView
                for (Vivienda v : viviendaList) {
                    int personasEnVivienda = ciudadanoService.getCountByVivienda(v.getId());
                    v.setPersonas(personasEnVivienda);
                    totalGlobalCiudadanos += personasEnVivienda;
                }
                // Actualizamos el TextView con el total real calculado
                txtCiudadanos.setText(getString(R.string.total_de_ciudadanos, totalGlobalCiudadanos));
                setRecyclerView(viviendaList);
            }
        });
        SearchView searchView = binding.searchViewViviendas;
        searchView.setOnCloseListener(() -> {
            mViviendasModel.setSyncDataToNetwork(false);
            return false;
        });
        searchView.setOnQueryTextListener(ViviendasFragment.this);
        return root;
    }

    private void openViviendasActivity() {
        if (!checkConnectInternet(requireActivity())) {
            Common.createAlertDialog(requireActivity(), "Aviso", "Se necesita conexión a internet para agregar una vivienda");
            return;
        }
        Intent intent = new Intent(requireActivity(), AddViviendaActivity.class);
        someActivityResultLauncher.launch(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setRecyclerView(@NonNull List<Vivienda> accionesMenuList) {
        // Ya no hacemos peek() ni consultas a la DB aquí
        ViviendaRecyclerAdapter mAdapter = new ViviendaRecyclerAdapter(requireContext(), accionesMenuList, this);
        recyclerView.setAdapter(mAdapter);
    }

    @Override
    public void onClickAction(@NonNull Vivienda viviendaMenu) {
        Intent intent = new Intent(requireActivity(), ListadoCiudadanoActivity.class);
        intent.putExtra("idVivienda", viviendaMenu.getId());
        intent.putExtra("calle", viviendaMenu.getCalle() + " " + viviendaMenu.getNumero());
        someActivityResultLauncher.launch(intent);
    }

    public void sincronizarDatos() {
        showDialog();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        Usuario usuario = GlobalVariables.getUsuario();
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            NetworkResult<List<Vivienda>> resp = request.getViviendasCiudadanosByUser(usuario.getId(), viviendaService, ciudadanoService, intencionCiudadano);
            if (resp.isSuccess()) {
                handler.post(() -> {
                    mViviendasModel.addMutableData(resp.getData());
                    hideDialog();
                    mViviendasModel.setSyncDataToNetwork(false);
                    txtCiudadanos.setText(getString(R.string.total_de_ciudadanos, viviendaService.getNumeroCiudadanos()));

                });
            } else {
                handler.post(() -> {
                    Common.createAlertDialog(requireContext(), "Aviso", resp.getError());
                    hideDialog();
                });
            }
        });
    }

    public void hideDialog() {
        showPopupProgressSpinner(requireContext(), false);
    }

    public void showDialog() {
        showPopupProgressSpinner(requireContext(), true);
    }

    @Override
    public boolean onQueryTextSubmit(String s) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String s) {
        List<Vivienda> viviendaList = mViviendasModel.getmViviendaList().getValue();
        if (viviendaList != null) {
            List<Vivienda> filtrados = viviendaList.stream()
                    .filter(v -> {
                        String buscar = String.format(Locale.getDefault(), "%s %s %s %s",
                                v.getCalle(), v.getColonia(), v.getMunicipio(), v.getEstado());
                        return buscar.toLowerCase().contains(s.toLowerCase());
                    })
                    .collect(Collectors.toList());

            // Llamamos a setRecyclerView que ahora es ligero (sin DB)
            setRecyclerView(filtrados);
        }
        return false;
    }
}