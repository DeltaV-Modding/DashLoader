package dev.notalpha.dashloader.client.blockstate;

import dev.notalpha.dashloader.api.DashObject;
import dev.notalpha.dashloader.api.registry.RegistryReader;
import dev.notalpha.dashloader.api.registry.RegistryWriter;
import net.minecraft.client.resources.model.BlockStateDefinitions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class DashBlockState implements DashObject<BlockState, BlockState> {
	// The index of a state inside its block's state list, built once per block.
	// The linear scan this replaces ran once per cached blockstate, so a save
	// cost O(sum of N^2) BlockState.equals over all possible states.
	private static final Map<Block, Map<BlockState, Integer>> STATE_INDEX = new ConcurrentHashMap<>();

	// Item frame fake states are not registered blocks, stored as pos < 0.
	private static final int NO_OWNER = -1;

	public final int owner;
	public final int pos;

	public DashBlockState(int owner, int pos) {
		this.owner = owner;
		this.pos = pos;
	}

	public DashBlockState(BlockState blockState, RegistryWriter writer) {
		int fake = fakeIndex(blockState);
		if (fake >= 0) {
			this.owner = NO_OWNER;
			this.pos = -1 - fake;
			return;
		}

		Block block = blockState.getBlock();
		Map<BlockState, Integer> index = STATE_INDEX.computeIfAbsent(block, DashBlockState::indexOf);
		Integer found = index.get(blockState);
		Identifier owner = BuiltInRegistries.BLOCK.getKey(block);

		if (owner == null || found == null) {
			throw new RuntimeException("Could not find a blockstate for " + blockState);
		}

		this.owner = writer.add(owner);
		this.pos = found;
	}

	// glow * 2 + map, or -1 for a regular state.
	private static int fakeIndex(BlockState state) {
		for (int i = 0; i < 4; i++) {
			if (state == fakeState(i)) return i;
		}
		return -1;
	}

	private static BlockState fakeState(int index) {
		return BlockStateDefinitions.getItemFrameFakeState(index >= 2, (index & 1) == 1);
	}

	private static Map<BlockState, Integer> indexOf(Block block) {
		var states = block.getStateDefinition().getPossibleStates();
		Map<BlockState, Integer> index = new HashMap<>(states.size() * 2);
		for (int i = 0; i < states.size(); i++) {
			index.putIfAbsent(states.get(i), i);
		}
		return index;
	}

	@Override
	public BlockState export(final RegistryReader reader) {
		if (this.pos < 0) {
			return fakeState(-1 - this.pos);
		}
		final Identifier id = reader.get(this.owner);
		return BuiltInRegistries.BLOCK.getValue(id).getStateDefinition().getPossibleStates().get(this.pos);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;

		DashBlockState that = (DashBlockState) o;

		if (owner != that.owner) return false;
		return pos == that.pos;
	}

	@Override
	public int hashCode() {
		int result = owner;
		result = 31 * result + pos;
		return result;
	}
}
