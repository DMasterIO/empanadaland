# 🥟 Empanadaland 1.1.0

Mod / add-on chileno para **Minecraft Java (Fabric)** y **Minecraft Bedrock**: cadena de crafteo, comidas típicas, tragos dieciocheros, equipamiento de huaso y bloques ornamentales.

> Catálogo visual autocontenido: [`CATALOGO.md`](CATALOGO.md)

## Versiones objetivo (verificadas en diciembre de 2026)

| Edición | Versión |
|---|---|
| Java | Minecraft **26.3**, Fabric Loader 0.20.1, Fabric API 0.169.0+26.3, Fabric Loom 1.19, Gradle 9.9, **Java 25** |
| Bedrock | Bedrock **26.x** (`min_engine_version` 1.21.100, `format_version` 1.21.100, `@minecraft/server` 2.0.0) |

> ⚠️ Minecraft 26.4 está en pre-lanzamiento; al salir como estable bastará con cambiar `minecraft_version` y `fabric_api_version` en `java/gradle.properties`.

## Estructura

```
java/                  Proyecto Fabric (Gradle): código, modelos, recetas, loot, lang es_cl/en_us, texturas
bedrock/Empanadaland_BP  Behavior pack (ítems, bloques, recetas, loot, script de efectos)
bedrock/Empanadaland_RP  Resource pack (texturas, geometrías, attachables, textos)
tools/                 Generador Python (texturas 16x16 por código + todos los JSON + catálogo)
.github/workflows/     CI: compila el .jar y empaqueta el .mcaddon
```

## Instalación

**Java (Fabric)**: instala Fabric Loader para 26.3, copia `empanadaland-1.1.0.jar` y *Fabric API* a la carpeta `mods/`. Requiere Java 25.

**Bedrock**: abre `Empanadaland-1.1.0.mcaddon` (doble clic) para importarlo. Al crear el mundo activa ambos packs (BP y RP) y habilita **Beta APIs** si tu versión aún lo pide para `@minecraft/server`.

## Contenido

### 1. Cadena de crafteo (11 ingredientes)
| Ítem | ID |
|---|---|
| Harina | `empanadaland:harina` |
| Masa de empanada | `empanadaland:masa_empanada` |
| Masa de sopaipilla | `empanadaland:masa_sopaipilla` |
| Pino de carne | `empanadaland:pino_carne` |
| Pebre | `empanadaland:pebre` |
| Pastelera de choclo | `empanadaland:pastelera_choclo` |
| Botella de pisco | `empanadaland:botella_pisco` |
| Botella de vino blanco | `empanadaland:botella_vino_blanco` |
| Botella de vino tinto | `empanadaland:botella_vino_tinto` |
| Mote cocido | `empanadaland:mote_cocido` |
| Huesillos hidratados | `empanadaland:huesillos_hidratados` |

Auxiliares para que la cadena sea coherente (se hornean): 
| Ítem | ID |
|---|---|
| Harina tostada | `empanadaland:harina_tostada` |
| Sopaipilla cocida | `empanadaland:sopaipilla_cocida` |

Cadena: trigo → **harina** → **masa de empanada** / **masa de sopaipilla** (+zapallo) · **pino** (carne+zanahoria+remolacha) · **pebre** · **pastelera de choclo** · botellas de **pisco/vino blanco/vino tinto** · **mote** · **huesillos**. Todas las recetas están en el catálogo.

### 2. Comidas típicas (nutrición / saturación)
| Comida | ID | Nutr./Sat. | Efectos |
|---|---|---|---|
| Empanada de pino | `empanadaland:empanada_pino` | 8 / 0.9 | Regeneración I (6s), Absorción I (45s) |
| Empanada de queso | `empanadaland:empanada_queso` | 6 / 0.8 | Saturación I (3s), Absorción I (30s) |
| Pastel de choclo | `empanadaland:pastel_choclo` | 12 / 1.0 | Regeneración II (10s), Absorción II (90s) |
| Anticucho | `empanadaland:anticucho` | 10 / 0.9 | Regeneración I (5s), Saturación I (4s) |
| Sopaipilla con pebre | `empanadaland:sopaipilla_pebre` | 7 / 0.8 | Saturación I (3s), Regeneración I (4s) |

### 3. Tragos dieciocheros (devuelven la botella de cristal)
| Trago | ID | Nutr./Sat. | Efectos |
|---|---|---|---|
| Piscola | `empanadaland:piscola` | 2 / 0.3 | Velocidad II (60s), Salto mejorado I (30s), Náusea I (5s) |
| Terremoto | `empanadaland:terremoto` | 3 / 0.3 | Fuerza I (45s), Resistencia I (45s), Náusea I (10s) |
| Mote con huesillo | `empanadaland:mote_con_huesillo` | 6 / 0.6 | Regeneración I (8s), Velocidad I (30s), Saturación I (3s) |
| Chupilca del diablo | `empanadaland:chupilca_del_diablo` | 3 / 0.4 | Fuerza II (30s), Resistencia II (45s), Náusea I (8s) |

### 4. Equipamiento de huaso
| Pieza | ID | Protección |
|---|---|---|
| Chupalla | `empanadaland:chupalla` | 2 |
| Manta de huaso | `empanadaland:manta_huaso` | 6 |
| Espuelas | `empanadaland:espuelas` | 2 |

**Bonos:** Conjunto completo: Resistencia I y Velocidad II mientras lo llevas puesto. Las Espuelas dan Velocidad I por sí solas.

### 5. Bloques ornamentales
| Bloque | ID |
|---|---|
| Bandera de Chile | `empanadaland:bandera_chile` |
| Guirnalda dieciochera | `empanadaland:guirnalda_dieciochera` |
| Parrilla | `empanadaland:parrilla` |

Aparecen en cofres de aldeas, puestos de saqueadores, minas abandonadas, mazmorras, mansiones, naufragios y tesoros enterrados (Java). La parrilla emite luz, humo y brasas.

## Zona de spawn segura (administración)

Define un área (tu spawn decorado) donde los jugadores pueden **usar** cofres, puertas, botones, mesas de crafteo, etc., pero no romper ni colocar bloques. Es lo mismo que hacías con bloques de comandos y modo aventura, pero integrado y persistente por mundo.

Dentro de la zona:
- **aventura**: quien está en supervivencia pasa a aventura al entrar y vuelve a supervivencia al salir (los operadores, creativo y espectador no se tocan).
- **hostiles**: los monstruos hostiles se eliminan sin botín; los pasivos no se tocan.
- **danio**: los jugadores no reciben daño (PvP, caídas, fuego, lava; el vacío y `/kill` siguen funcionando) y los jugadores no pueden golpear mobs pasivos.

### Cómo usarla (Java / Fabric)

Hay que ser operador (nivel 2 o más). Escribe en el chat del juego:

1. **Crear la zona**, de una de estas dos formas:
   - Rápida: párate en el centro de tu spawn y escribe `/zonaspawn aqui spawn 30`. Crea la zona `spawn` con 30 bloques hacia cada lado (también arriba y abajo). Cambia el 30 por el radio que necesites.
   - Con esquinas exactas: `/zonaspawn crear spawn 100 60 100 140 90 140`. Son las coordenadas X Y Z de dos esquinas opuestas; puedes usar `~ ~ ~` para tu posición.
2. Listo: la zona funciona sola desde ese momento.
3. **Ajustar opciones** (opcional): `/zonaspawn opcion spawn danio false` (opciones: `aventura`, `hostiles`, `danio`; valores `true` o `false`).
4. **Revisar o borrar**: `/zonaspawn lista` muestra las zonas; `/zonaspawn eliminar spawn` borra la zona.

Para probarla usa una cuenta que no sea operador, porque los operadores no cambian de modo. Las zonas se guardan en `<mundo>/empanadaland_zonas.json`.

### Bedrock

Mismo comportamiento con `/scriptevent` (solo operadores):

```
/scriptevent empanadaland:zona aqui spawn 30
/scriptevent empanadaland:zona crear spawn x1 y1 z1 x2 y2 z2
/scriptevent empanadaland:zona lista
/scriptevent empanadaland:zona opcion spawn danio false
/scriptevent empanadaland:zona eliminar spawn
```

En Bedrock las coordenadas deben ser números (no se acepta `~`).

### Limitaciones

No se evitan explosiones ni propagación de fuego provocadas por fuentes externas (los creepers hostiles sí se eliminan y en aventura nadie puede colocar TNT, lava ni fuego). En Bedrock la protección de daño usa Resistencia máxima en lugar de cancelar el evento.

## Comandos `/give`
```
/give @s empanadaland:harina
/give @s empanadaland:masa_empanada
/give @s empanadaland:masa_sopaipilla
/give @s empanadaland:pino_carne
/give @s empanadaland:pebre
/give @s empanadaland:pastelera_choclo
/give @s empanadaland:botella_pisco
/give @s empanadaland:botella_vino_blanco
/give @s empanadaland:botella_vino_tinto
/give @s empanadaland:mote_cocido
/give @s empanadaland:huesillos_hidratados
/give @s empanadaland:harina_tostada
/give @s empanadaland:sopaipilla_cocida
/give @s empanadaland:empanada_pino
/give @s empanadaland:empanada_queso
/give @s empanadaland:pastel_choclo
/give @s empanadaland:anticucho
/give @s empanadaland:sopaipilla_pebre
/give @s empanadaland:piscola
/give @s empanadaland:terremoto
/give @s empanadaland:mote_con_huesillo
/give @s empanadaland:chupilca_del_diablo
/give @s empanadaland:chupalla
/give @s empanadaland:manta_huaso
/give @s empanadaland:espuelas
/give @s empanadaland:bandera_chile
/give @s empanadaland:guirnalda_dieciochera
/give @s empanadaland:parrilla
```

## Compilación

### Java
```bash
cd java
./gradlew build          # requiere JDK 25
# resultado: java/build/libs/empanadaland-1.1.0.jar
./gradlew runClient      # probar en el juego
```

### Bedrock
```bash
cd bedrock && zip -r ../Empanadaland-1.1.0.mcaddon Empanadaland_BP Empanadaland_RP
```

### Regenerar texturas y recursos
```bash
pip install pillow
python3 tools/generate.py   # reescribe texturas, JSON de Java y Bedrock y CATALOGO.md
```

### CI
`.github/workflows/build.yml` compila el `.jar` y el `.mcaddon` en cada push/PR y los sube como *Artifacts*; en un *Release* publicado los adjunta al release.

## Notas y limitaciones honestas
- **Java:** el código usa la API de 26.3 (nombres Mojang, `Identifier`, `Item.Properties.food(...)`). El entorno donde se generó el proyecto no tenía acceso a los repositorios de Fabric/Mojang, así que **la compilación debe verificarse en el CI o localmente**; si una firma cambió en 26.x, el error será puntual (ver `java/src/main/java`).
- **Bedrock:** los efectos de comidas/tragos y el bono del conjunto se aplican con el script (`scripts/main.js`); Bedrock no permite agregar entradas a las tablas de loot de vanilla desde un add-on, por lo que se incluye una tabla propia `loot_tables/chests/empanadaland_despensa.json` (úsala con `/loot insert`, tablas de intercambio o estructuras propias). En Java sí se inyecta en cofres vanilla.
- Bedrock no tiene idioma *es_CL*: se incluyen `es_MX`/`es_ES`/`en_US`/`en_GB`. Java incluye `es_cl` y `en_us`.
- En Bedrock el peso de vainilla (maíz, durazno, cebolla, tomate) se sustituye por ingredientes existentes (trigo, manzana, remolacha, hongo rojo).

Licencia MIT.
