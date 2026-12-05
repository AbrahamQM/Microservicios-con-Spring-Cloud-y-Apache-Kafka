---
name: safe-edits
description: Use ONLY when creating, editing, or deleting files in this repository. Enforces the user's rules: only the user runs git add/commit/push; edit files only when explicitly asked; wrap every touched code block with "* AI-Generated" / "* AI-Generated-end"; never delete lines (comment them out and mark "AI-Recommend to delete"); back up any JSON to "<name>_old.json" before editing it; list every touched file and why; keep progress and pending work in context.md; write code, this skill, and context.md in English.
---

# Safe edits (project rules)

These rules are mandatory. When in doubt, do less and ask the user.

## 1. Git is user-only

- NEVER run commands that change the Git index, history, or working tree through git:
  `git add`, `git commit`, `git push`, `git tag`, `git rm`, `git reset`, `git checkout`, `git restore`, `git stash`.
- Only the user adds files to Git and commits.
- Read-only git commands are allowed: `git status`, `git diff`, `git log`, `git show`.

## 2. Edit only when explicitly asked

- Do not create, modify, or delete files unless the user explicitly requests it.
- Propose changes first if the request is ambiguous.

## 3. Mark every code change

Every touched code block MUST be wrapped with a start marker and an end marker using the
comment syntax of the language. The literal tokens are `* AI-Generated` and
`* AI-Generated-end` (note the leading `*`).

```java
//* AI-Generated
...new or modified code...
//* AI-Generated-end
```

Suggested comment syntax per file type:

| File type / language                                  | Start marker                  | End marker                      |
| ----------------------------------------------------- | ----------------------------- | ------------------------------- |
| Java, JS/TS, C/C++, C#, Go, Kotlin, Rust, Swift, Scala | `//* AI-Generated`            | `//* AI-Generated-end`          |
| .properties, YAML, Python, Ruby, shell, TOML, Dockerfile | `#* AI-Generated`             | `#* AI-Generated-end`           |
| SQL                                                    | `--* AI-Generated`            | `--* AI-Generated-end`          |
| HTML, XML, Markdown                                    | `<!--* AI-Generated -->`      | `<!--* AI-Generated-end -->`    |
| CSS                                                    | `/* * AI-Generated */`        | `/* * AI-Generated-end */`      |
| JSON / JSONC                                           | not possible (see section 4)  | not possible (see section 4)    |

## 4. JSON / JSONC files

JSON does not support comments, so do NOT insert markers inline.

Before editing an existing JSON/JSONC file:

1. Create a copy named `<name>_old.json` (same folder) containing the ORIGINAL content.
   Example: editing `objetosSchema.json` first creates `objetosSchema_old.json`.
2. Then modify the original file.
3. Record the change (file + reason) in `context.md`, since inline markers are not possible.

For brand-new JSON files there is nothing to back up, but still record them in `context.md`.

## 5. Never delete code or text

- Never remove lines of code or text. Comment them out instead and mark them for the user.
- In `.md` / `.txt` files, add the literal marker `//AI-Recommend to delete` (as if it were a
  comment) on or next to the text you recommend removing, so the user can review it.
- In code files, comment out the line with the language syntax and append `AI-Recommend to delete`,
  and keep it inside the `* AI-Generated` / `* AI-Generated-end` markers.

Example (Java):

```java
//* AI-Generated
// old implementation -> AI-Recommend to delete
// ...old line kept commented out...
...new implementation...
//* AI-Generated-end
```

## 6. Always report touched files

At the end of every task, list ALL files created, modified or deleted, and the reason for each.

## 7. Keep `context.md` up to date

- Record progress and pending work in `context.md`.
- Never drop previous information silently; add to it.
- Follow section 4 if you ever need to back up a JSON file.

## 8. Encoding

- Keep all `application.properties` files in UTF-8 (Maven reads them as UTF-8; ISO-8859-1
  causes `MalformedInputException`).

## 9. Destructive commands need confirmation

- Do not run destructive commands without explicit confirmation from the user, e.g.
  `rm`, `docker rm`, Kafka topic deletion, SQL `DROP`/`DELETE`, `git reset --hard`.

## 10. Writing language

- Write all code, this skill, and `context.md` in English.
- Use Spanish only for the existing course notes (files such as
  `4.2-Prueba del topic products.replies endesde el terminal y postman.md`).
