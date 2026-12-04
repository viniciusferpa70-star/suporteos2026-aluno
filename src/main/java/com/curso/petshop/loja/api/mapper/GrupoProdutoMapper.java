package com.curso.petshop.loja.api.mapper;

import com.curso.petshop.loja.api.dto.GrupoProdutoResponse;
import com.curso.petshop.loja.domain.GrupoProduto;
import org.springframework.stereotype.Component;

@Component
public class GrupoProdutoMapper {

    public GrupoProdutoResponse toResponse(GrupoProduto grupo) {
        return new GrupoProdutoResponse(
                grupo.getId(),
                grupo.getNome(),
                grupo.getStatus());
    }
}
