package me.finnbueno.DustStep;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;

public class DustPillar {
    private final Block source;
    private final long createdAt, maxLifetime;

    public DustPillar(Block source, long createdAt, long maxLifetime) {
        this.source = source;
        this.createdAt = createdAt;
        this.maxLifetime = maxLifetime;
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
            world.spawnParticle(Particle.DUST_PILLAR, start, 1, source.getBlockData());
        } else {
            Vector direction = path.normalize();
            double step = 0.25;
            for (double travelled = 0.0; travelled <= distance; travelled += step) {
                Vector point = start.toVector().add(direction.clone().multiply(travelled));
                world.spawnParticle(Particle.DUST_PILLAR, point.getX(), point.getY(), point.getZ(), 1, 0, 0, 0, 0, source.getBlockData());
            }
        }

        world.spawnParticle(Particle.DUST_PILLAR, target, 1, source.getBlockData());
    }
}
