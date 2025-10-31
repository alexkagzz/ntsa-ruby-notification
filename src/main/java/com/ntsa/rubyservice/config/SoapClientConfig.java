package com.ntsa.rubyservice.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class SoapClientConfig {

    @Value("${ntsa.service.url}")
    private String ntsaServiceUrl;

    @Value("${ntsa.service.namespace}")
    private String ntsaServiceNamespace;

    @Value("${ntsa.service.action.updateOrderStatus}")
    private String updateOrderStatusAction;

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(30000);
        return new RestTemplate(factory);
    }

    @Bean
    public NTSANotificationSoapClient ntsaNotificationSoapClient(RestTemplate restTemplate) {
        NTSANotificationSoapClient client = new NTSANotificationSoapClient();
        client.setServiceUrl(ntsaServiceUrl);
        client.setSoapNamespace(ntsaServiceNamespace);
        client.setRestTemplate(restTemplate);
        client.setUpdateOrderStatusAction(updateOrderStatusAction);
        return client;
    }
}
