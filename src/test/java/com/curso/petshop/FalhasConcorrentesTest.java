package com.curso.petshop;
import com.curso.petshop.loja.application.ProtecaoAutenticacaoService;
import com.curso.petshop.loja.repository.*;
import com.curso.petshop.loja.domain.TipoEventoSeguranca;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.util.concurrent.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest @ActiveProfiles("test")
class FalhasConcorrentesTest {
 @Autowired ProtecaoAutenticacaoService service;
 @Autowired ProtecaoAutenticacaoRepository protecoes;
 @Autowired EventoSegurancaRepository eventos;
 @Test void duasFalhasSimultaneasSomamCinco() throws Exception {
  String login="petshop.concorrente."+System.nanoTime();
  for(int i=0;i<3;i++) service.registrarFalha(login,"127.0.0.1");
  long antes=eventos.countByTipo(TipoEventoSeguranca.BLOQUEIO_TEMPORARIO_ATIVADO);
  var inicio=new CountDownLatch(1);
  try(var pool=Executors.newFixedThreadPool(2)){
   Callable<Void> falhar=()->{inicio.await(5,TimeUnit.SECONDS);service.registrarFalha(login,"127.0.0.1");return null;};
   var a=pool.submit(falhar);var b=pool.submit(falhar);inicio.countDown();a.get(10,TimeUnit.SECONDS);b.get(10,TimeUnit.SECONDS);
  }
  String chave=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(login.getBytes(StandardCharsets.UTF_8)));
  assertEquals(5,protecoes.findByChaveLogin(chave).orElseThrow().getFalhasConsecutivas());
  assertEquals(antes+1,eventos.countByTipo(TipoEventoSeguranca.BLOQUEIO_TEMPORARIO_ATIVADO));
 }
}
