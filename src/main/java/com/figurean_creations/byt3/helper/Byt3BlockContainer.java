package com.figurean_creations.byt3.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class Byt3BlockContainer {
    public BlockState state;
    @Nullable
    public BlockEntity entity;
    public BlockPos coordinates;
    @Nullable
    public UUID owner;

    public Byt3BlockContainer(BlockPos pos, BlockState state, @Nullable UUID owner, @Nullable BlockEntity entity) {
        this.owner = owner;
        this.coordinates = pos;
        this.state = state;
        this.entity = entity;
    }

    public Byt3BlockContainer(BlockPos pos, BlockState state, UUID owner) {
        this(pos, state, owner, null);
    }

    public Byt3BlockContainer(BlockPos pos, BlockState state, BlockEntity entity) {
        this(pos,state,null,entity);
    }

    public Byt3BlockContainer(BlockPos pos, BlockState state) {
        this(pos,state,null,null);
    }
}
