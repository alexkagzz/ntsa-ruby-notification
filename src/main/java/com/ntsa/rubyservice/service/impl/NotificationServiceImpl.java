package com.ntsa.rubyservice.service.impl;


import com.ntsa.rubyservice.config.NTSANotificationSoapClient;
import com.ntsa.rubyservice.service.NotificationService;
import com.ntsa.rubyservice.soap.ObjectFactory;
import com.ntsa.rubyservice.soap.Response;
import com.ntsa.rubyservice.soap.UpdateOrderStatus;
import com.ntsa.rubyservice.soap.UpdateOrderStatusResponse;
import com.ntsa.rubyservice.web.dto.UpdateOrderStatusDto;
import com.ntsa.rubyservice.web.dto.UpdateOrderStatusResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.xml.bind.JAXBElement;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NTSANotificationSoapClient soapClient;

    public UpdateOrderStatusResponseDto processUpdateOrderStatus(UpdateOrderStatusDto requestData) {
        log.info("Processing UpdateOrderStatus notification");

        try {
            ObjectFactory factory = new ObjectFactory();
            UpdateOrderStatus request = factory.createUpdateOrderStatus();
            if (requestData.getOrderId() != null) {
                request.setOrderId(factory.createUpdateOrderStatusOrderId(requestData.getOrderId()));
            }
            if (requestData.getStatus() != null) {
                request.setStatus(factory.createUpdateOrderStatusStatus(requestData.getStatus()));
            }
            if (requestData.getCsn() != null) {
                request.setCSN(factory.createUpdateOrderStatusCSN(requestData.getCsn()));
            }
            if (requestData.getCbn() != null) {
                request.setCBN(factory.createUpdateOrderStatusCBN(requestData.getCbn()));
            }
            if (requestData.getMessage() != null) {
                request.setMessage(factory.createUpdateOrderStatusMessage(requestData.getMessage()));
            }

            UpdateOrderStatusResponse soapResponse = soapClient.sendUpdateOrderStatus(request);
            
            // Convert SOAP response to clean DTO
            UpdateOrderStatusResponseDto responseDto = convertToResponseDto(soapResponse);
            
            log.info("Successfully processed UpdateOrderStatus notification: {}", responseDto);
            return responseDto;

        } catch (Exception e) {
            log.error("Error processing UpdateOrderStatus notification", e);
            throw new RuntimeException("Failed to process notification", e);
        }
    }

    private UpdateOrderStatusResponseDto convertToResponseDto(UpdateOrderStatusResponse soapResponse) {
        String code = null;
        String message = null;

        // Extract values from JAXBElement wrappers
        if (soapResponse.getUpdateOrderStatusResult() != null) {
            JAXBElement<Response> resultElement = soapResponse.getUpdateOrderStatusResult();
            Response response = resultElement.getValue();
            
            if (response != null) {
                if (response.getCode() != null && response.getCode().getValue() != null) {
                    code = response.getCode().getValue();
                }
                if (response.getMessage() != null && response.getMessage().getValue() != null) {
                    message = response.getMessage().getValue();
                }
            }
        }

        return new UpdateOrderStatusResponseDto(code, message);
    }
}
