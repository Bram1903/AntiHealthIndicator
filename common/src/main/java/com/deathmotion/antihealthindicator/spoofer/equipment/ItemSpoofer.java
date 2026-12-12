package com.deathmotion.antihealthindicator.spoofer.equipment;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.spoofer.Crackiness;
import com.deathmotion.conduit.api.world.entity.equipment.EquipmentSlot;
import com.deathmotion.conduit.api.world.item.ItemStack;
import com.deathmotion.conduit.api.world.item.ItemType;
import com.deathmotion.conduit.api.world.item.component.DataComponentType;
import com.deathmotion.conduit.api.world.item.component.value.enchantment.ItemEnchantments;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public final class ItemSpoofer {
    // a broken elytra has a model of its own in a hand and on the head, and looks the same worn on the chest
    private static final Set<EquipmentSlot> BROKEN_ELYTRA_SHOWN =
            Set.of(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD);

    public ItemStack spoof(ItemStack stack, EquipmentSlot slot, boolean wolfArmor, Settings.Items settings) {
        if (stack.isEmpty()) {
            return stack;
        }
        ItemStack spoofed = stack;
        if (settings.count() && spoofed.count() > 1) {
            spoofed = spoofed.withCount(1);
        }
        if (settings.durability()) {
            spoofed = hideDamage(spoofed, slot, wolfArmor);
        }
        if (settings.enchantments()) {
            spoofed = hideEnchantments(spoofed);
        }
        return spoofed;
    }

    private static ItemStack hideDamage(ItemStack stack, EquipmentSlot slot, boolean wolfArmor) {
        Integer damage = stack.get(DataComponentType.DAMAGE);
        if (damage == null || damage == 0) {
            return stack;
        }
        Integer maxDamage = stack.get(DataComponentType.MAX_DAMAGE);
        if (maxDamage == null || stack.has(DataComponentType.UNBREAKABLE)) {
            return stack.with(DataComponentType.DAMAGE, 0);
        }
        if (wolfArmor) {
            return stack.with(DataComponentType.DAMAGE, Crackiness.WOLF_ARMOR.damageWithSameCracks(damage, maxDamage));
        }
        boolean brokenElytra = stack.type().equals(ItemType.ELYTRA) && damage >= maxDamage - 1;
        if (brokenElytra && BROKEN_ELYTRA_SHOWN.contains(slot)) {
            return stack;
        }
        return stack.with(DataComponentType.DAMAGE, 0);
    }

    private static ItemStack hideEnchantments(ItemStack stack) {
        ItemStack hidden = stack;
        // an enchanted book glints whatever it stores
        if (named(stack.get(DataComponentType.STORED_ENCHANTMENTS))) {
            hidden = hidden.without(DataComponentType.STORED_ENCHANTMENTS);
        }
        if (!named(stack.get(DataComponentType.ENCHANTMENTS))) {
            return hidden;
        }
        Boolean glint = hidden.get(DataComponentType.ENCHANTMENT_GLINT_OVERRIDE);
        hidden = hidden.without(DataComponentType.ENCHANTMENTS);
        return glint != null ? hidden : hidden.with(DataComponentType.ENCHANTMENT_GLINT_OVERRIDE, true);
    }

    private static boolean named(@Nullable ItemEnchantments enchantments) {
        return enchantments != null && !enchantments.levels().isEmpty();
    }
}
