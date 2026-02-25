package com.pb.advancedtp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.TranslatableComponent;

public class WaypointCommands {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		final SuggestionProvider<CommandSourceStack> WAYPOINTS = (context, builder) -> {
			CommandSender sender = context.getSource().getBukkitSender();
			if(!(sender instanceof Player))
				return SharedSuggestionProvider.suggest(Arrays.asList(), builder);
	        return SharedSuggestionProvider.suggest(getWaypoints(((Player) sender).getUniqueId()), builder);
	    };
		
		LiteralCommandNode<CommandSourceStack> node = dispatcher.register(Commands.literal("waypoint")
        	.then(Commands.literal("set")
            	.then(Commands.argument("waypoint", StringArgumentType.string())
            		.executes(context -> addWaypoint(context.getSource(), StringArgumentType.getString(context, "waypoint"), null))
            	.then(Commands.argument("displayName", StringArgumentType.greedyString())
            		.executes(context -> addWaypoint(context.getSource(), StringArgumentType.getString(context, "waypoint"), StringArgumentType.getString(context, "displayName"))))))
        	.then(Commands.literal("remove")
            	.then(Commands.argument("waypoint", StringArgumentType.string())
            		.suggests(WAYPOINTS)
            		.executes(context -> removeWaypoint(context.getSource(), StringArgumentType.getString(context, "waypoint")))))
        	.then(Commands.argument("waypoint", StringArgumentType.string())
        		.suggests(WAYPOINTS)
        		.executes(context -> teleport(context.getSource(), StringArgumentType.getString(context, "waypoint"))))
        );
        
        dispatcher.register(Commands.literal("wp").redirect(node));
    }
	
	private static List<String> getWaypoints(UUID uuid) {
		if(!Warper.config.contains("waypoints." + uuid, false))
			return Arrays.asList();
		return new ArrayList<String>(Warper.config.getConfigurationSection("waypoints." + uuid).getKeys(false));
	}
	
	private static int addWaypoint(CommandSourceStack source, String id, String disp) throws CommandSyntaxException {
		CommandSender bSender = source.getBukkitSender();
		if(!(bSender instanceof Player))
			throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 플레이어만 사용 가능")).create();
		Player player = (Player) bSender;
		if(!(id.replace(".", "").equals(id)))
			throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 등록지점 식별자에 점이 있을 수 없음")).create();
		if(id.equals("set") || id.equals("remove"))
			throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 잘못된 등록지점 식별자")).create();
		if(disp == null || disp.equals(""))
			disp = id;
		Location location = player.getLocation();
		String key = "waypoints." + player.getUniqueId() + "." + id + ".";
		Warper.config.set(key + "x", location.getBlockX());
		Warper.config.set(key + "y", location.getBlockY());
		Warper.config.set(key + "z", location.getBlockZ());
		Warper.config.set(key + "name", disp);
		Warper.config.set(key + "world", location.getWorld().getUID().toString());
		
    	Warper.plugin.saveConfig();
		source.sendSuccess(new TranslatableComponent("현재 위치에 등록지점 '%s'를 만들었습니다", disp), false);
		return 1;
	}
	
	private static int removeWaypoint(CommandSourceStack source, String id) throws CommandSyntaxException {
		CommandSender bSender = source.getBukkitSender();
		if(!(bSender instanceof Player))
			throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 플레이어만 사용 가능")).create();
		Player player = (Player) bSender;
		if(!(id.replace(".", "").equals(id)))
			throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 등록지점 식별자에 점이 있을 수 없음")).create();
    	if(!getWaypoints(player.getUniqueId()).contains(id))
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 등록지점을 찾을 수 없습니다")).create();
    	Warper.config.set("waypoints." + player.getUniqueId() + "." + id, null);
    	Warper.plugin.saveConfig();
		source.sendSuccess(new TranslatableComponent("등록지점 '%s'를 삭제했습니다", Warper.config.getString("waypoints." + player.getUniqueId() + "." + id + ".name", id)), false);
		return 1;
	}

    private static int teleport(CommandSourceStack source, String id) throws CommandSyntaxException {
    	CommandSender bSender = source.getBukkitSender();
		if(!(bSender instanceof Player))
			throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 플레이어만 사용 가능")).create();
		Player player = (Player) bSender;
		if(!(id.replace(".", "").equals(id)))
			throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 등록지점 식별자에 점이 있을 수 없음")).create();
    	if(!getWaypoints(player.getUniqueId()).contains(id))
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 등록지점을 찾을 수 없습니다")).create();
    	
    	World world = Bukkit.getWorld(UUID.fromString(Warper.config.getString("waypoints." + player.getUniqueId() + "." + id + ".world", null)));
    	if(world == null)
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 순간이동할 수 없습니다")).create();
    	
    	Location location = new Location(world, (double) Warper.config.getInt("waypoints." + player.getUniqueId() + "." + id + ".x", 0), (double) Warper.config.getInt("waypoints." + player.getUniqueId() + "." + id + ".y", 0), (double) Warper.config.getInt("waypoints." + player.getUniqueId() + "." + id + ".z", 0));
    	player.teleport(location);
    	source.sendSuccess(new TranslatableComponent("등록지점 '%s'으로 순간이동했습니다", Warper.config.getString("waypoints." + player.getUniqueId() + "." + id + ".name", id)), true);
        return 1;
    }
}
