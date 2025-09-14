package org.com.authapi.service;

import lombok.RequiredArgsConstructor;
import org.com.authapi.dto.ProcessRequest;
import org.com.authapi.dto.ProcessResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class DataService {
    
    private final RestTemplate restTemplate;
    
    @Value("${data.api.url:http://data-api:8081}")
    private String dataApiUrl;
    
    @Value("${internal.token:internal-secret-token}")
    private String internalToken;
    
    public ProcessResponse transformText(ProcessRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Token", internalToken);
        headers.set("Content-Type", "application/json");
        
        HttpEntity<ProcessRequest> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<ProcessResponse> response = restTemplate.exchange(
                dataApiUrl + "/api/transform",
                HttpMethod.POST,
                entity,
                ProcessResponse.class
        );
        
        return response.getBody();
    }
}
