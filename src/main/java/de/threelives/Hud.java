package de.threelives;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Eigene Tafel pro Spieler (nur per Paket, das Server-Scoreboard bleibt unberuehrt). */
final class Hud {
    private static final String NAME = "three_lives";
    private final Map<UUID, List<Component>> shown = new HashMap<>();
    private final Objective objective = new Objective(new Scoreboard(), NAME, ObjectiveCriteria.DUMMY,
            Component.literal("Three Lives"), ObjectiveCriteria.RenderType.INTEGER, false, BlankFormat.INSTANCE);

    void forget(UUID id) {
        shown.remove(id);
    }

    void update(ServerPlayer player, List<Component> lines) {
        List<Component> old = shown.get(player.getUUID());
        if (lines.equals(old)) return;
        if (old == null) {
            player.connection.send(new ClientboundSetObjectivePacket(objective, 0));
            player.connection.send(new ClientboundSetDisplayObjectivePacket(DisplaySlot.SIDEBAR, objective));
        }
        for (int i = 0; i < lines.size(); i++) {
            // Hoehere Punktzahl steht weiter oben
            player.connection.send(new ClientboundSetScorePacket("line" + i, NAME, 10 - i,
                    Optional.of(lines.get(i)), Optional.of(BlankFormat.INSTANCE)));
        }
        for (int i = lines.size(); old != null && i < old.size(); i++) {
            player.connection.send(new ClientboundResetScorePacket("line" + i, NAME));
        }
        shown.put(player.getUUID(), List.copyOf(lines));
    }
}
