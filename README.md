# DSY1102 / EVALUACIÓN FINAL TRANVERSAL
# Caso 26 · SelloCraft
###  Sistema de gestión de taller de sellos personalizados
#### Evaluación Final Transversal · 2026-2 · Sección 007D · Caso asignado

## Identificación del equipo y asignación
#### Integrante 1: Andrés Álvarez Villalobos
#### Sección: 007D Fecha: 11-12-2026
#### URL del repositorio público:  https://github.com/Andy-118/sellos-app.git
#### Variantes asignadas por el docente: R2 / I2
#### Docente: Ricardo Gonzalez Vejar


## Contexto del texto
El caso es un sistema para gestionar solicitudes de sellos. EL software a exponer es de  una empresa que fabrica sellos y necesita llevar el control de los pedidos que le hacen sus clientes.
Qué es una solicitud (la "orden de sello")
Es un pedido de sellos con un código (SEL-0001), una descripción, una cantidad de unidades (1 a 100) y un estado (Pendiente, En proceso o Finalizada). Todo pedido nuevo parte en Pendiente. Hay dos tipos de sello:

SelloManual: se arma con caracteres (1 a 500) y un material, goma o polímero. El costo es unidades × caracteres × tarifa ($50 la goma, $150 el polímero).
SelloAutomatico: tiene un tamaño (pequeño $2.000 o grande $3.500) y una tinta (negra +$0 o color +$500). El costo es unidades × (tarifa del tamaño + recargo de la tinta).

Quién pide: el Comprador
Es el cliente, con un código único (ENT-0001), un nombre y un correo válido. Un comprador puede tener muchas solicitudes, pero cada solicitud pertenece a un solo comprador.

Qué debe hacer el programa
Es una aplicación de escritorio en JavaFX conectada a MySQL, con estas funciones:

Registrar una solicitud en una ventana secundaria, eligiendo un comprador existente o creándolo en ese momento.
Mostrar todas las solicitudes en una tabla, con su valor calculado.
Buscar en tiempo real por código o por nombre del comprador.
Editar (con el código bloqueado) y eliminar con confirmación.
Habilitar solo los campos del tipo de sello elegido.
Guardar todo en la base de datos, de modo que los datos sigan ahí al cerrar y abrir.

Las dos variantes que les asignaron

##### R2: un comprador no puede tener más de 5 solicitudes, contando todos los estados.
##### I2: cada estado se ve con un estilo distinto en las filas de la tabla.

Qué evalúan (por eso la guía tiene esas secciones)

EA1: que sepas programación orientada a objetos (herencia, interfaz, encapsulamiento y polimorfismo).
EA2: que sepas la arquitectura JavaFX con MVC.
EA3: que sepas diseñar la base de datos y conectarla de forma segura.
Git: que se vea con claridad qué aportó cada integrante de la pareja.


## Solicitudes de sellos (DSY1102) – JavaFX + MySQL

 Cómo ejecutar en IntelliJ IDEA
1. Ejecuta `src/main/resources/sql/schema.sql` en MySQL (Workbench o consola). Crea la BD `sellos_db`, las tablas y datos ficticios.
2. En `db/ConexionBD.java` ajusta usuario y clave (por defecto `root` / `root`) o define las variables de entorno `DB_USER` y `DB_PASSWORD`.
3. IntelliJ: File > Open > selecciona `pom.xml` > "Open as Project". Espera a que Maven descargue las dependencias (JDK 21).
4. Maven (panel derecho) > Plugins > javafx > `javafx:run`. O por terminal: `mvn clean javafx:run`.

Si al iniciar aparece "No suitable driver", agrega `requires mysql.connector.j;` en `module-info.java`.

 Modelo de datos (MER)
comprador (PK codigo) 1 ──── 0..N orden_sello (PK codigo, FK comprador_codigo)
orden_sello 1 ──── 0..1 sello_manual (PK/FK codigo)  |  orden_sello 1 ──── 0..1 sello_automatico (PK/FK codigo)

Capas
model · exception · util (Validador) · db (ConexionBD) · dao (interfaces + MySQL) · repository (SelloRepository) · controller · resources (FXML, CSS, SQL)
