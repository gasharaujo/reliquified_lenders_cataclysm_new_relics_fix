package dev.codex.rlcnrf.legacy;

import it.hurts.sskirillss.relics.utils.EntityUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;

/** Keeps the original modifier ID so existing equipment effects can still be removed. */
public final class LegacyEntityAttributes {
    private LegacyEntityAttributes() {
    }

    public static void resetAttribute(LivingEntity entity, ItemStack stack, Holder<Attribute> attribute,
                                      float amount, Operation operation) {
        EntityUtils.resetAttribute(entity, attribute, amount, operation, attributeId(stack, attribute));
    }

    public static void removeAttribute(LivingEntity entity, ItemStack stack, Holder<Attribute> attribute,
                                       Operation operation) {
        EntityUtils.removeAttribute(entity, attribute, operation, attributeId(stack, attribute));
    }

    private static ResourceLocation attributeId(ItemStack stack, Holder<Attribute> attribute) {
        String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        String name = BuiltInRegistries.ATTRIBUTE.getKey(attribute.value()).getPath();
        return ResourceLocation.fromNamespaceAndPath("relics", item + "_" + name);
    }
}
