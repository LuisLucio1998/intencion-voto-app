package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;

import com.dotech.intenciondevoto.db.DaoImpl;
import com.dotech.intenciondevoto.db.service.IUsuarioService;
import com.dotech.intenciondevoto.db.tables.Usuario;

import java.util.List;

public class UsuarioServiceImpl extends DBServiceImpl<Usuario> implements IUsuarioService {
    private final DaoImpl<Usuario> usuarioDao;

    public UsuarioServiceImpl(Context context) {
        super(context, Usuario.class);
        usuarioDao = daoImpl;
    }

    @Override
    public int add(Usuario usuario) {
        usuarioDao.deleteAll();
        return super.add(usuario);
    }

    @Override
    public Usuario getUser() {
        List<Usuario> us = getAll();
        if (us == null) {
            return null;
        }
        return us.get(0);
    }

    @Override
    public List<Usuario> getAll() {
        List<Usuario> users = usuarioDao.getAll();
        if (users == null || users.isEmpty()) {
            return null;
        }
        return users;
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
