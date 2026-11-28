# Parcial 3 CPN135 — Backend

API REST de procesamiento y consulta de archivos. Usa Java 21, Spring Boot 3.5.5, MariaDB mediante `JdbcTemplate` y Amazon S3 mediante AWS SDK for Java v2.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/health` | Health check sin conexión a la base de datos. |
| `POST` | `/api/archivos/upload` | Recibe un archivo PNG o PDF como multipart en el campo `file`. |
| `GET` | `/api/archivos` | Lista archivos por fecha de subida descendente e id descendente. |
| `GET` | `/api/archivos/{id}` | Consulta un archivo por id. |
| `GET` | `/api/archivos/{id}/download` | Descarga el archivo procesado desde el bucket de salida. |

Las respuestas de error contienen `error` y `message`. La subida valida el tipo con magic bytes, no con la extensión ni el Content-Type declarado.

## Variables de entorno

| Variable | Uso | Valor local predeterminado |
|---|---|---|
| `DB_PASSWORD` | Contraseña de MariaDB (requerida; no tiene valor predeterminado). | — |
| `DB_HOST` | Host de MariaDB. | `127.0.0.1` |
| `DB_PORT` | Puerto de MariaDB. | `3307` |
| `CORS_ALLOWED_ORIGINS` | Orígenes CORS permitidos, separados por comas. | `http://localhost:4200` |

Las credenciales AWS se obtienen mediante la cadena de proveedores predeterminada del SDK (perfil de AWS CLI en local y rol de instancia en Elastic Beanstalk).

## Ejecución local

1. Levanta el túnel SSH a la VPC, exponiendo MariaDB en `127.0.0.1:3307`.
2. Configura `DB_PASSWORD` en el entorno del proceso. Configura el perfil AWS local con `aws configure` si vas a probar operaciones S3.
3. Ejecuta:

   ```powershell
   $env:DB_PASSWORD = "<contraseña>"
   .\mvnw.cmd spring-boot:run
   ```

El API queda disponible en `http://localhost:5000`. El endpoint `/api/health` no requiere MariaDB ni AWS.

## Pruebas y empaquetado

```powershell
.\mvnw.cmd test
.\mvnw.cmd -DskipTests package
```

El JAR ejecutable se genera en `target/parcial3-backend-1.0.0.jar`.

## Despliegue en Elastic Beanstalk

- Plataforma: **Corretto 21** (Java SE).
- Procfile: `web: java -Xms128m -Xmx512m -jar target/parcial3-backend-1.0.0.jar`.
- Rol de servicio: `parcial3-beanstalk-service-role`.
- Perfil de instancia: `parcial3-beanstalk-ec2-role`.
- Grupo de seguridad: `parcial3-beanstalk-sg`.
- Base de datos privada: `10.0.7.75:3306`; inyectar `DB_HOST=10.0.7.75`, `DB_PORT=3306` y `DB_PASSWORD` como variables de entorno.
- Configura el health check de Elastic Beanstalk en `/api/health`.
- El rol de instancia debe proporcionar acceso a los buckets `parcial3-entrada-cpn135-gt02` y `parcial3-salida-cpn135-gt02`. No se configuran llaves estáticas en la aplicación.
