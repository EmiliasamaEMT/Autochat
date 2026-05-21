package com.autochat.client;

import com.autochat.Autochat;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class AutochatClient implements ClientModInitializer {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final int TICKS_PER_SECOND = 20;
	private static final int MIN_INTERVAL_SECONDS = 1;
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("autochat.json");

	private AutoChatConfig config = new AutoChatConfig();
	private int ticksUntilNextSend;

	@Override
	public void onInitializeClient() {
		loadConfig();
		resetTimer();

		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
				ClientCommands.literal("autochat")
						.then(ClientCommands.literal("start")
								.executes(context -> setEnabled(context.getSource(), true)))
						.then(ClientCommands.literal("stop")
								.executes(context -> setEnabled(context.getSource(), false)))
						.then(ClientCommands.literal("toggle")
								.executes(context -> setEnabled(context.getSource(), !config.enabled)))
						.then(ClientCommands.literal("status")
								.executes(context -> showStatus(context.getSource())))
						.then(ClientCommands.literal("interval")
								.then(ClientCommands.argument("seconds", IntegerArgumentType.integer(MIN_INTERVAL_SECONDS))
										.executes(context -> setInterval(
												context.getSource(),
												IntegerArgumentType.getInteger(context, "seconds")
										))))
						.then(ClientCommands.literal("message")
								.then(ClientCommands.argument("text", StringArgumentType.greedyString())
										.executes(context -> setMessage(
												context.getSource(),
												StringArgumentType.getString(context, "text")
										))))
						.then(ClientCommands.literal("set")
								.then(ClientCommands.argument("seconds", IntegerArgumentType.integer(MIN_INTERVAL_SECONDS))
										.then(ClientCommands.argument("text", StringArgumentType.greedyString())
												.executes(context -> setIntervalAndMessage(
														context.getSource(),
														IntegerArgumentType.getInteger(context, "seconds"),
														StringArgumentType.getString(context, "text")
												)))))
		));

		Autochat.LOGGER.info("Autochat client initialized.");
	}

	private void tick(Minecraft client) {
		if (!config.enabled || client.player == null || client.getConnection() == null || config.message.isBlank()) {
			return;
		}

		ticksUntilNextSend--;
		if (ticksUntilNextSend > 0) {
			return;
		}

		sendConfiguredText(client);
		resetTimer();
	}

	private void sendConfiguredText(Minecraft client) {
		String text = config.message.trim();
		if (text.startsWith("/") && text.length() > 1) {
			client.getConnection().sendCommand(text.substring(1));
			return;
		}

		client.getConnection().sendChat(text);
	}

	private int setEnabled(FabricClientCommandSource source, boolean enabled) {
		config.enabled = enabled;
		resetTimer();
		saveConfig();
		sendFeedback(source, enabled ? "Autochat enabled." : "Autochat disabled.");
		return Command.SINGLE_SUCCESS;
	}

	private int setInterval(FabricClientCommandSource source, int seconds) {
		config.intervalSeconds = Math.max(MIN_INTERVAL_SECONDS, seconds);
		resetTimer();
		saveConfig();
		sendFeedback(source, "Autochat interval set to " + config.intervalSeconds + " seconds.");
		return Command.SINGLE_SUCCESS;
	}

	private int setMessage(FabricClientCommandSource source, String message) {
		config.message = message.trim();
		resetTimer();
		saveConfig();
		sendFeedback(source, "Autochat message set to: " + config.message);
		return Command.SINGLE_SUCCESS;
	}

	private int setIntervalAndMessage(FabricClientCommandSource source, int seconds, String message) {
		config.intervalSeconds = Math.max(MIN_INTERVAL_SECONDS, seconds);
		config.message = message.trim();
		resetTimer();
		saveConfig();
		sendFeedback(source, "Autochat set to send \"" + config.message + "\" every " + config.intervalSeconds + " seconds.");
		return Command.SINGLE_SUCCESS;
	}

	private int showStatus(FabricClientCommandSource source) {
		sendFeedback(source, "Autochat is " + (config.enabled ? "enabled" : "disabled")
				+ ", interval: " + config.intervalSeconds
				+ " seconds, message: " + config.message);
		return Command.SINGLE_SUCCESS;
	}

	private void resetTimer() {
		ticksUntilNextSend = Math.max(MIN_INTERVAL_SECONDS, config.intervalSeconds) * TICKS_PER_SECOND;
	}

	private void sendFeedback(FabricClientCommandSource source, String message) {
		source.sendFeedback(Component.literal(message));
	}

	private void loadConfig() {
		if (!Files.exists(CONFIG_PATH)) {
			saveConfig();
			return;
		}

		try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
			AutoChatConfig loaded = GSON.fromJson(reader, AutoChatConfig.class);
			if (loaded != null) {
				config = loaded;
			}
		} catch (IOException exception) {
			Autochat.LOGGER.warn("Failed to load autochat config. Using defaults.", exception);
		}

		config.intervalSeconds = Math.max(MIN_INTERVAL_SECONDS, config.intervalSeconds);
		if (config.message == null) {
			config.message = "";
		}
	}

	private void saveConfig() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(config, writer);
			}
		} catch (IOException exception) {
			Autochat.LOGGER.warn("Failed to save autochat config.", exception);
		}
	}

	private static class AutoChatConfig {
		private boolean enabled = false;
		private int intervalSeconds = 60;
		private String message = "/heal";
	}
}
