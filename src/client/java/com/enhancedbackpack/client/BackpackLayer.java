package com.enhancedbackpack.client;

import com.enhancedbackpack.EnhancedBackpack;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

/**
 * Dibuja la mochila (el modelo items/backpack*.json) en la espalda de quien la lleve
 * en la ranura de pecho.
 *
 * Medidas del modelo (en pixeles de modelo, 16 = 1 bloque):
 *   - cara pegada a la espalda (correas): x = 4.75
 *   - profundidad total hacia afuera: x 4.75 .. 16  (11 px)
 *   - altura: y 0 .. 15.5, ancho: z 3 .. 13 (10 px), centro del modelo en 8,8,8
 * Con SCALE 0.7 la mochila mide ~10 px de alto, ~7 de ancho y ~8 de fondo:
 * cabe en el torso (8 px de ancho, 12 de alto) sin atravesar los brazos.
 *
 * Ajustes finos: cambia las constantes de abajo.
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public class BackpackLayer extends RenderLayer {
	/** Tamano (1.0 = tamano del modelo). */
	private static final float SCALE = 0.7F;
	/** Altura: positivo baja la mochila, negativo la sube (en bloques). */
	private static final float OFFSET_Y = 0.328F;
	/** Distancia a la espalda: positivo la aleja, negativo la acerca (en bloques). */
	private static final float OFFSET_Z = 0.277F;
	/** Desplazamiento lateral (en bloques). */
	private static final float OFFSET_X = 0.0F;
	/** Giro extra sobre el eje vertical, en grados (90 / 180 / -90 si queda de lado o al reves). */
	private static final float EXTRA_YAW = 0.0F;

	public BackpackLayer(RenderLayerParent parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
			EntityRenderState state, float yRot, float xRot) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;

		// El estado de render de personajes humanoides (jugadores incluidos) trae el item del pecho
		if (!(state instanceof HumanoidRenderState humanoid)) return;
		ItemStack stack = humanoid.chestEquipment;
		// Se reconoce por su id para no depender de la clase BackpackItem
		if (!BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(EnhancedBackpack.id("backpack"))) return;

		ItemStackRenderState item = new ItemStackRenderState();
		mc.getItemModelResolver().updateForTopItem(item, stack, ItemDisplayContext.NONE, mc.level, null, 0);
		if (item.isEmpty()) return;

		poseStack.pushPose();

		// Al agacharse el torso baja y se inclina (valores de HumanoidModel: body.y +3.2 px, xRot 0.5 rad).
		// La mochila hace lo mismo para seguir pegada a la espalda.
		if (humanoid.isCrouching) {
			poseStack.translate(0.0F, 3.2F / 16.0F, 0.0F);
			poseStack.mulPose(new Matrix4f().rotateX(0.5F));
		}

		// Origen de la capa: hombros; +y hacia abajo, +z hacia la espalda
		poseStack.translate(OFFSET_X, OFFSET_Y, OFFSET_Z);
		// cara de las correas hacia el cuerpo, e item boca arriba (la capa tiene +y hacia abajo)
		poseStack.mulPose(new Matrix4f()
				.rotateY((float) Math.toRadians(-90.0F + EXTRA_YAW))
				.rotateX((float) Math.toRadians(180.0F)));
		poseStack.scale(SCALE, SCALE, SCALE);
		item.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}
}
