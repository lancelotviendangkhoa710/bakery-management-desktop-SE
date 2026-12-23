# 3K Bakery Management System

A desktop application for day-to-day bakery operations, built with JavaFX and Oracle Database. It brings sales, orders, inventory, production, staff, and reporting into a single workspace.

![3K Bakery dashboard](docs/screenshots/dashboard.png)

## Overview

3K Bakery supports the workflows of a bakery team, from taking an order and recording payment to managing stock and monitoring production. Access to screens and actions is controlled by employee roles.

| Area | Capabilities |
| --- | --- |
| Sales and orders | Point-of-sale orders, custom cake orders, deposits, order tracking, and invoices |
| Inventory | Ingredients, suppliers, goods receipts, stock movements, and inventory reports |
| Production | Kitchen order tracking and product and recipe management |
| Customers | Customer records, purchase history, and membership information |
| Staff and finance | Employee access, work shifts, cash reconciliation, and income and expense records |
| Reporting | Operational dashboards and reports generated with JasperReports |

## Screenshots

The following screens show the application with demo data. The interface is currently in Vietnamese.

| Point of sale | Inventory management |
| --- | --- |
| ![Point-of-sale screen](docs/screenshots/point-of-sale.png) | ![Ingredient inventory screen](docs/screenshots/inventory.png) |

**Business reporting**

![Business reports screen](docs/screenshots/reports.png)

## Technology

- **Java 21** and **JavaFX 21.0.7** for the desktop application
- **Oracle Database** and Oracle JDBC for persistence
- **Apache Maven** for builds and dependency management
- **JasperReports**, Gson, and Apache POI for reports, data exchange, and spreadsheets
- **Model–View–Presenter (MVP)** architecture with separate service, DAO, and DTO layers

## Getting started

### Prerequisites

- JDK 21
- Apache Maven 3.8 or later
- An Oracle database with the application's schema and required database objects
- Docker Desktop, if using the restored Docker demo environment

### Run the restored demo on Windows

This shortcut is for a machine where the `bakery-oracle` container and its demo data have already been restored. It is not a fresh database installer; without that container the script stops and points to [docs/deployment.md](docs/deployment.md).

1. Start Docker Desktop and wait until the engine is ready.
2. From the project directory, run:

   ```powershell
   .\start-demo.ps1
   ```

The script selects an installed Adoptium JDK 21 when available, starts the existing Oracle container, waits for its health check, and runs the application through Maven. The demo data is stored in the `bakery-oracle-data` volume.

### Run with an existing Oracle database

A fresh clone can compile without database or email credentials:

```bash
mvn clean compile
```

Before running, copy the versioned configuration templates and fill in your own values:

```powershell
Copy-Item src/main/resources/application.properties.example src/main/resources/application.properties
Copy-Item src/main/resources/email.properties.example src/main/resources/email.properties
```

Set `db.url`, `db.user`, and `db.password` in `application.properties`. The URL uses the Oracle service format `jdbc:oracle:thin:@localhost:1521/YOUR_SERVICE_NAME`; the restored demo uses `FREEPDB1`. Database settings can also be supplied using `BAKERY_DB_URL`, `BAKERY_DB_USER`, and `BAKERY_DB_PASSWORD` environment variables, which take precedence over the file. Missing or blank database settings produce a configuration error; there are no built-in credentials.

For password-reset email, set `mail.sender.email` and `mail.sender.password` in `email.properties` and adjust the SMTP server settings for your provider. Both local `.properties` files are ignored by Git; commit only the `.example` templates. `DBConnect.java` is versioned source, and compiled `.class` files are ignored.

With the database available and the schema installed, run from the project root:

```bash
mvn clean package -DskipTests
mvn javafx:run
```

To set up Oracle from scratch on a new machine, follow [docs/deployment.md](docs/deployment.md) (in Vietnamese).

For a fresh, empty application schema, run `database/install.sql` using SQL*Plus. The installer creates the database objects and demo seed data; it is intended to run once. The schema owner needs `CONNECT`, `RESOURCE`, `CREATE VIEW`, `CREATE JOB`, and a tablespace quota. A fresh installation has been verified against an isolated Oracle Free database.

SQL files are UTF-8. Set the SQL*Plus client character set **before starting SQL*Plus** so Vietnamese seed values remain intact. In PowerShell, run from the project root:

```powershell
$env:NLS_LANG = '.AL32UTF8'
Push-Location database
sqlplus -L USERNAME@//HOSTNAME:1521/SERVICE_NAME '@install.sql'
Pop-Location
```

Enter the schema password when prompted. On Linux, use `export NLS_LANG=.AL32UTF8` before launching SQL*Plus. For Docker, pass `-e NLS_LANG=.AL32UTF8` to `docker exec` and set its working directory to the copied `database` directory. Copy SQL files directly; avoid shell pipelines that re-encode their contents. `NLS_LANG` controls the SQL*Plus client; changing session NLS settings after connecting does not repair incorrectly decoded input.

After installation, verify both compilation and seed text:

```sql
SELECT OBJECT_NAME, OBJECT_TYPE FROM USER_OBJECTS WHERE STATUS <> 'VALID';
SELECT ASCIISTR(TENTRANGTHAI) FROM TRANGTHAIDON;
SELECT ASCIISTR(TENPTTT) FROM PHUONGTHUCTT;
```

The first query should return no rows. For example, `Hủy` should appear as `H\1EE7y`; `\FFFD` indicates damaged text and requires correcting the client encoding before reinstalling into an empty test schema.

For an existing schema, stop application writes, back up the database, and run `database/migrations/20261222_finance_inventory.sql` with SQL*Plus from the application schema owner. Use UTF-8 (`NLS_LANG=AMERICAN_AMERICA.AL32UTF8`) and start SQL*Plus in `database/migrations`, then run `@20261222_finance_inventory.sql`. This single entrypoint adds the voucher payment-method column and both batch-allocation and deposit/refund ledger tables before compiling their dependent functions, triggers, procedures, and view. The older `20261222_batch_allocation.sql` and `20261222_refund_method.sql` filenames delegate to this same upgrade; no separate ordering between them is needed. Existing new structures are retained on a retry.

Oracle DDL commits independently: restore the backup if rollback is required after a failed upgrade. Check the SQL*Plus output and `USER_ERRORS` before reopening the application. Historical batch allocations and deposit/refund ledger entries are not fabricated; historical vouchers with an unknown payment method retain the previous cash treatment. Rebuild the Java application from the same revision before using it.

Batch allocations are recorded for new orders. Older orders have no allocation history: cancellation is rejected when the original batches cannot be identified, and requires a manual inventory reconciliation. Cancellation is also rejected if a recorded batch has expired. New orders require sufficient unexpired batch stock, even if the aggregate product stock is higher.

### Tests

Run the automated tests with JDK 21:

```bash
mvn -B test
```

GitHub Actions runs this command on pull requests and pushes to `main`. Tests tagged `integration` need a running Oracle database and are excluded by default. Run `DbQueryTest` with `mvn test "-Dtest=DbQueryTest" "-DexcludedGroups=none"`. Database procedures, triggers, and cash reconciliation still require separate tests against an isolated Oracle database.

## Project structure

```text
database/                      Oracle schema, constraints, functions,
                               triggers, procedures, and views
src/main/java/com/bakery/
  main/                        Application entry point
  model/dao/                   Database access
  model/dto/                   Data transfer objects
  presenters/                  View and service coordination
  services/                    Business operations
  views/                       JavaFX controllers and view interfaces
  utils/                       Shared utilities
src/main/resources/            FXML, styles, images, and report templates
demo/                          Sample data for demonstrations
docs/screenshots/              Application screenshots
```

## Team

| Member | Student ID |
| --- | --- |
| Viên Đăng Khoa | 24520847 |
| Nguyễn Hoàng Khiêm | 24520804 |
| Huỳnh Châu Anh Khoa | 24520814 |
