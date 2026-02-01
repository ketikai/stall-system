package pers.floret.stallsystem;

import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import pers.floret.stallsystem.renderer.ShopChestTileSpecialRenderer;
import pers.floret.stallsystem.renderer.ShopSignTileSpecialRenderer;
import pers.floret.stallsystem.packet.ForgePacketChannel;
import pers.ketikai.minecraft.tags.stallsystem.Tags;
import software.bernie.geckolib3.GeckoLib;

import java.util.Objects;

@Mod(modid = Tags.ID, name = Tags.NAME, version = Tags.VERSION)
public class StallSystem {

    private static volatile ForgePacketChannel channel;

    @NotNull
    public static ForgePacketChannel channel() {
        return Objects.requireNonNull(channel);
    }
    public static Logger logger;


    @SideOnly(Side.CLIENT)
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        logger.log(Level.INFO, "[StallSystem] 摆摊系统模组启动成功!");
        channel = new ForgePacketChannel(Tags.ID);
    }

    @SideOnly(Side.CLIENT)
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GeckoLib.initialize();
        final ShopChestTileSpecialRenderer renderer = new ShopChestTileSpecialRenderer();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityChest.class, renderer);
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySign.class, new ShopSignTileSpecialRenderer());
        MinecraftForge.EVENT_BUS.register(this);
        logger.log(Level.INFO, "[StallSystem] 模型渲染器绑定成功!");
    }

    @SideOnly(Side.CLIENT)
    @Mod.EventHandler
    public void PostInit(FMLPostInitializationEvent event) {

    }
}
