package com.dotech.intenciondevoto.utils;

import static androidx.core.content.ContextCompat.getColor;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.Window;
import android.widget.ProgressBar;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.core.content.ContextCompat;

import com.dotech.intenciondevoto.BuildConfig;
import com.dotech.intenciondevoto.R;
import com.dotech.intenciondevoto.db.serviceimpl.CatalogosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioCandidatosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ViviendaServiceImpl;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class Common {
    private static final int HOURS_SYNC = 6;
    public static boolean DEBUG_APP = BuildConfig.HABILITAR_LOGS;
    private static Dialog progressDialog = null;

    private Common() {
    }

    private static void setLastSincronizacionCatalogos(@NonNull Context context, long timeMillis) {
        SharedPreferences preferences = context.getSharedPreferences(context.getString(R.string.preferences_system), Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putLong(context.getString(R.string.lastSincCatalogs), timeMillis);
        editor.apply();
    }

    private static long getLastSincronizacionCatalogos(@NonNull Context context) {
        SharedPreferences preferences = context.getSharedPreferences(context.getString(R.string.preferences_system), Context.MODE_PRIVATE);
        return preferences.getLong(context.getString(R.string.lastSincCatalogs), 0);

    }

    public static void changeActionBarColor(Activity activity, ActionBar actionBar, @ColorRes int color) {
        if (actionBar != null) {
            int c = ContextCompat.getColor(activity.getApplicationContext(), color);
            actionBar.setBackgroundDrawable(new ColorDrawable(c));
            activity.getWindow().setStatusBarColor(c);
        }
    }


    public static void showPopupProgressSpinner(Context context, @NonNull Boolean isShowing) {
        if (isShowing) {
            progressDialog = new Dialog(context);
            progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            progressDialog.setContentView(R.layout.global_progress_bar);
            progressDialog.setCancelable(false);
            Objects.requireNonNull(progressDialog.getWindow()).setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT));

            ProgressBar progressBar = progressDialog
                    .findViewById(R.id.progressBar2);
            progressBar.getIndeterminateDrawable().setColorFilter(getColor(context, R.color.primaryDark), android.graphics.PorterDuff.Mode.MULTIPLY);
            if (progressDialog != null) {
                progressDialog.show();
            }
        } else {
            if (progressDialog != null) progressDialog.dismiss();
        }
    }

    /**
     * Muestra un mensaje simple
     *
     * @param context c
     * @param title   titulo
     * @param text    texto
     */
    public static void createAlertDialog(Context context, String title, String text) {
        createAlertDialog(context, title, text, (dialogInterface, i) -> {
        });
    }

    public static void createAlertDialog(Context context, String title, String text, DialogInterface.OnClickListener okListener) {
        createAlertDialogBuilder(context, title, text).setPositiveButton("OK", okListener).setCancelable(false).show();
    }

    /**
     * Clase con boton ok para tomar el evento
     *
     * @param context c
     * @param title   titulo
     * @param text    text
     * @return alert
     */

    @NonNull
    public static MaterialAlertDialogBuilder createAlertDialogBuilder(Context context, String title, String text) {
        MaterialAlertDialogBuilder alertDialogBuilder = new MaterialAlertDialogBuilder(context);
        alertDialogBuilder.setTitle(title).setMessage(text).setCancelable(false);
        return alertDialogBuilder;
    }


    /**
     * Verifica si hay conexion a internet
     *
     * @param context
     * @return
     */
    public static boolean checkConnectInternet(@NonNull Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) return false;
        Network activeNetwork = connectivityManager.getActiveNetwork();
        NetworkCapabilities cap = connectivityManager.getNetworkCapabilities(activeNetwork);
        if (cap == null) return false;
        return cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                cap.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
    }

    public static boolean isValidEmail(CharSequence target) {
        return (!TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches());
    }

    public static boolean checkIfNumber(String number) {
        try {
            Integer.parseInt(number);
            return true;
        } catch (NumberFormatException numberFormatException) {
            return false;
        }
    }

    /**
     * agrega la ultima sincronizacion, esta se hara aprox cada 6 horas
     *
     * @param context context
     */
    public static void setLastSincronizacionCatalogos(Context context) {
        setLastSincronizacionCatalogos(context, System.currentTimeMillis() + (3600000 * HOURS_SYNC));
    }

    public static void restartLastSincronizacionCatalogos(Context context) {
        setLastSincronizacionCatalogos(context, 0);
    }

    /**
     * Verifica si ya pasarons los 4 dias de la ultima sincronizacion de catalogos
     *
     * @param context context
     * @return true si ya pasaron los 4 dias
     */
    public static boolean checkLastSincronizacionCatalogos(Context context) {
        return System.currentTimeMillis() > getLastSincronizacionCatalogos(context);
    }

    public static String isAppEnabled(String parametro) {
        String pattern = "dd/MM/yyyy";
        DateFormat format = new SimpleDateFormat(pattern, Locale.getDefault());
        Date date;
        try {
            date = format.parse(parametro);
        } catch (ParseException e) {
            Common.logError("Common", "isAppEnabled: err " + e.getMessage());
            return "err: " + e.getMessage();
        }
        if (date == null) {
            return "fecha obtenida en null";
        }
        if (date.after(new Date(System.currentTimeMillis()))) {
            return null;
        } else {
            return "La app ya no se puede usar";
        }
    }

    public static void deleteAllCredentials(Context context) {
        CatalogosServiceImpl catalogosService = new CatalogosServiceImpl(context);
        catalogosService.deleteAllCatalogos();
        new CiudadanoServiceImpl(context).deleteAll();
        new IntencionCiudadanoServiceImpl(context).deleteAll();
        new UsuarioCandidatosServiceImpl(context).deleteAll();
        new UsuarioServiceImpl(context).deleteAll();
        new ViviendaServiceImpl(context).deleteAll();
        Common.restartLastSincronizacionCatalogos(context);
        GlobalVariables.setUsuario(null);
    }

    public static void logInfo(String tag, String msg) {
        if (DEBUG_APP) {
            Log.i(tag, msg);
        }
    }

    public static void logInfo(String tag, String msg, Exception e) {
        if (DEBUG_APP) {
            Log.i(tag, msg, e);
        }
    }

    public static void logError(String tag, String msg) {
        if (DEBUG_APP) {
            Log.e(tag, msg);
        }
    }

    public static void logError(String tag, String msg, Exception e) {
        if (DEBUG_APP) {
            Log.e(tag, msg, e);
        }
    }
}
