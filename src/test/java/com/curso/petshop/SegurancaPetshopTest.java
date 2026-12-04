package com.curso.petshop;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class SegurancaPetshopTest {
 @Autowired MockMvc mvc;
 @Autowired org.springframework.web.context.WebApplicationContext context;
 @org.junit.jupiter.api.BeforeEach void configurar(){
  mvc=org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context)
   .apply(org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity()).build();
 }
 @Test void anonimoNaoConsultaPets() throws Exception {mvc.perform(get("/api/pets")).andExpect(status().isUnauthorized());}
 @Test @WithMockUser(roles="OPERADOR") void operadorConsultaPets() throws Exception {mvc.perform(get("/api/pets")).andExpect(status().isOk());}
 @Test @WithMockUser(roles="ADMINISTRADOR") void administradorConsultaAtendimentos() throws Exception {mvc.perform(get("/api/atendimentos")).andExpect(status().isOk());}
 @Test @WithMockUser(roles="OPERADOR") void operadorNaoLeAuditoria() throws Exception {mvc.perform(get("/api/auditoria-seguranca")).andExpect(status().isForbidden());}
}
