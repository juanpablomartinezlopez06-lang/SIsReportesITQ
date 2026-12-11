# FixITQ - Sistema de Reporte de Incidencias en Campus

**Asignatura:** Tópicos Avanzados de Programación (SCD-1027)  
**Institución:** TecNM Campus Querétaro  
**Periodo:** Agosto - Diciembre 2026  
**PRD Seleccionado:** PRD 2 - FixITQ (Sistema de Reporte de Incidencias en Campus)  

---

## 📌 1. Visión General y Roles de Usuario

**FixITQ** es una aplicación móvil nativa desarrollada en Kotlin para Android que permite a la comunidad del **Instituto Tecnológico de Querétaro (Campus Centro)** reportar fallas de infraestructura (lámparas, mobiliario, fugas, laboratorios, etc.) en tiempo real con evidencias fotográficas y geolocalización efímera.

### Roles de Usuario Implementados:
1. **Estudiante / Alumno:** Registra su perfil con correo institucional `@itq.edu.mx`, captura evidencias fotográficas (Cámara/Galería), selecciona la zona afectada del catálogo de 28 edificios y consulta el estado de sus reportes.
2. **Docente / Maestro:** Registro adaptativo por área/departamento (ej. *Inglés, Matemáticas, Sistemas*), permitiendo emitir reportes prioritarios.
3. **Personal de Mantenimiento / Administración:** Acceso seguro con NIP oficial (`0003`), visualización en tiempo real de todos los reportes, filtro por semáforo (*Pendiente*, *En proceso*, *Resuelto*), actualización de prioridades, subida de evidencia de reparación, respuesta explicativa y notificación push al usuario.

---

## 📷 2. Demostración Visual (Screenshots de la Aplicación)

### 🔐 Autenticación, Registro y Ajustes
| 🔑 Inicio de Sesión (Login) | 🎓 Registro Alumno | 👨‍🏫 Registro Docente | ⚙️ Ajustes y Modo Oscuro |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/01_login.png" width="210"/> | <img src="screenshots/02_registro_alumno.png" width="210"/> | <img src="screenshots/03_registro_docente.png" width="210"/> | <img src="screenshots/04_ajustes.png" width="210"/> |

### 🛠️ Tableros, Geolocalización y Gestión de Mantenimiento
| 📋 Tablero Alumno (Mis Reportes) | 🛠️ Panel Mantenimiento Admin | 📍 Detalle e Integración Maps | 🛠️ Respuesta y Resolución |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/05_tablero_alumno.png" width="210"/> | <img src="screenshots/06_tablero_admin.png" width="210"/> | <img src="screenshots/07_detalle_1.png" width="210"/> | <img src="screenshots/08_detalle_2.png" width="210"/> |

---

## 🛠️ 3. Matriz de Requisitos Técnicos Implementados

| Módulo / Requisito | Estado | Detalles de Implementación |
| :--- | :---: | :--- |
| **Autenticación Restrictiva** | ✅ | Exclusiva con correo `@itq.edu.mx`, NIP privado de 3 dígitos y soporte para Alumnos, Docentes y Administración. |
| **Persistencia NoSQL (Cloud Firestore)** | ✅ | Estructura optimizada para colecciones `usuarios` e `incidencias` con actualización en tiempo real (*Snapshot Listener*). |
| **Geolocalización GPS Efímera** | ✅ | Validación de perímetro del Campus ITQ (240m), cálculo en metros con `distanceTo()` y privacidad estricta (no guarda coordenadas privadas del alumno). |
| **Mapa Interactivo (Google Maps)** | ✅ | Botón directo para visualizar la ubicación del edificio en Google Maps con su marcador. |
| **Captura de Evidencias Fotográficas** | ✅ | Cámara (`FileProvider`) y Galería. Codificación Base64 en Firestore sin costos ($0 USD en Plan Spark). |
| **Notificaciones Push (FCM / Locales)** | ✅ | Servicio `FixITQFirebaseMessagingService` y `NotificationHelper` para avisos de actualización y eliminación. |
| **Flujo de Eliminación Avisada** | ✅ | El administrador registra el motivo de eliminación y el alumno recibe un aviso claro con botón para desestimarlo. |
| **Modo Oscuro Dinámico** | ✅ | Soporte completo con `ThemeHelper` y `SharedPreferences` garantizando 100% de legibilidad de textos en pantalla. |

---

## 📱 4. Cuentas de Prueba (Demo Accounts)

Para facilitar la revisión y auditoría docente:

| Rol | Usuario / Correo | NIP / Clave |
| :--- | :--- | :--- |
| **Administrador / Mantenimiento** | `solucionesITQ@itq.edu.mx` | `0003` |
| **Alumno de Prueba** | `21140123@itq.edu.mx` (o solo `21140123`) | `123` |
| **Docente de Prueba** | `maestro.sistemas@itq.edu.mx` | `456` |

---

## 🚀 5. Instrucciones de Compilación y Ejecución

### Prerrequisitos:
- Android Studio Ladybug / Jellyfish o posterior.
- JDK 17 o superior.
- Dispositivo físico o Emulador AVD con Android 8.0 (API 26) o superior.

### Pasos:
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/juanpablomartinezlopez06-lang/SIsReportesITQ.git
   ```
2. Abrir el proyecto en Android Studio.
3. Sincronizar Gradle (`Sync Project with Gradle Files`).
4. Compilar e instalar la app en el emulador o teléfono.

---

## 🧪 6. Ejecución de Pruebas Automatizadas

- **Pruebas Unitarias Locales (JUnit 4):**
  ```bash
  ./gradlew test
  ```
- **Pruebas de Interfaz Automatizadas (Espresso):**
  ```bash
  ./gradlew connectedDebugAndroidTest
  ```
