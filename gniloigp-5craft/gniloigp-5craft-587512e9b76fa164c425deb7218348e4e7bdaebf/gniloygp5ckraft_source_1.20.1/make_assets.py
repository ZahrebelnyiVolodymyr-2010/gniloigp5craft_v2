import zlib, struct, json, os, wave, math, random

def save_png(path, grid):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    h, w = len(grid), len(grid[0])
    raw = b"".join(b"\x00" + b"".join(bytes(c) for c in r) for r in grid)
    ck = lambda t, d: struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    open(path, "wb").write(b"\x89PNG\r\n\x1a\n" + ck(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) + ck(b"IDAT", zlib.compress(raw)) + ck(b"IEND", b""))

def make_model(name, tex):
    p = f"src/main/resources/assets/gniloygp5ckraft/models/item/{name}.json"
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "w").write(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"gniloygp5ckraft:item/{tex}"}}))

os.makedirs("src/main/resources/assets/gniloygp5ckraft/sounds", exist_ok=True)
sr, dur, lp, smp = 44100, 0.55, 0.0, []
random.seed(42)
for i in range(int(sr * dur)):
    t = i / sr
    env = math.sin(min(1.0, t / 0.35) * math.pi) ** 1.5 if int(t * 100) in range(35) else 0.0
    freq = 115.0 + 95.0 * (t / 0.35) + 18.0 * math.sin(2 * math.pi * 24.0 * t)
    lp = lp + 0.14 * ((random.random() * 2.0 - 1.0) - lp)
    snap = ((math.sin(2 * math.pi * (165.0 * math.exp(-(t - 0.3) * 12.0) + 55.0) * (t - 0.3)) * 0.85 + lp * 0.45) * math.exp(-(t - 0.3) * 28.0)) if int(t * 100) in range(30, 60) else 0.0
    val = max(-0.95, min(0.95, (math.sin(2 * math.pi * freq * t) * 0.55 * 0.65 + lp * 0.55) * env + snap))
    smp.append(int(val * 32767))

with wave.open("mask_temp.wav", "w") as wf:
    wf.setnchannels(1)
    wf.setsampwidth(2)
    wf.setframerate(sr)
    wf.writeframes(struct.pack("<" + "h" * len(smp), *smp))

open("src/main/resources/assets/gniloygp5ckraft/sounds.json", "w").write(json.dumps({"mask_equip": {"sounds": ["gniloygp5ckraft:mask_equip"]}}))
T=(0,0,0,0); OG=(76,96,56,255); OD=(56,72,40,255); BK=(30,32,30,255); ST=(155,155,150,255)
def ozk_px(x, y):
    if (y in range(10, 15) and x in range(9, 15)) or (y in range(10, 15) and x in range(41, 47)):
        return T
    if (y in (9, 15) and x in range(8, 16)) or (y in range(9, 16) and x in (8, 15)) or (y in (9, 15) and x in range(40, 48)) or (y in range(9, 16) and x in (40, 47)):
        return BK
    if x == 22:
        return BK
    if x == 23 and y % 3 == 0:
        return ST
    if y in range(26, 32) and x in range(16):
        return BK
    return OD if (x + y) % 5 == 0 else OG

o1 = [[ozk_px(x, y) for x in range(64)] for y in range(32)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/ozk_layer_1.png", o1)
o2 = [[OD if (x+y)%4==0 else OG for x in range(64)] for y in range(32)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/ozk_layer_2.png", o2)

hd = [[T if y in (0,1,15) or x in range(0, 4 if y in range(4) else (2 if y in range(12,16) else 3)) or x in range((12 if y in range(4) else (14 if y in range(12,16) else 13)), 16) or (y in range(4,10) and x in range(5,11)) else (BK if x in ((4 if y in range(4) else (2 if y in range(12,16) else 3)),(11 if y in range(4) else (13 if y in range(12,16) else 12))) or y in (2,14) or (y in (4,9) and x in range(5,11)) or (y in (4,10) and x in (5,10)) else OG) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/ozk_hood.png", hd)
make_model("ozk_hood", "ozk_hood")

ct = [[T if y in (0,1,15) or x in range(0, 2 if y in range(6) else 4) or x in range((14 if y in range(6) else 12), 16) else (BK if x in ((2 if y in range(6) else 4),(13 if y in range(6) else 11),7) or y in (2,14) else (ST if x==8 and y%3==0 else OG)) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/ozk_coat.png", ct)
make_model("ozk_coat", "ozk_coat")

pn = [[T if y in (0,1,15) or x in (0,1,2,3,12,13,14,15) or (y in range(8,16) and x in (7,8)) else (BK if x in (4,11) or y in (2,14) or (y in range(8,16) and x in (6,9)) else OG) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/ozk_pants.png", pn)
make_model("ozk_pants", "ozk_pants")

bt = [[T if y in (0,1,2,3,15) or x in (0,1,2,13,14,15) or (x in (7,8) and y in range(12)) else (BK if y in range(11,16) or x in (3,12) or y==4 else (ST if y in (6,9) else OG)) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/ozk_boots.png", bt)
make_model("ozk_boots", "ozk_boots")

B=(30,35,32,255); PL=(18,18,22,255); TH=(145,150,155,255)
def make_can(n, h, m, l, s, sk):
    g = [[B if (y in (1,2,3) and x in (6,9)) else (TH if (y in (2,3) and x in (7,8)) else (PL if (s and y in (13,14) and x in range(5,11)) else (T if y in (0,1,2,3,13,14,15) or x in (0,1,2,13,14,15) else (B if x in (3,12) or y in (4,12) else ((230,232,235,255) if (sk and (x+y)%2==0) else ((195,200,205,255) if sk else (h if x in (4,5) else (l if x in (10,11) else m)))))))) for x in range(16)] for y in range(16)]
    save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/item/{n}.png", g)

make_can("filter_fpk_sealed", (105,135,85,255), (74,98,58,255), (50,68,38,255), True, False)
make_can("filter_fpk_open", (105,135,85,255), (74,98,58,255), (50,68,38,255), False, False)
make_can("filter_eo18k_sealed", (125,235,230,255), (80,205,200,255), (50,165,160,255), True, False)
make_can("filter_eo18k_open", (125,235,230,255), (80,205,200,255), (50,165,160,255), False, False)
make_can("filter_fpk_sock_sealed", (105,135,85,255), (74,98,58,255), (50,68,38,255), True, True)
make_can("filter_fpk_sock_open", (105,135,85,255), (74,98,58,255), (50,68,38,255), False, True)
make_can("filter_eo18k_sock_sealed", (125,235,230,255), (80,205,200,255), (50,165,160,255), True, True)
make_can("filter_eo18k_sock_open", (125,235,230,255), (80,205,200,255), (50,165,160,255), False, True)
[open(f"src/main/resources/assets/gniloygp5ckraft/models/item/{f}.json", "w").write(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"gniloygp5ckraft:item/{f}_sealed"}, "overrides": [{"predicate": {"gniloygp5ckraft:unsealed": 1.0}, "model": f"gniloygp5ckraft:item/{f}_open"}]})) for f in ("filter_fpk", "filter_eo18k", "filter_fpk_sock", "filter_eo18k_sock")]
[make_model(f"{f}_open", f"{f}_open") for f in ("filter_fpk", "filter_eo18k", "filter_fpk_sock", "filter_eo18k_sock")]

YM=(206,192,118,255); YD=(175,162,92,255); RB=(24,25,28,255); RG=(62,65,70,255)
def pbf_px(x, y):
    d = ((x - 7.5) / 6.5)**2 + ((y - 7.5) / 4.2)**2
    if int(d * 100) in range(106, 500): return T
    if int(d * 100) in range(73, 106): return RB
    cd = int(((x - 7.5)**2 + (y - 7.5)**2) * 10)
    if cd in range(23): return RG if (x in (7, 8) and y in (7, 8)) else RB
    if cd in range(56): return RB
    return YM if (x + y) % 2 == 0 else YD

save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/filter_pbf.png", [[pbf_px(x, y) for x in range(16)] for y in range(16)])
make_model("filter_pbf", "filter_pbf")

sk = [[T if y in (0,1,2,3,4,14,15) or x in (0,1,2,13,14,15) else (B if x in (3,12) or y==13 else ((238,240,242,255) if (x+y)%2==0 else (195,200,206,255))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/filter_sock.png", sk)
make_model("filter_sock", "filter_sock")

VB=(45,45,50,255)
def make_vial(n, ch, cm, bh, bl):
    g = [[VB if (y in (0,5,15) and x in range(6,10)) or (y in range(1,15) and x in (5,10)) else (ch if y in range(1,5) and x==6 else (cm if y in range(1,5) and x in range(7,10) else (bl if y in range(6,15) and x==9 else (bh if y in range(6,15) and x in range(6,9) else T)))) for x in range(16)] for y in range(16)]
    save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/item/{n}.png", g)
    make_model(n, n)

[make_vial(n, c1, c2, b1, b2) for n, c1, c2, b1, b2 in [("tarenchik",(245,90,100,255),(200,35,45,255),(240,240,245,255),(195,195,205,255)),("cystamine",(255,155,205,255),(235,95,165,255),(250,210,230,255),(215,175,195,255)),("etaperazine",(110,195,255,255),(45,135,220,255),(240,245,250,255),(190,200,215,255)),("sulfadimethoxine",(250,250,255,255),(215,215,225,255),(245,245,250,255),(195,195,210,255)),("tetracycline",(235,235,240,255),(195,195,205,255),(245,245,250,255),(190,190,205,255)),("potassium_iodide",(255,180,100,255),(225,130,50,255),(245,245,250,255),(195,195,205,255))]]

SW=(245,245,250,255); SS=(195,200,210,255); SN=(160,175,190,255)
sg = [[VB if (y in range(1,5) and x in (7,8)) or (y in (5,14) and x in range(6,10)) or (y in range(6,14) and x in (5,10)) else (SN if y in range(2,5) and x==8 else (SW if y in range(6,14) and x in (6,7) else (SS if y in range(6,14) and x in (8,9) else T))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/syringe_tube.png", sg)
make_model("syringe_tube", "syringe_tube")

C=(160,120,80,255); G=(210,230,240,255)
[(save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/item/{n}.png", [[C if y==2 and x in range(7,9) else (G if y in (3,4) and x in range(6,10) else (T if y in (0,1,2,3,4,14,15) or x in range(0, 8-(3 if y in (5,13) else 4)) or x in range(8+(3 if y in (5,13) else 4), 16) else (VB if x in (8-(3 if y in (5,13) else 4),7+(3 if y in (5,13) else 4)) or y==13 else (h if x in (5,6) else (l if x in (9,10) else m))))) for x in range(16)] for y in range(16)]), make_model(n, n)) for n, h, m, l in [("gas_grenade_green",(110,235,90,255),(55,190,45,255),(30,135,25,255)),("gas_grenade_yellow",(255,235,95,255),(235,195,40,255),(185,145,20,255)),("gas_grenade_purple",(205,110,255,255),(155,55,220,255),(105,30,165,255)),("gas_grenade_white",(245,248,252,255),(210,215,225,255),(170,175,185,255))]]

make_model("ai2_medkit_full", "ai2_medkit"); make_model("ai2_medkit", "ai2_medkit")

K=(55,52,48,255); WH=(232,228,218,255); SH=(195,190,180,255); EY=(25,25,28,255); GD=(205,175,95,255); BN=(125,90,50,255); GR=(74,98,58,255); SV=(180,185,190,255)
sh=[[T,T,T,T,T,K,K,K,K,K,K,T,T,T,T,T],[T,T,T,T,K,WH,WH,WH,WH,SH,SH,K,T,T,T,T],[T,T,T,K,WH,WH,WH,WH,WH,SH,SH,SH,K,T,T,T],[T,T,T,K,WH,WH,WH,WH,WH,SH,SH,SH,K,T,T,T],[T,T,K,SH,WH,EY,EY,WH,EY,EY,SH,SH,SH,K,T,T],[T,T,K,SH,WH,EY,EY,WH,EY,EY,SH,SH,SH,K,T,T],[T,T,T,K,SH,WH,WH,WH,WH,SH,SH,K,T,T,T,T],[T,T,T,T,K,SH,WH,WH,WH,SH,K,T,T,T,T,T],[T,T,T,T,K,SH,GD,GD,GD,SH,K,T,T,T,T,T],[T,T,T,T,T,K,GD,GD,GD,K,T,T,T,T,T,T],[T,T,T,T,T,K,GD,GD,GD,K,T,T,T,T,T,T],[T,T,T,T,T,T,K,BN,K,T,T,T,T,T,T,T],[T,T,T,T,T,T,K,BN,K,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,K,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T]]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/shms_white.png", sh); make_model("shms_white", "shms_white")

pm=[[T,T,T,T,K,K,K,K,K,K,T,T,T,T,T,T],[T,T,T,K,WH,WH,WH,WH,SH,K,T,T,T,T,T,T],[T,T,K,WH,WH,WH,WH,WH,SH,SH,K,T,T,T,T,T],[T,T,K,WH,EY,EY,WH,EY,EY,SH,K,T,T,T,T,T],[T,T,K,WH,EY,EY,WH,EY,EY,SH,K,T,T,T,T,T],[T,T,K,WH,WH,WH,WH,WH,SH,K,K,K,T,T,T,T],[T,T,T,K,WH,SV,SV,SV,SH,K,GR,GR,K,T,T,T],[T,T,T,K,WH,SV,K,SV,SH,K,GR,GR,GR,K,T,T],[T,T,T,K,WH,SV,SV,SV,SH,K,GR,GR,GR,K,T,T],[T,T,T,T,K,WH,WH,WH,K,K,GR,GR,K,T,T,T],[T,T,T,T,T,K,SH,K,T,T,K,K,T,T,T,T],[T,T,T,T,T,T,K,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T]]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/pmg_nerekhta.png", pm); make_model("pmg_nerekhta", "pmg_nerekhta")

O=(28,36,24,255);G=(74,98,58,255);L=(98,125,78,255);D=(52,70,40,255);R=(35,38,35,255);E=(145,175,185,255);S2=(65,58,48,255)
gp=[[T,T,T,T,O,O,O,O,O,O,O,O,T,T,T,T],[T,T,T,O,L,L,G,G,G,G,D,D,O,T,T,T],[T,T,S2,O,L,G,G,G,G,G,G,D,O,S2,T,T],[T,S2,O,G,R,R,R,G,G,R,R,R,G,O,S2,T],[T,T,O,G,R,E,E,R,R,E,E,R,G,O,T,T],[T,T,O,G,R,E,E,R,R,E,E,R,G,O,T,T],[T,S2,O,G,R,R,R,G,G,R,R,R,G,O,S2,T],[T,T,O,G,G,G,G,D,D,G,G,G,G,O,T,T],[T,T,T,O,G,G,D,O,O,D,G,G,O,T,T,T],[T,T,T,T,O,D,O,R,R,O,D,O,T,T,T,T],[T,T,T,T,T,O,R,R,R,R,O,T,T,T,T,T],[T,T,T,T,T,T,O,G,D,O,T,T,T,T,T,T],[T,T,T,T,T,T,O,R,R,O,T,T,T,T,T,T],[T,T,T,T,T,T,T,O,G,D,O,T,T,T,T,T],[T,T,T,T,T,T,T,O,R,R,O,T,T,T,T,T],[T,T,T,T,T,T,T,T,O,O,T,T,T,T,T,T]]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/gp4u.png", gp); make_model("gp4u", "gp4u")

BR=(130,55,10,255);OR=(245,130,32,255);LI=(255,165,70,255);DA=(205,95,18,255);CR=(255,215,150,255)
ai=[[T,T,BR,BR,BR,BR,BR,BR,BR,BR,BR,BR,BR,BR,T,T],[T,BR,LI,LI,LI,LI,LI,LI,LI,LI,LI,LI,LI,OR,BR,T],[T,BR,LI,OR,OR,OR,OR,CR,CR,OR,OR,OR,OR,DA,BR,T],[T,BR,LI,OR,OR,OR,CR,CR,CR,CR,OR,OR,OR,DA,BR,T],[T,BR,LI,OR,OR,OR,OR,CR,CR,OR,OR,OR,OR,DA,BR,T],[T,BR,LI,OR,OR,OR,OR,OR,OR,OR,OR,OR,OR,DA,BR,T],[T,BR,LI,OR,DA,DA,DA,DA,DA,DA,DA,DA,OR,DA,BR,T],[T,BR,LI,OR,OR,OR,OR,OR,OR,OR,OR,OR,OR,DA,BR,T],[T,BR,LI,OR,DA,DA,DA,DA,DA,DA,DA,DA,OR,DA,BR,T],[T,BR,LI,OR,OR,OR,OR,OR,OR,OR,OR,OR,OR,DA,BR,T],[T,BR,LI,OR,DA,DA,DA,DA,DA,DA,DA,DA,OR,DA,BR,T],[T,BR,LI,OR,OR,OR,OR,OR,OR,OR,OR,OR,OR,DA,BR,T],[T,BR,LI,OR,DA,DA,DA,DA,DA,DA,DA,DA,OR,DA,BR,T],[T,BR,LI,OR,OR,OR,OR,OR,OR,OR,OR,OR,OR,DA,BR,T],[T,BR,DA,DA,DA,DA,DA,DA,DA,DA,DA,DA,DA,DA,BR,T],[T,T,BR,BR,BR,BR,BR,BR,BR,BR,BR,BR,BR,BR,T,T]]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/ai2_medkit.png", ai)

os.makedirs("src/main/resources/data/gniloygp5ckraft/recipes", exist_ok=True)
[open(f"src/main/resources/data/gniloygp5ckraft/recipes/{m}_ozk.json", "w").write(json.dumps({"type": "minecraft:crafting_shapeless", "ingredients": [{"item": f"gniloygp5ckraft:{m}"}, {"item": "gniloygp5ckraft:ozk_hood"}], "result": {"item": f"gniloygp5ckraft:{m}_ozk"}})) for m in ("pbf_hamster","gp5","pbf_hamster_2","gp4u","shms_white","pmg_nerekhta")]
[open(f"src/main/resources/assets/gniloygp5ckraft/models/item/{m}_ozk.json", "w").write(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "gniloygp5ckraft:item/ozk_hood", "layer1": f"gniloygp5ckraft:item/{t}"}})) for m, t in [("pbf_hamster","pbf_hamster"),("gp5","gp5"),("pbf_hamster_2","pbf_hamster_2"),("gp4u","gp4u"),("shms_white","shms_white"),("pmg_nerekhta","pmg_nerekhta")]]
[open(f"src/main/resources/data/gniloygp5ckraft/recipes/{f}_sock.json", "w").write(json.dumps({"type": "minecraft:crafting_shapeless", "ingredients": [{"item": f"gniloygp5ckraft:{f}"}, {"item": "gniloygp5ckraft:filter_sock"}], "result": {"item": f"gniloygp5ckraft:{f}_sock"}})) for f in ("filter_fpk", "filter_eo18k")]

os.makedirs("src/main/resources/assets/gniloygp5ckraft/blockstates", exist_ok=True)
os.makedirs("src/main/resources/assets/gniloygp5ckraft/models/block", exist_ok=True)
os.makedirs("src/main/resources/data/gniloygp5ckraft/loot_tables/blocks", exist_ok=True)
UG=(55,235,75,255); UL=(155,255,165,255); UD=(25,145,40,255); UB=(15,45,20,255)
ur = [[UB if (abs(x-7)+abs(y-7)==5) else (UL if (abs(x-7)+abs(y-7) in range(5) and x in range(8) and y in range(8)) else (UD if (abs(x-7)+abs(y-7) in range(5) and x in range(8,16) and y in range(8,16)) else (UG if abs(x-7)+abs(y-7) in range(5) else T))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/uranium.png", ur); make_model("uranium", "uranium")

spots = {(3,3),(4,3),(3,4),(11,2),(12,2),(12,3),(6,7),(7,7),(7,8),(2,11),(3,11),(3,12),(11,11),(12,11),(11,12),(13,12)}
hi_spots = {(3,3),(11,2),(6,7),(2,11),(11,11)}
uo = [[UL if (x,y) in hi_spots else (UG if (x,y) in spots else ((140,140,140,255) if (x*3+y*5)%7==0 else ((102,102,102,255) if (x+y)%3==0 else (122,122,122,255)))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/block/uranium_ore.png", uo)
eu = [[(25,28,25,255) if (x in (0,15) or y in (0,15) or ((x in (1,14) or y in (1,14)) and (x+y)%4 in (0,1))) else ((235,215,45,255) if (x in (1,14) or y in (1,14)) else (UL if (x in range(4,12) and y in range(4,12) and (x+y)%2==0) else UG)) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/block/enriched_uranium_block.png", eu)
[(open(f"src/main/resources/assets/gniloygp5ckraft/blockstates/{b}.json", "w").write(json.dumps({"variants": {"": {"model": f"gniloygp5ckraft:block/{b}"}}})), open(f"src/main/resources/assets/gniloygp5ckraft/models/block/{b}.json", "w").write(json.dumps({"parent": "minecraft:block/cube_all", "textures": {"all": f"gniloygp5ckraft:block/{b}"}})), open(f"src/main/resources/assets/gniloygp5ckraft/models/item/{b}.json", "w").write(json.dumps({"parent": f"gniloygp5ckraft:block/{b}"}))) for b in ("uranium_ore", "enriched_uranium_block")]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/block/invisible_gas.png", [[T for _ in range(16)] for _ in range(16)])
[(open(f"src/main/resources/assets/gniloygp5ckraft/blockstates/{gb}.json", "w").write(json.dumps({"variants": {"": {"model": f"gniloygp5ckraft:block/{gb}"}}})), open(f"src/main/resources/assets/gniloygp5ckraft/models/block/{gb}.json", "w").write(json.dumps({"render_type": "minecraft:cutout", "textures": {"particle": "gniloygp5ckraft:block/invisible_gas"}})), save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/item/{gb}.png", [[VB if (x in (4, 11) and y in range(4, 12)) or (y in (4, 11) and x in range(4, 12)) else (col if (x in range(5, 11) and y in range(5, 11)) else T) for x in range(16)] for y in range(16)]), make_model(gb, gb)) for gb, col in [("invisible_gas_chlorine", (85,225,75,255)), ("invisible_gas_tear", (245,220,65,255)), ("invisible_gas_sarin", (195,85,245,255))]]
open("src/main/resources/data/gniloygp5ckraft/loot_tables/blocks/uranium_ore.json", "w").write(json.dumps({"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "gniloygp5ckraft:uranium"}]}]}))
open("src/main/resources/data/gniloygp5ckraft/loot_tables/blocks/enriched_uranium_block.json", "w").write(json.dumps({"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "gniloygp5ckraft:enriched_uranium_block"}]}]}))
open("src/main/resources/data/gniloygp5ckraft/recipes/enriched_uranium_block.json", "w").write(json.dumps({"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "gniloygp5ckraft:uranium"}, {"item": "minecraft:redstone"}], "result": {"item": "gniloygp5ckraft:enriched_uranium_block"}}))
[save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/mob_effect/{ef}.png", [[VB if (x in (0,17) or y in (0,17)) else (fg if ((x in (7,8,9) and y in (7,8,9)) or (y in (4,5) and x in range(5,13)) or (y in (12,13) and x in (4,5,6,11,12,13))) else bg) for x in range(18)] for y in range(18)]) for ef, bg, fg in [("gas_poisoning", (45,120,40,255), (140,255,120,255)), ("radiation", (235,205,35,255), (25,25,25,255)), ("radiation_sickness", (195,45,35,255), (255,230,75,255))]]
[(save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/item/{nm}.png", [[sc if (y==1 and x in range(5,11)) or (y in range(2,5) and x in (4,11)) else (VB if (y in range(4,15) and x in (3,12)) or (x in range(3,13) and y in (4,14)) else (bc if (y==8 and ((two and x in (5,10)) or ((not two) and x in (7,8)))) else (fc if (y in range(5,9) and x in range(4,12)) else (mc if (y in range(9,14) and x in range(4,12)) else T)))) for x in range(16)] for y in range(16)]), make_model(nm, nm)) for nm, mc, fc, bc, two, sc in [("bag_gp4u",(162,151,130,255),(181,170,148,255),(242,240,235,255),False,(140,130,110,255)),("bag_gp5",(123,107,56,255),(140,123,68,255),(25,25,28,255),True,(110,95,48,255)),("bag_nerekhta",(78,99,64,255),(93,117,77,255),(225,228,232,255),True,(145,125,65,255)),("bag_shms",(150,135,84,255),(168,152,98,255),(20,20,22,255),False,(135,120,72,255)),("bag_pbf",(107,119,82,255),(123,136,96,255),(225,228,232,255),True,(165,140,70,255))]]
[save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/models/armor/bag_{i}_layer_1.png", [[sc if (y in range(20,32) and x in range(16,40) and (x-16) in (y-20,y-19,39-y,38-y)) else (VB if (y in range(25,32) and x in range(28,33) and (x in (28,32) or y in (25,31))) else (mc if (y in range(25,32) and x in range(28,33)) else T)) for x in range(64)] for y in range(32)]) for i, mc, sc in [(0,(162,151,130,255),(140,130,110,255)),(1,(123,107,56,255),(110,95,48,255)),(2,(78,99,64,255),(145,125,65,255)),(3,(150,135,84,255),(135,120,72,255)),(4,(107,119,82,255),(165,140,70,255))]]
sp_ic = [[VB if (y in (2,13) and x in (7,8)) or (y in range(3,13) and x in (6,9)) else ((220,225,232,255) if (y in range(3,6) and x in (7,8)) else ((195,165,95,255) if (y in range(6,13) and x in (7,8)) else T)) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/soap_pencil.png", sp_ic); make_model("soap_pencil", "soap_pencil")
npn_ic = [[VB if ((x in (4,11) and y in range(4,12)) or (y in (4,11) and x in range(4,12))) else ((155,165,175,255) if (x in range(5,11) and y in range(5,11) and (x+y)%2==0) else ((120,130,140,255) if (x in range(5,11) and y in range(5,11)) else T)) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/npn_box.png", npn_ic); make_model("npn_box", "npn_box")
WD1=(224,195,142,255); WD2=(204,173,120,255); WD3=(182,150,98,255); ST1=(92,108,118,255); ST2=(125,142,152,255)
cw = [[ST2 if (x in range(6,10) and y in range(16,32)) else (ST1 if (x in (5,10) and y in range(16,32)) else (WD3 if y in (0,7,15,23,31) else (WD2 if (x+y)%5==0 else WD1))) for x in range(32)] for y in range(32)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/block/crate_wood.png", cw)
cp = [[(212,190,136,255) if (x in (0,15) or y in (0,15)) else ((236,218,168,255) if (x+y)%2==0 else (226,206,154,255)) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/block/crate_parchment.png", cp)
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/parchment_paper.png", cp)
make_model("parchment_paper", "parchment_paper")
[(save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/item/{mn}.png", [[T if (x in (0,1,14,15) or y in (0,15)) else (VB if (x in (2,13) or y in (1,14)) else ((165,205,220,255) if (y in (6,7) and x in (6,9)) else ((205,190,115,255) if (mt==0 and y in (8,9) and x in (4,11)) else ((74,98,58,255) if ((mt==4 and y in (8,9,10) and x in (10,11)) or (mt not in (0,4) and y==11 and x in (7,8))) else (mc if (y in range(4,12) and x in range(5,11)) else cov))))) for x in range(16)] for y in range(16)]), make_model(mn, mn)) for mn, cov, mc, mt in [("manual_pbf",(176,192,154,255),(42,44,46,255),0),("manual_gp5",(238,226,196,255),(165,162,155,255),1),("manual_gp4u",(215,212,202,255),(74,98,58,255),2),("manual_shms",(232,216,172,255),(226,222,212,255),3),("manual_nerekhta",(185,222,218,255),(226,222,212,255),4)]]
cr_ic = [[T if y in (0,1,2,14,15) or x in (0,15) else (VB if (x in (1,14) or y in (3,7,13)) else (ST1 if (x in (4,5,10,11) and y in range(4,12)) else (WD2 if y in range(4,7) else WD1))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/crate_icon.png", cr_ic)
[(open(f"src/main/resources/assets/gniloygp5ckraft/blockstates/{cb}.json", "w").write(json.dumps({"variants": {"": {"model": f"gniloygp5ckraft:block/{cb}"}}})), open(f"src/main/resources/assets/gniloygp5ckraft/models/block/{cb}.json", "w").write(json.dumps({"textures": {"particle": "gniloygp5ckraft:block/crate_wood"}})), make_model(cb, "crate_icon")) for cb in ("crate_empty","crate_pbf","crate_gp5","crate_pbf2","crate_gp4u","crate_shms","crate_nerekhta","crate_rp6")]
ss_tex = [[(235,190,155,255) if (y in range(8) and x in range(32)) else ((28,26,24,255) if (y in range(2) and x in range(32)) else ((25,25,28,255) if (y==2 and x in range(32,46)) else ((38,82,38,255) if y in range(16,34) else ((26,32,28,255) if y in range(34,46) else (235,190,155,255))))) for x in range(64)] for y in range(64)]
for y in range(3, 6):
    for x in (9, 10, 11): ss_tex[y][x] = (255,255,255,255)
ss_tex[4][10] = (45,95,180,255)
for y in range(3, 5):
    for x in (13, 14): ss_tex[y][x] = (255,255,255,255)
ss_tex[4][13] = (45,95,180,255)
for y in range(18, 22):
    for x in range(25, 34):
        if (x + y) % 2 == 0: ss_tex[y][x] = (245,215,40,255)
for y in range(19, 22):
    for x in range(41, 48):
        if (x + y) % 2 == 0: ss_tex[y][x] = (245,215,40,255)
save_png("src/main/resources/assets/gniloygp5ckraft/textures/entity/super_sus.png", ss_tex)
open("src/main/resources/assets/gniloygp5ckraft/models/item/super_sus_spawn_egg.json", "w").write(json.dumps({"parent": "minecraft:item/template_spawn_egg"}))
_T=(0,0,0,0); _K=(22,24,28,255); _R=(38,41,46,255); _S2=(68,73,82,255); _E=(155,215,235,255); _SV=(165,172,180,255); _GR=(45,205,75,255); _YM=(226,198,112,255); _YD=(188,162,86,255)
kr_ic = [[_T,_T,_T,_T,_K,_K,_K,_K,_K,_K,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_K,_R,_R,_R,_R,_R,_R,_K,_T,_T,_T,_T,_T],[_T,_T,_K,_R,_R,_R,_R,_R,_R,_R,_R,_K,_T,_T,_T,_T],[_T,_T,_K,_R,_S2,_S2,_R,_R,_S2,_S2,_R,_K,_T,_T,_T,_T],[_T,_T,_K,_S2,_E,_E,_S2,_S2,_E,_E,_S2,_K,_T,_T,_T,_T],[_T,_K,_K,_S2,_E,_E,_E,_S2,_E,_E,_S2,_K,_T,_T,_T,_T],[_T,_K,_YM,_K,_S2,_S2,_R,_R,_S2,_S2,_K,_T,_T,_T,_T,_T],[_T,_K,_YM,_YD,_K,_R,_SV,_SV,_R,_K,_T,_T,_T,_T,_T,_T],[_T,_K,_YM,_YD,_K,_R,_SV,_SV,_R,_K,_T,_T,_T,_T,_T,_T],[_T,_K,_YM,_YD,_K,_R,_GR,_GR,_R,_K,_T,_T,_T,_T,_T,_T],[_T,_T,_K,_K,_R,_R,_K,_K,_R,_K,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_K,_K,_T,_T,_K,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T]]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/kremniy_2bl.png", kr_ic)
make_model("kremniy_2bl", "kremniy_2bl")
open("src/main/resources/data/gniloygp5ckraft/recipes/kremniy_2bl_ozk.json", "w").write(json.dumps({"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "gniloygp5ckraft:kremniy_2bl"}, {"item": "gniloygp5ckraft:ozk_hood"}], "result": {"item": "gniloygp5ckraft:kremniy_2bl_ozk"}}))
open("src/main/resources/assets/gniloygp5ckraft/models/item/kremniy_2bl_ozk.json", "w").write(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "gniloygp5ckraft:item/ozk_hood", "layer1": "gniloygp5ckraft:item/kremniy_2bl"}}))
[save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/models/armor/{fn}", [[((226,198,112,255) if "kremniy" in fn else (80,205,200,255)) if (y in range(36,48) and x in range(48,64)) else ((74,98,58,255) if (y in range(42,54) and x in range(20,48)) else (vc if (y in range(36,42) and x in range(28,48)) else (gc if (y in range(20,30) and x in range(40,56)) else (rc if (y in range(36,44) and x in range(12,28)) else ((16,18,22,255) if (y in range(36,48) and x in range(12)) else bc))))) for x in range(64)] for y in range(64)]) for fn, bc, rc, gc, vc in [("pbf_hamster_layer_1.png",(226,222,212,255),(150,156,164,255),(155,210,225,210),(150,156,164,255)),("pbf_hamster_2_layer_1.png",(36,38,42,255),(72,76,82,255),(155,210,225,210),(72,76,82,255)),("gp5_layer_1.png",(175,172,164,255),(95,98,102,255),(165,215,230,210),(95,98,102,255)),("gp4u_layer_1.png",(74,98,58,255),(42,46,42,255),(155,205,220,210),(74,98,58,255)),("shms_white_layer_1.png",(226,222,212,255),(195,168,92,255),(155,205,220,210),(195,168,92,255)),("pmg_nerekhta_layer_1.png",(226,222,212,255),(150,156,164,255),(155,210,225,210),(150,156,164,255)),("kremniy_2bl_layer_1.png",(34,37,42,255),(145,152,160,255),(175,230,250,200),(45,215,78,255))]]
fk_ic = [[_T if (y in range(3) or y in range(13,16) or x in range(2) or x in range(14,16) or (abs(x-7)+abs(y-7) > 7)) else (_K if (abs(x-7)+abs(y-7) == 7 or y in (3,12) or x in (2,13)) else (_YM if (x+y)%2==0 else _YD)) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/filter_kremniy.png", fk_ic)
make_model("filter_kremniy", "filter_kremniy")
rp_ic = [[_T if (y in (0,15) or x in range(4) or x in range(12,16)) else ((238,240,245,255) if (y in (1,2) and x in range(6,10)) else (_K if (y in (1,2,3,14) and x in (5,10)) or y in (3,14) or x in (4,11) else ((192,162,72,255) if y in (5,8,11) else ((232,198,95,255) if x in (5,6) else (212,178,80,255))))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/rp6_cartridge.png", rp_ic)
make_model("rp6_cartridge", "rp6_cartridge")
bk_ic = [[(155,162,170,255) if ((y==1 and x in range(5,11)) or (y in range(2,5) and x in (4,11))) else ((35,38,42,255) if (y in range(4,15) and x in (3,12)) or (x in range(3,13) and y in (4,14)) else ((215,175,55,255) if (y==8 and x in (5,6)) else ((195,202,210,255) if (x==11 and y in range(5,14)) else ((48,52,60,255) if (y in range(5,9) and x in range(4,11)) else ((34,38,44,255) if (y in range(9,14) and x in range(4,11)) else _T))))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/bag_kremniy.png", bk_ic)
make_model("bag_kremniy", "bag_kremniy")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/bag_5_layer_1.png", [[(140,145,152,255) if (y in range(20,32) and x in range(16,40) and (x-16) in (y-20,y-19,39-y,38-y)) else ((35,38,42,255) if (y in range(25,32) and x in range(28,33) and (x in (28,32) or y in (25,31))) else ((34,38,44,255) if (y in range(25,32) and x in range(28,33)) else _T)) for x in range(64)] for y in range(32)])
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/pbf_hamster.png", [[T,T,T,T,T,K,K,K,K,K,K,T,T,T,T,T],[T,T,T,T,K,WH,WH,WH,WH,SH,SH,K,T,T,T,T],[T,T,T,K,WH,WH,WH,WH,WH,SH,SH,SH,K,T,T
,T],[T,T,T,K,WH,WH,WH,WH,WH,SH,SH,SH,K,T,T,T],[T,T,T,K,WH,EY,EY,WH,EY,EY,SH,SH,K,T,T,T],[T,T,K,SH,WH,EY,EY,WH,EY,EY,SH,SH,SH,K,T,T],[T,K,(212,208,198,255),K,WH,WH,SV,SV,WH,SH,K,(182,178,168,255),SH,K,T,T],[T,K,(212,208,198,255),K,WH,WH,SV,SV,WH,SH,K,(182,178,168,255),SH,K,T,T],[T,K,(212,208,198,255),K,WH,WH,WH,WH,WH,SH,K,(182,178,168,255),SH,K,T,T],[T,T,K,SH,SH,WH,WH,WH,SH,SH,SH,SH,K,T,T,T],[T,T,T,K,K,SH,SH,SH,SH,K,K,T,T,T,T,T],[T,T,T,T,T,K,K,K,K,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T]])
make_model("pbf_hamster", "pbf_hamster")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/pbf_hamster_2.png", [[T,T,T,T,T,(15,16,18,255),(15,16,18,255),(15,16,18,255),(15,16,18,255),(15,16,18,255),(15,16,18,255),T,T,T,T,T],[T,T,T,T,(15,16,18,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(30,32,36,255),(30,32,36,255),(15,16,18,255),T,T,T,T],[T,T,T,(15,16,18,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(30,32,36,255),(30,32,36,255),(30,32,36,255),(15,16,18,255),T,T,T],[T,T,T,(15,16,18,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(30,32,36,255),(30,32,36,255),(30,32,36,255),(15,16,18,255),T,T,T],[T,T,T,(15,16,18,255),(42,45,50,255),(15,16,18,255),(15,16,18,255),(42,45,50,255),(15,16,18,255),(15,16,18,255),(30,32,36,255),(30,32,36,255),(15,16,18,255),T,T,T],[T,T,(15,16,18,255),(30,32,36,255),(42,45,50,255),(15,16,18,255),(15,16,18,255),(42,45,50,255),(15,16,18,255),(15,16,18,255),(30,32,36,255),(30,32,36,255),(30,32,36,255),(15,16,18,255),T,T],[T,(15,16,18,255),(62,66,74,255),(15,16,18,255),(42,45,50,255),(42,45,50,255),(95,100,108,255),(95,100,108,255),(42,45,50,255),(30,32,36,255),(15,16,18,255),(48,52,58,255),(30,32,36,255),(15,16,18,255),T,T],[T,(15,16,18,255),(62,66,74,255),(15,16,18,255),(42,45,50,255),(42,45,50,255),(95,100,108,255),(95,100,108,255),(42,45,50,255),(30,32,36,255),(15,16,18,255),(48,52,58,255),(30,32,36,255),(15,16,18,255),T,T],[T,(15,16,18,255),(62,66,74,255),(15,16,18,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(30,32,36,255),(15,16,18,255),(48,52,58,255),(30,32,36,255),(15,16,18,255),T,T],[T,T,(15,16,18,255),(30,32,36,255),(30,32,36,255),(42,45,50,255),(42,45,50,255),(42,45,50,255),(30,32,36,255),(30,32,36,255),(30,32,36,255),(30,32,36,255),(15,16,18,255),T,T,T],[T,T,T,(15,16,18,255),(15,16,18,255),(30,32,36,255),(30,32,36,255),(30,32,36,255),(30,32,36,255),(15,16,18,255),(15,16,18,255),T,T,T,T,T],[T,T,T,T,T,(15,16,18,255),(15,16,18,255),(15,16,18,255),(15,16,18,255),T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T]])
make_model("pbf_hamster_2", "pbf_hamster_2")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/sangur_e2v.png", [[T,T,T,T,T,(12,13,15,255),(12,13,15,255),(12,13,15,255),(12,13,15,255),(12,13,15,255),(12,13,15,255),T,T,T,T,T],[T,T,T,T,(12,13,15,255),(38,41,46,255),(38,41,46,255),(38,41,46,255),(38,41,46,255),(26,28,32,255),(26,28,32,255),(12,13,15,255),T,T,T,T],[T,T,T,(12,13,15,255),(38,41,46,255),(38,41,46,255),(38,41,46,255),(38,41,46,255),(38,41,46,255),(26,28,32,255),(26,28,32,255),(26,28,32,255),(12,13,15,255),T,T,T],[T,T,T,(12,13,15,255),(38,41,46,255),(38,41,46,255),(38,41,46,255),(38,41,46,255),(38,41,46,255),(26,28,32,255),(26,28,32,255),(26,28,32,255),(12,13,15,255),T,T,T],[T,T,T,(12,13,15,255),(38,41,46,255),(12,13,15,255),(12,13,15,255),(38,41,46,255),(12,13,15,255),(12,13,15,255),(26,28,32,255),(26,28,32,255),(12,13,15,255),T,T,T],[T,T,(12,13,15,255),(26,28,32,255),(38,41,46,255),(12,13,15,255),(12,13,15,255),(38,41,46,255),(12,13,15,255),(12,13,15,255),(26,28,32,255),(26,28,32,255),(26,28,32,255),(12,13,15,255),T,T],[T,(12,13,15,255),(56,60,68,255),(12,13,15,255),(38,41,46,255),(38,41,46,255),(125,130,140,255),(125,130,140,255),(38,41,46,255),(26,28,32,255),(12,13,15,255),(44,48,54,255),(26,28,32,255),(12,13,15,255),T,T],[T,(12,13,15,255),(56,60,68,255),(12,13,15,255),(38,41,46,255),(125,130,140,255),(155,160,170,255),(155,160,170,255),(125,130,140,255),(26,28,32,255),(12,13,15,255),(44,48,54,255),(26,28,32,255),(12,13,15,255),T,T],[T,(12,13,15,255),(56,60,68,255),(12,13,15,255),(38,41,46,255),(38,41,46,255),(125,130,140,255),(125,130,140,255),(38,41,46,255),(26,28,32,255),(12,13,15,255),(44,48,54,255),(26,28,32,255),(12,13,15,255),T,T],[T,T,(12,13,15,255),(26,28,32,255),(38,41,46,255),(38,41,46,255),(220,38,38,255),(220,38,38,255),(38,41,46,255),(26,28,32,255),(26,28,32,255),(26,28,32,255),(12,13,15,255),T,T,T],[T,T,T,(12,13,15,255),(26,28,32,255),(38,41,46,255),(220,38,38,255),(220,38,38,255),(38,41,46,255),(26,28,32,255),(12,13,15,255),T,T,T,T,T],[T,T,T,T,(12,13,15,255),(12,13,15,255),(26,28,32,255),(26,28,32,255),(12,13,15,255),(12,13,15,255),T,T,T,T,T,T],[T,T,T,T,T,T,(12,13,15,255),(12,13,15,255),T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T],[T,T,T,T,T,T,T,T,T,T,T,T,T,T,T,T]])
make_model("sangur_e2v", "sangur_e2v")
[open(f"src/main/resources/data/gniloygp5ckraft/recipes/{m}_ozk.json", "w").write(json.dumps({"type": "minecraft:crafting_shapeless", "ingredients": [{"item": f"gniloygp5ckraft:{m}"}, {"item": "gniloygp5ckraft:ozk_hood"}], "result": {"item": f"gniloygp5ckraft:{m}_ozk"}})) for m in ("gp5", "sangur_e2v", "ppm88")]
[open(f"src/main/resources/assets/gniloygp5ckraft/models/item/{m}_ozk.json", "w").write(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "gniloygp5ckraft:item/ozk_hood", "layer1": f"gniloygp5ckraft:item/{m}"}})) for m in ("gp5", "sangur_e2v", "ppm88")]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/sangur_e2v_layer_1.png", [[(220,38,38,255) if (y in range(36,48) and x in range(48,64)) else ((74,98,58,255) if (y in range(42,54) and x in range(20,48)) else ((92,98,105,255) if (y in range(36,44) and x in range(12,28)) else ((155,210,225,210) if (y in range(20,30) and x in range(40,56)) else ((14,15,18,255) if (y in range(36,48) and x in range(12)) else (30,32,36,255))))) for x in range(64)] for y in range(64)])
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/filter_sangur.png", [[_T if int((((x - 7.5) / 6.5)**2 + ((y - 7.5) / 4.2)**2) * 100) in range(106, 500) else ((24,25,28,255) if int((((x - 7.5) / 6.5)**2 + ((y - 7.5) / 4.2)**2) * 100) in range(73, 106) else (((62,65,70,255) if (x in (7, 8) and y in (7, 8)) else (24,25,28,255)) if int(((x - 7.5)**2 + (y - 7.5)**2) * 10) in range(23) else ((24,25,28,255) if int(((x - 7.5)**2 + (y - 7.5)**2) * 10) in range(56) else ((248,135,28,255) if (x + y) % 2 == 0 else (210,98,18,255))))) for x in range(16)] for y in range(16)])
make_model("filter_sangur", "filter_sangur")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/bag_sangur.png", [[(165,172,180,255) if ((y==1 and x in range(5,11)) or (y in range(2,5) and x in (4,11))) else ((30,32,36,255) if (y in range(4,15) and x in (3,12)) or (x in range(3,13) and y in (4,14)) else ((220,42,42,255) if (y in (8,9) and x in (7,8)) else ((185,192,200,255) if ((y==8 and x in (6,9)) or (x in (7,8) and y in (7,10))) else ((50,54,60,255) if (y in range(5,9) and x in range(4,12)) else ((36,40,46,255) if (y in range(9,14) and x in range(4,12)) else _T))))) for x in range(16)] for y in range(16)])
make_model("bag_sangur", "bag_sangur")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/bag_6_layer_1.png", [[(165,172,180,255) if (y in range(20,32) and x in range(16,40) and (x-16) in (y-20,y-19,39-y,38-y)) else ((220,42,42,255) if (y in range(27,30) and x in range(29,32)) else ((36,40,46,255) if (y in range(25,32) and x in range(28,33)) else _T)) for x in range(64)] for y in range(32)])
mk_ic = [[_T if (x in (0,1,14,15) or y in (0,15)) else ((35,38,42,255) if (x in (2,13) or y in (1,14)) else ((165,210,225,255) if (y in (6,7) and x in (6,9)) else ((215,190,105,255) if (y in (8,9,10) and x in (4,5)) else ((28,30,34,255) if (y in range(4,12) and x in range(5,11)) else (42,46,54,255))))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/manual_kremniy.png", mk_ic)
make_model("manual_kremniy", "manual_kremniy")
mr_ic = [[_T if (x in (0,1,14,15) or y in (0,15)) else ((35,38,42,255) if (x in (2,13) or y in (1,14)) else ((238,240,245,255) if (y==4 and x in (7,8)) else ((212,178,80,255) if (y in range(5,12) and x in range(6,10)) else (165,135,52,255)))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/manual_rp6.png", mr_ic)
make_model("manual_rp6", "manual_rp6")
ms_ic = [[_T if (x in (0,1,14,15) or y in (0,15)) else ((30,32,36,255) if (x in (2,13) or y in (1,14)) else ((220,38,38,255) if (y==10 and x in (7,8)) else ((32,34,38,255) if (y in range(4,11) and x in range(5,11)) else (120,30,30,255)))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/manual_sangur.png", ms_ic)
make_model("manual_sangur", "manual_sangur")
uc_ic = [[_T if (y in (0,1,2,13,14,15) or x in (0,15)) else ((160,115,20,255) if (x in (1,14) or y in (3,12)) else ((255,245,165,255) if ((x+y)%4==0 or (y==6 and x in range(3,13))) else (245,195,45,255))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/upgrade_card.png", uc_ic)
make_model("upgrade_card", "upgrade_card")
uc2_ic = [[_T if (y in (0,1,2,13,14,15) or x in (0,15)) else ((135,28,28,255) if (x in (1,14) or y in (3,12)) else ((255,215,65,255) if ((x+y)%4==0 or (y==6 and x in range(3,13))) else (215,48,48,255))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/upgrade_card_2.png", uc2_ic)
make_model("upgrade_card_2", "upgrade_card_2")
ppm_ic = [[_T,_T,_T,_T,_K,_K,_K,_K,_K,_K,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_K,_R,_R,_R,_R,_R,_R,_K,_T,_T,_T,_T,_T],[_T,_T,_K,_R,_E,_E,_E,_E,_E,_E,_R,_K,_T,_T,_T,_T],[_T,_T,_K,_R,_E,_E,_E,_E,_E,_E,_R,_K,_T,_T,_T,_T],[_T,_T,_K,_R,_E,_E,_R,_R,_E,_E,_R,_K,_T,_T,_T,_T],[_T,_K,_S2,_K,_R,_R,_SV,_SV,_R,_R,_K,_T,_T,_T,_T,_T],[_T,_K,_S2,_K,_R,_SV,_K,_K,_SV,_R,_K,_T,_T,_T,_T,_T],[_T,_T,_K,_R,_R,_R,_SV,_SV,_R,_R,_K,_T,_T,_T,_T,_T],[_T,_T,_T,_K,_R,_R,_R,_R,_R,_K,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_K,_K,_R,_R,_K,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_K,_K,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T]]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/ppm88.png", ppm_ic)
make_model("ppm88", "ppm88")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/ppm88_layer_1.png", [[(235,235,235,255) if (y in range(36,48) and x in range(48,64)) else ((74,98,58,255) if (y in range(42,54) and x in range(20,48)) else ((145,152,160,255) if (y in range(36,44) and x in range(12,28)) else ((175,230,250,185) if (y in range(20,30) and x in range(40,56)) else ((22,24,28,255) if (y in range(36,48) and x in range(12)) else (32,35,40,255))))) for x in range(64)] for y in range(64)])
[(save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/item/{fn}.png", [[B if (y in (1,2,3) and x in (6,9)) else (TH if (y in (2,3) and x in (7,8)) else (_T if y in (0,1,2,3,13,14,15) or x in (0,1,2,13,14,15) else (B if x in (3,12) or y in (4,12) else (sc if y in (7,8) else (36,39,45,255))))) for x in range(16)] for y in range(16)]), make_model(fn, fn)) for fn, sc in [("filter_ppm_green",(55,215,75,255)),("filter_ppm_yellow",(245,215,45,255)),("filter_ppm_white",(240,242,246,255))]]
camo = [(76,96,56,255),(54,70,40,255),(108,118,74,255),(42,46,38,255)]
bp_ic = [[(120,126,112,255) if ((y==1 and x in range(5,11)) or (y in range(2,5) and x in (4,11))) else ((24,26,28,255) if (y in range(4,15) and x in (3,12)) or (x in range(3,13) and y in (4,14)) or (y in (8,9) and x in (7,8)) else (camo[(x+y)%4] if (y in range(5,14) and x in range(4,12)) else _T)) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/bag_ppm88.png", bp_ic)
make_model("bag_ppm88", "bag_ppm88")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/bag_7_layer_1.png", [[(120,126,112,255) if (y in range(20,32) and x in range(16,40) and (x-16) in (y-20,y-19,39-y,38-y)) else ((24,26,28,255) if (y in range(27,30) and x in range(29,32)) else (camo[(x+y)%4] if (y in range(25,32) and x in range(28,33)) else _T)) for x in range(64)] for y in range(32)])
mp_ic = [[_T if (x in (0,1,14,15) or y in (0,15)) else ((30,32,36,255) if (x in (2,13) or y in (1,14)) else ((175,230,250,255) if (y in (5,6,7) and x in range(6,10)) else ((32,34,38,255) if (y in range(4,12) and x in range(5,11)) else (58,82,52,255)))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/manual_ppm88.png", mp_ic)
make_model("manual_ppm88", "manual_ppm88")
[(open(f"src/main/resources/assets/gniloygp5ckraft/blockstates/{cb}.json", "w").write(json.dumps({"variants": {"": {"model": f"gniloygp5ckraft:block/{cb}"}}})), open(f"src/main/resources/assets/gniloygp5ckraft/models/block/{cb}.json", "w").write(json.dumps({"textures": {"particle": "gniloygp5ckraft:block/crate_wood"}})), make_model(cb, "crate_icon")) for cb in ("crate_ppm88_green","crate_ppm88_yellow","crate_ppm88_white")]
_SG=(114,148,116,255); _SD=(82,112,84,255); _SL=(148,182,150,255); _GY=(205,204,196,255); _GS=(168,166,158,255); _BR=(208,182,115,255)
ip4_ic = [[_T,_T,_T,_T,_K,_K,_K,_K,_K,_K,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_K,_GY,_GY,_GY,_GY,_GS,_GS,_K,_T,_T,_T,_T,_T],[_T,_T,_K,_GY,_GY,_GY,_GY,_GY,_GS,_GS,_GS,_K,_T,_T,_T,_T],[_T,_T,_K,_GY,_BR,_BR,_GY,_BR,_BR,_GS,_GS,_K,_T,_T,_T,_T],[_T,_K,_GY,_BR,_E,_E,_BR,_BR,_E,_E,_BR,_GS,_K,_T,_T,_T],[_T,_K,_GY,_BR,_E,_E,_BR,_BR,_E,_E,_BR,_GS,_K,_T,_T,_T],[_T,_T,_K,_GY,_BR,_BR,_GY,_BR,_BR,_GS,_K,_T,_T,_T,_T,_T],[_T,_T,_T,_K,_GY,_GY,_GY,_GY,_GS,_K,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_K,_SV,_SV,_K,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_K,_SG,_SL,_K,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_K,_SG,_SD,_K,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_K,_SG,_SL,_K,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_K,_SG,_SD,_K,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_K,_SV,_SV,_K,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_K,_K,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T],[_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T,_T]]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/ip4.png", ip4_ic)
make_model("ip4", "ip4")
open("src/main/resources/data/gniloygp5ckraft/recipes/ip4_ozk.json", "w").write(json.dumps({"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "gniloygp5ckraft:ip4"}, {"item": "gniloygp5ckraft:ozk_hood"}], "result": {"item": "gniloygp5ckraft:ip4_ozk"}}))
open("src/main/resources/assets/gniloygp5ckraft/models/item/ip4_ozk.json", "w").write(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "gniloygp5ckraft:item/ozk_hood", "layer1": "gniloygp5ckraft:item/ip4"}}))
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/ip4_layer_1.png", [[(114,148,116,255) if (y in range(36,48) and x in range(48,64)) else ((74,98,58,255) if (y in range(42,54) and x in range(20,48)) else ((208,182,115,255) if (y in range(36,44) and x in range(12,28)) else ((175,220,235,210) if (y in range(20,30) and x in range(40,56)) else ((30,32,36,255) if (y in range(36,48) and x in range(12)) else (205,204,196,255))))) for x in range(64)] for y in range(64)])
bip4 = [[_SG if ((y==1 and x in range(5,11)) or (y in range(2,5) and x in (4,11))) else (_SV if (y==4 and x in (3,12)) else (_K if (y in range(4,15) and x in (3,12)) or (x in range(3,13) and y in (4,14)) else (_SV if (y in (8,12) and x in (5,10)) else (_SL if (y in range(5,9) and x in range(4,12)) else (_SD if (y in range(9,14) and x in range(4,12)) else _T))))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/bag_ip4.png", bip4)
make_model("bag_ip4", "bag_ip4")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/bag_ip4_layer_1.png", [[(148,182,150,255) if (y in range(20,32) and x in range(16,40) and (x-16) in (y-20,y-19,39-y,38-y)) else ((195,202,210,255) if (y in (26,30) and x in (29,31)) else ((114,148,116,255) if (y in range(24,32) and x in range(28,33)) else _T)) for x in range(64)] for y in range(32)])
save_png("src/main/resources/assets/gniloygp5ckraft/textures/block/ip4_bag_block.png", [[(215,220,225,255) if (x in range(16,32) and y in range(16)) else ((175,182,190,255) if (x in range(16,32) and y in range(16,32)) else ((220,224,228,255) if (x in (2,13) and y in (20,28)) else ((148,182,150,255) if (y in range(16,32) and (x+y)%2==0) else ((82,112,84,255) if (x+y)%4==0 else (114,148,116,255))))) for x in range(32)] for y in range(32)])
open("src/main/resources/assets/gniloygp5ckraft/blockstates/bag_ip4_block.json", "w").write(json.dumps({"variants": {"": {"model": "gniloygp5ckraft:block/bag_ip4_block"}}}))
open("src/main/resources/assets/gniloygp5ckraft/models/block/bag_ip4_block.json", "w").write(json.dumps({"textures": {"particle": "gniloygp5ckraft:block/ip4_bag_block"}}))
mip4 = [[_T if (x in (0,1,14,15) or y in (0,15)) else (_K if (x in (2,13) or y in (1,14)) else (_BR if (y in (6,7) and x in (6,9)) else (_SG if (y in (9,10,11) and x in (7,8)) else (_GY if (y in range(4,10) and x in range(5,11)) else (58,82,59,255))))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/manual_ip4.png", mip4)
make_model("manual_ip4", "manual_ip4")
open("src/main/resources/assets/gniloygp5ckraft/blockstates/crate_ip4.json", "w").write(json.dumps({"variants": {"": {"model": "gniloygp5ckraft:block/crate_ip4"}}}))
open("src/main/resources/assets/gniloygp5ckraft/models/block/crate_ip4.json", "w").write(json.dumps({"textures": {"particle": "gniloygp5ckraft:block/crate_wood"}}))
make_model("crate_ip4", "crate_icon")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/ppm88_layer_1.png", [[(45,215,65,255) if (y in range(55,64) and x in range(0,21)) else ((250,218,35,255) if (y in range(55,64) and x in range(21,42)) else ((248,250,255,255) if (y in range(55,64) and x in range(42,64)) else ((245,235,235,255) if (y in range(40,48) and x in range(48,64)) else ((74,98,58,255) if (y in range(42,54) and x in range(20,28)) else ((145,152,160,255) if (y in range(36,44) and x in range(12,28)) else ((175,230,250,185) if (y in range(20,30) and x in range(40,56)) else ((22,24,28,255) if (y in range(36,48) and x in range(12)) else (32,35,40,255)))))))) for x in range(64)] for y in range(64)])
[save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/models/armor/{fn}", [[(45,215,65,255) if (y in range(55,64) and x in range(0,21)) else ((250,218,35,255) if (y in range(55,64) and x in range(21,42)) else ((248,250,255,255) if (y in range(55,64) and x in range(42,64)) else (vc if (y in range(36,42) and x in range(28,48)) else (gc if (y in range(20,30) and x in range(40,56)) else (rc if (y in range(36,44) and x in range(12,28)) else ((16,18,22,255) if (y in range(36,48) and x in range(12)) else bc)))))) for x in range(64)] for y in range(64)]) for fn, bc, rc, gc, vc in [("pbf_hamster_layer_1.png",(226,222,212,255),(150,156,164,255),(155,210,225,210),(150,156,164,255)),("pbf_hamster_2_layer_1.png",(36,38,42,255),(72,76,82,255),(155,210,225,210),(72,76,82,255)),("gp5_layer_1.png",(175,172,164,255),(95,98,102,255),(165,215,230,210),(95,98,102,255)),("gp4u_layer_1.png",(74,98,58,255),(42,46,42,255),(155,205,220,210),(74,98,58,255)),("shms_white_layer_1.png",(226,222,212,255),(195,168,92,255),(155,205,220,210),(195,168,92,255)),("pmg_nerekhta_layer_1.png",(226,222,212,255),(150,156,164,255),(155,210,225,210),(150,156,164,255)),("kremniy_2bl_layer_1.png",(34,37,42,255),(145,152,160,255),(175,230,250,200),(45,215,78,255))]]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/hermetic_door.png", [[(215,35,35,255) if ((x-8)**2+(y-8)**2 in range(5,13) or (x==8 and y in range(4,13)) or (y==8 and x in range(4,13))) else ((95,62,42,255) if (x in (2,13) or y in (2,13)) else ((135,140,148,255) if (x in range(2,14) and y in range(2,14)) else (0,0,0,0))) for x in range(16)] for y in range(16)])
open("src/main/resources/assets/gniloygp5ckraft/models/item/hermetic_door.json","w").write('{"parent":"item/generated","textures":{"layer0":"gniloygp5ckraft:item/hermetic_door"}}')
import json; _p="src/main/resources/assets/gniloygp5ckraft/lang/ru_ru.json"; _d=json.load(open(_p,"r",encoding="utf-8")); _d.update({"block.gniloygp5ckraft.hermetic_door":"Гермодверь 3x3","item.gniloygp5ckraft.hermetic_door":"Гермодверь 3x3"}); json.dump(_d,open(_p,"w",encoding="utf-8"),ensure_ascii=False,indent=2)
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/hermetic_hatch.png", [[(215,35,35,255) if (x in (5,10) and y in range(8,13)) else ((165,172,180,255) if (x in (1,14) or y in (1,14) or y in (7,8)) else ((236,239,243,255) if (x in range(1,15) and y in range(1,15)) else (0,0,0,0))) for x in range(16)] for y in range(16)])
open("src/main/resources/assets/gniloygp5ckraft/models/item/hermetic_hatch.json","w").write('{"parent":"item/generated","textures":{"layer0":"gniloygp5ckraft:item/hermetic_hatch"}}')
import json; _p="src/main/resources/assets/gniloygp5ckraft/lang/ru_ru.json"; _d=json.load(open(_p,"r",encoding="utf-8")); _d.update({"block.gniloygp5ckraft.hermetic_hatch":"Гермолюк","item.gniloygp5ckraft.hermetic_hatch":"Гермолюк"}); json.dump(_d,open(_p,"w",encoding="utf-8"),ensure_ascii=False,indent=2)
import os, json
os.makedirs("src/main/resources/assets/gniloygp5ckraft/sounds/records", exist_ok=True)
_discs = [
    ("disc_vesna", "vesna", "Весна", (60, 210, 120, 255)),
    ("disc_ostanniy_den", "ostanniy_den", "Останній день", (220, 60, 70, 255)),
    ("disc_syluety", "syluety", "Силуети", (90, 140, 230, 255)),
    ("disc_v_nebi_zabutys", "v_nebi_zabutys", "В небі забутись", (160, 95, 235, 255)),
    ("disc_estafeta_strazhdan", "estafeta_strazhdan", "Естафета страждань", (235, 130, 45, 255)),
    ("disc_pershyi_snih", "pershyi_snih", "Первый снег", (175, 225, 245, 255)),
]
_snd = {}
_lang = json.load(open("src/main/resources/assets/gniloygp5ckraft/lang/ru_ru.json", "r", encoding="utf-8"))
for did, sname, title, col in _discs:
    _snd[f"record.{sname}"] = {"sounds": [{"name": f"gniloygp5ckraft:records/{sname}", "stream": True}]}
    save_png(f"src/main/resources/assets/gniloygp5ckraft/textures/item/{did}.png", [[col if ((x-8)**2+(y-8)**2 in range(3, 8)) else ((28, 30, 35, 255) if ((x-8)**2+(y-8)**2 in range(8, 38)) else (0, 0, 0, 0)) for x in range(16)] for y in range(16)])
    open(f"src/main/resources/assets/gniloygp5ckraft/models/item/{did}.json", "w").write(f'{{"parent":"item/generated","textures":{{"layer0":"gniloygp5ckraft:item/{did}"}}}}')
    _lang[f"item.gniloygp5ckraft.{did}"] = "Пластинка"
    _lang[f"item.gniloygp5ckraft.{did}.desc"] = title
json.dump(_snd, open("src/main/resources/assets/gniloygp5ckraft/sounds.json", "w", encoding="utf-8"), ensure_ascii=False, indent=2)
json.dump(_lang, open("src/main/resources/assets/gniloygp5ckraft/lang/ru_ru.json", "w", encoding="utf-8"), ensure_ascii=False, indent=2)
os.makedirs("src/main/resources/data/minecraft/tags/items", exist_ok=True)
json.dump({"replace": False, "values": [f"gniloygp5ckraft:{did}" for did, _, _, _ in _discs]}, open("src/main/resources/data/minecraft/tags/items/music_discs.json", "w", encoding="utf-8"), indent=2)


