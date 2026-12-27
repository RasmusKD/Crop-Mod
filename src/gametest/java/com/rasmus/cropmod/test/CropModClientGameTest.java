package com.rasmus.cropmod.test;

import com.mojang.blaze3d.platform.InputConstants;
import com.rasmus.cropmod.client.HarvestStatistics;
import com.rasmus.cropmod.client.HudDragScreen;
import com.rasmus.cropmod.config.CropModConfig;
import com.rasmus.cropmod.config.CropModModMenuIntegration;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

/** Young crops survive a click and ripe ones are harvested and counted, and the mod's screens open. */
public class CropModClientGameTest implements FabricClientGameTest {

    private static final BlockPos CROP = new BlockPos(0, -60, 1);

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.runOnClient(client -> {
                CropModConfig config = CropModConfig.get();
                config.modEnabled = true;
                config.onlyHarvestFullyGrown = true;
                config.requireHoeToBreakCrops = false;
                config.requireSeedsInInventory = false;
            });
            world.getServer().runCommand("gamemode survival @p");
            world.getServer().runCommand("setblock 0 -61 1 farmland[moisture=7]");
            world.getServer().runCommand("tp @p 0.5 -60 0.5 0 50");

            plant(context, world, "wheat[age=3]");
            click(context);
            check(standing(context), "a young crop must survive the click");
            context.takeScreenshot("cropmod-protected");

            context.runOnClient(client -> CropModConfig.get().requireHoeToBreakCrops = true);
            plant(context, world, "wheat[age=7]");
            click(context);
            check(standing(context), "without a hoe a ripe crop must survive when a hoe is required");

            context.runOnClient(client -> CropModConfig.get().requireHoeToBreakCrops = false);
            click(context);
            check(!standing(context), "a ripe crop must break");
            context.takeScreenshot("cropmod-harvested");

            int counted = context.computeOnClient(client ->
                    HarvestStatistics.getInstance().getSessionCount(Blocks.WHEAT));
            check(counted == 1, "one harvest is counted, not " + counted);

            // The view on a crop that is refused: aligned by "always", left alone by "break".
            plant(context, world, "wheat[age=3]");
            check(snaps(context, CropModConfig.CameraSnapMode.ALWAYS), "always aligns the view on a young crop");
            check(!snaps(context, CropModConfig.CameraSnapMode.BREAK), "break leaves the view on a young crop");
            plant(context, world, "wheat[age=7]");
            check(snaps(context, CropModConfig.CameraSnapMode.ALWAYS), "always aligns the view on a ripe crop");
            context.runOnClient(client -> CropModConfig.get().cameraSnapEnabled = false);

            context.runOnClient(client -> client.setScreenAndShow(new HudDragScreen(null)));
            context.waitForScreen(HudDragScreen.class);
            context.waitTicks(5);
            context.takeScreenshot("cropmod-hud-drag");
            context.runOnClient(client -> client.setScreenAndShow(
                    new CropModModMenuIntegration().getModConfigScreenFactory().create(null)));
            context.waitTicks(10);
            context.takeScreenshot("cropmod-config");
            context.runOnClient(client -> client.setScreenAndShow(null));
            context.waitTicks(5);
        }
    }

    private static void plant(ClientGameTestContext context, TestSingleplayerContext world, String crop) {
        world.getServer().runCommand("setblock 0 -60 1 " + crop);
        context.waitTicks(10);
        check(standing(context), "the crop is planted");
    }

    private static void click(ClientGameTestContext context) {
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(20);
    }

    /** Clicks the crop with the view 5 degrees off and tells whether it was straightened. */
    private static boolean snaps(ClientGameTestContext context, CropModConfig.CameraSnapMode mode) {
        context.runOnClient(client -> {
            CropModConfig.get().cameraSnapEnabled = true;
            CropModConfig.get().cameraSnapMode = mode;
            CropModConfig.get().cameraSnapDirectionMode = CropModConfig.CameraSnapDirectionMode.ALWAYS;
            client.player.setYRot(5.0F);
        });
        context.waitTicks(2);
        click(context);
        return context.computeOnClient(client -> client.player.getYRot() == 0.0F);
    }

    private static boolean standing(ClientGameTestContext context) {
        return context.computeOnClient(client -> client.level.getBlockState(CROP).is(Blocks.WHEAT));
    }

    private static void check(boolean ok, String message) {
        if (!ok) {
            throw new AssertionError(message);
        }
    }
}
