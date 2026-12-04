package com.curso.petshop.loja.api.mapper;

import com.curso.petshop.loja.api.dto.ClienteResponse;
import com.curso.petshop.loja.domain.Cliente;
import com.curso.petshop.loja.domain.Pessoa;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {
    public ClienteResponse toResponse(Cliente cliente) {
        Pessoa pessoa = cliente.getPessoa();
        return new ClienteResponse(cliente.getId(), pessoa.getId(), pessoa.getNome(), pessoa.getEmail(),
                pessoa.getCpf(), cliente.getTelefone(), pessoa.getStatus());
    }
}
