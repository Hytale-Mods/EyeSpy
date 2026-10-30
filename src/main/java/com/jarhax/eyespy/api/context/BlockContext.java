package com.jarhax.eyespy.api.context;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.FillerBlockUtil;
import com.hypixel.hytale.server.core.util.TargetUtil;
import org.joml.Vector3i;

import javax.annotation.Nullable;

public class BlockContext extends Context {

    private final BlockType block;
    private final Vector3i targetPos;
    private final Vector3i offsetPos;

    public BlockContext(float delta, int index, ArchetypeChunk<EntityStore> archetypeChunk, Store<EntityStore> store, CommandBuffer<EntityStore> commandBuffer, PlayerRef observer, Vector3i targetPos, Vector3i offsetPos, BlockType block) {
        super(delta, index, archetypeChunk, store, commandBuffer, observer);
        this.targetPos = targetPos;
        this.offsetPos = offsetPos;
        this.block = block;
    }

    public BlockType getBlock() {
        return block;
    }

    public Vector3i getTargetPos() {
        return targetPos;
    }

    public Vector3i getOffsetPos() {
        return offsetPos;
    }

    @Nullable
    public static BlockContext create(PlayerRef player, float dt, int index, ArchetypeChunk<EntityStore> archetypeChunk, Store<EntityStore> store, CommandBuffer<EntityStore> commandBuffer) {
        Ref<EntityStore> playerRef = player.getReference();
        if (playerRef == null) {
            return null;
        }
        Store<EntityStore> playerStore = playerRef.getStore();
        TransformComponent transform = playerStore.getComponent(playerRef, TransformComponent.getComponentType());
        World world = store.getExternalData().getWorld();
        ChunkStore chunkStore = world.getChunkStore();
        final Vector3i targetBlockPos = TargetUtil.getTargetBlock(archetypeChunk.getReferenceTo(index), 5, commandBuffer);
        if (transform != null && targetBlockPos != null) {
            int x = targetBlockPos.x;
            int y = targetBlockPos.y;
            int z = targetBlockPos.z;

            Ref<ChunkStore> sectionRef = chunkStore.getChunkSectionReferenceAtBlock(x, y, z);

            if (sectionRef == null || !sectionRef.isValid()) {
                return null;
            }
            BlockSection blockSection = chunkStore.getStore().getComponent(sectionRef, BlockSection.getComponentType());

            if (blockSection == null) {
                return null;
            }
            long chunkIndex = ChunkUtil.indexChunkFromBlock(x, z);
            WorldChunk chunk = chunkStore.getChunkComponent(chunkIndex, WorldChunk.getComponentType());
            if (chunk == null) {
                return null;
            }

            Vector3i basePos = resolveBaseBlock(blockSection, x, y, z);

            BlockType block = BlockType.getAssetMap().getAsset(blockSection.get(basePos.x, basePos.y, basePos.z));

            return new BlockContext(dt, index, archetypeChunk, store, commandBuffer, player, targetBlockPos, basePos, block);
        }
        return null;
    }

    public static Vector3i resolveBaseBlock(BlockSection section, int x, int y, int z) {
        int filler = section.getFiller(x, y, z);
        if (filler == 0) {
            return new Vector3i(x, y, z);
        }

        return new Vector3i(x - FillerBlockUtil.unpackX(filler), y - FillerBlockUtil.unpackY(filler), z - FillerBlockUtil.unpackZ(filler));
    }
}