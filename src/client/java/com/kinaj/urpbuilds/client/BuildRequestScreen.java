package com.kinaj.urpbuilds.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class BuildRequestScreen extends Screen {
	private EditBox queryBox;

	public BuildRequestScreen() {
		super(Component.translatable("gui.urpbuilds.title"));
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int centerY = this.height / 2;

		this.queryBox = new EditBox(this.font, centerX - 140, centerY - 10, 280, 20, Component.literal("query"));
		this.queryBox.setMaxLength(64);
		this.queryBox.setHint(Component.translatable("gui.urpbuilds.hint"));
		this.queryBox.setResponder(value -> {
		});
		this.addRenderableWidget(this.queryBox);
		this.setInitialFocus(this.queryBox);

		this.addRenderableWidget(Button.builder(Component.translatable("gui.urpbuilds.submit"), button -> submit())
				.bounds(centerX - 140, centerY + 20, 130, 20)
				.build());
		this.addRenderableWidget(Button.builder(Component.translatable("gui.urpbuilds.cancel"), button -> onClose())
				.bounds(centerX + 10, centerY + 20, 130, 20)
				.build());
	}

	private void submit() {
		if (this.minecraft == null || this.minecraft.player == null) {
			return;
		}
		String query = this.queryBox.getValue().trim();
		if (query.isEmpty()) {
			return;
		}
		this.minecraft.player.connection.sendCommand("urpbuild " + query);
		this.onClose();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isConfirmation()) {
			submit();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 40, 0xFFFFFF);
		graphics.drawCenteredString(this.font, Component.literal("URPBuilds · Kinaj"), this.width / 2, this.height / 2 - 28, 0xAAAAAA);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
