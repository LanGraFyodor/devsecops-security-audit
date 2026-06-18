# Secure Pipeline Demo

Итоговая работа по дисциплине **«Безопасность конвейера разработки ПО»**.

**Исполнитель:** Бурлака Ф.Д.

В этой работе я разработал Java-приложение и проверил его инструментами
Gitleaks, Semgrep, Syft, Grype и OWASP ZAP. Отдельно оформил разбор результатов,
оценку рисков и контрольную проверку готового проекта.

## Что сделано

- Проверил исходный код и конфигурацию на секреты.
- Разобрал Java-код с помощью Semgrep.
- Собрал CycloneDX SBOM и проверил зависимости.
- Проверил работающий API через OWASP ZAP.
- Разобрал все 65 записей из отчётов.
- Проверил CVSS, EPSS и CISA KEV для уязвимостей зависимостей.
- Реализовал защиту от SQL Injection и Path Traversal, использовал SHA-256.
- Обновил Spring Boot, Log4j и Commons Text.
- Добавил защитные HTTP-заголовки.
- Написал тесты для основных функций и механизмов защиты.
- Подготовил итоговый Word-отчёт.

## Результат

| Инструмент | Результат |
|---|---:|
| Maven | ✅ `BUILD SUCCESS`, 6/6 тестов |
| Gitleaks | ✅ 0 утечек |
| Semgrep | ✅ 0 замечаний |
| Grype | ✅ 0 уязвимых зависимостей |
| OWASP ZAP | ✅ 0 предупреждений уровня Low и выше |

ZAP оставляет одно информационное сообщение `Non-Storable Content`. Оно связано
с заголовком `Cache-Control: no-store`, который специально запрещает кэширование
ответов, и не является уязвимостью.

## Запуск

Понадобятся JDK 17+ и Maven 3.9+.

```bash
git clone https://github.com/LanGraFyodor/devsecops-security-audit.git
cd devsecops-security-audit
mvn clean verify
mvn spring-boot:run
```

Приложение будет доступно по адресу <http://localhost:8080/>.

Также можно запустить собранный JAR:

```bash
mvn clean package
java -jar target/secure-pipeline-demo-1.0.0.jar
```

## API

| Метод и адрес | Назначение |
|---|---|
| `GET /` | Главная страница со ссылками на API |
| `GET /api/hello` | Проверка работы приложения |
| `GET /api/users?name=Alice` | Поиск пользователя |
| `GET /api/files?name=public.txt` | Чтение разрешённого файла |
| `GET /api/hash?value=test` | Вычисление SHA-256 |

Пример:

```bash
curl "http://localhost:8080/api/users?name=Alice"
```

## Безопасность проекта

### SQL Injection

Для запросов с пользовательским вводом используется `PreparedStatement`
с bind-параметрами.

### Path Traversal

Путь к файлу нормализуется и проверяется. Приложение разрешает чтение только
внутри каталога `data`.

### Хеширование

Для хеширования используется SHA-256, для преобразования строки явно задан UTF-8.

### Конфигурация

Чувствительные значения не хранятся в исходном коде и передаются через
переменные окружения:

```powershell
$env:TRAINING_GITHUB_TOKEN = "value"
$env:TRAINING_ADMIN_PASSWORD = "value"
mvn spring-boot:run
```

Для обычного запуска демонстрационного приложения эти переменные не нужны.

### HTTP-заголовки

Добавлены CSP, `X-Content-Type-Options`, `X-Frame-Options`,
`Permissions-Policy`, CORP, COEP, COOP и запрет кэширования.

## Отчёт

- [Итоговый Word-отчёт](reports/Итоговый_отчёт_Бурлака_ФД.docx)
- [Полная таблица разбора находок](reports/unified-findings.csv)
- [Таблица уязвимостей зависимостей с CVSS, EPSS и KEV](reports/sca-triage-enriched.csv)
- [Команды для повторения проверок](AUDIT_REPRODUCTION.md)

В папке [`reports`](reports) лежат выгрузки инструментов, SBOM и итоговый документ.
В [`reports/before`](reports/before) сохранены материалы учебного этапа анализа,
предусмотренного ТЗ. В [`reports/after`](reports/after) находятся результаты
контрольной проверки готового проекта.

## Структура проекта

```text
.
├── src/                         # Java-код и тесты
├── data/                        # демонстрационный файл
├── evidence/                    # материалы учебного этапа анализа
├── reports/                     # отчёты инструментов и итоговый документ
├── AUDIT_REPRODUCTION.md        # команды Gitleaks, Semgrep, Syft, Grype и ZAP
├── pom.xml
└── README.md
```

Docker Desktop требуется только для повторения проверок безопасности. Точные
команды и версии контейнеров указаны в
[AUDIT_REPRODUCTION.md](AUDIT_REPRODUCTION.md).
