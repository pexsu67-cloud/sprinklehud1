package dev.sprinklehud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class MenuScreen extends Screen {
	MenuScreen() { super(Component.literal("SprinkleHUD")); }

	@Override
	protected void init() {
		int y = height / 2 - 70;
		for (var f : Config.Feature.values()) {
			addRenderableWidget(Button.builder(text(f), b -> {
				f.on = !f.on;
				b.setMessage(text(f));
			}).bounds(width / 2 - 80, y, 160, 20).build());
			y += 22;
		}
	}

	private static Component text(Config.Feature f) {
		return Component.literal(f.label + ": " + (f.on ? "ON" : "OFF"));
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		g.drawCenteredString(font, title, width / 2, height / 2 - 86, 0xFFFFFFFF);
	}

	@Override
	public void removed() { Config.save(); }

	@Override
	public boolean isPauseScreen() { return false; }
}
