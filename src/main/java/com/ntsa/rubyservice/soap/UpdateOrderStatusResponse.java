
package com.ntsa.rubyservice.soap;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.*;


/**
 * &lt;p&gt;Java class for anonymous complex type.
 * 
 * &lt;p&gt;The following schema fragment specifies the expected content contained within this class.
 * 
 * &lt;pre&gt;
 * &amp;lt;complexType&amp;gt;
 *   &amp;lt;complexContent&amp;gt;
 *     &amp;lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&amp;gt;
 *       &amp;lt;sequence&amp;gt;
 *         &amp;lt;element name="UpdateOrderStatusResult" type="{http://schemas.datacontract.org/2004/07/NTSANotificationService}Response" minOccurs="0"/&amp;gt;
 *       &amp;lt;/sequence&amp;gt;
 *     &amp;lt;/restriction&amp;gt;
 *   &amp;lt;/complexContent&amp;gt;
 * &amp;lt;/complexType&amp;gt;
 * &lt;/pre&gt;
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
    "updateOrderStatusResult"
})
@XmlRootElement(name = "UpdateOrderStatusResponse")
public class UpdateOrderStatusResponse {

    @XmlElementRef(name = "UpdateOrderStatusResult", namespace = "http://x-infotech.com/instantIssuing/services/", type = JAXBElement.class, required = false)
    protected JAXBElement<Response> updateOrderStatusResult;

    /**
     * Gets the value of the updateOrderStatusResult property.
     * 
     * @return
     *     possible object is
     *     {@link JAXBElement }{@code <}{@link Response }{@code >}
     *     
     */
    public JAXBElement<Response> getUpdateOrderStatusResult() {
        return updateOrderStatusResult;
    }

    /**
     * Sets the value of the updateOrderStatusResult property.
     * 
     * @param value
     *     allowed object is
     *     {@link JAXBElement }{@code <}{@link Response }{@code >}
     *     
     */
    public void setUpdateOrderStatusResult(JAXBElement<Response> value) {
        this.updateOrderStatusResult = value;
    }

}
