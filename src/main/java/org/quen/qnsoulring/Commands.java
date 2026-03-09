package org.quen.qnsoulring;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.quen.qnsoulring.manager.SummonManager;
import org.quen.qnsoulring.util.MessageUtil;

import java.util.ArrayList;
import java.util.List;


public class Commands implements CommandExecutor, TabExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        if (commandSender instanceof Player) {
            Player player = (Player) commandSender;
            if (strings.length == 0){
                player.sendMessage("/SoulRing help  #帮助");
                player.sendMessage("/SoulRing reload  #重载插件");
                player.sendMessage("/SoulRing summon  #指令绽放");
                player.sendMessage("指令建议用tab补全");
                return true;
            }
            if (strings.length == 1) {
                switch (strings[0]) {
                    case "reload":
                        Config.reload();
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("reload"));
                        }
                        return true;
                    case "summon":
                        if (Config.config.getInt("conjure") == 0) {
                            SummonManager.summonManager.getSummonRunnable(player).runTaskAsynchronously(QNSoulRing.main);
                        }
                        return true;
                    case "help":
                        player.sendMessage("/SoulRing help  #帮助");
                        player.sendMessage("/SoulRing reload  #重载插件");
                        player.sendMessage("/SoulRing summon  #指令绽放");
                        player.sendMessage("指令建议用tab补全");
                        return true;
                }
            }
        } else {
            if (strings.length == 0){
                System.out.println("/SoulRing help  #帮助");
                System.out.println("/SoulRing reload  #重载插件");
                System.out.println("指令建议用tab补全");
                return true;
            }
            if (strings.length == 1) {
                if (strings[0].equals("reload")) {
                    Config.reload();
                    if (Config.message.getBoolean("shield")) {
                        MessageUtil.sendRawMessage(null, Config.message.getString("reload"));
                    }
                    return true;
                }
                if (strings[0].equals("help")) {
                    System.out.println("/SoulRing help  #帮助");
                    System.out.println("/SoulRing reload  #重载插件");
                    System.out.println("指令建议用tab补全");
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender commandSender, Command command, String s, String[] strings) {
        List<String> list = new ArrayList<>();
        if (commandSender instanceof Player) {
            list.add("reload");
            list.add("help");
            list.add("summon");
        } else {
            list.add("reload");
            list.add("help");
        }
        return pick(list, strings);
    }

    public List<String> pick(List<String> lists, String[] exists) {
        List<String> list = new ArrayList<>();
        if (!exists[exists.length - 1].isEmpty()) {
            for (String s : lists) {
                if (s.startsWith(exists[exists.length - 1])) {
                    list.add(s);
                }
            }
            return list;
        }
        return lists;
    }
}
