package com.pb.advancedtp;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;

import org.bukkit.command.ConsoleCommandSender;

public class TeamCommand {
	public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(Commands.literal("team")
        	.then(Commands.literal("create")
        		.requires(source -> source.getBukkitSender() instanceof ConsoleCommandSender)
        		.then(Commands.argument("id", StringArgumentType.string())
        		.then(Commands.argument("color", IntegerArgumentType.integer(0, 15))
        		.then(Commands.argument("name", StringArgumentType.greedyString())
        		.executes(context -> createTeam(context.getSource(), StringArgumentType.getString(context, "id"), IntegerArgumentType.getInteger(context, "color"), StringArgumentType.getString(context, "name")))))))
        	.then(Commands.literal("delete")
        		.requires(source -> source.getBukkitSender() instanceof ConsoleCommandSender)
        		.then(Commands.argument("id", StringArgumentType.string())
        		.executes(context -> deleteTeam(context.getSource(), StringArgumentType.getString(context, "id")))))
        	.then(Commands.literal("put")
    			.requires(source -> source.getBukkitSender() instanceof ConsoleCommandSender)
            	.then(Commands.argument("players", EntityArgument.players())
            	.then(Commands.argument("team", StringArgumentType.string())
            	.executes(context -> addTeamMate(context.getSource(), EntityArgument.getPlayers(context, "players"), StringArgumentType.getString(context, "team"))))))
        	.then(Commands.literal("pop")
    			.requires(source -> source.getBukkitSender() instanceof ConsoleCommandSender)
            	.then(Commands.argument("players", EntityArgument.players())
            	.then(Commands.argument("team", StringArgumentType.string())
            	.executes(context -> removeTeamMate(context.getSource(), EntityArgument.getPlayers(context, "players"), StringArgumentType.getString(context, "team"))))))
        );
    }

    private static int addTeamMate(CommandSourceStack source, Collection<ServerPlayer> players, String team) throws CommandSyntaxException {
    	String teamname = Warper.config.getString("teams." + team + ".name", "");
    	if(teamname == null || teamname.equals(""))
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 그런 팀은 존재하지 않음")).create();
    	List<String> pl = Warper.config.getStringList("teams." + team + ".players");
    	if(pl == null) pl = new ArrayList<String>();
    	int n = 0;
    	for(ServerPlayer player : players) {
    		if(pl.contains(player.getUUID().toString())) {
    			source.sendSuccess(new TranslatableComponent("%s이(가) 이미 팀에 있어서 통과...", player.getName()), false);
    			continue;
    		}
    		pl.add(player.getUUID().toString());
    		List<String> teams = Warper.config.getStringList("joined-teams." + player.getUUID().toString());
    		if(teams == null) teams = new ArrayList<String>();
    		teams.add(team);
    		Warper.config.set("joined-teams." + player.getUUID().toString(), teams);
    		source.sendSuccess(new TranslatableComponent("%s을(를) 팀 " + teamname + "에 가입시켰읍니다", player.getName()), true);
    		n++;
    	}
    	Warper.config.set("teams." + team + ".players", pl);
    	Warper.plugin.saveConfig();
        return n;
    }

    private static int removeTeamMate(CommandSourceStack source, Collection<ServerPlayer> players, String team) throws CommandSyntaxException {
    	String teamname = Warper.config.getString("teams." + team + ".name", "");
    	if(teamname == null || teamname.equals(""))
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 그런 팀은 존재하지 않음")).create();
    	List<String> pl = Warper.config.getStringList("teams." + team + ".players");
    	if(pl == null) pl = new ArrayList<String>();
    	int n = 0;
    	for(ServerPlayer player : players) {
    		if(!pl.contains(player.getUUID().toString())) {
    			source.sendSuccess(new TranslatableComponent("%s은(는) 이 팀에 없어서 통과...", player.getName()), false);
    			continue;
    		}
    		pl.remove(player.getUUID().toString());
    		List<String> teams = Warper.config.getStringList("joined-teams." + player.getUUID().toString());
    		if(teams == null) teams = new ArrayList<String>();
    		teams.remove(team);
    		Warper.config.set("joined-teams." + player.getUUID().toString(), teams);
    		source.sendSuccess(new TranslatableComponent("%s을(를) 팀 " + teamname + "에서 퇴장시켰읍니다", player.getName()), true);
    		n++;
    	}
    	Warper.config.set("teams." + team + ".players", pl);
    	Warper.plugin.saveConfig();
        return n;
    }

    private static int createTeam(CommandSourceStack source, String id, int color, String name) throws CommandSyntaxException {
    	if(id.matches("(.*)[.](.*)") || id.matches("(.*)\\s(.*)"))
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 팀 ID가 잘못됨")).create();
    	if(Warper.config.get("teams." + id) != null)
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 해당 팀이 이미 있음")).create();
    	Warper.config.set("teams." + id + ".name", name);
    	Warper.config.set("teams." + id + ".color", color);
    	Warper.config.set("teams." + id + ".players", new ArrayList<String>());
    	Warper.plugin.saveConfig();
    	source.sendSuccess(new TranslatableComponent("팀 " + name + " 등록 성공"), true);
        return 1;
    }

    private static int deleteTeam(CommandSourceStack source, String id) throws CommandSyntaxException {
    	if(id.matches("(.*)[.](.*)") || id.matches("(.*)\\s(.*)"))
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 팀 ID가 잘못됨")).create();
    	if(Warper.config.get("teams." + id) == null)
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 해당 팀이 존재하지 않음")).create();
    	Warper.config.set("teams." + id, null);
    	Warper.plugin.saveConfig();
    	source.sendSuccess(new TranslatableComponent("팀 " + id + " 삭제 성공"), true);
        return 1;
    }
}
