package com.curso.petshop.loja.api.dto;

import com.curso.petshop.loja.domain.FuncaoColaborador;
import com.curso.petshop.loja.domain.Status;

import java.time.LocalDate;

public record ColaboradorResponse(Long id, Long pessoaId, String nome, String email,
                                  String cpf, Status status, String matricula,
                                  FuncaoColaborador funcao, LocalDate dataAdmissao) { }
