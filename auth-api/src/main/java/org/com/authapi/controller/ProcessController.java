package org.com.authapi.controller;

import lombok.RequiredArgsConstructor;
import org.com.authapi.dto.ProcessRequest;
import org.com.authapi.dto.ProcessResponse;
import org.com.authapi.entity.ProcessingLog;
import org.com.authapi.entity.User;
import org.com.authapi.repository.ProcessingLogRepository;
import org.com.authapi.service.AuthService;
import org.com.authapi.service.DataService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProcessController {
    
    private final DataService dataService;
    private final AuthService authService;
    private final ProcessingLogRepository processingLogRepository;
    
    @PostMapping("/process")
    public ResponseEntity<ProcessResponse> process(@RequestBody ProcessRequest request, 
                                                   Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            User user = authService.getUserByEmail(userEmail);
            
            // Call data-api to transform the text
            ProcessResponse response = dataService.transformText(request);
            
            // Save processing log
            ProcessingLog log = new ProcessingLog();
            log.setUserId(user.getId());
            log.setInputText(request.getText());
            log.setOutputText(response.getResult());
            processingLogRepository.save(log);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
