package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.DaoImpl;
import com.dotech.intenciondevoto.db.service.IUsuarioService;
import com.dotech.intenciondevoto.db.tables.Usuario;

import java.sql.SQLException;
import java.util.List;

public class UsuarioServiceImpl extends DBServiceImpl<Usuario> implements IUsuarioService {
    private final DaoImpl<Usuario> usuarioDao;
    public UsuarioServiceImpl(Context context) {
        super(context,Usuario.class);
        usuarioDao = daoImpl;
    }

    @Override
    public boolean add(Usuario usuario) {
        boolean added;
        try {
            usuarioDao.deleteAll();
            added = usuarioDao.insertOrUpdate(usuario);
        } catch (SQLException throwables) {
            this.lasterror = throwables.getMessage() + " : " + usuario.toString();
            Log.d(TAG, "addUser: " + throwables);
            added = false;
        }
        return added;
    }

    @Override
    public Usuario getUser() {
        List<Usuario> us = getAll();
        if(us == null) {
            return null;
        }
        return us.get(0);
    }

    @Override
    public List<Usuario> getAll() {
        List<Usuario> users = usuarioDao.getAll();
        if(users == null || users.isEmpty()) {
            return null;
        }
        return users;
    }

    @Override
    public boolean addAll(List<Usuario> list) {
        return false;
    }

    @Override
    public Usuario getById(int id) {
        return null;
    }

    @Override
    public boolean deleteById(int id) {
        return false;
    }
}
