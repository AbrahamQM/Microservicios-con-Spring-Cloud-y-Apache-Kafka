> [!IMPORTANT] AGENT INSTRUCTION — LOAD SKILL `safe-edits`
> At the start of every session, load the `safe-edits` skill (skill tool) BEFORE creating or modifying any file.
> Rule summary: only the user runs `git add`/`commit`/`push`; edit files only when explicitly asked;
> wrap every touched code block with `* AI-Generated` ... `* AI-Generated-end`; never delete lines
> (comment them out and mark `AI-Recommend to delete`); back up JSON to `<name>_old.json` before editing;
> list every touched file and why; keep progress and pending work in this file; write code, the skill,
> and this file in English.
> SESSION REMINDER: Always reply in English to help the user practise and improve their English and to save tokens.
> Briefly correct the user's spelling, grammar and word choice in each message.

# Project context — Microservices with Spring Cloud and Apache Kafka

> Context document to resume work on another day. It summarizes what has been done,
> which problems appeared, how they were solved, and what is pending.

Session date: 2026-12-05

---

## 1. What this project is

Practical course on microservices with Spring Cloud Stream + Apache Kafka + MySQL.
There are two independent microservices (Maven, each its own project/IDE):

| Project | Port | Role | Database |
|---|---|---|---|
| `products-api` | 8080 | Receives HTTP requests and **publishes commands** to Kafka | Not used |
| `products-command` | 8081 | **Consumes commands**, runs business logic, persists to MySQL, and **publishes replies** to Kafka | MySQL `db_spring_kafka` |

### Versions
- Spring Boot `4.1.2`
- Spring Cloud `2025.1.1`
- Java `25`
- Kafka: Docker image `apache/kafka:latest` (KRaft, no ZooKeeper), container `broker-kafka`
- MySQL: image `mysql:latest`, container `mysql`, port 3306
- Client on Windows PowerShell; build with Maven / run from IntelliJ.

### Relevant code structure
```
products-api/
  src/main/java/.../controllers/ProductController.java        -> POST /products
  src/main/java/.../services/ProductCommandServiceImpl.java   -> StreamBridge.send("command-out-0", command)
  src/main/java/.../models/Command.java                       -> record Command<T>(type, id, body)
  src/main/resources/application.properties                   -> outbound binding (destination=products.commands)

products-command/
  src/main/java/.../handlers/ProductCommandConsumer.java      -> Function<Command<ProductDto>, Reply<?>> handleCommand()
  src/main/java/.../services/ProductServiceImpl.java          -> business logic + persistence
  src/main/java/.../entities/Product.java
  src/main/java/.../repositories/ProductRepository.java
  src/main/java/.../models/Command.java / Reply.java
  src/main/resources/application.properties                   -> inbound and outbound bindings
```

---

## 2. Request-Reply pattern (what was being implemented)

```
POST /products
   -> products-api publishes a Command to topic products.commands
   -> products-command consumes products.commands
   -> runs ProductService (MySQL)
   -> returns a Reply
   -> Spring Cloud Stream publishes the Reply to topic products.replies
```

Key configuration (`application.properties`):

**products-api**
```
spring.cloud.stream.bindings.command-out-0.destination=products.commands
spring.cloud.stream.bindings.command-out-0.content-type=application/json
spring.cloud.stream.kafka.binder.brokers=localhost:9092
```

**products-command**
```
spring.cloud.function.definition=handleCommand
spring.cloud.stream.bindings.handleCommand-in-0.destination=products.commands
spring.cloud.stream.bindings.handleCommand-in-0.group=products-commands
spring.cloud.stream.bindings.handleCommand-in-0.startOffset=latest
spring.cloud.stream.bindings.handleCommand-out-0.destination=products.replies
spring.cloud.stream.kafka.binder.brokers=localhost:9092
```

---

## 3. Topics in Kafka

Correct topics:
- `products.commands` -> commands (input to products-command)
- `products.replies`  -> replies (output of products-command)

Garbage topics created by mistake (already deleted in this session):
- `products.comands` -> typo (missing one "m"). Was empty.
- `command-out-0`    -> created by `StreamBridge` when `destination` was NOT present in the
  compiled config. Contained 4 test messages `{"name":"Lámpara","price":10.59}`.

Current topic list:
```
__consumer_offsets
products.commands
products.replies
```

---

## 4. MAIN PROBLEM: messages did not reach `products.commands`

Symptom: the POST was sent and the API answered OK, but:
- `products.commands` showed no messages (and the `products-command` consumer logged nothing).
- `products.replies` was always empty.
- The `command-out-0` topic appeared with the test messages.

### Root cause
The **compiled** file `products-api/target/classes/application.properties` was **empty (0 bytes)**.
IntelliJ loads that file, not the one in `src/main/resources`.
Without `spring.cloud.stream.bindings.command-out-0.destination`, `StreamBridge.send("command-out-0", ...)`
creates a dynamic binding and uses **the binding name as the destination topic**: `command-out-0`.

Result: commands went to `command-out-0`, `products.commands` never filled up,
`products-command` never consumed, and the reply was never produced.

### Fix
Regenerate resources so `target/classes/application.properties` has the correct content:
- In IntelliJ: **Build > Rebuild Project**, or
- `mvn -f products-api/pom.xml clean package`

ALWAYS verify that `products-api/target/classes/application.properties` is NOT empty
and that it contains `...command-out-0.destination=products.commands`.

---

## 5. SECONDARY PROBLEM: Maven failed to build (encoding)

Error when running `mvn clean package`:
```
maven-resources-plugin ... MalformedInputException: Input length = 1
... application.properties failed
```

### Cause
Both `application.properties` files were saved in **ISO-8859-1** (bytes `0xE1=á`, `0xFA=ú`,
`0xE9=é`, `0xF3=ó`) because of accents in comments.
Maven reads them as **UTF-8** (Spring Boot Parent sets `project.build.sourceEncoding=UTF-8`)
and throws `MalformedInputException` on an invalid byte.

### Why did IntelliJ debug mode work?
IntelliJ treats `.properties` files with the standard Java properties encoding
(**ISO-8859-1**) by default. That is why it could read the accents and copy the resource
without error, while Maven (UTF-8) failed.

### Applied fix
1. Converted both `application.properties` from ISO-8859-1 to **UTF-8**:
   ```
   iconv -f ISO-8859-1 -t UTF-8 application.properties > tmp && mv tmp application.properties
   ```
2. Added explicitly to both `pom.xml` files:
   ```xml
   <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
   <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
   ```
3. `file` now reports `Unicode text, UTF-8 text` for both.

> If accented text is pasted from Windows again, save the `.properties` files as UTF-8 so Maven does not fail.

### Reverted by user request (later in the same session)
- The user runs and debugs everything from IntelliJ, which reads `.properties` as ISO-8859-1, so the
  UTF-8 conversion was reverted: both `application.properties` are back to **ISO-8859-1**.
- The UTF-8 `<project.build.sourceEncoding>` / `<project.reporting.outputEncoding>` entries added to
  both `pom.xml` files were disabled (left commented with `AI-Recommend to delete`). //AI-Recommend to delete
- Final state: those UTF-8 entries were removed, so both `pom.xml` files match their original content
  (no `project.build.sourceEncoding` / `project.reporting.outputEncoding`).
- Consequence: `mvn clean package` will fail again with `MalformedInputException` while the files stay
  ISO-8859-1. This is accepted because builds/debug are run through IntelliJ.
- If a Maven build is ever needed: convert the two `application.properties` to UTF-8, or enable
  IntelliJ "Transparent native-to-ASCII conversion", or re-enable the UTF-8 pom properties.

---

## 6. PROBLEM: deleting topics returned a "permission" error

Command used:
```
docker exec -it broker-kafka /opt/kafka/bin/ kafka-topics.sh ... ---delete --topic products.comands
```
Error:
```
OCI runtime exec failed: ... "/opt/kafka/bin/": is a directory: permission denied
```
It was not a permission problem. Two mistakes in the command:
- A **space** between `/opt/kafka/bin/` and `kafka-topics.sh` -> Docker tries to execute the directory.
- `---delete` with **three** dashes instead of `--delete`.

Correct command (full detail in `Limpiar topics .txt`):
```
docker exec -it broker-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --delete --topic products.comands
docker exec -it broker-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --delete --topic command-out-0
```
These two topics were successfully deleted in this session.

---

## 7. Important behavior notes (Kafka / Spring Cloud Stream)

- `startOffset=latest` on `handleCommand-in-0`: the consumer **only reads new messages**.
  That is why `products-command` must be started **before** sending the POST.
  To read history, change it to `earliest`.
- `group` and `startOffset` on an **output** binding (`handleCommand-out-0`) are useless
  (they are consumer properties). They can be removed to avoid confusion.
- `--from-beginning` on `kafka-console-consumer.sh` only shows what is still retained in the topic.
  In `products.commands` the log was empty (earliest=latest=14), so nothing was shown even though
  the topic existed.
- Measuring offsets: `kafka-get-offsets.sh --time -2` = earliest, `--time -1` = latest.
  If earliest == latest the topic has no messages.
- Why several replies appeared in `products.replies` (analysis of `4.2-...md`): it is NOT a loop and
  not mainly due to debugging. Earlier POSTs accumulated in `products.commands` while
  `products-command` was not consuming; on restart the consumer processed the backlog and emitted
  one reply per command (consumer group `products-commands` ended with `CURRENT-OFFSET=16`,
  `LAG=0`). The `--from-beginning` flag on the replies console consumer also replays the whole
  retained history on every start, which makes it look like one POST produced several replies.
  Debugging can only cause real duplicates if the app is stopped before Kafka commits the consumed
  offset; that would show as a burst of replies right after a restart.

---

## 8. How to test correctly (step by step)

1. Start MySQL and Kafka (containers `mysql` and `broker-kafka`).
2. Start **products-command** (first) and **products-api** (after).
   Make sure `products-api/target/classes/application.properties` is NOT empty.
3. Monitor in two terminals (note: `products.commands`, with "m"; NOT `products.comands`):
   ```
   docker exec -it broker-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic products.commands --from-beginning
   docker exec -it broker-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic products.replies --from-beginning
   ```
4. Send the request:
   ```powershell
   $json = '{"name":"Teclado mecanico","price":25.38}'
   Invoke-RestMethod -Uri 'http://localhost:8080/products' -Method Post `
     -ContentType 'application/json; charset=utf-8' `
     -Body ([System.Text.Encoding]::UTF8.GetBytes($json))
   ```
5. Verify:
   - The `Command` appears in `products.commands`.
   - `products-command` logs `Command received successfully`.
   - The `Reply` appears in `products.replies`.
   - A row is inserted into MySQL (`db_spring_kafka`).

---

## 9. Useful diagnostic commands

```bash
# List topics
docker exec broker-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list

# Offsets: earliest (-2) and latest (-1)
docker exec broker-kafka /opt/kafka/bin/kafka-get-offsets.sh --bootstrap-server localhost:9092 --topic products.commands --time -2
docker exec broker-kafka /opt/kafka/bin/kafka-get-offsets.sh --bootstrap-server localhost:9092 --topic products.commands --time -1

# Consumer group state (CURRENT-OFFSET, LAG, members)
docker exec broker-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group products-commands

# Inspect a topic's physical log (useful when the consumer shows nothing)
docker exec broker-kafka /opt/kafka/bin/kafka-dump-log.sh --files /tmp/kraft-combined-logs/command-out-0-0/00000000000000000000.log --print-data-log
```

State observed at the end of the session (before deleting the garbage topics):
```
products.commands  earliest=14  latest=14   -> 0 retained messages
command-out-0      earliest=0   latest=4    -> 4 messages ("Lámpara")
products.replies   earliest=0   latest=0    -> 0 messages
products.comands   earliest=0   latest=0    -> 0 messages (typo)
```

---

## 10. Work rules and skill

> At the start of every session, the agent MUST load the `safe-edits` skill (skill tool) before touching any file.
> First message to use: "Load the `safe-edits` skill before doing anything, and confirm you have read context.md."

The project rules are defined in the skill `.opencode/skills/safe-edits/SKILL.md`: //AI-Recommend to delete
The project rules are:
- Only the user runs `git add` / `commit` / `push` (also enforced by `opencode.json` permissions).
- Edit files only when explicitly requested.
- Wrap each touched code block with `* AI-Generated` / `* AI-Generated-end`.
- Never delete lines/text; comment them out and mark `AI-Recommend to delete`.
- Back up JSON files as `<name>_old.json` before editing (JSON does not allow comments).
- Always report every touched file and why.
- Write code, the skill, and this file in English; Spanish only for existing course notes.

> After changing `opencode.json`, a skill, or this file, restart opencode so the configuration is reloaded.

---

## 11. Progress and pending work (session log)

### Done
- [x] Diagnosed why messages were not visible: `products-api/target/classes/application.properties` was empty,
      so commands went to topic `command-out-0` instead of `products.commands`.
- [x] Converted both `application.properties` from ISO-8859-1 to UTF-8.
- [x] Added explicit UTF-8 encoding properties to both `pom.xml` files.
- [x] Reverted the UTF-8 change per user request: `.properties` are back to ISO-8859-1 and the pom
      UTF-8 properties were disabled (committed commented with `AI-Recommend to delete`).
      Builds are done from IntelliJ only.
- [x] Deleted the garbage topics `command-out-0` and `products.comands`.
- [x] Created the `safe-edits` skill and `opencode.json` with Git protections.
- [x] Translated this context file to English (per project rule).

### Pending
- [ ] Re-run `mvn clean package` for products-api and confirm `MalformedInputException` is gone. //AI-Recommend to delete (superseded: builds/debug are run from IntelliJ only)
- [ ] Confirm `products-api/target/classes/application.properties` contains `destination=products.commands`.
- [ ] Restart opencode to load `opencode.json` and the `safe-edits` skill.
- [ ] Run the end-to-end test from section 8 and verify `products.replies` and MySQL.
- [ ] (Only if a Maven build is ever needed) Convert `application.properties` to UTF-8 or enable
      IntelliJ "Transparent native-to-ASCII conversion" before running `mvn package`.
- [ ] (Optional) Remove `group`/`startOffset` from the output binding in products-command.
- [ ] (Optional) Fix the typo `products.comands` -> `products.commands` in
      `4.0_4.1-Patrón Request-Reply en Microservicio Products Command.md`
      (remember: in `.md` use `//AI-Recommend to delete` instead of deleting text).
- [ ] (Optional) Convert the remaining `.md` / `.txt` documentation from ISO-8859-1 to UTF-8.

### Files touched in this session (AI) and why
- `products-api/pom.xml` — added UTF-8 encoding properties.
- `products-command/pom.xml` — added UTF-8 encoding properties.
- `products-api/src/main/resources/application.properties` — converted ISO-8859-1 -> UTF-8.
- `products-command/src/main/resources/application.properties` — converted ISO-8859-1 -> UTF-8.
- `Limpiar topics .txt` — corrected delete commands and explained the space/`--delete` error.
- `.opencode/skills/safe-edits/SKILL.md` — new skill encoding the project rules.
- `opencode.json` — new config: load `context.md` and deny Git index/history changes.
- `context.md` — rewritten in English with rules, status, and this log.
- Kafka state (not a file): deleted topics `command-out-0` and `products.comands`.

### Files touched in the revert / context-update step (AI) and why
- `products-api/pom.xml` — UTF-8 encoding properties commented out and marked `AI-Recommend to delete`. //AI-Recommend to delete
- `products-command/pom.xml` — UTF-8 encoding properties commented out and marked `AI-Recommend to delete`. //AI-Recommend to delete
- `products-api/pom.xml` / `products-command/pom.xml` — final state: restored to original content (UTF-8 properties removed; `git diff` empty).
- `products-api/src/main/resources/application.properties` — converted back UTF-8 -> ISO-8859-1.
- `products-command/src/main/resources/application.properties` — converted back UTF-8 -> ISO-8859-1.
- `context.md` — documented the revert (section 5 / 11) and the multi-reply analysis (section 7).
