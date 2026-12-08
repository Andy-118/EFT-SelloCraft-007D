# Solicitudes de sellos (DSY1102) – JavaFX + MySQL

## Cómo ejecutar en IntelliJ IDEA
1. Ejecuta `src/main/resources/sql/schema.sql` en MySQL (Workbench o consola). Crea la BD `sellos_db`, las tablas y datos ficticios.
2. En `db/ConexionBD.java` ajusta usuario y clave (por defecto `root` / `root`) o define las variables de entorno `DB_USER` y `DB_PASSWORD`.
3. IntelliJ: File > Open > selecciona `pom.xml` > "Open as Project". Espera a que Maven descargue las dependencias (JDK 21).
4. Maven (panel derecho) > Plugins > javafx > `javafx:run`. O por terminal: `mvn clean javafx:run`.

Si al iniciar aparece "No suitable driver", agrega `requires mysql.connector.j;` en `module-info.java`.

## Modelo de datos (MER)
comprador (PK codigo) 1 ──── 0..N orden_sello (PK codigo, FK comprador_codigo)
orden_sello 1 ──── 0..1 sello_manual (PK/FK codigo)  |  orden_sello 1 ──── 0..1 sello_automatico (PK/FK codigo)

## Capas
model · exception · util (Validador) · db (ConexionBD) · dao (interfaces + MySQL) · repository (SelloRepository) · controller · resources (FXML, CSS, SQL)
