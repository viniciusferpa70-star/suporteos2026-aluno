package com.curso.petshop.loja.api.mapper;

import com.curso.petshop.loja.api.dto.ItemVendaResponse;
import com.curso.petshop.loja.api.dto.VendaResponse;
import com.curso.petshop.loja.api.dto.VendaResumoResponse;
import com.curso.petshop.loja.domain.ItemVenda;
import com.curso.petshop.loja.domain.Venda;
import org.springframework.stereotype.Component;

@Component
public class VendaMapper {
    public VendaResponse toResponse(Venda venda) {
        return new VendaResponse(venda.getId(), venda.getCliente().getId(), venda.getCliente().getPessoa().getNome(),
                venda.getVendedor().getId(), venda.getVendedor().getPessoa().getNome(), venda.getDataVenda(),
                venda.getStatus(), venda.getItens().stream().map(this::toItemResponse).toList(), venda.calcularTotal());
    }

    public VendaResumoResponse toResumo(Venda venda) {
        return new VendaResumoResponse(venda.getId(), venda.getCliente().getId(),
                venda.getCliente().getPessoa().getNome(), venda.getVendedor().getId(),
                venda.getVendedor().getPessoa().getNome(), venda.getDataVenda(), venda.getStatus());
    }

    private ItemVendaResponse toItemResponse(ItemVenda item) {
        return new ItemVendaResponse(item.getId(), item.getProduto().getId(), item.getProduto().getDescricao(),
                item.getQuantidade(), item.getValorUnitario(), item.calcularSubtotal());
    }
}
