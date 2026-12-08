<div align="center">

# PARCHIS PIN-GO
### Especificacion Tecnica y Documentacion de Arquitectura de Software

![Java 17](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 4.1.1](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Gradle Kotlin DSL](https://img.shields.io/badge/Gradle-Kotlin_DSL-02303A?style=flat-square&logo=gradle&logoColor=white)
![Java Swing](https://img.shields.io/badge/Desktop_UI-Java_Swing_%26_2D-007396?style=flat-square&logo=java&logoColor=white)
![TCP Sockets](https://img.shields.io/badge/Networking-TCP_Sockets_:5050-1E3A8A?style=flat-square)
![REST API](https://img.shields.io/badge/Web_API-REST_JSON_:8081-0F766E?style=flat-square)
![HTML5 Canvas](https://img.shields.io/badge/Frontend_SPA-HTML5_Canvas_%26_ES6-E34F26?style=flat-square&logo=html5&logoColor=white)
![JUnit 5](https://img.shields.io/badge/Testing-JUnit_5_Jupiter-25A162?style=flat-square&logo=junit5&logoColor=white)

*Sistema multijugador distribuido de Parchis (2 a 4 jugadores) disenado bajo una Arquitectura en Capas Estricta, con soporte simultaneo para clientes de escritorio Swing, servidor multihilo por Sockets TCP y plataforma Web SPA sobre Spring Boot.*

---

[Stack Tecnologico](#stack-tecnologico-y-ejecucion) |
[1. Diagrama Conceptual](#1-diagrama-conceptual-de-la-solucion) |
[2. Diagrama de Despliegue](#2-diagrama-de-despliegue) |
[3. Diagrama de Componentes](#3-diagrama-de-componentes) |
[4. Diagramas de Paquetes](#4-diagramas-de-paquetes-por-componente) |
[5. Diagramas de Clases](#5-diagramas-de-clases-por-componente-y-subsistema) |
[6. Secuencia entre Jugadores](#6-diagrama-de-secuencia-envio-de-un-dato-desde-un-jugador-hasta-los-demas) |
[7. Secuencias por Componente](#7-diagramas-de-secuencia-del-flujo-principal-de-cada-componente) |
[Indice de Archivos Mermaid](#anexo-indice-de-archivos-mermaid-individuales)

</div>

---

## Stack Tecnologico y Ejecucion

La solucion se aloja integralmente bajo el directorio [`src/`](./src) y emplea un unico codigo base de dominio y negocio compartido por tres modalidades de ejecucion independientes.

### Matriz de Tecnologias

| Categoria | Tecnologia / Libreria | Version / Estándar | Rol en el Proyecto (`src`) |
|---|---|---|---|
| **Lenguaje y Runtime** | Java SE (`OpenJDK` / `JVM`) | Java 17 (`--release 17`, UTF-8) | Lenguaje base de todas las capas, concurrencia multihilo, colecciones thread-safe y sockets. |
| **Cliente de Escritorio** | Java Swing y Java 2D (`javax.swing`, `java.awt`) | JDK 17 Standard | Renderizado vectorial del tablero de 15x15 (`TableroView`), animaciones con `Timer` y vistas MVC (`VentanaJuego`, `Estilo`). |
| **Transporte en Tiempo Real** | Java Networking (`ServerSocket`, `Socket`) | TCP/IP Puerto `5050` | Comunicacion bidireccional orientada a conexion (`ServidorParchis`, `AtiendeJugador`, `ClienteRed`) con protocolo textual UTF-8. |
| **Backend Web y API** | Spring Boot (`spring-boot-starter-webmvc`) | `4.1.1` (Tomcat Embebido) | Inyeccion de dependencias con `@Bean` (`ParchisPinGoApplication`) y exposicion de API REST JSON en puerto `8081` (`GameApiController`). |
| **Cliente Web SPA** | HTML5 Canvas 2D, CSS3, JavaScript y Web Audio API | ES6+ / HTML5 | Single Page Application (`static/index.html`, `app.js`, `style.css`), tablero interactivo en `<canvas>` y audio sintetizado sin archivos externos. |
| **Concurrencia y Estado** | `java.util.concurrent` (`ConcurrentHashMap`, `BlockingQueue`, `CopyOnWriteArrayList`, `Executor`) | JDK 17 Standard | Almacen en memoria thread-safe (`Connection`), despacho seguro al hilo grafico EDT y coordinacion emisor/lector en `ClienteRed`. |
| **Construccion y Calidad** | Gradle (Kotlin DSL) y JUnit 5 Jupiter | Spring Dependency Mgmt `1.1.7` | Empaquetado, tareas de ejecucion (`runSwing`, `runServidor`, `bootRun`) y validacion automatizada del estilo arquitectonico (`ArquitecturaCapasTest`). |

### Modos de Ejecucion

```bash
# 1. Cliente de escritorio Swing (modo local multiventana o cliente TCP)
./gradlew runSwing

# 2. Servidor dedicado de Sockets TCP en puerto 5050 (opcional: "5050 demo" para fijar dado)
./gradlew runServidor --args="5050"

# 3. Servidor Web Spring Boot + SPA en http://localhost:8081
./gradlew bootRun
```

---

## 1. Diagrama Conceptual de la Solucion

### Estilo Arquitectonico Asignado
El proyecto implementa una **Arquitectura en Capas Estricta (*Layered Architecture*)** combinada con el estilo **Cliente-Servidor** para el juego distribuido y el patron **Modelo-Vista-Controlador (MVC)** en la interfaz de usuario.

> [!IMPORTANT]
> La integridad del estilo arquitectonico se verifica de manera automatizada en [`ArquitecturaCapasTest.java`](./src/test/java/mx/edu/itson/parchis_pingo/ArquitecturaCapasTest.java), inspeccionando las sentencias `import` de todo el arbol `src/main/java` para garantizar que ninguna capa invoque capas superiores, que la presentacion solo consuma interfaces `I...Model` de negocio, y que ni `negocio`, ni `datos`, ni `dominio` importen clases de `javax.swing` o `java.awt`.

### Vista Grafica Conceptual del Proyecto

<div align="center">
  <img src="./Diagrama-conceptual-sencillo.png" alt="Mapa Conceptual de la Arquitectura en Capas de Parchis Pin-Go" width="100%" />
  <p><em>Figura 1.1 — Organizacion conceptual en cuatro niveles arquitectonicos y modulo de arranque del sistema Parchis Pin-Go.</em></p>
</div>

### Diagrama Conceptual en Mermaid
Archivo fuente individual: [`diagramas_mermaid/01_diagrama_conceptual.txt`](./diagramas_mermaid/01_diagrama_conceptual.txt)

```mermaid
flowchart TB
    subgraph Actores["Actores (Jugadores 2 a 4)"]
        JDesk["Jugador Escritorio (GUI Swing)"]
        JWeb["Jugador Web (Navegador SPA Canvas 2D)"]
    end

    subgraph Ensambladores["Raiz de Composicion / Inyeccion de Dependencias"]
        Boot["Main / MainServidor / ParchisPinGoApplication"]
    end

    subgraph EstiloCapas["ESTILO ARQUITECTONICO: ARQUITECTURA EN CAPAS ESTRICTA"]
        direction TB

        subgraph CapaPresentacion["1. Capa de Presentacion (Interaccion Usuario y Adaptadores de Red)"]
            direction LR
            PresSwing["Subsistema Escritorio MVC<br/>(Vistas Swing + Controladores)"]
            PresSocketSrv["Subsistema Servidor TCP<br/>(ServidorParchis + AtiendeJugador + SalasEnRed)"]
            PresWeb["Subsistema Web REST<br/>(GameApiController + SPA Static)"]
        end

        subgraph CapaNegocio["2. Capa de Negocio (Contratos I...Model y Logica de Casos de Uso CU1-CU6)"]
            direction LR
            InterfacesNeg["Contratos de Negocio<br/>(IAuthModel, IInicioModel, IPartidaModel,<br/>ISincronizacionModel, ITurnoModel, IJuegoEnRedModel)"]
            ModelosSrv["Modelos Locales / Servidor<br/>(FireBaseAuthModel, RedInicioModel, ServidorPartidaModel,<br/>ServidorSincronizacionModel, ServidorTurnoModel)"]
            ModelosRedCli["Modelos Proxy Cliente Red<br/>(RedJuegoModel, RedTurnoModel)"]
        end

        subgraph CapaDatos["3. Capa de Datos (Almacenamiento en Memoria, Pub/Sub y Transporte TCP)"]
            direction LR
            ConnMem["Almacen y Bus de Eventos<br/>(Connection Singleton: Usuarios, Salas, Suscriptores)"]
            CliTCP["Transporte Socket Cliente<br/>(ClienteRed: Envio sincrono + Hilo LectorServidor)"]
        end

        subgraph CapaDominio["4. Capa de Dominio (Nucleo Puro del Juego - Sin Dependencias Externas)"]
            direction LR
            Entidades["Entidades y Reglas<br/>(Partida, Sala, Tablero, Casilla, Ficha,<br/>Jugador, Turno, Dado, ReglasJuego)"]
            EnumsEventos["Estados y Eventos<br/>(Enums Estado*, EventoSala, ServidorListener)"]
            Proto["Protocolo de Red<br/>(Protocolo: Comandos y Difusion TCP)"]
        end
    end

    JDesk -->|"Eventos de UI (Clics, Teclado)"| PresSwing
    JWeb -->|"HTTP Fetch / Polling JSON (Puerto 8081)"| PresWeb

    Boot -.->|"Ensambla e inyecta capas"| CapaPresentacion
    Boot -.->|"Instancia implementaciones"| CapaNegocio
    Boot -.->|"Obtiene instancia"| CapaDatos

    PresSwing -->|"Solo conoce interfaces I...Model"| InterfacesNeg
    PresSocketSrv -->|"Solo conoce IInicioModel, IPartidaModel, ITurnoModel"| InterfacesNeg
    PresWeb -->|"Solo conoce IAuthModel, IInicioModel, IPartidaModel, ITurnoModel"| InterfacesNeg

    ModelosSrv -.->|"Implementa"| InterfacesNeg
    ModelosRedCli -.->|"Implementa"| InterfacesNeg

    ModelosSrv -->|"Persistencia en memoria y notificaciones"| ConnMem
    ModelosRedCli -->|"Envia comandos TCP"| CliTCP
    CliTCP <-->|"Sockets TCP Texto UTF-8 (Puerto 5050)"| PresSocketSrv
    CliTCP -->|"Publica EventoSala local"| ConnMem

    CapaPresentacion -->|"Usa entidades, enums, eventos y protocolo"| CapaDominio
    CapaNegocio -->|"Aplica reglas y muta entidades"| CapaDominio
    CapaDatos -->|"Almacena y serializa entidades"| CapaDominio
```

### Explicacion de los Bloques y su Rol Arquitectonico

| Bloque Conceptual | Rol dentro del Estilo en Capas | Regla de Dependencia Permitida |
|---|---|---|
| **Raiz de Composicion (Arranque)** | Actua como *Composition Root*. Ensambla las instancias concretas de `datos` y `negocio`, inyectando en `presentacion` unicamente las abstracciones (`I...Model`). | Conoce todas las capas exclusivamente durante el arranque del proceso (`Main`, `MainServidor`, `ParchisPinGoApplication`). |
| **1. Capa de Presentacion** | Frontera externa del sistema. Captura interacciones humanas (Swing y SPA Web) o comandos entrantes por socket TCP (`AtiendeJugador`) y renderiza o serializa respuestas sin ejecutar logica de negocio propia. | Solo puede importar `presentacion.*`, interfaces `negocio.I*` y `dominio.*`. |
| **2. Capa de Negocio** | Orquestador de casos de uso (**CU1** Configurar Partida, **CU2** Autenticacion, **CU3** Iniciar Partida, **CU4** Unirse a Sala, **CU5** Solicitar Inicio, **CU6** Ejercer Turno). Permite sustituir ejecucion local (`ServidorTurnoModel`) por ejecucion remota (`RedTurnoModel`) mediante polimorfismo. | Solo puede importar `negocio.*`, `datos.*` y `dominio.*`. Prohibido usar Swing/AWT. |
| **3. Capa de Datos** | Proveedor de persistencia en memoria thread-safe, bus de suscripcion reactiva (`Connection`) y transporte cliente por sockets TCP (`ClienteRed`). | Solo puede importar `datos.*` y `dominio.*`. Prohibido conocer `negocio` o `presentacion`. |
| **4. Capa de Dominio** | Modelo conceptual puro del Parchis. Contiene las entidades, estados, eventos, formato del protocolo y reglas matematicas del tablero y movimientos (`ReglasJuego`). | Solo puede importar `dominio.*`. Cero acoplamiento hacia infraestructura o interfaz. |

---

## 2. Diagrama de Despliegue

### Vista Grafica de Despliegue del Proyecto

<div align="center">
  <img src="./Diagrama-de-despliegue.png" alt="Diagrama de Despliegue fisico y logico de Parchis Pin-Go" width="100%" />
  <p><em>Figura 2.1 — Topologia de despliegue fisico, entornos de ejecucion y artefactos distribuidos de Parchis Pin-Go.</em></p>
</div>

### Diagrama de Despliegue en Mermaid
Archivo fuente individual: [`diagramas_mermaid/02_diagrama_despliegue.txt`](./diagramas_mermaid/02_diagrama_despliegue.txt)

```mermaid
flowchart LR
    subgraph NodoClienteSwing["<<device>> Nodo Cliente Escritorio (1..4 PCs Jugadores)"]
        direction TB
        subgraph JVMCliente["<<executionEnvironment>> JVM Java SE 17+ (Main)"]
            UI_Swing["<<artifact>> Cliente Swing MVC<br/>(VentanaJuego, Vistas, Controladores)"]
            Neg_Cli["<<artifact>> Negocio Cliente<br/>(FireBaseAuthModel, RedJuegoModel, RedTurnoModel)"]
            Dat_Cli["<<artifact>> Datos Cliente<br/>(ClienteRed Socket TCP + Connection Local)"]
            UI_Swing --> Neg_Cli
            Neg_Cli --> Dat_Cli
        end
        ReqCliSwing["Requerimientos:<br/>- SO: Windows / Linux / macOS (Entorno Grafico)<br/>- JRE / JDK 17 o superior<br/>- Red TCP/IP (LAN o Localhost)"]
    end

    subgraph NodoServidorSockets["<<device>> Nodo Servidor de Juego TCP"]
        direction TB
        subgraph JVMServidorTCP["<<executionEnvironment>> JVM Java SE 17+ (MainServidor)"]
            Srv_TCP["<<artifact>> Presentacion Sockets<br/>(ServidorParchis :5050, AtiendeJugador [1 hilo/cliente], SalasEnRed)"]
            Neg_SrvTCP["<<artifact>> Negocio Servidor<br/>(RedInicioModel, ServidorPartidaModel, ServidorTurnoModel)"]
            Dat_SrvTCP["<<artifact>> Datos en Memoria<br/>(Connection Singleton ConcurrentHashMap)"]
            Dom_SrvTCP["<<artifact>> Dominio Parchis<br/>(Partida, Sala, Tablero, ReglasJuego, Protocolo)"]
            Srv_TCP --> Neg_SrvTCP
            Neg_SrvTCP --> Dat_SrvTCP
            Neg_SrvTCP --> Dom_SrvTCP
        end
        ReqSrvTCP["Requerimientos:<br/>- SO: Windows / Linux Server<br/>- JRE / JDK 17 o superior<br/>- Puerto TCP 5050 abierto en Firewall"]
    end

    subgraph NodoClienteWeb["<<device>> Nodo Cliente Web (1..4 Dispositivos)"]
        direction TB
        subgraph BrowserEnv["<<executionEnvironment>> Navegador Web Moderno"]
            SPA_Web["<<artifact>> Cliente Web SPA<br/>(index.html, style.css, app.js Canvas 2D + Web Audio API)"]
        end
        ReqCliWeb["Requerimientos:<br/>- Navegador con soporte HTML5 Canvas, ES6 y Fetch API<br/>- Conectividad HTTP al puerto 8081"]
    end

    subgraph NodoServidorWeb["<<device>> Nodo Servidor de Aplicaciones Web"]
        direction TB
        subgraph SpringBootEnv["<<executionEnvironment>> JVM 17+ / Spring Boot 4.1.1 (Tomcat Embebido :8081)"]
            Ctrl_REST["<<artifact>> Presentacion Web REST<br/>(GameApiController /api/* + Recursos Estaticos)"]
            Neg_SrvWeb["<<artifact>> Beans de Negocio<br/>(FireBaseAuthModel, RedInicioModel, ServidorPartidaModel, ServidorTurnoModel)"]
            Dat_SrvWeb["<<artifact>> Bean de Datos<br/>(Connection Singleton en Memoria)"]
            Dom_SrvWeb["<<artifact>> Dominio Parchis<br/>(Entidades, ReglasJuego, Enums)"]
            Ctrl_REST --> Neg_SrvWeb
            Neg_SrvWeb --> Dat_SrvWeb
            Neg_SrvWeb --> Dom_SrvWeb
        end
        ReqSrvWeb["Requerimientos:<br/>- SO: Windows / Linux / macOS<br/>- JRE / JDK 17+ y Spring Boot WebMVC<br/>- Puerto TCP 8081 disponible"]
    end

    Dat_Cli <-->|"TCP/IP Socket Bidireccional (Puerto 5050)<br/>Protocolo de lineas UTF-8:<br/>Comandos (ENTRAR, CREAR, UNIRSE, LISTO, INICIAR, LANZAR, MOVER, PASAR)<br/>Respuestas (OK/ERROR) y Difusion Push (SALA|, PARTIDA|, EVENTO|)"| Srv_TCP

    SPA_Web <-->|"HTTP/1.1 REST API + JSON Polling (Puerto 8081)<br/>GET / index.html, app.js, style.css<br/>POST/GET /api/auth/* y /api/salas/{codigo}/*"| Ctrl_REST
```

### Especificacion de Nodos, Comunicaciones y Requerimientos

#### A. Descripcion de Nodos
1. **Nodo Cliente Escritorio (`1..4 PCs Jugadores`)**: Estacion de trabajo de cada jugador ejecutando `Main`. Despliega el artefacto `parchis_pin-go.jar` con la interfaz Swing (`VentanaJuego`), los modelos cliente (`RedJuegoModel`, `RedTurnoModel`) y el conector `ClienteRed`. Soporta ademas un modo de simulacion local abriendo multiples ventanas sobre la misma JVM.
2. **Nodo Servidor de Juego TCP (`MainServidor`)**: Equipo central en la red local (o `localhost`) que ejecuta `ServidorParchis`. Mantiene el estado autoritativo de todas las salas y partidas en memoria, asignando un hilo dedicado (`AtiendeJugador`) a cada socket conectado y sincronizando la difusion mediante el monitor `SalasEnRed`.
3. **Nodo Cliente Web (`1..4 Dispositivos`)**: Computadora personal, tableta o telefono movil cuyo navegador descarga la aplicacion SPA desde el servidor web y renderiza el tablero en un lienzo `<canvas>` de 750x750 pixeles.
4. **Nodo Servidor de Aplicaciones Web (`ParchisPinGoApplication`)**: Host que ejecuta Spring Boot 4.1.1 sobre Tomcat embebido. Sirve los activos estaticos de la SPA y procesa las operaciones de negocio mediante `GameApiController`.

#### B. Protocolos y Canales de Comunicacion
- **Canal Sockets TCP (Cliente Escritorio <-> Servidor de Juego TCP)**:
  - **Transporte**: TCP/IP persistente sobre el **puerto `5050`** (timeout de conexion de `3000 ms`, espera maxima por respuesta de `5000 ms`).
  - **Protocolo de aplicacion (`Protocolo.java`)**: Mensajes orientados a linea en texto plano **UTF-8** (`println` / `Scanner.nextLine`):
    - *Comandos del cliente*: `ENTRAR <nombre> <avatar>`, `CREAR <capacidad> <color>`, `UNIRSE <codigo> <color>`, `LISTO`, `INICIAR`, `LANZAR [valorDemo]`, `MOVIBLES <valor>`, `MOVER <idFicha> <valor>`, `GANADOR`, `EXTRA`, `PASAR`, `SALIR`.
    - *Respuestas directas*: `OK <COMANDO> [datos]` o `ERROR <COMANDO> <mensaje>`.
    - *Difusion asincrona push*: `SALA|...`, `PARTIDA|...` y `EVENTO|<tipo>|<texto>` enviados simultaneamente a todos los miembros de la sala.
- **Canal Web HTTP REST (Cliente Web <-> Servidor de Aplicaciones Web)**:
  - **Transporte**: HTTP/1.1 sobre el **puerto `8081`** con politica CORS abierta (`@CrossOrigin(origins = "*")`).
  - **Intercambio de datos**: Cargas utiles **JSON** sobre endpoints REST (`POST /api/auth/login`, `POST /api/salas`, `POST /api/salas/{codigo}/lanzar-dado`, `POST /api/salas/{codigo}/mover-ficha`, etc.) y sincronizacion continua mediante *HTTP Polling* (`GET /api/salas/{codigo}` cada `800 ms`).

#### C. Requerimientos de Instalacion por Nodo

| Nodo | Sistema Operativo | Runtime / Software Requerido | Red y Puertos |
|---|---|---|---|
| **Nodo Cliente Escritorio** | Windows, macOS o Linux con servidor grafico activo | Java JRE o JDK 17+, artefacto `parchis_pin-go.jar` | Salida TCP habilitada hacia IP del servidor en puerto `5050` |
| **Nodo Servidor de Juego TCP** | Windows Server / Desktop o Linux | Java JRE o JDK 17+, artefacto `parchis_pin-go.jar` | Entrada TCP abierta en firewall para el puerto `5050` |
| **Nodo Cliente Web** | Cualquier SO de escritorio o movil (Android, iOS, Windows, macOS, Linux) | Navegador moderno (Chrome, Edge, Firefox, Safari) con HTML5 Canvas, ES6 y Fetch API | Salida HTTP hacia IP del servidor web en puerto `8081` |
| **Nodo Servidor Web** | Windows, Linux o macOS | Java JRE o JDK 17+, artefacto Spring Boot `parchis_pin-go.jar` (Tomcat embebido) | Entrada TCP abierta en firewall para el puerto `8081` |

---

## 3. Diagrama de Componentes

Archivo fuente individual: [`diagramas_mermaid/03_diagrama_componentes.txt`](./diagramas_mermaid/03_diagrama_componentes.txt)

```mermaid
flowchart TB
    subgraph CompArranque["<<component>> Ensamblador / Raiz de Composicion"]
        PkgRoot["Paquete: mx.edu.itson.parchis_pingo<br/>(Main, MainServidor, ParchisPinGoApplication)"]
    end

    subgraph CompPresentacion["<<component>> Componente de Presentacion"]
        direction LR
        SubSwing["<<subcomponent>> Presentacion Escritorio MVC<br/>Paquetes:<br/>- presentacion.vista<br/>- presentacion.controlador"]
        SubRedSrv["<<subcomponent>> Presentacion Servidor Sockets<br/>Paquete:<br/>- presentacion.red"]
        SubWeb["<<subcomponent>> Presentacion Web REST/SPA<br/>Paquetes:<br/>- presentacion.web<br/>- resources.static (html/css/js)"]
    end

    subgraph InterfacesNegocio["Interfaces Provistas por Negocio (Contratos de Capa)"]
        direction LR
        IAuth(("IAuthModel"))
        IInicio(("IInicioModel"))
        IPartida(("IPartidaModel"))
        ISinc(("ISincronizacionModel"))
        ITurno(("ITurnoModel"))
        IRed(("IJuegoEnRedModel"))
    end

    subgraph CompNegocio["<<component>> Componente de Negocio"]
        PkgNegocio["Paquete: mx.edu.itson.parchis_pingo.negocio<br/>Implementaciones Servidor/Local:<br/>- FireBaseAuthModel, RedInicioModel, ServidorPartidaModel,<br/>  ServidorSincronizacionModel, ServidorTurnoModel<br/>Implementaciones Cliente TCP:<br/>- RedJuegoModel, RedTurnoModel"]
    end

    subgraph CompDatos["<<component>> Componente de Datos"]
        direction LR
        SubDatosMem["Almacen y Pub/Sub en Memoria<br/>Paquete: datos<br/>(Connection)"]
        SubDatosRed["Cliente Socket TCP<br/>Paquete: datos.red<br/>(ClienteRed)"]
    end

    subgraph CompDominio["<<component>> Componente de Dominio"]
        PkgDominio["Paquetes:<br/>- dominio.entidades<br/>- dominio.enums<br/>- dominio.eventos (EventoSala, ServidorListener)<br/>- dominio.protocolo (Protocolo)"]
    end

    CompArranque -.->|"Instancia y conecta"| CompPresentacion
    CompArranque -.->|"Instancia"| CompNegocio
    CompArranque -.->|"Obtiene"| CompDatos

    SubSwing -->|"Usa"| IAuth
    SubSwing -->|"Usa"| IInicio
    SubSwing -->|"Usa"| IPartida
    SubSwing -->|"Usa"| ISinc
    SubSwing -->|"Usa"| ITurno
    SubSwing -->|"Usa"| IRed

    SubRedSrv -->|"Usa"| IInicio
    SubRedSrv -->|"Usa"| IPartida
    SubRedSrv -->|"Usa"| ITurno

    SubWeb -->|"Usa"| IAuth
    SubWeb -->|"Usa"| IInicio
    SubWeb -->|"Usa"| IPartida
    SubWeb -->|"Usa"| ITurno

    IAuth --- PkgNegocio
    IInicio --- PkgNegocio
    IPartida --- PkgNegocio
    ISinc --- PkgNegocio
    ITurno --- PkgNegocio
    IRed --- PkgNegocio

    PkgNegocio -->|"Consulta/Guarda/Notifica"| SubDatosMem
    PkgNegocio -->|"Envia comandos TCP"| SubDatosRed
    SubDatosRed <-->|"TCP Puerto 5050 (Protocolo)"| SubRedSrv
    SubDatosRed -->|"Notifica EventoSala"| SubDatosMem

    CompPresentacion -->|"Usa tipos y protocolo"| CompDominio
    CompNegocio -->|"Ejecuta reglas sobre entidades"| CompDominio
    CompDatos -->|"Persiste y reconstruye entidades"| CompDominio
```

### Catalogo de Componentes, Papel Arquitectonico y Paquetes

| Componente | Descripcion Funcional | Papel en el Estilo Arquitectonico | Paquetes Incluidos (`mx.edu.itson.parchis_pingo.*`) |
|---|---|---|---|
| **Ensamblador / Raiz de Composicion** | Inicializa el proceso correspondiente (Escritorio, Servidor TCP o Servidor Web) y cablea las referencias entre capas. | Garantiza la **Inversion de Dependencias** al evitar que la presentacion instancie directamente clases concretas de negocio o datos. | `mx.edu.itson.parchis_pingo` |
| **Componente de Presentacion** | Gestiona vistas y controladores Swing, hilos de atencion de sockets en servidor y endpoints REST junto con el cliente SPA. | **Capa Superior**: desacopla los mecanismos de entrega (GUI, TCP, HTTP) de la logica del juego consumiendo solo contratos `I...Model`. | `presentacion.vista`<br/>`presentacion.controlador`<br/>`presentacion.red`<br/>`presentacion.web`<br/>`resources/static` |
| **Componente de Negocio** | Define las 6 interfaces de servicio y coordina autenticacion, salas, sorteo de turnos, movimientos y sincronizacion. | **Capa Intermedia de Aplicacion**: protege las invariantes de los casos de uso CU1 a CU6 y oculta si la partida corre en memoria local o a traves de un socket remoto. | `negocio` |
| **Componente de Datos** | Administra los mapas concurrentes de entidades, listas de suscriptores de eventos y sockets cliente TCP. | **Capa Inferior de Infraestructura**: aisla el almacenamiento y la comunicacion de red respecto a las reglas de negocio. | `datos`<br/>`datos.red` |
| **Componente de Dominio** | Modela el tablero, casillas, fichas, jugadores, turnos, dado, reglas del Parchis, eventos y protocolo de texto. | **Nucleo Transversal Independiente**: vocabulario comun libre de dependencias tecnologicas utilizado por las tres capas superiores. | `dominio.entidades`<br/>`dominio.enums`<br/>`dominio.eventos`<br/>`dominio.protocolo` |

---

## 4. Diagramas de Paquetes por Componente

### 4.1 Paquetes del Componente de Presentacion
Archivo fuente individual: [`diagramas_mermaid/04a_diagrama_paquetes_presentacion.txt`](./diagramas_mermaid/04a_diagrama_paquetes_presentacion.txt)

```mermaid
flowchart TB
    subgraph CompPresentacion["Componente de Presentacion (mx.edu.itson.parchis_pingo.presentacion)"]
        direction TB

        subgraph PkgControlador["<<package>> presentacion.controlador"]
            CList["Clases Controladoras Swing MVC:<br/>- AuthController (CU2)<br/>- InicioController (CU1)<br/>- UnirsePartidaController (CU4)<br/>- SolicitarInicioController (CU4/CU5)<br/>- IniciarPartidaController (CU3)<br/>- TurnoController (CU6)<br/>- RedController (Sockets Cliente)"]
        end

        subgraph PkgVista["<<package>> presentacion.vista"]
            VList["Pantallas, Dialogos e Infraestructura Swing:<br/>- VentanaJuego (JFrame contenedor), Estilo<br/>- LoginView, RegistroView, RecuperarContrasenaView, RestablecerContrasenaView<br/>- InicioView, ConfigurarPartidaView, IngresarCodigoView, JugarEnRedView<br/>- SalaEsperaView, ConfirmarInicioView, EstadoSolicitudInicioView, SalaIncompletaView<br/>- TableroView (Tablero 15x15 y animaciones)"]
        end

        subgraph PkgRed["<<package>> presentacion.red"]
            RList["Servidor TCP Multihilo:<br/>- ServidorParchis (ServerSocket :5050)<br/>- AtiendeJugador (Runnable por cliente)<br/>- SalasEnRed (Difusion sincronizada por sala)"]
        end

        subgraph PkgWeb["<<package>> presentacion.web + resources/static"]
            WList["Presentacion Web REST y SPA:<br/>- GameApiController (@RestController /api)<br/>- static/index.html, static/css/style.css, static/js/app.js"]
        end
    end

    subgraph Externos["Paquetes Requeridos de Capas Inferiores"]
        direction LR
        ExtNeg["<<package>> negocio<br/>(Solo interfaces I...Model)"]
        ExtDomEnt["<<package>> dominio.entidades"]
        ExtDomEnum["<<package>> dominio.enums"]
        ExtDomEvt["<<package>> dominio.eventos"]
        ExtDomProt["<<package>> dominio.protocolo"]
    end

    PkgControlador <-->|"import / navegacion"| PkgVista
    PkgControlador -.->|"import I...Model"| ExtNeg
    PkgControlador -.->|"import"| ExtDomEnt
    PkgControlador -.->|"import"| ExtDomEnum
    PkgControlador -.->|"import"| ExtDomEvt

    PkgVista -.->|"import ISincronizacionModel"| ExtNeg
    PkgVista -.->|"import"| ExtDomEnt
    PkgVista -.->|"import"| ExtDomEnum
    PkgVista -.->|"import Protocolo.PUERTO"| ExtDomProt

    PkgRed -.->|"import IInicioModel, IPartidaModel"| ExtNeg
    PkgRed -.->|"import"| ExtDomEnt
    PkgRed -.->|"import"| ExtDomEnum
    PkgRed -.->|"import"| ExtDomEvt
    PkgRed -.->|"import Protocolo"| ExtDomProt

    PkgWeb -.->|"import IAuthModel, IInicioModel, IPartidaModel, ITurnoModel"| ExtNeg
    PkgWeb -.->|"import"| ExtDomEnt
    PkgWeb -.->|"import"| ExtDomEnum
```

- **`presentacion.vista`**: Contiene las 15 clases graficas de Swing. Incluye el contenedor principal `VentanaJuego` (`JFrame` con menu de simulacion de red y dado demo), la fabrica visual de tema oscuro `Estilo`, las vistas de cuenta (`LoginView`, `RegistroView`, `RecuperarContrasenaView`, `RestablecerContrasenaView`), navegacion y configuracion (`InicioView`, `ConfigurarPartidaView`, `IngresarCodigoView`, `JugarEnRedView`), sala de espera y dialogos modales/no modales (`SalaEsperaView`, `ConfirmarInicioView`, `EstadoSolicitudInicioView`, `SalaIncompletaView`) y el lienzo interactivo del juego (`TableroView`).
- **`presentacion.controlador`**: Contiene los 7 controladores MVC (`AuthController`, `InicioController`, `UnirsePartidaController`, `SolicitarInicioController`, `IniciarPartidaController`, `TurnoController`, `RedController`) encargados de capturar eventos de usuario, suscribirse como `ServidorListener` a eventos de sala/turno y coordinar las vistas con las interfaces de negocio.
- **`presentacion.red`**: Contiene la interfaz de servidor por sockets TCP compuesta por `ServidorParchis` (ciclo `accept()`), `AtiendeJugador` (interprete de comandos por hilo) y `SalasEnRed` (difusor sincronizado por codigo de sala).
- **`presentacion.web`** *(y `resources/static`)*: Contiene `GameApiController` para exponer toda la funcionalidad por HTTP/JSON hacia el cliente web estatico (`index.html`, `style.css`, `app.js`).

---

### 4.2 Paquetes del Componente de Negocio
Archivo fuente individual: [`diagramas_mermaid/04b_diagrama_paquetes_negocio.txt`](./diagramas_mermaid/04b_diagrama_paquetes_negocio.txt)

```mermaid
flowchart TB
    subgraph CompNegocio["Componente de Negocio"]
        subgraph PkgNegocio["<<package>> mx.edu.itson.parchis_pingo.negocio"]
            direction LR
            GrpInterfaces["Contratos / Interfaces Publicas:<br/>- IAuthModel (CU2)<br/>- IInicioModel (CU1)<br/>- IPartidaModel (CU3)<br/>- ISincronizacionModel (Pub/Sub)<br/>- ITurnoModel (CU6)<br/>- IJuegoEnRedModel (Red TCP)"]
            GrpImplLocalSrv["Implementaciones Servidor / Memoria:<br/>- FireBaseAuthModel<br/>- RedInicioModel<br/>- ServidorPartidaModel<br/>- ServidorSincronizacionModel<br/>- ServidorTurnoModel"]
            GrpImplRedCli["Implementaciones Proxy Cliente TCP:<br/>- RedJuegoModel<br/>- RedTurnoModel"]
        end
    end

    subgraph Externos["Paquetes Requeridos de Capas Inferiores"]
        direction LR
        PkgDatos["<<package>> datos<br/>(Connection)"]
        PkgDatosRed["<<package>> datos.red<br/>(ClienteRed)"]
        PkgDomEnt["<<package>> dominio.entidades<br/>(Usuario, Sala, ConfiguracionPartida,<br/>Partida, Jugador, Turno, Tablero, Ficha,<br/>Casilla, ReglasJuego, ResultadoMovimiento)"]
        PkgDomEvt["<<package>> dominio.eventos<br/>(EventoSala, ServidorListener)"]
    end

    GrpImplLocalSrv -.->|"implements"| GrpInterfaces
    GrpImplRedCli -.->|"implements"| GrpInterfaces

    GrpImplLocalSrv -.->|"import Connection"| PkgDatos
    GrpImplRedCli -.->|"import ClienteRed"| PkgDatosRed

    PkgNegocio -.->|"import"| PkgDomEnt
    PkgNegocio -.->|"import"| PkgDomEvt
```

- **`negocio`**: Concentra las 6 interfaces publicas que sirven de frontera hacia la capa de presentacion (`IAuthModel`, `IInicioModel`, `IPartidaModel`, `ISincronizacionModel`, `ITurnoModel`, `IJuegoEnRedModel`), las 5 implementaciones autoritativas que operan sobre `Connection` (`FireBaseAuthModel`, `RedInicioModel`, `ServidorPartidaModel`, `ServidorSincronizacionModel`, `ServidorTurnoModel`) y las 2 implementaciones proxy cliente que traducen acciones de negocio en comandos TCP sobre `ClienteRed` (`RedJuegoModel`, `RedTurnoModel`).

---

### 4.3 Paquetes del Componente de Datos
Archivo fuente individual: [`diagramas_mermaid/04c_diagrama_paquetes_datos.txt`](./diagramas_mermaid/04c_diagrama_paquetes_datos.txt)

```mermaid
flowchart TB
    subgraph CompDatos["Componente de Datos (mx.edu.itson.parchis_pingo.datos)"]
        direction LR
        subgraph PkgDatos["<<package>> datos"]
            ClsConn["Clases:<br/>- Connection (Singleton)<br/>  Almacen concurrente de Usuarios, Salas,<br/>  Codigos de recuperacion y Suscriptores"]
        end

        subgraph PkgDatosRed["<<package>> datos.red"]
            ClsCliRed["Clases:<br/>- ClienteRed<br/>  Socket TCP cliente, cola de respuestas,<br/>  hilo LectorServidor y copia local de Sala/Partida"]
        end
    end

    subgraph Externos["Paquetes Requeridos del Componente de Dominio"]
        direction LR
        PkgDomEnt["<<package>> dominio.entidades<br/>(Usuario, Sala, ConfiguracionPartida, Partida,<br/>Turno, Jugador, JugadorAdmin, JugadorInvitado, Ficha)"]
        PkgDomEnum["<<package>> dominio.enums<br/>(EstadoSala, EstadoPartida)"]
        PkgDomEvt["<<package>> dominio.eventos<br/>(EventoSala, ServidorListener)"]
        PkgDomProt["<<package>> dominio.protocolo<br/>(Protocolo)"]
    end

    PkgDatosRed -.->|"import Connection (notificar EventoSala)"| PkgDatos

    PkgDatos -.->|"import Sala, Usuario"| PkgDomEnt
    PkgDatos -.->|"import EventoSala, ServidorListener"| PkgDomEvt

    PkgDatosRed -.->|"import entidades"| PkgDomEnt
    PkgDatosRed -.->|"import EstadoSala, EstadoPartida"| PkgDomEnum
    PkgDatosRed -.->|"import EventoSala"| PkgDomEvt
    PkgDatosRed -.->|"import Protocolo"| PkgDomProt
```

- **`datos`**: Contiene `Connection`, almacen Singleton en memoria que simula Firebase Authentication y Realtime Database mediante estructuras concurrentes (`ConcurrentHashMap`, `CopyOnWriteArrayList`), precargando cuentas de demostracion y despachando objetos `EventoSala` en el `Executor` configurado.
- **`datos.red`**: Contiene `ClienteRed`, responsable de abrir el `Socket` TCP hacia el servidor, sincronizar comandos salientes y respuestas entrantes mediante una `BlockingQueue<String>` y mantener un hilo demonio `LectorServidor` que reconstruye las copias locales de `Sala` y `Partida` ante cada mensaje de difusion.

---

### 4.4 Paquetes del Componente de Dominio
Archivo fuente individual: [`diagramas_mermaid/04d_diagrama_paquetes_dominio.txt`](./diagramas_mermaid/04d_diagrama_paquetes_dominio.txt)

```mermaid
flowchart TB
    subgraph CompDominio["Componente de Dominio (mx.edu.itson.parchis_pingo.dominio)"]
        direction TB

        subgraph PkgProtocolo["<<package>> dominio.protocolo"]
            PList["Clases:<br/>- Protocolo (PUERTO 5050, serializacion SALA|, PARTIDA|, EVENTO|)"]
        end

        subgraph PkgEventos["<<package>> dominio.eventos"]
            EvList["Clases e Interfaces:<br/>- EventoSala (y enum interno EventoSala.Tipo)<br/>- ServidorListener (Interfaz Observer)"]
        end

        subgraph PkgEntidades["<<package>> dominio.entidades"]
            EnList["Entidades y Reglas Puras del Juego (17 clases):<br/>- Usuario, Jugador, JugadorAdmin, JugadorInvitado<br/>- ConfiguracionPartida, Sala, SolicitudUnirse, SolicitudInicio, RespuestaJugador<br/>- Partida, Turno, Dado, Tablero, Casilla, Ficha<br/>- ReglasJuego, ResultadoMovimiento"]
        end

        subgraph PkgEnums["<<package>> dominio.enums"]
            EmList["Enumeraciones de Estado (4 enums):<br/>- EstadoSala (ESPERANDO, INICIO_SOLICITADO, EN_JUEGO)<br/>- EstadoPartida (CREADA, EN_CURSO, FINALIZADA, ABANDONADA)<br/>- EstadoSolicitud (PENDIENTE, ACEPTADA, RECHAZADA, CANCELADA, EXPIRADA)<br/>- EstadoRespuesta (RESPONDIENDO, LISTO, NO_LISTO)"]
        end
    end

    PkgProtocolo -.->|"import Sala, Partida, Turno, Jugador"| PkgEntidades
    PkgProtocolo -.->|"import EventoSala"| PkgEventos
    PkgEventos -.->|"import Sala"| PkgEntidades
    PkgEntidades -.->|"import EstadoSala, EstadoPartida, EstadoSolicitud, EstadoRespuesta"| PkgEnums
```

- **`dominio.entidades`**: Contiene las 17 clases nucleares del juego: cuentas y roles (`Usuario`, `Jugador`, `JugadorAdmin`, `JugadorInvitado`), gestion de antesala (`ConfiguracionPartida`, `Sala`, `SolicitudUnirse`, `SolicitudInicio`, `RespuestaJugador`) y motor de partida (`Partida`, `Turno`, `Dado`, `Tablero`, `Casilla`, `Ficha`, `ReglasJuego`, `ResultadoMovimiento`).
- **`dominio.enums`**: Contiene las 4 enumeraciones que tipifican los estados validos de salas (`EstadoSala`), partidas (`EstadoPartida`), solicitudes (`EstadoSolicitud`) y confirmaciones de jugadores (`EstadoRespuesta`).
- **`dominio.eventos`**: Contiene el mensaje inmutable `EventoSala` (con su enumeracion `EventoSala.Tipo`) y el contrato observador `ServidorListener`.
- **`dominio.protocolo`**: Contiene `Protocolo`, definicion formal de puerto (`5050`), delimitadores, limpieza de caracteres reservados y serializacion determinista de `Sala`, `Partida` y `EventoSala`.

---

## 5. Diagramas de Clases por Componente y Subsistema

### Vista Panoramica de Clases por Capas

<div align="center">
  <img src="./Diagrama-de-clases-capas.png" alt="Diagrama General de Clases por Capas de Parchis Pin-Go" width="100%" />
  <p><em>Figura 5.1 — Mapa completo de clases agrupadas por capa arquitectonica (Arranque, Presentacion, Negocio, Datos y Dominio transversal).</em></p>
</div>

> [!NOTE]
> Para maximizar la legibilidad estructural, el Componente de Presentacion se divide a continuacion en sus dos subsistemas naturales: **5.1 Escritorio Swing MVC** y **5.2 Red TCP, Web REST y Ensambladores**, seguidos por **5.3 Negocio**, **5.4 Datos** y **5.5 Dominio**.

### 5.1 Clases de Presentacion — Subsistema Escritorio Swing MVC
Archivo fuente individual: [`diagramas_mermaid/05a_diagrama_clases_presentacion_swing_mvc.txt`](./diagramas_mermaid/05a_diagrama_clases_presentacion_swing_mvc.txt)

```mermaid
classDiagram
    class ServidorListener {
        <<interface>>
        +eventoSala(EventoSala evento) void
    }

    class VentanaJuego {
        -Usuario usuario
        -Jugador jugadorLocal
        -Sala sala
        -int valorDadoDemo
        -ISincronizacionModel sincronizacion
        +mostrar(JComponent vista) void
        +entrarSala(Sala sala, Jugador jugador) void
        +setSesionRed(Sala sala, Jugador jugador) void
        +salirDeSala() void
        +alCerrar(Runnable r) void
        +setControladores(InicioController i, UnirsePartidaController u, SolicitarInicioController s, IniciarPartidaController ip, TurnoController t) void
        +getUsuario() Usuario
        +getJugadorLocal() Jugador
        +getSala() Sala
    }

    class Estilo {
        <<final>>
        +aplicarTema() void
        +colorDe(String nombre) Color
        +columna() JPanel
        +tarjeta() JPanel
        +botonPrimario(String texto) JButton
        +botonSecundario(String texto) JButton
        +avatar(String avatar, Color color, int tam) Icon
    }

    class AuthController {
        -LoginView loginView
        -RegistroView registroView
        -RecuperarContrasenaView recuperarView
        -RestablecerContrasenaView restablecerView
        -IAuthModel authModel
        -VentanaJuego ventana
        -String emailEnRecuperacion
        +iniciar() void
        -manejarLogin() void
        -manejarRegistro() void
        -manejarRecuperacion() void
        -manejarRestablecimiento() void
    }

    class InicioController {
        -InicioView inicioView
        -ConfigurarPartidaView configurarView
        -IInicioModel inicioModel
        -VentanaJuego ventana
        -Runnable cerrarSesion
        +iniciar() void
        +setCerrarSesion(Runnable r) void
        -manejarMenuInicio() void
        -manejarConfiguracionPartida() void
    }

    class UnirsePartidaController {
        -IngresarCodigoView ingresarCodigoView
        -SalaEsperaView salaEsperaView
        -IPartidaModel partidaModel
        -ISincronizacionModel sincronizacion
        -VentanaJuego ventana
        -Sala sala
        +iniciar() void
        +unirsePartida(String codigo) void
        +notificarVista() void
    }

    class SolicitarInicioController {
        -SalaEsperaView salaEsperaView
        -ConfirmarInicioView confirmarView
        -EstadoSolicitudInicioView estadoView
        -SalaIncompletaView incompletaView
        -IPartidaModel partidaModel
        -ISincronizacionModel sincronizacion
        -VentanaJuego ventana
        -Sala sala
        -Jugador jugadorLocal
        -SolicitudInicio solicitud
        +iniciar(Sala sala, Jugador jugador) void
        +toggleListo() void
        +iniciarSolicitudInicio() void
        +confirmarSolicitudInicio() void
        +manejarRespuestaJugador(String idSol, String idJug, boolean aceptada) void
        +cancelarSolicitudInicio(String idSol) void
        +verificarTodosListos(String idSol) boolean
        +lanzarPartida(String codigoSala) void
        +eventoSala(EventoSala e) void
    }

    class IniciarPartidaController {
        -SalaEsperaView salaEsperaView
        -TableroView tableroView
        -IPartidaModel partidaModel
        -VentanaJuego ventana
        +iniciar() void
        +manejarIniciarPartida() void
        +manejarPartidaIniciada(Partida partida) void
        +manejarPartidaIniciada(Partida partida, ITurnoModel turnoModel) void
    }

    class TurnoController {
        -TableroView tableroView
        -VentanaJuego ventana
        -ISincronizacionModel sincronizacion
        -ITurnoModel turnoModel
        -int valorDado
        -Partida partida
        +iniciar() void
        +setPartida(Partida partida, ITurnoModel turnoModel) void
        +actualizarTablero() void
        +eventoSala(EventoSala e) void
        -manejarLanzarDado() void
        -manejarSeleccionFicha() void
        -manejarFinTurno(ResultadoMovimiento resultado) void
    }

    class RedController {
        -JugarEnRedView redView
        -SalaEsperaView salaView
        -IJuegoEnRedModel redModel
        -VentanaJuego ventana
        -boolean jugando
        +iniciar() void
        -conectar() void
        -crearSala() void
        -unirse() void
        -mostrarSala(Sala sala) void
        -iniciarPartida(Partida partida) void
        -salirDeSala() void
    }

    class LoginView {
        +getEmail() String
        +getPassword() String
        +mostrarMensaje(String msg) void
        +limpiar() void
        +addLoginListener(ActionListener l) void
        +addIrRegistroListener(ActionListener l) void
    }

    class RegistroView {
        +getDatosRegistro() Usuario
        +mostrarMensaje(String msg) void
        +limpiar() void
        +addRegistroListener(ActionListener l) void
    }

    class RecuperarContrasenaView {
        +getEmailRecuperacion() String
        +mostrarMensaje(String msg) void
        +addEnviarCodigoListener(ActionListener l) void
    }

    class RestablecerContrasenaView {
        +getCodigoAutenticacion() String
        +getNuevaContrasena() String
        +getRepetirContrasena() String
        +addRestablecerListener(ActionListener l) void
    }

    class InicioView {
        +mostrarMenu(Usuario usuario) void
        +addCrearPartidaListener(ActionListener l) void
        +addUnirsePartidaListener(ActionListener l) void
        +addJugarEnRedListener(ActionListener l) void
        +addCerrarSesionListener(ActionListener l) void
    }

    class ConfigurarPartidaView {
        +getDatosConfiguracion() ConfiguracionPartida
        +mostrarMensaje(String msg) void
        +reiniciar() void
        +addCrearSalaListener(ActionListener l) void
    }

    class IngresarCodigoView {
        +mostrarFormulario() void
        +capturarCodigo() String
        +mostrarError(String msg) void
        +addUnirseListener(ActionListener l) void
    }

    class JugarEnRedView {
        +getIp() String
        +getPuerto() String
        +getColor() String
        +getCapacidad() int
        +getCodigo() String
        +mostrarConectado(boolean c, String srv) void
        +addConectarListener(ActionListener l) void
        +addCrearSalaListener(ActionListener l) void
        +addUnirseListener(ActionListener l) void
    }

    class SalaEsperaView {
        +mostrarSala(Sala sala, Jugador local) void
        +actualizarLista(List~Jugador~ lista, int capacidad) void
        +mostrarSolicitudInicio(boolean visible) void
        +addToggleListoListener(ActionListener l) void
        +addIniciarJuegoListener(ActionListener l) void
        +addSalirListener(ActionListener l) void
    }

    class ConfirmarInicioView {
        +mostrarConfirmacion(int listos, int total) void
        +cerrar() void
        +addConfirmarListener(ActionListener l) void
    }

    class EstadoSolicitudInicioView {
        +mostrarEstadoSolicitud(int segundos) void
        +actualizarEstado(Map estados) void
        +cerrar() void
    }

    class SalaIncompletaView {
        +mostrar(Map estados, int listos, int total) void
        +cerrar() void
    }

    class TableroView {
        +mostrarTablero(Partida partida) void
        +mostrarSorteoTurnos(Map resultados) void
        +resaltarTurno(Jugador jugador) void
        +getFichaSeleccionada() Ficha
        +mostrarValorDado(int valor) void
        +resaltarFichasMovibles(List~Ficha~ fichas) void
        +actualizarTablero(Tablero tablero) void
        +habilitarDado(boolean habilitar) void
        +mostrarGanador(Jugador ganador, boolean esLocal) boolean
        +addLanzarDadoListener(ActionListener l) void
        +addSeleccionarFichaListener(MouseListener l) void
    }

    ServidorListener <|.. SolicitarInicioController
    ServidorListener <|.. TurnoController

    VentanaJuego --> InicioController
    VentanaJuego --> UnirsePartidaController
    VentanaJuego --> SolicitarInicioController
    VentanaJuego --> IniciarPartidaController
    VentanaJuego --> TurnoController

    AuthController --> LoginView
    AuthController --> RegistroView
    AuthController --> RecuperarContrasenaView
    AuthController --> RestablecerContrasenaView
    AuthController --> VentanaJuego

    InicioController --> InicioView
    InicioController --> ConfigurarPartidaView
    InicioController --> VentanaJuego

    UnirsePartidaController --> IngresarCodigoView
    UnirsePartidaController --> SalaEsperaView
    UnirsePartidaController --> VentanaJuego

    SolicitarInicioController --> SalaEsperaView
    SolicitarInicioController --> ConfirmarInicioView
    SolicitarInicioController --> EstadoSolicitudInicioView
    SolicitarInicioController --> SalaIncompletaView
    SolicitarInicioController --> VentanaJuego

    IniciarPartidaController --> SalaEsperaView
    IniciarPartidaController --> TableroView
    IniciarPartidaController --> VentanaJuego

    TurnoController --> TableroView
    TurnoController --> VentanaJuego

    RedController --> InicioView
    RedController --> JugarEnRedView
    RedController --> SalaEsperaView
    RedController --> VentanaJuego

    TableroView ..> Estilo
    SalaEsperaView ..> Estilo
    ConfigurarPartidaView ..> Estilo
    LoginView ..> Estilo
```

---

### 5.2 Clases de Presentacion — Subsistemas Red TCP, Web REST y Ensambladores
Archivo fuente individual: [`diagramas_mermaid/05b_diagrama_clases_presentacion_red_y_web.txt`](./diagramas_mermaid/05b_diagrama_clases_presentacion_red_y_web.txt)

```mermaid
classDiagram
    class Runnable {
        <<interface>>
        +run() void
    }

    class IAuthModel {
        <<interface>>
    }

    class IInicioModel {
        <<interface>>
    }

    class IPartidaModel {
        <<interface>>
    }

    class ITurnoModel {
        <<interface>>
    }

    class ServidorParchis {
        -int puerto
        -boolean modoDemo
        -IInicioModel inicioModel
        -IPartidaModel partidaModel
        +ServidorParchis(int puerto, boolean modoDemo, IInicioModel inicio, IPartidaModel partida)
        +iniciar() void
    }

    class AtiendeJugador {
        -Socket cliente
        -boolean modoDemo
        -IInicioModel inicioModel
        -IPartidaModel partidaModel
        -PrintWriter salida
        -Usuario usuario
        -Jugador jugador
        -Sala sala
        +AtiendeJugador(Socket cliente, boolean modoDemo, IInicioModel inicio, IPartidaModel partida)
        +run() void
        +enviar(String linea) void
        -responder(String mensaje) String
        -entrar(List~String~ partes) String
        -crear(List~String~ partes) String
        -unirse(List~String~ partes) String
        -listo() String
        -iniciar() String
        -lanzar(List~String~ partes) String
        -movibles(List~String~ partes) String
        -mover(List~String~ partes) String
        -ganador() String
        -extra() String
        -pasar() String
        -salir() String
        -difundirPartida(Partida partida, Tipo tipo) void
    }

    class SalasEnRed {
        <<final>>
        -Map JUGADORES
        +agregar(String codigoSala, AtiendeJugador jugador) void
        +quitar(String codigoSala, AtiendeJugador jugador) void
        +difundir(String codigoSala, List~String~ lineas) void
        +conectados(String codigoSala) int
    }

    class GameApiController {
        -IAuthModel authModel
        -IInicioModel inicioModel
        -IPartidaModel partidaModel
        -boolean modoDemo
        +login(Map body) ResponseEntity
        +registro(Map body) ResponseEntity
        +recuperar(Map body) ResponseEntity
        +restablecer(Map body) ResponseEntity
        +crearSala(Map body) ResponseEntity
        +obtenerSala(String codigo) ResponseEntity
        +unirseSala(String codigo, Map body) ResponseEntity
        +toggleListo(String codigo, Map body) ResponseEntity
        +solicitarInicio(String codigo, Map body) ResponseEntity
        +responderSolicitud(String codigo, Map body) ResponseEntity
        +iniciarPartida(String codigo) ResponseEntity
        +lanzarDado(String codigo, Map body) ResponseEntity
        +moverFicha(String codigo, Map body) ResponseEntity
        +pasarTurno(String codigo, Map body) ResponseEntity
        +salirSala(String codigo, Map body) ResponseEntity
        -manejarFinTurno(ITurnoModel tm, Jugador j, ResultadoMovimiento r) void
    }

    class Main {
        -int ventanas
        +main(List~String~ args) void
        +abrirVentanaJugador() VentanaJuego
    }

    class MainServidor {
        +main(List~String~ args) void
    }

    class ParchisPinGoApplication {
        +main(List~String~ args) void
        +conexion() Connection
        +authModel(Connection c) IAuthModel
        +inicioModel(Connection c) IInicioModel
        +partidaModel(Connection c) IPartidaModel
    }

    Runnable <|.. AtiendeJugador
    ServidorParchis ..> AtiendeJugador : crea un hilo por cliente
    AtiendeJugador ..> SalasEnRed : registra y difunde
    SalasEnRed o-- AtiendeJugador : agrupa por codigoSala

    ServidorParchis --> IInicioModel
    ServidorParchis --> IPartidaModel
    AtiendeJugador --> IInicioModel
    AtiendeJugador --> IPartidaModel
    AtiendeJugador ..> ITurnoModel

    GameApiController --> IAuthModel
    GameApiController --> IInicioModel
    GameApiController --> IPartidaModel
    GameApiController ..> ITurnoModel

    MainServidor ..> ServidorParchis : inicia en puerto 5050
    ParchisPinGoApplication ..> GameApiController : inyecta Beans Spring
```

---

### 5.3 Clases del Componente de Negocio
Archivo fuente individual: [`diagramas_mermaid/05c_diagrama_clases_negocio.txt`](./diagramas_mermaid/05c_diagrama_clases_negocio.txt)

```mermaid
classDiagram
    class IAuthModel {
        <<interface>>
        +validarCredenciales(String email, String password) boolean
        +enviarCodigoRecuperacion(String email) boolean
        +restablecerContrasena(String email, String codigo, String nuevaPassword) boolean
        +verificarDisponibilidad(String email) boolean
        +crearPerfil(Usuario usuario) boolean
        +obtenerUsuario(String email) Usuario
        +getUltimoCodigoEnviado() String
    }

    class IInicioModel {
        <<interface>>
        +crearSala(ConfiguracionPartida config) boolean
        +generarCodigoSala() String
        +verificarConexion() boolean
        +obtenerSala(String codigoSala) Sala
    }

    class IPartidaModel {
        <<interface>>
        +obtenerSala(String codigoSala) Sala
        +validarRequisitosInicio(Sala sala) String
        +crearPartida(Sala sala) Partida
        +sortearPrimerTurno(Partida partida) Map
        +notificarInicio(Partida partida) void
        +abandonarPartida(Partida partida, String idJugador) void
        +crearTurnoModel(Partida partida) ITurnoModel
    }

    class ISincronizacionModel {
        <<interface>>
        +suscribir(String codigoSala, ServidorListener listener) void
        +desuscribir(String codigoSala, ServidorListener listener) void
        +notificar(EventoSala evento) void
        +hayConexion() boolean
        +simularFallaDeRed(boolean falla) void
    }

    class ITurnoModel {
        <<interface>>
        +lanzarDado() int
        +obtenerFichasMovibles(Jugador jugador, int valor) List~Ficha~
        +moverFicha(Ficha ficha, int valor) ResultadoMovimiento
        +verificarGanador(Jugador jugador) boolean
        +pasarTurno() Jugador
        +getTablero() Tablero
        +tieneTiroExtra() boolean
        +fijarSiguienteTiro(int valor) void
    }

    class IJuegoEnRedModel {
        <<interface>>
        +conectar(String ip, int puerto, Usuario usuario) void
        +crearSala(int capacidad, String color) String
        +unirse(String codigoSala, String color) void
        +cambiarListo() void
        +iniciarPartida() void
        +salir() void
        +cerrar() void
        +estaConectado() boolean
        +getSala() Sala
        +getJugadorLocal() Jugador
        +crearTurnoModel() ITurnoModel
        +setAlCambiarSala(Consumer alCambiarSala) void
        +setAlIniciarPartida(Consumer alIniciarPartida) void
        +setAlDesconectarse(Runnable alDesconectarse) void
    }

    class FireBaseAuthModel {
        -Connection firebaseConnection
        -String ultimoCodigoEnviado
        +FireBaseAuthModel(Connection firebaseConnection)
        +validarCredenciales(String email, String password) boolean
        +enviarCodigoRecuperacion(String email) boolean
        +restablecerContrasena(String email, String codigo, String nueva) boolean
        +verificarDisponibilidad(String email) boolean
        +crearPerfil(Usuario usuario) boolean
        +obtenerUsuario(String email) Usuario
        +getUltimoCodigoEnviado() String
    }

    class RedInicioModel {
        -SecureRandom random
        -Connection redConnection
        +RedInicioModel(Connection redConnection)
        +crearSala(ConfiguracionPartida config) boolean
        +generarCodigoSala() String
        +verificarConexion() boolean
        +obtenerSala(String codigoSala) Sala
    }

    class ServidorPartidaModel {
        -Connection servidorConnection
        -ReglasJuego reglas
        +ServidorPartidaModel(Connection servidorConnection)
        +obtenerSala(String codigoSala) Sala
        +validarRequisitosInicio(Sala sala) String
        +crearPartida(Sala sala) Partida
        +sortearPrimerTurno(Partida partida) Map
        +abandonarPartida(Partida partida, String idJugador) void
        +crearTurnoModel(Partida partida) ITurnoModel
        +notificarInicio(Partida partida) void
    }

    class ServidorSincronizacionModel {
        -Connection servidorConnection
        +ServidorSincronizacionModel(Connection servidorConnection)
        +suscribir(String codigoSala, ServidorListener listener) void
        +desuscribir(String codigoSala, ServidorListener listener) void
        +notificar(EventoSala evento) void
        +hayConexion() boolean
        +simularFallaDeRed(boolean falla) void
    }

    class ServidorTurnoModel {
        -Connection servidorConnection
        -ReglasJuego reglas
        -Partida partida
        +ServidorTurnoModel(Connection servidorConnection, Partida partida)
        +lanzarDado() int
        +obtenerFichasMovibles(Jugador jugador, int valor) List~Ficha~
        +moverFicha(Ficha ficha, int valor) ResultadoMovimiento
        +verificarGanador(Jugador jugador) boolean
        +pasarTurno() Jugador
        +getTablero() Tablero
        +tieneTiroExtra() boolean
        +fijarSiguienteTiro(int valor) void
        -sincronizar(Tipo tipo, String mensaje) void
    }

    class RedJuegoModel {
        -Executor entregaEventos
        -ClienteRed cliente
        -Consumer alCambiarSala
        -Consumer alIniciarPartida
        -Runnable alDesconectarse
        +RedJuegoModel(Executor entregaEventos)
        +conectar(String ip, int puerto, Usuario usuario) void
        +crearSala(int capacidad, String color) String
        +unirse(String codigoSala, String color) void
        +cambiarListo() void
        +iniciarPartida() void
        +salir() void
        +cerrar() void
        +crearTurnoModel() ITurnoModel
    }

    class RedTurnoModel {
        -ClienteRed red
        -int siguienteTiro
        -int eventosMovibles
        -String idsMovibles
        +RedTurnoModel(ClienteRed red)
        +lanzarDado() int
        +obtenerFichasMovibles(Jugador jugador, int valor) List~Ficha~
        +moverFicha(Ficha ficha, int valor) ResultadoMovimiento
        +verificarGanador(Jugador jugador) boolean
        +pasarTurno() Jugador
        +getTablero() Tablero
        +tieneTiroExtra() boolean
        +fijarSiguienteTiro(int valor) void
    }

    class Connection {
        <<Datos>>
    }

    class ClienteRed {
        <<Datos>>
    }

    IAuthModel <|.. FireBaseAuthModel
    IInicioModel <|.. RedInicioModel
    IPartidaModel <|.. ServidorPartidaModel
    ISincronizacionModel <|.. ServidorSincronizacionModel
    ITurnoModel <|.. ServidorTurnoModel
    ITurnoModel <|.. RedTurnoModel
    IJuegoEnRedModel <|.. RedJuegoModel

    ServidorPartidaModel ..> ServidorTurnoModel : crea en crearTurnoModel()
    RedJuegoModel ..> RedTurnoModel : crea en crearTurnoModel()

    FireBaseAuthModel --> Connection
    RedInicioModel --> Connection
    ServidorPartidaModel --> Connection
    ServidorSincronizacionModel --> Connection
    ServidorTurnoModel --> Connection

    RedJuegoModel *-- ClienteRed
    RedTurnoModel --> ClienteRed
```

---

### 5.4 Clases del Componente de Datos
Archivo fuente individual: [`diagramas_mermaid/05d_diagrama_clases_datos.txt`](./diagramas_mermaid/05d_diagrama_clases_datos.txt)

```mermaid
classDiagram
    class Connection {
        <<final>>
        -Connection INSTANCIA
        -boolean conectado
        -Map usuarios
        -Map salas
        -Map codigosRecuperacion
        -Map suscriptores
        -Executor entregaEventos
        -Connection()
        +getInstancia() Connection
        +setEntregaEventos(Executor entregaEventos) void
        +isConectado() boolean
        +setConectado(boolean conectado) void
        +buscarUsuario(String email) Usuario
        +guardarUsuario(Usuario u) void
        +totalUsuarios() int
        +guardarCodigoRecuperacion(String email, String codigo) void
        +obtenerCodigoRecuperacion(String email) String
        +guardarSala(Sala sala) void
        +buscarSala(String codigo) Sala
        +existeSala(String codigo) boolean
        +suscribir(String codigoSala, ServidorListener l) void
        +desuscribir(String codigoSala, ServidorListener l) void
        +notificar(EventoSala evento) void
    }

    class ClienteRed {
        -long ESPERA_RESPUESTA_MS
        -Socket socket
        -PrintWriter salida
        -BlockingQueue~String~ respuestas
        -Object candadoEnvio
        -Map jugadores
        -Sala sala
        -Partida partida
        -String idJugadorLocal
        -Consumer alCambiarSala
        -Consumer alIniciarPartida
        -Runnable alDesconectarse
        -boolean cerrando
        -Executor entregaEventos
        +ClienteRed()
        +ClienteRed(Executor entregaEventos)
        +conectar(String ip, int puerto, Usuario usuario) void
        +pedir(String comando) String
        +cerrar() void
        -enviarYEsperar(String comando) String
        -escuchar(Scanner entrada) void
        -aplicarSala(List~String~ campos) void
        -aplicarPartida(List~String~ campos) void
        -avisarEvento(Tipo tipo, String texto) void
        +getJugador(String id) Jugador
        +getJugadorLocal() Jugador
        +getIdJugadorLocal() String
        +getSala() Sala
        +getPartida() Partida
        +estaConectado() boolean
        +getFicha(Jugador jugador, int idFicha) Ficha
        +setAlCambiarSala(Consumer c) void
        +setAlIniciarPartida(Consumer c) void
        +setAlDesconectarse(Runnable r) void
    }

    class Usuario {
        <<Dominio>>
    }

    class Sala {
        <<Dominio>>
    }

    class Partida {
        <<Dominio>>
    }

    class ServidorListener {
        <<interface>>
        +eventoSala(EventoSala evento) void
    }

    class EventoSala {
        <<Dominio>>
    }

    class Protocolo {
        <<Dominio>>
    }

    Connection o-- Usuario : almacena
    Connection o-- Sala : almacena
    Connection o-- ServidorListener : notifica suscriptores
    Connection ..> EventoSala : despacha

    ClienteRed --> Sala : mantiene copia local
    ClienteRed --> Partida : mantiene copia local
    ClienteRed ..> Protocolo : limpia y parsea tramas
    ClienteRed ..> Connection : publica EventoSala recibido
    ClienteRed ..> EventoSala : crea aviso local
```

---

### 5.5 Clases del Componente de Dominio
Archivo fuente individual: [`diagramas_mermaid/05e_diagrama_clases_dominio.txt`](./diagramas_mermaid/05e_diagrama_clases_dominio.txt)

```mermaid
classDiagram
    class EstadoSala {
        <<enumeration>>
        ESPERANDO
        INICIO_SOLICITADO
        EN_JUEGO
    }

    class EstadoPartida {
        <<enumeration>>
        CREADA
        EN_CURSO
        FINALIZADA
        ABANDONADA
    }

    class EstadoSolicitud {
        <<enumeration>>
        PENDIENTE
        ACEPTADA
        RECHAZADA
        CANCELADA
        EXPIRADA
    }

    class EstadoRespuesta {
        <<enumeration>>
        RESPONDIENDO
        LISTO
        NO_LISTO
    }

    class Usuario {
        -String idUsuario
        -String email
        -String password
        -String nombreUsuario
        -String avatar
        +getIdUsuario() String
        +getEmail() String
        +getNombreUsuario() String
        +getAvatar() String
    }

    class Jugador {
        -String idJugador
        -String nombreUsuario
        -String avatar
        -String color
        -boolean listo
        -boolean conectado
        -int fichasEnMeta
        -List~Ficha~ fichas
        +responderSolicitudInicio(boolean acepta) void
        +esHost() boolean
        +setColor(String color) void
        +incrementarFichasEnMeta() void
        +getFichas() List~Ficha~
    }

    class JugadorAdmin {
        -boolean esHost
        +esHost() boolean
        +evaluarSolicitud(SolicitudUnirse solicitud, Sala sala) boolean
        +aceptarSolicitud(SolicitudUnirse solicitud) void
        +rechazarSolicitud(SolicitudUnirse solicitud) void
    }

    class JugadorInvitado {
        -String codigoSala
        +ingresarCodigo(String codigo) void
        +solicitarUnirse() SolicitudUnirse
        +getCodigoSala() String
    }

    class ConfiguracionPartida {
        -int numJugadores
        -String colorInicial
        -String modoJuego
        -boolean reglasBarrera
        -boolean reglasCaptura
        -double apuesta
        -String codigoSala
        +setCodigoSala(String codigo) void
    }

    class Sala {
        -String codigoSala
        -int capacidad
        -EstadoSala estado
        -List~Jugador~ jugadores
        -ConfiguracionPartida configuracion
        -LocalDateTime fechaCreacion
        -List~SolicitudUnirse~ solicitudes
        -SolicitudInicio solicitudInicio
        -Partida partida
        +validarCodigo(String codigo) boolean
        +estaLlena() boolean
        +agregarJugador(Jugador jugador) boolean
        +removerJugador(String idJugador) boolean
        +estanTodosListos() boolean
        +estaListaParaIniciar() boolean
        +crearSolicitudInicio(int timeoutSeg) SolicitudInicio
        +iniciarPartida() void
        +colorDisponible(String color) boolean
        +siguienteColorLibre() String
    }

    class SolicitudUnirse {
        -String codigoIngresado
        -EstadoSolicitud estado
        -LocalDateTime fechaHora
        -Jugador jugador
        +aceptar() void
        +rechazar() void
    }

    class SolicitudInicio {
        -String idSolicitud
        -int timeoutSegundos
        -EstadoSolicitud estado
        -LocalDateTime fechaCreacion
        -Map respuestas
        +registrarRespuesta(String idJugador, EstadoRespuesta resp) void
        +estaTotalmenteAceptada() boolean
        +hayRechazo() boolean
        +haExpirado() boolean
        +segundosRestantes() int
        +cancelar() void
        +cancelarPorTimeout() void
        +cancelarPorRechazo() void
    }

    class RespuestaJugador {
        -String idJugador
        -EstadoRespuesta estado
        +setEstado(EstadoRespuesta estado) void
    }

    class Partida {
        -String idPartida
        -String codigoSala
        -EstadoPartida estado
        -List~Jugador~ jugadores
        -Turno turnoActual
        -Dado dado
        -Tablero tablero
        -Map resultadosSorteo
        -boolean reglasBarrera
        -boolean reglasCaptura
        -Jugador ganador
        -int ultimoValorDado
        -int totalTiros
        -List~String~ eventos
        -int totalEventos
        +crear(Sala sala) Partida
        +iniciar() void
        +estaEnCurso() boolean
        +lanzarDado() int
        +siguienteTurno() Jugador
        +finalizar(Jugador ganador) void
        +abandonarPartida(String idJugador) void
        +restaurar(EstadoPartida est, Jugador gan, int ultVal, int tiros, List~String~ evs, int totEvs) void
        +agregarEvento(String evento) void
    }

    class Turno {
        -int numeroTurno
        -Jugador jugadorEnTurno
        -List~Jugador~ ordenJugadores
        -int tirosSeguidos
        -int valorDado
        -int ultimoTiro
        -Ficha ultimaFichaMovida
        +asignarPrimerTurno(Map resultados) void
        +registrarTiro(int valor) void
        +siguiente() Jugador
        +restaurar(int num, Jugador enTurno, List~Jugador~ orden, int val, int seg, int ult) void
        +hayMovimientoPendiente() boolean
    }

    class Dado {
        -int valorActual
        -int valorForzado
        +lanzar() int
        +forzarSiguiente(int valor) void
    }

    class Tablero {
        +int TOTAL_CASILLAS
        +int CASILLAS_PASILLO
        +int PROGRESO_META
        -List~Casilla~ casillas
        +indiceColor(String color) int
        +casillaSalida(String color) int
        +casillaAbsoluta(String color, int progreso) int
        +esSalida(int casilla) boolean
        +esSeguro(int casilla) boolean
        +getCasilla(int posicion) Casilla
        +actualizarPosiciones(List~Jugador~ jugadores) void
    }

    class Casilla {
        -int numero
        -String tipo
        -List~Ficha~ fichas
        +estaBloqueada() boolean
        +esSegura() boolean
        +agregarFicha(Ficha ficha) void
        +quitarFicha(Ficha ficha) void
        +vaciar() void
    }

    class Ficha {
        -int idFicha
        -String color
        -String estado
        -int posicion
        -int progreso
        +salirDeBase() void
        +avanzar(int casillas) void
        +moverA(int nuevoProgreso) void
        +regresarABase() void
        +estaEnBase() boolean
        +estaEnRecorrido() boolean
        +estaEnPasillo() boolean
        +estaEnMeta() boolean
    }

    class ReglasJuego {
        +int VALOR_SALIDA
        +int VALOR_TIRO_EXTRA
        -int maxTirosSeguidos
        -Partida partida
        +validarRequisitosInicio(Sala sala) boolean
        +puedeSalirDeBase(int valor) boolean
        +validarMovimiento(Ficha ficha, int valor) boolean
        +calcularDestino(Ficha ficha, int valor) int
        +casillaDestino(Ficha ficha, int valor) Casilla
        +hayCaptura(Casilla destino, Ficha ficha) boolean
        +fichaCapturada(Casilla destino, Ficha ficha) Ficha
        +formaBloqueo(Casilla destino, Ficha ficha) boolean
        +daTurnoExtra(int valor, int tirosSeguidos) boolean
        +pierdeTurnoPorSeises(int tirosSeguidos) boolean
    }

    class ResultadoMovimiento {
        -boolean movimientoValido
        -boolean huboCaptura
        -boolean formoBloqueo
        -boolean llegoAMeta
        -boolean turnoExtra
        -Ficha ficha
        -int progresoInicial
        -Ficha fichaCapturada
    }

    class EventoSala {
        -Tipo tipo
        -Sala sala
        -String mensaje
        +getTipo() Tipo
        +getSala() Sala
        +getMensaje() String
    }

    class ServidorListener {
        <<interface>>
        +eventoSala(EventoSala evento) void
    }

    class Protocolo {
        <<final>>
        +int PUERTO
        +String SEPARADOR
        +limpiar(String texto) String
        +limpiarTexto(String texto) String
        +sala(Sala sala) String
        +partida(Partida p) String
        +evento(Tipo tipo, String texto) String
    }

    Jugador <|-- JugadorAdmin
    Jugador <|-- JugadorInvitado
    Jugador ..> Usuario : se crea desde
    Jugador *-- "4" Ficha : posee

    Sala *-- ConfiguracionPartida
    Sala o-- "2..4" Jugador
    Sala *-- "0..*" SolicitudUnirse
    Sala *-- "0..1" SolicitudInicio
    Sala --> "0..1" Partida
    Sala --> EstadoSala

    SolicitudUnirse --> Jugador
    SolicitudUnirse --> EstadoSolicitud
    JugadorAdmin ..> SolicitudUnirse : evalua
    JugadorInvitado ..> SolicitudUnirse : crea

    SolicitudInicio *-- "2..4" RespuestaJugador
    SolicitudInicio --> EstadoSolicitud
    RespuestaJugador --> EstadoRespuesta

    Partida *-- Dado
    Partida *-- Tablero
    Partida *-- Turno
    Partida o-- "2..4" Jugador
    Partida --> EstadoPartida

    Tablero *-- "52" Casilla
    Casilla o-- "0..2" Ficha
    Turno --> Jugador : jugadorEnTurno

    ReglasJuego --> Partida : valida sobre
    ResultadoMovimiento --> Ficha

    EventoSala --> Sala
    ServidorListener ..> EventoSala
    Protocolo ..> Sala : serializa
    Protocolo ..> Partida : serializa
    Protocolo ..> EventoSala : serializa
```

---

## 6. Diagrama de Secuencia: Envio de un Dato desde un Jugador hasta los Demas

Archivo fuente individual: [`diagramas_mermaid/06_diagrama_secuencia_jugador_a_demas.txt`](./diagramas_mermaid/06_diagrama_secuencia_jugador_a_demas.txt)

Este diagrama detalla la comunicacion intercomponencial completa cuando el **Jugador A (en turno)** ejecuta un movimiento de ficha y el cambio de estado se propaga de forma autoritativa hasta las vistas de los **Demas Jugadores (B, C y D)**.

```mermaid
sequenceDiagram
    autonumber
    actor JA as Jugador A (En Turno)
    participant PresA as Presentacion Cliente A (TableroView / TurnoController)
    participant NegA as Negocio Cliente A (RedTurnoModel : ITurnoModel)
    participant DatA as Datos Cliente A (ClienteRed Socket)
    participant PresSrv as Presentacion Servidor TCP (AtiendeJugador / SalasEnRed)
    participant NegSrv as Negocio Servidor (ServidorPartidaModel / ServidorTurnoModel)
    participant DomSrv as Dominio (ReglasJuego / Partida / Protocolo)
    participant DatB as Datos Demas Jugadores (ClienteRed / Connection)
    participant PresB as Presentacion Demas Jugadores (TurnoController / TableroView)
    actor JB as Demas Jugadores (B, C, D)

    JA->>PresA: Selecciona ficha a mover en TableroView
    PresA->>NegA: moverFicha(ficha, valorDado)
    NegA->>DatA: pedir("MOVER idFicha valorDado")
    DatA->>PresSrv: TCP println("MOVER idFicha valorDado") [Puerto 5050]

    PresSrv->>NegSrv: crearTurnoModel(partida).moverFicha(ficha, valor)
    NegSrv->>DomSrv: validarMovimiento(), casillaDestino(), fichaCapturada(), formaBloqueo()
    DomSrv-->>NegSrv: Destino valido y efectos de jugada
    NegSrv->>DomSrv: ficha.avanzar(valor), tablero.actualizarPosiciones(), partida.agregarEvento(msg)
    DomSrv-->>NegSrv: ResultadoMovimiento
    NegSrv-->>PresSrv: ResultadoMovimiento

    PresSrv->>DomSrv: Protocolo.partida(partida) y Protocolo.evento(MOVIMIENTO_REALIZADO, msg)
    DomSrv-->>PresSrv: Tramas "PARTIDA|..." y "EVENTO|MOVIMIENTO_REALIZADO|..."

    par Difusion Push a todos los clientes de la sala (SalasEnRed.difundir)
        PresSrv->>DatB: TCP println("PARTIDA|...") y println("EVENTO|MOVIMIENTO_REALIZADO|...")
        DatB->>DatB: Hilo LectorServidor ejecuta aplicarPartida() (actualiza copia Dominio)
        DatB->>DatB: avisarEvento() -> Connection.notificar(EventoSala)
        DatB->>PresB: Executor Swing -> eventoSala(EventoSala)
        PresB->>PresB: mostrarMensaje(msg) y actualizarTablero(tablero)
        PresB-->>JB: Renderiza y anima el movimiento en pantalla en tiempo real
    and Respuesta directa de confirmacion al Jugador A
        PresSrv-->>DatA: TCP println("OK MOVER captura bloqueo meta extra desde")
        DatA-->>NegA: Cadena de respuesta desencolada de BlockingQueue
        NegA-->>PresA: ResultadoMovimiento
        PresA-->>JA: Actualiza tablero local y verifica fin de turno / tiro extra
    end
```

### Trazabilidad del Flujo entre Componentes
1. **Captura en Presentacion Emisora**: `TableroView` detecta la ficha seleccionada por clic y notifica a `TurnoController`, el cual invoca `ITurnoModel.moverFicha(ficha, valorDado)`.
2. **Traduccion en Negocio y Transporte en Datos Emisor**: `RedTurnoModel` construye el comando `"MOVER <idFicha> <valor>"` y llama a `ClienteRed.pedir()`, que transmite la trama por el socket TCP al puerto `5050` y aguarda la confirmacion en su `BlockingQueue`.
3. **Recepcion y Validacion Autoritativa en Servidor**: El hilo `AtiendeJugador` del Jugador A recibe la linea y delega en `ServidorTurnoModel`, que aplica `ReglasJuego` sobre `Partida`, `Tablero`, `Casilla` y `Ficha`.
4. **Serializacion y Difusion Multicliente**: `AtiendeJugador` serializa el estado completo mediante `Protocolo.partida()` y `Protocolo.evento()`, invocando `SalasEnRed.difundir()` para escribir ambas lineas en los flujos de salida TCP de todos los jugadores conectados a la sala, antes de retornar `"OK MOVER ..."` al emisor.
5. **Reconstruccion y Renderizado en Clientes Receptores**: El hilo `LectorServidor` de cada `ClienteRed` remoto procesa `PARTIDA|...` actualizando las entidades locales de `Dominio` (`aplicarPartida`) y ante `EVENTO|...` publica un `EventoSala` en `Connection.notificar()`, el cual se ejecuta sobre el hilo de eventos de Swing (`SwingUtilities::invokeLater`) activando `TurnoController.eventoSala()` y la animacion casilla por casilla en `TableroView`.

---

## 7. Diagramas de Secuencia del Flujo Principal de cada Componente

### 7.1 Flujo Principal del Componente de Presentacion
Archivo fuente individual: [`diagramas_mermaid/07a_diagrama_secuencia_flujo_presentacion.txt`](./diagramas_mermaid/07a_diagrama_secuencia_flujo_presentacion.txt)

Representa la orquestacion MVC de vistas y controladores durante una sesion completa de usuario (autenticacion, configuracion de sala, solicitud de inicio, apertura del tablero y ejecucion del turno) consumiendo exclusivamente contratos `I...Model`.

```mermaid
sequenceDiagram
    autonumber
    actor Jugador
    participant LoginV as LoginView
    participant AuthC as AuthController
    participant ConfigV as InicioView / ConfigurarPartidaView
    participant InicioC as InicioController
    participant SalaV as SalaEsperaView / ConfirmarInicioView
    participant SolicC as SolicitarInicioController
    participant InicPartC as IniciarPartidaController
    participant TabV as TableroView
    participant TurnoC as TurnoController
    participant INeg as Interfaces Negocio (IAuth / IInicio / IPartida / ISinc / ITurno)

    Jugador->>LoginV: Ingresa correo, password y pulsa Iniciar Sesion
    LoginV->>AuthC: manejarLogin()
    AuthC->>INeg: IAuthModel.validarCredenciales(email, password)
    INeg-->>AuthC: true y Usuario autenticado
    AuthC->>InicioC: ventana.setUsuario(u) e iniciar()
    InicioC->>ConfigV: mostrarMenu(usuario)

    Jugador->>ConfigV: Configura partida y pulsa Crear Sala
    ConfigV->>InicioC: manejarConfiguracionPartida()
    InicioC->>INeg: IInicioModel.generarCodigoSala() y crearSala(config)
    INeg-->>InicioC: Sala creada
    InicioC->>SolicC: ventana.entrarSala(sala, anfitrion)
    SolicC->>INeg: ISincronizacionModel.suscribir(codigoSala, this)
    SolicC->>SalaV: mostrarSala(sala, anfitrion)

    Jugador->>SalaV: Anfitrion pulsa Iniciar Juego y confirma
    SalaV->>SolicC: confirmarSolicitudInicio()
    SolicC->>INeg: ISincronizacionModel.notificar(SOLICITUD_INICIO)
    Note over SolicC,SalaV: Todos los jugadores confirman LISTO
    SolicC->>InicPartC: lanzarPartida() -> manejarIniciarPartida()
    InicPartC->>INeg: IPartidaModel.validarRequisitosInicio(), crearPartida(), sortearPrimerTurno()
    InicPartC->>INeg: IPartidaModel.notificarInicio(partida)
    INeg-->>SolicC: eventoSala(PARTIDA_INICIADA)
    SolicC->>InicPartC: manejarPartidaIniciada(partida)
    InicPartC->>TabV: mostrarTablero(partida) y mostrarSorteoTurnos()
    InicPartC->>TurnoC: setPartida(partida, turnoModel) y actualizarTablero()

    Jugador->>TabV: Clic en Lanzar Dado y clic en Ficha resaltada
    TabV->>TurnoC: manejarLanzarDado()
    TurnoC->>INeg: ITurnoModel.lanzarDado() y obtenerFichasMovibles()
    INeg-->>TurnoC: valorDado y lista de fichas movibles
    TurnoC->>TabV: mostrarValorDado() y resaltarFichasMovibles()
    TabV->>TurnoC: manejarSeleccionFicha()
    TurnoC->>INeg: ITurnoModel.moverFicha(ficha, valorDado)
    INeg-->>TurnoC: ResultadoMovimiento
    TurnoC->>INeg: verificarGanador() / tieneTiroExtra() / pasarTurno()
    TurnoC->>TabV: actualizarTablero() y resaltarTurno()
```

---

### 7.2 Flujo Principal del Componente de Negocio
Archivo fuente individual: [`diagramas_mermaid/07b_diagrama_secuencia_flujo_negocio.txt`](./diagramas_mermaid/07b_diagrama_secuencia_flujo_negocio.txt)

Representa la coordinacion de casos de uso dentro de los modelos de negocio (`FireBaseAuthModel`, `RedInicioModel`, `ServidorSincronizacionModel`, `ServidorPartidaModel` y `ServidorTurnoModel`), incluyendo el algoritmo de sorteo con desempate, validacion de tres seises consecutivos y sincronizacion de eventos.

```mermaid
sequenceDiagram
    autonumber
    participant Client as Capa Presentacion (Consumidor I...Model)
    participant AuthM as FireBaseAuthModel
    participant InicioM as RedInicioModel
    participant PartidaM as ServidorPartidaModel
    participant TurnoM as ServidorTurnoModel
    participant SincM as ServidorSincronizacionModel
    participant Datos as Capa Datos (Connection)
    participant Dom as Capa Dominio (Sala / Partida / Turno / ReglasJuego)

    Client->>AuthM: validarCredenciales(email, password)
    AuthM->>Datos: buscarUsuario(email)
    Datos-->>AuthM: Usuario
    AuthM-->>Client: true

    Client->>InicioM: generarCodigoSala() y crearSala(config)
    InicioM->>Datos: existeSala(codigo) y guardarSala(new Sala(config))
    InicioM-->>Client: true

    Client->>SincM: suscribir(codigoSala, listener)
    SincM->>Datos: suscribir(codigoSala, listener)

    Client->>PartidaM: validarRequisitosInicio(sala)
    PartidaM->>Dom: reglas.cumpleMinimoJugadores(sala) y sala.estanTodosListos()
    Dom-->>PartidaM: Requisitos validos
    PartidaM-->>Client: null (sin errores)

    Client->>PartidaM: crearPartida(sala) y sortearPrimerTurno(partida)
    PartidaM->>Dom: Partida.crear(sala), partida.iniciar(), sala.iniciarPartida()
    loop Desempate automatico en maximo valor de dado
        PartidaM->>Dom: partida.getDado().lanzar()
    end
    PartidaM->>Dom: turno.asignarPrimerTurno(resultados) y partida.setTurnoActual(turno)
    Client->>PartidaM: notificarInicio(partida)
    PartidaM->>Datos: notificar(EventoSala PARTIDA_INICIADA)

    Client->>PartidaM: crearTurnoModel(partida)
    PartidaM-->>Client: new ServidorTurnoModel(connection, partida)

    Client->>TurnoM: lanzarDado()
    TurnoM->>Dom: partida.lanzarDado() y turno.registrarTiro(valor)
    TurnoM->>Dom: reglas.pierdeTurnoPorSeises() / obtenerFichasMovibles()
    TurnoM->>Datos: notificar(EventoSala DADO_LANZADO)
    TurnoM-->>Client: valor

    Client->>TurnoM: moverFicha(ficha, valor)
    TurnoM->>Dom: reglas.validarMovimiento(), casillaDestino(), fichaCapturada(), formaBloqueo()
    TurnoM->>Dom: ficha.salirDeBase() o ficha.avanzar(valor) y tablero.actualizarPosiciones()
    TurnoM->>Datos: notificar(EventoSala MOVIMIENTO_REALIZADO)
    TurnoM-->>Client: ResultadoMovimiento

    alt Jugador completa 4 fichas en meta
        Client->>TurnoM: verificarGanador(jugador)
        TurnoM->>Dom: partida.finalizar(jugador)
        TurnoM->>Datos: notificar(EventoSala PARTIDA_FINALIZADA)
    else Sin tiro extra de 6
        Client->>TurnoM: pasarTurno()
        TurnoM->>Dom: partida.siguienteTurno()
        TurnoM->>Datos: notificar(EventoSala TURNO_CAMBIADO)
    end
```

---

### 7.3 Flujo Principal del Componente de Datos
Archivo fuente individual: [`diagramas_mermaid/07c_diagrama_secuencia_flujo_datos.txt`](./diagramas_mermaid/07c_diagrama_secuencia_flujo_datos.txt)

Representa la gestion concurrente de `Connection` y el protocolo de doble hilo de `ClienteRed` (peticiones bloqueantes con timeout mediante `BlockingQueue` frente a recepcion asincrona continua de tramas `SALA|`, `PARTIDA|` y `EVENTO|` en `LectorServidor`).

```mermaid
sequenceDiagram
    autonumber
    participant Neg as Capa de Negocio
    participant CliRed as ClienteRed (datos.red)
    participant HiloLector as Hilo LectorServidor (ClienteRed.escuchar)
    participant Sock as Socket TCP (:5050)
    participant Conn as Connection Singleton (datos)
    participant Listener as Suscriptores (ServidorListener)

    Neg->>Conn: guardarUsuario(u) / guardarSala(sala)
    Conn->>Conn: Almacena en ConcurrentHashMap (usuarios, salas)
    Neg->>Conn: suscribir(codigoSala, listener)
    Conn->>Conn: Registra en CopyOnWriteArrayList de suscriptores

    Neg->>CliRed: conectar(ip, puerto, usuario)
    CliRed->>Sock: connect(InetSocketAddress, 3000ms)
    CliRed->>HiloLector: Thread.start() -> escuchar(Scanner)
    CliRed->>CliRed: pedir("ENTRAR nombre avatar")
    CliRed->>Sock: salida.println("ENTRAR nombre avatar")
    Sock-->>HiloLector: Recibe linea "OK ENTRAR J1"
    HiloLector->>CliRed: respuestas.add("OK ENTRAR J1") [BlockingQueue]
    CliRed-->>Neg: idJugadorLocal = "J1"

    loop Mientras el servidor envie lineas por el Socket TCP
        Sock-->>HiloLector: nextLine() desde el servidor
        alt Respuesta a comando (OK o ERROR)
            HiloLector->>CliRed: respuestas.add(linea)
            Note over CliRed: Desbloquea poll() en enviarYEsperar()
        else Difusion de estado de sala (SALA|...)
            HiloLector->>CliRed: aplicarSala(campos)
            CliRed->>CliRed: Reconstruye ConfiguracionPartida, Sala y Jugadores locales
            CliRed-->>Neg: entregaEventos.execute(alCambiarSala)
        else Difusion de estado de partida (PARTIDA|...)
            HiloLector->>CliRed: aplicarPartida(campos)
            CliRed->>CliRed: Actualiza progresos de Fichas, Turno.restaurar() y Partida.restaurar()
            opt Primera vez que llega la partida
                CliRed-->>Neg: entregaEventos.execute(alIniciarPartida)
            end
        else Difusion de evento de juego (EVENTO|tipo|texto)
            HiloLector->>CliRed: avisarEvento(tipo, texto)
            CliRed->>Conn: Connection.getInstancia().notificar(new EventoSala(tipo, sala, texto))
            Conn->>Listener: entregaEventos.execute(() -> listener.eventoSala(evento))
        end
    end
```

---

### 7.4 Flujo Principal del Componente de Dominio
Archivo fuente individual: [`diagramas_mermaid/07d_diagrama_secuencia_flujo_dominio.txt`](./diagramas_mermaid/07d_diagrama_secuencia_flujo_dominio.txt)

Representa la interaccion pura entre entidades del Parchis: registro de jugadores y sus 4 fichas en `BASE`, confirmacion de `SolicitudInicio`, inicializacion de las 52 casillas del `Tablero`, ordenamiento horario de `Turno`, evaluacion matematica en `ReglasJuego` (salida con `5`, bloqueos, capturas en casillas no seguras y llegada exacta a `META` en progreso `56`) y serializacion en `Protocolo`.

```mermaid
sequenceDiagram
    autonumber
    participant Sala as Sala / SolicitudInicio
    participant Jug as Jugador (Admin / Invitado)
    participant Part as Partida
    participant Turno as Turno / Dado
    participant Reglas as ReglasJuego
    participant Tab as Tablero / Casilla
    participant Ficha as Ficha
    participant Prot as Protocolo

    Sala->>Jug: agregarJugador(anfitrion) y agregarJugador(invitado)
    Jug->>Ficha: setColor(color) -> crea 4 Fichas en estado BASE (progreso -1)
    Sala->>Sala: crearSolicitudInicio(timeout) -> EstadoSala.INICIO_SOLICITADO
    Sala->>Jug: registrarRespuesta(LISTO) -> estanTodosListos() = true

    Reglas->>Sala: validarRequisitosInicio(sala) [minimo 2, conectados y listos]
    Part->>Sala: Partida.crear(sala) e iniciar() -> EstadoPartida.EN_CURSO
    Part->>Tab: Inicializa 52 Casillas (SALIDA, SEGURO, NORMAL)
    Turno->>Turno: asignarPrimerTurno(resultadosSorteo) en sentido horario

    Part->>Turno: lanzarDado() -> Dado.lanzar()
    Turno->>Turno: registrarTiro(valor) [incrementa tirosSeguidos si valor == 6]

    Reglas->>Tab: calcularDestino(ficha, valor)
    alt Ficha en BASE y valor == 5
        Reglas->>Tab: Verifica si cabe o captura en casillaSalida(color)
        Ficha->>Ficha: salirDeBase() -> moverA(0) [estado RECORRIDO]
    else Ficha en RECORRIDO o PASILLO
        Reglas->>Tab: Verifica ausencia de bloqueos en ruta y tiro exacto a META (56)
        Reglas->>Tab: Evalua fichaCapturada(destino, ficha) y formaBloqueo(destino, ficha)
        opt Hay captura en casilla no segura o salida
            Reglas->>Ficha: rival.regresarABase() [progreso -1, posicion 0]
        end
        Ficha->>Ficha: avanzar(valor) -> moverA(progreso + valor)
        opt Ficha alcanza PROGRESO_META (56)
            Jug->>Jug: incrementarFichasEnMeta()
        end
    end

    Tab->>Tab: actualizarPosiciones(jugadores) -> recoloca Fichas en Casillas 1..52
    Prot->>Part: Protocolo.partida(partida) -> genera linea serializada PARTIDA|...
```

---

## Anexo: Indice de Archivos Mermaid Individuales

Todos los diagramas se encuentran disponibles individualmente en formato `.txt` con sintaxis Mermaid pura (listos para importarse directamente en *Mermaid Live Editor*, *Draw.io* o *IntelliJ IDEA*) dentro de [`diagramas_mermaid/`](./diagramas_mermaid):

| Codigo | Archivo Fuente (`.txt`) | Vista Arquitectonica |
|---|---|---|
| **01** | [`01_diagrama_conceptual.txt`](./diagramas_mermaid/01_diagrama_conceptual.txt) | Diagrama conceptual de la solucion y estilo en capas |
| **02** | [`02_diagrama_despliegue.txt`](./diagramas_mermaid/02_diagrama_despliegue.txt) | Diagrama de despliegue fisico, protocolos y requerimientos |
| **03** | [`03_diagrama_componentes.txt`](./diagramas_mermaid/03_diagrama_componentes.txt) | Diagrama de componentes, contratos `I...Model` y paquetes |
| **04a** | [`04a_diagrama_paquetes_presentacion.txt`](./diagramas_mermaid/04a_diagrama_paquetes_presentacion.txt) | Diagrama de paquetes — Componente de Presentacion |
| **04b** | [`04b_diagrama_paquetes_negocio.txt`](./diagramas_mermaid/04b_diagrama_paquetes_negocio.txt) | Diagrama de paquetes — Componente de Negocio |
| **04c** | [`04c_diagrama_paquetes_datos.txt`](./diagramas_mermaid/04c_diagrama_paquetes_datos.txt) | Diagrama de paquetes — Componente de Datos |
| **04d** | [`04d_diagrama_paquetes_dominio.txt`](./diagramas_mermaid/04d_diagrama_paquetes_dominio.txt) | Diagrama de paquetes — Componente de Dominio |
| **05a** | [`05a_diagrama_clases_presentacion_swing_mvc.txt`](./diagramas_mermaid/05a_diagrama_clases_presentacion_swing_mvc.txt) | Diagrama de clases — Presentacion Escritorio Swing MVC |
| **05b** | [`05b_diagrama_clases_presentacion_red_y_web.txt`](./diagramas_mermaid/05b_diagrama_clases_presentacion_red_y_web.txt) | Diagrama de clases — Presentacion Red TCP, Web REST y Arranque |
| **05c** | [`05c_diagrama_clases_negocio.txt`](./diagramas_mermaid/05c_diagrama_clases_negocio.txt) | Diagrama de clases — Componente de Negocio |
| **05d** | [`05d_diagrama_clases_datos.txt`](./diagramas_mermaid/05d_diagrama_clases_datos.txt) | Diagrama de clases — Componente de Datos |
| **05e** | [`05e_diagrama_clases_dominio.txt`](./diagramas_mermaid/05e_diagrama_clases_dominio.txt) | Diagrama de clases — Componente de Dominio |
| **06** | [`06_diagrama_secuencia_jugador_a_demas.txt`](./diagramas_mermaid/06_diagrama_secuencia_jugador_a_demas.txt) | Diagrama de secuencia — Envio de un dato desde un jugador a los demas |
| **07a** | [`07a_diagrama_secuencia_flujo_presentacion.txt`](./diagramas_mermaid/07a_diagrama_secuencia_flujo_presentacion.txt) | Diagrama de secuencia — Flujo principal de Presentacion |
| **07b** | [`07b_diagrama_secuencia_flujo_negocio.txt`](./diagramas_mermaid/07b_diagrama_secuencia_flujo_negocio.txt) | Diagrama de secuencia — Flujo principal de Negocio |
| **07c** | [`07c_diagrama_secuencia_flujo_datos.txt`](./diagramas_mermaid/07c_diagrama_secuencia_flujo_datos.txt) | Diagrama de secuencia — Flujo principal de Datos |
| **07d** | [`07d_diagrama_secuencia_flujo_dominio.txt`](./diagramas_mermaid/07d_diagrama_secuencia_flujo_dominio.txt) | Diagrama de secuencia — Flujo principal de Dominio |
