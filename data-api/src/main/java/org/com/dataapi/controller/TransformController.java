package org.com.dataapi.controller;

import lombok.RequiredArgsConstructor;
import org.com.dataapi.dto.TransformRequest;
import org.com.dataapi.dto.TransformResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransformController {
    
    @Value("${internal.token:internal-secret-token}")
    private String internalToken;
    
    @PostMapping("/transform")
    public ResponseEntity<TransformResponse> transform(@RequestBody TransformRequest request,
                                                      @RequestHeader("X-Internal-Token") String token) {
        // Validate internal token
        if (!internalToken.equals(token)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        // Simple transform logic: reverse the text and make it uppercase
        String transformedText = new StringBuilder(request.getText())
                .reverse()
                .toString()
                .toUpperCase();
        
        TransformResponse response = new TransformResponse(transformedText);
        return ResponseEntity.ok(response);
    }
}
