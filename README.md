# HealthNet – Intelligent Hospital Resource Management System

A console-based Java DSA project covering all 6 modules described in the project brief.

## How to run in Eclipse
1. Eclipse → File → Import → General → Existing Projects into Workspace.
2. Select this folder (`HealthNet`) and click Finish. Eclipse will auto-detect `.project`/`.classpath`.
3. In the Package Explorer, open `src/com/healthnet/ConsoleApp.java`.
4. Right-click it → Run As → Java Application.
5. Use the on-screen numeric menu to try each module.

Requires JDK 8+ (project uses plain `java.util`/`java.io`, no external libraries).

## Module → File Map
| Module | Topic | Files |
|---|---|---|
| M1 | BST, AVL Tree | `m1/BST.java`, `m1/AVLTree.java` |
| M2 | B-Tree, B+ Tree, Segment Tree, Fenwick Tree | `m2/*.java` |
| M3 | Graph, BFS, DFS, MST (Prim) | `m3/*.java` |
| M4 | Dijkstra, Bellman-Ford, Floyd-Warshall, Topological Sort | `m4/*.java` |
| M5 | Merge / Quick / Heap / Counting / Radix Sort | `m5/SortingAlgorithms.java` |
| M6 | Activity Selection, Fractional & 0/1 Knapsack, Edit Distance, LCS | `m6/ResourceAllocator.java` |

`model/Patient.java` and `model/MedicalRecord.java` are the shared domain objects used across modules.
`ConsoleApp.java` is the single entry point that wires everything into one menu-driven demo.

## Connecting to PostgreSQL (pgAdmin `ps_db`)

The app now persists Patients & Medical Records (Module 1) to a real Postgres database
instead of pure in-memory data, using plain JDBC (no frameworks).

### 1. Download the JDBC driver
Go to https://jdbc.postgresql.org/download/, download the latest `postgresql-x.x.x.jar`,
rename it to `postgresql.jar`, and drop it into the `lib/` folder of this project
(replacing the placeholder text file).

### 2. Add it to Eclipse's build path
Right-click the project → Build Path → Configure Build Path → Libraries tab →
Add JARs... → select `lib/postgresql.jar` → Apply and Close.
(The `.classpath` file already points at `lib/postgresql.jar`, so this step may already
show it as resolved once the jar is physically there.)

### 3. Confirm your DB credentials
Open `src/com/healthnet/db/DBConnection.java` and check these three lines match your
pgAdmin setup:
```java
private static final String URL = "jdbc:postgresql://localhost:5432/ps_db";
private static final String USER = "postgres";   // <-- your pgAdmin login role
private static final String PASSWORD = "2007";
```
If your pgAdmin server uses a different username (check in pgAdmin under
Servers → your server → Properties → Connection), change `USER` to match.

### 4. Run it
Run `ConsoleApp.java` as before. On first run it will:
- Auto-create `patients` and `medical_records` tables in `ps_db` if they don't exist
  (same as `schema.sql` at the project root, which you can also run manually in
  pgAdmin's Query Tool if you want to see it happen yourself).
- Seed 3 sample patients + records if the table is empty.
- From then on, Module 1 → "Insert Patient" writes straight into `ps_db`, and every
  time you restart the app it reloads patients from the database instead of starting
  fresh — so your data now actually persists.

You can verify it worked by opening pgAdmin → ps_db → Schemas → public → Tables →
right-click `patients` → View/Edit Data → All Rows.

This package was cleaned up from the original submission: a half-finished web/REST server
and some unrelated leftover files (presentations, scratch images, a recovery script) were
removed since they were not part of the DSA scope and one file was truncated/non-compiling.
Everything that remains is the complete, self-contained Java console application.
