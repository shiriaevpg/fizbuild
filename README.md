# ФизBuild (Java 17 + Spring Boot 3.3)

## Состав

| Сервис | Порт | Ответственность |
|---|---|---|
| `api-gateway` | 8080 | единая точка входа, синхронная оркестрация сценария "сохранить → проанализировать" |
| `file-storing-service` | 8081 | хранение артефактов (файлов) и фактов сдачи (submission) |
| `file-analysis-service` | 8082 | анализ "на сборку" (эвристика) и хранение/выдача build-отчётов |

## Как разрезаны ответственности

- **Store** ничего не знает об анализе. Он хранит байты файла на диске
  (`fizbuild.storage.root-dir`) и метаданные сдачи (кто/когда/какое задание/ссылка на
  артефакт) в памяти.
- **Analyze** ничего не знает о HTTP-клиентах пользователя и не трогает диск Store. Он
  получает `artifactId` и сам идёт в Store за содержимым файла (`GET /artifacts/{id}`),
  прогоняет эвристику и сохраняет build report.
- **Gateway** не содержит бизнес-логики анализа или хранения, только маршрутизацию и
  orchestration сценария, плюс обработку отказов нижестоящих сервисов.

Схематично:

```
Клиент → Gateway ──POST /submissions──► Store   (сохранить файл + submission)
                  ◄──SubmissionResponse──
         Gateway ──POST /reports───────► Analyze (создать build report)
                  ◄──BuildReportResponse──
Клиент ◄── Gateway: submission + report (или submission + warning, если Analyze упал)
```

## Сценарий сдачи, пошагово

1. `POST /submissions` (multipart: `studentName`, `assignmentId`, `file`) → Gateway.
2. Gateway → Store: `POST /submissions` (тот же multipart) - Store сохраняет файл на диск,
   создаёт `Artifact` + `Submission`, возвращает `SubmissionResponse` (ids, filename, size, timestamp).
3. Gateway → Analyze: `POST /reports` (JSON: submissionId, assignmentId, artifactId, filename).
4. Analyze → Store: `GET /artifacts/{artifactId}` - скачивает сырые байты.
5. Analyze прогоняет эвристику, сохраняет `BuildReport`, возвращает `BuildReportResponse`.
6. Gateway объединяет оба ответа и отдаёт клиенту `SubmissionResultResponse`.

## Сводка по заданию (`GET /assignments/{assignmentId}/reports`)

Analyze хранит отчёты только по `submissionId` и ничего не знает про `studentName`. 
Это сознательное разделение ответственности (см. выше). Но преподавателю в брифе задания
нужна сводка именно "у кого зелёный билд, у кого красный", то есть по студентам.

Поэтому эту ручку собирает **Gateway**, а не Analyze напрямую:

1. Gateway → Store: `GET /assignments/{assignmentId}/submissions` (список сдач, со `studentName`).
2. Gateway → Analyze: `GET /assignments/{assignmentId}/reports` (список отчётов по `submissionId`).
3. Gateway склеивает оба списка по `submissionId` и отдаёт клиенту объединённую сводку.

Список строится от **submissions**, не от reports: так в сводке видно и тех студентов,
по чьей сдаче отчёт ещё не создан (например, Analyze был недоступен в момент сдачи, см.
ниже). Такие строки помечаются статусом `NOT_ANALYZED`, а не пропадают из сводки молча.

## Обработка отказов

- Если **Store недоступен**: Gateway не может даже сохранить сдачу → клиент получает
  `502 Bad Gateway` с телом `{status, error: "UPSTREAM_STORE", message}` и понятным текстом.
- Если **Analyze недоступен**: сдача уже сохранена Store (это свершившийся факт, откатывать
  не нужно), поэтому Gateway возвращает `202 Accepted` с `submission`, `report: null` и
  `warning`, объясняющим, что отчёт не создан. TODO: при желании добавьте эндпоинт
  `POST /submissions/{id}/reanalyze` для повторного запуска анализа без повторной загрузки файла.
- Таймауты HTTP-клиентов выставлены короткими (`connectTimeout=2s`, `readTimeout=5s`,
  см. `RestClientConfig` в analyze и gateway), чтобы "упавший" сервис не вешал запрос клиента.

## Алгоритм эвристики ("собралось / не собралось")

Реализовано в `AnalysisService#runHeuristics` (file-analysis-service):

1. Пустой файл (0 байт) → `FAILED`.
2. `.zip`: пустой архив → `FAILED`; архив, где **единственный** файл - README* → `FAILED`
   (отсылка к слогану брифа: "если zip не состоит из одного README").
3. Все остальные непустые файлы/архивы → `SUCCESS`.

## Запуск без Docker

Требуется JDK 17+ и Maven 3.9+.

```bash
# из корня репозитория
mvn clean package -DskipTests

# три терминала:
java -jar file-storing-service/target/file-storing-service.jar
java -jar file-analysis-service/target/file-analysis-service.jar
java -jar api-gateway/target/api-gateway.jar
```

Либо через `spring-boot:run` в трёх терминалах, без предварительной сборки jar'ов:

```bash
mvn -pl file-storing-service spring-boot:run
mvn -pl file-analysis-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

## API и демонстрация

Swagger UI поднимается автоматически на каждом сервисе (springdoc-openapi):

- Gateway: http://localhost:8080/swagger-ui/index.html
- Store: http://localhost:8081/swagger-ui/index.html
- Analyze: http://localhost:8082/swagger-ui/index.html

Плюс минимальная Postman-коллекция: `postman/FizBuild.postman_collection.json`

Пример ручной проверки через curl:

```bash
curl -X POST http://localhost:8080/submissions \
  -F "studentName=Ivan Ivanov" \
  -F "assignmentId=hw2-rest" \
  -F "file=@/path/to/solution.zip"

curl http://localhost:8080/assignments/hw2-rest/reports
```

# Что должно быть в идеальном продовом решении и чего нет у меня (т.к. не было в требованиях ДЗ)

- Персистентность - всё в памяти (`ConcurrentHashMap`) и не переживёт рестарт.
- Авторизация ролей студент/преподаватель.
- Общий модуль с DTO сейчас сознательно не выделен. DTO чуть дублируются между Store/Analyze/
  Gateway, чтобы каждый сервис собирался независимо и не имел общих рантайм-зависимостей.
- Нет тестов.
- Примитивная эвристика. Для той же java можно хотя бы проверять на наличие .java-файлов.

## Роль ИИ
Проектирование и архитектура были организованы самостоятельно (с последующим обсуждением совместно с Claude).

Claude подготовил скелет решения, а также README ( с последующей доработкой).

Основная часть кода - самостоятельная, с последующей доработкой совместно с Claude.
