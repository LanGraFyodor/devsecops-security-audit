package ru.attestation.securitydemo.api;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String index() {
        return """
                <!doctype html>
                <html lang="ru">
                <head><meta charset="utf-8"><title>Secure Pipeline Demo</title></head>
                <body>
                  <h1>Secure Pipeline Demo</h1>
                  <ul>
                    <li><a href="/api/hello">Hello API</a></li>
                    <li><a href="/api/users?name=Alice">User search</a></li>
                    <li><a href="/api/files?name=public.txt">Allowed file</a></li>
                    <li><a href="/api/hash?value=test">SHA-256 example</a></li>
                  </ul>
                </body>
                </html>
                """;
    }
}
