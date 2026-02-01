package pers.floret.stallsystem.renderer;

import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import org.lwjgl.opengl.GL11;
import pers.floret.stallsystem.model.ShopChestModel;
import pers.floret.stallsystem.model.ShopChestTileEntity;
import software.bernie.geckolib3.core.util.Color;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.renderers.geo.GeoBlockRenderer;

public class ShopChestTileRenderer extends GeoBlockRenderer<ShopChestTileEntity> {


    public ShopChestTileRenderer() {
        super(new ShopChestModel());
    }

    public void render(TileEntityChest te, double x, double y, double z, float partialTicks, int destroyStage) {
        GeoModel model = this.getGeoModelProvider().getModel(this.getGeoModelProvider().getModelLocation(null));

        if (model == null) {
            return;
        }
        int light = te.getWorld().getCombinedLight(te.getPos(), 0);
        int lx = light % 65536;
        int ly = light / 65536;

        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        OpenGlHelper.setLightmapTextureCoords(GL11.GL_TEXTURE_2D, lx, ly);
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.translate(0, 0.01f, 0);
        GlStateManager.translate(0.5, 0, 0.5);


        this.rotateBlock(this.getFacing(te));

        Minecraft.getMinecraft().renderEngine.bindTexture(this.getGeoModelProvider().getTextureLocation(null));
        Color renderColor = getRenderColor(te, partialTicks);
        render(model, te, partialTicks, (float) renderColor.getRed() / 255f, (float) renderColor.getGreen() / 255f,
                (float) renderColor.getBlue() / 255f, (float) renderColor.getAlpha() / 255);
        GlStateManager.popMatrix();
    }

    private EnumFacing getFacing(TileEntityChest tile) {
        IBlockState blockState = tile.getWorld().getBlockState(tile.getPos());

        if (blockState.getPropertyKeys().contains(BlockHorizontal.FACING)) {
            return blockState.getValue(BlockHorizontal.FACING);
        } else if (blockState.getPropertyKeys().contains(BlockDirectional.FACING)) {
            return blockState.getValue(BlockDirectional.FACING);
        } else {
            return EnumFacing.NORTH;
        }
    }

    public Color getRenderColor(TileEntity animatable, float partialTicks) {
        return Color.ofRGBA(255, 255, 255, 255);
    }

    public void render(GeoModel model, TileEntity tile, float partialTicks, float red, float green, float blue, float alpha) {
        GlStateManager.disableCull();
        GlStateManager.enableRescaleNormal();
        renderEarly(null, partialTicks, red, green, blue, alpha);

        renderLate(null, partialTicks, red, green, blue, alpha);

        BufferBuilder builder = Tessellator.getInstance().getBuffer();

        builder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);

        // Render all top level bones
        for (GeoBone group : model.topLevelBones) {
            renderRecursively(builder, group, red, green, blue, alpha);
        }

        Tessellator.getInstance().draw();

        renderAfter(null, partialTicks, red, green, blue, alpha);
        GlStateManager.disableRescaleNormal();
        GlStateManager.enableCull();
    }
}
