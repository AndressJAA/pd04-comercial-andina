package pe.edu.upsjb.comercialandina.config;
import org.springframework.context.annotation.*;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.*;
import io.swagger.v3.oas.models.responses.*;
import org.springdoc.core.customizers.OpenApiCustomizer;
@Configuration
public class OpenApiConfig {
 @Bean OpenAPI api() {
 return new OpenAPI().info(new Info().title("Comercial Andina S.A.C. ? API REST").version("1.0.0")
 .description("Sistema integrado de compras, ventas, inventario y Kardex valorizado. Universidad Privada San Juan Bautista. Arquitectura de Software ? PD04.")
 .contact(new Contact().name("Jacobo Almeyda Andr?s Alberto")))
 .components(new Components().addSecuritySchemes("basicAuth",new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")));
 }
 @Bean OpenApiCustomizer modulos() { return api->api.getPaths().forEach((ruta,item)->item.readOperationsMap().forEach((metodo,op)->{
 String modulo=ruta.startsWith("/api/")?ruta.split("/")[2]:"Sistema";
 op.setTags(java.util.List.of(modulo));
 op.setSummary((metodo==PathItem.HttpMethod.POST?"Registrar y confirmar ":"Consultar ")+modulo);
 op.setDescription("Importes en PEN. Fechas ISO. Las escrituras requieren Authorize con HTTP Basic en producci?n.");
 if(metodo==PathItem.HttpMethod.POST) op.addSecurityItem(new SecurityRequirement().addList("basicAuth"));
 for(String code:java.util.List.of("400","404","409")) op.getResponses().addApiResponse(code,new ApiResponse().description(switch(code){case "400"->"Solicitud inv?lida";case "404"->"Recurso inexistente";default->"Conflicto: duplicado, stock insuficiente o fecha retroactiva";}));
 if(metodo==PathItem.HttpMethod.POST) op.getResponses().addApiResponse("401",new ApiResponse().description("Autenticaci?n requerida en producci?n"));
 })); }
 @Bean OpenApiCustomizer ejemplos() { return api->{
try { if(api.getComponents().getSchemas().containsKey("ProductoRequest")) api.getComponents().getSchemas().get("ProductoRequest").setExample(new com.fasterxml.jackson.databind.ObjectMapper().readTree("{\"codigo\": \"P-001\", \"descripcion\": \"Producto ficticio\", \"unidadMedida\": \"UND\", \"precioVenta\": 20}")); } catch(com.fasterxml.jackson.core.JsonProcessingException e) { throw new IllegalStateException(e); }
try { if(api.getComponents().getSchemas().containsKey("TerceroRequest")) api.getComponents().getSchemas().get("TerceroRequest").setExample(new com.fasterxml.jackson.databind.ObjectMapper().readTree("{\"documento\": \"DEMO-001\", \"nombre\": \"Tercero ficticio\"}")); } catch(com.fasterxml.jackson.core.JsonProcessingException e) { throw new IllegalStateException(e); }
try { if(api.getComponents().getSchemas().containsKey("CompraRequest")) api.getComponents().getSchemas().get("CompraRequest").setExample(new com.fasterxml.jackson.databind.ObjectMapper().readTree("{\"fecha\": \"2026-11-28\", \"proveedorId\": 1, \"detalles\": [{\"productoId\": 1, \"cantidad\": 100, \"costoUnitario\": 10}]}")); } catch(com.fasterxml.jackson.core.JsonProcessingException e) { throw new IllegalStateException(e); }
try { if(api.getComponents().getSchemas().containsKey("VentaRequest")) api.getComponents().getSchemas().get("VentaRequest").setExample(new com.fasterxml.jackson.databind.ObjectMapper().readTree("{\"fecha\": \"2026-11-28\", \"clienteId\": 1, \"detalles\": [{\"productoId\": 1, \"cantidad\": 80, \"precioVenta\": 20}]}")); } catch(com.fasterxml.jackson.core.JsonProcessingException e) { throw new IllegalStateException(e); }
}; }
}
