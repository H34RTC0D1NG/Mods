# Mods
 
Todos estos mods son independientes y creados para la version de Minecraft 1.21.1 - Neoforge
 
## Lista de mods

| Mod | ID | Descripción | Lado | Estado |
|---|---|---|---|---|
| **Artefactos** (`Artefactos/`) | `artefactos` | Objetos que se equipan como amuletos (Curios) y dan fuerza, defensa, vitalidad y más. Hay 12 artefactos en 7 rarezas: Normal, Raro, Especial, Épico, Legendario, Divino e Inmortal. | Cliente y servidor | Por confirmar |
| **Chest Preview** (`Chest_Preview/`) | `chestpreview` | Muestra el contenido de los cofres y otros contenedores al pasar el mouse sobre ellos en el inventario. | Cliente y servidor | Por confirmar |
| **Custom Music** (`Custom_Music/`) | `custommusic` | Reemplaza la música de Minecraft por canciones de tu carpeta `.minecraft/Music/`, según la zona en la que estés: Warden, Boss, Dungeon, Pillager, Village, End_City, Air, Island, Cave, Sea, Day, Night o Explore. Los formatos que Java no lee se decodifican con FFmpeg. | Solo cliente | Por confirmar |
| **Espadas RPG** (`Espadas_RPG/`) | `espadas_rpg` | Armas con habilidades activas y pasivas, que se desbloquean con líneas de misiones. | Cliente y servidor | Por confirmar |
| **Enhanced Mob Spawners** (`Spawner/`) | `spawnermod` | Mejora los generadores de mobs: cambia el rango de activación (16, 32, 64 o 128 bloques) y la velocidad de aparición con la Llave de Spawner. Al romper un generador con un pico, obtienes el generador con su configuración. | Cliente y servidor | Por confirmar |
| **Main Theme** (`Main_Theme/`) | `main_theme` | Fondo del menú (imagen, GIF o video), música y sonidos personalizados. Se cargan desde la carpeta `Main_Theme/` de tu Minecraft: al crear un mundo, al entrar a un mundo o servidor, y al eliminar un mundo. | Solo cliente | Bugeado |
| **Satchel Adventures** (`Satchel_Adventures/`) | `satchel_adventures` | Una sola mochila (Satchel) con 27 espacios, disponible en 16 colores. En desarrollo. | Cliente y servidor | Bugeado |
| **XP Enchanted** (`XP_Enchanted/`) | `xp_enchanted` | Añade el encantamiento Educación, que aumenta la XP que sueltan las criaturas. Niveles I a V: de +10 % a +50 %. Los niveles 6 a 10 solo se consiguen con Tool Leveling+. | Cliente y servidor | Por confirmar |
 
## Requisitos
 
- Minecraft 1.21.1
- NeoForge 21.1 o superior
- Java 21 para compilar
 
## Compilar
 
Dentro de la carpeta del mod:
 
```
./gradlew build

```
 
El jar queda en `build/libs/`. Para probarlo dentro del juego: `./gradlew runClient`.
