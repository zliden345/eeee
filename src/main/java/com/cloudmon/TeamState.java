package com.cloudmon;

import net.minecraft.nbt.*;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import java.util.*;

/** Команды игроков. Первый в списке идёт в бой. */
public class TeamState extends PersistentState {
    private final Map<UUID, List<Species>> teams = new HashMap<>();
    private static final Type<TeamState> TYPE = new Type<>(TeamState::new, TeamState::fromNbt, null);

    public static TeamState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "cloudmon_teams");
    }

    public List<Species> team(UUID id) {
        return teams.computeIfAbsent(id, k -> new ArrayList<>());
    }

    private static TeamState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        TeamState state = new TeamState();
        for (String key : nbt.getKeys()) {
            List<Species> team = state.team(UUID.fromString(key));
            NbtList list = nbt.getList(key, NbtElement.STRING_TYPE);
            for (int i = 0; i < list.size(); i++) team.add(Species.byId(list.getString(i)));
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        teams.forEach((id, team) -> {
            NbtList list = new NbtList();
            team.forEach(s -> list.add(NbtString.of(s.id)));
            nbt.put(id.toString(), list);
        });
        return nbt;
    }
}
