package com.cashew.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.HEALTH)
public class HealthController {

  @GetMapping
  public ResponseEntity<DataResponse<Map<String, String>>> health() {
    return ResponseEntity.ok(
        DataResponse.of(
            Map.of(
                "status", "UP",
                "message", "Cashew Supply Chain API is running")));
  }
}
