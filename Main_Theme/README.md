# Main_Theme (NeoForge 1.21.1)

Mod 100% cliente. Lee todo de la carpeta `Main_Theme/` dentro de tu carpeta de Minecraft
(se crea sola al abrir el juego y al entrar a un mundo):

    Main_Theme/Imagen/            png, jpg, jpeg, gif (animado), mp4 (webm, mkv, mov)  -> fondo del menu
    Main_Theme/Music/             mp3, mp4, ogg, wav (m4a, flac, aac, opus)            -> musica del menu
    Main_Theme/Sounds/Crear/      cualquier formato -> al pulsar "Crear nuevo mundo"
    Main_Theme/Sounds/Entrar/     cualquier formato -> al entrar a un mundo / servidor
    Main_Theme/Sounds/Eliminar/   cualquier formato -> al confirmar "Eliminar" un mundo

Varios archivos en una carpeta = se elige uno al azar.

## ffmpeg
- png/jpg/gif y audio mp3/ogg/wav funcionan SIN nada extra.
- mp4 (video de fondo), mp4 (musica) y formatos raros (m4a, flac, aac...) necesitan ffmpeg:
  pon `ffmpeg.exe` dentro de `Main_Theme/` o instalalo en el PATH.

## Compilar
1. Copia `gradle/`, `gradlew` y `gradlew.bat` del MDK oficial de NeoForge 1.21.1 (o `gradle wrapper`).
2. Java 21 -> `./gradlew build` -> jar en `build/libs/`.
3. Probar: `./gradlew runClient`
