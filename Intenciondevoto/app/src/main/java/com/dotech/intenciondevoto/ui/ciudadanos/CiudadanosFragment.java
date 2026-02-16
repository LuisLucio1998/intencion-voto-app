package com.dotech.intenciondevoto.ui.ciudadanos;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dotech.intenciondevoto.ListadoCiudadanoActivity;
import com.dotech.intenciondevoto.R;
import com.dotech.intenciondevoto.RegistroCiudadanoActivity;
import com.dotech.intenciondevoto.databinding.FragmentCiudadanosBinding;
import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.IntencionCiudadano;
import com.dotech.intenciondevoto.recyclerviews.AccionClickListener;
import com.dotech.intenciondevoto.recyclerviews.listado_ciudadano.CiudadanoItem;
import com.dotech.intenciondevoto.recyclerviews.listado_ciudadano.ListCiudadanoRecyclerAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class CiudadanosFragment extends Fragment implements AccionClickListener<CiudadanoItem>, SearchView.OnQueryTextListener {
    public static final String TAG = CiudadanosFragment.class.getName();
    private FragmentCiudadanosBinding binding;
    private RecyclerView recyclerView;
    private CiudadanosViewModel ciudadanosViewModel;
    ActivityResultLauncher<Intent> someActivityResultLauncher;
    CiudadanoServiceImpl ciudadanoService;
    SearchView searchView;
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCiudadanosBinding.inflate(inflater, container, false);
        searchView = binding.searchView;
        searchView.setMaxWidth(Integer.MAX_VALUE);
        ciudadanoService = new CiudadanoServiceImpl(requireContext());
        someActivityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            if (data.getBooleanExtra("syncData", false)) {
                                ciudadanosViewModel.addMutableData(getAllCiudadanoItems());
                                ciudadanosViewModel.setSyncDataToNetwork(false);
                            }
                        }
                    }
                });
        if (searchView != null) {
            searchView.setOnCloseListener(() -> {
                ciudadanosViewModel.setSyncDataToNetwork(false);
                return false;
            });
            searchView.setOnQueryTextListener(CiudadanosFragment.this);
        }
        View root = binding.getRoot();
        recyclerView = binding.listCiudadanos;
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(requireContext());
        recyclerView.setLayoutManager(linearLayoutManager);
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(recyclerView.getContext(),
                linearLayoutManager.getOrientation());
        recyclerView.addItemDecoration(dividerItemDecoration);
        ciudadanosViewModel = new ViewModelProvider(this,
                new CiudadanosViewModelFactory(getAllCiudadanoItems(), false)).get(CiudadanosViewModel.class);

        ciudadanosViewModel.getSyncDataToNetwork().observe(requireActivity(), s -> {
            List<CiudadanoItem> viviendaList = ciudadanosViewModel.getmViviendaList().getValue();
            if (viviendaList != null) {
                setRecyclerView(requireActivity(), viviendaList);
            }
        });
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setRecyclerView(Context context,  @NonNull List<CiudadanoItem> ciudadanoItemList) {
        ListCiudadanoRecyclerAdapter mAdapter = new ListCiudadanoRecyclerAdapter(context, ciudadanoItemList, this);
        recyclerView.setAdapter(mAdapter);
    }

    @Override
    public void onClickAction(CiudadanoItem menu) {
        searchView.setQuery("", true);
        if (!searchView.isIconified()) {
            searchView.setIconified(true);
        }
        Intent intent = new Intent(requireActivity(), RegistroCiudadanoActivity.class);
        intent.putExtra("idCiudadano", menu.getIdCiudadano());
        intent.putExtra("idVivienda", menu.getIdVivienda());
        intent.putExtra("isListadoCiudadano", true);
        someActivityResultLauncher.launch(intent);

    }

    @Override
    public boolean onQueryTextSubmit(String s) {
        return false;
    }

    @NonNull
    private List<CiudadanoItem> getAllCiudadanoItems() {
        IntencionCiudadanoServiceImpl intencionCiudadanoService = new IntencionCiudadanoServiceImpl(requireContext());
        List<IntencionCiudadano> intCiudadanoList = intencionCiudadanoService.getAll();
        List<CiudadanoItem> ciudadanoList = new ArrayList<>();
        for (Ciudadano ciudadano : ciudadanoService.getAll()) {
            CiudadanoItem item = new CiudadanoItem();
            item.setNombre(ciudadano.getNombre());
            item.setApellido(ciudadano.getApellido());
            item.setEdad(ciudadano.getEdad());
            item.setIne(ciudadano.getIne());
            item.setSexo(ciudadano.getSexo());
            item.setCorreoelectronico(ciudadano.getCorreoelectronico());
            item.setTelefono(ciudadano.getTelefono());
            CiudadanoItem.IntencionItem[] hashMap =
                    intCiudadanoList.stream()
                            .filter(ic -> ic.getIdCiudadano() == ciudadano.getId())
                            .map(ic ->
                                    new CiudadanoItem.IntencionItem(ic.getNombreCargo(),
                                            ic.getIntencionVoto(), ic.getPromovido())).toArray(CiudadanoItem.IntencionItem[]::new);
            item.setIntencionesVotos(hashMap);
            item.setIdCiudadano(ciudadano.getId());
            item.setIdVivienda(ciudadano.getViviendaId());
            ciudadanoList.add(item);
        }
        return ciudadanoList;
    }

    @Override
    public boolean onQueryTextChange(String s) {
        List<CiudadanoItem> ciudadanoItemList = ciudadanosViewModel.getmViviendaList().getValue();
        if (ciudadanoItemList != null) {
            setRecyclerView(requireContext(), ciudadanoItemList.stream().filter(v -> {
                String buscar = String.format(Locale.getDefault(), "%s %s %s %s", v.getNombre(), v.getApellido(), v.getTelefono(), v.getCorreoelectronico());
                return buscar.toLowerCase().contains(s.toLowerCase());
            }).collect(Collectors.toList()));
        }
        return false;
    }

}