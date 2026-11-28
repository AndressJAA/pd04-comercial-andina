package pe.edu.upsjb.comercialandina;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:seguridad","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","APP_ADMIN_USER=docente-prueba","APP_ADMIN_PASSWORD=solo-prueba-no-produccion"})
@AutoConfigureMockMvc @ActiveProfiles("prod")
class SeguridadProdTest {
 @Autowired MockMvc mvc;
 @Test void escriturasProtegidasConsultasPublicas() throws Exception {
 mvc.perform(get("/api/productos")).andExpect(status().isOk());
 mvc.perform(get("/actuator/health")).andExpect(status().isOk());
 mvc.perform(post("/api/productos").contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
 mvc.perform(post("/api/productos").with(httpBasic("docente-prueba","incorrecta")).contentType("application/json").content("{}")).andExpect(status().isUnauthorized());
 mvc.perform(post("/api/productos").with(httpBasic("docente-prueba","solo-prueba-no-produccion")).contentType("application/json").content(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(java.util.Map.of("codigo","SEG","descripcion","Demo","unidadMedida","UND","precioVenta",20)))).andExpect(status().isCreated());
 }

 @Test void rechazaEscriturasDeOtroSitio() throws Exception {
 mvc.perform(post("/api/productos").header("Origin","https://otro.example").header("Sec-Fetch-Site","cross-site").with(httpBasic("docente-prueba","solo-prueba-no-produccion")).contentType("application/json").content("{}")).andExpect(status().isForbidden());
 mvc.perform(get("/api/acceso")).andExpect(status().isUnauthorized());
 mvc.perform(get("/api/acceso").with(httpBasic("docente-prueba","solo-prueba-no-produccion"))).andExpect(status().isOk());
 }
}
