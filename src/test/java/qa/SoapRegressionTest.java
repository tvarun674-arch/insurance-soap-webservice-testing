package qa;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.*;
import java.io.StringReader;
import javax.xml.xpath.XPathFactory;
import org.xml.sax.InputSource;
import java.util.stream.*;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class SoapRegressionTest {
 @LocalServerPort int port;
 static Stream<Arguments> cases(){return IntStream.of(11,12).boxed().flatMap(v->Stream.concat(IntStream.rangeClosed(1,24).mapToObj(i->Arguments.of(v,"Policy",i,0,i<=20?"ACTIVE":"NOT_FOUND")),IntStream.rangeClosed(1,20).mapToObj(i->Arguments.of(v,"Claim",i,i%2==0?10000:10001,i%2==0?"APPROVED":"REJECTED"))));}
 HttpResponse<String> send(int v,String payload)throws Exception{String ns=v==11?"http://schemas.xmlsoap.org/soap/envelope/":"http://www.w3.org/2003/05/soap-envelope";String xml="<s:Envelope xmlns:s='"+ns+"'><s:Body>"+payload+"</s:Body></s:Envelope>";return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/soap"+v+"/")).header("Content-Type",v==11?"text/xml":"application/soap+xml").POST(HttpRequest.BodyPublishers.ofString(xml)).build(),HttpResponse.BodyHandlers.ofString());}
 String xpath(String xml,String expr)throws Exception{return XPathFactory.newInstance().newXPath().evaluate(expr,new InputSource(new StringReader(xml)));}
 @ParameterizedTest @MethodSource("cases") void regression(int v,String op,int id,int amount,String expected)throws Exception{var res=send(v,"<i:"+op+"Request xmlns:i='urn:insurance'><i:policyId>"+id+"</i:policyId>"+(op.equals("Claim")?"<i:amount>"+amount+"</i:amount>":"")+"</i:"+op+"Request>");assertEquals(200,res.statusCode(),res.body());assertEquals(expected,xpath(res.body(),"//*[local-name()='status']/text()"));assertEquals(""+id,xpath(res.body(),"//*[local-name()='policyId']/text()"));}
 @ParameterizedTest @ValueSource(ints={11,12}) void invalidSchema(int v)throws Exception{var res=send(v,"<i:PolicyRequest xmlns:i='urn:insurance'><i:policyId>0</i:policyId></i:PolicyRequest>");assertTrue(res.statusCode()>=400,res.body());assertEquals("Fault",xpath(res.body(),"local-name(//*[local-name()='Fault'])"));}
}