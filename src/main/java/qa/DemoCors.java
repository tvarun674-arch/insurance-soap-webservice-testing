package qa;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.*;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.Map;
@Configuration
public class DemoCors {
 @Bean FilterRegistrationBean<Filter> demoCorsFilter(){
  FilterRegistrationBean<Filter> bean=new FilterRegistrationBean<>();
  bean.setFilter(new Filter(){
   public void doFilter(ServletRequest req,ServletResponse res,FilterChain chain)throws IOException,ServletException{
    var request=(HttpServletRequest)req;var response=(HttpServletResponse)res;
    var origin=request.getHeader("Origin");
    if("https://varun-virtusa-qa-portfolio.vercel.app".equals(origin)){
     response.setHeader("Access-Control-Allow-Origin",origin);
     response.setHeader("Vary","Origin");
     response.setHeader("Access-Control-Allow-Headers","Content-Type, SOAPAction");
     response.setHeader("Access-Control-Allow-Methods","POST, OPTIONS, GET");
    }
    if("OPTIONS".equals(request.getMethod())){response.setStatus(204);return;}
    chain.doFilter(req,res);
   }
  });
  bean.addUrlPatterns("/soap11/*","/soap12/*");
  return bean;
 }
 @RestController static class Health {
  @GetMapping("/health") Map<String,String> health(){return Map.of("status","ok");}
 }
}
