package pers.floret.stallsystem.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pers.floret.stallsystem.StallSystem;

import java.util.List;
import java.util.stream.Collectors;

public abstract class CommandBase {

    protected final StallSystem ins;

    public CommandBase(StallSystem ins) {
        this.ins = ins;
    }

    public abstract void onConsoleCmd(CommandSender sender, String[] args);

    public abstract void onPlayerCmd(Player player, String[] args);

    public abstract int getLength();

    public abstract String getCmdDesc();

    public abstract String getCmdTag();

    public abstract List<String> onTabComplete(CommandSender sender, Command command, String s, String[] args);

    public List<String> match(List<String> list, String str) {
        return list.stream().filter((c) -> c.startsWith(str.toLowerCase())).collect(Collectors.toList());
    }
}
