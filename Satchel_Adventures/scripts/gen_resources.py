#!/usr/bin/env python3
"""Genera texturas, modelos, recetas e idiomas de Satchel Adventures (solo la mochila)."""
import json
import os
import shutil
from PIL import Image, ImageDraw, ImageOps

PROJECT = "/home/claude/SatchelAdventures"
RES = os.path.join(PROJECT, "src/main/resources")
MOD = "satchel_adventures"
ASSETS = os.path.join(RES, "assets", MOD)
DATA = os.path.join(RES, "data", MOD)

# (id de color, nombre en español, nombre en inglés, RGB base)
COLORS = [
    ("white", "blanco", "White", (233, 236, 236)),
    ("orange", "naranja", "Orange", (240, 118, 19)),
    ("magenta", "magenta", "Magenta", (189, 68, 179)),
    ("light_blue", "azul claro", "Light Blue", (58, 175, 217)),
    ("yellow", "amarillo", "Yellow", (248, 198, 39)),
    ("lime", "lima", "Lime", (112, 185, 25)),
    ("pink", "rosa", "Pink", (237, 141, 172)),
    ("gray", "gris", "Gray", (62, 68, 71)),
    ("light_gray", "gris claro", "Light Gray", (142, 142, 135)),
    ("cyan", "cian", "Cyan", (21, 137, 145)),
    ("purple", "morado", "Purple", (121, 42, 172)),
    ("blue", "azul", "Blue", (53, 57, 157)),
    ("brown", "marrón", "Brown", (114, 71, 40)),
    ("green", "verde", "Green", (84, 109, 27)),
    ("red", "rojo", "Red", (161, 39, 34)),
    ("black", "negro", "Black", (20, 21, 25)),
]

OUTLINE = (30, 20, 12, 255)


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def lighten(c):
    return tuple(min(255, int(v * 1.2 + 25)) for v in c)


def rgba(c):
    return (c[0], c[1], c[2], 255)


REF_TEXTURE = os.path.join(PROJECT, "scripts/textures/rpg_small_backpack.png")


def is_gold(p):
    """Píxeles dorados (hebilla y broches): se mantienen igual en todas las variantes."""
    return p[3] > 0 and p[0] > 150 and p[1] > 120 and p[2] < 90


def recolor_reference(base):
    """Aplica el mismo diseño de RPG Backpacks en otro color: cambia el tono del cuero
    manteniendo sombras y detalles dorados."""
    ref = Image.open(REF_TEXTURE).convert("RGBA")
    alpha = ref.getchannel("A")
    tinted = ImageOps.colorize(
        ref.convert("L"),
        black=shade(base, 0.35),
        mid=base,
        white=lighten(base),
    ).convert("RGBA")
    tinted.putalpha(alpha)
    src = ref.load()
    dst = tinted.load()
    for y in range(16):
        for x in range(16):
            if is_gold(src[x, y]):
                dst[x, y] = src[x, y]
    return tinted


def recipe_shaped(name, pattern, key):
    write_json(os.path.join(DATA, "recipe", f"{name}.json"), {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": {k: {"item": v} for k, v in key.items()},
        "result": {"id": f"{MOD}:{name}", "count": 1},
    })


def recipe_shapeless(name, ingredients):
    write_json(os.path.join(DATA, "recipe", f"{name}.json"), {
        "type": "minecraft:crafting_shapeless",
        "ingredients": ingredients,
        "result": {"id": f"{MOD}:{name}", "count": 1},
    })


def recipe_unlock(name, trigger_item):
    """Advancement que desbloquea la receta en el libro de recetas al tener el ingrediente."""
    write_json(os.path.join(DATA, "advancement", "recipes", f"{name}.json"), {
        "parent": "minecraft:recipes/root",
        "criteria": {
            "has_ingredient": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": [trigger_item]}]},
            }
        },
        "rewards": {"recipes": [f"{MOD}:{name}"]},
    })


def clean():
    """Borra texturas, modelos y recetas viejas para no dejar restos de versiones anteriores."""
    shutil.rmtree(os.path.join(ASSETS, "textures/item"), ignore_errors=True)
    shutil.rmtree(os.path.join(ASSETS, "textures/gui"), ignore_errors=True)
    shutil.rmtree(os.path.join(ASSETS, "models/item"), ignore_errors=True)
    shutil.rmtree(os.path.join(DATA, "recipe"), ignore_errors=True)
    shutil.rmtree(os.path.join(DATA, "advancement"), ignore_errors=True)


def main():
    clean()
    tex_items = os.path.join(ASSETS, "textures/item")
    models = os.path.join(ASSETS, "models/item")
    os.makedirs(tex_items, exist_ok=True)
    os.makedirs(models, exist_ok=True)

    for cid, _es, _en, rgb in COLORS:
        if cid == "brown":
            # Diseño original de RPG Backpacks (mochila pequeña), sin cambios
            Image.open(REF_TEXTURE).convert("RGBA").save(os.path.join(tex_items, f"{cid}_satchel.png"))
        else:
            recolor_reference(rgb).save(os.path.join(tex_items, f"{cid}_satchel.png"))

        write_json(os.path.join(models, f"{cid}_satchel.json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/{cid}_satchel"},
        })
        if cid == "brown":
            # Mochila base: cofre en el centro, cuero a los lados y hilo en las esquinas
            recipe_shaped(f"{cid}_satchel", ["SLS", "LCL", "SLS"], {
                "S": "minecraft:string",
                "L": "minecraft:leather",
                "C": "minecraft:chest",
            })
            recipe_unlock(f"{cid}_satchel", "minecraft:leather")
        else:
            # Demás colores: la mochila base + el tinte del color
            # Mismo formato que la receta marrón (que sí aparece en REI): tinte arriba, mochila base abajo
            recipe_shaped(f"{cid}_satchel", ["D", "S"], {
                "D": f"minecraft:{cid}_dye",
                "S": f"{MOD}:brown_satchel",
            })
            recipe_unlock(f"{cid}_satchel", f"{MOD}:brown_satchel")

    en = {f"itemGroup.{MOD}": "Satchel Adventures", f"gui.{MOD}.satchel": "Satchel"}
    es = {f"itemGroup.{MOD}": "Satchel Adventures", f"gui.{MOD}.satchel": "Satchel"}
    for cid, name_es, name_en, _rgb in COLORS:
        en[f"item.{MOD}.{cid}_satchel"] = f"{name_en} Satchel"
        es[f"item.{MOD}.{cid}_satchel"] = f"Satchel {name_es}"
    write_json(os.path.join(ASSETS, "lang/en_us.json"), en)
    write_json(os.path.join(ASSETS, "lang/es_es.json"), es)
    print("Recursos generados en", RES)


if __name__ == "__main__":
    main()
