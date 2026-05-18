package com.supermercado.simulador.infrastructure.persistence.memory;

import com.supermercado.simulador.application.port.out.UsuarioRepository;
import com.supermercado.simulador.domain.model.Usuario;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryUsuarioRepository implements UsuarioRepository {

    private final ConcurrentMap<String, Usuario> storage = new ConcurrentHashMap<>();

    @Override
    public Usuario save(Usuario usuario) {
        storage.put(usuario.getUsername(), usuario);
        return usuario;
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        return Optional.ofNullable(storage.get(username));
    }
}
