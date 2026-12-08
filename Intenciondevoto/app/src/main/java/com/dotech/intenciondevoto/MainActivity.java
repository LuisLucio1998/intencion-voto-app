package com.dotech.intenciondevoto;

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
    // Variable para controlar cuándo ocultar el splash
    private boolean isReady = false;
    public static final int REQUEST_CODE = 100;

    public static final String TAG = MainActivity.class.getName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        androidx.core.splashscreen.SplashScreen splashScreen =
                androidx.core.splashscreen.SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        splashScreen.setKeepOnScreenCondition(() -> !isReady);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            ejecutarLogicaCarga();
        } else { // Si hay que pedir permisos, debemos quitar el splash para mostrar el diálogo
            isReady = true;
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_CODE);
        }
    }

    private void ejecutarLogicaCarga() {
        if (Common.checkConnectInternet(this)) {
            checkUserLogged();
        } else {
            // No hay internet, verificamos si tenemos datos para trabajar offline
            UsuarioServiceImpl service = new UsuarioServiceImpl(this);
            if (service.getUser() != null) {
                isReady = true;
                checkUserData();
            } else {
                isReady = true;
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Sin Conexión")
                        .setMessage("Se requiere internet para la configuración inicial de la aplicación.")
                        .setPositiveButton("Reintentar", (dialog, which) -> {
                            isReady = false;
                            ejecutarLogicaCarga();
                        })
                        .setNegativeButton("Salir", (dialog, which) -> finish())
                        .setCancelable(false)
                        .show();
            }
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


    private void checkUserLogged() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            String msg = request.syncCatalogos(this, true);
            handler.post(() -> {
                if (msg == null) {
                    ParametrosServiceImpl parametrosService = new ParametrosServiceImpl(this);
                    if (!parametrosService.checkAppEnabled()) {
                        isReady = true; // Liberar splash para mostrar error
                        Common.createAlertDialog(this, "Aviso", "App deshabilitada", (d, i) -> finish());
                        return;
                    }
                    checkUserData();
                } else {
                    isReady = true;
                    Common.createAlertDialog(this, "Aviso", "Error de sincronización", (d, i) -> finish());
                }
            });
        });
    }

    private void checkUserData() {
        // Antes de saltar a la otra pantalla, marcamos como listo
        isReady = true;
        UsuarioServiceImpl service = new UsuarioServiceImpl(this);
        Intent intent = (service.getUser() != null)
                ? new Intent(this, MenuPrincipalActivity.class)
                : new Intent(this, LoginActivity.class);

        startActivity(intent);
        finish();
    }

}