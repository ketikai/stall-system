package pers.floret.stallsystem.dragoncore;

import org.bukkit.entity.Player;

import java.util.List;

public interface IGuiHandler {

    void run(Player player, String guiName, List<String> data);
}
