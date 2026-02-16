package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.DEBUG_APP;
import static com.dotech.intenciondevoto.utils.Common.showPopupProgressSpinner;

import android.app.Activity;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.dotech.intenciondevoto.components.ComponentsViews;
import com.dotech.intenciondevoto.components.CompontentResource;
import com.dotech.intenciondevoto.db.serviceimpl.ViviendaServiceImpl;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.utils.Common;
import com.dotech.intenciondevoto.utils.GlobalVariables;
import com.dotech.intenciondevoto.utils.SingleShotLocationProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddViviendaActivity extends AppCompatActivity {
    public static final String TAG = AddViviendaActivity.class.getName();
    ComponentsViews componentsViews = null;
    MaterialButton btnRegistroVivienda;
    Vivienda vivienda = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_vivienda);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);

        LinearLayout linearRegistroVivienda = findViewById(R.id.linearRegistroVivienda);
        componentsViews = new ComponentsViews(this, linearRegistroVivienda);
        List<CompontentResource<?>> compontentResourceList = new ArrayList<>();
        compontentResourceList.add(new CompontentResource<>("Calle", 150, InputType.TYPE_CLASS_TEXT, "calle"));
        compontentResourceList.add(new CompontentResource<>("Número", 10, InputType.TYPE_CLASS_NUMBER, "numero"));
        compontentResourceList.add(new CompontentResource<>("Colonia", 150, InputType.TYPE_CLASS_TEXT, "colonia"));
        compontentResourceList.add(new CompontentResource<>("Código Postal", 100, InputType.TYPE_CLASS_NUMBER, "codPostal"));
        compontentResourceList.add(new CompontentResource<>("Municipio", 150, InputType.TYPE_CLASS_TEXT, "municipio")); // false
        compontentResourceList.add(new CompontentResource<>("Estado", 150, InputType.TYPE_CLASS_TEXT, "estado", false, "")); // false
        componentsViews.fillLinearLayout(compontentResourceList);
        btnRegistroVivienda = findViewById(R.id.btnRegistroVivienda);
        btnRegistroVivienda.setOnClickListener(view -> {
            String valor = componentsViews.checkFillInputs();
            if (valor != null && !valor.isEmpty()) {
                Common.createAlertDialog(this, "Error", String.format("Llene el campo de %s", valor));
                return;
            }
            vivienda = getVivienda();
            showDialog();
            ExecutorService executor = Executors.newSingleThreadExecutor();
            Handler handler = new Handler(Looper.getMainLooper());
            executor.execute(() -> {
                QueryRequest request = new QueryRequest();
                vivienda = request.addNuevaVivienda(vivienda);
                request.cerrarConexion();
                if (vivienda != null) {
                    handler.post(() -> {
                        ViviendaServiceImpl viviendaService = new ViviendaServiceImpl(this);
                        viviendaService.add(vivienda);
                        hideDialog();
                        Common.createAlertDialog(this, "Aviso", "Registro cargado exitosamente", (dialogInterface, i) -> {
                            Intent intent = new Intent();
                            intent.putExtra("syncData", true);
                            setResult(Activity.RESULT_OK, intent);
                            intent = new Intent(this, RegistroCiudadanoActivity.class);
                            intent.putExtra("idVivienda", vivienda.getId());
                            startActivity(intent);
                            finish();
                        });
                    });
                } else {
                    String errorReq = request.getLastError();
                    handler.post(() -> {
                        hideDialog();
                        Common.createAlertDialog(this, "Aviso", "Hubo un error en el request " + errorReq);
                    });
                }
            });
        });
    }

    @NonNull
    private Vivienda getVivienda() {
        Usuario usuario = GlobalVariables.getUsuario();
        HashMap<String, String> hashMap = componentsViews.getValueInputs();
        Vivienda vivienda = new Vivienda();
        vivienda.setCalle(hashMap.get("calle"));
        vivienda.setCodigopostal(hashMap.get("codPostal"));
        vivienda.setColonia(hashMap.get("colonia"));
        vivienda.setEstado(hashMap.get("estado"));
        vivienda.setUsuarioId(usuario.getId());
        vivienda.setMunicipio(hashMap.get("municipio"));
        vivienda.setNumero(hashMap.get("numero"));
        vivienda.setExternalId(1); // TODO: le ponemos 1 porque ahorita no se porque se usa
        vivienda.setSincronizado(true);
        return vivienda;
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        Common.showPopupProgressSpinner(this, true);
        SingleShotLocationProvider.requestSingleUpdate(this, location -> {
            Common.showPopupProgressSpinner(this, false);
            List<Address> addresses;
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            TextInputLayout textInputEstado = (TextInputLayout) componentsViews.getViewByTag("estado");

            try {
                addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5
                if (addresses == null || addresses.isEmpty()) {
                    textInputEstado.setEnabled(true);
                    return;
                }
                Address addr = addresses.get(0);
                Log.d(TAG, "onCreate: address  " + addr.toString());
                String address = addr.getThoroughfare();
                String numberAddress = addr.getSubThoroughfare();
                String colonia = addr.getSubLocality();
                String state = addr.getAdminArea();
                String postalCode = addr.getPostalCode();
                String municipio = addr.getLocality(); // Only if available else return NULL
                TextInputLayout textInputCalle = (TextInputLayout) componentsViews.getViewByTag("calle");
                Objects.requireNonNull(textInputCalle.getEditText()).setText(address);
                TextInputLayout textInputNumero = (TextInputLayout) componentsViews.getViewByTag("numero");
                Objects.requireNonNull(textInputNumero.getEditText()).setText(numberAddress);
                TextInputLayout textInputColonia = (TextInputLayout) componentsViews.getViewByTag("colonia");
                Objects.requireNonNull(textInputColonia.getEditText()).setText(colonia);
                TextInputLayout textInputCodPostal = (TextInputLayout) componentsViews.getViewByTag("codPostal");
                Objects.requireNonNull(textInputCodPostal.getEditText()).setText(postalCode);
                TextInputLayout textInputMunicipio = (TextInputLayout) componentsViews.getViewByTag("municipio");
                Objects.requireNonNull(textInputMunicipio.getEditText()).setText(municipio);
                Objects.requireNonNull(textInputEstado.getEditText()).setText(state);
            } catch (IOException e) {
                Log.d(TAG, "onCreate: e ==> ", e);
                textInputEstado.setEnabled(true);

            }
        });
    }

    public void hideDialog() {
        showPopupProgressSpinner(this, false);
        btnRegistroVivienda.setEnabled(true);
    }

    public void showDialog() {
        showPopupProgressSpinner(this, true);
        btnRegistroVivienda.setEnabled(false);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        finish();
        return super.onOptionsItemSelected(item);
    }
}