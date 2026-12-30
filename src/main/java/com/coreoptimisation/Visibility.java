package com.coreoptimisation;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/** Render thread par chalta hai. Results thodi der cache hote hain taaki har frame ray na chale. */
public final class Visibility {
    private static final long HIDDEN_RECHECK_NANOS = 50_000_000L;   // chhupi cheez jaldi wapas aaye
    private static final long VISIBLE_RECHECK_NANOS = 150_000_000L;

    private record Result(boolean visible, long expires) {}

    private static final Map<Object, Result> CACHE = new WeakHashMap<>();

    public static boolean isHidden(Entity entity) {
        if (!Config.cullEntities) return false;
        Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
        // Players aur naam wale mobs hamesha render (nametag), glowing bhi
        if (entity == camera.entity() || entity instanceof Player
                || entity.isCurrentlyGlowing() || entity.hasCustomName()) {
            return false;
        }
        AABB box = entity.getBoundingBox().inflate(0.25);
        if (box.getXsize() > 8 || box.getYsize() > 8 || box.getZsize() > 8) return false;
        return !check(entity, camera.position(), box);
    }

    public static boolean isHidden(BlockEntity blockEntity) {
        if (!Config.cullBlockEntities || blockEntity.getLevel() == null) return false;
        AABB box = new AABB(blockEntity.getBlockPos());
        if (blockEntity instanceof BannerBlockEntity) box = box.expandTowards(0, 1, 0);
        return !check(blockEntity, Minecraft.getInstance().gameRenderer.mainCamera().position(), box);
    }

    private static boolean check(Object key, Vec3 eye, AABB box) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return true;

        double distance = eye.distanceToSqr(box.getCenter());
        if (distance < 16 || distance > (double) Config.maxDistance * Config.maxDistance) return true;

        long now = System.nanoTime();
        Result cached = CACHE.get(key);
        if (cached != null && now < cached.expires()) return cached.visible();

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean visible = LineOfSight.canSee(
                (x, y, z) -> level.getBlockState(pos.set(x, y, z)).isSolidRender(),
                eye.x, eye.y, eye.z,
                box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
        CACHE.put(key, new Result(visible, now + (visible ? VISIBLE_RECHECK_NANOS : HIDDEN_RECHECK_NANOS)));
        return visible;
    }
}
