package net.mintyparadice.dust.serverclock;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Persistent server tick counter shared by scheduled survival systems.
 */
public final class ServerClock extends SavedData {

    public static final Factory<ServerClock> FACTORY = new Factory<>(ServerClock::new, ServerClock::load);
    private static final String DATA_ID = "dust_server_clock";
    private long serverTick;
    private long volatileTick;


    public ServerClock() {
    }


    private static ServerClock load(CompoundTag tag, HolderLookup.Provider registries) {
        ServerClock clock = new ServerClock();
        clock.serverTick = tag.getLong("server_tick");
        return clock;
    }


    public static ServerClock get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_ID);
    }


    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("server_tick", serverTick);
        return tag;
    }


    public void advance() {
        serverTick++;
        volatileTick++;
        setDirty();
    }


    public long getServerTick() {
        return serverTick;
    }


    public boolean passesTickThreshold(long interval) {
        return interval > 0 && serverTick % interval == 0;
    }


    public boolean passesVolatileTickThreshold(long interval) {
        return interval > 0 && volatileTick % interval == 0;
    }

}
