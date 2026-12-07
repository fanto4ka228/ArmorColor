package ru.fanto4ka228.armorcolor.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.fanto4ka228.armorcolor.Highlight;
import ru.fanto4ka228.armorcolor.ModConfig;
import ru.fanto4ka228.armorcolor.TintTextures;

/** Только отрисовка на клиенте: пакеты и предметы не меняются. */
@Mixin(ArmorFeatureRenderer.class)
public class ArmorFeatureRendererMixin {
    @Unique
    private boolean armorcolor$isSelf;

    // Запоминаем, чью броню сейчас рисуют
    @Inject(method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/render/entity/state/BipedEntityRenderState;FF)V",
            at = @At("HEAD"))
    private void armorcolor$captureOwner(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                         BipedEntityRenderState state, float limbAngle, float limbDistance,
                                         CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        armorcolor$isSelf = client.player != null
                && state instanceof PlayerEntityRenderState playerState
                && playerState.id == client.player.getId();
    }

    // Поверх обычной брони рисуем цветной слой той же моделью
    @Inject(method = "renderArmor", at = @At("TAIL"))
    private void armorcolor$overlay(MatrixStack matrices, VertexConsumerProvider vertexConsumers, ItemStack stack,
                                    EquipmentSlot slot, int light, BipedEntityModel<?> model, CallbackInfo ci) {
        if (ModConfig.get().onlySelf && !armorcolor$isSelf) return;
        if (!ArmorFeatureRenderer.hasModel(stack, slot)) return;

        int color = Highlight.colorFor(stack);
        if (color == 0) return;

        Identifier texture = TintTextures.get(slot == EquipmentSlot.LEGS ? "humanoid_leggings" : "humanoid");
        if (texture == null) return;

        model.render(matrices, vertexConsumers.getBuffer(RenderLayer.getArmorCutoutNoCull(texture)),
                light, OverlayTexture.DEFAULT_UV, color);
    }
}
