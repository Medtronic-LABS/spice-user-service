package com.mdtlabs.coreplatform.authservice.controller;

import java.text.ParseException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mdtlabs.coreplatform.authservice.authenticationserver.AuthenticationValidation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;

@RestController
@RequestMapping
public class AuthenticationController {

    @Autowired
    private AuthenticationValidation authenticationValidation;
    
    @PostMapping("/authenticate")
    public ContextsDTO authenticateToken(@RequestBody String token) throws JsonProcessingException, ParseException {
        return authenticationValidation.validateAspect(token);
    }
}
