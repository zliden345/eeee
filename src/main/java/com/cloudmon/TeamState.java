package com.cloudmon;

import net.minecraft.nbt.*;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;
import java.util.*;

/** Команды игроков. Первый в списке идёт в бой. */
public class TeamState extends PersistentState {
    public static final class Member {
        public Species species;
        public int level, xp;
        /** -2: ждёт выбора новой атаки, -1: без замены, 0..3: заменённая атака. */
        public int slot = -1, slot2 = -1;
        public boolean pending() { return slot == -2 || slot2 == -2; }
        public boolean fainted;
        /** Сколько здоровья не хватает. Лечится только медицинской установкой. */
        public int damage;

        public int hp() { return fainted ? 0 : Math.max(1, maxHp() - damage); }

        public List<Move> moves() {
            List<Move> list = new ArrayList<>(species.moves);
            if (slot >= 0 && species.newMove != null) list.set(slot, species.newMove);
            if (slot2 >= 0 && species.secondMove() != null) list.set(slot2, species.secondMove());
            return list;
        }

        public boolean evolve() {
            Species next = species.evolution();
            if (next == null || level < species.evolveLevel()) return false;
            species = next;
            slot = -2;
            if (next.secondMove() != null) slot2 = -2;
            return true;
        }

        public Member(Species species, int level) { this.species = species; this.level = level; }
        public int maxHp() { return maxHp(species, level); }
        public static int maxHp(Species s, int level) { return (int) Math.round(s.hp * power(level)); }
        /** Множитель силы: +4% за уровень. */
        public static double power(int level) { return 1.0 + (level - 5) * 0.04; }
        public int needXp() { return level * 10; }

        /** Возвращает true, если уровень вырос. */
        public boolean addXp(int amount) {
            boolean up = false;
            xp += amount;
            while (level < 50 && xp >= needXp()) { xp -= needXp(); level++; up = true; }
            return up;
        }
    }

    private final Map<UUID, List<Member>> teams = new HashMap<>();
    private final Map<UUID, List<Member>> boxes = new HashMap<>();

    public List<Member> pc(UUID id) {
        return boxes.computeIfAbsent(id, k -> new ArrayList<>());
    }

    private static final Type<TeamState> TYPE = new Type<>(TeamState::new, TeamState::fromNbt, null);

    public static TeamState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "cloudmon_teams");
    }

    public List<Member> team(UUID id) {
        return teams.computeIfAbsent(id, k -> new ArrayList<>());
    }

    public static NbtList write(List<Member> team) {
        NbtList list = new NbtList();
        for (Member m : team) {
            NbtCompound c = new NbtCompound();
            c.putString("id", m.species.id);
            c.putInt("level", m.level);
            c.putInt("xp", m.xp);
            c.putInt("slot", m.slot);
            c.putInt("slot2", m.slot2);
            c.putBoolean("fainted", m.fainted);
            c.putInt("damage", m.damage);
            list.add(c);
        }
        return list;
    }

    public static List<Member> read(NbtList list) {
        List<Member> team = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            // Сохранения версии 0.2 хранили только названия.
            if (list.getHeldType() == NbtElement.STRING_TYPE) {
                team.add(new Member(Species.byId(list.getString(i)), 5));
                continue;
            }
            NbtCompound c = list.getCompound(i);
            Member m = new Member(Species.byId(c.getString("id")), c.getInt("level"));
            m.xp = c.getInt("xp");
            if (c.contains("slot")) m.slot = c.getInt("slot");
            m.fainted = c.getBoolean("fainted");
            if (c.contains("slot2")) m.slot2 = c.getInt("slot2");
            m.damage = c.getInt("damage");
            team.add(m);
        }
        return team;
    }

    private static TeamState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        TeamState state = new TeamState();
        for (String key : nbt.getKeys())
            if (nbt.get(key) instanceof NbtList list) {
                boolean pc = key.startsWith("pc_");
                (pc ? state.boxes : state.teams).put(UUID.fromString(pc ? key.substring(3) : key), read(list));
            }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        teams.forEach((id, team) -> nbt.put(id.toString(), write(team)));
        boxes.forEach((id, box) -> nbt.put("pc_" + id, write(box)));
        return nbt;
    }
}
