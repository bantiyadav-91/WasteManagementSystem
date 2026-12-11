# Waste Management System

A desktop application for a BCA final-year project. It records waste categories, collection areas and collection loads for a fictitious council, Greenfield Municipal Council. The interface is Java Swing. The database is MySQL. Charts use JFreeChart.

The project has five modules:

1. Login and dashboard
2. Waste category management
3. Area and collection point management
4. Waste collection management
5. Reports and analytics

## What you need

- JDK 17
- MySQL 8, or a compatible MySQL server
- MySQL Workbench, or another client that can run a SQL script
- The libraries already stored in `lib`:
  - `flatlaf-3.5.4.jar`
  - `jfreechart-1.5.4.jar`
  - `mysql-connector-j-8.4.0.jar`

NetBeans, IntelliJ IDEA or Eclipse can open this folder as a Java project. Add `lib` to the module path or classpath, mark `src` as the source root, and set the working directory to this folder so `config/db.properties` is found.

## Create the database

1. Start MySQL.
2. Open `database/waste_management_db.sql` in MySQL Workbench.
3. Execute the whole script. It creates `waste_management_db`, the four tables, and the sample rows.
4. If the MySQL account is not `root` with an empty password, edit `config/db.properties`.

```properties
jdbc.url=jdbc:mysql://localhost:3306/waste_management_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
jdbc.username=root
jdbc.password=
```

## Run the application

On Windows, from this folder:

```bat
compile.bat
run.bat
```

The compile script writes class files to `out`. The run script starts:

```text
java -cp "out;lib/*" com.wastemanagement.WasteManagementApp
```

The working directory must be this folder.

## Sample logins

These accounts are fictitious and are inserted by the SQL script.

| Username | Password | Role | Status |
| --- | --- | --- | --- |
| admin | Admin@123 | Admin | Active |
| staff | Staff@123 | Staff | Active |
| inspector | Inspect@123 | Staff | Inactive |

The inactive account is rejected after the password matches. It is included so the status check can be demonstrated. The login form shows only the two active accounts.

Passwords are stored as SHA-256 hashes of the prefix `WMS-ACADEMIC-SALT-v1:` plus the password. This is appropriate for a classroom project. A public system should use a slow password hash.

## Roles

An Admin may add, update and delete categories and areas. A Staff user may view and search that master data. Both roles may record collections, open the dashboard and export reports. There is no screen for creating users.

## How the kilogram total is calculated

Completed waste means records whose status is Collected or Processed. Pending records are counted on the dashboard, and they appear in the record table, but their kilograms are left out of the total and out of the charts. On the supplied sample this is 8,400.00 kg from 44 completed records. Eight records are pending.

A collection date cannot be in the future. The sample ends on 31 October 2026. If the laboratory clock is set earlier than a sample date, editing that row will be rejected until the date is changed.

## Documentation tools

These two commands are for preparing figures. They are not extra modules.

```text
java -cp "out;lib/*" com.wastemanagement.WasteManagementApp --export-charts docs/charts
java -cp "out;lib/*" com.wastemanagement.WasteManagementApp --render-screens docs/screens
```

`--export-charts` reads `database/chart_totals.csv`. `--render-screens` paints the Swing windows from the sample CSV files. Neither command opens MySQL.

A separate check also runs without MySQL:

```text
java -cp out com.wastemanagement.test.ValidationSelfTest
```

## Student details

Replace the placeholders in the report and the presentation before submission:

- [Student Name]
- [Roll Number]
- [College Name]
- [University Name]
- [Project Guide Name]
- Academic session 2025-2026
