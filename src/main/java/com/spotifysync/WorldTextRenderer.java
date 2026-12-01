package com.spotifysync;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

/**
 * Draws the current lyric line floating above the player's head, always
 * facing the camera (a "billboard"), similar to a player name tag but bigger.
 */
public class WorldTextRenderer {
    private static final float HEIGHT_OFFSET = 3.2f;
    private static final float SCALE = 0.045f;

    public static void render(WorldRenderContext context) {
        Config config = Config.INSTANCE;
        if (!config.enabled) return;
        String line = PlaybackState.currentLine;
        if (line == null || line.isBlank()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        Entity camEntity = mc.cameraEntity;
        if (camEntity == null) return;

        Vec3d camPos = context.camera().getPos();
        double x = camEntity.getX() - camPos.x;
        double y = camEntity.getY() - camPos.y + HEIGHT_OFFSET;
        double z = camEntity.getZ() - camPos.z;

        MatrixStack matrices = context.matrixStack();
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(context.camera().getRotation()); // billboard: face the camera
        matrices.scale(-SCALE, -SCALE, SCALE);

        TextRenderer tr = mc.textRenderer;
        Identifier font = config.altFont ? Identifier.ofVanilla("alt") : Identifier.ofVanilla("default");
        Text text = Text.literal(line).setStyle(Style.EMPTY.withFont(font));
        int width = tr.getWidth(text);
        int color = TextColor.from(config.colorName).argb;

        VertexConsumerProvider.Immediate vcp = mc.getBufferBuilders().getEntityVertexConsumers();
        tr.draw(text, -width / 2f, 0, color, false, matrices.peek().getPositionMatrix(),
                vcp, TextRenderer.TextLayerType.NORMAL, 0x40000000, 0xF000F0);
        vcp.draw();

        matrices.pop();
    }
}
