package com.supermercado.simulador.application.port.out;

import com.supermercado.simulador.domain.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository {

    Usuario save(Usuario usuario);

    Optional<Usuario> findByUsername(String username);
}
