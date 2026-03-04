package com.example.legacy.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/legacy")
public class BalanceController {

    @PostMapping(value = "/balance", produces = MediaType.APPLICATION_XML_VALUE)
    public String getBalance() {
        return "<AccountBalance>" +
               "<Account>12345</Account>" +
               "<Balance>5000.00</Balance>" +
               "<Currency>LKR</Currency>" +
               "</AccountBalance>";
    }
}
