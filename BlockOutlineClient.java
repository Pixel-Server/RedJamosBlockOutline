package dev.blockoutline;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class BlockOutlineClient implements ClientModInitializer {
    private static final Map<String, Integer> COLORS = new LinkedHashMap<>();

    static {
        COLORS.put("black", 0x000000);
        COLORS.put("white", 0xFFFFFF);
        COLORS.put("red", 0xFF3030);
        COLORS.put("orange", 0xFF9800);
        COLORS.put("yellow", 0xFFEB3B);
        COLORS.put("green", 0x40E060);
        COLORS.put("aqua", 0x30E0FF);
        COLORS.put("blue", 0x3060FF);
        COLORS.put("purple", 0xA040FF);
        COLORS.put("pink", 0xFF60C0);
    }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(OutlineRenderer::tick);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
            dispatcher.register(command("blockoutline"));
            dispatcher.register(command("block-outline"));
        });
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> command(String name) {
        return literal(name)
                .executes(BlockOutlineClient::status)
                .then(literal("toggle").executes(ctx -> {
                    Config.get().enabled = !Config.get().enabled;
                    return saved(ctx, "Outline " + (Config.get().enabled ? "enabled" : "disabled"));
                }))
                .then(literal("width").then(argument("value", FloatArgumentType.floatArg(0.5f, 20f)).executes(ctx -> {
                    Config.get().width = FloatArgumentType.getFloat(ctx, "value");
                    return saved(ctx, "Width set to " + Config.get().width);
                })))
                .then(literal("mode")
                        .then(literal("full").executes(ctx -> {
                            Config.get().topOnly = false;
                            return saved(ctx, "Showing the full block");
                        }))
                        .then(literal("top").executes(ctx -> {
                            Config.get().topOnly = true;
                            return saved(ctx, "Showing the top face only");
                        })))
                .then(literal("seethrough")
                        .then(literal("on").executes(ctx -> {
                            Config.get().seeThrough = true;
                            return saved(ctx, "See-through enabled");
                        }))
                        .then(literal("off").executes(ctx -> {
                            Config.get().seeThrough = false;
                            return saved(ctx, "See-through disabled");
                        })))
                .then(literal("color").then(argument("color", StringArgumentType.greedyString())
                        .suggests((ctx, builder) -> {
                            String typed = builder.getRemainingLowerCase();
                            COLORS.keySet().stream().filter(c -> c.startsWith(typed)).forEach(builder::suggest);
                            return builder.buildFuture();
                        })
                        .executes(BlockOutlineClient::setColor)))
                .then(literal("reset").executes(ctx -> {
                    Config.reset();
                    return saved(ctx, "Settings reset");
                }));
    }

    private static int setColor(CommandContext<FabricClientCommandSource> ctx) {
        String input = StringArgumentType.getString(ctx, "color").trim().toLowerCase(Locale.ROOT);
        Integer color = COLORS.get(input);
        if (color == null && input.matches("#?[0-9a-f]{6}")) {
            color = Integer.parseInt(input.replace("#", ""), 16);
        }
        if (color == null) {
            ctx.getSource().sendError(Component.literal("Unknown color. Use a name (red, aqua, ...) or hex like #FF00AA."));
            return 0;
        }
        Config.get().color = color;
        return saved(ctx, "Color set to " + input);
    }

    private static int saved(CommandContext<FabricClientCommandSource> ctx, String message) {
        Config.save();
        ctx.getSource().sendFeedback(Component.literal("[Block Outline] " + message));
        return 1;
    }

    private static int status(CommandContext<FabricClientCommandSource> ctx) {
        Config c = Config.get();
        ctx.getSource().sendFeedback(Component.literal(String.format(Locale.ROOT,
                "[Block Outline] enabled: %s | width: %.1f | color: #%06X | mode: %s | see-through: %s%n"
                        + "Commands: toggle, width <0.5-20>, color <name|#hex>, mode <full|top>, seethrough <on|off>, reset",
                c.enabled, c.width, c.color, c.topOnly ? "top" : "full", c.seeThrough)));
        return 1;
    }
}
