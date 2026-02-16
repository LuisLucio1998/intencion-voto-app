package com.dotech.intenciondevoto.db.serviceimpl;

import static com.dotech.intenciondevoto.db.serviceimpl.DBServiceImpl.DATABASE_NAME;
import static com.dotech.intenciondevoto.db.serviceimpl.DBServiceImpl.DB_VERSION;

import android.content.Context;

import com.dotech.intenciondevoto.db.DaoImpl;
import com.dotech.intenciondevoto.db.DbHelper;
import com.dotech.intenciondevoto.db.service.ICatalogosService;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Cargo;
import com.dotech.intenciondevoto.db.tables.Distrito;
import com.dotech.intenciondevoto.db.tables.Estado;
import com.dotech.intenciondevoto.db.tables.Municipio;
import com.dotech.intenciondevoto.db.tables.Parametros;
import com.dotech.intenciondevoto.db.tables.Partido;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;

import java.util.List;

/**
 * Service que integra catalogos, los cuales serian:
 * - ctPartido
 * - ctCandidatos
 * - ctCargo
 * - ctSegmentoCategorias
 * - ctMunicipio
 * - ctEstado
 * - ctParametros
 * - ctDistrito
 */
public class CatalogosServiceImpl implements ICatalogosService {
    private final CargoServiceImpl cargoService;
    private final PartidoServiceImpl partidoService;
    private final CandidatoServiceImpl candidatoService;
    private final SegmentoServiceImpl segmentoService;
    private final MunicipioServiceImpl municipioService;
    private final EstadoServiceImpl estadoService;
    private final ParametrosServiceImpl parametrosService;
    private final DistritoServiceImpl distritoService;

    public CatalogosServiceImpl(Context context) {
        this.partidoService = new PartidoServiceImpl(context);
        this.cargoService = new CargoServiceImpl(context);
        this.candidatoService = new CandidatoServiceImpl(context);
        this.segmentoService = new SegmentoServiceImpl(context);
        this.municipioService = new MunicipioServiceImpl(context);
        this.estadoService = new EstadoServiceImpl(context);
        this.parametrosService = new ParametrosServiceImpl(context);
        this.distritoService = new DistritoServiceImpl(context);
    }

    public CargoServiceImpl getCargoService() {
        return cargoService;
    }

    public PartidoServiceImpl getPartidoService() {
        return partidoService;
    }

    public CandidatoServiceImpl getCandidatoService() {
        return candidatoService;
    }

    public SegmentoServiceImpl getSegmentoService() {
        return segmentoService;
    }

    public MunicipioServiceImpl getMunicipioService() {
        return municipioService;
    }

    public EstadoServiceImpl getEstadoService() {
        return estadoService;
    }

    public ParametrosServiceImpl getParametrosService() {
        return parametrosService;
    }

    public DistritoServiceImpl getDistritoService() {
        return distritoService;
    }

    public void deleteAllCatalogos() {
        partidoService.deleteAll();
        cargoService.deleteAll();
        candidatoService.deleteAll();
        segmentoService.deleteAll();
        municipioService.deleteAll();
        estadoService.deleteAll();
        parametrosService.deleteAll();
        distritoService.deleteAll();
    }
}
