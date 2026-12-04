package com.curso.petshop.loja.api.dto;

import com.curso.petshop.loja.domain.StatusContaAcesso;
import jakarta.validation.constraints.NotNull;

public record StatusContaAcessoRequest(
        @NotNull(message = "Status é obrigatório")
        StatusContaAcesso status) {
}
