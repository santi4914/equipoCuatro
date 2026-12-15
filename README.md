# equipoCuatro — DogApp

DogApp - Agenda de citas para mascotas. Miniproyectos 1 y 2 de Desarrollo de Aplicaciones
para Dispositivos Moviles (Univalle). Equipo 4. La entrega del Miniproyecto 1 quedó marcada
con la etiqueta `proyecto-1`.

## Equipo 4

- Juan Manuel Rodriguez Ortiz
- Santiago Valencia Aguiño
- Andres Fernando Perea Castillo
- Andres Mauricio Ramirez Rengifo

## Enlaces

- Repositorio: https://github.com/santi4914/equipoCuatro
- Tablero Jira (proyecto EC): https://equipocuatro.atlassian.net/jira/software/projects/EC/boards/1

## Stack

| Componente | Versión |
|---|---|
| Lenguaje | Kotlin 2.3.20 |
| Android Gradle Plugin | 9.0.1 (Kotlin integrado de AGP 9) |
| Gradle (wrapper) | 9.1.0 |
| KSP | 2.3.14 |
| Dagger Hilt | 2.61 (con KSP) |
| Firebase | BoM 35.2.0 (Authentication y Cloud Firestore), plugin Google Services 4.6.0 |
| JDK | 17 o superior (el JBR que trae Android Studio sirve) |
| compileSdk / targetSdk / minSdk | 36 / 36 / 24 |
| Interfaz | Vistas XML + DataBinding (sin Compose) |

Librerías: Navigation 2.10.2, Lifecycle (ViewModel y LiveData) 2.11.0,
corrutinas 1.11.0, RecyclerView 1.4.0, CardView 1.0.0, Retrofit 3.0.0 con convertidor Gson
(API https://dog.ceo/dog-api/), Glide 4.16.0 (imágenes desde una URL) y Lottie 6.7.1 (ícono animado del Splash).

## Arquitectura

MVVM + Repository con inyección de dependencias con Dagger Hilt. `DogApp` es la clase
`Application` con `@HiltAndroidApp`. Ni los fragments ni los ViewModels crean instancias de
Firebase: el recorrido siempre es vista → ViewModel → Repository → Firebase.
Paquete base `com.equipocuatro.dogapp`:

| Paquete | Contenido |
|---|---|
| `model` | `Cita` (el `id` es el turno y `firestoreId` la clave del documento en Firestore), `UserRequest` y `UserResponse` (login y registro) y las respuestas de la API (`RazasModelResponse`, `ImagenRazaModelResponse`) |
| `webservice` | `ApiService`: endpoints de la API dog.ceo con Retrofit |
| `di` | `Module`: módulo de Dagger Hilt (`@InstallIn(SingletonComponent::class)`) que provee con `@Provides` y `@Singleton` Retrofit, `ApiService`, `FirebaseAuth` y `FirebaseFirestore` |
| `repository` | `CitaRepository` (`@Inject constructor`): citas y turnos en Firestore y API en `Dispatchers.IO` con corrutinas; `LoginRepository`: registro e inicio de sesión con Firebase Authentication |
| `viewmodel` | `CitaViewModel` (`@HiltViewModel`): `LiveData` de las citas, de las razas y del estado de carga; `LoginViewModel` (`@HiltViewModel`): resultado del login y del registro; `SplashViewModel` (`@HiltViewModel`): espera de 5 s antes del login |
| `view` | `MainActivity` (`@AndroidEntryPoint`, contenedor de Navigation) y `fragment`, `adapter`, `viewholder` |
| `utils` | `Constants` (colecciones de Firestore, claves de los `Bundle` y URL de la API) |

Los datos viven solo en Firebase: la app no tiene base de datos local (Room se quitó al pasar
las citas a Firestore).

Navegación (`res/navigation/nav_graph.xml`), destino inicial **Splash**:

```
Splash ──> Login ──> Home ──> Nueva Cita ──> Home
                      └────> Detalle ──> Editar ──> Home
                                └──────> Home
```

Splash → Login y Login → Home sacan de la pila la ventana anterior (`popUpTo` inclusivo):
con el botón atrás del teléfono en el Login o en el Home se sale de la app.

La cita seleccionada viaja entre fragments en un `Bundle` con la clave
`Constants.CLAVE_CITA` (`Cita` es `Serializable`).

## Requisitos

- **Android Studio Otter 3 Feature Drop (2025.2.3) o más reciente**: es la versión mínima que
  soporta AGP 9.0. El proyecto se probó con Android Studio 2026.2.1.
- Android SDK Platform 36 instalado (SDK Manager).
- Un emulador o un teléfono con Android 7.0 (API 24) o superior.

## Cómo ejecutar

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/santi4914/equipoCuatro.git
   ```
2. Copiar el archivo `google-services.json` del proyecto de Firebase del equipo
   (`equipocuatro-dogapp`) en la carpeta `app/`. **No está en el repositorio**: se comparte
   por el grupo del equipo. Sin él, Gradle se detiene con «File google-services.json is
   missing».
3. Abrir la carpeta en Android Studio (**File › Open**) y esperar el *Gradle Sync*.
   Android Studio crea `local.properties` con la ruta del SDK (ese archivo no se sube).
4. Elegir el emulador y pulsar **Run ›** (`app`).

Desde la terminal (en la raíz del proyecto):

```bash
./gradlew assembleDebug      # Windows: gradlew.bat assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

### Ventana Splash

Cada vez que se abre la app aparece el Splash: fondo gris oscuro azulado (`#212930`, el del
pantallazo), un corgi animado con Lottie (`res/raw/corgi_corriendo.json`) y el título «DogApp».
Los 5 segundos se cuentan desde que el ícono ya se anima en pantalla, viven en `SplashViewModel`
(no vuelven a empezar al girar el teléfono) y luego se abre el Login. En Android 12 o superior,
el splash del sistema usa el mismo color y no muestra ícono (`res/values-v31/themes.xml`), así
no se ven dos splash seguidos.

### Probar el login y el registro

El login usa Firebase Authentication con correo y contraseña (contraseña de exactamente
6 números, el mínimo que acepta Firebase). Los botones «Login» y «Regístrate» se activan
cuando los dos campos tienen texto.

1. Escribir un correo que no esté registrado y una contraseña de 6 números y tocar
   **Regístrate**: crea el usuario en Firebase y abre el Home. Si el correo ya existe, muestra
   el Toast «Error en el registro».
2. Con un usuario ya registrado, tocar **Login**: abre el Home. Si el correo o la contraseña
   no coinciden, muestra el Toast «Login incorrecto».

Los usuarios creados se ven en la consola de Firebase, en **Authentication › Users**.

### Nueva cita y detalle (HU 3.0 y HU 4.0)

- Nueva Cita obtiene las razas con Retrofit y ofrece sugerencias desde dos letras.
  Los campos de mascota, propietario y teléfono admiten hasta 15, 30 y 10 caracteres;
  el teléfono solo admite números. El botón se habilita al completar los cuatro campos.
  Sin síntoma, muestra «Selecciona un síntoma».
- Al guardar, se pide una imagen de la raza elegida y se guardan todos los datos, incluida
  la URL, en la colección `citas` de Firestore con una clave de documento automática. El
  turno numérico sale del contador `contadores/citas` (campo `ultimoTurno`), que se
  incrementa en la misma transacción que crea la cita: no se repite aunque se guarden
  citas desde varios teléfonos. Si el contador aún no existe, sigue desde el turno más
  alto ya guardado. El Home carga las citas ordenadas por turno.
- El detalle usa los datos cargados de Firestore y conserva su clave en el `Bundle`.
  Eliminar borra ese documento y regresa al Home solo al terminar correctamente.
  Editar recibe la misma clave y actualiza ese documento.
- Durante el guardado o la eliminación se muestra un indicador de carga. Si falla la
  imagen, el guardado o la eliminación, aparece un mensaje y se permite reintentar.
  Los resultados de guardar y eliminar permanecen en el ViewModel al girar el teléfono.

Para comprobarlo manualmente, crear una cita, verificarla en Home y en Firestore,
abrir su detalle y eliminarla. Debe desaparecer de ambos. Repetir sin conexión:
la app no debe informar éxito antes de la confirmación de Firestore.
El proyecto Firebase debe permitir al usuario autenticado leer y escribir `citas` y
`contadores`.

Las pruebas de `CitaViewModelTest` cubren lista, razas, guardado con imagen y eliminación,
incluidos errores; `CitaRepositoryTest` comprueba el turno del contador y los campos enviados a
Firestore, la conservación de la clave y la propagación de errores. Ejecutar con:

```bash
./gradlew testDebugUnitTest assembleDebug
```

## Flujo de trabajo

- `main`: versión estable. Solo recibe PR desde `develop`.
- `develop`: integración del equipo.
- `feature/<tema>`: una rama por tarea de Jira, creada desde `develop`.

Recorrido: rama de trabajo → PR hacia `develop` (revisión de al menos un compañero) →
PR de `develop` hacia `main`. Cada integrante hace commits con **su propia cuenta de
GitHub**. No se hacen commits después de la entrega.

### Commits

[Conventional Commits](https://www.conventionalcommits.org/) en inglés, solo el asunto
(máximo 72 caracteres, sin cuerpo), un commit por cambio lógico. Ejemplos:

```
feat: add appointment list to home screen
fix: keep back button from returning to login
docs: describe how to run the app
```

### Secretos

La API de dog.ceo es pública y no necesita llaves. La configuración de Firebase
(`app/google-services.json`, con la llave de la API del proyecto) está en `.gitignore` y no se
sube. Si más adelante se necesita otra llave, va en un archivo `.env` (ignorado por git) y se
documenta en un `.env.example` sin valores reales.

## Créditos de recursos

| Recurso | Dónde se usa | Autor y licencia |
|---|---|---|
| Perro del enunciado (`res/drawable-*/img_perro.webp` y el ícono `res/mipmap-*`) | Login, Home e ícono de la app | «[View of adorable brown and white pet dog](https://www.freepik.com/free-psd/view-adorable-brown-white-pet-dog_38708533.htm)» (Freepik #38708533, la misma foto del pantallazo del enunciado), Designed by [Freepik](https://www.freepik.com). Recurso gratuito de Freepik, que exige esta atribución. Aquí se recortó con el encuadre del enunciado, se escaló por densidad y se puso sobre fondo gris para el ícono. |
| Animación «[Corgi running](https://lottiefiles.com/free-animation/corgi-running-r7PYocqCb6)» (`res/raw/corgi_corriendo.json`) | Ícono animado del Splash | Hùng Hoàng en LottieFiles, Lottie Simple License (`licencias/Lottie_Simple_License.txt`): uso libre, también comercial; la atribución no es obligatoria, pero se recomienda. |
| Fuente Lilita One (`res/font/lilita_one.ttf`) | Título «DogApp» | Juan Montoreano, SIL Open Font License 1.1 (`licencias/OFL_LilitaOne.txt`). |
