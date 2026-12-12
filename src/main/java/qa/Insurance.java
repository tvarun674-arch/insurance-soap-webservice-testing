package qa;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.*;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.soap.saaj.SaajSoapMessageFactory;
import org.springframework.ws.soap.SoapVersion;
import org.springframework.ws.config.annotation.*;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.server.endpoint.interceptor.PayloadValidatingInterceptor;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.wsdl.wsdl11.SimpleWsdl11Definition;
import java.util.List;
@SpringBootApplication(nameGenerator = org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator.class)
@EnableWs
public class Insurance extends WsConfigurerAdapter {
 public static void main(String[] args){SpringApplication.run(Insurance.class,args);}
 @Bean ServletRegistrationBean<MessageDispatcherServlet> soap11(org.springframework.context.ApplicationContext ctx){var s=new MessageDispatcherServlet();s.setApplicationContext(ctx);s.setMessageFactoryBeanName("soap11Factory");s.setTransformWsdlLocations(true);return new ServletRegistrationBean<>(s,"/soap11/*");}
 @Bean ServletRegistrationBean<MessageDispatcherServlet> soap12(org.springframework.context.ApplicationContext ctx){var s=new MessageDispatcherServlet();s.setApplicationContext(ctx);s.setMessageFactoryBeanName("soap12Factory");s.setTransformWsdlLocations(true);return new ServletRegistrationBean<>(s,"/soap12/*");}
 @Bean @Primary SaajSoapMessageFactory soap11Factory(){var f=new SaajSoapMessageFactory();f.setSoapVersion(SoapVersion.SOAP_11);return f;}
 @Bean SaajSoapMessageFactory soap12Factory(){var f=new SaajSoapMessageFactory();f.setSoapVersion(SoapVersion.SOAP_12);return f;}
 @Bean(name="insuranceService") SimpleWsdl11Definition wsdl(){return new SimpleWsdl11Definition(new ClassPathResource("insurance.wsdl"));}
 @Bean SimpleXsdSchema schema(){return new SimpleXsdSchema(new ClassPathResource("insurance.xsd"));}
 @Override public void addInterceptors(List<EndpointInterceptor> list){var v=new PayloadValidatingInterceptor();v.setXsdSchema(schema());v.setValidateRequest(true);v.setValidateResponse(true);list.add(v);}
}