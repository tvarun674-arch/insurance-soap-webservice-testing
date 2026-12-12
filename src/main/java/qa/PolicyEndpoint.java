package qa;
import org.springframework.ws.server.endpoint.annotation.*;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilderFactory;
@Endpoint
public class PolicyEndpoint {
 static final String NS="urn:insurance";
 private int id(Element e){return Integer.parseInt(e.getElementsByTagNameNS(NS,"policyId").item(0).getTextContent().trim());}
 private Element response(String name,int id,String status) throws Exception {var d=DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();var root=d.createElementNS(NS,"i:"+name);d.appendChild(root);for(String[] pair:new String[][]{{"policyId",Integer.toString(id)},{"status",status}}){var child=d.createElementNS(NS,"i:"+pair[0]);child.setTextContent(pair[1]);root.appendChild(child);}return root;}
 @PayloadRoot(namespace=NS,localPart="PolicyRequest") @ResponsePayload public Element policy(@RequestPayload Element e)throws Exception {int id=id(e);return response("PolicyResponse",id,id<=20?"ACTIVE":"NOT_FOUND");}
 @PayloadRoot(namespace=NS,localPart="ClaimRequest") @ResponsePayload public Element claim(@RequestPayload Element e)throws Exception {int id=id(e);int amount=Integer.parseInt(e.getElementsByTagNameNS(NS,"amount").item(0).getTextContent().trim());return response("ClaimResponse",id,id>20?"NOT_FOUND":amount<=10000?"APPROVED":"REJECTED");}
}