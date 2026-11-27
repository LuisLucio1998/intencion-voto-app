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
import com.dotech.intenciondevoto.models.NetworkResult;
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
                NetworkResult<Usuario> user = request.getUser(usuarioText, password);
                if (user.isSuccess() && user.getData() != null) {
                    Usuario userLogged = user.getData();
                    if (service.add(userLogged) != -1) {
                        active = true;
                        handler.post(() -> {
                            hideDialog();
                            Common.createAlertDialog(this, "Aviso", "Hubo un error al insertar los datos del usuario " + service.getLastErrorDB());
                            view.setEnabled(true);
                        });
                        return;
                    }
                    String syncUser = request.syncDatosUsuario(this, userLogged);
                    if (syncUser != null) {
                        active = true;
                        handler.post(() -> {
                            hideDialog();
                            Common.createAlertDialog(this, "Aviso", "Hubo un error al obtener catalogos: " + syncUser);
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
                    active = true;
                    handler.post(() -> {
                        hideDialog();
                        Common.createAlertDialog(this, "Aviso", user.getError());
                        view.setEnabled(true);
                    });
                }
            });
        });
    }

    public void hideDialog() {
        showPopupProgressSpinner(this, false);
    }

    private void checkUserLogged() {
        if (!checkConnectInternet(this)) {
            Common.createAlertDialog(this, "Aviso", "Se necesita conexión a internet para registrar un usuario");
            return;
        }
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            String resp = request.syncCatalogos(this);
            handler.post(() -> {
                if (resp == null) {
                    Intent intent = new Intent(this, AddUserActivity.class);
                    startActivity(intent);
                } else {
                    Common.createAlertDialog(this, "Aviso", "Hubo un error al sincronizar los catálogos. \n" + resp, (dialogInterface, i) -> finish());
                }
            });
        });
    }
}