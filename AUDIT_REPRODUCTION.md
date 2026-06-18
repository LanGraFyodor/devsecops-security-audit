# Воспроизведение аудита

Исполнитель: Бурлака Ф.Д.

Все команды выполняются из корня проекта. Docker Desktop должен быть запущен.

## 1. Сборка и тесты

```powershell
mvn clean verify
```

## 2. Secret Detection

```powershell
docker run --rm -v "${PWD}:/repo" zricethezav/gitleaks:v8.30.1 `
  dir /repo --report-format json `
  --report-path /repo/reports/after/gitleaks-report.json `
  --redact=100 --no-banner --exit-code 0
```

## 3. SAST

```powershell
docker run --rm -v "${PWD}:/src" semgrep/semgrep:1.166.0 `
  semgrep scan --config=p/java --config=p/owasp-top-ten --config=p/secrets `
  --json --output=/src/reports/after/semgrep-report.json /src/src/main
```

## 4. SBOM и SCA

```powershell
docker run --rm -v "${PWD}:/repo" anchore/syft:v1.45.1 `
  file:/repo/target/secure-pipeline-demo-1.0.0.jar `
  -o cyclonedx-json=/repo/reports/after/sbom.json

docker run --rm -v "${PWD}:/repo" anchore/grype:v0.114.0 `
  sbom:/repo/reports/after/sbom.json `
  -o json --file /repo/reports/after/grype-report.json
```

## 5. DAST

Терминал 1:

```powershell
java -jar target/secure-pipeline-demo-1.0.0.jar
```

Терминал 2:

```powershell
docker run --rm -v "${PWD}/reports/after:/zap/wrk:rw" `
  ghcr.io/zaproxy/zaproxy:2.17.0 `
  zap-baseline.py -t http://host.docker.internal:8080/ `
  -r zap-baseline-report.html -J zap-baseline-report.json -I
```

Стартовая HTML-страница содержит ссылки на все четыре публичных API-маршрута,
поэтому spider ZAP проверяет `/api/hello`, `/api/users`, `/api/files` и `/api/hash`.

Финальный результат: 0 High, 0 Medium, 0 Low и 1 Informational
`Non-Storable Content`, вызванный намеренным заголовком `Cache-Control: no-store`.

## 6. Подтверждённый итог

- Maven: 6 тестов, 0 failures, 0 errors.
- Gitleaks: 0 находок.
- Semgrep: 101 правило, 8 файлов, 0 находок.
- Grype: 0 matches.
- OWASP ZAP: все четыре API-маршрута охвачены; уязвимостей уровня Low и выше нет.

## 7. Первичное состояние

Первичный код намеренно содержал:

- конкатенацию пользовательского `name` в SQL-запросе;
- чтение `Path.of("data", name)` без нормализации;
- `MessageDigest.getInstance("MD5")`;
- учебную строку формата GitHub PAT;
- Spring Boot 3.2.5, Log4j Core 2.14.1 и Commons Text 1.9.

Безопасные редактированные фрагменты находятся в
`evidence/initial-vulnerable-state.md`. Полные машинные результаты первичного
сканирования находятся в `reports/before`.
