# Diaria — Diario Journal Pro

Diario personal privado para Android (y más adelante iOS). Un único `www/index.html` empaquetado con Capacitor 8. Todo se guarda en el móvil: sin servidor ni cuentas.

- **Paquete:** `com.fibla.diaria`
- **Compilación:** cada push a `main` genera `Diaria.apk` (para probar) y `Diaria-GooglePlay.aab` (firmado) en *Releases*.
- **Clave de firma:** `android/app/diaria.keystore` (alias `diaria`, contraseña `diaria2026`). Haz copia: sin ella no podrás actualizar la app.
- **Productos de Google Play:** `pro_mensual` (suscripción), `pro_anual` (suscripción, 7 días gratis), `pro_vida` (compra única). En la app se muestran como «Diaria Premium».
- **Política de privacidad:** `PRIVACY.md`

Para actualizar: cambia `www/index.html`, sube `versionCode` y `versionName` en `android/app/build.gradle` y haz push.
