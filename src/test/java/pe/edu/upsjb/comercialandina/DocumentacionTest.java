package pe.edu.upsjb.comercialandina;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class DocumentacionTest {
 @Autowired MockMvc mvc;
 @Test void documentacionPublica() throws Exception {
 mvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
 for(String resource:java.util.List.of("/index.html","/css/app.css","/js/app.js","/js/api.js","/js/catalogs.js","/js/operations.js","/js/warehouse.js","/js/dashboard.js")) mvc.perform(get(resource)).andExpect(status().isOk());
 mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
 mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"));
 mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP")).andExpect(jsonPath("$.components").doesNotExist());
 }
}
