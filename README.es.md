<p align="center"><img src="docs/marca.png" height="90" alt="QuarentenApp"></p>

# QarentenApp (Q'App)

[English](README.md) · **Español**

**Congela las apps que no usas y actívalas cuando las necesites: por grupos, con widgets, accesos directos, notificación y protección con huella.**

Inspirada en la antigua y descontinuada aplicación llamada App Quarantine Pro. Funciona con **root** o con **[Shizuku](https://shizuku.rikka.app/)** (sin root).

> Creado por **@Sr.BernS - Bernardo Soage - Corrientes Argentina**

## ⬇️ Descargar

Último APK, siempre actualizado:

**[QarentenApp.apk](https://github.com/bersoage/QarentenApp/releases/latest/download/QarentenApp.apk)**

Cada versión también queda con su número en [Releases](https://github.com/bersoage/QarentenApp/releases) (`QarentenApp-beta-N.apk`).

## 🌍 En 13 idiomas
English, Español, Português (Brasil), 简体中文, 日本語, 한국어, Deutsch, Français, Italiano, Русский, Türkçe, Bahasa Indonesia e हिन्दी. Sigue el idioma del teléfono, o elige uno en **Ajustes › Idioma**: busca el ícono de traducción (dos globos, 文 y A), así lo encuentras aunque los menús estén en un idioma que no entiendes. ¿Encontraste una traducción mala? Toca **¿Error de traducción?** en Ajustes, o [abre un issue](https://github.com/bersoage/QarentenApp/issues).

## 🆕 Novedades

### 🧊 Grupos pastel, con copito
Todo en un vistazo: **Grupos**, **Todas las apps** y **Auto agrupar** en fila arriba, y el estado del motor (root o Shizuku) al lado del nombre. Tema pastel lavanda, **claro u oscuro**. Cada grupo tiene nombre, ícono (más de 100 para elegir) y color, con relieve; cuando está congelado lleva un **copito** ❄️. Muestra y oculta un grupo entero con un solo interruptor, o app por app. También puedes **auto-agrupar** tus apps, sin internet, con confirmación.

![Grupos, tema claro y oscuro](docs/grupos.png)

![Íconos de grupo: libres y congelados, con copito](docs/iconos.png)

### 🪟 Ventana flotante del grupo
Toca el acceso directo o el widget de un grupo y se abre una ventana con **❄️ Congelar todas** y **🔥 Descongelar todas**, y cada app con su estado. Sin entrar a la app.

![Ventana flotante del grupo](docs/ventana-grupo.png)

### 🧩 Tres widgets, y se distinguen
Se adaptan a cualquier launcher, también a los de 6 columnas.
- **Q'App · App:** congela o descongela una app. Activa se ve con el **candado abierto**; congelada, en gris con **escarcha** y un copo ❄️. Así no se confunde con el lanzador de la app.
- **Q'App · Grupo:** congela o descongela el grupo entero de un toque.
- **Q'App · Ventana de grupo:** abre la ventana flotante.

### 🔒 Protección por grupo, con huella o el bloqueo del teléfono
Eliges qué grupos quedan protegidos y cómo se desbloquean:
- **Todo el grupo:** huella o bloqueo del teléfono (patrón, PIN) **una sola vez al entrar**. Adentro no vuelve a pedirse.
- **Solo «todas»:** entras libre y se pide autenticación en Congelar/Descongelar todas y en los toques de un paso.
- Métodos: huella o bloqueo del teléfono, solo huella, o contraseña propia de Q'App. Cada grupo puede usar el suyo.
- Rige también en widgets, accesos directos, ventana flotante y notificación. Los grupos libres quedan libres.
- Opcional: bloquear la entrada a Q'App.

![Protección por grupo](docs/proteccion.png)

### 🔎 Filtros que se combinan y búsqueda por grupo
Usuario, Desagrupadas, Congeladas, Activas y Sistema (en rojo, con advertencia). Se activan y desactivan solos y se combinan. Cada app muestra sus grupos (`Congelada · Grupos: Shopping, Redes`) y el buscador encuentra por nombre de app **y por nombre de grupo**.

![Filtros y búsqueda](docs/filtros-busqueda.png)

### 🎨 Y también
- Tema pastel claro u oscuro, o según el sistema.
- **Se actualiza desde la app:** avisa cuando hay una beta nueva, la descarga y la instala sin pasar por el navegador.
- Notificación de apps activas con **❄️ Congelar** y **🔥 Descongelar**, en cuadrícula o lista.
- Volver a congelar al reiniciar las apps que descongelaste en la sesión.
- Backup y restauración de tu configuración, para después de un formateo.

## 🖐️ Mejor con GestuBernS

**Q'App congela** las apps que casi no usas: no gastan batería ni memoria, no escuchan el micrófono, no leen la pantalla. Nada de publicidad, ofertas ni mensajes molestos.
**[GestuBernS](https://github.com/bersoage/GestuBernS) te las abre** en el momento justo: con un gesto, o desde su launchpad flotante, que funciona como un launcher a mano en cualquier pantalla.

- 3 dedos ↑ → grupo **Bancos**
- 3 dedos ← → grupo **Sociales**
- 2 dedos ↘ → launchpad con todo, incluidos tus grupos de Q'App

**Ten 100 apps instaladas, pero ninguna molestando de fondo.** Todo limpio, fluido y ágil hasta que lo necesitas.

⬇️ **[Descargar GestuBernS](https://github.com/bersoage/GestuBernS/releases/latest)**

## Lo que conserva de App Quarantine Pro

**Congelar**
- Con root o Shizuku (detección automática, o elegido a mano).
- Apps de usuario, del sistema y servicios del sistema (con advertencias). Las esenciales están protegidas.
- Reiniciar el launcher después de congelar (opcional).

**Apps**
- Lista con búsqueda y filtros por estado.
- Filtro por permisos: internet, ubicación, mensajes, llamadas, servicios pagos, cuentas, etc.
- Ficha de cada app: versión, instalación, última actualización, partición, grupos y permisos.
- Favoritas.

**Accesos rápidos**
- Widgets de grupo o de app, con lanzamiento directo, fondo negro, ocultar nombre y ocultar estado.
- Accesos directos para abrir una app congelada (se descongela sola).
- Cajón de cuarentena (ventana o pantalla completa) y menú rápido.
- Mosaicos del panel rápido y accesos al mantener presionado el ícono.

**Notificación y mantenimiento**
- Notificación de apps activas: estilo automático, cuadrícula (12) o lista (3). Permanente, un toque, solo activas.
- Vigilar actualizaciones: avisa (o vuelve a congelar sola) si una app en cuarentena se activó.
- Restaurar la cuarentena después de un reinicio de fábrica.
- Backup: exportar / importar, carpeta automática y backup de Android. Apps pendientes con opción de quitarlas.
- Temas de íconos y reporte de error.

*Las imágenes son ilustraciones del diseño.*

## Instalación

1. Descarga el APK con el link de arriba, **desde Chrome** (el navegador integrado de algunas apps no instala APK).
2. Instálalo y ábrelo. Elige **root** o **Shizuku**; con Shizuku, activa primero las Opciones de desarrollador y el servicio.
3. Al abrir por primera vez, Q'App te ofrece armar los grupos automáticamente (opcional).

> Aviso: en modo Shizuku hay que tener activadas las Opciones de desarrollador. Algunas apps bancarias se niegan a abrir con eso activado.

## Estado

Versión beta, en desarrollo. Si algo no funciona, abre un *issue* contando el modelo del dispositivo y la versión de Android.

## 💜 Ayuda a que Q'app siga creciendo

Q'app es gratuito y libre de publicidad. Tu apoyo nos ayuda a mantener el proyecto, incorporar mejoras y desarrollar nuevas funcionalidades.

<p>
  <a href="https://paypal.me/bersoage"><img src="docs/apoyo/paypal.svg" height="44" alt="PayPal"></a>&nbsp;
  <a href="https://cafecito.app/bersoage"><img src="docs/apoyo/cafecito.svg" height="44" alt="Cafecito"></a>
</p>

**PayPal:** desde cualquier país, con tarjeta o cuenta PayPal · **Cafecito:** desde Argentina, con Mercado Pago

## Créditos

- Desarrollo y diseño: **@Sr.BernS - Bernardo Soage - Corrientes Argentina**
- Inspirada en la antigua y descontinuada aplicación llamada App Quarantine Pro.
- [Shizuku](https://shizuku.rikka.app/) para el modo sin root.
