package com.pb.advancedtp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.TranslatableComponent;

public class WarpCommand {
	private static World OVERWORLD, NETHER, THE_END;
	private static final TranslatableComponent DIMENSION_NONEXISTENT = new TranslatableComponent(" ## 해당 차원이 존재하지 않습니다");
	
	public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
		SuggestionProvider<CommandSourceStack> DIMENSIONS = (context, builder) -> {
			CommandSender sender = context.getSource().getBukkitSender();
			if(!(sender instanceof Player))
				return SharedSuggestionProvider.suggest(Arrays.asList(), builder);
			List<String> dimensions;
			if(!Warper.config.contains("dimensions", false))
				dimensions = new ArrayList<String>();
			else
				dimensions = new ArrayList<String>(Warper.config.getConfigurationSection("dimensions").getKeys(false));
			dimensions.add("overworld");
			dimensions.add("nether");
			dimensions.add("ender");
			return SharedSuggestionProvider.suggest(dimensions, builder);
	    };
		
		commandDispatcher.register(Commands.literal("warp")
			.then(Commands.literal("reload")
				.requires(context -> context.getBukkitSender() instanceof ConsoleCommandSender)
				.executes(context -> reload(context.getSource())))
        	.then(Commands.argument("dimension", StringArgumentType.string())
        		.suggests(DIMENSIONS)
        		.executes(context -> warp(context.getSource(), StringArgumentType.getString(context, "dimension").toLowerCase()))));
    }
	
	private static int reload(CommandSourceStack source) throws CommandSyntaxException {
		Warper.plugin.reloadConfig();
		Warper.config = Warper.plugin.getConfig();
		return 1;
	}

    private static int warp(CommandSourceStack source, String worldName) throws CommandSyntaxException {
    	CommandSender sender = source.getBukkitSender();
    	if(!(sender instanceof Player))
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 플레이어만 가능합니다")).create();
    	Player player = (Player) sender;
    	World world = null;
		Location spawn;
    	String friendlyName = worldName;
    	int x, y, z;
    	if(worldName.equals("overworld") || worldName.equals("nether") || worldName.equals("ender")) {
    		if(worldName.equals("overworld")) {
    			world = OVERWORLD;
    			friendlyName = "오버월드";
    		} else if(worldName.equals("nether")) {
    			world = NETHER;
    			friendlyName = "지옥";
    		} else if(worldName.equals("ender")) {
    			world = THE_END;
    			friendlyName = "엔더";
    		}
    		spawn = world.getSpawnLocation();
    		x = spawn.getBlockX();
    		y = spawn.getBlockY();
    		z = spawn.getBlockZ();
    	} else {
	    	if(!Warper.config.contains("dimensions." + worldName, false))
	    		throw new SimpleCommandExceptionType(DIMENSION_NONEXISTENT).create();
	    	ConfigurationSection dimension = Warper.config.getConfigurationSection("dimensions." + worldName);
	    	if(dimension == null)
	    		throw new SimpleCommandExceptionType(DIMENSION_NONEXISTENT).create();
	    	List<String> teams = dimension.getStringList("teams");
	    	if(teams != null && !teams.isEmpty()) {
	    		boolean pass = false;
	    		for(String team : teams) {
	    			if(Warper.plugin.getTeams(player.getUniqueId()).contains(team)) {
	    				pass = true;
	    				break;
	    			}
	    		}
	    		if(!pass)
	    			throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 해당 차원으로 워프 가능한 팀이나 동호회에 가입되어 있지 않습니다")).create();
	    	}
	    	for(World item : Bukkit.getWorlds()) {
	    		if(item.getName().equals(dimension.getString("world", ""))) 
	    			world = item;
			}
			if(world == null)
	    		throw new SimpleCommandExceptionType(DIMENSION_NONEXISTENT).create();
			friendlyName = dimension.getString("name", worldName);
			spawn = world.getSpawnLocation();
			x = dimension.getInt("x", spawn.getBlockX());
			y = dimension.getInt("y", spawn.getBlockY());
			z = dimension.getInt("z", spawn.getBlockZ());
    	}
    	Location destination = new Location(world, x, y, z);
    	boolean isToInitialLocation = false;
    	if(player.getWorld().getUID().equals(world.getUID()))
    		isToInitialLocation = true;
    	/* if(requiredTeams.containsKey(wname) && !requiredTeams.get(wname).contains(player.getScoreboard().getPlayerTeam(player).getName()))
    		throw new SimpleCommandExceptionType(new TranslatableComponent(" ## 해당 차원으로 워프할 자격이 없습니다")).create();*/
    	player.teleport(destination);
    	if(isToInitialLocation)
    		source.sendSuccess(new TranslatableComponent(friendlyName + "의 진입점으로 순간이동했습니다"), true);
    	else
    		source.sendSuccess(new TranslatableComponent(friendlyName + "(으)로 워프했습니다"), true);
        return 1;
    }
    
    static {
    	OVERWORLD = Bukkit.getWorlds().get(0);
    	NETHER = Bukkit.getWorlds().get(1);
    	THE_END = Bukkit.getWorlds().get(2);
    }
}
