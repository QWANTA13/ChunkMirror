package ru.chunkmirror;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ChunkMirror.MOD_ID)
public class ChunkMirror {
    public static final String MOD_ID = "chunkmirror";

    /** Global toggle — can be flipped by command later if needed. */
    public static boolean enabled = true;

    public ChunkMirror() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        MinecraftForge.EVENT_BUS.register(new MirrorEvents());
        MinecraftForge.EVENT_BUS.register(new MirrorCommands());
    }
}
