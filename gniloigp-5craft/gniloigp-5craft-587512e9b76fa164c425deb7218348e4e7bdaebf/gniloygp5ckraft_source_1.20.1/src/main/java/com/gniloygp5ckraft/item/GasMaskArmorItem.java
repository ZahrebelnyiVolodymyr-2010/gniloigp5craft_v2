package com.gniloygp5ckraft.item;

import com.gniloygp5ckraft.client.GasMaskModel;
import com.gniloygp5ckraft.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GasMaskArmorItem extends ArmorItem {
    private final int maskType;
    private final boolean hasOzkHood;

    public GasMaskArmorItem(ArmorMaterial material, Properties properties, int maskType, boolean hasOzkHood) {
        super(material, Type.HELMET, properties.stacksTo(1));
        this.maskType = maskType;
        this.hasOzkHood = hasOzkHood;
    }

    public int getMaskType() { return maskType; }
    public boolean hasOzkHood() { return hasOzkHood; }
    public boolean isPbf() { return maskType == 0 || maskType == 2; }
    public boolean isGp4u() { return maskType == 3; }
    public boolean isKremniy() { return maskType == 6; }
    public boolean isSangur() { return maskType == 7; }
    public boolean isPpm88() { return maskType == 8; }

    public int getMaxFilters() {
        if (isKremniy()) return 8;
        if (isPbf() || isSangur()) return 2;
        return 1;
    }

    public static List<ItemStack> getInstalledFilters(ItemStack mask) {
        List<ItemStack> list = new ArrayList<>();
        if (mask.hasTag() && mask.getTag().contains("Filters", Tag.TAG_LIST)) {
            ListTag lt = mask.getTag().getList("Filters", Tag.TAG_COMPOUND);
            for (int i = 0; i < lt.size(); i++) {
                ItemStack st = ItemStack.of(lt.getCompound(i));
                if (!st.isEmpty()) list.add(st);
            }
        }
        return list;
    }

    public static void saveInstalledFilters(ItemStack mask, List<ItemStack> filters) {
        ListTag lt = new ListTag();
        for (ItemStack st : filters) {
            if (!st.isEmpty()) lt.add(st.save(new CompoundTag()));
        }
        mask.getOrCreateTag().put("Filters", lt);
    }

    public static int getFilterColor(ItemStack mask) {
        List<ItemStack> filters = getInstalledFilters(mask);
        if (filters.isEmpty()) return 0;
        ItemStack first = filters.get(0);
        if (first.getItem() instanceof GasFilterItem gf) {
            if (gf.getTargetGasType() == 0) return 3;
            if (gf.getTargetGasType() == 1) return 4;
            if (gf.getTargetGasType() == 2) return 5;
            if (gf.isEo18k()) return 2;
        }
        return 1;
    }

    public static boolean hasActiveFilter(ItemStack mask) {
        for (ItemStack f : getInstalledFilters(mask)) {
            if (f.getItem() instanceof Rp6RegenCartridgeItem) {
                if (Rp6RegenCartridgeItem.isActivated(f) && Rp6RegenCartridgeItem.getOxygenLeft(f) != 0) return true;
            } else if (GasFilterItem.isUnsealed(f) && !GasFilterItem.isExpired(f)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasExpiredFilter(ItemStack mask) {
        for (ItemStack f : getInstalledFilters(mask)) {
            if (f.getItem() instanceof Rp6RegenCartridgeItem) {
                if (!Rp6RegenCartridgeItem.isActivated(f) || Rp6RegenCartridgeItem.getOxygenLeft(f) == 0) return true;
            } else if (GasFilterItem.isExpired(f)) {
                return true;
            }
        }
        return false;
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public InteractionResultHolder use(Level level, Player player, InteractionHand hand) {
        ItemStack mask = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            InteractionHand otherHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            ItemStack otherStack = player.getItemInHand(otherHand);
            List<ItemStack> installed = getInstalledFilters(mask);
            int maxF = getMaxFilters();

            if (!otherStack.isEmpty() && otherStack.getItem() instanceof GasFilterItem gf) {
                if (otherStack.getItem() instanceof Rp6RegenCartridgeItem) {
                    if (!isGp4u()) {
                        if (!level.isClientSide) {
                            player.displayClientMessage(Component.literal("Патрон РП-6 пока можно прикрутить только к гофротрубке ГП-4у!").withStyle(ChatFormatting.RED), true);
                        }
                        return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
                    }
                    if (!Rp6RegenCartridgeItem.isPunched(otherStack)) {
                        if (!level.isClientSide) {
                            player.displayClientMessage(Component.literal("Сначала сорвите пломбу и активируйте пусковой брикет РП-6!").withStyle(ChatFormatting.RED), true);
                        }
                        return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
                    }
                } else {
                    if (isSangur() != gf.isSangur()) {
                        if (!level.isClientSide) {
                            player.displayClientMessage(Component.literal(isSangur()
                                    ? "В МБ-Т «Сангур-Е-2В» подходят только оранжевые щёчные фильтры «Сангур»!"
                                    : "Оранжевый фильтр «Сангур» предназначен только для МБ-Т «Сангур-Е-2В»!").withStyle(ChatFormatting.RED), true);
                        }
                        return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
                    }
                    if (isKremniy() != gf.isKremniy()) {
                        if (!level.isClientSide) {
                            player.displayClientMessage(Component.literal(isKremniy()
                                    ? "В правую щёку «Кремний-2БЛ» подходят только щёчные фильтры Кремний-2БЛ!"
                                    : "Этот фильтр предназначен только для «Кремний-2БЛ»!").withStyle(ChatFormatting.RED), true);
                        }
                        return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
                    }
                    if (isPbf() != (gf.isPbf() && !gf.isSangur())) {
                        if (!level.isClientSide) {
                            player.displayClientMessage(Component.literal(isPbf()
                                    ? "В ПБФ «Хомяк» устанавливаются только щёчные фильтры!"
                                    : "Щёчный фильтр не подходит к резьбе этого противогаза!").withStyle(ChatFormatting.RED), true);
                        }
                        return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
                    }
                    if (!GasFilterItem.isUnsealed(otherStack)) {
                        if (!level.isClientSide) {
                            player.displayClientMessage(Component.literal("Сначала сорвите пломбу с фильтра (удерживайте ПКМ с фильтром в руке)!").withStyle(ChatFormatting.RED), true);
                        }
                        return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
                    }
                }

                if (installed.size() >= maxF) {
                    if (!level.isClientSide) {
                        player.displayClientMessage(Component.literal("Все слоты фильтров уже заняты (" + maxF + "/" + maxF + ")!").withStyle(ChatFormatting.YELLOW), true);
                    }
                    return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
                }

                ItemStack single = otherStack.split(1);
                installed.add(single);
                saveInstalledFilters(mask, installed);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 1.0F, 1.2F);
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.literal("Патрон/фильтр установлен (" + installed.size() + "/" + maxF + ")!").withStyle(ChatFormatting.GREEN), true);
                }
                return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
            } else if (!installed.isEmpty()) {
                ItemStack removed = installed.remove(installed.size() - 1);
                saveInstalledFilters(mask, installed);
                if (!player.getInventory().add(removed)) player.drop(removed, false);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 1.0F, 0.85F);
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.literal("Фильтр извлечён (" + installed.size() + "/" + maxF + ").").withStyle(ChatFormatting.YELLOW), true);
                }
return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
} else {
if (!level.isClientSide) {
player.displayClientMessage(Component.literal("Возьмите подходящий фильтр во вторую руку и нажмите Shift + ПКМ.").withStyle(ChatFormatting.GRAY), true);
}
return InteractionResultHolder.sidedSuccess(mask, level.isClientSide());
}
}
return super.use(level, player, hand);
}
     @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (level.isClientSide) return;
        List<ItemStack> filters = getInstalledFilters(stack);
        if (filters.isEmpty()) return;

        ItemStack first = filters.get(0);
        if (first.getItem() instanceof Rp6RegenCartridgeItem) {
            boolean changed = false;
            if (Rp6RegenCartridgeItem.isWaterBomb(first)) {
                int bt = Rp6RegenCartridgeItem.getBombTimer(first) - 1;
                if (bt <= 0) {
                    filters.clear();
                    saveInstalledFilters(stack, filters);
                    Rp6RegenCartridgeItem.explodeRp6(level, player.getX(), player.getY(), player.getZ());
                    return;
                } else {
                    first.getOrCreateTag().putInt("Rp6BombTimer", bt);
                    changed = true;
                }
            }

            if (Rp6RegenCartridgeItem.isActivated(first)) {
                int ox = Rp6RegenCartridgeItem.getOxygenLeft(first);
                if (ox != 0) {
                    Rp6RegenCartridgeItem.setOxygenLeft(first, ox - 1);
                    changed = true;
                    player.setAirSupply(player.getMaxAirSupply());
                    if (player.isUnderWater()) {
                        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 40, 0, true, false, false));
                    }
                    if (ox == 600) {
                        player.displayClientMessage(Component.literal("ВНИМАНИЕ: В РП-6 осталось кислорода на 30 секунд!").withStyle(ChatFormatting.GOLD), true);
                    }
                } else {
                    player.setAirSupply(0);
                    if (level.getGameTime() % 15 == 0) {
                        player.hurt(level.damageSources().drown(), 2.0F);
                        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, true, false, false));
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.PLAYER_BREATH, SoundSource.PLAYERS, 1.0F, 0.5F);
                        player.displayClientMessage(Component.literal("РЕЗКОЕ УДУШЬЕ! РП-6 выработан — СРОЧНО СНИМИТЕ ПРОТИВОГАЗ!").withStyle(ChatFormatting.DARK_RED), true);
                    }
                }
            } else {
                player.setAirSupply(0);
                if (level.getGameTime() % 20 == 0) {
                    player.hurt(level.damageSources().drown(), 1.5F);
                    player.displayClientMessage(Component.literal("РП-6 не запущен! Вы задыхаетесь в замкнутом контуре — снимите маску!").withStyle(ChatFormatting.RED), true);
                }
            }
            if (changed) saveInstalledFilters(stack, filters);
            return;
        }

        boolean inHazard = player.hasEffect(ModEffects.GAS_POISONING.get()) || player.hasEffect(ModEffects.RADIATION.get());
        boolean changed = false;

        for (ItemStack f : filters) {
            if (!GasFilterItem.isUnsealed(f) || GasFilterItem.isExpired(f)) continue;
            boolean hasSock = f.getItem() instanceof GasFilterItem gf && gf.hasSock();
            int interval = inHazard ? (hasSock ? 2 : 1) : (hasSock ? 16 : 8);
            if (level.getGameTime() % interval == 0) {
                GasFilterItem.setPurity(f, GasFilterItem.getPurity(f) - 1);
                changed = true;
            }
            if (isKremniy()) break;
        }

        if (changed) saveInstalledFilters(stack, filters);

        if (level.getGameTime() % 60 == 0 && !hasActiveFilter(stack) && hasExpiredFilter(stack)) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_BREATH, SoundSource.PLAYERS, 0.85F, 0.55F);
            player.displayClientMessage(Component.literal("Тяжело дышать... Все фильтры в противогазе выработаны!").withStyle(ChatFormatting.RED), true);
        }
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void appendHoverText(ItemStack stack, @Nullable Level level, List tooltip, TooltipFlag flag) {
        List installed = getInstalledFilters(stack);
        int maxF = getMaxFilters();
        if (isKremniy()) {
            tooltip.add(Component.literal("Правая щёчная кассета: " + installed.size() + " / 8 фильтров").withStyle(ChatFormatting.GOLD));
        }
        if (installed.isEmpty()) {
            tooltip.add(Component.literal("Фильтры: не установлены (0/" + maxF + ")").withStyle(ChatFormatting.RED));
        } else if (((ItemStack) installed.get(0)).getItem() instanceof Rp6RegenCartridgeItem) {
            ItemStack firstF = (ItemStack) installed.get(0);
            int sec = Rp6RegenCartridgeItem.getOxygenLeft(firstF) / 20;
            if (Rp6RegenCartridgeItem.isActivated(firstF) && sec != 0) {
                tooltip.add(Component.literal("Подключён РП-6 (Акваланг): " + (sec / 60) + " мин " + (sec % 60) + " сек").withStyle(ChatFormatting.AQUA));
            } else {
                tooltip.add(Component.literal("РП-6 ВЫРАБОТАН / НЕ ЗАПУЩЕН — ОПАСНОСТЬ УДУШЬЯ!").withStyle(ChatFormatting.DARK_RED));
            }
        } else {
            int activeCount = 0;
            for (Object obj : installed) {
                ItemStack f = (ItemStack) obj;
                if (!GasFilterItem.isExpired(f)) activeCount++;
            }
            if (activeCount != 0) {
                tooltip.add(Component.literal("Рабочих фильтров: " + activeCount + "/" + maxF).withStyle(ChatFormatting.GREEN));
            } else {
                tooltip.add(Component.literal("Внимание: все фильтры выработаны!").withStyle(ChatFormatting.DARK_RED));
            }
        }
        if (hasOzkHood) {
            tooltip.add(Component.literal("Совмещён с накидкой ОЗК (полная защита головы)").withStyle(ChatFormatting.DARK_GREEN));
        }
        tooltip.add(Component.literal("Shift + ПКМ (фильтр во 2-й руке) — заложить / вынуть").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void initializeClient(Consumer consumer) {
        consumer.accept(new IClientItemExtensions() {
            private GasMaskModel model;

            @Override
            @SuppressWarnings("rawtypes")
            public @NotNull HumanoidModel getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel original) {
                if (model == null) {
                    model = new GasMaskModel(Minecraft.getInstance().getEntityModels().bakeLayer(GasMaskModel.LAYER_LOCATION));
                }
                model.setupMaskState(maskType, hasOzkHood, getFilterColor(itemStack), getInstalledFilters(itemStack).size());
                return model;
            }
        });
    }

    @Override
    public @Nullable String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return switch (maskType) {
            case 0 -> "gniloygp5ckraft:textures/models/armor/pbf_hamster_layer_1.png";
            case 1 -> "gniloygp5ckraft:textures/models/armor/gp5_layer_1.png";
            case 2 -> "gniloygp5ckraft:textures/models/armor/pbf_hamster_2_layer_1.png";
            case 3 -> "gniloygp5ckraft:textures/models/armor/gp4u_layer_1.png";
            case 4 -> "gniloygp5ckraft:textures/models/armor/shms_white_layer_1.png";
            case 5 -> "gniloygp5ckraft:textures/models/armor/pmg_nerekhta_layer_1.png";
            case 6 -> "gniloygp5ckraft:textures/models/armor/kremniy_2bl_layer_1.png";
            case 7 -> "gniloygp5ckraft:textures/models/armor/sangur_e2v_layer_1.png";
            default -> "gniloygp5ckraft:textures/models/armor/ppm88_layer_1.png";
        };
    }
}
