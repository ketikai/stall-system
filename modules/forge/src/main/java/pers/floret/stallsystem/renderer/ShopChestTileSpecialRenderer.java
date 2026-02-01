package pers.floret.stallsystem.renderer;

import com.google.gson.Gson;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.model.ModelLargeChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.World;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.model.ShopChestModel;
import pers.floret.stallsystem.model.ShopChestTileEntity;
import pers.floret.stallsystem.model.SignData;
import pers.ketikai.minecraft.tags.stallsystem.Tags;
import software.bernie.geckolib3.model.AnimatedGeoModel;

import java.util.*;

/**
 * forge-1.12.2-14.23.5.2859-mdk
 * pers.floret.chestshop
 *
 * @author Floret
 * @since 2024/4/11 9:39
 */
public class ShopChestTileSpecialRenderer extends TileEntitySpecialRenderer<TileEntityChest> {

    private static final ResourceLocation TEXTURE_TRAPPED_DOUBLE = new ResourceLocation("textures/entity/chest/trapped_double.png");
    private static final ResourceLocation TEXTURE_CHRISTMAS_DOUBLE = new ResourceLocation("textures/entity/chest/christmas_double.png");
    private static final ResourceLocation TEXTURE_NORMAL_DOUBLE = new ResourceLocation("textures/entity/chest/normal_double.png");
    private static final ResourceLocation TEXTURE_TRAPPED = new ResourceLocation("textures/entity/chest/trapped.png");
    private static final ResourceLocation TEXTURE_CHRISTMAS = new ResourceLocation("textures/entity/chest/christmas.png");
    private static final ResourceLocation TEXTURE_NORMAL = new ResourceLocation("textures/entity/chest/normal.png");

    public final HashMap<TileEntityChest, SignData> signMap = new HashMap<>();
    private final HashMap<TileEntityChest, List<EntityArmorStand>> armorStandMap = new HashMap<>();
    private final HashMap<TileEntityChest, EntityItem> itemMap = new HashMap<>();

    public ShopChestTileRenderer renderer;
    private final ModelChest simpleChest = new ModelChest();
    private final ModelChest largeChest = new ModelLargeChest();
    private boolean isChristmas;

    public ShopChestTileSpecialRenderer() {
        renderer = new ShopChestTileRenderer();

        Calendar calendar = Calendar.getInstance();

        if (calendar.get(Calendar.MONTH) + 1 == 12 && calendar.get(Calendar.DATE) >= 24 && calendar.get(Calendar.DATE) <= 26) {
            this.isChristmas = true;
        }
    }

    public void render(TileEntityChest te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        GlStateManager.enableDepth();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        int i;

        SignData signData = null;

        if (te.hasWorld()) {

            final TileEntitySign sign = this.getFacingSign(te);

            if (sign != null) {
                final String text = sign.signText[0].getUnformattedText();
                if (text.contains(Tags.ID)) {
                    final Gson gson = new Gson();
                    final String signDataJson = sign.signText[1].getUnformattedText();
                    try {
                        signData = gson.fromJson(signDataJson, SignData.class);
                    }catch (Exception ignored) {
                    }
                }
            }

            final BlockPos pos = te.getPos();

            if (signData != null) {

                final AnimatedGeoModel<ShopChestTileEntity> geoModelProvider = renderer.getGeoModelProvider();
                if (geoModelProvider instanceof ShopChestModel) {
                    ShopChestModel shopChestModel = (ShopChestModel) geoModelProvider;
                    shopChestModel.key = signData.getModelName();
                }

                if (!this.signMap.containsKey(te) || !signData.equals(this.signMap.get(te))) {
                    if (!this.armorStandMap.containsKey(te)) {
                        List<EntityArmorStand> stands = new ArrayList<>();

                        double standY = pos.getY() + 0.5 + signData.getInfoOffsetY();
                        final List<String> info = new ArrayList<>(signData.getInfo());

                        final World world = te.getWorld();


                        final String count = sign.signText[2].getUnformattedText();

                        for (String s : info) {
                            s = s.replace("{amount}", count);
                            final EntityArmorStand stand = new EntityArmorStand(world,
                                    pos.getX() + 0.5, standY, pos.getZ() + 0.5);
                            stand.setNoGravity(true);
                            stand.setInvisible(true);
                            stand.setCustomNameTag(s);
                            stand.setAlwaysRenderNameTag(true);
                            world.spawnEntity(stand);
                            standY = standY - 0.3;
                            stands.add(stand);
                        }
                        this.armorStandMap.put(te, stands);
                    }else {
                        final List<EntityArmorStand> stands = this.armorStandMap.get(te);
                        final List<String> info = new ArrayList<>(signData.getInfo());
                        final String count = sign.signText[2].getUnformattedText();
                        for (int j = 0; j < info.size(); j++) {
                            String s = info.get(j);
                            s = s.replace("{amount}", count);
                            final EntityArmorStand stand = stands.get(j);
                            stand.setCustomNameTag(s);
                        }
                    }

                    if (!this.itemMap.containsKey(te)) {
                        final EntityItem entityItem = signData.createEntityItem(te.getWorld(),
                                pos.getX() + 0.5, pos.getY() + 1 + signData.getItemOffsetY(), pos.getZ() + 0.5);
                        if (entityItem != null) {
                            entityItem.setEntityInvulnerable(true);
                            entityItem.setNoDespawn();
                            entityItem.setNoGravity(true);
                            entityItem.motionX = 0;
                            entityItem.motionY = 0;
                            entityItem.motionZ = 0;
                            entityItem.width = 0.25F * 1.2F;
                            entityItem.height = 0.25F * 1.2F;
                            te.getWorld().spawnEntity(entityItem);
                            this.itemMap.put(te, entityItem);
                        }
                    }else {
                        final ItemStack itemStack = signData.getItemStack();
                        final EntityItem entityItem = this.itemMap.get(te);
                        entityItem.setItem(itemStack);
                    }
                }
                this.signMap.put(te, signData);
            }

            Block block = te.getBlockType();
            i = te.getBlockMetadata();


            if (block instanceof BlockChest && i == 0) {
                final BlockChest blockChest = (BlockChest) block;
                blockChest.checkForSurroundingChests(te.getWorld(), pos, te.getWorld().getBlockState(pos));
                i = te.getBlockMetadata();
            }

            te.checkForAdjacentChests();
        } else {
            i = 0;
        }

        final HashMap<TileEntityChest, List<EntityArmorStand>> map = new HashMap<>(this.armorStandMap);
        for (Map.Entry<TileEntityChest, List<EntityArmorStand>> entry : map.entrySet()) {
            final TileEntityChest tile = entry.getKey();
            final IBlockState blockState = tile.getWorld().getBlockState(tile.getPos());
            if (blockState.getMaterial().equals(Material.AIR)) {
                final List<EntityArmorStand> stands = this.armorStandMap.get(tile);
                for (EntityArmorStand stand : stands) {
                    final World world = stand.getEntityWorld();
                    world.removeEntity(stand);
                }
                this.armorStandMap.remove(tile);

                if (this.itemMap.containsKey(tile)) {
                    final EntityItem entityItem = this.itemMap.get(tile);
                    entityItem.getEntityWorld().removeEntity(entityItem);
                    this.itemMap.remove(tile);
                }
            }
        }

        final float tempAlpha = signData != null ? 0.0F : alpha;

        if (te.adjacentChestZNeg == null && te.adjacentChestXNeg == null) {
            ModelChest modelchest;

            if (te.adjacentChestXPos == null && te.adjacentChestZPos == null) {
                modelchest = this.simpleChest;

                if (destroyStage >= 0) {
                    this.bindTexture(DESTROY_STAGES[destroyStage]);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.scale(4.0F, 4.0F, 1.0F);
                    GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
                    GlStateManager.matrixMode(5888);
                } else if (this.isChristmas) {
                    this.bindTexture(TEXTURE_CHRISTMAS);
                } else if (te.getChestType() == BlockChest.Type.TRAP) {
                    this.bindTexture(TEXTURE_TRAPPED);
                }
                else {
                    this.bindTexture(TEXTURE_NORMAL);
                }
            } else {
                modelchest = this.largeChest;

                if (destroyStage >= 0) {
                    this.bindTexture(DESTROY_STAGES[destroyStage]);
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.scale(8.0F, 4.0F, 1.0F);
                    GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
                    GlStateManager.matrixMode(5888);
                } else if (this.isChristmas) {
                    this.bindTexture(TEXTURE_CHRISTMAS_DOUBLE);
                } else if (te.getChestType() == BlockChest.Type.TRAP) {
                    this.bindTexture(TEXTURE_TRAPPED_DOUBLE);
                } else {
                    this.bindTexture(TEXTURE_NORMAL_DOUBLE);
                }
            }
            if (signData != null) {
                renderer.render(te, x, y, z, partialTicks, destroyStage);
            }

            GlStateManager.pushMatrix();
            GlStateManager.enableRescaleNormal();

            if (destroyStage < 0) {
                GlStateManager.color(1.0F, 1.0F, 1.0F, tempAlpha);
            }

            GlStateManager.translate((float)x, (float)y + 1.0F, (float)z + 1.0F);
            GlStateManager.scale(1.0F, -1.0F, -1.0F);
            GlStateManager.translate(0.5F, 0.5F, 0.5F);
            int j = 0;

            if (i == 2) {
                j = 180;
            }

            if (i == 3) {
                j = 0;
            }

            if (i == 4) {
                j = 90;
            }

            if (i == 5) {
                j = -90;
            }

            if (i == 2 && te.adjacentChestXPos != null) {
                GlStateManager.translate(1.0F, 0.0F, 0.0F);
            }

            if (i == 5 && te.adjacentChestZPos != null) {
                GlStateManager.translate(0.0F, 0.0F, -1.0F);
            }

            GlStateManager.rotate((float)j, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(-0.5F, -0.5F, -0.5F);
            final float f = this.getF(te, partialTicks);
            modelchest.chestLid.rotateAngleX = -(f * ((float)Math.PI / 2F));
            modelchest.renderAll();
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, tempAlpha);

            if (destroyStage >= 0) {
                GlStateManager.matrixMode(5890);
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5888);
            }
        }
    }


    private float getF(TileEntityChest te, float partialTicks) {
        float f = te.prevLidAngle + (te.lidAngle - te.prevLidAngle) * partialTicks;

        if (te.adjacentChestZNeg != null) {
            float f1 = te.adjacentChestZNeg.prevLidAngle + (te.adjacentChestZNeg.lidAngle - te.adjacentChestZNeg.prevLidAngle) * partialTicks;

            if (f1 > f) {
                f = f1;
            }
        }

        if (te.adjacentChestXNeg != null) {
            float f2 = te.adjacentChestXNeg.prevLidAngle + (te.adjacentChestXNeg.lidAngle - te.adjacentChestXNeg.prevLidAngle) * partialTicks;

            if (f2 > f) {
                f = f2;
            }
        }

        f = 1.0F - f;
        f = 1.0F - f * f * f;
        return f;
    }


    public TileEntitySign getFacingSign(TileEntityChest te) {
        final EnumFacing facing = this.getFacing(te);
        final World world = te.getWorld();

        final BlockPos offsetPos = te.getPos().offset(facing);
        final IBlockState state = world.getBlockState(offsetPos);
        final Block block = state.getBlock();

        // 检查方块是否为告示牌
        if (block instanceof BlockSign) {
            // 获取对应位置的TileEntity（告示牌实体）
            final TileEntity tileEntity = world.getTileEntity(offsetPos);
            if (tileEntity instanceof TileEntitySign) {
                final TileEntitySign sign = (TileEntitySign) tileEntity;
                if (this.getFacing(sign).equals(facing)) {
                    return sign;
                }
            }
        }
        return null;
    }

    private EnumFacing getFacing(TileEntity tile) {
        IBlockState blockState = tile.getWorld().getBlockState(tile.getPos());

        if (blockState.getPropertyKeys().contains(BlockHorizontal.FACING)) {
            return blockState.getValue(BlockHorizontal.FACING);
        } else if (blockState.getPropertyKeys().contains(BlockDirectional.FACING)) {
            return blockState.getValue(BlockDirectional.FACING);
        } else {
            return EnumFacing.NORTH;
        }
    }

//    private EnumFacing getFacing(TileEntitySign tile) {
//        IBlockState blockState = tile.getWorld().getBlockState(tile.getPos());
//
//        if (blockState.getPropertyKeys().contains(BlockHorizontal.FACING)) {
//            return blockState.getValue(BlockHorizontal.FACING);
//        } else if (blockState.getPropertyKeys().contains(BlockDirectional.FACING)) {
//            return blockState.getValue(BlockDirectional.FACING);
//        } else {
//            return EnumFacing.NORTH;
//        }
//    }
}
