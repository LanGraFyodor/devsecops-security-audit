# Secure Pipeline Demo

Итоговая аттестационная работа по дисциплине **«Безопасность конвейера разработки ПО»**.

Проект демонстрирует полный цикл аудита безопасности Java-приложения:
обнаружение уязвимостей, ручной триаж, приоритизацию по CVSS/EPSS/KEV,
исправление и повторное сканирование.

**Исполнитель:** Бурлака Ф.Д.  
**Статус:** все обязательные пункты ТЗ выполнены; дополнительные этапы DAST,
исправление уязвимостей и повторное сканирование также выполнены.

## Итог проверки

| Проверка | Первичный результат | После исправлений |
|---|---:|---:|
| Сборка и тесты | — | ✅ `BUILD SUCCESS`, 6/6 тестов |
| Gitleaks — Secret Detection | 2 совпадения | ✅ 0 находок |
| Semgrep — SAST | 2 находки | ✅ 0 находок |
| Syft + Grype — SBOM/SCA | 58 совпадений | ✅ 0 уязвимостей |
| OWASP ZAP — DAST | 3 alerts | ✅ 0 High, Medium и Low |

В итоговом ZAP-отчёте осталось одно уведомление уровня `Informational` —
`Non-Storable Content`. Оно вызвано намеренным защитным заголовком
`Cache-Control: no-store` и не является уязвимостью.

## Технологии

- Java 17
- Spring Boot 4.1.0
- Maven
- Spring Web и JDBC
- H2 Database
- JUnit 5
- Docker
- Gitleaks 8.30.1
- Semgrep 1.166.0
- Syft 1.45.1
- Grype 0.114.0
- OWASP ZAP 2.17.0

## Быстрый запуск

### Требования

Для запуска приложения нужны:

- JDK 17 или новее;
- Maven 3.9 или новее.

Docker Desktop необходим только для повторного запуска security-сканеров.

### 1. Клонирование

```bash
git clone https://github.com/LanGraFyodor/devsecops-security-audit.git
cd devsecops-security-audit
```

### 2. Сборка и тесты

```bash
mvn clean verify
```

Ожидаемый результат:

```text
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 3. Запуск приложения

```bash
mvn spring-boot:run
```

После запуска приложение доступно по адресу:

<http://localhost:8080/>

Альтернативный запуск собранного JAR:

```bash
mvn clean package
java -jar target/secure-pipeline-demo-1.0.0.jar
```

## API

| Метод и маршрут | Назначение | Пример |
|---|---|---|
| `GET /` | Стартовая страница и карта маршрутов для ZAP spider | <http://localhost:8080/> |
| `GET /api/hello` | Проверка доступности API | <http://localhost:8080/api/hello> |
| `GET /api/users?name=Alice` | Безопасный поиск пользователя | <http://localhost:8080/api/users?name=Alice> |
| `GET /api/files?name=public.txt` | Чтение разрешённого файла | <http://localhost:8080/api/files?name=public.txt> |
| `GET /api/hash?value=test` | Вычисление SHA-256 | <http://localhost:8080/api/hash?value=test> |

Пример запроса:

```bash
curl "http://localhost:8080/api/users?name=Alice"
```

## Что исправлено

- ✅ SQL Injection: конкатенация SQL заменена на `PreparedStatement`.
- ✅ Path Traversal: путь нормализуется и проверяется внутри разрешённого каталога.
- ✅ Слабое хеширование: MD5 заменён на SHA-256 с явным UTF-8.
- ✅ Credential-подобные литералы удалены из конфигурации.
- ✅ Секреты передаются через переменные окружения.
- ✅ Устаревшие зависимости обновлены.
- ✅ Добавлены защитные HTTP-заголовки: CSP, `nosniff`, `DENY`,
  Permissions Policy, CORP, COEP, COOP и `no-store`.
- ✅ Добавлена стартовая карта маршрутов для полного DAST-обхода.
- ✅ Добавлены регрессионные тесты для SQL Injection, Path Traversal,
  SHA-256 и доступности маршрутов.

При необходимости значения конфигурации можно передать через:

```powershell
$env:TRAINING_GITHUB_TOKEN = "value"
$env:TRAINING_ADMIN_PASSWORD = "value"
mvn spring-boot:run
```

Эти переменные используются только как пример безопасной передачи конфигурации.
Для обычного запуска демонстрационного проекта они не требуются.

## Выполнение ТЗ

- ✅ Подготовлен рабочий Java-проект с Maven.
- ✅ Выполнен Secret Detection с помощью Gitleaks.
- ✅ Выполнен SAST-анализ с помощью Semgrep.
- ✅ Сформирован CycloneDX SBOM с помощью Syft.
- ✅ Выполнен SCA-анализ прямых и транзитивных зависимостей с помощью Grype.
- ✅ Выполнен DAST-анализ всех публичных маршрутов с помощью OWASP ZAP.
- ✅ Проведён полный триаж всех 65 исходных находок.
- ✅ Для всех 58 SCA-находок проверены CVSS и CISA KEV; EPSS указан для
  CVE-находок, а для GHSA без CVE оставлен предусмотренный ТЗ прочерк.
- ✅ Выделены и подробно разобраны три наиболее критичные CVE.
- ✅ Для каждой находки указаны классификация, решение и обоснование.
- ✅ Уязвимости исправлены, после чего все сканеры запущены повторно.
- ✅ Сохранены машинно-читаемые отчёты до и после исправлений.
- ✅ Подготовлен итоговый Word-отчёт с выводами и рефлексией.

## Отчёт и материалы аудита

- 📄 [Итоговый отчёт Бурлака Ф.Д.](reports/Итоговый_отчёт_Бурлака_ФД.docx)
- 🧪 [Команды воспроизведения всех проверок](AUDIT_REPRODUCTION.md)
- 🔎 [Единая таблица полного триажа — CSV](reports/unified-findings.csv)
- 📊 [Расширенный SCA-триаж с CVSS, EPSS и KEV](reports/sca-triage-enriched.csv)
- 🧾 [Подтверждение первичного уязвимого состояния](evidence/initial-vulnerable-state.md)
- 📁 [Первичные результаты сканирования](reports/before)
- 📁 [Результаты после исправлений](reports/after)

## Структура проекта

```text
.
├── src/                         # исходный код и тесты
├── data/                        # разрешённые демонстрационные файлы
├── evidence/                    # подтверждение первичного состояния
├── reports/
│   ├── before/                  # результаты до исправлений
│   ├── after/                   # результаты повторного сканирования
│   ├── unified-findings.csv     # единый триаж 65 находок
│   └── Итоговый_отчёт_Бурлака_ФД.docx
├── AUDIT_REPRODUCTION.md        # точные команды и версии инструментов
├── pom.xml
└── README.md
```

## Воспроизведение аудита

Точные Docker-команды с закреплёнными версиями Gitleaks, Semgrep, Syft,
Grype и OWASP ZAP находятся в
[AUDIT_REPRODUCTION.md](AUDIT_REPRODUCTION.md).

Перед повторным DAST-сканированием приложение должно работать на порту `8080`.
