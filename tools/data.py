"""Definiciones neutrales de Empanadaland 1.1.0 (fuente única para Java, Bedrock y catálogo)."""
MOD_ID = "empanadaland"
VERSION = "1.1.0"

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

EFFECT_ES = {"regeneration": "Regeneración", "absorption": "Absorción", "saturation": "Saturación",
             "speed": "Velocidad", "jump_boost": "Salto mejorado", "nausea": "Náusea",
             "strength": "Fuerza", "resistance": "Resistencia"}
SET_BONUS_ES = "Conjunto completo (chupalla, manta, pantalón y espuelas): Resistencia I y Velocidad II mientras lo llevas puesto. Las Espuelas dan Velocidad I por sí solas."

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
]

# Loot de cofres (Java): (item, peso). Bloques y comidas.
LOOT_ITEMS = [("empanada_pino", 8), ("empanada_queso", 8), ("anticucho", 5), ("sopaipilla_pebre", 5),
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
