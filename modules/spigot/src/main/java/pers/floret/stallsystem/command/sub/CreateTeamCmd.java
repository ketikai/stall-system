package pers.floret.stallsystem.command.sub;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.command.CommandBase;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.database.DataManager;
import pers.floret.stallsystem.util.Logger;

import java.util.Collections;
import java.util.List;

public final class CreateTeamCmd extends CommandBase {

    public CreateTeamCmd(StallSystem ins) {
        super(ins);
    }

    @Override
    public void onConsoleCmd(CommandSender sender, String[] args) {
        Logger.log(sender, this.ins.getMessageManager().get(MsgNode.MESSAGE_6));
    }

    @Override
    public void onPlayerCmd(Player player, String[] args) {
        final DataManager dm = this.ins.getDataManager();
//        Logger.log(player, Strings.replace(this.ins.getMessageManager().get(MsgNode.MESSAGE_9)));
    }

    @Override
    public int getLength() {
        return 0;
    }

    @Override
    public String getCmdDesc() {
        return "&6/elf create &f<&a队伍名称&f> &f<&a队伍介绍&f>  &f[&6创建一个队伍&f]";
    }

    @Override
    public String getCmdTag() {
        return "give";
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String s, String[] args) {
        switch (args.length) {
            case 1:
                return super.match(Collections.singletonList("战斗小队"), args[0]);
            case 2:
                return super.match(Collections.singletonList("队长很懒，还没有给队伍写介绍..."), args[1]);
            default:
                return null;
        }
    }
}
