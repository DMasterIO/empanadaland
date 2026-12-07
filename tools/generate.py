#!/usr/bin/env python3
"""Regenera TODO (texturas, recursos Java, add-on Bedrock, catálogo). Uso: python3 tools/generate.py"""
import os, sys
sys.path.insert(0, os.path.dirname(__file__))
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
import textures, build_java_res, build_bedrock, build_catalog_md
from data import MOD_ID
from PIL import Image

jt = f"{ROOT}/java/src/main/resources/assets/{MOD_ID}/textures"
build_java_res.build(f"{ROOT}/java")                      # borra y recrea resources
imgs, a, b = textures.write_all(jt, "/tmp/_unused_bt")
# texturas de equipo (Java)
for d, im in (("humanoid", a), ("humanoid_leggings", b), ("humanoid_baby", a)):
    os.makedirs(f"{jt}/entity/equipment/{d}", exist_ok=True); im.save(f"{jt}/entity/equipment/{d}/huaso.png")
sa, sb = textures.swim_layers()
for d, im in (("humanoid", sa), ("humanoid_leggings", sb), ("humanoid_baby", sa)):
    im.save(f"{jt}/entity/equipment/{d}/traje_bano.png")
icon = imgs["item/empanada_pino"].resize((128, 128), Image.NEAREST)
icon.save(f"{ROOT}/java/src/main/resources/assets/{MOD_ID}/icon.png")
build_bedrock.build(f"{ROOT}/bedrock/Empanadaland_BP", f"{ROOT}/bedrock/Empanadaland_RP", imgs, a, b, icon, sb)
os.chdir(ROOT)
print("OK")
