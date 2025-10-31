package com.ntsa.rubyservice.config;

import com.ntsa.rubyservice.soap.UpdateOrderStatus;
import com.ntsa.rubyservice.soap.UpdateOrderStatusResponse;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.StringWriter;

public class NTSANotificationSoapClient {

    private static final Logger log = LoggerFactory.getLogger(NTSANotificationSoapClient.class);
    private static final String SOAP_ENV_NS = "http://schemas.xmlsoap.org/soap/envelope/";
    
    private RestTemplate restTemplate;
    private String serviceUrl;
    private String soapNamespace;
    private JAXBContext jaxbContext;
    private String updateOrderStatusAction;

    public NTSANotificationSoapClient() {
        try {
            jaxbContext = JAXBContext.newInstance(UpdateOrderStatus.class, UpdateOrderStatusResponse.class);
        } catch (JAXBException e) {
            throw new RuntimeException("Failed to initialize JAXB context", e);
        }
    }

    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void setServiceUrl(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }

    public void setSoapNamespace(String soapNamespace) {
        this.soapNamespace = soapNamespace;
    }

    public void setUpdateOrderStatusAction(String updateOrderStatusAction) {
        this.updateOrderStatusAction = updateOrderStatusAction;
    }

    public UpdateOrderStatusResponse sendUpdateOrderStatus(UpdateOrderStatus request) {
        log.info("Sending UpdateOrderStatus request to: {}", serviceUrl);

        try {
            // Build SOAP envelope
            String soapEnvelope = buildSoapEnvelope(request);
            log.debug("SOAP Request: {}", soapEnvelope);

            // Prepare headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_XML);
            String soapAction = (updateOrderStatusAction != null && !updateOrderStatusAction.isEmpty())
                    ? updateOrderStatusAction
                    : (soapNamespace + "UpdateOrderStatus");
            headers.set("SOAPAction", soapAction);

            // Create request entity
            HttpEntity<String> requestEntity = new HttpEntity<>(soapEnvelope, headers);

            // Send SOAP request
            ResponseEntity<String> response = restTemplate.exchange(
                    serviceUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            log.debug("SOAP Response: {}", response.getBody());

            // Parse SOAP response
            return parseSoapResponse(response.getBody());

        } catch (Exception e) {
            log.error("Error calling SOAP service", e);
            throw new RuntimeException("Failed to send UpdateOrderStatus", e);
        }
    }

    private String buildSoapEnvelope(UpdateOrderStatus request) throws JAXBException, XMLStreamException {
        StringWriter sw = new StringWriter();
        XMLOutputFactory xmlOutputFactory = XMLOutputFactory.newInstance();
        XMLStreamWriter xmlWriter = xmlOutputFactory.createXMLStreamWriter(sw);

        // Start SOAP envelope
        xmlWriter.writeStartDocument("UTF-8", "1.0");
        xmlWriter.writeStartElement("soapenv", "Envelope", SOAP_ENV_NS);
        xmlWriter.writeNamespace("soapenv", SOAP_ENV_NS);
        xmlWriter.writeNamespace("ser", soapNamespace);

        // SOAP Header (empty)
        xmlWriter.writeStartElement(SOAP_ENV_NS, "Header");
        xmlWriter.writeEndElement();

        // SOAP Body
        xmlWriter.writeStartElement(SOAP_ENV_NS, "Body");
        xmlWriter.writeStartElement("ser", "UpdateOrderStatus", soapNamespace);

        // Write each element if present (matching the exact SOAP structure you provided)
        if (request.getOrderId() != null && request.getOrderId().getValue() != null) {
            xmlWriter.writeStartElement("ser", "OrderId", soapNamespace);
            xmlWriter.writeCharacters(request.getOrderId().getValue());
            xmlWriter.writeEndElement();
        }
        if (request.getStatus() != null && request.getStatus().getValue() != null) {
            xmlWriter.writeStartElement("ser", "Status", soapNamespace);
            xmlWriter.writeCharacters(request.getStatus().getValue());
            xmlWriter.writeEndElement();
        }
        if (request.getCSN() != null && request.getCSN().getValue() != null) {
            xmlWriter.writeStartElement("ser", "CSN", soapNamespace);
            xmlWriter.writeCharacters(request.getCSN().getValue());
            xmlWriter.writeEndElement();
        }
        if (request.getCBN() != null && request.getCBN().getValue() != null) {
            xmlWriter.writeStartElement("ser", "CBN", soapNamespace);
            xmlWriter.writeCharacters(request.getCBN().getValue());
            xmlWriter.writeEndElement();
        }
        if (request.getMessage() != null && request.getMessage().getValue() != null) {
            xmlWriter.writeStartElement("ser", "Message", soapNamespace);
            xmlWriter.writeCharacters(request.getMessage().getValue());
            xmlWriter.writeEndElement();
        }

        // Close elements
        xmlWriter.writeEndElement(); // UpdateOrderStatus
        xmlWriter.writeEndElement(); // Body
        xmlWriter.writeEndElement(); // Envelope
        xmlWriter.writeEndDocument();
        xmlWriter.flush();
        xmlWriter.close();

        return sw.toString();
    }

    private UpdateOrderStatusResponse parseSoapResponse(String soapResponse) throws JAXBException {
        try {
            // Extract SOAP body content - handle both soapenv:Body and s:Body prefixes
            int bodyStart = soapResponse.indexOf("<");
            int bodyEnd = -1;
            
            // Try to find body start tag
            if (soapResponse.contains("<soapenv:Body>")) {
                bodyStart = soapResponse.indexOf("<soapenv:Body>") + "<soapenv:Body>".length();
                bodyEnd = soapResponse.indexOf("</soapenv:Body>");
            } else if (soapResponse.contains("<s:Body>")) {
                bodyStart = soapResponse.indexOf("<s:Body>") + "<s:Body>".length();
                bodyEnd = soapResponse.indexOf("</s:Body>");
            } else if (soapResponse.contains("<Body")) {
                // Find the opening Body tag (could be <Body> or <Body xmlns=...>)
                int bodyTagStart = soapResponse.indexOf("<Body");
                bodyStart = soapResponse.indexOf('>', bodyTagStart) + 1;
                bodyEnd = soapResponse.indexOf("</Body>");
            }
            
            if (bodyEnd == -1 || bodyStart <= 0) {
                throw new RuntimeException("Invalid SOAP response format - cannot find Body element");
            }

            String bodyContent = soapResponse.substring(bodyStart, bodyEnd).trim();
            
            // Extract UpdateOrderStatusResponse content - handle with or without prefix
            int responseStart = -1;
            int responseEnd = -1;
            
            // Try to find UpdateOrderStatusResponse with ser: prefix first
            if (bodyContent.contains("<ser:UpdateOrderStatusResponse")) {
                int tagStart = bodyContent.indexOf("<ser:UpdateOrderStatusResponse");
                responseStart = bodyContent.indexOf('>', tagStart) + 1;
                responseEnd = bodyContent.indexOf("</ser:UpdateOrderStatusResponse>");
            } else if (bodyContent.contains("<UpdateOrderStatusResponse")) {
                // Find UpdateOrderStatusResponse without prefix (default namespace)
                int tagStart = bodyContent.indexOf("<UpdateOrderStatusResponse");
                responseStart = bodyContent.indexOf('>', tagStart) + 1;
                responseEnd = bodyContent.indexOf("</UpdateOrderStatusResponse>");
            }
            
            if (responseEnd == -1 || responseStart <= 0) {
                throw new RuntimeException("Invalid SOAP response format - cannot find UpdateOrderStatusResponse element");
            }
            
            String responseContent = bodyContent.substring(responseStart, responseEnd).trim();
            
            // Unmarshal the response - need to preserve namespaces
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
            // Wrap in the element with proper namespace
            String xmlToParse = "<UpdateOrderStatusResponse xmlns=\"http://x-infotech.com/instantIssuing/services/\">" 
                    + responseContent + "</UpdateOrderStatusResponse>";
            
            return (UpdateOrderStatusResponse) unmarshaller.unmarshal(
                    new java.io.StringReader(xmlToParse)
            );
            
        } catch (Exception e) {
            log.error("Failed to parse SOAP response: {}", soapResponse, e);
            throw new RuntimeException("Failed to parse SOAP response", e);
        }
    }
}
