# FactuGest

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![MariaDB](https://img.shields.io/badge/MariaDB-003545?style=for-the-badge&logo=mariadb&logoColor=white)

## Descripción del proyecto

FactuGest es una aplicación Android nativa destinada a la gestión de clientes, productos, facturas y albaranes de pequeñas empresas y autónomos.

Este proyecto forma parte de mi Proyecto Intermodular de segundo curso del Ciclo Superior de Desarrollo de Aplicaciones Multiplataforma (DAM).

La idea surge de una necesidad real de la empresa familiar, donde la gestión de facturas y albaranes puede resultar repetitiva y llevar bastante tiempo. Mi objetivo es desarrollar una aplicación que permita centralizar y simplificar estas tareas desde un dispositivo móvil.

Además, con este proyecto pretendo aplicar y ampliar los conocimientos adquiridos durante el ciclo, tanto de desarrollo de aplicaciones móviles como de bases de datos, diseño de interfaces y desarrollo de servicios.

## Funcionalidades previstas

- Registro e inicio de sesión de usuarios.
- Gestión de clientes.
- Gestión de productos y stock.
- Creación y consulta de albaranes.
- Creación de facturas directamente o a partir de varios albaranes.
- Cálculo automático de importes e impuestos.
- Consulta del historial de documentos.
- Búsqueda y filtrado de información.
- Gestión de estados de facturas y albaranes.
- Generación y exportación de documentos en PDF.
- Gestión de usuarios y permisos.
- Configuración de los datos de la empresa.

Los documentos se conservarán en el historial y se evitará que un mismo albarán pueda asociarse a más de una factura.

## Tecnologías

### Aplicación Android

- **Kotlin:** lenguaje principal de programación.
- **Jetpack Compose:** desarrollo de interfaces gráficas.
- **Material 3:** componentes y estilos visuales.
- **Navigation 3:** navegación entre pantallas.
- **MVVM:** arquitectura de la aplicación.
- **ViewModel y StateFlow:** gestión del estado, previstos para el desarrollo de las funcionalidades.
- **Gradle:** gestión de dependencias y compilación.

### Backend y base de datos

Para las siguientes fases del proyecto está previsto utilizar:

- **Spring Boot:** desarrollo de una API REST.
- **Hibernate / JPA:** acceso a los datos.
- **MariaDB:** almacenamiento de la información.
- **Retrofit:** comunicación entre Android y la API REST.

La aplicación Android no se conectará directamente a la base de datos, sino que utilizará una API como intermediaria.

### Herramientas de desarrollo

- Android Studio.
- Figma.
- Git.
- GitHub.

## Arquitectura

He decidido utilizar una arquitectura MVVM junto con una separación por capas para mantener el código organizado y facilitar su mantenimiento a medida que crezca la aplicación.

El proyecto está dividido principalmente en tres capas:

- **Domain:** contiene los modelos, las interfaces de los repositorios y la lógica de negocio.
- **Data:** se encargará de obtener, almacenar y gestionar los datos de la aplicación.
- **UI:** contiene las pantallas, los componentes visuales, la navegación y los ViewModels.

De esta forma, puedo desarrollar cada parte de manera independiente y evitar que toda la lógica de la aplicación dependa directamente de las interfaces gráficas.

## Estructura del proyecto

```text
app/src/main/java/com/example/factugest/
│
├── data/
│   ├── fake/
│   │   ├── FakeClientRepository.kt
│   │   ├── FakeProductRepository.kt
│   │   ├── FakeUserRepository.kt
│   │   ├── FakeDeliveryNoteRepository.kt
│   │   └── FakeInvoiceRepository.kt
│   ├── local/
│   ├── mapper/
│   ├── remote/
│   └── repository/
│
├── domain/
│   ├── model/
│   │   ├── Client.kt
│   │   ├── ClientInput.kt
│   │   ├── Product.kt
│   │   ├── ProductInput.kt
│   │   ├── User.kt
│   │   ├── UserInput.kt
│   │   ├── UserRole.kt
│   │   ├── Invoice.kt
│   │   ├── InvoiceInput.kt
│   │   ├── InvoiceLine.kt
│   │   ├── InvoiceStatus.kt
│   │   ├── InvoiceFromNotesInput.kt
│   │   ├── DeliveryNote.kt
│   │   ├── DeliveryNoteInput.kt
│   │   ├── DeliveryNoteLine.kt
│   │   ├── DeliveryNoteStatus.kt
│   │   ├── InvoiceDeliveryNote.kt
│   │   ├── DocumentType.kt
│   │   ├── DocumentLineInput.kt
│   │   ├── DocumentTotals.kt
│   │   └── VatBreakdown.kt
│   │
│   ├── repository/
│   │   ├── ClientRepository.kt
│   │   ├── ProductRepository.kt
│   │   ├── UserRepository.kt
│   │   ├── DeliveryNoteRepository.kt
│   │   └── InvoiceRepository.kt
│   │
│   ├── usecase/
│   │   └── CalculateDocumentTotals.kt
│   │
│   └── validation/
│       └── DecimalValidator.kt
│
├── ui/
│   ├── components/
│   ├── navigation/
│   ├── screens/
│   │   ├── admin/
│   │   ├── auth/
│   │   ├── clients/
│   │   ├── documents/
│   │   │   ├── create/
│   │   │   └── detail/
│   │   ├── home/
│   │   ├── products/
│   │   ├── profile/
│   │   └── settings/
│   ├── theme/
│   ├── FactuGestApp.kt
│   └── FactuGestViewModel.kt
│
├── di/
├── util/
└── MainActivity.kt
```

Algunos paquetes todavía están vacíos, ya que he preparado la estructura inicial para ir incorporando las funcionalidades de forma progresiva.

## Modelos de datos

Los modelos de datos se encuentran dentro de `domain/model` y están basados en el modelo relacional de la base de datos que he diseñado para el proyecto.

| Modelo | Descripción |
|---|---|
| `Client` | Información de los clientes. |
| `Product` | Información, precios y stock de los productos. |
| `User` | Datos de los usuarios. |
| `UserRole` | Roles y tipos de usuario. |
| `Invoice` | Información general de una factura. |
| `InvoiceLine` | Líneas de productos de una factura. |
| `InvoiceStatus` | Estados de una factura. |
| `DeliveryNote` | Información general de un albarán. |
| `DeliveryNoteLine` | Líneas de productos de un albarán. |
| `DeliveryNoteStatus` | Estados de un albarán. |
| `InvoiceDeliveryNote` | Relación entre facturas y albaranes. |
| `DocumentType` | Tipos de documentos disponibles. |

He utilizado clases de datos (`data class`) con atributos inmutables para representar la información y enumeraciones (`enum class`) para definir los roles, estados y tipos de documentos.

Para los valores económicos y las cantidades utilizo `BigDecimal`, evitando los problemas de precisión que pueden aparecer al utilizar tipos como `Double`.

## Base de datos

La base de datos ha sido diseñada utilizando MariaDB y está formada por las siguientes tablas:

- Usuario
- Cliente
- Producto
- Albaran
- Factura
- DetalleAlbaran
- DetalleFactura
- FacturaAlbaran

El diseño permite crear facturas directamente o a partir de uno o varios albaranes, manteniendo las relaciones entre los documentos y evitando la facturación duplicada de un mismo albarán.

Actualmente, los modelos de Kotlin son independientes de la base de datos. La conexión con MariaDB se realizará posteriormente mediante el desarrollo de una API REST.

## Diseño de interfaces

Las interfaces de la aplicación han sido diseñadas previamente en Figma, buscando un diseño sencillo, intuitivo y consistente entre las diferentes pantallas.

### Paleta de colores

| Color | Código hexadecimal | Uso |
|---|---|---|
| Azul principal | `#0485D5` | Acciones y botones principales |
| Azul claro | `#DCF2FF` | Fondos y elementos secundarios |
| Negro azulado | `#081015` | Textos e iconos |
| Verde | `#12CD41` | Confirmaciones y estados correctos |
| Rojo | `#EB2D2D` | Errores y alertas |

La tipografía utilizada es **DM Sans**.

El diseño está pensado principalmente para dispositivos móviles.

## Estado del desarrollo

El proyecto se encuentra actualmente en desarrollo. Estoy implementando las diferentes funcionalidades por fases para mantener una estructura organizada y comprobar el funcionamiento de cada parte antes de continuar con la siguiente.

- [x] Definición de la idea y objetivos.
- [x] Diseño de la base de datos.
- [x] Diseño de interfaces en Figma.
- [x] Creación del proyecto Android.
- [x] Configuración del tema y estilos visuales.
- [x] Organización de la arquitectura del proyecto.
- [x] Creación de los modelos de datos.
- [x] Implementación de repositorios con datos de prueba.
- [ ] Desarrollo de componentes reutilizables.
- [ ] Finalización de la navegación.
- [ ] Gestión de clientes.
- [ ] Gestión de productos.
- [ ] Creación de facturas y albaranes.
- [ ] Historial de documentos.
- [ ] Desarrollo del backend.
- [ ] Conexión con la API REST.
- [ ] Autenticación y gestión de permisos.
- [ ] Generación de documentos PDF.
- [ ] Pruebas y corrección de errores.
- [ ] Despliegue final.

## Control de versiones

Para gestionar el desarrollo del proyecto utilizo Git y GitHub, siguiendo una estrategia de ramas basada en Git Flow simplificado.

- `main`: versiones estables de la aplicación.
- `develop`: rama principal de desarrollo.
- `feature/*`: desarrollo de funcionalidades específicas.
- `fix/*`: corrección de errores.

Cada funcionalidad se desarrolla en una rama independiente y, una vez comprobado su funcionamiento, se incorpora a la rama `develop`.

Los mensajes de los commits siguen el formato de Conventional Commits y están escritos en castellano.

## Compilación y ejecución

### Requisitos

- Android Studio.
- JDK compatible con el proyecto.
- Android SDK.
- Emulador Android o dispositivo físico.

### Desde Android Studio

1. Clonar el repositorio.
2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias de Gradle.
4. Seleccionar un emulador o dispositivo Android.
5. Ejecutar el módulo `app`.

### Desde la terminal

En Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

En Linux o macOS:

```bash
./gradlew :app:assembleDebug
```

## Posibles mejoras futuras

Una vez completadas las funcionalidades principales, me gustaría estudiar la incorporación de nuevas características:

- Integración con VERI*FACTU.
- Incorporación de códigos QR en los documentos.
- Estadísticas de facturación y ventas.
- Notificaciones de facturas pendientes.
- Exportación de información a otros formatos.
- Copias de seguridad.

## Autor

**David García Danchuk**

Estudiante de Desarrollo de Aplicaciones Multiplataforma (DAM).

[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/DGK-coder)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/david-garc%C3%ADa-danchuk-b58a70353/)

---

Proyecto Intermodular de Desarrollo de Aplicaciones Multiplataforma · Curso 2026/2027.

Actualmente en desarrollo.
