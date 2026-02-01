package pers.floret.stallsystem.command;

import com.google.common.collect.Maps;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import pers.floret.shinycore.util.Strings;
import pers.floret.stallsystem.StallSystem;
import pers.floret.stallsystem.command.sub.CreateTeamCmd;
import pers.floret.stallsystem.command.sub.ReloadCmd;
import pers.floret.stallsystem.config.MsgNode;
import pers.floret.stallsystem.util.Logger;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class MainCmd implements TabExecutor {

    private final Map<String, CommandBase> commands = Maps.newHashMap();
    private final StallSystem ins;

    public MainCmd(StallSystem ins) {
        this.ins = ins;
        this.regCmd(new ReloadCmd(ins));
        this.regCmd(new CreateTeamCmd(ins));
    }

    private void regCmd(CommandBase commandBase) {
        this.commands.put(commandBase.getCmdTag(), commandBase);
    }


    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            Logger.log(sender, this.ins.getMessageManager().get(MsgNode.COMMAND_HELP_MAIN));

            return true;
        }

        CommandBase commandBase = commands.get(args[0].toLowerCase());
        if (commandBase == null) {
            return true;
        }

        String permission = this.ins.getName() +  "." + args[0];
        if (!sender.hasPermission(permission)) {
            Logger.log(sender, Strings.replace(this.ins.getMessageManager().get(MsgNode.MESSAGE_4), permission));
            return true;
        }
        final String[] strings = Arrays.copyOfRange(args, 1, args.length);
        if (strings.length < commandBase.getLength()) {
            Logger.log(sender, commandBase.getCmdDesc());
            return true;
        }
        if (sender instanceof Player) {
            commandBase.onPlayerCmd((Player) sender, strings);
        }else {
            commandBase.onConsoleCmd(sender, strings);
        }
        return true;
    }


    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) {
            return this.commands.keySet().stream().filter((c) -> c.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        } else if (args.length >= 2) {
            final String[] strings = Arrays.copyOfRange(args, 1, args.length);
            return this.commands.containsKey(args[0].toLowerCase()) ? this.commands.get(args[0].toLowerCase()).onTabComplete(sender, cmd, alias, strings) : null;
        } else {
            return null;
        }
    }
}
