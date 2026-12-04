package com.curso.petshop.loja.api.dto;

import com.curso.petshop.loja.domain.Status;

public record ClienteResponse(Long id, Long pessoaId, String nome, String email,
                              String cpf, String telefone, Status status) { }
