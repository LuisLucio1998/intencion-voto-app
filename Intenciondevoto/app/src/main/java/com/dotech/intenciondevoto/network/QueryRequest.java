package com.dotech.intenciondevoto.network;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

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
import com.dotech.intenciondevoto.db.tables.CiudadanoIntencion;
import com.dotech.intenciondevoto.db.tables.Municipio;
import com.dotech.intenciondevoto.db.tables.Parametros;
import com.dotech.intenciondevoto.db.tables.Partido;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.db.tables.UsuarioCandidatos;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.utils.Common;

import org.jetbrains.annotations.Contract;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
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
            PreparedStatement statement = conn.prepareStatement("select usuario.*, cand.nombre as nombrecandidato, cargo.descripcion as nombrecargo, cand.idcargo " +
                    " from tbusuariocandidatos usuario" +
                    " inner join ctcandidatos cand on usuario.candidatoid = cand.idcandidato" +
                    " inner join ctcargo cargo on cand.idcargo = cargo.id" +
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
            PreparedStatement statement = conn.prepareStatement("select * from ctpartido");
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
            PreparedStatement statement = conn.prepareStatement("select * from ctcargo where activo = ?");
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
            PreparedStatement statement = conn.prepareStatement("select * from ctparametros");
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
            PreparedStatement statement = conn.prepareStatement("select * from ctsegmentocategorias where year = ?");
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

    /**
     * Genera el query para obtener los candidatos que apoya y las otras opciones de candidatos de la region
     *
     * @param cargosList  lista de cargos que se van a encuestar.
     * @param year        anio de la eleccion
     * @param idEstado    id del estado del encuestador
     * @param idMunicipio id del municipio del encuestador
     * @return query para obtener todos los candidatos de la eleccion
     */
    @NonNull
    private static String getCandidatosQuery(List<Integer> cargosList, int year, int idEstado, int idMunicipio, int distrito) {
        String query = "select * from ctcandidatos where year = " + year + " and (case idcargo";
        if (cargosList.contains(1)) { // diputado
            query += " when 1 then idestado = " + idEstado + " and  distrito = " + distrito;
        }
        if (cargosList.contains(2)) { // senador
            query += " when 2 then idestado = " + idEstado;
        }
        if (cargosList.contains(3)) { // alcalde
            query += " when 3 then idestado = " + idEstado + " and idmunicipio = " + idMunicipio;
        }
        if (cargosList.contains(4)) { // gobernador
            query += " when 4 then idestado = " + idEstado;
        }
        if (cargosList.contains(5)) { // presidente
            query += " when 5 then true";
        }
        query += " else false end) order by idcandidato";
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
            PreparedStatement statement = conn.prepareStatement("select * from usuario where telefono = ? and contrasena = ?");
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
            PreparedStatement statement = conn.prepareStatement("INSERT INTO public.usuario (correo, contrasena, " +
                    "nombre, apellido, telefono, role, externalid, coordinadornombre," +
                    "coordinadorapellido, distrito, estadoid, municipioid) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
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
            statement.setInt(10, usuario.getDistrito());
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
            StringBuilder resultSet = new StringBuilder("INSERT INTO public.tbusuariocandidatos (idusuario, candidatoid) values ");
            boolean includeComma = false;
            for (Map.Entry<Integer, Integer> canEntry : candidatosMap.entrySet()) {
                if (canEntry.getValue() != -1) {
                    if (includeComma) {
                        resultSet.append(", ");
                    } else {
                        includeComma = true;
                    }
                    resultSet.append(String.format(Locale.getDefault(), "(%d,%d)", usuario.getId(), canEntry.getValue()));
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
            PreparedStatement statement = conn.prepareStatement("select id from vivienda " +
                    "where replace(UPPER(translate(concat(calle,numero,colonia, codigopostal, municipio, estado),'áéíóúÁÉÍÓÚäëïöüÄËÏÖÜ', 'aeiouAEIOUaeiouAEIOU')), ' ','') " +
                    " = ?");
            statement.setString(1, dirConvertida);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.isBeforeFirst()) {
                lastError = "Esta dirección ya fue registrada";
                return null;
            }
            // insertamos si no existia la vivienda
            statement = conn.prepareStatement("INSERT INTO vivienda " +
                    "(colonia, calle, numero, codigopostal, externalid, usuarioid, estado, municipio)\n" +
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
            PreparedStatement statement = conn.prepareStatement("select * from vivienda where usuarioid = ?");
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
                statement = conn.prepareStatement("select cin.id, cin.idciudadano, cin.idcargo, cin.intencionvoto, cin.idcandidato,cin.promovido, carg.descripcion nombrecargo,  cand.nombre nombrecandidato " +
                        " from  tbciudadanointencion cin " +
                        " inner join ctcargo carg on carg.id = cin.idcargo" +
                        " left join ctcandidatos cand on cand.idcandidato = cin.idcandidato " +
                        " where idciudadano in (" + ciudadanosArray + ")");
                List<CiudadanoIntencion> ciudadanoIntencionList = CiudadanoIntencion.resulsetToIntencionCiudadano(statement.executeQuery());
                if (!intencionCiudadanoService.addAll(ciudadanoIntencionList)) {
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
            PreparedStatement statement = conn.prepareStatement("select * from tbciudadano where viviendaid = ?");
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
            Log.d(TAG, "syncCatalogos: ya se sincronizo hace menos de 6 horas");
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

    public Distrito getDistrito(int idEstado) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return null;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("select * from ctdistrito where idestado = ?");
            statement.setInt(1, idEstado);
            ResultSet resultSet = statement.executeQuery();
            List<Distrito> ciudadanoList = Distrito.resulsetToDistrito(resultSet);
            if (ciudadanoList == null) {
                lastError = "No se pudo convertir el cursor de distritos";
                return null;
            }
            if (ciudadanoList.isEmpty()) {
                lastError = "No existe una distrito registrado con este número en este municipio";
                return null;
            }
            return ciudadanoList.get(0);
        } catch (SQLException e) {
            lastError = e.getMessage();
            return null;
        }
    }

    public boolean getCandidatosByEstado(CatalogosServiceImpl catalogosService, int idEstado, int idMunicipio, int distrito, List<Integer> cargosList) {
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

            String query = getCandidatosQuery(cargosList, year, idEstado, idMunicipio, distrito);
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
            statement = conn.prepareStatement("select * from ctmunicipio where idestado = ?");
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
            // obten los datos de distrito correspondientes a tu estado
            DistritoServiceImpl distrito = catalogosService.getDistritoService();
            if (!distrito.add(getDistrito(user.getEstadoId()))) {
                lastError = distrito.getLastError();
                return false;
            }
            idPaso = 3;
            // obten los candidatos a los que representara el usuario de tbusuariocandidatos
            UsuarioCandidatosServiceImpl usuarioCandidatosService = new UsuarioCandidatosServiceImpl(context);
            if (!usuarioCandidatosService.addAll(getUsuarioCandidatos(user.getId()))) {
                lastError = usuarioCandidatosService.getLastError();
                return false;
            }
            idPaso = 4;
            // obten los candidatos por el estado
            return getCandidatosByEstado(catalogosService, user.getEstadoId(), user.getMunicipioId(),
                    user.getDistrito(),
                    usuarioCandidatosService.getAll().stream().map(UsuarioCandidatos::getIdcargo).collect(Collectors.toList()));
        } catch (Exception e) {
            lastError = "Hubo un error en sincronizar datos " + idPaso + " err: " + e.getMessage();
        }
        return false;
    }

    public int createRegistroCiudadano(Ciudadano ciudadano, List<CiudadanoIntencion> ciudadanoIntencionList, CiudadanoServiceImpl ciudadanoService, IntencionCiudadanoServiceImpl intencionCiudadanoService) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return 0;
        }
        int paso = 1;
        try {
            PreparedStatement statement = conn.prepareStatement("INSERT INTO public.tbciudadano " +
                    " (nombre, apellido, sexo, edad, telefono, correoelectronico, ine, " +
                    " latitude, longitude, notas, externalid, viviendaid, fecha) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?); ", Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, ciudadano.getNombre());
            statement.setString(2, ciudadano.getApellido());
            statement.setString(3, ciudadano.getSexo());
            statement.setInt(4, ciudadano.getEdad());
            statement.setString(5, ciudadano.getTelefono());
            statement.setString(6, ciudadano.getCorreoelectronico());
            statement.setString(7, ciudadano.getIne());
            statement.setDouble(8, ciudadano.getLatitude());
            statement.setDouble(9, ciudadano.getLongitude());
            statement.setString(10, ciudadano.getNotas());
            statement.setInt(11, ciudadano.getExternalId());
            statement.setInt(12, ciudadano.getViviendaId());
            statement.setTimestamp(13, dateToTimeStampSql(ciudadano.getFecha()));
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
            StringBuilder resultSet = new StringBuilder("INSERT INTO public.tbciudadanointencion (idciudadano, idcargo, intencionvoto, idcandidato,promovido) VALUES");
            String[] separadorValues = new String[ciudadanoIntencionList.size()];
            boolean includeComma = false;
            for (int i = 0; i < ciudadanoIntencionList.size(); i++) {
                CiudadanoIntencion intencion = ciudadanoIntencionList.get(i);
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
            for (int i = 0; i < ciudadanoIntencionList.size(); i++) {
                if (resultSet1s.next()) {
                    int intencionId = resultSet1s.getInt(1);
                    ciudadanoIntencionList.get(i).setId(intencionId);
                } else {
                    break;
                }
            }
            if (!ciudadanoService.add(ciudadano)) {
                lastError = "No se pudo insertar el ciudadano a la base de datos local";
                return paso;
            }
            paso = 4;
            if (!intencionCiudadanoService.addAll(ciudadanoIntencionList, false)) {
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
            PreparedStatement statement = conn.prepareStatement("update tbciudadanointencion set intencionvoto = 'Si', idcandidato = ?, promovido = ? " +
                    "where idciudadano = ? and idcargo = ?");
            statement.setInt(1, idCandidato);
            statement.setString(2, promovido ? "Si" : "No");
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

    public List<Municipio> getMunicipiosByClave(String clave) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return null;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("SELECT m.id, m.idestado, m.nombre FROM ctmunicipio m INNER JOIN ctestado e ON e.id = m.idestado WHERE e.clave = ? ORDER BY m.nombre ASC");
            statement.setString(1, clave);
            ResultSet resultSet = statement.executeQuery();
            return Municipio.resulsetToMunicipio(resultSet);
        } catch (SQLException e) {
            lastError = e.getMessage();
            return null;
        }
    }

    public boolean createMunicipio(String clave, String nombre) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return false;
        }
        try {
            PreparedStatement statement = conn.prepareStatement("INSERT INTO ctmunicipio (idestado, nombre) SELECT e.id, ? FROM ctestado e WHERE e.clave = ? ON CONFLICT DO NOTHING");
            statement.setString(1, nombre.trim());
            statement.setString(2, clave);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            lastError = e.getMessage();
            return false;
        }
    }

    /**
     * agrega un candidato
     * @param context context
     * @param nombre nombre del candidato
     * @param cargo cargo que corresponde
     * @param idPartido id del partido
     * @param claveEstado clave de estado puede ser null si es presidente
     * @param idMunicipio id del municipio, si es 0 es null
     * @param numDistrito numero de distrito, si es 0 es null
     * @return si se asigno
     */
    public String addCandidato(Context context, String nombre, int cargo, int idPartido, String claveEstado, int idMunicipio, int numDistrito) {
        if (isNotConnected()) {
            lastError = ERR_CONN;
            return "Sin conexión a internet";
        }
        try {
            PreparedStatement statement = conn.prepareStatement("INSERT INTO public.ctcandidatos " +
                    "(year, nombre, idpartido, idmunicipio, idestado, idcargo, distrito) " +
                    "VALUES (?, ?, ?, ?, (SELECT id FROM public.ctestado WHERE clave = ?) , ?, ?)");
            CatalogosServiceImpl catalogosService = new CatalogosServiceImpl(context);
            ParametrosServiceImpl parametrosService = catalogosService.getParametrosService();
            int year = parametrosService.getYear();
            statement.setInt(1, year);
            statement.setString(2, nombre);
            statement.setInt(3, idPartido);
            if(idMunicipio != 0) {
                statement.setInt(4, idMunicipio);
            } else {
                statement.setNull(4, java.sql.Types.INTEGER);
            }
            statement.setString(5, claveEstado);
            statement.setInt(6, cargo);
            if(numDistrito != 0) {
                statement.setInt(7, numDistrito);
            } else {
                statement.setNull(7, java.sql.Types.INTEGER);
            }
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            lastError = e.getMessage();
            if(lastError != null && lastError.contains("duplicate key")) {
                return "Hubo un error, puede que ya exista un candidato registrado de este partido";
            }
            return "No se pudo insertar el registro: " + lastError;
        }
    }
}
