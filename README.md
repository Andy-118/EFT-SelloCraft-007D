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

### EA1: Explicacion de jerarquía, interfaz, encapsulamiento, polimorfismo y decisiones del modelo propio.
Jerarquía. OrdenSello es una clase abstracta con lo común a toda solicitud: código, descripción, cantidad, estado y comprador. SelloManual y SelloAutomatico heredan de ella y agregan sus datos propios. Es abstracta porque no existe una solicitud genérica y así obliga a cada subtipo a definir su costo.

Interfaz. Resumible declara obtenerResumen(), y cada subtipo lo cumple con sus datos. Es una interfaz de negocio ("sé describirme"), distinta de la interfaz DAO ("sé guardar y leer").

Encapsulamiento. Los atributos son private y se accede por getters y setters. El codigo es final y no tiene setter, así que es inmutable después del registro. Las reglas se validan en Validador, no en la pantalla.

Polimorfismo. Cada subtipo redefine calcularValor(). La tabla trabaja con un ObservableList<OrdenSello> y llama calcularValor() sin saber si es manual o automático. Por ejemplo, SEL-0001 da 2 × 10 × 150 = $3.000 y SEL-0002 da 3 × (3.500 + 500) = $12.000.
### EA2: Explicacion de responsabilidades MVC, eventos, navegación, ObservableList y comunicación con Repository.
Responsabilidades. El modelo guarda datos y calcula. La vista (FXML y CSS) solo describe la pantalla. El controlador reacciona a eventos y actualiza componentes. El Repository es el único punto de acceso a datos y el DAO ejecuta el SQL. El controlador no contiene SQL.

Eventos. initialize() configura todo al cargar la vista. Los botones usan onAction="#onGuardar" y similares. Además hay listeners: el de txtBuscar hace la búsqueda en tiempo real y el de cmbTipo habilita solo los campos del tipo elegido.

Navegación. El formulario es una ventana modal con showAndWait(). Recibe el repositorio y la solicitud a editar por constructor (setControllerFactory). Al cerrarse, la ventana principal pregunta isGuardado() y se refresca.

ObservableList. La tabla está enlazada con setItems(solicitudes). Cada vez que cambian los datos se hace solicitudes.setAll(...) y la tabla se redibuja sola.

Comunicación con Repository. Los controladores solo conocen SelloRepository. Este recibe OrdenDAO y CompradorDAO como interfaces, y la implementación MySQL se crea solo en Main.

### EA3: Demostracion  del recorrido desde una acción de usuario hasta DAO, base de datos, MER y consultas parametrizadas.
Recorrido al presionar Guardar:

onGuardar() en el controlador.
construirOrden() crea el SelloManual o SelloAutomatico.
SelloRepository.registrar() valida, revisa que el código no exista y aplica el límite de 5 solicitudes (R2).
MySqlOrdenDAO.insertar() hace los INSERT con PreparedStatement dentro de una transacción.
MySQL aplica sus restricciones.
Si no hubo error, el formulario se cierra y MainController.refrescar() actualiza la ObservableList, y con ella la tabla. Si hubo error, se muestra el mensaje y no se actualiza nada.

MER. comprador se relaciona 1 a N con orden_sello, y esta tiene sello_manual y sello_automatico como tablas de subtipo. Se separó así para no tener columnas vacías y no perder información de ningún subtipo. Las claves primarias y foráneas evitan solicitudes huérfanas, y los CHECK y ENUM protegen los datos aunque se entre sin la aplicación.

Consultas parametrizadas. Todo el SQL usa PreparedStatement con ?, nunca valores concatenados. Así, si alguien escribe ' OR '1'='1 en el buscador, se trata como texto y no como parte de la instrucción: se evita la inyección SQL. Los recursos se cierran con try-with-resources.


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
