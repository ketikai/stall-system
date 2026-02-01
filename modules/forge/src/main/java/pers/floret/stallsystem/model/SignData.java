package pers.floret.stallsystem.model;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * forge-1.12.2-14.23.5.2859-mdk
 * pers.floret.stallsystem
 *
 * @author Floret
 * @since 2024/4/11 23:50
 */
public class SignData {
    private final String modelName;
    private final String type;
    private final String item;
    private final double infoOffsetY;
    private final double itemOffsetY;
    private final List<String> info;

    public SignData(String modelName, String type, String item, double infoOffsetY, double itemOffsetY, List<String> info) {
        this.modelName = modelName;
        this.type = type;
        this.item = item;
        this.infoOffsetY = infoOffsetY;
        this.itemOffsetY = itemOffsetY;
        this.info = info;
    }

    public String getModelName() {
        return modelName;
    }

    public String getType() {
        return type;
    }

    public String getItem() {
        return item;
    }

    public double getInfoOffsetY() {
        return infoOffsetY;
    }

    public double getItemOffsetY() {
        return itemOffsetY;
    }

    public List<String> getInfo() {
        final List<String> list = new ArrayList<>(this.info);
        list.replaceAll(s -> s.replaceAll("&", "§"));
        return list;
    }

    public EntityItem createEntityItem(World world, double x, double y, double z) {
        if (this.getItemStack().isEmpty()) {
            return null;
        }
        try {
            EntityItem entityItem = new EntityItem(world, x, y, z, this.getItemStack());
            entityItem.setInfinitePickupDelay();
            return entityItem;
        } catch (Exception e) {
            return null;
        }
    }

    public ItemStack getItemStack() {
        try {
            final String str = this.item.replaceAll("&", "§");
            NBTTagCompound nbt = JsonToNBT.getTagFromJson(str);
            return new ItemStack(nbt);
        } catch (NBTException e) {
            return ItemStack.EMPTY;
        }
    }
}
