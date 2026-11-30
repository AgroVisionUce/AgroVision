package ec.uce.agrovision.modules.identity.infrastructure.http.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class PingController {
    @GetMapping({"/api/agricultor/ping", "/api/comerciante/ping", "/api/tecnico/ping"})
    Map<String, String> ping() {
        return Map.of("estado", "ok");
    }
}
