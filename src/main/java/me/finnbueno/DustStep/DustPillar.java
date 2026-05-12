package me.finnbueno.DustStep;

import com.projectkorra.projectkorra.earthbending.EarthBlast;
import com.projectkorra.projectkorra.util.TempBlock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.util.Vector;

public class DustPillar {
    private final Block source;
    private final long createdAt, maxLifetime;
    private final BlockData sourceData;

    public DustPillar(Block source, long createdAt, long maxLifetime) {
        this.source = source;
        this.sourceData = source.getBlockData();
        this.createdAt = createdAt;
        this.maxLifetime = maxLifetime;
        temporarilyMarkSource();
    }

    private void temporarilyMarkSource() {
        Material newMaterial = switch (this.source.getType()) {
            case Material.GRASS_BLOCK -> Material.DIRT;
            case Material.SAND -> Material.SANDSTONE;
            case Material.RED_SAND -> Material.RED_SANDSTONE;
            case Material.STONE -> Material.COBBLESTONE;
            default -> Material.STONE;
        };
        new TempBlock(source, newMaterial.createBlockData(), maxLifetime);
    }

    public boolean hasExpired() {
        return System.currentTimeMillis() > this.createdAt + this.maxLifetime;
    }

    public void display(Location target) {
        if (target == null) {
            return;
        }

        World world = source.getWorld();
        if (!world.equals(target.getWorld())) {
            return;
        }

        Location start = source.getLocation().add(0.5, 0.5, 0.5);

        Vector path = target.toVector().subtract(start.toVector());
        double distance = path.length();

        if (distance < 1.0) {
            playParticlesAt(start, 1);
            return;
        }

        double step = .25;
        Vector direction = path.normalize().multiply(step);
        for (double travelled = 0.0; travelled <= distance; travelled += step) {
            Location point = start.add(direction);
            double progress = travelled / distance;
            double wideness = Math.pow(1.0 - progress, 2.0);
            wideness = Math.clamp(wideness, 0.0, 1.0);
            playParticlesAt(point, wideness);
        }
    }

    /**
     * Spawns the particles for the pillar
     * @param location Where to spawn the particles
     * @param wideness How wide the spread should be (0…1)
     */
    private void playParticlesAt(Location location, double wideness) {
        World world = location.getWorld();
        if (world == null) return;

        double offset = wideness * .2 + 0.02;

        world.spawnParticle(Particle.DUST, location, 2, offset, offset * .1, offset, .5, new Particle.DustOptions(this.sourceData.getMapColor(), 1));
        world.spawnParticle(Particle.BLOCK, location, 1, offset, offset * .1, offset, 0, this.sourceData);
    }
}
