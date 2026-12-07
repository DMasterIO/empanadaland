"""Definiciones neutrales de Empanadaland 1.2.0 (fuente única para Java, Bedrock y catálogo)."""
MOD_ID = "empanadaland"
VERSION = "1.2.0"

# (id, es_CL, en_US, descripción corta ES)
INTERMEDIATES = [
    ("harina", "Harina", "Flour"),
    ("masa_empanada", "Masa de empanada", "Empanada Dough"),
    ("masa_sopaipilla", "Masa de sopaipilla", "Sopaipilla Dough"),
    ("pino_carne", "Pino de carne", "Beef Pino Filling"),
    ("pebre", "Pebre", "Pebre"),
    ("pastelera_choclo", "Pastelera de choclo", "Corn Pastelera"),
    ("botella_pisco", "Botella de pisco", "Bottle of Pisco"),
    ("botella_vino_blanco", "Botella de vino blanco", "Bottle of White Wine"),
    ("botella_vino_tinto", "Botella de vino tinto", "Bottle of Red Wine"),
    ("mote_cocido", "Mote cocido", "Cooked Mote"),
    ("huesillos_hidratados", "Huesillos hidratados", "Hydrated Huesillos"),
]
# Ingredientes auxiliares (necesarios para que las recetas sean coherentes)
EXTRAS = [
    ("harina_tostada", "Harina tostada", "Toasted Flour"),
    ("sopaipilla_cocida", "Sopaipilla cocida", "Cooked Sopaipilla"),
]

# id, es, en, nutrición, saturación, efectos [(efecto, segundos, amplificador)], bebida?
FOODS = [
    ("empanada_pino", "Empanada de pino", "Pino Empanada", 8, 0.9, [("regeneration", 6, 0), ("absorption", 45, 0)]),
    ("empanada_queso", "Empanada de queso", "Cheese Empanada", 6, 0.8, [("saturation", 3, 0), ("absorption", 30, 0)]),
    ("pastel_choclo", "Pastel de choclo", "Corn Pie (Pastel de Choclo)", 12, 1.0, [("regeneration", 10, 1), ("absorption", 90, 1)]),
    ("anticucho", "Anticucho", "Anticucho", 10, 0.9, [("regeneration", 5, 0), ("saturation", 4, 0)]),
    ("sopaipilla_pebre", "Sopaipilla con pebre", "Sopaipilla with Pebre", 7, 0.8, [("saturation", 3, 0), ("regeneration", 4, 0)]),
]
DRINKS = [
    ("piscola", "Piscola", "Piscola", 2, 0.3, [("speed", 60, 1), ("jump_boost", 30, 0), ("nausea", 5, 0)]),
    ("terremoto", "Terremoto", "Terremoto", 3, 0.3, [("strength", 45, 0), ("resistance", 45, 0), ("nausea", 10, 0)]),
    ("mote_con_huesillo", "Mote con huesillo", "Mote con Huesillo", 6, 0.6, [("regeneration", 8, 0), ("speed", 30, 0), ("saturation", 3, 0)]),
    ("chupilca_del_diablo", "Chupilca del diablo", "Devil's Chupilca", 3, 0.4, [("strength", 30, 1), ("resistance", 45, 1), ("nausea", 8, 0)]),
]
# id, es, en, slot java, slot bedrock, protección, durabilidad Bedrock
ARMOR = [
    ("chupalla", "Chupalla", "Chupalla", "HELMET", "head", 2, 110),
    ("manta_huaso", "Manta de huaso", "Huaso Blanket", "CHESTPLATE", "chest", 6, 160),
    ("pantalon_huaso", "Pantalón de huaso", "Huaso Trousers", "LEGGINGS", "legs", 4, 150),
    ("espuelas", "Espuelas", "Spurs", "BOOTS", "feet", 2, 130),
]
BLOCKS = [
    ("bandera_chile", "Bandera de Chile", "Flag of Chile"),
    ("guirnalda_dieciochera", "Guirnalda dieciochera", "Dieciochera Garland"),
    ("parrilla", "Parrilla", "Parrilla Grill"),
]
CREATIVE_TAB = ("Empanadaland", "Empanadaland")

EFFECT_ES = {"fire_resistance": "Resistencia al fuego", "dolphins_grace": "Gracia del delfín", "regeneration": "Regeneración", "absorption": "Absorción", "saturation": "Saturación",
             "speed": "Velocidad", "jump_boost": "Salto mejorado", "nausea": "Náusea",
             "strength": "Fuerza", "resistance": "Resistencia"}
SET_BONUS_ES = "Conjunto completo (chupalla, manta, pantalón y espuelas): Resistencia I y Velocidad II mientras lo llevas puesto. Las Espuelas dan Velocidad I por sí solas."


# ======================= TEMPORADAS CHILENAS (1.2.0) =======================
# id, es, en, inicio MM-DD, fin MM-DD, ¿contenido restringido a la temporada?, saludo al entrar
# Fechas por defecto (hemisferio sur). Un rango con inicio > fin cruza el fin de año.
# "dieciocho" es el contenido base 1.1.0: nunca se restringe (solo saludo/aviso).
SEASONS = [
    ("dieciocho", "Fiestas Patrias", "Fiestas Patrias", "09-10", "09-25", False, "¡Felices Fiestas Patrias! ¡Viva Chile!"),
    ("vendimia", "Vendimia (otoño)", "Harvest (Vendimia)", "03-15", "05-31", True, "¡Es temporada de vendimia! Calzones rotos y mosto de uva."),
    ("invierno", "Invierno", "Winter", "06-01", "08-31", True, "¡Llegó el invierno! Sopaipillas pasadas, cazuela y la estufa a parafina."),
    ("navidad", "Navidad", "Christmas", "12-01", "01-06", True, "¡Feliz Navidad! Pan de pascua, cola de mono y el árbol te esperan."),
    ("verano", "Verano", "Summer", "12-15", "03-14", True, "¡Es verano! Melvin, humitas, tablas de surf y quitasoles."),
    ("anonuevo", "Año Nuevo", "New Year", "12-28", "01-05", True, "¡Feliz Año Nuevo! Lentejas, doce uvas y champaña para brindar."),
]
SEASON_ES = {s[0]: s[1] for s in SEASONS}

S_PLAIN = [
    ("ornamento_navidad", "Ornamento navideño", "Christmas Ornament"),
    ("tabla_surf", "Tabla de surf", "Surfboard"),
    ("volantin", "Volantín", "Kite (Volantín)"),
    ("cotillon", "Cotillón", "Party Favors (Cotillón)"),
    ("cebolla", "Cebolla", "Onion"),
    ("semillas_tomate", "Semillas de tomate", "Tomato Seeds"),
    ("semillas_cebolla", "Semillas de cebolla", "Onion Seeds"),
]
S_FOODS = [
    ("pan_pascua", "Pan de pascua", "Pan de Pascua", 6, 0.7, [("regeneration", 5, 0), ("absorption", 40, 0)]),
    ("papas_duquesas", "Papas duquesas", "Duchess Potatoes", 7, 0.8, [("saturation", 4, 0), ("absorption", 30, 0)]),
    ("pavo_navideno", "Pavo navideño", "Christmas Turkey", 11, 1.0, [("regeneration", 8, 1), ("absorption", 60, 0)]),
    ("humitas", "Humitas", "Humitas", 8, 0.9, [("regeneration", 6, 0), ("saturation", 3, 0)]),
    ("ensalada_chilena", "Ensalada chilena", "Chilean Salad", 6, 0.7, [("speed", 20, 0), ("saturation", 2, 0)]),
    ("sopaipilla_pasada", "Sopaipilla pasada", "Sopaipilla Pasada", 8, 0.9, [("regeneration", 6, 0), ("absorption", 60, 0)]),
    ("cazuela", "Cazuela", "Cazuela (Chilean Stew)", 12, 1.0, [("regeneration", 8, 0), ("resistance", 60, 0), ("absorption", 30, 0)]),
    ("pan_amasado", "Pan amasado", "Pan Amasado", 5, 0.6, [("saturation", 3, 0)]),
    ("tomate", "Tomate", "Tomato", 3, 0.4, [("saturation", 1, 0)]),
    ("lentejas", "Lentejas", "Lentejas (Lentils)", 7, 0.8, [("absorption", 120, 0), ("saturation", 3, 0)]),
    ("doce_uvas", "Doce uvas", "Twelve Grapes", 4, 0.5, [("regeneration", 10, 0), ("jump_boost", 30, 0)]),
    ("calzones_rotos", "Calzones rotos", "Calzones Rotos", 6, 0.7, [("saturation", 3, 0), ("speed", 20, 0)]),
]
S_DRINKS = [
    ("cola_mono", "Cola de mono", "Cola de Mono", 3, 0.4, [("regeneration", 10, 0), ("resistance", 30, 0), ("nausea", 6, 0)]),
    ("melvin", "Melvin (melón con vino)", "Melvin (Melon with Wine)", 4, 0.4, [("fire_resistance", 60, 0), ("speed", 30, 0), ("nausea", 4, 0)]),
    ("chocolate_caliente", "Chocolate caliente", "Hot Chocolate", 4, 0.5, [("regeneration", 6, 0), ("absorption", 45, 0)]),
    ("mosto_uva", "Mosto de uva", "Grape Must (Mosto)", 3, 0.3, [("regeneration", 5, 0), ("speed", 30, 0)]),
    ("champana", "Champaña", "Champaña (Sparkling Wine)", 3, 0.3, [("speed", 40, 0), ("jump_boost", 30, 0), ("nausea", 5, 0)]),
]
# Cultivos: (id cultivo, producto, es producto, semilla)
CROPS = [("cultivo_tomate", "tomate", "semillas_tomate"), ("cultivo_cebolla", "cebolla", "semillas_cebolla")]
CROP_ES = {"cultivo_tomate": ("Mata de tomate", "Tomato Plant"), "cultivo_cebolla": ("Cebollas (cultivo)", "Onion Crop")}
# Misma forma que ARMOR; el conjunto de textura se indica en ARMOR_SET.
S_ARMOR = [("traje_bano", "Traje de baño", "Swimsuit", "LEGGINGS", "legs", 1, 80)]
ARMOR_SET = {a[0]: "huaso" for a in ARMOR} | {"traje_bano": "traje_bano"}
S_BLOCKS = [
    ("arbol_navidad", "Árbol de Navidad", "Christmas Tree"),
    ("regalo_navidad", "Regalo de Navidad", "Christmas Gift"),
    ("quitasol", "Quitasol de playa", "Beach Umbrella"),
    ("estufa_parafina", "Estufa a parafina", "Paraffin Heater"),
]
# ítem/bloque -> temporada
SEASON_OF = {
    **{k: "navidad" for k in ("ornamento_navidad", "pan_pascua", "papas_duquesas", "pavo_navideno", "cola_mono", "arbol_navidad", "regalo_navidad")},
    **{k: "verano" for k in ("tabla_surf", "humitas", "ensalada_chilena", "melvin", "traje_bano", "quitasol")},
    **{k: "invierno" for k in ("sopaipilla_pasada", "cazuela", "pan_amasado", "chocolate_caliente", "estufa_parafina")},
    **{k: "vendimia" for k in ("calzones_rotos", "mosto_uva")},
    "volantin": "dieciocho",
    **{k: "anonuevo" for k in ("cotillon", "lentejas", "doce_uvas", "champana")},
}
ALL_PLAIN = INTERMEDIATES + EXTRAS + S_PLAIN
ALL_FOODS = FOODS + S_FOODS
ALL_DRINKS = DRINKS + S_DRINKS
ALL_ARMOR = ARMOR + S_ARMOR
ALL_BLOCKS = BLOCKS + S_BLOCKS
ALL_ITEMS = ALL_PLAIN + ALL_FOODS + ALL_DRINKS + ALL_ARMOR
TRAJE_BANO_BONUS_ES = "Traje de baño: Gracia del delfín I mientras estás en el agua. Tabla de surf (en la mano): Gracia del delfín II en el agua (no es montable)."
# Luz que emiten los bloques de temporada (0-15)
BLOCK_LIGHT = {"arbol_navidad": 8, "estufa_parafina": 12}
# Cofre de botín por temporada: (ítem, peso)
SEASON_LOOT = {
    "navidad": [("pan_pascua", 8), ("cola_mono", 5), ("papas_duquesas", 6), ("pavo_navideno", 3), ("ornamento_navidad", 6), ("arbol_navidad", 2), ("regalo_navidad", 3)],
    "verano": [("melvin", 5), ("humitas", 8), ("ensalada_chilena", 8), ("pastel_choclo", 4), ("traje_bano", 2), ("tabla_surf", 2), ("quitasol", 3)],
    "invierno": [("sopaipilla_pasada", 8), ("cazuela", 5), ("pan_amasado", 8), ("chocolate_caliente", 6), ("estufa_parafina", 2)],
    "vendimia": [("calzones_rotos", 8), ("mosto_uva", 6), ("botella_vino_tinto", 4), ("botella_vino_blanco", 4)],
    "dieciocho": [("volantin", 8), ("terremoto", 4), ("piscola", 4), ("chupilca_del_diablo", 3)],
    "anonuevo": [("lentejas", 8), ("doce_uvas", 8), ("champana", 5), ("cotillon", 6)],
}
# Contenido del regalo de Navidad al romperlo: (ítem, peso, min, max)
GIFT_LOOT = [("pan_pascua", 6, 1, 2), ("cola_mono", 4, 1, 1), ("papas_duquesas", 5, 1, 2), ("pavo_navideno", 3, 1, 1),
             ("ornamento_navidad", 6, 1, 3), ("minecraft:gold_nugget", 3, 1, 4), ("minecraft:emerald", 1, 1, 1)]

# Recetas neutrales. tipo: shapeless | shaped | smelting
# ingredientes con "#wool" = cualquier lana
def sl(i, ing, res, n=1): return dict(id=i, type="shapeless", ing=ing, result=res, count=n)
def sh(i, pat, key, res, n=1): return dict(id=i, type="shaped", pattern=pat, key=key, result=res, count=n)
def sm(i, ing, res): return dict(id=i, type="smelting", ing=ing, result=res, count=1)
M = lambda x: f"{MOD_ID}:{x}"
V = lambda x: f"minecraft:{x}"
RECIPES = [
    sl("harina", [V("wheat")]*3, M("harina"), 2),
    sl("masa_empanada", [M("harina"), M("harina"), V("water_bucket")], M("masa_empanada"), 3),
    sl("masa_sopaipilla", [M("harina"), M("harina"), V("pumpkin"), V("water_bucket")], M("masa_sopaipilla"), 4),
    sl("pino_carne", [V("cooked_beef"), V("carrot"), V("beetroot")], M("pino_carne"), 2),
    sl("pebre", [V("beetroot"), V("red_mushroom"), V("fern")], M("pebre"), 2),
    sl("pastelera_choclo", [V("wheat"), V("wheat"), V("milk_bucket"), V("sugar")], M("pastelera_choclo"), 3),
    sl("botella_pisco", [V("sweet_berries")]*3 + [V("sugar"), V("glass_bottle")], M("botella_pisco")),
    sl("botella_vino_blanco", [V("glow_berries")]*2 + [V("sugar"), V("glass_bottle")], M("botella_vino_blanco")),
    sl("botella_vino_tinto", [V("sweet_berries")]*2 + [V("glass_bottle")], M("botella_vino_tinto")),
    sl("mote_cocido", [V("wheat"), V("wheat"), V("bowl")], M("mote_cocido")),
    sl("huesillos_hidratados", [V("apple"), V("sugar"), V("water_bucket")], M("huesillos_hidratados"), 2),
    sm("harina_tostada", M("harina"), M("harina_tostada")),
    sm("sopaipilla_cocida", M("masa_sopaipilla"), M("sopaipilla_cocida")),
    # comidas
    sl("empanada_pino", [M("masa_empanada"), M("pino_carne"), V("egg")], M("empanada_pino"), 2),
    sl("empanada_queso", [M("masa_empanada"), V("milk_bucket")], M("empanada_queso"), 2),
    sl("pastel_choclo", [M("pastelera_choclo"), M("pino_carne"), V("cooked_chicken"), V("egg"), V("bowl")], M("pastel_choclo")),
    sl("anticucho", [V("stick"), V("beef"), V("porkchop"), V("chicken")], M("anticucho")),
    sl("sopaipilla_pebre", [M("sopaipilla_cocida"), M("pebre")], M("sopaipilla_pebre")),
    # bebidas
    sl("piscola", [M("botella_pisco"), V("cocoa_beans"), V("ice")], M("piscola")),
    sl("terremoto", [M("botella_vino_blanco"), V("snowball"), V("sweet_berries")], M("terremoto")),
    sl("mote_con_huesillo", [M("mote_cocido"), M("huesillos_hidratados"), V("honey_bottle")], M("mote_con_huesillo")),
    sl("chupilca_del_diablo", [M("botella_vino_tinto"), M("harina_tostada")], M("chupilca_del_diablo")),
    # armadura
    sh("chupalla", ["WWW", "WLW"], {"W": V("wheat"), "L": V("leather")}, M("chupalla")),
    sh("manta_huaso", ["W W", "WLW", "WLW"], {"W": "#wool", "L": V("leather")}, M("manta_huaso")),
    sh("pantalon_huaso", ["LLL", "W W", "W W"], {"L": V("leather"), "W": "#wool"}, M("pantalon_huaso")),
    sh("espuelas", ["L L", "I I"], {"L": V("leather"), "I": V("iron_ingot")}, M("espuelas")),
    # bloques
    sh("bandera_chile", ["BWW", "BRR", "S  "], {"B": V("blue_wool"), "W": V("white_wool"), "R": V("red_wool"), "S": V("stick")}, M("bandera_chile")),
    sh("guirnalda_dieciochera", ["PPP", "BWR"], {"P": V("paper"), "B": V("blue_wool"), "W": V("white_wool"), "R": V("red_wool")}, M("guirnalda_dieciochera"), 2),
    sh("parrilla", ["III", "C C", "I I"], {"I": V("iron_ingot"), "C": V("coal")}, M("parrilla")),
    # --- temporadas ---
    # Navidad
    sl("ornamento_navidad", [V("gold_nugget"), V("red_dye"), V("glass_pane")], M("ornamento_navidad"), 2),
    sl("pan_pascua", [M("harina"), M("harina"), V("honey_bottle"), V("sugar"), V("apple")], M("pan_pascua"), 2),
    sl("papas_duquesas", [V("baked_potato"), V("baked_potato"), V("egg"), V("milk_bucket")], M("papas_duquesas"), 2),
    sl("pavo_navideno", [V("cooked_chicken"), V("cooked_chicken"), V("apple"), V("sweet_berries"), V("bowl")], M("pavo_navideno")),
    sl("cola_mono", [M("botella_pisco"), V("milk_bucket"), V("cocoa_beans"), V("sugar")], M("cola_mono")),
    sh("arbol_navidad", [" O ", "SSS", " L "], {"O": M("ornamento_navidad"), "S": V("spruce_leaves"), "L": V("spruce_log")}, M("arbol_navidad")),
    sh("regalo_navidad", ["RWR", "WOW", "RWR"], {"R": V("red_wool"), "W": V("white_wool"), "O": M("ornamento_navidad")}, M("regalo_navidad")),
    # Verano
    sl("melvin", [V("melon_slice"), V("melon_slice"), V("melon_slice"), M("botella_vino_blanco"), V("sugar"), V("ice")], M("melvin")),
    sl("humitas", [M("pastelera_choclo"), M("pastelera_choclo"), V("dried_kelp"), V("sugar")], M("humitas"), 2),
    sl("ensalada_chilena", [M("tomate"), M("cebolla"), V("fern"), V("bowl")], M("ensalada_chilena")),
    sh("traje_bano", ["BBB", "B B"], {"B": V("blue_wool")}, M("traje_bano")),
    sh("tabla_surf", ["B", "P", "P"], {"B": V("blue_dye"), "P": V("birch_planks")}, M("tabla_surf")),
    sh("quitasol", ["RWR", " S ", " S "], {"R": V("red_wool"), "W": V("white_wool"), "S": V("stick")}, M("quitasol")),
    # Invierno
    sl("sopaipilla_pasada", [M("sopaipilla_cocida"), V("honey_bottle"), V("sugar")], M("sopaipilla_pasada")),
    sl("cazuela", [V("cooked_beef"), V("baked_potato"), V("pumpkin"), V("carrot"), V("bowl")], M("cazuela")),
    sm("pan_amasado", M("masa_empanada"), M("pan_amasado")),
    sl("chocolate_caliente", [V("cocoa_beans"), V("cocoa_beans"), V("milk_bucket"), V("sugar"), V("glass_bottle")], M("chocolate_caliente")),
    sh("estufa_parafina", ["IGI", "ICI", "III"], {"I": V("iron_ingot"), "G": V("glass_pane"), "C": V("coal")}, M("estufa_parafina")),
    # Cultivos
    sl("semillas_tomate", [M("tomate")], M("semillas_tomate"), 2),
    sl("semillas_cebolla", [M("cebolla")], M("semillas_cebolla"), 2),
    # Fiestas Patrias
    sl("volantin", [V("paper"), V("paper"), V("string"), V("stick"), V("red_dye")], M("volantin")),
    # Año Nuevo
    sl("cotillon", [V("paper"), V("red_dye"), V("blue_dye"), V("gunpowder")], M("cotillon"), 2),
    sl("lentejas", [V("bowl"), V("wheat_seeds"), V("wheat_seeds"), V("carrot"), V("cooked_porkchop")], M("lentejas")),
    sl("doce_uvas", [V("sweet_berries")] * 6, M("doce_uvas")),
    sl("champana", [M("botella_vino_blanco"), V("sugar"), V("snowball")], M("champana")),
    # Vendimia
    sl("calzones_rotos", [M("masa_empanada"), V("sugar"), V("egg")], M("calzones_rotos"), 3),
    sl("mosto_uva", [V("sweet_berries"), V("glow_berries"), V("sugar"), V("glass_bottle")], M("mosto_uva")),
]

# Loot de cofres (Java): (item, peso). Bloques y comidas.
LOOT_ITEMS = [("semillas_tomate", 5), ("semillas_cebolla", 5), ("tomate", 4), ("cebolla", 4), ("empanada_pino", 8), ("empanada_queso", 8), ("anticucho", 5), ("sopaipilla_pebre", 5),
              ("pastel_choclo", 2), ("harina", 6), ("botella_pisco", 3), ("botella_vino_tinto", 3),
              ("chupalla", 2), ("manta_huaso", 1), ("pantalon_huaso", 1), ("espuelas", 2),
              ("bandera_chile", 4), ("guirnalda_dieciochera", 5), ("parrilla", 2)]

# Modelos de bloque: elementos (from,to en 0..16), textura por elemento, caras con uv completo
def box(f, t, tex, faces=("north", "south", "east", "west", "up", "down")):
    return dict(frm=f, to=t, tex=tex, faces=faces)
BLOCK_MODELS = {
    "bandera_chile": [
        box([7, 0, 7], [9, 16, 9], "pole"),
        box([9, 7, 7.5], [16, 15, 8.5], "flag", ("north", "south")),
    ],
    "guirnalda_dieciochera": [
        box([0, 13, 7.5], [16, 14, 8.5], "string", ("north", "south", "up", "down")),
        box([0, 5, 7.75], [16, 14, 8.25], "garland", ("north", "south")),
    ],
    "parrilla": [
        box([1, 0, 2], [3, 8, 4], "metal"), box([13, 0, 2], [15, 8, 4], "metal"),
        box([1, 0, 12], [3, 8, 14], "metal"), box([13, 0, 12], [15, 8, 14], "metal"),
        box([1, 6, 2], [15, 8, 14], "embers", ("north", "south", "east", "west", "up", "down")),
        box([1, 8, 2], [15, 9.5, 14], "grill", ("up", "down", "north", "south", "east", "west")),
    ],
}
BLOCK_TEXTURES = {  # nombre -> archivo de textura (sin extensión)
    "bandera_chile": {"pole": "bandera_asta", "flag": "bandera_tela"},
    "guirnalda_dieciochera": {"string": "guirnalda_cordel", "garland": "guirnalda_banderines"},
    "parrilla": {"metal": "parrilla_metal", "embers": "parrilla_brasas", "grill": "parrilla_rejilla"},
}

# ---- modelos de bloques de temporada ----
_ALL = ("north", "south", "east", "west", "up", "down")
def _orn(x, y, z, tex): return box([x, y, z], [x + 1.5, y + 1.5, z + 1.5], tex)
BLOCK_MODELS.update({
    "arbol_navidad": [
        box([7, 0, 7], [9, 3, 9], "tronco"),
        box([2.5, 3, 2.5], [13.5, 7, 13.5], "hojas"),
        box([3.5, 7, 3.5], [12.5, 11, 12.5], "hojas"),
        box([5, 11, 5], [11, 14, 11], "hojas"),
        box([7, 14, 7], [9, 16, 9], "estrella"),
        _orn(2, 4, 1.8, "adorno_rojo"), _orn(11.8, 5, 10, "adorno_dorado"), _orn(5, 8, 3, "adorno_dorado"),
        _orn(9.5, 9, 10.7, "adorno_rojo"), _orn(6.5, 12, 4.2, "adorno_rojo"), _orn(1.8, 4.5, 9, "adorno_dorado"),
    ],
    "regalo_navidad": [
        box([3, 0, 3], [13, 9, 13], "caja"),
        box([6.5, 0, 2.9], [9.5, 9.1, 13.1], "cinta", ("north", "south", "up")),
        box([2.9, 0, 6.5], [13.1, 9.1, 9.5], "cinta", ("east", "west", "up")),
        box([5.5, 9, 5.5], [10.5, 11.5, 10.5], "cinta"),
    ],
    "quitasol": [
        box([7.5, 0, 7.5], [8.5, 14, 8.5], "palo"),
        box([1, 11.5, 1], [15, 13.5, 15], "dosel"),
        box([4, 13.5, 4], [12, 15, 12], "dosel"),
        box([7, 15, 7], [9, 16, 9], "palo"),
    ],
    "estufa_parafina": [
        box([2, 0, 3], [14, 13, 13], "cuerpo"),
        box([3, 13, 4], [13, 14.5, 12], "tapa"),
        box([4, 3, 2.6], [12, 10, 3], "rejilla", ("north",)),
        box([2.5, 0, 2.5], [4, 1.5, 4], "tapa"), box([12, 0, 2.5], [13.5, 1.5, 4], "tapa"),
    ],
})
BLOCK_TEXTURES.update({
    "arbol_navidad": {"tronco": "arbol_tronco", "hojas": "arbol_hojas", "estrella": "arbol_estrella", "adorno_rojo": "arbol_adorno_rojo", "adorno_dorado": "arbol_adorno_dorado"},
    "regalo_navidad": {"caja": "regalo_caja", "cinta": "regalo_cinta"},
    "quitasol": {"palo": "quitasol_palo", "dosel": "quitasol_dosel"},
    "estufa_parafina": {"cuerpo": "estufa_cuerpo", "tapa": "estufa_tapa", "rejilla": "estufa_rejilla"},
})
BLOCKS_METAL = ("parrilla", "estufa_parafina")
# Texturas de las 4 etapas de cada cultivo; edad 0-7 -> etapa
CROP_STAGE = [0, 0, 1, 1, 2, 2, 2, 3]
for _c, _p, _s in CROPS:
    BLOCK_TEXTURES[_c] = {f"s{i}": f"{_c}_{i}" for i in range(4)}
