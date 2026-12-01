# Slam Shoes - Documentación del Proyecto

<p align="center">
  <img src="logo-slamshoes.png" alt="Slam Shoes Logo" width="300"/>
</p>

**FACULTAD DE MATEMÁTICAS - UNIVERSIDAD AUTÓNOMA DE YUCATÁN (UADY)**  
**Licenciatura en Ingeniería en Software**  
**Asignatura:** Construcción de Software · **Proyecto final, Entrega 3** · **Versión:** v1.0  
Prototipo funcional de tienda web para el comercio de calzado deportivo orientado al básquetbol.

<p align="center">
  <img src="https://img.shields.io/badge/versi%C3%B3n-v1.0-b91c1c?style=for-the-badge" alt="v1.0"/>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Vue.js-3-35495E?style=for-the-badge&logo=vue.js&logoColor=4FC08D" alt="Vue 3"/>
  <img src="https://img.shields.io/badge/PostgreSQL-Supabase-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL"/>
  <img src="https://img.shields.io/badge/Render-Desplegado-46E3B7?style=for-the-badge&logo=render&logoColor=white" alt="Render"/>
</p>

<p align="center">
  <a href="https://slam-shoes.onrender.com"><strong>🌐 Ver la tienda en línea</strong></a> ·
  <a href="docs/javadoc/index.html"><strong>📘 Javadoc</strong></a> ·
  <a href="docs/MATRIZ-TRAZABILIDAD-Y-PLAN-DE-PRUEBAS.md"><strong>🧪 Matriz y plan de pruebas</strong></a>
</p>

---

## Integrantes del Equipo de Construcción de Software
- **Espejo Basto Herbert Alejandro**
- **Cruz Sabido Felipe de Jesús**
- **Dzib Martínez Agustín Emanuel**
- **Esquivel Bacelis Estefanía**
- **Morales Caro Axel Adolfo**

**Docente:** Daniel Fernando Baas Colonia

---

## Acceso rápido

| Qué | Dónde |
| :--- | :--- |
| 🛍️ **Tienda (FrontEnd)** | <https://slam-shoes.onrender.com> |
| ⚙️ **API (BackEnd)** | <https://slam-shoes-backend.onrender.com> (prueba: [`/api/productos`](https://slam-shoes-backend.onrender.com/api/productos)) |
| 📘 **Javadoc (HTML)** | [`docs/javadoc/index.html`](docs/javadoc/index.html) |
| 🧪 **Matriz de trazabilidad y plan de pruebas** | [`docs/MATRIZ-TRAZABILIDAD-Y-PLAN-DE-PRUEBAS.md`](docs/MATRIZ-TRAZABILIDAD-Y-PLAN-DE-PRUEBAS.md) |
| 🚀 **Guía de despliegue en Render** | [`docs/GUIA-DESPLIEGUE-RENDER.md`](docs/GUIA-DESPLIEGUE-RENDER.md) |
| 🏷️ **Versión entregada** | etiqueta `v1.0` de este repositorio |

> ⏱️ **Primera visita:** el sitio está en el plan gratuito de Render; si nadie lo ha usado en ~15 minutos, el BackEnd tarda cerca de **1 minuto** en despertar. Espera a que cargue el catálogo y recarga una vez.

### Cuentas de prueba
| Rol | Correo | Contraseña | Qué se puede probar |
| :--- | :--- | :--- | :--- |
| Cliente | ⚠️ _COMPLETAR_ | ⚠️ _COMPLETAR_ | Catálogo, favoritos, carrito, perfil y pedidos |
| Administrador | ⚠️ _COMPLETAR_ | ⚠️ _COMPLETAR_ | Todo lo anterior y el panel `/admin` (productos, banners, pedidos, Broker...) |

También puedes crear un cliente nuevo desde **Registro** (usa datos ficticios; la contraseña mínima es de 6 caracteres).

---

## Contenido
1. [Nombre de la aplicación](#1-nombre-de-la-aplicación)
2. [Problema o necesidad](#2-descripción-general-del-problema-o-necesidad)
3. [Funcionalidad principal](#3-explicación-general-de-la-funcionalidad-principal)
4. [Requisitos del software](#4-requisitos-del-software)
5. [Arquitectura](#5-arquitectura)
6. [Estructura del repositorio](#6-estructura-del-repositorio)
7. [Base de datos](#7-base-de-datos)
8. [API REST y manejo de errores](#8-api-rest)
9. [Broker de servicios (HTTP)](#9-broker-de-servicios-http)
10. [Tecnologías utilizadas](#10-tecnologías-utilizadas-y-escalabilidad)
11. [Instalación, compilación y ejecución](#11-instalación-compilación-y-ejecución)
12. [Pruebas](#12-pruebas)
13. [Documentación del código](#13-documentación-del-código)
14. [Decisiones técnicas](#14-decisiones-técnicas-principales)
15. [Refactorización](#15-refactorización)
16. [Matriz de trazabilidad y plan de pruebas (Entrega 3)](#16-matriz-de-trazabilidad-y-plan-de-pruebas-de-caja-negra)
17. [Despliegue en Render](#17-despliegue-en-render)
18. [Control de versiones y versión v1.0](#18-control-de-versiones-y-versión-v10)
19. [Alcance y limitaciones](#19-alcance-y-limitaciones)
20. [Aviso legal](#20-aviso-legal)

---

## 1. Nombre de la Aplicación
**SLAM SHOES.** Aplicación web de comercio de calzado deportivo orientado al básquetbol.

---

## 2. Descripción General del Problema o Necesidad
Hoy, muchas personas compran tenis a través de redes sociales, mensajes directos o catálogos sueltos. Esto causa varios problemas:
1. No hay un catálogo único y ordenado: hay que buscar modelo por modelo en distintos lugares.
2. Es difícil saber qué tallas y colores hay disponibles y cuánto stock queda.
3. No existe un carrito donde la persona reúna varios productos y vea el total antes de decidir.
4. Los negocios pequeños no tienen una tienda digital propia con identidad visual y datos organizados.

**Necesidad que atiende:** Slam Shoes ofrece una tienda web con catálogo organizado, cuentas de usuario, carrito de compras, favoritos y registro de pedidos, accesible desde computadora o celular.  
**Alcance:** Es un prototipo escolar. Se busca demostrar la arquitectura completa (FrontEnd, BackEnd, Broker de servicios y base de datos en la nube) y los flujos principales de compra. Los pagos reales y la logística de envíos quedan fuera del alcance (son simulados).  
**Referencia de diseño:** La interfaz toma como inspiración el estilo de tiendas deportivas como Way of Wade, Kicks Own y Anta (inicio de sesión, banners de tendencias, navegación clara, menú desplegable, etc.). El diseño y los recursos gráficos, como el logo, son propios del equipo.

---

## 3. Explicación General de la Funcionalidad Principal
La aplicación tiene dos tipos de usuario: el **cliente**, que compra, y el **administrador**, que gestiona la tienda.

### 3.1 Cliente
| Módulo | Qué hace |
| :--- | :--- |
| **Inicio** | Página principal con menú de navegación, banners, novedades, ofertas, categorías y productos destacados. |
| **Autenticación** | Registro e inicio de sesión. Las contraseñas se guardan cifradas (BCrypt); el registro público siempre crea una cuenta de cliente. |
| **Catálogo** | Lista de productos por marca, categoría, jugador o colección, con buscador, filtros por talla y color, y conteo de tenis. |
| **Detalle de producto** | Fotos, descripción, precio (con oferta vigente si existe), tallas y colores con existencias, favoritos y agregar al carrito. |
| **Ofertas y novedades** | Secciones con los productos en descuento vigentes y los lanzamientos recientes. |
| **Favoritos** | Lista de los productos marcados como favoritos por el usuario. |
| **Carrito de compras** | Agregar, quitar y cambiar cantidades; total automático; el carrito se guarda por cliente. |
| **Mi perfil** | Dirección de envío, método de pago (tarjeta de débito o crédito) y talla preferida. |
| **Pedidos** | Resumen de compra (pago simulado), descuento de existencias y historial de pedidos del cliente. |

### 3.2 Administrador
| Módulo | Qué hace |
| :--- | :--- |
| **Productos** | Alta, edición (datos, imágenes, tallas y existencias) y eliminación de productos. Las imágenes se suben a Supabase Storage. |
| **Banners, ofertas y novedades** | Gestión de los bloques promocionales del inicio. |
| **Jugadores, marcas y colecciones** | Alta, edición y baja de los catálogos de navegación. |
| **Pedidos** | Listas de pedidos *en proceso* y *concretados*, marcar como concretado, reabrir o eliminar un pedido no concretado, e indicador de pendientes. |
| **Broker** | Panel de monitoreo del Broker de servicios (servicios registrados, métricas y bitácora). |

---

## 4. Requisitos del Software
Los requisitos provienen de la **Especificación de Requisitos de Software (ERS) del Equipo 4, versión 1.0** (formato IEEE 830, 16/11/2026): 32 requisitos funcionales (RF-01 a RF-32) y 23 requisitos no funcionales (RNF-01 a RNF-23). El detalle de cada uno, con su estado y casos de prueba, está en la [matriz de trazabilidad](docs/MATRIZ-TRAZABILIDAD-Y-PLAN-DE-PRUEBAS.md).

### 4.1 Requisitos Funcionales
| Módulo (ERS) | ID | Requisito |
| :--- | :--- | :--- |
| **Cuentas** (3.2.1) | RF-01 | Registro de cliente |
| | RF-02 | Inicio de sesión |
| | RF-03 | Cierre de sesión |
| | RF-04 | Control de acceso por rol |
| | RF-05 | Perfil del cliente |
| **Catálogo** (3.2.1) | RF-06 | Consulta del catálogo |
| | RF-07 | Filtros por talla y color |
| | RF-08 | Búsqueda |
| | RF-09 | Navegación por jugador, marca, colección y categoría |
| | RF-10 | Detalle de producto |
| | RF-11 | Ofertas |
| | RF-12 | Novedades |
| | RF-13 | Banners del inicio |
| **Compra del cliente** (3.2.2) | RF-14 | Favoritos |
| | RF-15 | Carrito por cliente |
| | RF-16 | Registro del encargo |
| | RF-17 | Historial de pedidos del cliente |
| **Administración del catálogo** (3.2.3) | RF-18 | Alta de producto |
| | RF-19 | Edición de producto |
| | RF-20 | Eliminación de producto |
| | RF-21 | Gestión de banners |
| | RF-22 | Gestión de ofertas |
| | RF-23 | Gestión de novedades |
| | RF-24 | Gestión de jugadores |
| | RF-25 | Gestión de marcas |
| | RF-26 | Gestión de colecciones |
| **Administración de pedidos** (3.2.3) | RF-27 | Pedidos en proceso |
| | RF-28 | Marcar pedido como concretado |
| | RF-29 | Eliminar pedido no concretado |
| | RF-30 | Pedidos concretados |
| | RF-31 | Indicador de pendientes |
| **Transversales** (3.2.4) | RF-32 | Aviso de prototipo escolar (visible en todas las páginas) |

### 4.2 Requisitos No Funcionales
| ID | Atributo | Requisito |
| :--- | :--- | :--- |
| RNF-01 | Seguridad | Aviso legal: marcas, modelos e imágenes se usan solo con fines académicos, junto al aviso de prototipo |
| RNF-02 | Seguridad | Contraseñas cifradas con BCrypt; ninguna respuesta de la API las incluye |
| RNF-03 | Seguridad | El servidor asigna el rol: el registro público siempre crea clientes |
| RNF-04 | Seguridad | El precio unitario y el total del pedido los calcula el servidor |
| RNF-05 | Seguridad | Llaves de Supabase y contraseñas de la base de datos fuera del repositorio |
| RNF-06 | Seguridad | Solo se aceptan imágenes `.webp` con las dimensiones de cada módulo |
| RNF-07 | Portabilidad | El FrontEnd funciona en las dos últimas versiones de Chrome, Edge y Firefox |
| RNF-08 | Portabilidad | El BackEnd compila y se ejecuta en Windows |
| RNF-09 | Portabilidad | BackEnd y FrontEnd se compilan y arrancan con un solo comando (Maven / npm) |
| RNF-10 | Mantenibilidad | Ningún controlador accede a un repositorio ni contiene reglas de negocio |
| RNF-11 | Mantenibilidad | 100 % de las clases públicas y de los métodos públicos de servicios con Javadoc |
| RNF-12 | Mantenibilidad | Cobertura de pruebas unitarias JUnit de la capa de servicio de al menos 60 % |
| RNF-13 | Mantenibilidad | Al menos 90 % de los métodos con 30 líneas o menos y una sola responsabilidad |
| RNF-14 | Fiabilidad | Si un proveedor del Broker falla, el cliente recibe un error controlado en menos de 10 s y los demás servicios siguen respondiendo |
| RNF-15 | Fiabilidad | Registrar un encargo es todo o nada |
| RNF-16 | Fiabilidad | Los datos persisten tras reiniciar el servicio desplegado en Render |
| RNF-17 | Fiabilidad | La refactorización conserva el comportamiento (regresión de los requisitos esenciales) |
| RNF-18 | Rendimiento | Carga inicial del catálogo en menos de 3 s (sin contar el arranque en frío) |
| RNF-19 | Rendimiento | El 95 % de 100 peticiones a endpoints sencillos responde en menos de 1 s |
| RNF-20 | Usabilidad | Un cliente nuevo puede registrarse y registrar un encargo sin ayuda |
| RNF-21 | Usabilidad | Todas las pantallas se adaptan a celular (360 px) y escritorio (1920 px) |
| RNF-22 | Usabilidad | Toda eliminación (producto, banner, oferta, jugador, marca, colección, pedido) pide confirmación |
| RNF-23 | Usabilidad | Los mensajes de error están en español e indican qué dato corregir |

### 4.3 Restricciones y requisitos futuros (ERS)
- **No incluye:** pagos bancarios reales, envíos reales, aplicación móvil nativa.
- **Seguridad:** el control de acceso por rol se gestiona en el FrontEnd; no hay tokens (JWT) en el servidor.
- **Imágenes:** `.webp`, menos de 50 MB; 2000 × 2000 px (productos, marcas, colecciones) y 2400 × 800 px (banners y jugadores).
- **Infraestructura gratuita:** Supabase suspende el proyecto tras 7 días de inactividad; Render duerme el servicio tras 15 minutos sin tráfico.
- **Requisitos futuros (sin compromiso):** JWT en cookies HttpOnly, pasarela de pagos y logística reales, WhatsApp Business API, recuperación de contraseña y reseñas, despliegue distribuido de los proveedores del Broker.

---

## 5. Arquitectura
```
 Navegador ──► FrontEnd (Vue 3 + Vite, SPA)
                   │  HTTP / JSON  (axios)
                   ▼
        BackEnd (Spring Boot 4, Java 17)
   ┌────────────────────────────────────────────┐
   │ controller  →  service (interfaz I*Service) │
   │                    →  repository (JPA)      │
   │ Broker HTTP: directorio + proxy + proveedores
   └───────────────┬────────────────────┬────────┘
                   ▼                    ▼
        PostgreSQL (Supabase)    Supabase Storage (imágenes)
```
- **Capas del BackEnd:** los controladores solo manejan HTTP; las reglas de negocio viven en servicios que implementan interfaces (`IUsuarioService`, `IPedidoService`, ...); los repositorios usan Spring Data JPA. Los errores de dominio son excepciones (`ValidacionException`, `RecursoNoEncontradoException`, `StockInsuficienteException`, ...) que `GlobalExceptionHandler` traduce a respuestas JSON `{"error": "mensaje"}`.
- **El BackEnd es el único que habla con la base de datos.** El FrontEnd nunca accede directo a Supabase.

---

## 6. Estructura del repositorio
```
Slam-Shoes-Web/
├── README.md
├── logo-slamshoes.png
├── docs/                      Documentación: Javadoc (docs/javadoc/index.html), diagramas, matriz de trazabilidad,
│                              plan de pruebas de caja negra y guía de despliegue en Render
├── slam-shoes-backend/        API REST (Spring Boot, Maven)
│   ├── Dockerfile             Imagen para desplegar en Render
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/slamshoes/
│       │   ├── controller/    Endpoints REST + GlobalExceptionHandler
│       │   ├── service/       Reglas de negocio (interfaces I*Service y sus implementaciones)
│       │   ├── repository/    Spring Data JPA
│       │   ├── model/         Entidades JPA (+ enums y convertidores)
│       │   ├── dto/           Objetos de entrada y salida de la API
│       │   ├── exception/     Excepciones de dominio
│       │   ├── broker/        Broker de servicios (núcleo y transporte HTTP)
│       │   ├── proveedores/   Proveedores del Broker (productos, usuarios, pedidos)
│       │   ├── providers/     Utilidades compartidas por los proveedores
│       │   └── config/        CORS, seguridad (BCrypt) y arranque del Broker
│       ├── main/resources/    application.properties
│       └── test/              Pruebas unitarias (JUnit 5 + Mockito)
└── slam-shoes-frontend/       SPA (Vue 3, Vite, Pinia, Vue Router, axios)
    └── src/
        ├── views/             Páginas (cliente y administrador)
        ├── components/        Componentes reutilizables
        ├── router/            Rutas y protección por rol
        ├── services/ utils/   Acceso a la API y utilidades
        └── config/api.js      Dirección del BackEnd (variable VITE_API_URL)
```

---

## 7. Base de Datos
La base de datos es relacional (PostgreSQL) y está alojada en Supabase. Tiene **17 tablas** relacionadas por llaves foráneas; las imágenes se guardan en Supabase Storage (bucket `slam-shoes-storage`) y la base solo conserva su URL.

### 7.1 Tablas y Campos
| Tabla | Campos principales | Propósito |
| :--- | :--- | :--- |
| **usuarios** | id_usuario (PK), nombre, correo (único), contrasena_hash, rol (`CLIENTE` / `ADMIN`), fecha_registro | Clientes y administradores; base de la autenticación. |
| **perfiles_cliente** | id_perfil (PK), id_usuario (FK), direccion, metodo_pago, talla_preferida | Datos de envío y preferencias del cliente. |
| **categorias** | id_categoria (PK), nombre, descripcion | Agrupa los productos por tipo. |
| **marcas** | id_marca (PK), nombre, logo_url, activa | Marcas del catálogo. |
| **jugadores** | id_jugador (PK), nombre, imagen_url | Atletas que inspiran los modelos. |
| **colecciones** | id_coleccion (PK), nombre, descripcion, imagen_url, banner_url, activa | Colecciones temáticas. |
| **productos** | id_producto (PK), id_categoria, id_jugador, id_coleccion, id_marca (FK), nombre, descripcion, precio, imagen_url, activo, modelo, es_tendencia | Catálogo de modelos de calzado. |
| **producto_tallas** | id_variante (PK), id_producto (FK), talla, color, stock | Cada combinación de talla y color con sus existencias. |
| **producto_imagenes** | id_imagen (PK), id_producto (FK), url_imagen, orden | Galería de cada producto. |
| **banners** | id_banner (PK), titulo, imagen_url, enlace_destino, activo, orden | Banners del inicio. |
| **novedades** | id_novedad (PK), id_producto (FK), fecha_inicio, fecha_fin | Productos marcados como novedad por periodo. |
| **ofertas** | id_oferta (PK), id_producto (FK), nombre, porcentaje_descuento, fecha_inicio, fecha_fin, activa | Descuentos por periodo. |
| **favoritos** | id_favorito (PK), id_usuario (FK), id_producto (FK) | Productos favoritos de cada cliente. |
| **carrito** | id_carrito (PK), id_usuario (FK) | Carrito de cada cliente. |
| **carrito_detalle** | id_carrito_detalle (PK), id_carrito (FK), id_variante (FK), cantidad | Renglones del carrito. |
| **pedidos** | id_pedido (PK), id_usuario (FK), fecha, total, estado, direccion_envio, metodo_pago | Encabezado de cada compra. |
| **pedido_detalle** | id_detalle (PK), id_pedido (FK), id_variante (FK), cantidad, precio_unitario | Renglones de cada pedido. |

### 7.2 Relaciones principales
| Relación | Tipo | Explicación |
| :--- | :--- | :--- |
| usuarios → perfiles_cliente | 1 a 1 | Cada cliente tiene como máximo un perfil. |
| usuarios → pedidos / carrito / favoritos | 1 a N | Un usuario puede tener muchos pedidos y favoritos, y un carrito. |
| categorias, marcas, jugadores, colecciones → productos | 1 a N | Cada producto pertenece a una categoría y puede tener marca, jugador y colección. |
| productos → producto_tallas / producto_imagenes | 1 a N | Un producto tiene muchas variantes e imágenes. |
| productos → ofertas / novedades | 1 a N | Un producto puede tener ofertas y periodos de novedad. |
| pedidos → pedido_detalle | 1 a N | Un pedido contiene una o más líneas. |
| producto_tallas → pedido_detalle / carrito_detalle | 1 a N | Una variante puede aparecer en muchos renglones. |

### 7.3 Diagramas
- Diagrama de clases: [`docs/DiagramaClases_Equipo4.pdf`](docs/DiagramaClases_Equipo4.pdf)
- Diagrama principal: [`docs/DiagramaPrincipalSVG.svg`](docs/DiagramaPrincipalSVG.svg)

---

## 8. API REST
Todas las rutas empiezan con `/api` y responden JSON. Los errores tienen la forma `{"error": "mensaje"}`.

| Recurso | Rutas principales |
| :--- | :--- |
| **Usuarios** | `POST /api/usuarios/login` (200 / 400 / 401) · `POST /api/usuarios/registro` (201 / 400 / 409) |
| **Perfiles** | `GET` y `PUT /api/perfiles/usuario/{idUsuario}` (200 / 400 / 404) |
| **Catálogo** | `GET /api/productos` · `/api/productos/{id}` · `/api/productos/{id}/variantes` · `/api/producto-tallas/resumen` · `/api/producto-imagenes/producto/{id}` |
| **Navegación** | `GET /api/categorias`, `/api/marcas`, `/api/jugadores`, `/api/colecciones` (+ `/{id}` y `/{id}/productos`) |
| **Promociones** | `GET /api/banners` · `/api/ofertas/{vigentes, productos, resumen, nombres}` · `/api/novedades/productos` · `/api/promos/portadas` |
| **Carrito** | `GET /api/carrito/usuario/{id}` · `POST /api/carrito/{idCarrito}/sincronizar` · `DELETE /api/carrito/eliminar` |
| **Favoritos** | `GET /api/favoritos/usuario/{id}` · `POST` y `DELETE /api/favoritos` |
| **Pedidos (cliente)** | `POST /api/pedidos` · `GET /api/pedidos/usuario/{id}` |
| **Administración** | `/api/admin/{productos, banners, ofertas, novedades, jugadores, marcas, colecciones}` (GET / POST / PUT / DELETE) · `/api/admin/pedidos` (lista, `/conteo`, `/{id}/concretar`, `/{id}/reabrir`, `DELETE /{id}`) |
| **Broker** | `GET /api/broker/estado` · `GET /api/broker/health` · `POST /api/broker/{servicio}/{operacion}` |

---

### Manejo de errores y entradas inválidas
Los controladores no devuelven errores a mano: las reglas de negocio lanzan excepciones de dominio y `GlobalExceptionHandler` las convierte en una respuesta JSON `{"error": "mensaje claro"}` con el código HTTP correcto.

| Situación | Excepción | HTTP |
| :--- | :--- | :---: |
| Datos faltantes o inválidos (correo sin `@`, contraseña corta, método de pago inexistente...) | `ValidacionException` | 400 |
| Pedido sin productos | `PedidoVacioException` | 400 |
| Correo o contraseña incorrectos | `CredencialesInvalidasException` | 401 |
| Recurso inexistente (usuario, producto, pedido...) | `RecursoNoEncontradoException` | 404 |
| Correo ya registrado | `CorreoYaRegistradoException` | 409 |
| Stock insuficiente al comprar | `StockInsuficienteException` | 409 |
| Cambio de estado de pedido no permitido | `TransicionEstadoInvalidaException` | 409 |
| Eliminar un catálogo en uso | `ConflictoEliminacionException` | 409 |
| Almacenamiento de imágenes no configurado o con falla | `StorageNoConfiguradoException` / `StorageException` | 500 / 502 |

En el FrontEnd, los formularios validan los datos antes de enviarlos y muestran el mensaje del servidor al usuario.

---

## 9. Broker de servicios (HTTP)
Los servicios de **productos**, **usuarios** y **pedidos** también se publican a través de un Broker que actúa como directorio y proxy:
- Cada proveedor (`ServicioProductosJpa`, `ServicioUsuariosJpa`, `ServicioPedidosJpa`) es un adaptador delgado sobre el servicio de negocio y **se registra solo** en el Broker al arrancar, con latidos periódicos.
- El Broker habla **HTTP/REST** (no sockets TCP), porque Render solo expone los puertos 80 y 443. Reintenta, detecta proveedores caídos, evita solicitudes duplicadas y guarda una bitácora en memoria.
- Los controladores REST del cliente llaman directo a los servicios; el Broker sigue disponible para monitoreo y para `/api/broker/...` y `/api/gateway/...`.
- Por omisión, FrontEnd, Broker y proveedores corren **en una sola aplicación**. Si se quisiera separarlos, bastan las variables `BROKER_SERVIDOR_ACTIVO`, `BROKER_PROVEEDORES_ACTIVO`, `BROKER_URL`, `SERVICE_PUBLIC_URL` y `BROKER_TOKEN`.

---

## 10. Tecnologías Utilizadas y Escalabilidad

### Enfoque de escalabilidad y elección tecnológica (Backend Java y Spring Boot)
Para el servidor se eligió **Java 17 con Spring Boot**, una decisión fundamentada en la arquitectura de nivel empresarial. Spring Boot aporta:
* **Tipado estricto y compilación segura:** detecta fallos estructurales antes de ejecutar el código, facilitando el mantenimiento a largo plazo.
* **Inyección de dependencias y separación de capas:** controladores, servicios y repositorios desacoplados.
* **Alta concurrencia:** gestión eficiente de hilos para procesar muchas peticiones simultáneas.

**Comparativa con aplicaciones reales:** este mismo estándar de robustez, basado en Spring Boot y Java, es utilizado por empresas como **Mercado Libre** (comercio electrónico), **Netflix**, **LinkedIn** y **Uber** para operaciones de gran escala.

### Tabla de tecnologías
| Componente | Tecnología / Herramienta | Descripción y propósito |
| :--- | :--- | :--- |
| **BackEnd** | **Java 17**, **Spring Boot 4.1.1** (Spring MVC, Spring Data JPA / Hibernate), Apache Tomcat embebido, `spring-security-crypto` (BCrypt), Maven | API REST con la lógica de negocio, seguridad de contraseñas y gestión de peticiones concurrentes. |
| **FrontEnd** | **Vue.js 3**, **Vite**, **Pinia**, **Vue Router**, **axios**, Bootstrap 5 | Single Page Application responsiva con estado global para el carrito y la sesión. |
| **Base de datos y nube** | **PostgreSQL** en **Supabase** (Session Pooler) y **Supabase Storage** | Base relacional con integridad referencial por llaves foráneas y almacenamiento de imágenes. |
| **Despliegue** | **Render** (Web Service con Docker para el BackEnd, Static Site para el FrontEnd) | Alojamiento gratuito de ambas capas. |
| **Pruebas** | **JUnit 5**, **Mockito**, **MockMvc**, **Bruno API Client** | Pruebas unitarias y validación independiente de los endpoints. |
| **Documentación** | **Javadoc**, **PlantUML** | Documentación del código y diagrama de clases. |

---

---

## 11. Instalación, compilación y ejecución

Hay dos formas de usar el proyecto. **La más simple no requiere instalar nada**: abrir <https://slam-shoes.onrender.com>.

### 11.1 Requisitos para ejecutarlo en tu computadora
| Herramienta | Versión | Comprobar con |
| :--- | :--- | :--- |
| Git | cualquiera reciente | `git --version` |
| Java (JDK) | **17** | `java -version` |
| Node.js y npm | **22** o superior | `node -v` · `npm -v` |
| Maven | No hace falta instalarlo: el repositorio incluye el *wrapper* `mvnw` | — |
| Credenciales de Supabase | Contraseña de la base de datos y llave `service_role` (las proporciona el equipo; **no están en el repositorio**) | — |

### 11.2 Obtener el código
```bash
git clone https://github.com/estefaniaesquivel/Slam-Shoes-Web.git
cd Slam-Shoes-Web
git checkout v1.0          # versión entregada
```

### 11.3 BackEnd (Spring Boot, puerto 8080)
1. Crea el archivo `slam-shoes-backend/src/main/resources/application-secrets.properties` (está en `.gitignore`; nunca se sube a GitHub) con:
   ```properties
   spring.datasource.password=LA_CONTRASEÑA_DE_LA_BASE_DE_DATOS
   supabase.service-key=LA_LLAVE_SERVICE_ROLE_DE_SUPABASE
   ```
2. Compila y ejecuta:
   ```bash
   cd slam-shoes-backend
   ./mvnw clean package -DskipTests     # compila (Windows: .\mvnw.cmd clean package -DskipTests)
   ./mvnw spring-boot:run               # ejecuta     (Windows: .\mvnw.cmd spring-boot:run)
   ```
3. Comprueba que funciona: <http://localhost:8080/api/productos> debe mostrar un JSON con los tenis y <http://localhost:8080/api/broker/estado> debe listar los servicios `productos`, `usuarios` y `pedidos`.

### 11.4 FrontEnd (Vue + Vite, puerto 5173)
En **otra** terminal:
```bash
cd slam-shoes-frontend
npm install
npm run dev
```
Abre <http://localhost:5173>. Por omisión el FrontEnd usa el BackEnd en `http://localhost:8080`; para apuntar a otro, crea `slam-shoes-frontend/.env.local` con `VITE_API_URL=https://slam-shoes-backend.onrender.com`.

Para generar la versión de producción: `npm run build` (se crea la carpeta `dist/`).

### 11.5 Variables de entorno (opcionales)
| Variable | Dónde | Para qué | Valor por omisión |
| :--- | :--- | :--- | :--- |
| `SPRING_DATASOURCE_PASSWORD` | BackEnd | Contraseña de la base de datos (alternativa al archivo de secretos; es la que se usa en Render) | — |
| `SUPABASE_SERVICE_KEY` | BackEnd | Llave para subir imágenes a Supabase Storage | — |
| `CORS_ALLOWED_ORIGINS` | BackEnd | Dominios del FrontEnd permitidos, separados por coma | `http://localhost:5173` |
| `PORT` | BackEnd | Puerto HTTP (lo asigna Render) | `8080` |
| `DB_POOL_SIZE` | BackEnd | Conexiones máximas a la base | `5` |
| `JPA_SHOW_SQL` | BackEnd | `true` muestra el SQL en consola | `false` |
| `BROKER_TOKEN` | BackEnd | Secreto compartido del Broker (opcional) | vacío |
| `VITE_API_URL` | FrontEnd (al compilar) | URL pública del BackEnd | `http://localhost:8080` |

### 11.6 Problemas frecuentes
| Síntoma | Causa | Solución |
| :--- | :--- | :--- |
| La página abre pero no hay catálogo | El BackEnd no está activo o no conecta a Supabase | Revisa la terminal del BackEnd: busca `password authentication failed`; verifica el archivo de secretos y que el proyecto de Supabase no esté pausado. |
| `Port 8080 was already in use` | Otro programa usa el puerto | Cierra el otro proceso o corre con `--server.port=8081` (y define `VITE_API_URL` acorde). |
| `blocked by CORS policy` en la consola del navegador | El FrontEnd corre en un puerto distinto de 5173 | Usa el 5173 o define `CORS_ALLOWED_ORIGINS`. |

---

## 12. Pruebas

### 12.1 Pruebas unitarias del BackEnd (JUnit 5 + Mockito + MockMvc)
```bash
cd slam-shoes-backend
./mvnw test          # Windows: .\mvnw.cmd test
```
No necesitan base de datos ni credenciales (usan simulaciones), con una excepción: `SlamShoesBackendApplicationTests` (arranque completo de Spring) solo se ejecuta si existe la variable `SPRING_DATASOURCE_PASSWORD`; de lo contrario se omite.

| Área | Clases de prueba | Casos |
| :--- | :--- | :---: |
| Broker HTTP (núcleo, registro, proxy, exposición de proveedores, flujo integrado) | `NucleoBrokerTest`, `RegistroProveedorTest`, `ProxyHttpTest`, `ProveedorHttpTest`, `ExposicionProveedoresTest`, `FlujoHttpIntegracionTest`, `BrokerCentralOperacionesTest` | 47 |
| Controladores (MockMvc) | `PedidoControllerTest`, `ProductoControllerTest`, `CatalogoControllerTest`, `AdminProductoControllerTest`, `AdminCatalogoControllersTest`, `GlobalExceptionHandlerTest` | 14 |
| Servicios | `ProductoServiceTest`, `ProductoAdminServiceTest`, `CatalogoServiceTest`, `AdminCatalogoServiceTest`, `PromoServiceTest`, `SupabaseStorageServiceTest` | 30 |
| Modelo | `PedidoTest` | 2 |
| Arranque de la aplicación | `SlamShoesBackendApplicationTests` | 1 |

### 12.2 Pruebas de caja negra (funcionales)
Los casos de prueba de caja negra, con precondición, entrada, resultado esperado, resultado obtenido, fecha de ejecución y versión probada, están en el [plan de pruebas](docs/MATRIZ-TRAZABILIDAD-Y-PLAN-DE-PRUEBAS.md). Se ejecutan sobre la tienda en línea o en local siguiendo la sección 11.

### 12.3 Verificación del FrontEnd
`npm run build` debe terminar sin errores (compila todas las vistas y componentes).

---

## 13. Documentación del código
- **Javadoc:** todas las clases y métodos públicos del BackEnd están documentados. El HTML generado está en [`docs/javadoc/index.html`](docs/javadoc/index.html) (se abre con doble clic). Para regenerarlo:
  ```bash
  cd slam-shoes-backend
  ./mvnw javadoc:javadoc        # Windows: .\mvnw.cmd javadoc:javadoc  (escribe en ../docs/javadoc)
  ```
- **Comentarios:** solo en la lógica no evidente (reglas de negocio, validaciones, decisiones de diseño); no se comenta lo obvio ni se deja código comentado.
- **Estándar de refactorización:** cada cambio de diseño lleva un comentario con el formato `REFACTOR: <técnica de Fowler>` y `RAZON: <cómo era antes y cómo es ahora>`.
- **Convenciones:** nombres de clases en `PascalCase`, métodos y variables en `camelCase`, paquetes por capa (`controller`, `service`, `repository`, `model`, `dto`, `exception`).

---

## 14. Decisiones técnicas principales
| Decisión | Motivo |
| :--- | :--- |
| **Arquitectura por capas con interfaces** (`controller → I*Service → repository`) | Separa HTTP, reglas de negocio y datos; permite probar cada capa con simulaciones y cambiar implementaciones sin tocar los controladores. |
| **Excepciones de dominio + `GlobalExceptionHandler`** | Un solo lugar traduce errores a HTTP y JSON; los servicios no conocen HTTP. |
| **Broker sobre HTTP en lugar de sockets TCP** | Render solo expone los puertos 80/443; con HTTP los proveedores se registran solos y se despliega sin abrir puertos extra. |
| **Proveedores del Broker como adaptadores delgados** | La lógica vive una sola vez en los servicios; el Broker solo enruta, monitorea y reintenta. |
| **Enums (`EstadoPedido`, `RolUsuario`, `MetodoPago`) con convertidores** | Evitan textos sueltos; los valores guardados en la base de datos no cambian. |
| **Contraseñas con BCrypt y registro público siempre con rol CLIENTE** | Nunca se guardan en texto plano y no se puede crear un administrador desde el formulario. |
| **Credenciales fuera del repositorio** (archivo `application-secrets.properties` / variables de entorno) | Cumple RNF-05 (llaves fuera del repositorio); el mismo código corre en local y en Render. |
| **URL del BackEnd en una sola constante** (`src/config/api.js`, variable `VITE_API_URL`) | El mismo FrontEnd funciona en local y en producción sin editar el código. |
| **Supabase (PostgreSQL + Storage)** | Base relacional con integridad referencial y almacenamiento de imágenes gratuito en la nube. |
| **SPA con Vue Router y Pinia** | Navegación sin recargas y estado compartido para sesión, carrito y favoritos. |

---

## 15. Refactorización
Como parte del proyecto, el BackEnd se refactorizó aplicando el catálogo de Martin Fowler. Las técnicas más usadas:

| Técnica | Ejemplo en el proyecto |
| :--- | :--- |
| Extract Interface / Extract Class | `IUsuarioService`, `IPedidoService`, `ICarritoService`, `ICatalogoService`...; DTOs tipados (`UsuarioPublicoDTO`, `PedidoClienteDTO`). |
| Move Method / Hide Delegate / Remove Middle Man | Los controladores ya no tienen repositorios ni conocen el Broker: delegan en servicios. |
| Replace Error Code with Exception | `ValidacionException`, `RecursoNoEncontradoException`, `CorreoYaRegistradoException`... traducidas por `GlobalExceptionHandler`. |
| Replace Type Code with Class (enum) | `EstadoPedido`, `RolUsuario`, `MetodoPago`. |
| Replace Nested Conditional with Guard Clauses | Validaciones de `UsuarioService`, `PerfilClienteService` y `PedidoService`. |
| Remove Setting Method / Encapsulate Field | `Usuario.registrarCliente(...)`, `PerfilCliente.actualizarDatos(...)`. |
| Constructor Injection | Servicios y controladores reciben sus dependencias por constructor (`private final`). |
| Replace Magic Literal | URLs, mensajes y configuración en constantes o propiedades (`cors.allowed-origins`, `VITE_API_URL`). |

---

## 16. Matriz de trazabilidad y plan de pruebas de caja negra
El documento [`docs/MATRIZ-TRAZABILIDAD-Y-PLAN-DE-PRUEBAS.md`](docs/MATRIZ-TRAZABILIDAD-Y-PLAN-DE-PRUEBAS.md) contiene:
- **Matriz de trazabilidad:** cada RF-01…RF-32 y RNF-01…RNF-23 con sus clases, métodos o archivos, casos de prueba y estado (Cumplido / Parcial / No cumplido, con la explicación).
- **Plan de pruebas de caja negra:** casos normales, límite y de error (`CP-XX`) con precondición, entrada, resultado esperado, resultado obtenido, estado, fecha de ejecución y versión probada.

---

## 17. Despliegue en Render
La aplicación está desplegada en Render con dos servicios:

| Servicio | Tipo | URL |
| :--- | :--- | :--- |
| BackEnd | Web Service (Docker, `slam-shoes-backend/Dockerfile`) | <https://slam-shoes-backend.onrender.com> |
| FrontEnd | Static Site (`npm run build`, carpeta `dist`) | <https://slam-shoes.onrender.com> |

Cada `push` a `main` redespliega el servicio afectado. El procedimiento completo está en [`docs/GUIA-DESPLIEGUE-RENDER.md`](docs/GUIA-DESPLIEGUE-RENDER.md). Los navegadores muestran el candado HTTPS: Render provee el certificado automáticamente (algunos navegadores ocultan el texto `https://` en la barra, pero la conexión es segura).

---

## 18. Control de versiones y versión v1.0
- Repositorio: <https://github.com/estefaniaesquivel/Slam-Shoes-Web>, rama principal `main`.
- El trabajo está en Git con commits descriptivos por integrante y por refactor; el historial refleja la participación de cada uno (`git log --oneline`).
- La versión entregada está marcada con la etiqueta **`v1.0`**. Los cambios posteriores a esa etiqueta no forman parte de la entrega.

---

## 19. Alcance y limitaciones
- Es un **prototipo escolar**: los pagos y los envíos son simulados y no se procesan datos bancarios.
- El control de acceso por rol (administrador / cliente) se valida en el FrontEnd; las rutas `/api/admin/**` aún no exigen autenticación en el servidor (mejora futura: Spring Security con tokens).
- En el plan gratuito de Render el BackEnd se "duerme" tras ~15 minutos sin tráfico: la primera petición posterior puede tardar cerca de un minuto.
- Los conteos del catálogo distinguen entre tenis mostrados y tenis con existencia; los agotados se indican aparte.

---

## 20. Aviso legal
Slam Shoes es un proyecto académico de estudiantes, sin fines comerciales ni carácter oficial. Se menciona a la Universidad Autónoma de Yucatán únicamente como contexto académico; el sitio no representa a la institución. Las marcas, logotipos, modelos de calzado, nombres de jugadores e imágenes pertenecen a sus respectivos propietarios y se usan solo con fines ilustrativos y educativos, sin afiliación ni respaldo. El texto completo está en la página *Sobre nosotros → Aviso legal* de la aplicación.
