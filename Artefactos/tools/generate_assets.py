"""Genera texturas (12 artefactos x 7 rarezas con aura de color), modelos, lang y tags de Curios.
Uso: python tools/generate_assets.py   (requiere pillow)"""
import json, os
from PIL import Image, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ICONS = os.path.join(ROOT, "tools", "icons")
RES = os.path.join(ROOT, "src", "main", "resources")
MODID = "artefactos"
TEX = os.path.join(RES, "assets", MODID, "textures", "item")
MOD = os.path.join(RES, "assets", MODID, "models", "item")
LANG = os.path.join(RES, "assets", MODID, "lang")
TAGS = os.path.join(RES, "data", "curios", "tags", "item")
for d in (TEX, MOD, LANG, TAGS):
    os.makedirs(d, exist_ok=True)

TIERS = [("normal", "FFFFFF", "Normal", "Normal"), ("raro", "FDC745", "Raro", "Rare"),
         ("especial", "FFB86A", "Especial", "Special"), ("epico", "7F22FE", "Épico", "Epic"),
         ("legendario", "FFD700", "Legendario", "Legendary"), ("divino", "42D3F2", "Divino", "Divine"),
         ("inmortal", "FF637E", "Inmortal", "Immortal")]

# id, icono, es, en, tooltip es, tooltip en
TYPES = [
 ("fortuna", "imagen_1_11", "Diamante de la Fortuna", "Diamond of Fortune",
  "Aumenta la Fortuna en un +%s%% (probabilidad de drop extra en menas y cultivos)", "Increases Fortune by +%s%% (chance of an extra drop from ores and crops)"),
 ("inmortalidad", "imagen_2_16", "Bandera de la Inmortalidad", "Banner of Immortality",
  "Cuando un Tótem de la Inmortalidad se activa te vuelves inmortal por %ss", "When a Totem of Undying activates you become immortal for %ss"),
 ("velocidad", "imagen_1_14", "Amatista de la Velocidad", "Amethyst of Speed",
  "Aumenta la Eficiencia en +%s%%", "Increases Efficiency by +%s%%"),
 ("experiencia", "imagen_1_21", "Frasco de la Experiencia", "Flask of Experience",
  "Aumenta la experiencia ganada en +%s%%", "Increases experience gained by +%s%%"),
 ("parka", "imagen_1_23", "Contrato de la Parka", "Parka's Contract",
  "Aumenta el ataque en %s puntos extra", "Increases attack by %s extra points"),
 ("yatan", "imagen_1_24", "Escudo del Yatan", "Yatan's Shield",
  "Aumenta la defensa en %s puntos extra", "Increases defense by %s extra points"),
 ("errante", "imagen_1_06", "Roca del Errante", "Wanderer's Rock",
  "Aumenta el ataque en +%s%% y la velocidad de ataque en +%s%%", "Increases attack by +%s%% and attack speed by +%s%%"),
 ("elocuencia", "imagen_1_18", "Llave de la Elocuencia", "Key of Eloquence",
  "Disminuye el precio de los traders en -%s%%", "Decreases trader prices by -%s%%"),
 ("pillagers", "imagen_2_04", "Bandera Gracia de los Pillagers", "Pillagers' Grace Banner",
  "Aumenta la potencia de la ballesta en +%s%%", "Increases crossbow power by +%s%%"),
 ("aldeanos", "imagen_2_02", "Bandera Gracia de los Aldeanos", "Villagers' Grace Banner",
  "Aumenta la probabilidad de que los aldeanos te ofrezcan objetos más raros en +%s%%", "Increases the chance villagers offer rarer items by +%s%%"),
 ("alba", "imagen_2_20", "Bandera del Alba", "Banner of Dawn",
  "Retiene el %s%% de la experiencia al morir", "Keeps %s%% of your experience on death"),
 ("tanques", "imagen_2_12", "Bandera de los Tanques", "Tanks' Banner",
  "Con %s%% de vida o menos, tu ataque aumenta en +%s%% (espada, hacha y ballesta; el arco no se ve afectado)",
  "At %s%% health or less, your attack increases by +%s%% (sword, axe and crossbow; bows unaffected)"),
]


LORE_ES = {
 "fortuna": "Un diamante que parece brillar más cuando la suerte te sonríe.",
 "inmortalidad": "Un estandarte que sigue ondeando incluso cuando la muerte llama a tu puerta.",
 "velocidad": "La amatista vibra como si el tiempo corriera más rápido a su alrededor.",
 "experiencia": "Un frasco burbujeante lleno de conocimiento destilado.",
 "parka": "Un pacto firmado sobre pergamino rojo. Nadie recuerda quién es la Parka.",
 "yatan": "Un escudo de madera y hierro que ha resistido mil batallas.",
 "errante": "Una piedra pulida por los caminos de un viajero sin rumbo.",
 "elocuencia": "Una llave dorada que abre cualquier conversación, y cualquier bolsillo.",
 "pillagers": "Un estandarte arrebatado a una patrulla de pillagers.",
 "aldeanos": "Un estandarte tejido por aldeanos agradecidos con quienes los protegen.",
 "alba": "Un estandarte que promete un nuevo amanecer después de cada caída.",
 "tanques": "Un estandarte para quienes luchan mejor al borde del abismo.",
}
LORE_EN = {
 "fortuna": "A diamond that seems to shine brighter when luck smiles on you.",
 "inmortalidad": "A banner that keeps waving even when death knocks on your door.",
 "velocidad": "The amethyst hums as if time ran faster around it.",
 "experiencia": "A bubbling flask full of distilled knowledge.",
 "parka": "A pact signed on red parchment. No one remembers who the Parka is.",
 "yatan": "A shield of wood and iron that has withstood a thousand battles.",
 "errante": "A stone polished by the roads of an aimless traveler.",
 "elocuencia": "A golden key that opens any conversation, and any pocket.",
 "pillagers": "A banner snatched from a pillager patrol.",
 "aldeanos": "A banner woven by villagers grateful to those who protect them.",
 "alba": "A banner that promises a new dawn after every fall.",
 "tanques": "A banner for those who fight best at the edge of the abyss.",
}
GUI_ES = {"info": "Información del objeto", "rarity": "Rareza", "effect": "Efecto", "usage": "Slot",
          "equip": "Amuleto"}
GUI_EN = {"info": "Item information", "rarity": "Rarity", "effect": "Effect", "usage": "Slot",
          "equip": "Amulet"}

def hex2rgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def compose(icon, ti, color):
    """Icono pixel-art nitido con un aura de color (resplandor) alrededor."""
    S, box = 48, 30
    w, h = icon.size; sc = box / max(w, h)
    b = icon.resize((max(1, round(w * sc)), max(1, round(h * sc))), Image.LANCZOS)
    b.putalpha(b.getchannel("A").point(lambda v: 255 if v > 100 else 0))
    layer = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    layer.paste(b, ((S - b.width) // 2, (S - b.height) // 2), b)
    a = layer.getchannel("A").filter(ImageFilter.MaxFilter(5)).filter(ImageFilter.GaussianBlur(2.0 + ti * 0.25))
    inten = min(1.0, 0.45 + 0.09 * ti)
    a = a.point(lambda v: int(min(255, v * inten * 1.5)))
    glow = Image.new("RGBA", (S, S), hex2rgb(color) + (0,)); glow.putalpha(a)
    return Image.alpha_composite(glow, layer)


# ---------- cambios v2: Berserker (reemplaza Tanques) + artefactos nuevos ----------
TYPES[:] = [t for t in TYPES if t[0] != "tanques"]
TYPES += [
 ("berserker", "imagen_2_12", "Bandera del Berserker", "Berserker's Banner",
  "Cuando te encuentras a menos de %s%% de vida tu ataque aumenta a +%s%%",
  "When your health is below %s%%, your attack increases to +%s%%"),
 ("ignifuga", "imagen_2_14", "Bandera Ignífuga", "Fireproof Banner",
  "Probabilidad de que el fuego y la lava no te afecten en un %s%% por %ss (se reutiliza cada 60s)",
  "Chance that fire and lava don't affect you: %s%% for %ss (reusable every 60s)"),
 ("inmunidad", "imagen_2_14", "Bandera de la Inmunidad", "Banner of Immunity",
  "Probabilidad de que el veneno y la debilidad no te afecten en un %s%% por %ss (se reutiliza cada 60s)",
  "Chance that poison and weakness don't affect you: %s%% for %ss (reusable every 60s)"),
 ("sinergia", "imagen_2_01", "Bandera Sinergia del Berserker", "Berserker's Synergy Banner",
  "Probabilidad de hacer Instakill en un %s%% (se reutiliza cada 30 minutos)",
  "Chance to Instakill: %s%% (reusable every 30 minutes)"),
 ("corona", "imagen_1_10", "Corona de los Caídos", "Crown of the Fallen",
  "Probabilidad de que los mobs te suelten mejores objetos en %s%%",
  "Chance that mobs drop better items: %s%%"),
 ("copa", "imagen_1_29", "Copa del Lucero del Alba", "Chalice of the Morning Star",
  "Aumenta la Suerte en un %s%%", "Increases Luck by %s%%"),
 ("critica", "imagen_2_05", "Bandera de Probabilidad Crítica", "Critical Chance Banner",
  "Aumenta la probabilidad de golpe crítico en un %s%%", "Increases critical hit chance by %s%%"),
 ("danocritico", "imagen_2_06", "Bandera de Daño Crítico", "Critical Damage Banner",
  "Aumenta el daño crítico en un %s%%", "Increases critical damage by %s%%"),
]
LORE_ES.pop("tanques"); LORE_EN.pop("tanques")
LORE_ES.update({
 "berserker": "Un estandarte para quienes luchan mejor al borde del abismo.",
 "ignifuga": "Tejido con cenizas de un volcán dormido. El fuego le tiene respeto.",
 "inmunidad": "Ningún veneno ha logrado mancharlo jamás.",
 "sinergia": "Cuentan que el Berserker solo necesitaba un golpe, si el destino acompañaba.",
 "corona": "Una corona maldita que solo se libera de su oscuridad con sangre y fuego.",
 "copa": "Quien bebe de ella siente que las estrellas se alinean a su favor.",
 "critica": "Un estandarte para los que siempre encuentran el punto débil.",
 "danocritico": "Un estandarte para los que, cuando golpean fuerte, golpean muy fuerte.",
})
LORE_EN.update({
 "berserker": "A banner for those who fight best at the edge of the abyss.",
 "ignifuga": "Woven from the ashes of a dormant volcano. Fire respects it.",
 "inmunidad": "No poison has ever managed to stain it.",
 "sinergia": "They say the Berserker needed only one blow, if fate allowed it.",
 "corona": "A cursed crown that only frees itself from darkness through blood and fire.",
 "copa": "Whoever drinks from it feels the stars align in their favor.",
 "critica": "A banner for those who always find the weak spot.",
 "danocritico": "A banner for those who, when they strike hard, strike very hard.",
})
EXTRA_ES = {
 "gui.artefactos.state": "Estado", "gui.artefactos.active": "Activo", "gui.artefactos.inactive": "Inactivo",
 "gui.artefactos.corrupted": "Corrompido", "gui.artefactos.need_quest": "Completa la misión: %s",
 "quest.artefactos.header": "Misión", "quest.artefactos.objectives": "Objetivos",
 "quest.artefactos.completed": "Misión completada",
 "quest.artefactos.berserker.title": "El Camino del Berserker",
 "quest.artefactos.berserker.mansions": "Mansiones destruidas",
 "quest.artefactos.berserker.warden": "Warden derrotado",
 "quest.artefactos.corona.title": "Liberación del Kaos",
 "quest.artefactos.corona.raids": "Raids superadas en aldeas distintas",
 "message.artefactos.fire": "¡El fuego no te afecta por %ss!",
 "message.artefactos.immune": "¡Eres inmune al veneno y la debilidad por %ss!",
 "message.artefactos.instakill": "¡Instakill!",
 "message.artefactos.mansion": "Mansión destruida (%s/3)",
 "message.artefactos.village": "Raid superada en una aldea nueva (%s/2)",
 "advancement.artefactos.root.title": "Artefactos",
 "advancement.artefactos.root.desc": "Reúne el poder de los artefactos",
 "advancement.artefactos.berserker.title": "El Camino del Berserker",
 "advancement.artefactos.berserker.desc": "Completa el Camino del Berserker",
 "advancement.artefactos.corona.title": "Liberación del Kaos",
 "advancement.artefactos.corona.desc": "Libera y deshazte de la maldición de la Corona",
}
EXTRA_EN = {
 "gui.artefactos.state": "State", "gui.artefactos.active": "Active", "gui.artefactos.inactive": "Inactive",
 "gui.artefactos.corrupted": "Corrupted", "gui.artefactos.need_quest": "Complete the quest: %s",
 "quest.artefactos.header": "Quest", "quest.artefactos.objectives": "Objectives",
 "quest.artefactos.completed": "Quest completed",
 "quest.artefactos.berserker.title": "The Berserker's Path",
 "quest.artefactos.berserker.mansions": "Mansions destroyed",
 "quest.artefactos.berserker.warden": "Warden defeated",
 "quest.artefactos.corona.title": "Liberation of Chaos",
 "quest.artefactos.corona.raids": "Raids won in different villages",
 "message.artefactos.fire": "Fire can't hurt you for %ss!",
 "message.artefactos.immune": "You are immune to poison and weakness for %ss!",
 "message.artefactos.instakill": "Instakill!",
 "message.artefactos.mansion": "Mansion destroyed (%s/3)",
 "message.artefactos.village": "Raid won in a new village (%s/2)",
 "advancement.artefactos.root.title": "Artefactos",
 "advancement.artefactos.root.desc": "Gather the power of the artifacts",
 "advancement.artefactos.berserker.title": "The Berserker's Path",
 "advancement.artefactos.berserker.desc": "Complete the Berserker's Path",
 "advancement.artefactos.corona.title": "Liberation of Chaos",
 "advancement.artefactos.corona.desc": "Free yourself from the Crown's curse",
}

def darken(icon):
    import numpy as np
    a = np.array(icon.convert("RGBA")).astype(float)
    lum = 0.299 * a[..., 0] + 0.587 * a[..., 1] + 0.114 * a[..., 2]
    g = np.clip(lum * 0.13 + 4, 0, 255)
    a[..., 0], a[..., 1], a[..., 2] = g, g, g * 1.15
    return Image.fromarray(a.astype("uint8"), "RGBA")

ADV = os.path.join(RES, "data", MODID, "advancement"); os.makedirs(ADV, exist_ok=True)
def adv(name, icon, key, parent=None, frame="task", root=False):
    d = {"display": {"icon": {"id": icon}, "title": {"translate": f"advancement.{MODID}.{key}.title"},
                     "description": {"translate": f"advancement.{MODID}.{key}.desc"}, "frame": frame,
                     "show_toast": not root, "announce_to_chat": not root, "hidden": False},
         "criteria": {"done": {"trigger": "minecraft:tick" if root else "minecraft:impossible"}}}
    if root: d["display"]["background"] = "minecraft:textures/gui/advancements/backgrounds/adventure.png"
    if parent: d["parent"] = parent
    json.dump(d, open(os.path.join(ADV, name + ".json"), "w"), indent=2)
adv("root", f"{MODID}:fortuna_normal", "root", root=True)
adv("berserker", f"{MODID}:berserker_inmortal", "berserker", f"{MODID}:root", "challenge")
adv("corona", f"{MODID}:corona_inmortal", "corona", f"{MODID}:root", "challenge")

# ---------- cambios v3: tomos, Ojo del Tabu, logros, Primer Tomo ----------
TYPES += [
 ("tomosonico", "libros_07", "Tomo Sónico", "Sonic Tome",
  "Disminuye el disparo sónico del Warden en un %s%%", "Decreases the Warden's sonic boom by %s%%"),
 ("ojotabu", "guantes_16", "Ojo del Tabú", "Eye of the Taboo",
  "Probabilidad de que ningún efecto negativo te afecte: %s%%", "Chance that no negative effect affects you: %s%%"),
 ("tomoherrero", "libros_20", "Tomo del Herrero", "Blacksmith's Tome",
  "Ignora el %s%% de la durabilidad del objeto", "Ignores %s%% of item durability loss"),
 ("tomobestia", "libros_17", "Tomo de la Bestia", "Beast's Tome",
  "Cuando haces Parry al enemigo con el escudo infliges %s veces el daño recibido",
  "When you parry an enemy with a shield you deal %s times the damage received"),
 ("tomoberserker", "libros_14", "Tomo del Berserker", "Berserker's Tome",
  "Cuando estás en modo Iracundo aumenta tu defensa en %s%%", "While in Wrathful mode your defense increases by %s%%"),
]
LORE_ES.update({
 "tomosonico": "Sus páginas vibran con el eco de algo enorme que escucha en la oscuridad.",
 "ojotabu": "Un ojo que ve a través de toda maldición... si logras liberarlo de la suya.",
 "tomoherrero": "Anotaciones de un herrero que juraba que nada bien forjado debía romperse.",
 "tomobestia": "Sus páginas enseñan a esperar el golpe, y devolverlo multiplicado.",
 "tomoberserker": "Escrito en un estado que solo conocen quienes pelean al borde de la muerte.",
})
LORE_EN.update({
 "tomosonico": "Its pages hum with the echo of something huge listening in the dark.",
 "ojotabu": "An eye that sees through every curse... if you can free it from its own.",
 "tomoherrero": "Notes of a blacksmith who swore nothing well-forged should ever break.",
 "tomobestia": "Its pages teach you to wait for the blow, and return it multiplied.",
 "tomoberserker": "Written in a state known only to those who fight at death's door.",
})
for q in ("brujas", "bestia", "tomo_berserker"):
    pass
EXTRA_ES.update({
 "gui.artefactos.cursed": "Maldito",
 "quest.artefactos.brujas.title": "El Camino de las Brujas",
 "quest.artefactos.brujas.witches": "Brujas derrotadas",
 "quest.artefactos.brujas.raid": "Raid superada",
 "quest.artefactos.bestia.title": "El Camino de la Bestia",
 "quest.artefactos.bestia.pillagers": "Pillagers derrotados",
 "quest.artefactos.bestia.raid": "Raid superada",
 "quest.artefactos.tomo_berserker.title": "El Tomo del Berserker",
 "quest.artefactos.tomo_berserker.tome": "Primer Tomo del Berserker encontrado",
 "item.artefactos.primer_tomo_berserker": "Primer Tomo del Berserker",
 "tooltip.artefactos.primer_tomo_berserker": "Clic derecho para leer",
 "story.artefactos.primer_tomo.1": "Primer Tomo del Berserker\n\nCuentan que el primer Berserker no nació guerrero. Era un herrero de una aldea al borde del bosque oscuro, tan pacífico que jamás había levantado la voz.",
 "story.artefactos.primer_tomo.2": "Una noche, una mansión se alzó entre la niebla y de ella salió una horda que arrasó su aldea. Con un martillo y las manos desnudas resistió hasta que la sangre le cegó los ojos.",
 "story.artefactos.primer_tomo.3": "Y entonces ocurrió: cuanto más cerca estaba de caer, más fuerte golpeaba. Su ira no pidió permiso. Rompió muros, venció a la oscuridad y hasta el silencio de las profundidades le tuvo miedo.",
 "story.artefactos.primer_tomo.4": "Quien lea esto que lo sepa: el Berserker no busca la gloria. Busca el borde del abismo, porque solo allí despierta. Que estas páginas te guíen cuando tu vida penda de un hilo.",
})
EXTRA_EN.update({
 "gui.artefactos.cursed": "Cursed",
 "quest.artefactos.brujas.title": "The Path of the Witches",
 "quest.artefactos.brujas.witches": "Witches defeated",
 "quest.artefactos.brujas.raid": "Raid won",
 "quest.artefactos.bestia.title": "The Path of the Beast",
 "quest.artefactos.bestia.pillagers": "Pillagers defeated",
 "quest.artefactos.bestia.raid": "Raid won",
 "quest.artefactos.tomo_berserker.title": "The Berserker's Tome",
 "quest.artefactos.tomo_berserker.tome": "First Berserker's Tome found",
 "item.artefactos.primer_tomo_berserker": "First Berserker's Tome",
 "tooltip.artefactos.primer_tomo_berserker": "Right-click to read",
 "story.artefactos.primer_tomo.1": "First Berserker's Tome\n\nThey say the first Berserker was not born a warrior. He was a blacksmith from a village at the edge of the dark forest, so peaceful he had never raised his voice.",
 "story.artefactos.primer_tomo.2": "One night a mansion rose out of the fog and a horde poured out and razed his village. With a hammer and bare hands he held on until blood blinded his eyes.",
 "story.artefactos.primer_tomo.3": "And then it happened: the closer he was to falling, the harder he struck. His rage asked no permission. He broke walls, defeated the darkness, and even the silence of the deep feared him.",
 "story.artefactos.primer_tomo.4": "Let whoever reads this know: the Berserker does not seek glory. He seeks the edge of the abyss, because only there does he awaken. May these pages guide you when your life hangs by a thread.",
})

# --- logros: (id, icono, marco, titulo es, desc es, titulo en, desc en) ; "challenge" = morado ---
ADVS = [
 ("busqueda", "fortuna_normal", "task", "Comienza La Búsqueda", "Obtén tu primer artefacto", "The Search Begins", "Obtain your first artifact"),
 ("coleccionista", "copa_epico", "challenge", "El Coleccionista", "Colecciona 7 artefactos", "The Collector", "Collect 7 artifacts"),
 ("falsa_inmortalidad", "inmortalidad_inmortal", "challenge", "Falsa Inmortalidad", "Lamentablemente esto no te hace inmortal", "False Immortality", "Sadly, this doesn't make you immortal"),
 ("build", "parka_normal", "task", "Tu Primera Build", "Hiciste tu primera build", "Your First Build", "You made your first build"),
 ("divinidad", "fortuna_divino", "goal", "Acceso a la Divinidad", "Conseguiste tu primer artefacto Divino", "Access to Divinity", "You got your first Divine artifact"),
 ("heroe", "parka_legendario", "goal", "El Héroe", "Conseguiste tu primer artefacto Legendario", "The Hero", "You got your first Legendary artifact"),
 ("quest", "copa_normal", "challenge", "The Quest", "Completaste tu primera misión", "The Quest", "You completed your first quest"),
 ("invencible", "tomosonico_normal", "goal", "Casi Invencible", "Consigue el Tomo Sónico", "Almost Invincible", "Get the Sonic Tome"),
 ("brujas", "ojotabu_inmortal", "challenge", "El Ojo del Tabú Maldito", "Superaste la maldición de las brujas", "The Cursed Eye of the Taboo", "You overcame the witches' curse"),
 ("bestia", "tomobestia_inmortal", "challenge", "El Camino de la Bestia", "Superaste la maldición de los Pillagers", "The Path of the Beast", "You overcame the Pillagers' curse"),
 ("tomo_berserker", "tomoberserker_inmortal", "challenge", "El Berserker", "Consigue el Primer Tomo del Berserker", "The Berserker", "Get the First Berserker's Tome"),
]
for aid, icon, frame, tes, des, ten, den in ADVS:
    adv(aid, f"{MODID}:{icon}", aid, f"{MODID}:root", frame)
    EXTRA_ES[f"advancement.{MODID}.{aid}.title"] = tes; EXTRA_ES[f"advancement.{MODID}.{aid}.desc"] = des
    EXTRA_EN[f"advancement.{MODID}.{aid}.title"] = ten; EXTRA_EN[f"advancement.{MODID}.{aid}.desc"] = den

# --- mas slots de Curios (charm) para poder equipar varios artefactos ---
SLOTS = os.path.join(RES, "data", "curios", "curios", "slots"); os.makedirs(SLOTS, exist_ok=True)
json.dump({"size": 3, "icon": "curios:slot/empty_charm_slot"}, open(os.path.join(SLOTS, "charm.json"), "w"), indent=2)

es, en, ids = {}, {}, []
sheet = Image.new("RGBA", (48 * 7, 48 * len(TYPES)), (45, 45, 55, 255))
for r, (tid, icon, nes, nen, tes, ten) in enumerate(TYPES):
    base = Image.open(os.path.join(ICONS, icon + ".png")).convert("RGBA")
    es[f"artifact.{MODID}.{tid}"] = nes; en[f"artifact.{MODID}.{tid}"] = nen
    es[f"tooltip.{MODID}.{tid}"] = tes; en[f"tooltip.{MODID}.{tid}"] = ten
    es[f"lore.{MODID}.{tid}"] = LORE_ES[tid]; en[f"lore.{MODID}.{tid}"] = LORE_EN[tid]
    for ti, (rid, col, _, _) in enumerate(TIERS):
        name = f"{tid}_{rid}"; ids.append(name)
        img = compose(base, ti, col); img.save(os.path.join(TEX, name + ".png"))
        sheet.paste(img, (ti * 48, r * 48), img)
        model = {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{name}"}}
        if tid == "corona":   # version corrompida (negra) mientras la mision no este completa
            model["overrides"] = [{"predicate": {f"{MODID}:corrupt": 1}, "model": f"{MODID}:item/{name}_corrupt"}]
            compose(darken(base), ti, col).save(os.path.join(TEX, name + "_corrupt.png"))
            json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{name}_corrupt"}},
                      open(os.path.join(MOD, name + "_corrupt.json"), "w"), indent=2)
        with open(os.path.join(MOD, name + ".json"), "w") as f:
            json.dump(model, f, indent=2)
for rid, col, tes, ten in TIERS:
    es[f"tier.{MODID}.{rid}"] = tes; en[f"tier.{MODID}.{rid}"] = ten
for k in GUI_ES: es[f"gui.{MODID}.{k}"] = GUI_ES[k]; en[f"gui.{MODID}.{k}"] = GUI_EN[k]
es[f"itemGroup.{MODID}"] = en[f"itemGroup.{MODID}"] = "Artefactos"
es[f"message.{MODID}.immortal"] = "¡Eres inmortal por %ss!"; en[f"message.{MODID}.immortal"] = "You are immortal for %ss!"
es[f"message.{MODID}.rare_offer"] = "¡El aldeano te ofrece algo especial!"; en[f"message.{MODID}.rare_offer"] = "The villager offers you something special!"

# ---------- Primer Tomo del Berserker (item de historia) ----------
pt = compose(Image.open(os.path.join(ICONS, "libros_14.png")).convert("RGBA"), 4, "FFD700")
pt.save(os.path.join(TEX, "primer_tomo_berserker.png"))
json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/primer_tomo_berserker"}},
          open(os.path.join(MOD, "primer_tomo_berserker.json"), "w"), indent=2)
es.update(EXTRA_ES); en.update(EXTRA_EN)
for code, data in (("es_es", es), ("en_us", en)):
    with open(os.path.join(LANG, code + ".json"), "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
with open(os.path.join(TAGS, "charm.json"), "w") as f:
    json.dump({"replace": False, "values": [f"{MODID}:{n}" for n in ids]}, f, indent=2)
sheet.save(os.path.join(ROOT, "preview_artefactos.png"))
print("OK", len(ids), "items")
