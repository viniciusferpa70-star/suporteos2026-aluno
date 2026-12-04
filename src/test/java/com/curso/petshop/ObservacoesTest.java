package com.curso.petshop;
import com.curso.petshop.domain.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
class ObservacoesTest {
 @Test void rejeitaOrientacoesLongasMesmoForaDaApi(){
  var tutor=new Tutor("Ana","ana@example.com","11999990000");
  var pet=new Pet("Luna",Pet.Especie.CACHORRO,"SRD",tutor);
  assertThrows(IllegalArgumentException.class,()->new Atendimento("TDD",pet,Atendimento.Servico.BANHO,LocalDateTime.now().plusDays(1),new BigDecimal("50.00"),"a".repeat(501)));
 }
}
