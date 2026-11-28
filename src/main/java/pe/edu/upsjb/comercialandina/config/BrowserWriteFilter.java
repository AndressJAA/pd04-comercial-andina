package pe.edu.upsjb.comercialandina.config;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URI;
import java.util.Set;
import org.springframework.web.filter.OncePerRequestFilter;
/** No CORS. Reject cross-site browser writes, including cached Basic authentication.
 * JSON-only API clients without browser Origin metadata remain supported.
 */
public class BrowserWriteFilter extends OncePerRequestFilter {
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
 if(!Set.of("GET","HEAD","OPTIONS").contains(request.getMethod())) {
  String site=request.getHeader("Sec-Fetch-Site"),origin=request.getHeader("Origin");
  boolean denied=site!=null&&!site.equals("same-origin")&&!site.equals("none");
  if(origin!=null) { try { URI uri=URI.create(origin);String host=uri.getRawAuthority();denied|=host==null||!host.equalsIgnoreCase(request.getHeader("Host")); } catch(IllegalArgumentException e){denied=true;} }
  if(denied){response.setStatus(403);response.setContentType("application/json");new com.fasterxml.jackson.databind.ObjectMapper().writeValue(response.getWriter(),java.util.Map.of("mensaje","Escritura desde otro origen rechazada"));return;}
 }
 chain.doFilter(request,response);
 }
}
