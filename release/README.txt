ZURE - Data Diff Tool (Release Package)
======================================

This directory contains a runnable ZURE distribution.

ZURE compares query results between two systems
(e.g. RDB to RDB) and generates an HTML diff report.

--------------------------------------------------
Directory Structure
--------------------------------------------------

release/
  bin/        : Startup scripts
  lib/        : ZURE executable JAR (place zure.jar here)
  drivers/    : JDBC driver JARs (NOT bundled)
  config/
    usecases/ : YAML config files
  result/     : Generated HTML reports

--------------------------------------------------
Setup
--------------------------------------------------

1. Copy the ZURE JAR file
   Place the built JAR into:

     lib/zure.jar

2. Add JDBC driver(s)
   Place required JDBC driver JARs into:

     drivers/

   Example:
     - postgresql-42.x.x.jar
     - mysql-connector-j-x.x.x.jar
     - ojdbc11.jar

   (Drivers are NOT bundled due to license differences.)

3. Prepare config file
   Put your YAML config under:

     config/usecases/

   Example:
     example.yml

--------------------------------------------------
Run
--------------------------------------------------

Windows:
  bin\zure.bat example.yml

macOS / Linux:
  bin/zure example.yml

--------------------------------------------------
Output
--------------------------------------------------

- HTML reports are generated under:
    result/

- File name format:
    <usecase>_yyyyMMddHHmmss.html

--------------------------------------------------
Notes
--------------------------------------------------

- Working directory must be this release directory.
- Multiple JDBC drivers can coexist in drivers/.
- ZURE executes SQL exactly as written in the config.
- Only DB product name and executed SQL appear in reports.
  (No credentials are included.)

--------------------------------------------------
License
--------------------------------------------------

MIT License

--------------------------------------------------
Project
--------------------------------------------------

GitHub:
  https://github.com/your-org/zure

Provided by:
  株式会社1988
