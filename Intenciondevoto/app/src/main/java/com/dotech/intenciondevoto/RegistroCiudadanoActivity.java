package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.isValidEmail;
import static com.dotech.intenciondevoto.utils.Common.showPopupProgressSpinner;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.dotech.intenciondevoto.components.ComponentsViews;
import com.dotech.intenciondevoto.components.CompontentResource;
import com.dotech.intenciondevoto.db.serviceimpl.CatalogosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioCandidatosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ViviendaServiceImpl;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Cargo;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.IntencionCiudadano;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;
import com.dotech.intenciondevoto.db.tables.UsuarioCandidatos;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.utils.Common;
import com.dotech.intenciondevoto.utils.SingleShotLocationProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegistroCiudadanoActivity extends AppCompatActivity {
    public static final String TAG = RegistroCiudadanoActivity.class.getName();
    ComponentsViews componentsViews = null;
    int idVivienda;
    int idCiudadano;
    private CatalogosServiceImpl catalogosService;
    private double lat = -1000;
    private double longitude = -1000;
    private List<UsuarioCandidatos> listUsuarioCandidatos = new ArrayList<>();
    private MaterialButton btnRegistroCiudadano;
    List<SegmentoCategorias> segmentosList = new ArrayList<>();
    LinearLayout linearRegistroVivienda = null;
    ViviendaServiceImpl viviendaService = null;
    CiudadanoServiceImpl ciudadanoService = null;
    UsuarioCandidatosServiceImpl usuarioCandidatosService = null;
    IntencionCiudadanoServiceImpl intencionCiudadanoService = null;
    boolean enableInputs = true;
    List<String> tagIntencionesList = new ArrayList<>();
    private boolean isListadoCiudadano = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_ciudadano);
        linearRegistroVivienda = findViewById(R.id.linearRegistroCiudadano);
        Common.showPopupProgressSpinner(this, true);
        idVivienda = getIntent().getIntExtra("idVivienda", -1);
        idCiudadano = getIntent().getIntExtra("idCiudadano", -1);
        isListadoCiudadano = getIntent().getBooleanExtra("isListadoCiudadano", false);

        if (idCiudadano != -1) {
            enableInputs = false;
        }
        catalogosService = new CatalogosServiceImpl(this);
        usuarioCandidatosService = new UsuarioCandidatosServiceImpl(this);
        ciudadanoService = new CiudadanoServiceImpl(this);
        intencionCiudadanoService = new IntencionCiudadanoServiceImpl(this);
        viviendaService = new ViviendaServiceImpl(this);
        listUsuarioCandidatos = usuarioCandidatosService.getAll();
        segmentosList = catalogosService.getSegmentoService().getAll();
        fillLinear();
        if (enableInputs) {
            // obtener geolocalizacion
            SingleShotLocationProvider.requestSingleUpdate(this, location -> {
                lat = location.latitude;
                longitude = location.longitude;
                Common.showPopupProgressSpinner(this, false);
            });
        } else {
            Common.showPopupProgressSpinner(this, false);
        }
        btnRegistroCiudadano = findViewById(R.id.btnRegistroCiudadano);
        btnRegistroCiudadano.setOnClickListener(view -> {
            if (enableInputs) {
                handleInputs();
            } else {
                MaterialAlertDialogBuilder builder = Common.createAlertDialogBuilder(this, "Aviso", "¿Desea confirmar los cambios?");
                builder.setPositiveButton(R.string.si, (dialogInterface, i) -> handleEdit())
                        .setNegativeButton(R.string.no, (dialogInterface, i) -> {
                        }).show();

            }
        });
    }

    private void handleInputs() {
        String err = null;
        if (lat == -1000 || longitude == -1000) {
            err = "No se pudo obtener la latitud o longitud";
        }
        String inptErr = componentsViews.checkFillInputs();
        if (inptErr != null) {
            err = "Falta llenar el campo " + inptErr;
        }
        if (err != null) {
            Common.createAlertDialog(this, "Error", err);
            return;
        }
        HashMap<String, String> hashmap = componentsViews.getValueInputs();
        Ciudadano ciudadano = new Ciudadano();
        String valor = hashmap.get("telefono");
        if (valor == null || valor.length() != 10) {
            err = "El número debe ser exactamente 10 digitos";
        }
        ciudadano.setTelefono(valor);
        valor = hashmap.get("email");
        if (!isValidEmail(valor)) {
            err = "El correo no es válido";
        }
        ciudadano.setCorreoelectronico(valor);
        if (err != null) {
            Common.createAlertDialog(this, "Error", err);
            return;
        }
        ciudadano.setSexo(hashmap.get("genero"));
        ciudadano.setIne(hashmap.get("ine"));
        ciudadano.setEdad(hashmap.get("edad"));
        ciudadano.setIntenciondevoto("N/A"); // le ponemos n/a porque ya no se utiliza
        ciudadano.setNombre(hashmap.get("nombre"));
        ciudadano.setApellido(hashmap.get("apellido"));
        ciudadano.setExternalId(1); // le pongo 1 porque no se para que sirve
        ciudadano.setFecha(new Date());
        ciudadano.setLatitude(lat);
        ciudadano.setLongitude(longitude);
        ciudadano.setNotas(hashmap.get("notas"));
        ciudadano.setViviendaId(idVivienda);
        List<IntencionCiudadano> intencionCiudadanoList = new ArrayList<>();
        for (UsuarioCandidatos usrCand : listUsuarioCandidatos) {
            int idCargo = usrCand.getIdcargo();
            IntencionCiudadano intencion = new IntencionCiudadano();
            intencion.setIdCargo(idCargo);
            String text = hashmap.get("intencion_spinner_" + idCargo);
            if (text == null) {
                text = "N/A";
            }
            if (text.equals("Si")) {
                intencion.setIdCandidato(usrCand.getCandidatoid());
            } else if (text.equals("No")) {
                Spinner spinnerOtroCandidato = (Spinner) componentsViews.getViewByTag("otroCandidato_" + idCargo);
                int candidatoOtroId = (int) spinnerOtroCandidato.getTag(R.string.id_candidato);
                intencion.setIdCandidato(candidatoOtroId);
            }
            intencion.setIntencionVoto(text);
            intencion.setNombreCandidato(usrCand.getNombreCandidato());
            intencion.setNombreCargo(usrCand.getNombreCargo());
            String voto = hashmap.get("voto_pro" + idCargo);
            if (voto != null && voto.equals("true")) {
                intencion.setPromovido("Si");
            } else {
                intencion.setPromovido("No");
            }
            intencionCiudadanoList.add(intencion);
        }
        MaterialAlertDialogBuilder builder = Common.createAlertDialogBuilder(this, "Aviso", "¿Desea confirmar este ciudadano?");
        builder.setPositiveButton(R.string.si, (dialogInterface, i) -> handleRequest(ciudadano, intencionCiudadanoList))
                .setNegativeButton(R.string.no, (dialogInterface, i) -> {
                }).show();
    }

    private void handleEdit() {
        showDialog();
        HashMap<String, String> hashmap = componentsViews.getValueInputs();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        ArrayList<CandidatosObject> candidatosListObject = new ArrayList<>();
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            for (String tag : tagIntencionesList) {
                String text = hashmap.get(tag);
                if (text != null && text.equals("Si")) {
                    int idCargo = Integer.parseInt(tag.replace("intencion_spinner_", ""));
                    String check = hashmap.get("voto_pro" + idCargo);
                    UsuarioCandidatos candidato = usuarioCandidatosService.getIdCandidatoByIdCargo(idCargo);
                    boolean isPromovido = check != null && check.equals("true");
                    boolean resp = request.actualizarIntencionesVoto(idCiudadano, idCargo, candidato.getCandidatoid(), isPromovido);
                    if (resp) {
                        candidatosListObject.add(new CandidatosObject(idCargo, candidato.getNombreCandidato(), isPromovido));
                    } else {
                        request.cerrarConexion();
                        String errorReq = request.getLastError();
                        handler.post(() -> {
                            hideDialog();
                            Common.createAlertDialog(this, "Aviso", "Hubo un error al insertar el ciudadano: " + errorReq);
                        });
                        return;
                    }
                }
            }
            request.cerrarConexion();
            handler.post(() -> {
                hideDialog();
                if (!candidatosListObject.isEmpty()) {
                    if (intencionCiudadanoService.actualizarIntencion(idCiudadano, candidatosListObject)) {
                        Log.d(TAG, "handleEdit: err " + intencionCiudadanoService.getLastError());
                    }
                }
                Common.createAlertDialog(this, "Aviso", "Registro editado!", (dialogInterface, ia) -> {
                    if (isListadoCiudadano) {
                        Intent intent = new Intent();
                        intent.putExtra("syncData", true);
                        setResult(Activity.RESULT_OK, intent);
                    }
                    finish();
                });
            });
        });
    }


    private void handleRequest(Ciudadano ciudadano, List<IntencionCiudadano> intencionCiudadanoList) {
        showDialog();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            int resp = request.createRegistroCiudadano(ciudadano, intencionCiudadanoList, ciudadanoService, intencionCiudadanoService);
            request.cerrarConexion();
            if (resp == -1) {
                handler.post(() -> {
                    hideDialog();
                    if (viviendaService.addNumPersonas(ciudadano.getViviendaId())) {
                        Log.d(TAG, "handleRequest: err " + viviendaService.getLastError());
                    }
                    MaterialAlertDialogBuilder builder = Common.createAlertDialogBuilder(this, "Aviso", "Registro creado, ¿Desea seguir registrando usuarios?");
                    builder.setPositiveButton(R.string.si, (dialogInterface, i) -> limpiarPantalla())
                            .setNegativeButton(R.string.no, (dialogInterface, i) -> finish()).show();
                });
            } else {
                String errorReq = request.getLastError();
                handler.post(() -> {
                    hideDialog();
                    Common.createAlertDialog(this, "Aviso", "Error paso " + resp + ", Hubo un error al insertar el ciudadano: " + errorReq);
                });
            }
        });
    }

    private void limpiarPantalla() {
        linearRegistroVivienda.removeAllViews();
        fillLinear();
    }

    public void fillLinear() {
        Ciudadano ciudadano = null;
        if (!enableInputs) {
            ciudadano = ciudadanoService.getById(idCiudadano);
        }
        componentsViews = new ComponentsViews(this, linearRegistroVivienda);
        List<CompontentResource<?>> compontentResourceList = new ArrayList<>();
        compontentResourceList.add(new CompontentResource<>("Nombre(s)", 150, InputType.TYPE_CLASS_TEXT, "nombre", enableInputs, !enableInputs && ciudadano != null ? ciudadano.getNombre() : ""));
        compontentResourceList.add(new CompontentResource<>("Apellidos(s)", 100, InputType.TYPE_CLASS_TEXT, "apellido", enableInputs, !enableInputs && ciudadano != null ? ciudadano.getApellido() : ""));
        if (enableInputs) {
            compontentResourceList.add(new CompontentResource<>("Genero"));
            compontentResourceList.add(new CompontentResource<String>("Genero", new String[]{"Hombre", "Mujer", "Otros"}, "genero", null));
        } else {
            compontentResourceList.add(new CompontentResource<>("Genero", 1, InputType.TYPE_CLASS_TEXT, "genero", false, ciudadano != null ? ciudadano.getSexo() : ""));
        }
        compontentResourceList.add(new CompontentResource<>("Edad", 3, InputType.TYPE_CLASS_NUMBER, "edad", enableInputs, !enableInputs && ciudadano != null ? ciudadano.getEdad() : ""));
        compontentResourceList.add(new CompontentResource<>("Teléfono", 10, InputType.TYPE_CLASS_NUMBER, "telefono", enableInputs, !enableInputs && ciudadano != null ? ciudadano.getTelefono() : "")); // false
        compontentResourceList.add(new CompontentResource<>("Correo electrónico", 150, InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, "email", enableInputs, !enableInputs && ciudadano != null ? ciudadano.getCorreoelectronico() : "")); // false
        compontentResourceList.add(new CompontentResource<>("INE", 30, InputType.TYPE_CLASS_NUMBER, "ine", enableInputs, !enableInputs && ciudadano != null ? ciudadano.getIne() : "")); // false

        if (enableInputs) {
            final String[] strIntencion = new String[]{"Si", "No", "Abstencion", "N/A"};
            for (UsuarioCandidatos userCand : listUsuarioCandidatos) {
                // intencion de voto
                int idCargo = userCand.getIdcargo();
                compontentResourceList.add(new CompontentResource<>("( " + userCand.getNombreCargo() + " )"));
                compontentResourceList.add(new CompontentResource<>("Intencion voto (" + userCand.getNombreCandidato() + ")"));
                compontentResourceList.add(new CompontentResource<String>("Intencion voto (" + userCand.getNombreCandidato() + ")", strIntencion,
                        "intencion_spinner_" + idCargo, (s, i) -> onSelectItem(s, idCargo)));
                CompontentResource<?> candLabel = new CompontentResource<>("Especifique otro " + userCand.getNombreCargo(), "candLabel_" + idCargo);
                candLabel.setVisible(false);
                compontentResourceList.add(candLabel);
                // otros candidatos
                List<Candidato> candidatosList = catalogosService.getCandidatoService().getCandidatosOtros(idCargo, userCand.getCandidatoid());
                CompontentResource<?> otroCandidato = getOtroCandComponent(userCand, idCargo, candidatosList);
                compontentResourceList.add(otroCandidato);
                // promovidos
                CompontentResource<?> checkPromovido = new CompontentResource<>("Promovido",
                        "voto_pro" + idCargo, (c, tag, i, checked) -> {
                }, false);
                checkPromovido.setVisible(false);
                compontentResourceList.add(checkPromovido);
            }
        } else { // si estan deshabilitados entonces vamos a poner los que estan en si como bloqueados y los que son diferentes de si con su estatus actual
            List<IntencionCiudadano> listCiudadanos = intencionCiudadanoService.getIntencionCiudanoByIdCiudadano(idCiudadano);
            for (IntencionCiudadano intencion : listCiudadanos) {
                String tagInt = "intencion_spinner_" + intencion.getIdCargo();
                compontentResourceList.add(new CompontentResource<>("( " + intencion.getNombreCargo() + " )"));
                // si votan por tu candidato
                if (intencion.getIntencionVoto().equals("Si")) {
                    compontentResourceList.add(new CompontentResource<>("Intencion voto (" + intencion.getNombreCandidato() + ")", 1, InputType.TYPE_CLASS_TEXT,
                            tagInt, false, "Si"));
                } else {
                    // otra respuesta
                    UsuarioCandidatos userCand = usuarioCandidatosService.getCandidatoByIdCargo(intencion.getIdCargo());
                    compontentResourceList.add(new CompontentResource<>("Intencion voto (" + userCand.getNombreCandidato() + ")"));
                    final String[] strIntencion = new String[]{"Si", intencion.getIntencionVoto()};
                    compontentResourceList.add(new CompontentResource<String>("Intencion voto (" + userCand.getNombreCandidato() + ")", strIntencion,
                            tagInt, (s, i) -> onShowPromovido(s.equals("Si"), intencion.getIdCargo()), 2));
                }
                boolean isPromovido = intencion.getPromovido().equals("Si");
                if (!isPromovido) {
                    tagIntencionesList.add(tagInt);
                }
                // promovidos
                CompontentResource<?> checkPromovido = new CompontentResource<>("Promovido",
                        "voto_pro" + intencion.getIdCargo(), (c, tag, i, checked) -> {
                }, isPromovido);
                checkPromovido.setVisible(intencion.getIntencionVoto().equals("Si"));
                compontentResourceList.add(checkPromovido);
            }

        }
        if (enableInputs) {
            compontentResourceList.add(new CompontentResource<>("Segmento"));
            compontentResourceList.add(new CompontentResource<>("segmento", SegmentoCategorias::getDescripcion, "segmento", segmentosList, null));
        }
        compontentResourceList.add(new CompontentResource<>("Notas", 300, InputType.TYPE_CLASS_TEXT, "notas", enableInputs, !enableInputs && ciudadano != null ? ciudadano.getNotas() : "")); // false
        componentsViews.fillLinearLayout(compontentResourceList);
    }

    @NonNull
    private CompontentResource<?> getOtroCandComponent(UsuarioCandidatos userCand, int idCargo, List<Candidato> candidatosList) {
        CompontentResource<?> otroCandidato = new CompontentResource<>("Especifique otro " + userCand.getNombreCargo(),
                Candidato::getNombre, "otroCandidato_" + idCargo, candidatosList,
                (candidato, i) -> {
                    Spinner spinner = (Spinner) componentsViews.getViewByTag("otroCandidato_" + idCargo);
                    spinner.setTag(R.string.id_candidato, candidato.getIdCandidato());
                });
        otroCandidato.setVisible(false);
        return otroCandidato;
    }

    private void onShowotroCandidato(boolean hide, int idCargo) {
        View layCandidato = componentsViews.getViewByTag("otroCandidato_" + idCargo);
        if (hide) {
            layCandidato.setVisibility(View.GONE);
        } else {
            layCandidato.setVisibility(View.VISIBLE);
        }
        View txtCand = componentsViews.getViewByTag("candLabel_" + idCargo);
        if (hide) {
            txtCand.setVisibility(View.GONE);
        } else {
            txtCand.setVisibility(View.VISIBLE);
        }
        onShowPromovido(hide, idCargo);
    }

    private void onShowPromovido(boolean hide, int idCargo) {
        View checkPromovido = componentsViews.getViewByTag("voto_pro" + idCargo);
        if (hide) {
            checkPromovido.setVisibility(View.VISIBLE);
        } else {
            checkPromovido.setVisibility(View.GONE);
        }
    }

    public void onSelectItem(@NonNull String s, int idCargo) {
        onShowotroCandidato(!s.equals("No"), idCargo);
        onShowPromovido(s.equals("Si"), idCargo);
    }

    public void hideDialog() {
        showPopupProgressSpinner(this, false);
        btnRegistroCiudadano.setEnabled(true);
    }

    public void showDialog() {
        showPopupProgressSpinner(this, true);
        btnRegistroCiudadano.setEnabled(false);
    }

    public static class CandidatosObject {
        private final int idCargo;
        private final String nombre;
        private final boolean promovido;

        public CandidatosObject(int idCargo, String nombre, boolean promovido) {
            this.idCargo = idCargo;
            this.promovido = promovido;
            this.nombre = nombre;
        }

        public int getIdCargo() {
            return idCargo;
        }

        public String getNombre() {
            return nombre;
        }

        public boolean isPromovido() {
            return promovido;
        }
    }
}