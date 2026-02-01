package pers.floret.stallsystem.command.sub;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.command.CommandBase;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.util.Logger;

import java.util.List;

public final class ReloadCmd extends CommandBase {

    public ReloadCmd(StallSystem ins) {
        super(ins);
    }

    @Override
    public void onConsoleCmd(CommandSender sender, String[] args) {
        this.ins.configLoad();
        Bukkit.getOnlinePlayers().forEach(this.ins.getConfigManager()::sendYaml);
        Logger.log(sender, this.ins.getMessageManager().get(MsgNode.MESSAGE_3));
    }

    @Override
    public void onPlayerCmd(Player player, String[] args) {
        this.onConsoleCmd(player, args);
    }

    @Override
    public int getLength() {
        return 0;
    }

    @Override
    public String getCmdDesc() {
        return "&6/team reload &f[&6重载插件&f]";
    }

    @Override
    public String getCmdTag() {
        return "reload";
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String s, String[] args) {
        return null;
    }
}
