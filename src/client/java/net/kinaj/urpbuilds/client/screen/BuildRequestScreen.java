package net.kinaj.urpbuilds.client.screen;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.kinaj.urpbuilds.build.SmartBuildResolver;
import net.kinaj.urpbuilds.client.URPBuildsClient;
import net.kinaj.urpbuilds.network.BuildRequestPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class BuildRequestScreen extends Screen {
	private static final int PANEL_WIDTH = 320;
	private static final int PANEL_HEIGHT = 220;
	private static final int EXAMPLE_COLUMNS = 2;

	private EditBox requestField;
	private final List<String> examples = SmartBuildResolver.examples().stream()
			.filter(example -> example.length() >= 3)
			.distinct()
			.limit(24)
			.toList();

	public BuildRequestScreen() {
		super(Component.translatable("screen.urpbuilds.title"));
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_WIDTH) / 2;
		int top = (this.height - PANEL_HEIGHT) / 2;

		this.requestField = new EditBox(this.font, left + 16, top + 52, PANEL_WIDTH - 32, 20, Component.translatable("screen.urpbuilds.input"));
		this.requestField.setMaxLength(64);
		this.requestField.setHint(Component.translatable("screen.urpbuilds.hint"));
		this.requestField.setFocused(true);
		this.addRenderableWidget(this.requestField);
		this.setInitialFocus(this.requestField);

		this.addRenderableWidget(Button.builder(Component.translatable("screen.urpbuilds.build"), button -> submit())
				.bounds(left + 16, top + PANEL_HEIGHT - 36, 140, 20)
				.build());

		this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> this.onClose())
				.bounds(left + PANEL_WIDTH - 156, top + PANEL_HEIGHT - 36, 140, 20)
				.build());

		int exampleTop = top + 84;
		int columnWidth = (PANEL_WIDTH - 40) / EXAMPLE_COLUMNS;
		for (int i = 0; i < examples.size(); i++) {
			String example = examples.get(i);
			int column = i % EXAMPLE_COLUMNS;
			int row = i / EXAMPLE_COLUMNS;
			int x = left + 16 + column * (columnWidth + 8);
			int y = exampleTop + row * 22;
			if (y > top + PANEL_HEIGHT - 48) {
				break;
			}
			this.addRenderableWidget(Button.builder(Component.literal(example), button -> {
				this.requestField.setValue(example);
				this.requestField.setCursorPosition(example.length());
			}).bounds(x, y, columnWidth, 18).build());
		}
	}

	private void submit() {
		String request = this.requestField.getValue().trim();
		if (request.isEmpty()) {
			return;
		}

		if (ClientPlayNetworking.canSend(BuildRequestPayload.TYPE)) {
			URPBuildsClient.sendBuildRequest(request);
		}

		if (this.minecraft != null && this.minecraft.player != null) {
			this.minecraft.player.displayClientMessage(
					Component.translatable("screen.urpbuilds.sent", request),
					false
			);
		}

		this.onClose();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		this.renderTransparentBackground(graphics);

		int left = (this.width - PANEL_WIDTH) / 2;
		int top = (this.height - PANEL_HEIGHT) / 2;

		graphics.fill(left - 2, top - 2, left + PANEL_WIDTH + 2, top + PANEL_HEIGHT + 2, 0xFF1A1A2E);
		graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0101020);
		graphics.fill(left, top, left + PANEL_WIDTH, top + 28, 0xFF2D5AA0);

		graphics.drawCenteredString(this.font, this.title, this.width / 2, top + 9, 0xFFFFFF);
		graphics.drawString(this.font, Component.translatable("screen.urpbuilds.subtitle"), left + 16, top + 36, 0xB0B0B0);
		graphics.drawString(this.font, Component.translatable("screen.urpbuilds.examples"), left + 16, top + 74, 0x8FA8D8);

		super.render(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean keyPressed(KeyEvent keyEvent) {
		if (keyEvent.key() == GLFW.GLFW_KEY_ENTER || keyEvent.key() == GLFW.GLFW_KEY_KP_ENTER) {
			this.submit();
			return true;
		}
		return super.keyPressed(keyEvent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
