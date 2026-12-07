# 🥟 Empanadaland 1.2.0

Mod / add-on chileno para **Minecraft Java (Fabric)** y **Minecraft Bedrock**: cadena de crafteo, comidas típicas, tragos dieciocheros, equipamiento de huaso, bloques ornamentales y **temporadas chilenas** (Navidad, verano, invierno y vendimia) que se activan por fechas.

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

**Java (Fabric)**: instala Fabric Loader para 26.3, copia `empanadaland-1.2.0.jar` y *Fabric API* a la carpeta `mods/`. Requiere Java 25.

**Bedrock**: abre `Empanadaland-1.2.0.mcaddon` (doble clic) para importarlo. Al crear el mundo activa ambos packs (BP y RP) y habilita **Beta APIs** si tu versión aún lo pide para `@minecraft/server`.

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

### 6. Temporadas chilenas (nuevo en 1.2.0)
Cada temporada trae su idiosincrasia chilena y se activa por rango de fechas (hemisferio sur). Las fechas por defecto se pueden cambiar (ver «Configurar las temporadas»).

| Temporada | ID | Fechas por defecto | Contenido |
|---|---|---|---|
| Fiestas Patrias | `dieciocho` | 10/09 → 25/09 | El contenido base de 1.1.0 (nunca se restringe) y el **volantín** (en la mano con cielo despejado: Caída lenta) |
| Vendimia (otoño) | `vendimia` | 15/03 → 31/05 | Calzones rotos, mosto de uva |
| Invierno | `invierno` | 01/06 → 31/08 | Sopaipilla pasada, cazuela, pan amasado, chocolate caliente, **estufa a parafina** (bloque, da luz) |
| Navidad | `navidad` | 01/12 → 06/01 | Pan de pascua, cola de mono, papas duquesas, pavo navideño, ornamento navideño, **árbol de Navidad** y **regalo** (bloques; el regalo se abre al romperlo y suelta comida u ornamentos) |
| Año Nuevo | `anonuevo` | 28/12 → 05/01 | Cotillón, lentejas, doce uvas, champaña |
| Verano | `verano` | 15/12 → 14/03 | Melvin (melón con vino), humitas, ensalada chilena, pastel de choclo (ya existente: aparece en el botín de verano), **traje de baño**, **tabla de surf**, **quitasol de playa** (bloque) |

Las temporadas pueden solaparse (en Chile la Navidad cae en pleno verano). Cuando una temporada está activa:
- Sus recetas están disponibles (Java) y su botín aparece en cofres de aldeas, mazmorras, etc. (Java) o en la tabla `loot_tables/chests/empanadaland_<temporada>.json` (Bedrock).
- Quien entra al mundo recibe el saludo de la temporada.
- Verano: el **traje de baño** puesto da Gracia del delfín I en el agua y la **tabla de surf** en la mano da Gracia del delfín II (no es montable; es un bono de nado).

Fuera de temporada: en **Java** las recetas, el botín y las cajas de las temporadas «restringidas» no existen (los ítems ya fabricados siguen funcionando); en **Bedrock** el crafteo no se puede condicionar por fecha, así que se bloquea el **uso** (comer, beber, colocar) de los ítems de temporada con un aviso.

#### Cultivos: tomate y cebolla (nuevo en 1.2.0)
Cultivos de todo el año (no dependen de temporada). `semillas_tomate` y `semillas_cebolla` se plantan en tierra de cultivo y crecen en 8 etapas; al madurar sueltan 1-3 tomates o cebollas y las semillas. Las semillas se consiguen en los mismos cofres del botín base (o crafteando 1 tomate/cebolla en 2 semillas). Ahora llevan tomate y/o cebolla el **pebre**, el **pino de carne** y la **ensalada chilena** (recetas cambiadas respecto de 1.1.0: en mundos antiguos hay que conseguir semillas en cofres). En Java los cultivos heredan el comportamiento del trigo; la harina de hueso funciona en ambas ediciones.

#### Configurar las temporadas
**Java:** el primer arranque crea `config/empanadaland-temporadas.json`:
```json
{
  "zonaHoraria": "America/Santiago",
  "recargarAutomaticamente": true,
  "temporadas": {
    "navidad": { "inicio": "12-01", "fin": "01-06", "modo": "auto", "restringir": true }
  }
}
```
- `inicio`/`fin`: `MM-DD`; si el inicio es posterior al fin el rango cruza el fin de año.
- `modo`: `auto` (por fecha), `on` (siempre activa) u `off` (nunca). Útil para fijar una temporada en un servidor o probarla.
- `restringir`: `false` deja el contenido de esa temporada disponible todo el año (solo el botín y el saludo siguen la fecha).
- El archivo se relee solo al cambiar y, con `recargarAutomaticamente`, el mod ejecuta un `/reload` cuando una temporada empieza o termina (se revisa cada minuto) para actualizar recetas y botín.

**Bedrock:** las fechas están al inicio del bloque «TEMPORADAS CHILENAS» de `scripts/main.js`. En el juego, un operador puede forzarlas:
```
/scriptevent empanadaland:temporadas
/scriptevent empanadaland:temporada navidad on      (on | off | auto)
```

## Eventos (solo Java, nuevo)
Sistema de eventos de temporada con estructuras prearmadas. Primer evento: **carrera de caballos de Fiestas Patrias**.

![Hipódromo (render isométrico del plano; no es una captura del juego)](docs/hipodromo.png)

*Render del plano del hipódromo, generado con `tools/render_hipodromo.py`; en el juego los bloques usan texturas vanilla.*

| Comando | Quién | Qué hace |
|---|---|---|
| `/evento construir hipodromo` | operadores | Construye el hipódromo donde estás parado y hacia donde miras: aplana el terreno, pista de 64 bloques, partida y meta con arco, baranda, tribuna techada, banderas de Chile y guirnaldas |
| `/evento carrera abrir` | operadores | Abre inscripciones (aviso a todo el servidor) |
| `/evento carrera inscribirse` / `salir` | todos | Se inscribe o sale de la carrera |
| `/evento carrera iniciar` | operadores | Cuenta regresiva de 5 s y largada |
| `/evento carrera cancelar` | operadores | Cancela la carrera |
| `/evento carrera estado` | todos | Estado de la carrera |

Reglas: hay que cruzar la meta **montado** (caballo, burro, mula o camello), por la pista y habiendo pasado la mitad. Se anuncian posiciones y tiempos. Premios: 1º, 2º y 3º reciben pasteles de choclo, empanadas de pino y esmeraldas; todos los que llegan reciben empanadas de queso. La carrera termina cuando llegan todos o a los 4 minutos. La ubicación del hipódromo se guarda en `empanadaland_eventos.json` (en la carpeta del servidor).

Limitaciones: la construcción reemplaza todo en su área (≈ 80×26×10 bloques), no se puede deshacer (haz copia del mundo); la largada no impide la salida falsa; solo hay un hipódromo activo (construir otro reemplaza al anterior); no existe en Bedrock.

### Eventos de Navidad
| Comando | Quién | Qué hace |
|---|---|---|
| `/evento construir plaza_navidena` | operadores | Construye una plaza de radio 12 centrada en ti: piso de piedra, gran árbol de abeto con luces y adornos, 8 regalos, 8 arbolitos, 4 estufas a parafina y guirnaldas (aplana el terreno) |
| `/evento navidad regalos <cantidad> [radio]` | operadores | **Búsqueda de regalos**: esconde regalos alrededor tuyo (radio por defecto 40) durante 10 minutos |
| `/evento navidad pista` | todos | Distancia aproximada al regalo más cercano |
| `/evento navidad estado` / `cancelar` | todos / operadores | Estado / cancelar |

Cada regalo, al romperlo, suelta su botín normal (pan de pascua, cola de mono, papas duquesas, pavo, ornamentos, esmeraldas...). Quien abre más regalos gana pavo navideño, champaña y esmeraldas. Limitaciones: se esconden a la vista sobre la superficie (no hay cuartos secretos todavía), el conteo solo cubre regalos rotos por jugadores, y la plaza reemplaza lo que haya en su área.

### Eventos de verano
![Playa (render isométrico del plano; no es una captura del juego)](docs/playa.png)

*Render del plano de la playa (`tools/render_playa.py`); en el juego los bloques usan texturas vanilla y los quitasoles son los bloques del mod.*

Se construye con el mar **a tu derecha**: párate en la arena mirando a lo largo de la costa.

| Comando | Quién | Qué hace |
|---|---|---|
| `/evento construir playa` | operadores | Construye una playa: franja de arena con 10 quitasoles y toallas de colores, torre de salvavidas con bandera de Chile y una bahía cerrada de 61×23 bloques (5 de profundidad) con boyas de partida, mitad y meta (aplana el terreno) |
| `/evento surf abrir` / `iniciar` / `cancelar` | operadores | Abre inscripciones, cuenta regresiva de 5 s y largada, cancela |
| `/evento surf inscribirse` / `salir` / `estado` | todos | Inscripción y estado |

**Carrera de surf (natación con tabla):** hay que cruzar la meta nadando y con la **tabla de surf en la mano** (da Gracia del delfín II durante la carrera, aunque la temporada de verano no esté activa). Se anuncian posiciones y tiempos; termina cuando llegan todos o a los 4 minutos. Premios: 1º, 2º y 3º reciben melvin, humitas y esmeraldas; todos los que llegan, ensalada chilena. La ubicación de la playa se guarda en `empanadaland_eventos.json`.

Limitaciones: solo Java; la playa reemplaza lo que haya en su área (≈ 69×40×16 bloques) y no se puede deshacer; la partida no impide la salida falsa; solo hay una playa activa; no se probó dentro del juego.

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
/give @s empanadaland:ornamento_navidad
/give @s empanadaland:tabla_surf
/give @s empanadaland:pan_pascua
/give @s empanadaland:papas_duquesas
/give @s empanadaland:pavo_navideno
/give @s empanadaland:humitas
/give @s empanadaland:ensalada_chilena
/give @s empanadaland:sopaipilla_pasada
/give @s empanadaland:cazuela
/give @s empanadaland:pan_amasado
/give @s empanadaland:calzones_rotos
/give @s empanadaland:cola_mono
/give @s empanadaland:melvin
/give @s empanadaland:chocolate_caliente
/give @s empanadaland:mosto_uva
/give @s empanadaland:traje_bano
/give @s empanadaland:arbol_navidad
/give @s empanadaland:regalo_navidad
/give @s empanadaland:quitasol
/give @s empanadaland:estufa_parafina
/give @s empanadaland:volantin
/give @s empanadaland:cotillon
/give @s empanadaland:lentejas
/give @s empanadaland:doce_uvas
/give @s empanadaland:champana
/give @s empanadaland:tomate
/give @s empanadaland:cebolla
/give @s empanadaland:semillas_tomate
/give @s empanadaland:semillas_cebolla
```

## Compilación

### Java
```bash
cd java
./gradlew build          # requiere JDK 25
# resultado: java/build/libs/empanadaland-1.2.0.jar
./gradlew runClient      # probar en el juego
```

### Bedrock
```bash
cd bedrock && zip -r ../Empanadaland-1.2.0.mcaddon Empanadaland_BP Empanadaland_RP
```

### Regenerar texturas y recursos
```bash
pip install pillow
python3 tools/generate.py   # reescribe texturas, JSON de Java y Bedrock y CATALOGO.md
```

### CI
`.github/workflows/build.yml` compila el `.jar` y el `.mcaddon` en cada push/PR y los sube como *Artifacts*; en un *Release* publicado los adjunta al release.

## Notas y limitaciones honestas
- **Temporadas (1.2.0):** la tabla de surf no es montable (es un ítem con bono de nado) y el traje de baño solo tiene capa de «pantalón». En Java las recetas/botín se evalúan al cargar los datos: el mod ejecuta `/reload` solo cuando cambia el estado de una temporada (puede notarse un instante en servidores grandes; se desactiva con `recargarAutomaticamente: false`). En Bedrock las recetas no se pueden condicionar por fecha y el bloqueo fuera de temporada actúa sobre el uso; el script de temporadas **no se pudo probar dentro del juego** en este entorno (solo se validó el JSON y la sintaxis). La API `Date` usa la hora del servidor/anfitrión.
- El melvin usa vino blanco del mod y rodajas de melón. En Bedrock un add-on no puede heredar de un cultivo vanilla: los cultivos se emulan con un estado de crecimiento (0-7), un script de crecimiento y soporte de harina de hueso (equivalente al trigo/zanahoria, pero **sin probar en el juego**). Usan la geometría `minecraft:geometry.cross`.
- **Java:** el código usa la API de 26.3 (nombres Mojang, `Identifier`, `Item.Properties.food(...)`). El entorno donde se generó el proyecto no tenía acceso a los repositorios de Fabric/Mojang, así que **la compilación debe verificarse en el CI o localmente**; si una firma cambió en 26.x, el error será puntual (ver `java/src/main/java`).
- **Bedrock:** los efectos de comidas/tragos y el bono del conjunto se aplican con el script (`scripts/main.js`); Bedrock no permite agregar entradas a las tablas de loot de vanilla desde un add-on, por lo que se incluye una tabla propia `loot_tables/chests/empanadaland_despensa.json` (úsala con `/loot insert`, tablas de intercambio o estructuras propias). En Java sí se inyecta en cofres vanilla.
- Bedrock no tiene idioma *es_CL*: se incluyen `es_MX`/`es_ES`/`en_US`/`en_GB`. Java incluye `es_cl` y `en_us`.
- En Bedrock el peso de vainilla (maíz, durazno, cebolla, tomate) se sustituye por ingredientes existentes (trigo, manzana, remolacha, hongo rojo).

Licencia MIT.
