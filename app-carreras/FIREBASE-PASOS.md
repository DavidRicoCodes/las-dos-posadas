# Firebase: lo que tienes que hacer tú en la consola

Proyecto `rm2027-a0108`, en https://console.firebase.google.com. Son 4 pasos, unos 10 minutos.

## 1. Inicio de sesión con Google
**Authentication → Método de inicio de sesión → Google → Habilitar.** Es probable que ya lo esté, porque tu `google-services.json` trae el cliente web que se crea al activarlo.

## 2. Crear Firestore
**Firestore Database → Crear base de datos.**
- Ubicación: `europe-southwest1` (Madrid) o `europe-west1`. No se puede cambiar después.
- Modo: el de producción. Las reglas del paso 3 la abren solo para vosotras.

## 3. Pegar las reglas
**Firestore → Reglas.** Borra lo que haya, pega el contenido de [`firestore.rules`](firestore.rules) y **Publicar**.

## 4. Quién puede entrar
**Firestore → Datos → Iniciar colección:**
- ID de la colección: `config`
- ID del documento: `acceso`
- Campo: `correos`, de tipo **array**, con un elemento de tipo string por cada correo de Google que podrá entrar: el de Mei, el de Cristina y, para probar, el tuyo.

Esto lo escribes tú: yo no veo ni guardo los correos. Para quitarle la entrada a alguien, borra su correo de la lista.

## Para probar antes de Reyes
1. En el emulador: **Ajustes → Google → añadir una cuenta** (la tuya de pruebas). O instala el APK de depuración en tu móvil.
2. En la app: **Carreras → Entrar con Google**.
3. La primera cuenta que entra crea la pareja (`pairs/main`) y la segunda se apunta. **No cabe una tercera.** Antes de regalarla, borra en la consola `pairs/main`, `posadas`, `users`, `runs` y `buzon` para que la pareja la formen Mei y Cristina.
4. En los móviles de ellas, la app también necesita la huella SHA-1 del certificado con el que se firme el APK final. La de depuración de este ordenador ya está en el proyecto. Si se firma con otra clave (fase D), hay que añadir su SHA-1 en **Configuración del proyecto → Tus apps → Android**.
