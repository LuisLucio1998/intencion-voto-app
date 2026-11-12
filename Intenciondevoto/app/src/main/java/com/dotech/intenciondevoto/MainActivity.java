package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.checkConnectInternet;
import static com.dotech.intenciondevoto.utils.Common.deleteAllCredentials;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.dotech.intenciondevoto.db.serviceimpl.ParametrosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioServiceImpl;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.utils.Common;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    public static final int REQUEST_CODE = 100;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            if (checkConnectInternet(this)) {
                new Handler().postDelayed(this::checkUserLogged, 1000);
            } else {
                checkUserData();
            }
        } else {
            requestPermissions(new String[]{
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_CODE) {
            if (grantResults.length == 2 && grantResults[0] == PackageManager.PERMISSION_GRANTED
                    && grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                new Handler().postDelayed(this::checkUserLogged, 1000);
            } else {
                MaterialAlertDialogBuilder builder = Common.createAlertDialogBuilder(this, "Aviso",
                        "Debe aceptar todos los permisos para usar la aplicación, si no se los ha pedido la aplicación, porfavor agregue los permisos manualmente");
                builder.setCancelable(false).setPositiveButton("OK", (dialogInterface, i) -> finish()).show();
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    String err = null;

    private void checkUserLogged() {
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
                handler.post(() -> {
                    MaterialAlertDialogBuilder builder = Common.createAlertDialogBuilder(this, "Aviso", err);
                    builder.setCancelable(false).setPositiveButton("OK", (dialogInterface, i) -> finish()).show();
                });
                request.cerrarConexion();
            } else {
                boolean success = request.syncCatalogos(this);
                request.cerrarConexion();
                handler.post(() -> {
                    if (success) {
                        ParametrosServiceImpl parametrosService = new ParametrosServiceImpl(this);
                        if(!parametrosService.checkAppEnabled()) {
                            deleteAllCredentials(this);
                            Common.createAlertDialog(this, "Aviso", "La app ya no se puede usar: " + parametrosService.getLastError(), (dialogInterface, i) -> {
                                finish();
                            });
                            return;
                        }
                        checkUserData();
                     } else {
                        Common.createAlertDialog(this, "Aviso", "Hubo un error al sincronizar los catálogos: " + request.getLastError(), (dialogInterface, i) -> {
                            finish();
                        });
                    }
                });
            }
        });
    }

    private void checkUserData() {
        UsuarioServiceImpl service = new UsuarioServiceImpl(this);
        if (service.getUser() != null) {
            startActivity(new Intent(this, MenuPrincipalActivity.class));
        } else {
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
    }

}