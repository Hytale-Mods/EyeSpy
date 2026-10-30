package com.jarhax.eyespy.api.context;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class Context {

    private final float delta;
    private final int index;
    private final ArchetypeChunk<EntityStore> archetypeChunk;
    private final Store<EntityStore> store;
    private final CommandBuffer<EntityStore> commandBuffer;

    private final PlayerRef observer;

    public Context(float delta, int index, ArchetypeChunk<EntityStore> archetypeChunk, Store<EntityStore> store, CommandBuffer<EntityStore> commandBuffer, PlayerRef observer) {
        this.delta = delta;
        this.index = index;
        this.archetypeChunk = archetypeChunk;
        this.store = store;
        this.commandBuffer = commandBuffer;
        this.observer = observer;
    }

    public float getDelta() {
        return delta;
    }

    public ArchetypeChunk<EntityStore> getArchetypeChunk() {
        return archetypeChunk;
    }

    public int getIndex() {
        return index;
    }

    public Store<EntityStore> getStore() {
        return store;
    }

    public PlayerRef getObserver() {
        return observer;
    }

    public CommandBuffer<EntityStore> getCommandBuffer() {
        return commandBuffer;
    }

    public PlayerRef observer() {
        return this.observer;
    }

}
