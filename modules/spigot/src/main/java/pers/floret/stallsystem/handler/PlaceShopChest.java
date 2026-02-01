package pers.floret.stallsystem.handler;

//import ink.star.shop.plugin.api.PlayerProfileHelper;
//import ink.star.shop.plugin.api.player.PlayerProfile;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.craftbukkit.v1_12_R1.CraftChunk;
import org.bukkit.craftbukkit.v1_12_R1.block.CraftBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import pers.floret.shinycore.script.function.VarBindings;
import pers.floret.shinycore.util.nms.ItemUtils;
import pers.floret.shinycore.util.nms.NBTUtils;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.config.ConfigManager;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.database.IStorage;
import pers.floret.stallsystem.shop.Shop;
import pers.floret.stallsystem.shop.ShopManager;
import pers.floret.stallsystem.shop.ShopProfile;
import pers.floret.stallsystem.shop.SignData;
import pers.floret.stallsystem.util.BlockUtils;
import pers.floret.stallsystem.util.FacingUtils;
import pers.floret.stallsystem.util.Logger;
import pers.ketikai.minecraft.tags.stallsystem.Tags;

import java.util.UUID;

/**
 * ChestShop
 * pers.floret.stallsystem.handle
 *
 * @author Floret
 * @since 2024/4/13 20:36
 */
public class PlaceShopChest implements IHandler {

    @Override
    public boolean handle(PlayerInteractEvent e) {
        final Block block = e.getClickedBlock();
        final BlockFace blockFace = e.getBlockFace();
        final Block chestBlock = block.getRelative(blockFace);

        final ItemStack itemStack = e.getItem();
        final ConfigManager cm = StallSystem.getIns().getConfigManager();
        final String shopItemNBT = cm.getShopItemNBT();
        final String shopKey = NBTUtils.getString(itemStack, shopItemNBT);
        if (shopKey == null) {
            return false;
        }
        final ShopManager sm = StallSystem.getIns().getShopManager();
        final Shop shop = sm.getShops().get(shopKey);
        if (shop == null) {
            return false;
        }

        final Player player = e.getPlayer();

        final Block downBlock = chestBlock.getRelative(BlockFace.DOWN);
        final Block upBlock = chestBlock.getRelative(BlockFace.UP);
        final Block westBlock = chestBlock.getRelative(BlockFace.WEST);
        final Block southBlock = chestBlock.getRelative(BlockFace.SOUTH);
        final Block northBlock = chestBlock.getRelative(BlockFace.NORTH);
        final Block estBlock = chestBlock.getRelative(BlockFace.EAST);

        for (String s : cm.getWorldBlackList()) {
            if (player.getWorld().getName().equals(s)) {
                Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_39));
                return false;
            }
        }

        if (upBlock.getType() != Material.AIR || chestBlock.getType() != Material.AIR) {
            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_7));
            return false;
        }

        if (!downBlock.getType().isSolid()) {
            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_10));
            return false;
        }

        if (BlockUtils.blockIsShop(westBlock) ||
                BlockUtils.blockIsShop(southBlock) ||
                BlockUtils.blockIsShop(northBlock) ||
                BlockUtils.blockIsShop(estBlock)) {
            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_12));
            return false;
        }

        final VarBindings varBindings = new VarBindings("sender", player.getName());
        if (!shop.getPlaceCondition().run(varBindings, true)) {
            return false;
        }

        double playerYaw = (player.getLocation().getYaw() + 180) % 360;
        if (playerYaw < 0) {
            playerYaw += 360.0;
        }

        final BlockFace chestFacing = FacingUtils.getFacingFromPlayerYaw(playerYaw);

        if (BlockUtils.isShopSign(chestBlock.getRelative(chestFacing))) {
            Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_13));
            return false;
        }

        final CraftChunk craftChunk = (CraftChunk) chestBlock.getChunk();
        final World world = craftChunk.getHandle().getWorld();

        chestBlock.setType(Material.CHEST);

        FacingUtils.setChestFacing(chestBlock, chestFacing);

        final EnumDirection enumDirection = CraftBlock.blockFaceToNotch(chestFacing);
        final BlockPosition position = new BlockPosition(chestBlock.getX(), chestBlock.getY(), chestBlock.getZ());
        final BlockPosition shift = position.shift(enumDirection);
        final IBlockData type = world.getType(position);
        boolean a = type.getBlock().a(world, position);
        final BlockPosition down = a ? shift.down() : shift;
        final IBlockData wallBlockData = Blocks.WALL_SIGN.getBlockData().set(BlockWallSign.FACING, enumDirection);
        world.setTypeAndData(down, wallBlockData, 11);
        final TileEntity tileEntity = world.getTileEntity(down);
        if (tileEntity instanceof TileEntitySign) {
            final TileEntitySign sign = (TileEntitySign) tileEntity;
            final SignData signData = shop.getSignData(player, new ItemStack(Material.AIR), -1, -1);
            final String signDataJson = StallSystem.getIns().getGson().toJson(signData).replaceAll("§", "&");

            final ItemStack clone = itemStack.clone();
            clone.setAmount(1);
            final String itemJson = ItemUtils.itemToJson(clone).replaceAll("§", "&");
            final ShopProfile shopProfile = new ShopProfile(player.getUniqueId(), shopKey, -1, -1, itemJson);
            final String uuid = UUID.randomUUID().toString();

            sign.lines[0] = new ChatComponentText(Tags.ID);
            sign.lines[1] = new ChatComponentText(signDataJson);
            sign.lines[2] = new ChatComponentText(String.valueOf(signData.getCount((Chest) chestBlock.getState())));
            sign.lines[3] = new ChatComponentText(uuid + "<->" + player.getUniqueId().toString());
            sign.update();

            StallSystem.getIns().getStorage().setTagAsync(player, uuid, shopProfile, new IStorage.Callback<ShopProfile>() {
                @Override
                public void onResult(ShopProfile res) {
                    StallSystem.getIns().getDataManager().getPlayerTags().get(player.getUniqueId()).put(uuid, shopProfile);
                    ItemUtils.takeAmount(itemStack, 1);
                    Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_8));
                }

                @Override
                public void onFail() {
                    world.setAir(sign.getPosition());
                    chestBlock.setType(Material.AIR);
                    Logger.log(player, StallSystem.getIns().getMessageManager().get(MsgNode.MESSAGE_40));
                }
            });

        }
        return true;
    }


}
