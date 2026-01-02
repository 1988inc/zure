# ZURE

ZURE is a **data diff tool** that compares **SQL query results**
between two systems and generates an **HTML report**.

ZURE helps you answer a simple but critical question:

> **Do these two systems really contain the same data?**

---

## How ZURE Works

```
[ Source System ]                [ Target System ]
 (any RDB product)               (any RDB product)

     SQL Query                       SQL Query
          │                               │
          └───────────────┐     ┌─────────┘
                          ▼     ▼
                       +----------------+
                       |      ZURE      |
                       |  Data Diff CLI |
                       +----------------+
                                │
                                ▼
                        HTML Diff Report
```

ZURE does **not** compare tables directly.  
It compares **the results of SQL queries** that you define.

---

## Quick Example

Compare data between two databases using SQL.

```bash
./gradlew run --args="example.yml"
```

ZURE executes the following queries:

**Source**
```sql
SELECT order_id, amount
FROM sales
WHERE sales_date = DATE '2025-12-18'
```

**Target**
```sql
SELECT order_id, amount
FROM sales_snapshot
WHERE sales_date = DATE '2025-12-18'
```

ZURE matches rows by key (`order_id`),
detects differences, and generates an HTML report:

```
result/example_yyyyMMddHHmmss.html
```

---

## Features (Phase 1)

- Compare **RDB × RDB** using arbitrary SQL
- Works across different database products
- Schema differences are allowed
- Key-based row matching
- Attribute-level comparison
- Detects:
  - Rows only in source
  - Rows only in target
  - Different values
  - Duplicate keys
- Generates **human-readable HTML reports**
- JDBC drivers are **not bundled** (license-safe)

---

## Comparison Model

- You define **what to compare** using SQL
- You define **how to match rows** using keys
- ZURE compares **query results**, not tables

This makes ZURE suitable for:
- Cross-environment verification
- Migration validation
- Data consistency checks
- Periodic reconciliation jobs

---

## Diff Types

| Type | Description |
|------|-------------|
| ONLY_IN_SOURCE | Exists only in source |
| ONLY_IN_TARGET | Exists only in target |
| DIFFERENT | Same key, different attribute values |
| KEY_DUPLICATE | Duplicate keys detected |

By default, duplicate keys cause an error.
This behavior can be changed via configuration.

---

## Configuration (YAML)

```yaml
zure:
  name: example
  description: sample comparison

source:
  type: rdb
  connection:
    driver: postgres
    url: jdbc:postgresql://localhost:5432/db1
    user: user1
    password: password
  query: |
    SELECT order_id AS key_id, amount
    FROM sales
    WHERE sales_date = DATE '2025-12-18'
  mapping:
    key:
      id: key_id
    attributes:
      amount: amount

target:
  type: rdb
  connection:
    driver: postgres
    url: jdbc:postgresql://localhost:5432/db2
    user: user2
    password: password
  query: |
    SELECT order_id AS key_id, amount
    FROM sales_snapshot
    WHERE sales_date = DATE '2025-12-18'
  mapping:
    key:
      id: key_id
    attributes:
      amount: amount
```

---

## Run from Source

### Requirements
- Java 21 or later
- No Gradle installation required (Gradle Wrapper included)

### Run

```bash
./gradlew run --args="example.yml"
```

Windows:
```bat
.\gradlew.bat run --args="example.yml"
```

---

## JDBC Drivers

ZURE does **not** bundle JDBC drivers.

Place required drivers under:

```
drivers/
```

Multiple drivers can coexist.

---

## Release Package

ZURE can also be executed as a standalone package:

```
zure/
  bin/
  lib/
  drivers/
  config/usecases/
  result/
```

Run:

Windows:
```bat
bin\zure.bat example.yml
```

macOS / Linux:
```bash
bin/zure example.yml
```

---

## Output

- HTML reports are generated under:
  ```
  result/
  ```
- File name format:
  ```
  <usecase>_yyyyMMddHHmmss.html
  ```

Reports include:
- Diff summary
- Row-level differences
- Executed SQL
- Database product information

(No credentials are included.)

---

## Roadmap

### Phase 2 and Beyond

- Streaming comparison for very large datasets
- CSV and NoSQL sources
- Notification (Slack / Email / Webhook)
- Incremental comparison modes

---

## Philosophy

- Trust SQL — users already know it
- Explicit configuration over hidden magic
- Keep licenses clean
- Correctness first

---

## License

MIT License

---

## Maintainer

Provided by **株式会社1988**
