package dev.spake404.epm.skill.sandevistan.client.filter;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.spake404.epm.EPM;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

@Mod.EventBusSubscriber(modid = EPM.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SandevistanMaskRenderTypes extends RenderType {
	private static final Map<ResourceLocation, RenderType> ENTITY_MASKS = new HashMap<>();
	private static ShaderInstance maskShader;
	private static final ShaderStateShard MASK_SHADER = new ShaderStateShard(() -> maskShader);
	private static final TransparencyStateShard MASK_TRANSPARENCY = new TransparencyStateShard(
			"epm_mask_max_alpha",
			() -> {
				RenderSystem.enableBlend();
				RenderSystem.blendFunc(GL11.GL_ONE, GL11.GL_ONE);
				RenderSystem.blendEquation(GL14.GL_MAX);
			},
			() -> {
				RenderSystem.blendEquation(GL14.GL_FUNC_ADD);
				RenderSystem.disableBlend();
				RenderSystem.defaultBlendFunc();
			});
	private static final RenderType ITEM_MASK = createMask(InventoryMenu.BLOCK_ATLAS, VertexFormat.Mode.QUADS);

	private SandevistanMaskRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
			boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
		super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
	}

	@SubscribeEvent
	public static void registerShaders(RegisterShadersEvent event) {
		ENTITY_MASKS.clear();
		maskShader = null;
		try {
			event.registerShader(new ShaderInstance(event.getResourceProvider(),
					ResourceLocation.fromNamespaceAndPath(EPM.MODID, "sandevistan_mask"), DefaultVertexFormat.POSITION_TEX),
					shader -> maskShader = shader);
		} catch (IOException exception) {
			EPM.LOGGER.warn("Sandevistan mask shader unavailable; using the original afterimage mask renderer", exception);
		}
	}

	public static boolean isReady() {
		return maskShader != null;
	}

	public static RenderType entityMask(ResourceLocation texture) {
		return ENTITY_MASKS.computeIfAbsent(texture, location -> createMask(location, VertexFormat.Mode.TRIANGLES));
	}

	public static RenderType itemMask() {
		return ITEM_MASK;
	}

	private static RenderType createMask(ResourceLocation texture, VertexFormat.Mode mode) {
		return create("epm_sandevistan_mask_" + mode.name().toLowerCase(java.util.Locale.ROOT),
				DefaultVertexFormat.POSITION_TEX, mode, 256, false, false,
				CompositeState.builder()
						.setShaderState(MASK_SHADER)
						.setTextureState(new TextureStateShard(texture, false, false))
						.setTransparencyState(MASK_TRANSPARENCY)
						.setDepthTestState(LEQUAL_DEPTH_TEST)
						.setWriteMaskState(COLOR_WRITE)
						.createCompositeState(false));
	}
}
