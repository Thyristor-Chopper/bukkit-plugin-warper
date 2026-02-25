package com.pb.advancedtp;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

import org.bukkit.craftbukkit.v1_18_R1.CraftServer;

public class Warper extends JavaPlugin {
	public static FileConfiguration config = null;
	public static Warper plugin = null;
	
	@Override
	public void onEnable() {
		plugin = this;
		config = getConfig();
		config.options().copyDefaults(true);
		saveConfig();
		
		MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();
		
		CommandDispatcher<CommandSourceStack> dispatcher = server.vanillaCommandDispatcher.getDispatcher();
		WarpCommand.register(dispatcher);
		TeamCommand.register(dispatcher);
		WaypointCommands.register(dispatcher);
	}
	
	@Override
	public void onDisable() {
	}
	
	public List<String> getTeams(UUID uid) {
		List<String> ret = config.getStringList("joined-teams." + uid);
		if(ret == null) ret = new ArrayList<String>();
		return ret;
	}
	
	public String getTeamNames(UUID uid) {
		List<String> tl = config.getStringList("joined-teams." + uid);
		if(tl == null) tl = new ArrayList<String>();
		String ret = "§r";
		for(String team : tl) {
			ret += "§" + Integer.toHexString(config.getInt("teams." + team + ".color", 15)) + config.getString("teams." + team + ".name", team) + "§r, ";
		}
		ret = ret.replaceFirst("[,]\\s$", "");
		return ret;
	}
}
