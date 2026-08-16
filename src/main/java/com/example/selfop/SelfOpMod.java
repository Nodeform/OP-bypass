package com.example.selfop;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.GameProfileArgumentType;
import net.minecraft.server.OperatorEntry;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;

/**
 * Replaces vanilla /op and /deop with versions that behave identically for
 * everyone EXCEPT one hardcoded username, who can use both commands at any
 * time regardless of their current permission level.
 *
 * This works by removing the vanilla "op" and "deop" command nodes from the
 * dispatcher after they're registered, then re-registering equivalent
 * commands with a patched permission check. No reflection or mixins needed.
 */
public class SelfOpMod implements ModInitializer {
	public static final String MOD_ID = "selfop";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// The only username that can use /op and /deop without normally being op.
	private static final String HARDCODED_ALLOWED_NAME = "OterMC";

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			// Vanilla registers "op" and "deop" before this callback fires.
			// Remove them so our versions take their place.
			dispatcher.getRoot().getChildren().removeIf(node ->
					node.getName().equals("op") || node.getName().equals("deop"));

			dispatcher.register(
				CommandManager.literal("op")
					.requires(source -> source.hasPermissionLevel(3) || isHardcodedUser(source))
					.then(CommandManager.argument("targets", GameProfileArgumentType.gameProfile())
						.executes(ctx -> setOp(ctx, true)))
			);

			dispatcher.register(
				CommandManager.literal("deop")
					.requires(source -> source.hasPermissionLevel(3) || isHardcodedUser(source))
					.then(CommandManager.argument("targets", GameProfileArgumentType.gameProfile())
						.executes(ctx -> setOp(ctx, false)))
			);
		});

		LOGGER.info("[SelfOp] Loaded. /op and /deop always available to {}.", HARDCODED_ALLOWED_NAME);
	}

	private static boolean isHardcodedUser(ServerCommandSource source) {
		ServerPlayerEntity player = source.getPlayer();
		return player != null && player.getGameProfile().getName().equalsIgnoreCase(HARDCODED_ALLOWED_NAME);
	}

	private static int setOp(CommandContext<ServerCommandSource> ctx, boolean op) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerCommandSource source = ctx.getSource();
		Collection<GameProfile> targets = GameProfileArgumentType.getProfileArgument(ctx, "targets");
		PlayerManager playerManager = source.getServer().getPlayerManager();
		int count = 0;

		for (GameProfile profile : targets) {
			boolean currentlyOp = playerManager.isOperator(profile);
			if (op && !currentlyOp) {
				playerManager.getOpList().add(new OperatorEntry(profile, source.getServer().getOpPermissionLevel(), false));
				count++;
			} else if (!op && currentlyOp) {
				playerManager.getOpList().remove(profile);
				count++;
			} else {
				continue;
			}

			ServerPlayerEntity onlinePlayer = playerManager.getPlayer(profile.getId());
			if (onlinePlayer != null) {
				playerManager.sendCommandTree(onlinePlayer);
			}

			String name = profile.getName();
			source.sendFeedback(() -> Text.literal((op ? "Opped " : "De-opped ") + name), true);
		}

		if (count == 0) {
			source.sendError(Text.literal("Nothing changed — target(s) already " + (op ? "opped." : "not opped.")));
		}

		return count;
	}
}
