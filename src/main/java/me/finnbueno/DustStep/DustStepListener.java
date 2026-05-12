package me.finnbueno.DustStep;

import com.projectkorra.projectkorra.BendingPlayer;
import com.projectkorra.projectkorra.ability.CoreAbility;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.jetbrains.annotations.Nullable;

public class DustStepListener implements Listener {

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) return;

        DustStep dustStep = findDustStep(event.getPlayer());
        if (dustStep == null) return;

        dustStep.raisePillar();
    }

    @EventHandler
    public void onHit(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_AIR && event.getAction() != Action.LEFT_CLICK_BLOCK) return;

        DustStep dustStep = findDustStep(event.getPlayer());
        if (dustStep == null) return;

        dustStep.handleJump();
    }

    @Nullable
    private static DustStep findDustStep(Player player) {
        BendingPlayer bPlayer = BendingPlayer.getBendingPlayer(player);
        if (bPlayer == null) return null;

        return CoreAbility.getAbility(player, DustStep.class);
    }

}
