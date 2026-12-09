# Satchel Adventures

Mod para Minecraft 1.21.1 con NeoForge.

## Contenido

- **Mochila (Satchel)** con 27 espacios (3×9), en 16 colores. Se craftea con cuero + tinte del color.

## Pendiente

- **Textura de la mochila marrón:** reparar la textura con RPG Backpacks como referencia.
- **Variantes de color:** seguir el patrón de diseño de RPG Backpacks en los 16 colores.

## Compilar

1. Instala **JDK 21**.
2. En esta carpeta ejecuta `.\gradlew build`.
3. Para probar: `.\gradlew runClient`.

Revisa en `gradle.properties` la versión de NeoForge y en `build.gradle` la del plugin `net.neoforged.moddev`, y actualízalas a las más recientes.

## Regenerar texturas

`scripts/gen_resources.py` genera texturas, modelos, recetas e idiomas. La textura marrón sale de `scripts/textures/brown_satchel_16.png`. Requiere Python 3 con Pillow.
