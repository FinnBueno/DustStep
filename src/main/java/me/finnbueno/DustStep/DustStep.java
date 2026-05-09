package me.finnbueno.DustStep;

import com.projectkorra.projectkorra.ProjectKorra;
import com.projectkorra.projectkorra.ability.AddonAbility;
import com.projectkorra.projectkorra.ability.ComboAbility;
import com.projectkorra.projectkorra.ability.EarthAbility;
import com.projectkorra.projectkorra.ability.util.ComboManager;
import com.projectkorra.projectkorra.attribute.Attribute;
import com.projectkorra.projectkorra.configuration.ConfigManager;
import com.projectkorra.projectkorra.util.ClickType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;

public class DustStep extends EarthAbility implements AddonAbility, ComboAbility {

    private static final int RANGE = 10;

    public static final String DEFAULT_INSTRUCTIONS = "Catapult (Shift Twice) > EarthBlast (Left Click) > Shift to raise pillar, click to jump";
    public static final String DEFAULT_DESCRIPTION = """
            Earthbenders are able to use their bending to catapult themselves into the air by creating a thin pillar of dust beneath them. The pillars that rise provide momentary support to make quick jumps.
            To use, launch yourself using the initial steps of the combo. Then, press shift while looking at earth beneath you (within 10 blocks), to raise up a thin pillar. Then, left click to launch yourself from it.
            Beware that a pillar will only remain raised for a very brief moment, so be quick!
            """;

    @Attribute(Attribute.COOLDOWN)
    private long cooldown;
    private int jumpAmmunition;
    private long pillarLifetime;
    private double jumpStrength;

    private DustPillar activePillar;
    private long lastJumpTime;

    public DustStep(Player player) {
        super(player);

        initFields();
        launch();
        this.lastJumpTime = System.currentTimeMillis();
        start();
    }

    private void initFields() {
        this.jumpAmmunition = ConfigManager.getConfig().getInt("ExtraAbilities.FinnBueno.DustStep.MaxJumps");
        this.cooldown = ConfigManager.getConfig().getLong("ExtraAbilities.FinnBueno.DustStep.Cooldown");
        this.pillarLifetime = ConfigManager.getConfig().getLong("ExtraAbilities.FinnBueno.DustStep.PillarLifetime");
        this.jumpStrength = ConfigManager.getConfig().getDouble("ExtraAbilities.FinnBueno.DustStep.JumpStrength");
    }

    public void raisePillar() {
        Block source = EarthAbility.getEarthSourceBlock(player, getName(), RANGE);
        if (source == null) return;

        this.activePillar = new DustPillar(source, System.currentTimeMillis(), this.pillarLifetime);
        playSandbendingSound(getLocation());
    }

    public void jump() {
        if (this.activePillar == null) return;

        launch();

        this.activePillar = null;
        this.lastJumpTime = System.currentTimeMillis();
        this.jumpAmmunition--;
    }

    private void launch() {
        player.setVelocity(player.getEyeLocation().getDirection().multiply(this.jumpStrength));
        playSandbendingSound(getLocation());
    }

    @Override
    public void progress() {
        if (player.isDead() || !player.isOnline()) {
            remove();
        }

        if (this.jumpAmmunition <= 0) {
            remove();
        }

        if (this.activePillar != null) {
            this.activePillar.display(getLocation());

            if (this.activePillar.hasExpired()) {
                remove();
            }
            // don't allow more than 1.5 seconds between jumping and creating a new pillar
        } else if (System.currentTimeMillis() - lastJumpTime > 1500) {
            remove();
        }
    }

    @Override
    public void remove() {
        bPlayer.addCooldown(this);
        super.remove();
    }

    @Override
    public boolean isSneakAbility() {
        return true;
    }

    @Override
    public boolean isHarmlessAbility() {
        return true;
    }

    @Override
    public long getCooldown() {
        return this.cooldown;
    }

    @Override
    public String getName() {
        return "DustStep";
    }

    @Override
    public Location getLocation() {
        return player.getLocation();
    }

    @Override
    public void load() {
        ProjectKorra.plugin.getServer().getPluginManager().registerEvents(new DustStepListener(), ProjectKorra.plugin);

        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.FinnBueno.DustStep.MaxJumps", 3);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.FinnBueno.DustStep.Cooldown", 5000);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.FinnBueno.DustStep.PillarLifetime", 500);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.FinnBueno.DustStep.JumpStrength", .3);

        ConfigManager.defaultConfig.save();

        ConfigManager.languageConfig.get().addDefault("Abilities.Earth.Combo.DustStep.Description", DEFAULT_DESCRIPTION);
        ConfigManager.languageConfig.get().addDefault("Abilities.Earth.Combo.DustStep.Instructions", DEFAULT_INSTRUCTIONS);

        ConfigManager.languageConfig.save();
    }

    @Override
    public void stop() {}

    @Override
    public String getAuthor() {
        return "FinnBueno";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public DustStep createNewComboInstance(Player player) {
        return new DustStep(player);
    }

    @Override
    public ArrayList<ComboManager.AbilityInformation> getCombination() {
        return new ArrayList<>(Arrays.asList(
                new ComboManager.AbilityInformation("Catapult", ClickType.SHIFT_DOWN),
                new ComboManager.AbilityInformation("Catapult", ClickType.SHIFT_UP),
                new ComboManager.AbilityInformation("Catapult", ClickType.SHIFT_DOWN),
                new ComboManager.AbilityInformation("EarthBlast", ClickType.LEFT_CLICK)
        ));
    }
}
