# CsvTable — How to Use

`CsvTable` is a small, dependency-free Java class that treats a CSV file as a simple table. It lets you create a table,
load an existing one, read / add / update / delete records by primary key, and save everything back to disk.

- **Package:** `repository`
- **Exceptions package:** `repository.exception`
- **Requires:** Java 21 or newer (the class uses `List.getFirst()`)
- **Checked exceptions:** only `IOException`. Every other error is an unchecked `CsvTableException` (a
  `RuntimeException`).

---

## Table of Contents

1. [Core Concepts](#1-core-concepts)
2. [Quick Start](#2-quick-start)
3. [API Reference](#3-api-reference)
4. [Exception Reference](#4-exception-reference)
5. [Recipes](#5-recipes)
6. [Known Limitations & Gotchas](#6-known-limitations--gotchas)
7. [Cheat Sheet](#7-cheat-sheet)

---

## 1. Core Concepts

### 1.1 One file = one table

Each table is stored in a single `.csv` file. The table name maps to the file name, and `.csv` is appended automatically
if it is missing:

| `name` you pass | File used            |
|-----------------|----------------------|
| `"users"`       | `./tables/users.csv` |
| `"users.csv"`   | `./tables/users.csv` |

The default directory is `CsvTable.DEFAULT_DIRECTORY` (`./tables`). Every `open` / `create` method has an overload that
takes a custom `Path directory`.

### 1.2 The first header is the primary key

The **first column** in the header row is the primary key. Primary key values must be **non-empty** and **unique**. A
primary key can never be updated.

### 1.3 Strict CSV format

This class does **not** support quoting. A parser is just `line.split(",")`, so the following characters are **forbidden
in both headers and values**:

| Forbidden                        | Why                        |
|----------------------------------|----------------------------|
| `,` (comma)                      | It is the column separator |
| `"` (double quote)               | Quoting is not supported   |
| Any whitespace (space, tab, ...) | Not allowed in tokens      |

So `"Ali Hassan"` is **invalid**; use `Ali_Hassan` or `AliHassan` instead. Empty values (`""`) are allowed for non-key
columns.

### 1.4 In-memory first, disk on `save()`

`open()` loads the whole file into memory. `addRecord`, `updateRecord`, and `deleteRecord` change **only memory**.
Nothing is written to disk until you call **`save()`**. (The exception is `create()`, which writes the header line
immediately.)

### 1.5 Defensive copies

`getRecord()`, `getRecords()`, and `getHeaders()` return **copies**. Modifying what they return does not change the
table. Records are returned as immutable maps.

### 1.6 Example file on disk

```csv
id,name,email
1,Ali,ali@example.com
2,Sara,sara@example.com
3,Omar,
```

- Row 3 has an empty `email`, which is allowed.
- Blank lines in the file are ignored when reading.
- Missing trailing columns in a row are treated as `""`.

---

## 2. Quick Start

```java
import repository.CsvTable;
import repository.exception.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Demo {
    public static void main(String[] args) throws IOException {

        // 1) Create a new table (writes the header line to ./tables/users.csv)
        CsvTable users = CsvTable.create("users", List.of("id", "name", "email"));

        // 2) Add records (the primary key "id" is REQUIRED)
        users.addRecord(Map.of("id", "1", "name", "Ali", "email", "ali@example.com"));
        users.addRecord(Map.of("id", "2", "name", "Sara"));            // email -> ""

        // 3) Read
        System.out.println(users.getRecord("1").get("name"));          // Ali
        System.out.println(users.containsRecord("9"));                 // false

        // 4) Update (never include the primary key in the updates)
        users.updateRecord("2", Map.of("email", "sara@example.com"));

        // 5) Delete
        boolean removed = users.deleteRecord("1");                     // true

        // 6) Print as an ASCII table
        System.out.println(users);

        // 7) Persist to disk
        users.save();
    }
}
```

Later, in another run:

```java
CsvTable users = CsvTable.open("users");   // loads ./tables/users.csv
```

---

## 3. API Reference

### 3.1 Creating and opening

#### `static CsvTable create(String name, List<String> headers) throws IOException`

#### `static CsvTable create(String name, Path directory, List<String> headers) throws IOException`

Creates a **new** table file containing only the header line, creating parent directories if needed. Returns an empty
table.

- The first header becomes the primary key.
- Fails if the file already exists. It never overwrites.

| Throws                        | When                                    |
|-------------------------------|-----------------------------------------|
| `CsvTableException`           | `name` is blank                         |
| `MissingHeadersException`     | `headers` is empty                      |
| `BlankHeaderException`        | A header is `null` or `""`              |
| `InvalidCharacterException`   | A header contains `,` `"` or whitespace |
| `DuplicateHeaderException`    | The same header appears twice           |
| `TableAlreadyExistsException` | The file already exists                 |
| `IOException`                 | Disk / permission problems              |

```java
CsvTable products = CsvTable.create("products", Path.of("./data"), List.of("sku", "title", "price"));
```

#### `static CsvTable open(String name) throws IOException`

#### `static CsvTable open(String name, Path directory) throws IOException`

Loads an **existing** table from disk and validates it (headers, characters in every value, primary keys).

| Throws                                                                            | When                                     |
|-----------------------------------------------------------------------------------|------------------------------------------|
| `CsvTableException`                                                               | `name` is blank                          |
| `NoSuchTableException`                                                            | The file does not exist                  |
| `MissingHeadersException`                                                         | The file is empty (no non-blank lines)   |
| `BlankHeaderException` / `DuplicateHeaderException` / `InvalidCharacterException` | The header row is invalid                |
| `InvalidCharacterException`                                                       | Any value contains `,` `"` or whitespace |
| `BlankPrimaryKeyException`                                                        | A row has an empty primary key           |
| `DuplicatePrimaryKeyException`                                                    | Two rows share a primary key             |
| `IOException`                                                                     | The file cannot be read                  |

> Rows with **fewer** columns than the header are padded with `""`. Rows with **more** columns have the extra values
> silently ignored (and they are lost on the next `save()`).

---

### 3.2 Reading

#### `boolean containsRecord(String key)`

Returns `true` if a record with this primary key exists. Never throws for a missing key.

#### `Map<String, String> getRecord(String primaryKeyValue)`

Returns an **immutable copy** of the record: `column name -> value`.
Throws `RecordNotFoundException` if no record has this key.

```java
Map<String, String> r = users.getRecord("2");
String email = r.get("email");
```

#### `List<Map<String, String>> getRecords()`

Returns a copy of all records, in insertion / file order. Each record is an immutable map. There is no built-in search;
filter with streams (see [Recipes](#5-recipes)).

#### `List<String> getHeaders()`

Returns an immutable copy of the headers in column order. The first one is the primary key.

#### `String getName()` / `Path getFilePath()`

The table name as you passed it, and the resolved path of its CSV file.

#### `String toString()`

Returns a human-readable ASCII table (via `AsciiTableFormatter`). Handy for debugging:

```java
System.out.println(users);
```

> Map key order is not guaranteed. When displaying columns in order, iterate over `getHeaders()` and look each value up.

---

### 3.3 Adding

#### `void addRecord(Map<String, String> record)`

Adds a new record (in memory).

- Columns you leave out are stored as `""`.
- `null` values for non-key columns are stored as `""`.
- The map you pass is copied, so later changes to it have no effect.
- **You must include the primary key.**

| Throws                         | When                                          |
|--------------------------------|-----------------------------------------------|
| `UnknownColumnException`       | The map has a key that is not a header        |
| `InvalidCharacterException`    | A value contains `,` `"` or whitespace        |
| `BlankPrimaryKeyException`     | The primary key is `""`                       |
| `DuplicatePrimaryKeyException` | A record with this primary key already exists |

```java
users.addRecord(Map.of("id", "3","name","Omar"));
```

---

### 3.4 Updating

#### `void updateRecord(String primaryKeyValue, Map<String, String> updates)`

Changes the given columns of an existing record (in memory). Only the columns in `updates` change.

| Throws                    | When                                      |
|---------------------------|-------------------------------------------|
| `RecordNotFoundException` | No record has this primary key            |
| `CsvTableException`       | `updates` contains the primary key column |

```java
users.updateRecord("3",Map.of("name", "Omar_K","email","omar@example.com"));
```

> ⚠️ `updateRecord` currently does **not** validate the update values or column names.
> See [Known Limitations](#6-known-limitations--gotchas) before passing user input to it.

---

### 3.5 Deleting

#### `boolean deleteRecord(String key)`

Removes the record with this primary key. Returns `true` if something was removed and `false` if no such record existed
(it does **not** throw).

---

### 3.6 Saving

#### `void save() throws IOException`

Rewrites the entire CSV file from memory: the header line followed by every record, in column order, UTF-8 encoded.
Creates parent directories if needed and **overwrites** the existing file.

> The save is not atomic and the class is not thread-safe. Don't share one `CsvTable` between threads without your own
> locking, and don't open the same file from multiple `CsvTable` instances that both save.

---

## 4. Exception Reference

All exceptions live in `repository.exception` and are unchecked.

```
RuntimeException
└── CsvTableException
    ├── InvalidCharacterException
    ├── InvalidPrimaryKeyException
    │   ├── BlankPrimaryKeyException
    │   └── DuplicatePrimaryKeyException
    ├── InvalidSchemaException
    │   ├── InvalidHeaderException
    │   │   ├── BlankHeaderException
    │   │   └── DuplicateHeaderException
    │   └── MissingHeadersException
    ├── NoSuchTableException
    ├── RecordNotFoundException
    ├── TableAlreadyExistsException
    └── UnknownColumnException
```

| Exception                      | Meaning                                                                                   | Thrown by                       |
|--------------------------------|-------------------------------------------------------------------------------------------|---------------------------------|
| `CsvTableException`            | Base class. Also used for a blank table name and for an attempt to update the primary key | all, `updateRecord`             |
| `InvalidCharacterException`    | A header or value contains `,` `"` or whitespace                                          | `create`, `open`, `addRecord`   |
| `InvalidPrimaryKeyException`   | Parent of the two primary-key errors below                                                | (catch-all for key problems)    |
| `BlankPrimaryKeyException`     | Primary key is empty                                                                      | `open`, `addRecord`             |
| `DuplicatePrimaryKeyException` | Primary key already used                                                                  | `open`, `addRecord`             |
| `InvalidSchemaException`       | Parent of all header-structure errors                                                     | (catch-all for schema problems) |
| `InvalidHeaderException`       | Parent of the two header errors below                                                     | (catch-all for header problems) |
| `BlankHeaderException`         | A header is `null` or empty                                                               | `create`, `open`                |
| `DuplicateHeaderException`     | The same header appears twice                                                             | `create`, `open`                |
| `MissingHeadersException`      | No headers at all (empty list / empty file)                                               | `create`, `open`                |
| `NoSuchTableException`         | The CSV file does not exist                                                               | `open`                          |
| `TableAlreadyExistsException`  | The CSV file already exists                                                               | `create`                        |
| `RecordNotFoundException`      | No record with this primary key                                                           | `getRecord`, `updateRecord`     |
| `UnknownColumnException`       | The column is not in the headers                                                          | `addRecord`                     |

### Catching strategy

Catch the most specific type first, then the parents:

```java
try{
CsvTable t = CsvTable.open("users");
    t.

addRecord(Map.of("id", "5","name","Mona"));
        t.

save();

}catch(
NoSuchTableException e){
        System.err.

println("Table not found, create it first.");
}catch(
InvalidPrimaryKeyException e){          // Blank + Duplicate
        System.err.

println("Bad primary key: "+e.getMessage());
        }catch(
InvalidSchemaException e){              // headers problems
        System.err.

println("Bad file structure: "+e.getMessage());
        }catch(InvalidCharacterException |
UnknownColumnException e){
        System.err.

println("Bad data: "+e.getMessage());
        }catch(
CsvTableException e){                   // anything else from the library
        System.err.

println("CsvTable error: "+e.getMessage());
        }catch(
IOException e){
        System.err.

println("I/O error: "+e.getMessage());
        }
```

---

## 5. Recipes

### 5.1 Open the table, or create it if missing

```java
CsvTable users;
try{
users =CsvTable.open("users");
        }catch(NoSuchTableException e){
        users=CsvTable.create("users",List.of("id","name","email"));
        }
```

### 5.2 Use a custom directory

```java
Path dir = Path.of("C:/myapp/data");
CsvTable orders = CsvTable.create("orders", dir, List.of("orderId", "customer", "total"));
CsvTable same = CsvTable.open("orders", dir);
```

### 5.3 Insert or update (upsert)

```java
String id = "7";
if(users.

containsRecord(id)){
        users.

updateRecord(id, Map.of("name", "Nour"));
        }else{
        users.

addRecord(Map.of("id", id, "name","Nour"));
        }
        users.

save();
```

### 5.4 Search / filter

```java
List<Map<String, String>> gmailUsers = users.getRecords().stream().filter(r -> r.get("email").endsWith("@gmail.com")).toList();
```

### 5.5 Print rows in column order

```java
for(Map<String, String> row :users.

getRecords()){
StringBuilder sb = new StringBuilder();
    for(
String h :users.

getHeaders()){
        sb.

append(row.get(h)).

append(" | ");
    }
            System.out.

println(sb);
}
```

### 5.6 Sanitize free-text input before storing it

Since spaces and commas are forbidden, convert user text yourself:

```java
static String sanitize(String s) {
    return s == null ? "" : s.replaceAll("[,\"\\s]+", "_");
}

users.

addRecord(Map.of("id", "8","name",sanitize("Ahmed Mohamed")));   // Ahmed_Mohamed
```

### 5.7 Safe update helper (works around the missing validation)

```java
static void safeUpdate(CsvTable t, String key, Map<String, String> updates) {
    for (Map.Entry<String, String> e : updates.entrySet()) {
        if (!t.getHeaders().contains(e.getKey()))
            throw new IllegalArgumentException("Unknown column: " + e.getKey());
        if (e.getValue() == null || !e.getValue().matches("[^,\"\\s]*"))
            throw new IllegalArgumentException("Invalid value for " + e.getKey());
    }
    t.updateRecord(key, updates);
}
```

---

## 6. Known Limitations & Gotchas

**By design**

- **No quoting / escaping.** Values can never contain commas, double quotes, or whitespace. Whitespace also includes
  trailing spaces, so a hand-edited CSV with stray spaces will fail to open with `InvalidCharacterException`.
- **No query engine, no types.** Every value is a `String`. Searching, sorting and numeric conversion are up to you.
- **Whole file in memory.** Fine for small and medium data, not for huge files.
- **`save()` rewrites the whole file** and is not atomic. Not thread-safe either.
- **No auto-save.** Forgetting `save()` means losing your changes.

**Behaviors to be aware of (worth fixing in the class)**

1. **`addRecord` without the primary key throws `NullPointerException`**, not `BlankPrimaryKeyException`. Always include
   the key column.
2. **`updateRecord` does not validate its input.**
    - A value containing `,` or whitespace is accepted in memory, then corrupts the file on `save()` (columns shift, or
      the next `open()` fails).
    - A `null` value is stored as `null`, which makes `getRecord()` / `getRecords()` throw `NullPointerException` and
      would be written as the text `null`.
    - An unknown column name does **not** throw `UnknownColumnException`. It silently adds an extra key (with value
      `""`) to the in-memory record. It is not written to disk because `save()` only writes known headers, but it will
      show in `getRecord()`.
3. **Extra columns in a CSV row are silently dropped** on `open()`, and the data is gone after the next `save()`.
4. **Blank primary key is effectively only `""`.** A whitespace-only key fails earlier with `InvalidCharacterException`.
5. **`containsRecord`, `getRecord`, `updateRecord`, `deleteRecord` do a linear scan.** That is fine for small tables,
   but it gets slow with many thousands of rows.

Until points 1–3 are fixed in the class, use the `safeUpdate` helper above and always include the primary key.

---

## 7. Cheat Sheet

| Task                    | Code                                             |
|-------------------------|--------------------------------------------------|
| Create table            | `CsvTable.create("t", List.of("id","a","b"))`    |
| Create in custom folder | `CsvTable.create("t", dir, List.of("id","a"))`   |
| Open table              | `CsvTable.open("t")` / `CsvTable.open("t", dir)` |
| Exists?                 | `t.containsRecord("1")`                          |
| Get one                 | `t.getRecord("1")`                               |
| Get all                 | `t.getRecords()`                                 |
| Add                     | `t.addRecord(Map.of("id","1","a","x"))`          |
| Update                  | `t.updateRecord("1", Map.of("a","y"))`           |
| Delete                  | `t.deleteRecord("1")` → `true` / `false`         |
| Column names            | `t.getHeaders()`                                 |
| Print                   | `System.out.println(t)`                          |
| Save to disk            | `t.save()`                                       |
