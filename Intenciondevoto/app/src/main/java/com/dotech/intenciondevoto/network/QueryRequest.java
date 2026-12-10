package com.dotech.intenciondevoto.network;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.dotech.intenciondevoto.db.serviceimpl.CatalogosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.DistritoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.MunicipioServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ParametrosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioCandidatosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ViviendaServiceImpl;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Cargo;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.Distrito;
import com.dotech.intenciondevoto.db.tables.Estado;
import com.dotech.intenciondevoto.db.tables.CiudadanoIntencion;
import com.dotech.intenciondevoto.db.tables.Municipio;
import com.dotech.intenciondevoto.db.tables.Parametros;
import com.dotech.intenciondevoto.db.tables.Partido;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.db.tables.UsuarioCandidatos;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.models.CandidatosDto;
import com.dotech.intenciondevoto.models.NetworkResult;
import com.dotech.intenciondevoto.models.SyncDataDTO;
import com.dotech.intenciondevoto.utils.Common;
import com.dotech.intenciondevoto.utils.JsonUtils;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class QueryRequest {
    private static final String TAG = QueryRequest.class.getName();
    // Cambia localhost por 10.0.2.2 si usas el emulador de Android
    //public static String urlBase = "http://10.0.2.2:3000";
    public static final String urlBase = "https://intencion-voto-backend-production.up.railway.app";
    // Tiempos en milisegundos (15 segundos es un estándar balanceado)
    private static final int CONNECT_TIMEOUT = 15000;
    private static final int READ_TIMEOUT = 15000;

    public QueryRequest() {
    }

    /**
     * Extrae el mensaje de error de un JSON devuelto por NestJS.
     * NestJS suele devolver: { "statusCode": 404, "message": "Usuario no encontrado", "error": "Not Found" }
     */
    private String parseNestErrorMessage(String jsonError, String defaultMsg) {
        if (jsonError == null || jsonError.isEmpty()) return defaultMsg;
        try {
            JsonObject errorObj = JsonParser.parseString(jsonError).getAsJsonObject();
            if (errorObj.has("message")) {
                // NestJS puede devolver un string o un array de strings (en validaciones de DTO)
                if (errorObj.get("message").isJsonArray()) {
                    JsonArray messages = errorObj.getAsJsonArray("message");
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < messages.size(); i++) {
                        sb.append(messages.get(i).getAsString());
                        if (i < messages.size() - 1) sb.append(", ");
                    }
                    return sb.toString();
                }
                return errorObj.get("message").getAsString();
            }
        } catch (Exception e) {
            Common.logError(TAG, "Error parseando respuesta de error: " + e.getMessage());
        }
        return defaultMsg;
    }

    @NonNull
    private String readStream(InputStream is) throws Exception {
        if (is == null) return ""; // Agregado para evitar NullPointerException
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        return sb.toString();
    }

    private <T> NetworkResult<T> performPostObjectRequest(String endpoint, @NonNull String jsonBody, Class<T> responseClass) {
        NetworkResult<String> rawResult = performPostRaw(endpoint, jsonBody);
        if (rawResult.isSuccess()) {
            try {
                T data = JsonUtils.fromJson(rawResult.getData(), responseClass);
                return NetworkResult.success(data);
            } catch (Exception e) {
                return NetworkResult.error("Error al parsear JSON: " + e.getMessage(), 500);
            }
        }

        // 4. Si hubo un error (4xx, 5xx), propagamos el error que ya viene procesado por performPostRaw
        return NetworkResult.error(rawResult.getError(), rawResult.getStatusCode());
    }

    private <T> NetworkResult<T> performGetObjectRequest(String endpoint, Class<T> responseClass) {
        NetworkResult<String> rawResult = performGetRaw(endpoint);
        if (rawResult.isSuccess()) {
            try {
                T data = JsonUtils.fromJson(rawResult.getData(), responseClass);
                return NetworkResult.success(data);
            } catch (Exception e) {
                return NetworkResult.error("Error al parsear JSON: " + e.getMessage(), 500);
            }
        }
        return NetworkResult.error(rawResult.getError(), rawResult.getStatusCode());
    }

    private <T> NetworkResult<List<T>> performPostRequest(String endpoint, @NonNull String jsonBody, Class<T> responseClass) {
        HttpURLConnection urlConnection = null;
        try {
            URL url = new URL(urlBase + endpoint);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("POST");
            urlConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            urlConnection.setRequestProperty("Accept", "application/json");
            urlConnection.setConnectTimeout(CONNECT_TIMEOUT);
            urlConnection.setReadTimeout(READ_TIMEOUT);
            urlConnection.setDoOutput(true);
            try (OutputStream os = urlConnection.getOutputStream()) {
                byte[] inputBytes = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(inputBytes, 0, inputBytes.length);
            }
            int responseCode = urlConnection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                String responseBody = readStream(urlConnection.getInputStream());
                List<T> data = JsonUtils.fromJsonList(responseBody, responseClass);
                return NetworkResult.success(data);
            } else {
                String errorBody = "";
                try (InputStream es = urlConnection.getErrorStream()) {
                    if (es != null) errorBody = readStream(es);
                } catch (Exception ignored) {
                }

                String message = parseNestErrorMessage(errorBody, urlConnection.getResponseMessage());
                return NetworkResult.error(message, responseCode);
            }
        } catch (Exception e) {
            return NetworkResult.error("network error: " + e.getMessage(), 500);
        } finally {
            if (urlConnection != null) urlConnection.disconnect();
        }
    }

    private <T> NetworkResult<List<T>> performGetRequest(String endpoint, Class<T> responseClass) {
        HttpURLConnection urlConnection = null;
        try {
            URL url = new URL(urlBase + endpoint);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.setConnectTimeout(CONNECT_TIMEOUT);
            urlConnection.setReadTimeout(READ_TIMEOUT);
            urlConnection.setRequestProperty("Accept", "application/json");

            int responseCode = urlConnection.getResponseCode();
            if (responseCode >= 200 && responseCode < 300) {
                String responseBody = readStream(urlConnection.getInputStream());
                List<T> data = JsonUtils.fromJsonList(responseBody, responseClass);
                return NetworkResult.success(data);
            } else {
                String errorBody = "";
                try (InputStream es = urlConnection.getErrorStream()) {
                    if (es != null) errorBody = readStream(es);
                } catch (Exception ignored) {
                }

                String message = parseNestErrorMessage(errorBody, urlConnection.getResponseMessage());
                return NetworkResult.error(message, responseCode);
            }
        } catch (Exception e) {
            return NetworkResult.error("network error: " + e.getMessage(), 500);
        } finally {
            if (urlConnection != null) urlConnection.disconnect();
        }
    }

    /**
     * Realiza una petición POST y devuelve la respuesta como String puro.
     * Útil para depuración o parseo manual.
     */
    protected NetworkResult<String> performPostRaw(String endpoint, @NonNull String jsonBody) {
        HttpURLConnection urlConnection = null;
        try {
            URL url = new URL(urlBase + endpoint);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("POST");
            urlConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            urlConnection.setRequestProperty("Accept", "application/json");
            urlConnection.setConnectTimeout(CONNECT_TIMEOUT);
            urlConnection.setReadTimeout(READ_TIMEOUT);
            urlConnection.setDoOutput(true);

            try (OutputStream os = urlConnection.getOutputStream()) {
                byte[] inputBytes = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(inputBytes, 0, inputBytes.length);
            }

            int responseCode = urlConnection.getResponseCode();
            if (responseCode >= 200 && responseCode < 300) {
                return NetworkResult.success(readStream(urlConnection.getInputStream()));
            } else {
                String errorBody = "";
                try (InputStream es = urlConnection.getErrorStream()) {
                    if (es != null) errorBody = readStream(es);
                } catch (Exception ignored) {
                }

                String message = parseNestErrorMessage(errorBody, urlConnection.getResponseMessage());
                return NetworkResult.error(message, responseCode);
            }
        } catch (Exception e) {
            return NetworkResult.error("Excepción en POST Raw: " + e.getMessage(), 500);
        } finally {
            if (urlConnection != null) urlConnection.disconnect();
        }
    }

    /**
     * Realiza una petición GET y devuelve el cuerpo de la respuesta como String puro.
     * Útil para obtener JSONs que serán procesados manualmente o por otros métodos genéricos.
     */
    protected NetworkResult<String> performGetRaw(String endpoint) {
        HttpURLConnection urlConnection = null;
        try {
            URL url = new URL(urlBase + endpoint);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.setConnectTimeout(CONNECT_TIMEOUT);
            urlConnection.setReadTimeout(READ_TIMEOUT);
            urlConnection.setRequestProperty("Accept", "application/json");

            int responseCode = urlConnection.getResponseCode();

            // Verificamos si la respuesta está en el rango de éxito (200-299)
            if (responseCode >= 200 && responseCode < 300) {
                String responseBody = readStream(urlConnection.getInputStream());
                return NetworkResult.success(responseBody);
            } else {
                // En caso de error (4xx o 5xx), intentamos leer el ErrorStream para obtener detalle del servidor
                String errorResponse = "";
                try {
                    InputStream es = urlConnection.getErrorStream();
                    if (es != null) {
                        errorResponse = readStream(es);
                    }
                } catch (Exception ignored) {
                }

                String msg = "Error " + responseCode + (errorResponse.isEmpty() ? "" : ": " + errorResponse);
                return NetworkResult.error(msg, responseCode);
            }
        } catch (Exception e) {
            Common.logError(TAG, "Excepción en GET Raw: " + e.getMessage());
            return NetworkResult.error("Excepción de red: " + e.getMessage(), 500);
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    public NetworkResult<List<UsuarioCandidatos>> getUsuarioCandidatos(int id) {
        return performGetRequest("/api/usuarios/usuarios-candidatos?id=" + id, UsuarioCandidatos.class);
    }

    private NetworkResult<List<Estado>> syncEstados() {
        return performGetRequest("/api/catalogos/data/estados", Estado.class);
    }

    private NetworkResult<List<Partido>> syncPartidos() {
        return performGetRequest("/api/catalogos/data/partidos", Partido.class);
    }

    private NetworkResult<List<Cargo>> syncCargos() {
        return performGetRequest("/api/catalogos/data/cargos", Cargo.class);
    }

    private NetworkResult<List<Parametros>> syncParametros() {
        return performGetRequest("/api/catalogos/data/parametros", Parametros.class);
    }

    public NetworkResult<List<SegmentoCategorias>> syncSegmentos(int year) {
        return performGetRequest("/api/catalogos/data/segmentos?id=" + year, SegmentoCategorias.class);
    }

    public NetworkResult<Usuario> getUser(String user, String password) {
        return performPostObjectRequest("/api/usuarios/login", "{\"user\":\"" + user + "\",\"password\":\"" + password + "\"}", Usuario.class);
    }

    public NetworkResult<String> createNewUser(Usuario usuario, HashMap<Integer, Integer> candidatosMap) {
        List<Integer> candidatosIds = new ArrayList<>();
        for (Integer candidatoId : candidatosMap.values()) {
            if (candidatoId != -1) {
                candidatosIds.add(candidatoId);
            }
        }
        Map<String, Object> body = new HashMap<>();
        body.put("correo", usuario.getCorreo());
        body.put("nombre", usuario.getNombre());
        body.put("apellido", usuario.getApellido());
        body.put("telefono", usuario.getTelefono());
        body.put("coordinadornombre", usuario.getCoordinadornombre());
        body.put("coordinadorapellido", usuario.getCoordinadorapellido());
        body.put("distrito", usuario.getDistrito());
        body.put("estadoid", usuario.getEstadoId());
        body.put("municipioid", usuario.getMunicipioId());
        body.put("candidatosIds", candidatosIds);
        String jsonBody = new Gson().toJson(body);
        return performPostRaw("/api/usuarios/create_user", jsonBody);
    }

    public NetworkResult<Vivienda> addNuevaVivienda(Vivienda vivienda) {
        String jsonBody = new Gson().toJson(vivienda);
        NetworkResult<Vivienda> result = performPostObjectRequest("/api/vivienda/create", jsonBody, Vivienda.class);
        if (result.isSuccess()) {
            Vivienda viviendaGuardada = result.getData();
            vivienda.setId(viviendaGuardada.getId());
            return NetworkResult.success(viviendaGuardada);
        } else {
            return NetworkResult.error(result.getError(), result.getStatusCode());
        }
    }

    // Cambiamos el tipo de retorno de List<SyncDataDTO> a solo SyncDataDTO en el perform
    public NetworkResult<List<Vivienda>> getViviendasCiudadanosByUser(int idUsuario,
                                                                      ViviendaServiceImpl viviendaService,
                                                                      CiudadanoServiceImpl ciudadanoService,
                                                                      IntencionCiudadanoServiceImpl intencionService) {

        // Cambiamos performGetRequest para que pida un objeto SyncDataDTO, no una lista de ellos
        NetworkResult<SyncDataDTO> syncDataResult = performGetObjectRequest("/api/vivienda/user_full_data/" + idUsuario, SyncDataDTO.class);
        if (!syncDataResult.isSuccess()) {
            return NetworkResult.error("Error al obtener datos: " + syncDataResult.getError(), syncDataResult.getStatusCode());
        }
        SyncDataDTO syncData = syncDataResult.getData();
        if (syncData == null) {
            return NetworkResult.error("No se encontraron datos de sincronización", 404);
        }
        // Lógica de persistencia local
        try {
            ciudadanoService.deleteAll();
            intencionService.deleteAll();
            // 1. Validar Viviendas
            int vIdx = viviendaService.addAll(syncData.getViviendas(), false);
            if (vIdx != -1) {
                String error = (vIdx == -2) ? viviendaService.getLastErrorDB() : "índice " + vIdx;
                Common.logInfo(TAG, "getViviendasCiudadanosByUser in viviendaService: " + error);
                return NetworkResult.error("Error al guardar viviendas: " + error, 500);
            }
            // 2. Validar Ciudadanos
            int cIdx = ciudadanoService.addAll(syncData.getCiudadanos(), false);
            if (cIdx != -1) {
                String error = (cIdx == -2) ? ciudadanoService.getLastErrorDB() : "índice " + cIdx;
                Common.logInfo(TAG, "getViviendasCiudadanosByUser in ciudadanoService: " + error);
                return NetworkResult.error("Error al guardar ciudadanos: " + error, 500);
            }
            // 3. Validar Intenciones
            int iIdx = intencionService.addAll(syncData.getIntenciones());
            if (iIdx != -1) {
                String error = (iIdx == -2) ? intencionService.getLastErrorDB() : "índice " + iIdx;
                Common.logInfo(TAG, "getViviendasCiudadanosByUser in intencionService: " + error);
                return NetworkResult.error("Error al guardar intenciones: " + error, 500);
            }
            return NetworkResult.success(viviendaService.getAll());
        } catch (Exception e) {
            return NetworkResult.error("Error en base de datos local: " + e.getMessage(), 500);
        }
    }

    public NetworkResult<List<Ciudadano>> getCiudadanosByIdVivienda(int idVivienda) {
        return performGetRequest("/api/ciudadano/by_vivienda?idVivienda=" + idVivienda, Ciudadano.class);
    }

    /**
     * Obtien los siguientes catalogos
     * - Cargo
     * - parametros
     * - segmentos
     * - partido
     * - estado
     *
     * @param context                 contexto de la aplicación
     * @param checkLastSincronizacion si se debe verificar si ya se sincronizo hace menos de 6 horas
     * @return catalogos
     */
    public String syncCatalogos(Context context, boolean checkLastSincronizacion) {
        if (checkLastSincronizacion) {
            if (!Common.checkLastSincronizacionCatalogos(context)) {
                Common.logInfo(TAG, "syncCatalogos: ya se sincronizo hace menos de 6 horas");
                return null; // enviamos null porque ya se sincronizo
            }
        }
        CatalogosServiceImpl catalogosService = new CatalogosServiceImpl(context);
        // cargos
        NetworkResult<List<Cargo>> respCargos = syncCargos();
        if (!respCargos.isSuccess()) {
            return "cargos error: " + respCargos.getError();
        }
        int index = catalogosService.getCargoService().addAll(respCargos.getData());
        if (index != -1) {
            Common.logError(TAG, "syncCatalogos: getCargoService services " + index);
            return "Error al persistir cargos en la base de datos local";
        }
        // parametros
        NetworkResult<List<Parametros>> respParametros = syncParametros();
        if (!respParametros.isSuccess()) {
            return "parametros error: " + respCargos.getError();
        }
        index = catalogosService.getParametrosService().addAll(respParametros.getData());
        if (index != -1) {
            Common.logError(TAG, "syncCatalogos: getParametrosService services " + index);
            return "Error al persistir parametros en la base de datos local";
        }
        // segmentos
        ParametrosServiceImpl parametrosService = catalogosService.getParametrosService();
        int year = parametrosService.getYear();
        NetworkResult<List<SegmentoCategorias>> respSegmentos = syncSegmentos(year);
        if (!respSegmentos.isSuccess()) {
            return "segmentos error: " + respSegmentos.getError();
        }
        index = catalogosService.getSegmentoService().addAll(respSegmentos.getData());
        if (index != -1) {
            Common.logError(TAG, "syncCatalogos: getSegmentoService services " + index);
            return "Error al persistir segmentos en la base de datos local";
        }
        // partidos
        NetworkResult<List<Partido>> respPartidos = syncPartidos();
        if (!respPartidos.isSuccess()) {
            return "partidos error: " + respPartidos.getError();
        }
        index = catalogosService.getPartidoService().addAll(respPartidos.getData());
        if (index != -1) {
            Common.logError(TAG, "syncCatalogos: getPartidoService services " + index);
            return "Error al persistir partidos en la base de datos local";
        }
        // estados
        NetworkResult<List<Estado>> respEstado = syncEstados();
        if (!respEstado.isSuccess()) {
            return "estados error: " + respEstado.getError();
        }
        index = catalogosService.getEstadoService().addAll(respEstado.getData());
        if (index != -1) {
            Common.logError(TAG, "syncCatalogos: getEstadoService services " + index);
            return "Error al persistir estados en la base de datos local";
        }
        Common.setLastSincronizacionCatalogos(context);
        return null; // Éxito
    }

    public NetworkResult<List<Distrito>> getDistrito(int idEstado) {
        // Usamos el path compartido y el query parameter
        return performGetRequest("/api/catalogos/data/distritos?id=" + idEstado, Distrito.class);
    }

    public NetworkResult<List<Candidato>> getCandidatosByEstado(int idEstado, int idMunicipio, int distrito, List<Integer> cargosList) {
        // 2. Convertir lista de cargos a String separado por comas (e.g., "1,2,3")
        String cargosParam = cargosList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        String endpoint = String.format(Locale.getDefault(),
                "/api/catalogos/candidatos_by_estado?idEstado=%d&idMunicipio=%d&distrito=%d&cargos=%s",
                idEstado, idMunicipio, distrito, cargosParam
        );
        return performGetRequest(endpoint, Candidato.class);
    }

    public NetworkResult<List<Municipio>> getMunicipios(int idEstado) {
        return performGetRequest("/api/municipios/by_estado?idestado=" + idEstado, Municipio.class);

    }

    public String syncDatosUsuario(Context context, @NonNull Usuario user) {
        CatalogosServiceImpl catalogosService = new CatalogosServiceImpl(context);
        // obten los municipios del estado
        MunicipioServiceImpl municipioService = catalogosService.getMunicipioService();
        NetworkResult<List<Municipio>> respMunicipios = getMunicipios(user.getEstadoId());
        if (!respMunicipios.isSuccess()) {
            return "municipios error: " + respMunicipios.getError();
        }
        int index = municipioService.addAll(respMunicipios.getData());
        if (index != -1) {
            return "Error al persistir municipios en la base de datos local";
        }
        // distrito
        DistritoServiceImpl distritoService = catalogosService.getDistritoService();
        NetworkResult<List<Distrito>> respDistrito = getDistrito(user.getEstadoId());
        if (!respDistrito.isSuccess()) {
            return "distrito error: " + respMunicipios.getError();
        }
        if (!respDistrito.getData().isEmpty()) {
            if (distritoService.add(respDistrito.getData().get(0)) != -1) {
                return "Error al persistir distrito en la base de datos local";
            }
        }
        // obten los candidatos a los que representara el usuario de tbusuariocandidatos
        UsuarioCandidatosServiceImpl usuarioCandidatosService = new UsuarioCandidatosServiceImpl(context);
        NetworkResult<List<UsuarioCandidatos>> respUsuarioCandidatos = getUsuarioCandidatos(user.getId());
        if (!respUsuarioCandidatos.isSuccess()) {
            return "usuario candidatos error: " + respUsuarioCandidatos.getError();
        }
        index = usuarioCandidatosService.addAll(respUsuarioCandidatos.getData());
        if (index != -1) {
            return "Error al persistir usuariocandidatos en la base de datos local";
        }
        // obten los candidatos por el estado
        NetworkResult<List<Candidato>> candidatosResult = getCandidatosByEstado(user.getEstadoId(), user.getMunicipioId(),
                user.getDistrito(),
                usuarioCandidatosService.getAll().stream().map(UsuarioCandidatos::getIdcargo).collect(Collectors.toList()));
        if (!candidatosResult.isSuccess()) {
            return "candidatos by estado error: " + respUsuarioCandidatos.getError();
        }
        if (candidatosResult.getData().isEmpty()) {
            Log.w(TAG, "No se encontraron candidatos para los criterios especificados.");
            return null; // Es un éxito técnico, aunque la lista esté vacía
        }
        index = catalogosService.getCandidatoService().addAll(candidatosResult.getData());
        if (index != -1) {
            return "Error al persistir candidatos by estado en la base de datos local";
        }
        return null; // Éxito
    }

    public String createRegistroCiudadano(Ciudadano ciudadano, List<CiudadanoIntencion> intenciones,
                                          CiudadanoServiceImpl ciudadanoService,
                                          IntencionCiudadanoServiceImpl intencionService) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ciudadano", ciudadano);
            requestBody.put("intenciones", intenciones);
            String jsonInput = new Gson().toJson(requestBody);
            NetworkResult<String> createRegistroResult = performPostRaw("/api/ciudadano/create_registro", jsonInput);
            if (!createRegistroResult.isSuccess()) {
                Common.logInfo(TAG, "createRegistroCiudadano: " + createRegistroResult.getError());
                return "Hubo un error al crear el registro, revise con el administrador, status code: " + createRegistroResult.getStatusCode();
            }
            // 3. Parsear respuesta (El servidor devuelve el objeto con los IDs generados)
            JsonObject jsonResponse = JsonParser.parseString(createRegistroResult.getData()).getAsJsonObject();
            ciudadano.setId(jsonResponse.get("id").getAsInt());
            if (ciudadanoService.add(ciudadano) != -1) {
                return "Error al insertar ciudadano localmente";
            }
            JsonArray intencionesJson = jsonResponse.getAsJsonArray("intenciones");
            List<CiudadanoIntencion> intencionesActualizadas = JsonUtils.fromJsonList(intencionesJson.toString(), CiudadanoIntencion.class);
            int index = intencionService.addAll(intencionesActualizadas, false);
            if (index != -1) {
                return "Error al insertar intenciones localmente";
            }
            return null; // Éxito según tu lógica original
        } catch (Exception e) {
            return "excepción al crear registro ciudadano: " + e.getMessage();
        }
    }

    public NetworkResult<String> actualizarIntencionesVoto(int idCiudadano, int idCargo, int idCandidato, boolean promovido) {
        Map<String, Object> body = new HashMap<>();
        body.put("idCiudadano", idCiudadano);
        body.put("idCargo", idCargo);
        body.put("idCandidato", idCandidato);
        body.put("promovido", promovido);
        String jsonBody = new Gson().toJson(body);
        NetworkResult<String> result = performPostRaw("/api/ciudadano/actualizar_intencion", jsonBody);
        if (!result.isSuccess()) {
            Common.logInfo(TAG, "actualizarIntencionesVoto: " + result.getError());
        }
        return result;
    }

    public NetworkResult<String> actualizarIntencionesVotoBatch(int idCiudadano, List<CandidatosDto> intenciones) {
        Map<String, Object> body = new HashMap<>();
        body.put("idCiudadano", idCiudadano);
        body.put("intenciones", intenciones);
        String jsonBody = new Gson().toJson(body);
        NetworkResult<String> result = performPostRaw("/api/ciudadano/actualizar_intencion_batch", jsonBody);
        if (!result.isSuccess()) {
            Common.logInfo(TAG, "actualizarIntencionesVotoBatch: " + result.getError());
        }
        return result;
    }

    public NetworkResult<List<Municipio>> getMunicipiosByClave(String clave) {
        return performGetRequest("/api/municipios/by_clave?clave=" + clave, Municipio.class);
    }

    public boolean createMunicipio(String clave, String nombre) {
        NetworkResult<String> result = performPostRaw("/api/municipios/create", "{\"clave\":\"" + clave + "\",\"nombre\":\"" + nombre + "\"}");
        if (!result.isSuccess()) {
            Common.logInfo(TAG, "createMunicipio: " + result.getError());
        }
        return result.isSuccess();
    }

    /**
     * agrega un candidato
     *
     * @param nombre      nombre del candidato
     * @param cargo       cargo que corresponde
     * @param idPartido   id del partido
     * @param claveEstado clave de estado puede ser null si es presidente
     * @param idMunicipio id del municipio, si es 0 es null
     * @param numDistrito numero de distrito, si es 0 es null
     * @return si se asigno
     */
    public String addCandidato(String nombre, int cargo, int idPartido, String claveEstado, int idMunicipio, int numDistrito) {
        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre);
        data.put("idPartido", idPartido);
        data.put("idCargo", cargo);
        data.put("claveEstado", claveEstado);
        data.put("idMunicipio", idMunicipio != 0 ? idMunicipio : null);
        data.put("numDistrito", numDistrito != 0 ? numDistrito : null);
        String jsonBody = new Gson().toJson(data);
        NetworkResult<String> result = performPostRaw("/api/catalogos/candidatos/create", jsonBody);
        if (result.isSuccess()) {
            return null; // Éxito (tu lógica original devuelve null si no hay error)
        } else {
            // Manejo de errores específicos basados en el código HTTP que performPostRequest guarde en lastError
            if (result.getStatusCode() == 409) {
                return "Hubo un error, puede que ya exista un candidato registrado con este mismo partido y cargo";
            }
            return "No se pudo insertar el registro: " + result.getError();
        }
    }

    public NetworkResult<SegmentoCategorias> saveSegmento(String jsonBody) {
        return performPostObjectRequest("/api/catalogos/create_segmento", jsonBody, SegmentoCategorias.class);

    }
}
