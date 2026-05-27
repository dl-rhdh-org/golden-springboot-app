package com.demo.goldenspringbootapp.web;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

  @GetMapping("/healthz")
  public Map<String, String> healthz() {
    return Map.of("status", "ok");
  }

  @GetMapping("/")
  public Map<String, String> root() {
    return Map.of("message", "Hello from golden-springboot-app");
  }
}
