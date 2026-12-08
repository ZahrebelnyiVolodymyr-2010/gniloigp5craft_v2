save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/pbf_hamster.png", [[_T if (y in (0,1,15) or x in (0,1,14,15)) else (_K if (y in (2,14) or x in (2,13)) else (_E if (y in (5,6) and x in (4,5,10,11)) else ((195,190,180,255) if (y in range(8,13) and x in (3,4,11,12)) else ((145,145,150,255) if (y in (9,10) and x in (7,8)) else (228,224,214,255))))) for x in range(16)] for y in range(16)])
make_model("pbf_hamster", "pbf_hamster")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/pbf_hamster_2.png", [[_T if (y in (0,1,15) or x in (0,1,14,15)) else ((15,16,18,255) if (y in (2,14) or x in (2,13)) else (_E if (y in (5,6) and x in (4,5,10,11)) else ((58,62,68,255) if (y in range(8,13) and x in (3,4,11,12)) else ((115,120,128,255) if (y in (9,10) and x in (7,8)) else (36,38,42,255))))) for x in range(16)] for y in range(16)])
make_model("pbf_hamster_2", "pbf_hamster_2")
sg_ic = [[_T if (y in (0,15) or x in (0,1,14,15)) else ((12,13,15,255) if (y in (1,14) or x in (2,13)) else (_E if (y in (4,5) and x in (4,5,10,11)) else ((85,90,98,255) if (y in (7,8,9) and x in (7,8)) else ((220,38,38,255) if (y in (11,12) and x in range(6,10)) else ((54,58,64,255) if (y in range(7,12) and x in (3,4,11,12)) else (32,34,38,255)))))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/sangur_e2v.png", sg_ic)
make_model("sangur_e2v", "sangur_e2v")
open("src/main/resources/data/gniloygp5ckraft/recipes/sangur_e2v_ozk.json", "w").write(json.dumps({"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "gniloygp5ckraft:sangur_e2v"}, {"item": "gniloygp5ckraft:ozk_hood"}], "result": {"item": "gniloygp5ckraft:sangur_e2v_ozk"}}))
open("src/main/resources/assets/gniloygp5ckraft/models/item/sangur_e2v_ozk.json", "w").write(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "gniloygp5ckraft:item/ozk_hood", "layer1": "gniloygp5ckraft:item/sangur_e2v"}}))
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/sangur_e2v_layer_1.png", [[(220,38,38,255) if (y in range(36,48) and x in range(48,64)) else ((74,98,58,255) if (y in range(42,54) and x in range(20,38)) else ((92,98,105,255) if (y in range(36,44) and x in range(12,28)) else ((155,210,225,210) if (y in range(20,30) and x in range(40,56)) else ((14,15,18,255) if (y in range(36,48) and x in range(12)) else (30,32,36,255))))) for x in range(64)] for y in range(64)])
def fs_px(x, y):
d = ((x - 7.5) / 6.5)**2 + ((y - 7.5) / 4.2)**2
if int(d * 100) in range(106, 500): return _T
if int(d * 100) in range(73, 106): return (24,25,28,255)
cd = int(((x - 7.5)**2 + (y - 7.5)**2) * 10)
if cd in range(23): return (62,65,70,255) if (x in (7, 8) and y in (7, 8)) else (24,25,28,255)
if cd in range(56): return (24,25,28,255)
return (248,135,28,255) if (x + y) % 2 == 0 else (210,98,18,255)
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/filter_sangur.png", [[fs_px(x, y) for x in range(16)] for y in range(16)])
make_model("filter_sangur", "filter_sangur")
bs_ic = [[(165,172,180,255) if ((y==1 and x in range(5,11)) or (y in range(2,5) and x in (4,11))) else ((30,32,36,255) if (y in range(4,15) and x in (3,12)) or (x in range(3,13) and y in (4,14)) else ((220,42,42,255) if (y in (8,9) and x in (7,8)) else ((185,192,200,255) if ((y==8 and x in (6,9)) or (x in (7,8) and y in (7,10))) else ((50,54,60,255) if (y in range(5,9) and x in range(4,12)) else ((36,40,46,255) if (y in range(9,14) and x in range(4,12)) else _T))))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/bag_sangur.png", bs_ic)
make_model("bag_sangur", "bag_sangur")
save_png("src/main/resources/assets/gniloygp5ckraft/textures/models/armor/bag_6_layer_1.png", [[(165,172,180,255) if (y in range(20,32) and x in range(16,40) and (x-16) in (y-20,y-19,39-y,38-y)) else ((220,42,42,255) if (y in range(27,30) and x in range(29,32)) else ((36,40,46,255) if (y in range(25,32) and x in range(28,33)) else _T)) for x in range(64)] for y in range(32)])
ms_ic = [[_T if (x in (0,1,14,15) or y in (0,15)) else ((30,32,36,255) if (x in (2,13) or y in (1,14)) else ((220,38,38,255) if (y==10 and x in (7,8)) else ((32,34,38,255) if (y in range(4,11) and x in range(5,11)) else (120,30,30,255)))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/manual_sangur.png", ms_ic)
make_model("manual_sangur", "manual_sangur")
uc2_ic = [[_T if (y in (0,1,2,13,14,15) or x in (0,15)) else ((135,28,28,255) if (x in (1,14) or y in (3,12)) else ((255,215,65,255) if ((x+y)%4==0 or (y==6 and x in range(3,13))) else (215,48,48,255))) for x in range(16)] for y in range(16)]
save_png("src/main/resources/assets/gniloygp5ckraft/textures/item/upgrade_card_2.png", uc2_ic)
make_model("upgrade_card_2", "upgrade_card_2")
