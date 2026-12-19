package com.theugry.worldalerts.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.theugry.worldalerts.WorldAlertsMod;
import com.theugry.worldalerts.config.WorldAlertsClientConfig;
import com.theugry.worldalerts.registry.WorldAlertProfile;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import java.util.List;

/**
 * Renders the approved compact upper-center World Alerts HUD banner (v0.4-design).
 * <p>
 * Layout & motion follow {@code docs/APPROVED_SPEC.md} and {@code art/references/world-alert-approved.webp/mp4}:
 * <ul>
 *   <li>Top-center anchor, ~38–40% viewport width (responsive up to 45%), ~10–11% height, top inset ~2.5–4%.</li>
 *   <li>OPEN 0.6s symmetric horizontal unfold from center (no text stretch, scissor clipped).</li>
 *   <li>HOLD 4.0s crisp static display.</li>
 *   <li>CLOSE 1.0s fade text before symmetric collapse back to center.</li>
 *   <li>Reduced motion: fade-only at full width.</li>
 * </ul>
 */
public final class WorldAlertHudLayer implements LayeredDraw.Layer {
    public static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(WorldAlertsMod.MOD_ID, "world_alert_banner");

    private static final float MIN_WIDTH_FRACTION = 0.38f;
    private static final float TARGET_WIDTH_FRACTION = 0.39f;
    private static final float MAX_WIDTH_FRACTION = 0.45f;
    private static final float FALLBACK_TOP_INSET_FRACTION = 0.12f;

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null) {
            return;
        }

        boolean screenOpen = mc.screen != null;
        boolean hudHidden = mc.options.hideGui;
        WorldAlertQueue.ActiveAlert active = WorldAlertQueue.tickAndGetActive(screenOpen, hudHidden);
        if (active == null) {
            return;
        }

        WorldAlertProfile profile = active.profile();
        float elapsed = active.elapsedSeconds(System.nanoTime());
        boolean reducedMotion = WorldAlertsClientConfig.REDUCED_MOTION.get();

        MotionState motion = computeMotion(elapsed, profile, reducedMotion);
        if (motion.frameAlpha() <= 0.005f || motion.widthFactor() <= 0.01f) {
            return;
        }

        int screenW = guiGraphics.guiWidth();
        int screenH = guiGraphics.guiHeight();
        Font font = mc.font;

        Component title = Component.translatable(profile.titleTranslationKey());
        Component subtitle = Component.translatable(profile.subtitleTranslationKey());

        int padX = 12;
        int padY = 7;
        int iconGap = 10;

        int targetH = Math.clamp(Math.round(screenH * 0.108f), 34, Math.max(38, Math.round(screenH * 0.14f)));
        int iconSize = Math.clamp(targetH - 12, 20, 32);

        int titleW = font.width(title);
        int subtitleW = font.width(subtitle);
        int neededTextW = Math.max(titleW, subtitleW);
        int desiredFullW = padX * 2 + iconSize + iconGap + neededTextW + 4;

        int minW = Math.round(screenW * MIN_WIDTH_FRACTION);
        int targetW = Math.round(screenW * TARGET_WIDTH_FRACTION);
        int maxW = Math.min(screenW - 24, Math.round(screenW * MAX_WIDTH_FRACTION));
        int fullW = Math.clamp(Math.max(targetW, desiredFullW), Math.min(minW, maxW), Math.max(minW, maxW));
        fullW = Math.min(fullW, screenW - 16);

        int availableTextW = Math.max(48, fullW - (padX * 2 + iconSize + iconGap));
        List<FormattedCharSequence> subtitleLines = font.split(subtitle, availableTextW);
        int visibleSubLines = Math.min(subtitleLines.size(), 2);

        int contentH = font.lineHeight + 3 + (visibleSubLines * (font.lineHeight + 1));
        int fullH = Math.max(targetH, contentH + padY * 2);
        // Never allow banner to approach center crosshair
        int maxSafeBottom = (screenH / 2) - 24;

        float insetFraction = (float) WorldAlertsClientConfig.HUD_TOP_INSET_FRACTION.get().doubleValue();
        if (mc.gui.getBossOverlay().shouldDarkenScreen() || mc.gui.getBossOverlay().shouldCreateWorldFog()) {
            insetFraction = Math.max(insetFraction, FALLBACK_TOP_INSET_FRACTION);
        }
        int computedTopY = Math.max(6, Math.round(screenH * insetFraction));
        if (computedTopY + fullH > maxSafeBottom) {
            computedTopY = Math.max(4, maxSafeBottom - fullH);
        }
        active.lockTopYIfUnset(computedTopY);
        int topY = active.lockedTopY();

        int centerX = screenW / 2;
        int curW = Math.max(12, Math.round(fullW * motion.widthFactor()));
        int curLeft = centerX - (curW / 2);
        int curRight = curLeft + curW;
        int fullLeft = centerX - (fullW / 2);
        int bottomY = topY + fullH;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // 1. Translucent dark charcoal-plum panel + subtle vertical gradient
        int bgTop = applyAlpha(0xDE221B30, motion.frameAlpha());
        int bgBottom = applyAlpha(profile.backgroundArgb(), motion.frameAlpha());
        guiGraphics.fillGradient(curLeft + 1, topY + 1, curRight - 1, bottomY - 1, bgTop, bgBottom);

        // 2. Crisp thin muted-lavender outer frame + subtle inner rim
        int border = applyAlpha(profile.borderArgb(), motion.frameAlpha());
        int innerRim = applyAlpha(profile.innerBorderArgb(), motion.frameAlpha());

        // Top & bottom outer border
        guiGraphics.fill(curLeft + 2, topY, curRight - 2, topY + 1, border);
        guiGraphics.fill(curLeft + 2, bottomY - 1, curRight - 2, bottomY, border);
        // Left & right outer border
        guiGraphics.fill(curLeft, topY + 2, curLeft + 1, bottomY - 2, border);
        guiGraphics.fill(curRight - 1, topY + 2, curRight, bottomY - 2, border);

        // Inner subtle rim
        if (curW > 8) {
            guiGraphics.fill(curLeft + 2, topY + 1, curRight - 2, topY + 2, innerRim);
            guiGraphics.fill(curLeft + 2, bottomY - 2, curRight - 2, bottomY - 1, innerRim);
            guiGraphics.fill(curLeft + 1, topY + 2, curLeft + 2, bottomY - 2, innerRim);
            guiGraphics.fill(curRight - 2, topY + 2, curRight - 1, bottomY - 2, innerRim);
        }

        // 3. Stepped pixel-art corner accents (matching world-alert-approved.webp)
        int corner = applyAlpha(profile.cornerAccentArgb(), motion.frameAlpha());
        drawCornerAccent(guiGraphics, curLeft, topY, 1, 1, corner, border);
        drawCornerAccent(guiGraphics, curRight - 1, topY, -1, 1, corner, border);
        drawCornerAccent(guiGraphics, curLeft, bottomY - 1, 1, -1, corner, border);
        drawCornerAccent(guiGraphics, curRight - 1, bottomY - 1, -1, -1, corner, border);

        // 4. Scissor-clipped interior content (never stretched!)
        if (motion.contentAlpha() > 0.02f && curW > 10) {
            guiGraphics.enableScissor(curLeft + 2, topY + 2, curRight - 2, bottomY - 2);

            int iconX = fullLeft + padX;
            int iconY = topY + (fullH - iconSize) / 2;

            // Subtle restrained purple reveal glow behind emblem
            if (motion.glowAlpha() > 0.01f) {
                int glowColor = applyAlpha((0x44 << 24) | (profile.iconGlowRgb() & 0x00FFFFFF), motion.glowAlpha());
                guiGraphics.fill(iconX - 2, iconY - 2, iconX + iconSize + 2, iconY + iconSize + 2, glowColor);
            }

            // Arcane lunar emblem texture (64x64 RGBA)
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, motion.contentAlpha());
            guiGraphics.blit(profile.iconTexture(), iconX, iconY, iconSize, iconSize, 0.0f, 0.0f, 64, 64, 64, 64);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

            // Native localized text (title + subtitle)
            int textX = iconX + iconSize + iconGap;
            int textBlockH = font.lineHeight + 3 + (visibleSubLines * (font.lineHeight + 1));
            int textStartY = topY + (fullH - textBlockH) / 2;

            int titleColor = withAlpha(profile.titleColorRgb(), motion.contentAlpha());
            int subtitleColor = withAlpha(profile.subtitleColorRgb(), motion.contentAlpha());

            FormattedCharSequence titleSeq = font.width(title) > availableTextW
                    ? font.split(title, availableTextW).getFirst()
                    : title.getVisualOrderText();
            guiGraphics.drawString(font, titleSeq, textX, textStartY, titleColor, true);

            int subY = textStartY + font.lineHeight + 3;
            for (int i = 0; i < visibleSubLines; i++) {
                guiGraphics.drawString(font, subtitleLines.get(i), textX, subY + i * (font.lineHeight + 1), subtitleColor, true);
            }

            guiGraphics.disableScissor();
        }

        RenderSystem.disableBlend();
    }

    private static void drawCornerAccent(GuiGraphics g, int cornerX, int cornerY, int dx, int dy, int accent, int border) {
        // Outer stepped notch pixel + bright lavender corner diamond
        g.fill(cornerX, cornerY, cornerX + 1, cornerY + 1, accent);
        g.fill(cornerX + dx, cornerY, cornerX + dx + 1, cornerY + 1, border);
        g.fill(cornerX, cornerY + dy, cornerX + 1, cornerY + dy + 1, border);
        g.fill(cornerX + dx, cornerY + dy, cornerX + dx + 1, cornerY + dy + 1, accent);
    }

    public record MotionState(float widthFactor, float frameAlpha, float contentAlpha, float glowAlpha) {
    }

    /**
     * Pure, frame-rate independent animation curve calculation (package-private for unit tests).
     */
    public static MotionState computeMotion(float elapsedSeconds, WorldAlertProfile profile, boolean reducedMotion) {
        float open = profile.openSeconds();
        float hold = profile.holdSeconds();
        float close = profile.closeSeconds();
        float total = open + hold + close;

        if (elapsedSeconds < 0.0f || elapsedSeconds >= total) {
            return new MotionState(0.0f, 0.0f, 0.0f, 0.0f);
        }

        if (reducedMotion) {
            if (elapsedSeconds < open) {
                float t = elapsedSeconds / open;
                float a = easeOutCubic(t);
                return new MotionState(1.0f, a, a, a * 0.4f);
            } else if (elapsedSeconds < open + hold) {
                return new MotionState(1.0f, 1.0f, 1.0f, 0.25f);
            } else {
                float t = (elapsedSeconds - open - hold) / close;
                float a = 1.0f - easeInCubic(t);
                return new MotionState(1.0f, a, a, a * 0.2f);
            }
        }

        if (elapsedSeconds < open) {
            float t = elapsedSeconds / open;
            float width = easeOutCubic(t);
            float frameAlpha = Math.clamp(t * 2.5f, 0.0f, 1.0f);
            float contentAlpha = Math.clamp((t - 0.25f) / 0.65f, 0.0f, 1.0f);
            float glowAlpha = (float) Math.sin(t * Math.PI) * 0.85f;
            return new MotionState(width, frameAlpha, contentAlpha, glowAlpha);
        } else if (elapsedSeconds < open + hold) {
            float holdT = (elapsedSeconds - open) / hold;
            float glowAlpha = 0.25f + 0.15f * (float) Math.sin(holdT * Math.PI * 2.0f);
            return new MotionState(1.0f, 1.0f, 1.0f, Math.max(0.0f, glowAlpha));
        } else {
            float t = (elapsedSeconds - open - hold) / close;
            // Fade text/icon cleanly BEFORE collapsing the container
            float contentAlpha = 1.0f - Math.clamp(t / 0.35f, 0.0f, 1.0f);
            float collapseT = Math.clamp((t - 0.22f) / 0.78f, 0.0f, 1.0f);
            float width = 1.0f - easeInCubic(collapseT);
            float frameAlpha = 1.0f - Math.clamp((t - 0.55f) / 0.45f, 0.0f, 1.0f);
            return new MotionState(width, frameAlpha, contentAlpha, contentAlpha * 0.2f);
        }
    }

    private static float easeOutCubic(float t) {
        float c = Math.clamp(t, 0.0f, 1.0f);
        float inv = 1.0f - c;
        return 1.0f - inv * inv * inv;
    }

    private static float easeInCubic(float t) {
        float c = Math.clamp(t, 0.0f, 1.0f);
        return c * c * c;
    }

    private static int applyAlpha(int argb, float factor) {
        int baseA = (argb >>> 24) & 0xFF;
        int scaledA = Math.clamp(Math.round(baseA * factor), 0, 255);
        return (scaledA << 24) | (argb & 0x00FFFFFF);
    }

    private static int withAlpha(int rgb, float alpha) {
        int a = Math.clamp(Math.round(255.0f * alpha), 4, 255);
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
