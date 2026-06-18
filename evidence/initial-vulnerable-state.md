# Первичное уязвимое состояние (редактированное доказательство)

Этот файл сохраняет проверяемое описание состояния до исправлений, не возвращая
реальный секретоподобный литерал в сдаваемый проект.

## SQL injection

```java
String sql = "SELECT id, name, email FROM users WHERE name = '" + name + "'";
Statement statement = connection.createStatement();
ResultSet resultSet = statement.executeQuery(sql);
```

Semgrep: `java.lang.security.audit.formatted-sql-string.formatted-sql-string`,
`UserSearchService.java:32`, severity `ERROR`.

## Path traversal

```java
Path requestedFile = Path.of("data", name);
return Files.readString(requestedFile);
```

Паттерн был подтверждён ручной проверкой маршрута `/api/files`. Исправление:
нормализация пути, проверка `startsWith(dataDirectory)` и `isRegularFile`.

## Слабая криптография

```java
MessageDigest digest = MessageDigest.getInstance("MD5");
```

Semgrep: `java.lang.security.audit.crypto.use-of-md5.use-of-md5`,
`DemoController.java:51`, severity `WARNING`.

## Secret Detection

```properties
training.github.token=ghp_<REDACTED_TRAINING_VALUE>
```

Значение было специально созданным недействующим учебным примером. Поэтому
результат классифицирован как **False Positive в смысле реального секрета**,
но строка всё равно удалена как нарушение политики хранения credential-подобных
значений в репозитории.

## Уязвимые версии зависимостей

```xml
<parent>
  <artifactId>spring-boot-starter-parent</artifactId>
  <version>3.2.5</version>
</parent>
<log4j.version>2.14.1</log4j.version>
<commons-text.version>1.9</commons-text.version>
```

Первичный CycloneDX SBOM и полный Grype JSON находятся в `reports/before`.
