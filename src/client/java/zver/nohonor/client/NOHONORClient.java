package zver.nohonor.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.VaultRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.network.chat.Component;
import zver.nohonor.block.entity.ModBlockEntities;
import zver.nohonor.client.block.entity.custom.renderer.PedestalBlockEntityRenderer;
import zver.nohonor.client.entity.ModEntityModelLayers;
import zver.nohonor.client.entity.boat.ModBoatRenderer;
import zver.nohonor.client.entity.custom.flying_loot.FlyingLootRenderer;
import zver.nohonor.client.entity.custom.gnome.GnomeEntityRenderer;
import zver.nohonor.client.avatar_layers.hanahaki.HanahakiModelLayers;
import zver.nohonor.client.avatar_layers.hanahaki.model.HanahakiModel;
import zver.nohonor.client.entity.custom.rising_block.RisingBlockRenderer;
import zver.nohonor.client.hud.tenacity.ModHudElements;
import zver.nohonor.client.avatar_layers.reflection.ReflectionArmorLayer;
import zver.nohonor.client.avatar_layers.reflection.ReflectionModelLayers;
import zver.nohonor.client.avatar_layers.reflection.model.ReflectionModel;
import zver.nohonor.client.keymapping.ModKeyMappings;
import zver.nohonor.client.menu.custom.arc_crucible.ArcCrucibleScreen;
import zver.nohonor.client.menu.custom.arc_phantamat.ArcPhantamatScreen;
import zver.nohonor.client.menu.custom.protocol.ProtocolScreen;
import zver.nohonor.menu.ModMenuTypes;
import zver.nohonor.entity.ModEntityTypes;
import zver.nohonor.networking.packet.ModPayloadC2S;
import zver.nohonor.networking.packet.OpenProtocolMenuC2S;
import zver.nohonor.networking.packet.QuickStackRequestC2S;
import zver.nohonor.particle.ModParticleFactories;

public class NOHONORClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		//          |
		//         \|/
		// Эта точка входа подходит для настройки логики, специфичной для клиента, например, для рендеринга.
		BlockEntityRenderers.register(ModBlockEntities.PEDESTAL_BE, PedestalBlockEntityRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.GOLDEN_VAULT_BE, VaultRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.VOIDED_VAULT_BE, VaultRenderer::new);

		ModParticleFactories.initialize();

		ModEntityModelLayers.initialize();
		ModBoatRenderer.initialize();
		EntityRendererRegistry.register(ModEntityTypes.RISING_BLOCK, RisingBlockRenderer::new);
		ModelLayerRegistry.registerModelLayer(HanahakiModelLayers.BASE, HanahakiModel::createBaseLayer);//я не уверен что так должно быть
		ModelLayerRegistry.registerModelLayer(ReflectionModelLayers.SHROUD, ReflectionModel::createBodyLayer);
				EntityRenderers.register(ModEntityTypes.GNOME, GnomeEntityRenderer::new);// 			и здесь я тоже не уверен что верно сделал
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof AvatarRenderer playerRenderer) {
				registrationHelper.register(new ReflectionArmorLayer<>(playerRenderer, context));
			}
		});
		EntityRendererRegistry.register(ModEntityTypes.FLYING_LOOT, FlyingLootRenderer::new);

		ModFluidRendering.initialize();

		ModHudElements.initialize();

		ModKeyMappings.initialize();

		ModMenuTypes.initialize();
		MenuScreens.register(ModMenuTypes.PROTOCOL_MENU, ProtocolScreen::new);
		MenuScreens.register(ModMenuTypes.ARC_CRUCIBLE_MENU, ArcCrucibleScreen::new);
		MenuScreens.register(ModMenuTypes.ARC_PHANTAMAT_MENU, ArcPhantamatScreen::new);

		//ModItemDecorators.initialize();

		ClientTickEvents.END_CLIENT_TICK.register(NOHONORClient::onEndTick);

	}

	public static void onEndTick(Minecraft client) {
		while(ModKeyMappings.PROTOCOL_MENU_KEYMAPPING.consumeClick()) {
			ClientPlayNetworking.send(OpenProtocolMenuC2S.INSTANCE);
			client.player.sendSystemMessage(Component.literal("TEST TEST Protocol"));
			ClientPlayNetworking.send(new ModPayloadC2S("TEST NETWORK", 13));
		}
		while (ModKeyMappings.QUICK_STACK_KEYMAPPING.consumeClick()) {
			ClientPlayNetworking.send(QuickStackRequestC2S.INSTANCE);
		}
	}

}