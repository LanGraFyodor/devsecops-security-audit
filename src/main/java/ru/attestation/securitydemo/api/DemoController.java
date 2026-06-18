package ru.attestation.securitydemo.api;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ru.attestation.securitydemo.service.UserSearchService;

@RestController
@RequestMapping("/api")
public class DemoController {

    private final UserSearchService userSearchService;

    public DemoController(UserSearchService userSearchService) {
        this.userSearchService = userSearchService;
    }

    @GetMapping("/hello")
    public Map<String, String> hello() {
        return Map.of("message", "Secure Pipeline Demo");
    }

    @GetMapping("/users")
    public List<Map<String, Object>> users(@RequestParam String name) throws SQLException {
        return userSearchService.findByName(name);
    }

    @GetMapping(value = "/files", produces = MediaType.TEXT_PLAIN_VALUE)
    public String file(@RequestParam String name) throws IOException {
        Path dataDirectory = Path.of("data").toAbsolutePath().normalize();
        Path requestedFile = dataDirectory.resolve(name).normalize();
        if (!requestedFile.startsWith(dataDirectory) || !Files.isRegularFile(requestedFile)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Недопустимое имя файла");
        }
        return Files.readString(requestedFile);
    }

    @GetMapping("/hash")
    public Map<String, String> hash(@RequestParam String value) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return Map.of("hash", HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8))));
    }
}
