# Logisim (Maven) — Java 21 + JDBC + Swing + PostgreSQL

- Swing-based UI to manage Projects and Circuits
- JDBC DAOs for Project and Circuit
- PostgreSQL SQL schema & db init script

## Getting started

1. Ensure you have JDK 21 installed and configured as your `JAVA_HOME`.
2. Install PostgreSQL and create a database and user, or use the `db/init-db.sh` script.
   - Default DB connection values in code are:
     - URL: `jdbc:postgresql://localhost:5432/logisimdb`
     - user: `abdullah` (set to your system username if desired)
     - password: `12345`
3. Set environment variables to override DB details if needed:
   - `DB_URL`, `DB_USER`, `DB_PASSWORD`

4. Initialize database schema (example):

```bash
# Adjust environment variables if needed
export DB_USER=logisim
export DB_PASSWORD=logisim
export DB_URL=jdbc:postgresql://localhost:5432/logisimdb


### Running DB migrations automatically
The application runs Flyway migrations from the `sql/` folder on startup by default. If you prefer to run migrations manually, either use the `db/init-db.sh` script or set `SKIP_MIGRATIONS=true` to bypass them.

```bash
# Run migrations via script
bash db/init-db.sh

# Or skip automatic migrations when running the app
export SKIP_MIGRATIONS=true
java -jar logisim/target/logisim-1.0-SNAPSHOT-shaded.jar
```
# Run schema script
bash db/init-db.sh
```

5. Build and run the app:

```bash
mvn -f logisim/pom.xml clean package
java -jar logisim/target/logisim-1.0-SNAPSHOT.jar
```

## Using the Design UI
Once the app starts, you'll see a basic Swing UI with a left pane for projects and circuits and a right design canvas:
- Use the **New Project** button to create projects.
- Select a project and **New Circuit** to create circuits.
- Use the palette buttons at the top to place **AND/OR/NOT/XOR/SWITCH/LED/MODULE** components on the canvas (click to place).
- Use **CONNECT** then click a source component then a target component to add a connector/wire.
- Use **Simulate** to evaluate the current circuit and view LED states.
- Use **Truth Table** to compute a complete truth table for the current circuit.
- Use **Export PNG** to save a snapshot of the canvas to a file named `circuit.png` (in your working directory).
- Use **Save Circuit** to save the current canvas to the database.

Notes:
- Double-click a component to edit properties (e.g. set a switch state or module reference ID).
- The **Module** component is a placeholder that can be linked to another circuit by setting its referenced circuit ID.

## Notes
- This example prioritizes simplicity. For production apps:
  - Use a connection pool (HikariCP)
  - Use a proper migration tool (Flyway/Liquibase)
  - Add transaction handling and better error logging
  - Add test coverage for DAO methods

## Default Java Version
The project uses Java 21. If your environment doesn't default to Java 21, ensure you have JDK 21 installed and set `JAVA_HOME` accordingly.
