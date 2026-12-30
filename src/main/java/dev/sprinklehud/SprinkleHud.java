package dev.sprinklehud;

import com.mojang.blaze3d.platform.InputConstants;
import dev.sprinklehud.Config.Feature;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public final class SprinkleHud implements ClientModInitializer {
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
	private final Cps left = new Cps();
	private final Cps right = new Cps();
	private int y;

	@Override
	public void onInitializeClient() {
		Config.load();
		var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sprinklehud", "main"));
		var menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.sprinklehud.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (menu.consumeClick()) {
				if (mc.screen == null) mc.setScreen(new MenuScreen());
			}
		});
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath("sprinklehud", "hud"), this::render);
	}

	private void render(GuiGraphics g, DeltaTracker delta) {
		var mc = Minecraft.getInstance();
		var player = mc.player;
		if (player == null) return;
		var o = mc.options;
		y = 4;

		long now = System.currentTimeMillis();
		int l = left.update(o.keyAttack.isDown(), now);
		int r = right.update(o.keyUse.isDown(), now);

		if (Feature.FPS.on) line(g, "FPS " + mc.getFps());
		if (Feature.PING.on && mc.getConnection() != null) {
			var info = mc.getConnection().getPlayerInfo(player.getUUID());
			if (info != null) line(g, "Ping " + info.getLatency() + " ms");
		}
		if (Feature.COORDS.on) line(g, "XYZ " + player.getBlockX() + " " + player.getBlockY() + " " + player.getBlockZ());
		if (Feature.DIRECTION.on) line(g, "Facing " + player.getDirection().getName());
		if (Feature.CPS.on) line(g, "CPS " + l + " | " + r);
		if (Feature.CLOCK.on) line(g, LocalTime.now().format(TIME));

		if (Feature.KEYS.on) {
			key(g, "W", 26, y, o.keyUp);
			key(g, "A", 4, y + 22, o.keyLeft);
			key(g, "S", 26, y + 22, o.keyDown);
			key(g, "D", 48, y + 22, o.keyRight);
		}

		if (Feature.ARMOR.on) {
			int ay = g.guiHeight() - 90;
			for (var slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
				var stack = player.getItemBySlot(slot);
				if (!stack.isEmpty()) {
					g.renderItem(stack, 4, ay);
					if (stack.isDamageableItem()) {
						g.drawString(mc.font, Integer.toString(stack.getMaxDamage() - stack.getDamageValue()), 24, ay + 4, 0xFFFFFFFF, true);
					}
				}
				ay += 18;
			}
		}
	}

	private void line(GuiGraphics g, String s) {
		g.drawString(Minecraft.getInstance().font, s, 4, y, 0xFFFFFFFF, true);
		y += 11;
	}

	private static void key(GuiGraphics g, String name, int x, int y, KeyMapping k) {
		g.fill(x, y, x + 20, y + 20, k.isDown() ? 0xC0FF77AA : 0x80000000);
		g.drawCenteredString(Minecraft.getInstance().font, name, x + 10, y + 6, 0xFFFFFFFF);
	}
}
