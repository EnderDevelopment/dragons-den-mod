package com.example.serverqol;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod("serverqol")
public final class ServerQolMod {
    public static final String MOD_ID = "serverqol";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final RegistryObject<Item> QUEST_TOKEN = ITEMS.register("quest_token",
            () -> new Item(new Item.Properties().setId(ITEMS.key("quest_token"))));

    public ServerQolMod(FMLJavaModLoadingContext context) {
        ITEMS.register(context.getModBusGroup());
        BuildCreativeModeTabContentsEvent.BUS.addListener(ServerQolMod::addCreative);
        RegisterCommandsEvent.BUS.addListener(ServerQolMod::onRegisterCommands);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(ServerQolMod::onPlayerJoin);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(QUEST_TOKEN);
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("hello").executes(context -> {
            context.getSource().sendSuccess(() -> Component.literal("Server QoL is running!"), false);
            return Command.SINGLE_SUCCESS;
        }));
    }

    private static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.sendSystemMessage(Component.literal("Welcome! Server QoL is active."));
        }
    }
}
