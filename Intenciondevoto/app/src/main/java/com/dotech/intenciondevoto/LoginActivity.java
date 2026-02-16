package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.checkConnectInternet;
import static com.dotech.intenciondevoto.utils.Common.showPopupProgressSpinner;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dotech.intenciondevoto.db.serviceimpl.UsuarioServiceImpl;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.utils.Common;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class LoginActivity extends AppCompatActivity {
    TextInputLayout layUsuario;
    TextInputLayout layPassword;
    EditText editUsuario;
    EditText editPassword;
    private boolean active = true;
    UsuarioServiceImpl service;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Objects.requireNonNull(getSupportActionBar()).setTitle("Iniciar Sesión");
        service = new UsuarioServiceImpl(this);
        service.deleteAll(); // borramos el usuario en caso de haber
        TextView txtRegistrarUsuario = findViewById(R.id.txtRegistrarUsuario);
        TextView txtVersion = findViewById(R.id.txtVersion);
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            txtVersion.setText(getString(R.string.version, pInfo.versionName, pInfo.versionCode));
        } catch (PackageManager.NameNotFoundException e) {
            Toast.makeText(this, "Error " + e.getMessage(), Toast.LENGTH_LONG).show();
            txtVersion.setText(getString(R.string.version, "N/A", -1));

        }
        SpannableString content = new SpannableString(getString(R.string.create_user));
        content.setSpan(new UnderlineSpan(), 0, content.length(), 0);
        layUsuario = findViewById(R.id.layUsuario);
        layPassword = findViewById(R.id.layPassword);
        editUsuario = layUsuario.getEditText();
        editPassword = layPassword.getEditText();
        txtRegistrarUsuario.setText(content);
        txtRegistrarUsuario.setOnClickListener(view -> {
            checkUserLogged();
        });
        Button btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(view -> {
            if (!active) {
                return;
            }
            active = false;
            layUsuario.setError(null);
            layPassword.setError(null);
            String usuarioText = editUsuario.getText().toString();
            String password = editPassword.getText().toString();
            if (usuarioText.isEmpty()) {
                layUsuario.setError("Ingrese el usuario");
                active = true;
                return;
            }
            if (password.isEmpty()) {
                layPassword.setError("Ingrese la contraseña");
                active = true;
                return;
            }
            view.setEnabled(false);
            showPopupProgressSpinner(this, true);
            ExecutorService executor = Executors.newSingleThreadExecutor();
            Handler handler = new Handler(Looper.getMainLooper());
            executor.execute(() -> {
                QueryRequest request = new QueryRequest();
                Usuario user = request.getUser(usuarioText, password);
                if (user != null) {
                    if (!service.add(user)) {
                        active = true;
                        handler.post(() -> {
                            hideDialog();
                            Common.createAlertDialog(this, "Aviso", "Hubo un error al insertar los datos del usuario " + service.getLastError());
                            view.setEnabled(true);
                        });
                        return;
                    }
                    boolean isSync = request.syncDatosUsuario(this, user);
                    request.cerrarConexion();
                    if (!isSync) {
                        active = true;
                        handler.post(() -> {
                            hideDialog();
                            Common.createAlertDialog(this, "Aviso", "Hubo un error al obtener catalogos: " + request.getLastError());
                            view.setEnabled(true);
                        });
                        return;
                    }
                    handler.post(() -> {
                        hideDialog();
                        Intent intent = new Intent(this, MenuPrincipalActivity.class);
                        intent.putExtra("loginSync", true);
                        startActivity(intent);
                        finish();
                    });
                } else {
                    request.cerrarConexion();
                    active = true;
                    String err = request.getLastError();
                    handler.post(() -> {
                        hideDialog();
                        Common.createAlertDialog(this, "Aviso", err == null ? "Usuario o contraseña no son válidos" : "Hubo un error en el request " + err);
                        view.setEnabled(true);
                    });
                }
            });
        });
    }

    public void hideDialog() {
        showPopupProgressSpinner(this, false);
    }

    String err = null;

    private void checkUserLogged() {
        if (!checkConnectInternet(this)) {
            Common.createAlertDialog(this, "Aviso", "Se necesita conexión a internet para registrar un usuario");
            return;
        }
        err = null;
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            // primero hacemos un ping a la base de datos desde el celular para ver si hay conexion
            QueryRequest request = new QueryRequest();
            try {
                if (request.isNotConnected()) {
                    err = "Hubo un error al conectar la app con el servidor, intente de nuevo más tarde.";
                }
            } catch (Exception e) {
                err = "Hubo un error al conectar la app con el servidor, intente de nuevo más tarde. Error: " + e.getMessage();
            }
            if (err != null) {
                request.cerrarConexion();
                handler.post(() -> Common.createAlertDialogBuilder(this, "Aviso", err));
            } else {
                boolean success = request.syncCatalogos(this);
                request.cerrarConexion();
                handler.post(() -> {
                    if (success) {
                        Intent intent = new Intent(this, AddUserActivity.class);
                        startActivity(intent);
                    } else {
                        Common.createAlertDialog(this, "Aviso", "Hubo un error al sincronizar los catálogos: " + request.getLastError(), (dialogInterface, i) -> {
                            finish();
                        });
                    }
                });
            }
        });
    }
}