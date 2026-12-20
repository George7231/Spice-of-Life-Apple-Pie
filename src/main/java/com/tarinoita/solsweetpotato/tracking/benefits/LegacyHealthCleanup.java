// Added 2026-12-20 to migrate saved Apple Pie health bonuses.
package com.tarinoita.solsweetpotato.tracking.benefits;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.UUID;

final class LegacyHealthCleanup {
    private LegacyHealthCleanup() {}

    static {
        SOLSweetPotato.LOGGER.info("Apple Pie automatic legacy health cleanup is active");
    }

    static void removeSavedBonuses(Player player) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) {
            return;
        }

        int removed = 0;
        for (AttributeModifier modifier : new ArrayList<>(health.getModifiers())) {
            UUID id = modifier.getId();
            String name = modifier.getName();
            if (id.version() == 4
                    && modifier.getAmount() == 1.0
                    && modifier.getOperation() == AttributeModifier.Operation.ADDITION
                    && ("generic.max_health_modifier_1.0".equals(name)
                        || "minecraft:generic.max_health_modifier_1.0".equals(name))
                    && health.removePermanentModifier(id)) {
                removed++;
            }
        }

        if (removed > 0) {
            SOLSweetPotato.LOGGER.info("Removed {} saved Apple Pie health modifiers for {}",
                    removed, player.getUUID());
        }

    }

    static void clampAfterRefresh(Player player) {
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }
}
