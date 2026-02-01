package pers.floret.stallsystem.model;

import net.minecraft.util.ResourceLocation;
import pers.floret.stallsystem.StallSystem;
import pers.ketikai.minecraft.tags.stallsystem.Tags;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class ShopChestModel extends AnimatedGeoModel<ShopChestTileEntity> {

    public String key = "";

    @Override
    public ResourceLocation getAnimationFileLocation(ShopChestTileEntity entity) {
        return new ResourceLocation(Tags.ID, "");
    }

    @Override
    public ResourceLocation getModelLocation(ShopChestTileEntity entity) {
        return new ResourceLocation(Tags.ID,"geo/" + key + "/model.json");
    }

    @Override
    public ResourceLocation getTextureLocation(ShopChestTileEntity entity) {
        return new ResourceLocation(Tags.ID,"geo/" + key + "/texture.png");
    }


}
