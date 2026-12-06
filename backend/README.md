# Backend

## Database configuration

The backend reads its PostgreSQL connection settings from environment variables:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

Set these variables in the IntelliJ run configuration for `BackendApplication`
under **Run > Edit Configurations > Environment variables**. If launching from
PowerShell, set them in the same terminal before starting Gradle:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://<host>/<database>?sslmode=require"
$env:SPRING_DATASOURCE_USERNAME = "<database username>"
$env:SPRING_DATASOURCE_PASSWORD = "<database password>"
.\gradlew.bat bootRun
```

Spring Boot does not load a `.env` file by default. Do not commit credentials or
paste them into source control, documentation, or chat. Any database password
previously committed to Git should be rotated with the database provider; editing
the current properties file does not remove it from commit history.
