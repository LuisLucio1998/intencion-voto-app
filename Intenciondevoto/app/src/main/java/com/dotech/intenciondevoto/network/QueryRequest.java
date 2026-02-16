package com.dotech.intenciondevoto.network;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.dotech.intenciondevoto.db.serviceimpl.CargoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.CatalogosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.DistritoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.EstadoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.MunicipioServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ParametrosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.PartidoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.SegmentoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioCandidatosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ViviendaServiceImpl;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Cargo;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.Distrito;
import com.dotech.intenciondevoto.db.tables.Estado;
import com.dotech.intenciondevoto.db.tables.IntencionCiudadano;
import com.dotech.intenciondevoto.db.tables.Municipio;
import com.dotech.intenciondevoto.db.tables.Parametros;
import com.dotech.intenciondevoto.db.tables.Partido;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.db.tables.UsuarioCandidatos;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.utils.Common;

import org.jetbrains.annotations.Contract;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class QueryRequest extends DBPostgresqlConnection {
    private static final String TAG = QueryRequest.class.getName();
    private final DBPostgresqlConnection connection;
    private final Connection conn;
    private String lastError = null;
    public static final String ERR_CONN = "No se pudo conectar con la base de datos, verifique su conexión wifi o de datos móviles";
    // public static final int DIPUTADO_ID = 4;

    private static String stripAccents(String s) {
        /*Salvamos las ñ*/
        s = s.replace('ñ', '\001');
        s = s.replace('Ñ', '\002');
        s = Normalizer.normalize(s, Normalizer.Form.NFD);
        s = s.replaceAll("\\p{InCombiningDiacriticalMarks}", "");
        /*Volvemos las ñ a la cadena*/
        s = s.replace('\001', 'ñ');
        s = s.replace('\002', 'Ñ');

        return s;
    }

    private static java.sql.Timestamp dateToTimeStampSql(Date date) {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        DateFormat df = new SimpleDateFormat(pattern, Locale.getDefault());
        return java.sql.Timestamp.valueOf(df.format(date));
    }


    @Nullable
    private List<UsuarioCandidatos> getUsuarioCandidatos(int id) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return null;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select usuario.*, cand.nombre as \"nombreCandidato\", cargo.descripcion as nombreCargo " +
                    " from \"tbUsuarioCandidatos\" usuario" +
                    " inner join \"ctCandidatos\" cand on usuario.candidatoid = cand.\"idCandidato\"" +
                    " inner join \"ctCargo\" cargo on usuario.idcargo = cargo.id" +
                    " where idusuario = ?");
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            List<UsuarioCandidatos> usuarioCandidatos = UsuarioCandidatos.resulsetToUsuarioCandidatos(resultSet);
            if (usuarioCandidatos == null) {
                lastError = "No se pudo obtener los estados";
                return null;
            }
            return usuarioCandidatos;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return null;
        }
    }

    private boolean syncEstados(EstadoServiceImpl estadoService) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return false;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from ctestado");
            ResultSet resultSet = statement.executeQuery();
            List<Estado> estadoList = Estado.resulsetToEstado(resultSet);
            if (estadoList == null) {
                lastError = "No se pudo obtener los estados";
                return false;
            }
            if (!estadoService.addAll(estadoList)) {
                lastError = "No se pudo agregar los estados a base de datos, revise con el administrador";
                return false;
            }
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    private boolean syncPartidos(PartidoServiceImpl partidoService) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return false;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from \"ctPartido\"");
            ResultSet resultSet = statement.executeQuery();
            List<Partido> partidoList = Partido.resulsetToPartido(resultSet);
            if (partidoList == null) {
                lastError = "No se pudo obtener los partidos";
                return false;
            }
            if (!partidoService.addAll(partidoList)) {
                lastError = "No se pudo agregar los partidos a base de datos, revise con el administrador";
                return false;
            }
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    private boolean syncCargos(CargoServiceImpl cargoService) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return false;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from \"ctCargo\" where \"activo\" = ?");
            statement.setBoolean(1, true);
            ResultSet resultSet = statement.executeQuery();
            List<Cargo> cargoList = Cargo.resulsetToCargo(resultSet);
            if (cargoList == null) {
                lastError = "No se pudo obtener los cargos";
                return false;
            }
            if (!cargoService.addAll(cargoList)) {
                lastError = "No se pudo agregar los cargos a base de datos, revise con el administrador";
                return false;
            }
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    private boolean syncParametros(ParametrosServiceImpl parametrosService) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return false;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from \"ctParametros\"");
            ResultSet resultSet = statement.executeQuery();
            List<Parametros> parametrosList = Parametros.resulsetToParametros(resultSet);
            if (parametrosList == null) {
                lastError = "No se pudo obtener los parametros";
                return false;
            }
            if (!parametrosService.addAll(parametrosList)) {
                lastError = "No se pudo agregar los parametros a base de datos, revise con el administrador";
                return false;
            }
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    private boolean syncSegmentos(SegmentoServiceImpl segmentoService, int year) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return false;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from \"ctSegmentoCategorias\" where year = ?");
            statement.setInt(1, year);
            ResultSet resultSet = statement.executeQuery();
            List<SegmentoCategorias> segmentoCategorias = SegmentoCategorias.resulsetToSegmentoCategorias(resultSet);
            if (segmentoCategorias == null) {
                lastError = "No se pudo obtener los segmentos";
                return false;
            }
            if (!segmentoService.addAll(segmentoCategorias)) {
                lastError = "No se pudo agregar los segmentos a base de datos, revise con el administrador";
                return false;
            }
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    @NonNull
    private static String getCandidatosQuery(List<Integer> list, int year, int idEstado, int idMunicipio, int idDistrito) {
        String query = "select * from \"ctCandidatos\" where year = " + year + " and (case \"idCargo\"";
        if (list.contains(1)) {
            query += " when 1 then \"idEstado\" = " + idEstado;
        }
        if (list.contains(2)) {
            query += " when 2 then \"idEstado\" = " + idEstado + " and \"idMunicipio\" = " + idMunicipio;
        }
        if (list.contains(3)) {
            query += " when 3 then \"idEstado\" = " + idEstado;
        }
        if (list.contains(4)) {
            query += " when 4 then \"idEstado\" = " + idEstado + " and  \"idDistrito\" = " + idDistrito;
        }
        if (list.contains(5)) {
            query += " when 5 then true";
        }
        query += " else false end) order by \"idCandidato\"";
        return query;
    }

    @NonNull
    @Contract(" -> new")
    public static Date getDateTime() {
        return new Date(System.currentTimeMillis());
    }

    public QueryRequest() {
        this.connection = new DBPostgresqlConnection();
        this.conn = connection.conexionBD();
    }

    public boolean isNotConnected() {
        return conn == null;
    }

    public Usuario getUser(String user, String password) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return null;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from \"Usuario\" where telefono = ? and contrasena = ?");
            statement.setString(1, user);
            statement.setString(2, password);
            ResultSet resultSet = statement.executeQuery();
            return Usuario.resulsetToUsuario(resultSet);
        } catch (SQLException e) {
            lastError = e.getMessage();
            return null;
        }
    }

    public boolean createNewUser(Usuario usuario, HashMap<Integer, Integer> candidatosMap) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return false;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("INSERT INTO public.\"Usuario\" (correo, contrasena, " +
                    "nombre, apellido, telefono, role, \"externalId\", coordinadornombre," +
                    "coordinadorapellido, zona, \"estadoId\", \"municipioId\") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, usuario.getCorreo());
            String telefono = usuario.getTelefono();
            statement.setString(2, telefono.substring(telefono.length() - 4));
            statement.setString(3, usuario.getNombre());
            statement.setString(4, usuario.getApellido());
            statement.setString(5, telefono);
            statement.setString(6, "usuarios");
            statement.setString(7, "");
            statement.setString(8, usuario.getCoordinadornombre());
            statement.setString(9, usuario.getCoordinadorapellido());
            statement.setInt(10, usuario.getZona());
            statement.setInt(11, usuario.getEstadoId());
            statement.setInt(12, usuario.getMunicipioId());
            if (statement.executeUpdate() == 0) {
                lastError = "No se pudo agregar este usuario";
                return false;
            }
            ResultSet rs = statement.getGeneratedKeys();
            if (rs.next()) {
                usuario.setId(rs.getInt(1));
            }
            // inserta el usuario detalle
            StringBuilder resultSet = new StringBuilder("INSERT INTO public.\"tbUsuarioCandidatos\" (idusuario, candidatoid, idcargo) values ");
            boolean includeComma = false;
            for (Map.Entry<Integer, Integer> canEntry : candidatosMap.entrySet()) {
                if (canEntry.getValue() != -1) {
                    if (includeComma) {
                        resultSet.append(", ");
                    } else {
                        includeComma = true;
                    }
                    resultSet.append(String.format(Locale.getDefault(), "(%d,%d,%d)", usuario.getId(), canEntry.getValue(), canEntry.getKey()));
                }
            }
            statement = conn.prepareStatement(resultSet.toString());
            if (statement.executeUpdate() == 0) {
                lastError = "No se pudo agregar el detalle de este usuario";
                return false;
            }
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    /**
     * obtiene el ultimo error mostrado, al obtenerlo borra el error para que
     * no cause confusion si se vuelve a consultar
     *
     * @return error
     */
    public String getLastError() {
        String err = lastError;
        lastError = null;
        return err;
    }

    public void cerrarConexion() {
        try {
            connection.closeConnection(conn);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Vivienda addNuevaVivienda(Vivienda vivienda) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return null;
        }
        try {
            String dirConvertida = vivienda.getCalle() + vivienda.getNumero() + vivienda.getColonia() + vivienda.getCodigopostal() + vivienda.getMunicipio() + vivienda.getEstado();
            dirConvertida = stripAccents(dirConvertida.toUpperCase(Locale.getDefault()).replaceAll(" ", ""));
            PreparedStatement statement = conn.prepareStatement("select id from \"Vivienda\" " +
                    "where replace(UPPER(translate(concat(calle,numero,colonia, codigopostal, municipio, estado),'áéíóúÁÉÍÓÚäëïöüÄËÏÖÜ', 'aeiouAEIOUaeiouAEIOU')), ' ','') " +
                    " = ?");
            statement.setString(1, dirConvertida);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.isBeforeFirst()) {
                lastError = "Esta dirección ya fue registrada";
                return null;
            }
            // insertamos si no existia la vivienda
            statement = conn.prepareStatement("INSERT INTO \"Vivienda\" " +
                    "(colonia, calle, numero, codigopostal, \"externalId\", \"usuarioId\", estado, municipio)\n" +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, vivienda.getColonia());
            ;
            statement.setString(2, vivienda.getCalle());
            statement.setString(3, vivienda.getNumero());
            statement.setString(4, vivienda.getCodigopostal());
            statement.setInt(5, vivienda.getExternalId());
            statement.setInt(6, vivienda.getUsuarioId());
            statement.setString(7, vivienda.getEstado());
            statement.setString(8, vivienda.getMunicipio());
            if (statement.executeUpdate() == 0) {
                lastError = "No se pudo agregar la vivienda";
                return null;
            }
            ResultSet rs = statement.getGeneratedKeys();
            if (rs.next()) {
                vivienda.setId(rs.getInt(1));
            }
            return vivienda;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return null;
        }
    }

    public List<Vivienda> getViviendasCiudadanosByUser(int idUsuario, ViviendaServiceImpl viviendaService, CiudadanoServiceImpl ciudadanoService, IntencionCiudadanoServiceImpl intencionCiudadanoService) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return null;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from \"Vivienda\" where \"usuarioId\" = ?");
            statement.setInt(1, idUsuario);
            ResultSet resultSet = statement.executeQuery();
            List<Vivienda> viviendaList = Vivienda.resulsetToVivienda(resultSet);
            ciudadanoService.deleteAll();
            for (Vivienda vivienda : viviendaList) {
                int resp = getCiudadanosByIdVivienda(vivienda.getId(), ciudadanoService);
                if (resp == -1) {
                    return null;
                }
                vivienda.setPersonas(resp);
            }
            if (!viviendaService.addAll(viviendaList, false)) {
                lastError = "No se pudo agregar las viviendas a base de datos, revise con el administrador";
                return null;
            }
            // obtenemos ciudadanointencion
            String ciudadanosArray = ciudadanoService.getIdCiudadanos();
            if (ciudadanosArray != null && !ciudadanosArray.isEmpty()) {
                statement = conn.prepareStatement("select cin.id, cin.\"idCiudadano\", cin.\"idCargo\", cin.\"intencionVoto\", cin.\"idCandidato\",cin.promovido, carg.descripcion \"nombreCargo\",  cand.nombre \"nombreCandidato\" " +
                        " from  \"tbCiudadanoIntencion\" cin " +
                        " inner join \"ctCargo\" carg on carg.id = cin.\"idCargo\"" +
                        " left join \"ctCandidatos\" cand on cand.\"idCandidato\" = cin.\"idCandidato\" " +
                        " where \"idCiudadano\" in (" + ciudadanosArray + ")");
                List<IntencionCiudadano> intencionCiudadanoList = IntencionCiudadano.resulsetToIntencionCiudadano(statement.executeQuery());
                if (!intencionCiudadanoService.addAll(intencionCiudadanoList)) {
                    lastError = "No se pudo agregar la intencion a base de datos, revise con el administrador";
                    return null;
                }
            }
            return viviendaService.getAll();
        } catch (
                SQLException e) {
            lastError = e.getMessage();
            return null;
        }

    }

    public int getCiudadanosByIdVivienda(int idVivienda, CiudadanoServiceImpl ciudadanoService) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return -1;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from \"Ciudadano\" where \"viviendaId\" = ?");
            statement.setInt(1, idVivienda);
            ResultSet resultSet = statement.executeQuery();
            List<Ciudadano> ciudadanoList = Ciudadano.resulsetToCiudadano(resultSet);
            if (ciudadanoList == null) {
                lastError = "No se pudo convertir el cursor de viviendas";
                return -1;
            }
            if (!ciudadanoService.addAll(ciudadanoList, false)) {
                lastError = "No se pudo agregar las viviendas a base de datos, revise con el administrador";
                return -1;
            }
            return ciudadanoList.size();
        } catch (SQLException e) {
            lastError = e.getMessage();
            return -1;
        }
    }

    /**
     * Obtien los siguientes catalogos
     * - Cargo
     * - parametros
     * - segmentos
     * - partido
     * - estado
     *
     * @param context c
     * @return catalogos
     */
    public boolean syncCatalogos(Context context) {
        if (!Common.checkLastSincronizacionCatalogos(context)) {
            Log.d(TAG, "syncCatalogos: ya se sincronizo hace menos de 4 dias");
            return true;
        }
        CatalogosServiceImpl catalogosService = new CatalogosServiceImpl(context);
        if (!syncCargos(catalogosService.getCargoService())) {
            return false;
        }
        if (!syncParametros(catalogosService.getParametrosService())) {
            return false;
        }
        ParametrosServiceImpl parametrosService = catalogosService.getParametrosService();
        int year = parametrosService.getYear();
        if (!syncSegmentos(catalogosService.getSegmentoService(), year)) {
            return false;
        }

        if (!syncPartidos(catalogosService.getPartidoService())) {
            return false;
        }
        if (!syncEstados(catalogosService.getEstadoService())) {
            return false;
        }
        Common.setLastSincronizacionCatalogos(context);
        return true;
    }

    public Distrito getDistrito(int idEstado, int zona) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return null;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from \"ctDistrito\" where numero = ? and idEstado = ?");
            statement.setInt(1, zona);
            statement.setInt(2, idEstado);
            ResultSet resultSet = statement.executeQuery();
            List<Distrito> ciudadanoList = Distrito.resulsetToDistrito(resultSet);
            if (ciudadanoList == null) {
                lastError = "No se pudo convertir el cursor de distritos";
                return null;
            }
            if (ciudadanoList.isEmpty()) {
                lastError = "No existe una zona/distrito registrado con este número en este municipio";
                return null;
            }
            return ciudadanoList.get(0);
        } catch (SQLException e) {
            lastError = e.getMessage();
            return null;
        }
    }

    public boolean getCandidatosByEstado(CatalogosServiceImpl catalogosService, int idEstado, int idMunicipio, int idDistrito, List<Integer> list) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return false;
        }
        try {
            int year = catalogosService.getParametrosService().getYear();
            if (year == -1) {
                lastError = catalogosService.getParametrosService().getLastError();
                return false;
            }

            String query = getCandidatosQuery(list, year, idEstado, idMunicipio, idDistrito);
            PreparedStatement statement = conn.prepareStatement(query);
            ResultSet resCandidatos = statement.executeQuery();
            List<Candidato> candidatoList = Candidato.resulsetToCandidato(resCandidatos);
            if (candidatoList == null) {
                lastError = "No se pudo convertir el cursor de candidatos";
                return false;
            }
            if (!catalogosService.getCandidatoService().addAll(candidatoList)) {
                lastError = "No se pudo agregar los candidatos a base de datos, revise con el administrador";
                return false;
            }
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    public List<Municipio> getMunicipios(int idEstado) {
        PreparedStatement statement;
        try {
            statement = conn.prepareStatement("select * from \"ctMunicipio\" where \"idEstado\" = ?");
            statement.setInt(1, idEstado);
            ResultSet resultSet = statement.executeQuery();
            List<Municipio> municipioList = Municipio.resulsetToMunicipio(resultSet);
            if (municipioList == null) {
                lastError = "No se pudo convertir el cursor de municipios";
                return null;
            }
            return municipioList;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return null;
        }
    }

    public boolean syncDatosUsuario(Context context, @NonNull Usuario user) {
        int idPaso = 0;
        try {
            // obten los municipios del estado
            idPaso = 1;
            CatalogosServiceImpl catalogosService = new CatalogosServiceImpl(context);
            MunicipioServiceImpl municipioService = catalogosService.getMunicipioService();
            if (!municipioService.addAll(getMunicipios(user.getEstadoId()))) {
                lastError = municipioService.getLastError();
                return false;
            }
            idPaso = 2;
            // obten el id de distrito de ctDistrito
            DistritoServiceImpl distrito = catalogosService.getDistritoService();
            if (!distrito.add(getDistrito(user.getEstadoId(), user.getZona()))) {
                lastError = distrito.getLastError();
                return false;
            }
            idPaso = 3;
            // obten los candidatos a los que representara el usuario de tbUsuarioCandidatos
            UsuarioCandidatosServiceImpl usuarioCandidatosService = new UsuarioCandidatosServiceImpl(context);
            if (!usuarioCandidatosService.addAll(getUsuarioCandidatos(user.getId()))) {
                lastError = usuarioCandidatosService.getLastError();
                return false;
            }
            idPaso = 4;
            // obten los candidatos por el estado
            return getCandidatosByEstado(catalogosService, user.getEstadoId(), user.getMunicipioId(),
                    distrito.getAll().get(0).getId(),
                    usuarioCandidatosService.getAll().stream().map(UsuarioCandidatos::getIdcargo).collect(Collectors.toList()));
        } catch (Exception e) {
            lastError = "Hubo un error en sincronizar datos " + idPaso + " err: " + e.getMessage();
        }
        return false;
    }

    public int createRegistroCiudadano(Ciudadano ciudadano, List<IntencionCiudadano> intencionCiudadanoList, CiudadanoServiceImpl ciudadanoService, IntencionCiudadanoServiceImpl intencionCiudadanoService) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return 0;
        }
        int paso = 1;
        try {
            PreparedStatement statement = conn.prepareStatement("INSERT INTO public.\"Ciudadano\" " +
                    " (nombre, apellido, sexo, edad, telefono, correoelectronico, ine, " +
                    " intenciondevoto, latitude, longitude, notas, \"externalId\", \"viviendaId\", fecha) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);", Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, ciudadano.getNombre());
            statement.setString(2, ciudadano.getApellido());
            statement.setString(3, ciudadano.getSexo());
            statement.setString(4, ciudadano.getEdad());
            statement.setString(5, ciudadano.getTelefono());
            statement.setString(6, ciudadano.getCorreoelectronico());
            statement.setString(7, ciudadano.getIne());
            statement.setString(8, ciudadano.getIntenciondevoto());
            statement.setDouble(9, ciudadano.getLatitude());
            statement.setDouble(10, ciudadano.getLongitude());
            statement.setString(11, ciudadano.getNotas());
            statement.setInt(12, ciudadano.getExternalId());
            statement.setInt(13, ciudadano.getViviendaId());
            statement.setTimestamp(14, dateToTimeStampSql(ciudadano.getFecha()));
            if (statement.executeUpdate() == 0) {
                lastError = "No se pudo agregar este ciudadano";
                return paso;
            }
            paso = 2;
            ResultSet rs = statement.getGeneratedKeys();
            int idCiudadano = -1;
            if (rs.next()) {
                idCiudadano = rs.getInt(1);
                ciudadano.setId(idCiudadano);
            }
            // inserta el ciudadano intencion
            StringBuilder resultSet = new StringBuilder("INSERT INTO public.\"tbCiudadanoIntencion\" (\"idCiudadano\", \"idCargo\", \"intencionVoto\", \"idCandidato\",\"promovido\") VALUES");
            String[] separadorValues = new String[intencionCiudadanoList.size()];
            boolean includeComma = false;
            for (int i = 0; i < intencionCiudadanoList.size(); i++) {
                IntencionCiudadano intencion = intencionCiudadanoList.get(i);
                if (includeComma) {
                    resultSet.append(", ");
                } else {
                    includeComma = true;
                }
                intencion.setIdCiudadano(idCiudadano);
                separadorValues[i] = intencion.getIntencionVoto();
                resultSet.append(String.format(Locale.getDefault(), "(%d,%d,?, %d, '%s')", idCiudadano, intencion.getIdCargo(), intencion.getIdCandidato(), intencion.getPromovido()));
            }
            statement = conn.prepareStatement(resultSet.toString(), Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < separadorValues.length; i++) {
                statement.setString((i + 1), separadorValues[i]);
            }
            if (statement.executeUpdate() == 0) {
                lastError = "No se pudo agregar el detalle de este usuario";
                return paso;
            }
            paso = 3;
            ResultSet resultSet1s = statement.getGeneratedKeys();
            for (int i = 0; i < intencionCiudadanoList.size(); i++) {
                if (resultSet1s.next()) {
                    int intencionId = resultSet1s.getInt(1);
                    intencionCiudadanoList.get(i).setId(intencionId);
                } else {
                    break;
                }
            }
            if (!ciudadanoService.add(ciudadano)) {
                lastError = "No se pudo insertar el ciudadano a la base de datos local";
                return paso;
            }
            paso = 4;
            if (!intencionCiudadanoService.addAll(intencionCiudadanoList, false)) {
                lastError = "No se pudo insertar la intencion del ciudadano a la base de datos local, e: " + intencionCiudadanoService.getLastError();
                return paso;
            }
            return -1;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return 6;
        }
    }

    public boolean actualizarIntencionesVoto(int idCiudadano, int idCargo, int idCandidato, boolean promovido) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return false;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("update \"tbCiudadanoIntencion\" set \"intencionVoto\" = 'Si', \"idCandidato\" = ?, promovido = ?" +
                    "where \"idCiudadano\" = ? and \"idCargo\" = ?");
            statement.setInt(1, idCandidato);
            statement.setString(2, promovido ? "Si": "No");
            statement.setInt(3, idCiudadano);
            statement.setInt(4, idCargo);
            if (statement.executeUpdate() == 0) {
                lastError = "No se pudo actualizar la intencion";
                return false;
            }
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }
}
