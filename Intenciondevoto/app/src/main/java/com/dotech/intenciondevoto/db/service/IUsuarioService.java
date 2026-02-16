package com.dotech.intenciondevoto.db.service;

import com.dotech.intenciondevoto.db.tables.Usuario;

public interface IUsuarioService extends IDBService<Usuario>{
    Usuario getUser();
}
