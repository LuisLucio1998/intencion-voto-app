package com.dotech.intenciondevoto.ui.viviendas;

import static com.dotech.intenciondevoto.utils.Common.checkConnectInternet;
import static com.dotech.intenciondevoto.utils.Common.showPopupProgressSpinner;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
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
    private MenuProvider menuProvider;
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
                                txtCiudadanos.setText(getString(R.string.total_de_ciudadanos, viviendaService.getNumeroCiudadanos()));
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
        menuProvider = new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                if (!menu.hasVisibleItems()) {  // only inflate if no items
                    menuInflater.inflate(R.menu.toolbar_menu, menu);
                    MenuItem search = menu.findItem(R.id.app_bar_search);
                    SearchView searchView = (SearchView) search.getActionView();
                    if (searchView != null) {
                        searchView.setOnCloseListener(() -> {
                            mViviendasModel.setSyncDataToNetwork(false);
                            return false;
                        });
                        searchView.setOnQueryTextListener(ViviendasFragment.this);
                    }
                }
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                //if (menuItem.getItemId() == R.id.sync) {
                //    Log.d(TAG, "sync: ");
                //    mViviendasModel.setSyncDataToNetwork(true);
                //}
                return false;
            }
        };
        requireActivity().addMenuProvider(menuProvider);
        if (GlobalVariables.getUsuario() == null) {
            UsuarioServiceImpl usuarioService = new UsuarioServiceImpl(requireContext());
            GlobalVariables.setUsuario(usuarioService.getUser());
        }
        View root = binding.getRoot();
        recyclerView = binding.recyclerViviendas;
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(requireContext());
        recyclerView.setLayoutManager(linearLayoutManager);
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(recyclerView.getContext(),
                linearLayoutManager.getOrientation());
        recyclerView.addItemDecoration(dividerItemDecoration);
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
        txtCiudadanos.setText(getString(R.string.total_de_ciudadanos, viviendaService.getNumeroCiudadanos()));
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
        requireActivity().removeMenuProvider(menuProvider);
        binding = null;
    }

    private void setRecyclerView(@NonNull List<Vivienda> accionesMenuList) {
        ViviendaRecyclerAdapter mAdapter = new ViviendaRecyclerAdapter(requireContext(), accionesMenuList, this);
        recyclerView.setAdapter(mAdapter);
    }

    @Override
    public void onClickAction(@NonNull Vivienda viviendaMenu) {
        Intent intent = new Intent(requireActivity(), ListadoCiudadanoActivity.class);
        intent.putExtra("idVivienda", viviendaMenu.getId());
        someActivityResultLauncher.launch(intent);
    }

    public void sincronizarDatos() {
        showDialog();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        Usuario usuario = GlobalVariables.getUsuario();
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            List<Vivienda> resp = request.getViviendasCiudadanosByUser(usuario.getId(), viviendaService, ciudadanoService, intencionCiudadano);
            if (resp != null) {
                handler.post(() -> {
                    mViviendasModel.addMutableData(resp);
                    hideDialog();
                    mViviendasModel.setSyncDataToNetwork(false);
                    txtCiudadanos.setText(getString(R.string.total_de_ciudadanos, viviendaService.getNumeroCiudadanos()));

                });
            } else {
                String errorReq = request.getLastError();
                handler.post(() -> {
                    Common.createAlertDialog(requireContext(), "Aviso", "Hubo un error en el request " + errorReq);
                    hideDialog();
                });
            }
            request.cerrarConexion();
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
            setRecyclerView(viviendaList.stream().filter(v -> {
                String buscar = String.format(Locale.getDefault(), "%s %s %s %s %s %s", v.getCalle(), v.getNumero(), v.getColonia(), v.getCodigopostal(), v.getMunicipio(), v.getEstado());
                return buscar.toLowerCase().contains(s.toLowerCase());
            }).collect(Collectors.toList()));
        }
        return false;
    }
}