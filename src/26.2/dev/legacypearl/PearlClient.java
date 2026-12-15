package dev.legacypearl;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;

public final class PearlClient implements ClientModInitializer {
    static PearlConfig config;
    private final Map<UUID, Track> tracks = new LinkedHashMap<>();
    private ClientLevel lastWorld;
    private long sequence;
    private KeyMapping settings;
    private static final class Track {
        final long order;
        double x,z;
        long removedAt = -1;
        Track(long order) { this.order = order; }
    }
    @Override public void onInitializeClient() {
        config = PearlConfig.load();
        settings = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.legacy_pearl_engine.settings", InputConstants.KEY_P,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("legacy_pearl_engine", "controls"))));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("legacy_pearl_engine", "direction"), (ctx, counter) -> render(ctx));
    }
    private void tick(Minecraft client) {
        while (settings.consumeClick()) {
            if (client.gui.screen() == null) client.gui.setScreen(new PearlScreen());
        }
        if (lastWorld != client.level) { tracks.clear(); lastWorld = client.level; }
        if (client.level == null || client.player == null || !config.enabled) { tracks.clear(); return; }
        long now = System.nanoTime();
        Set<UUID> seen = new HashSet<>();
        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof ThrownEnderpearl pearl) || pearl.isRemoved()) continue;
            UUID id = pearl.getUUID();
            Entity owner = pearl.getOwner();
            if (owner == client.player || (owner != null && owner.getUUID().equals(client.player.getUUID())) || (owner == null && !config.includeUnknown)) {
                tracks.remove(id); continue;
            }
            seen.add(id);
            Track t = tracks.computeIfAbsent(id, k -> new Track(++sequence));
            t.x = pearl.getX(); t.z = pearl.getZ(); t.removedAt = -1;
        }
        tracks.forEach((id,t) -> { if (!seen.contains(id) && t.removedAt < 0) t.removedAt = now; });
        tracks.values().removeIf(t -> t.removedAt >= 0 && now - t.removedAt >= config.seconds * 1_000_000_000L);
    }
    private void render(GuiGraphicsExtractor ctx) {
        Minecraft c = Minecraft.getInstance();
        if (!config.enabled || c.player == null || c.gui.screen() != null || tracks.isEmpty()) return;
        int x = ctx.guiWidth()/2, y = ctx.guiHeight()/2;
        List<Track> list = new ArrayList<>(tracks.values());
        list.sort(Comparator.comparingLong((Track t) -> t.order).reversed());
        if (config.circle) drawRing(ctx,x,y,config.radius,0x66000000 | config.ring);
        long now = System.nanoTime();
        int shown = 0;
        for (Track t : list) {
            if (t.removedAt >= 0 && now-t.removedAt >= config.seconds*1_000_000_000L) continue;
            if (shown++ >= config.maxPearls) break;
            double dx = t.x-c.player.getX(), dz=t.z-c.player.getZ();
            double yaw = Math.toRadians(c.player.getYRot());
            // Minecraft yaw 0 faces +Z; right vector is -X.
            double right = -dx*Math.cos(yaw)-dz*Math.sin(yaw);
            double forward = -dx*Math.sin(yaw)+dz*Math.cos(yaw);
            if (Math.hypot(right,forward)<0.01) continue;
            double a=Math.atan2(right,forward);
            arrow(ctx,x,y,config.radius,config.arrowSize,a,0xff000000 | (t.removedAt<0 ? config.active : config.landed));
        }
    }
    static void drawRing(GuiGraphicsExtractor ctx,int cx,int cy,int r,int color) {
        int x=r,y=0,err=1-r;
        while(x>=y) {
            pixel(ctx,cx+x,cy+y,color); pixel(ctx,cx+y,cy+x,color);
            pixel(ctx,cx-y,cy+x,color); pixel(ctx,cx-x,cy+y,color);
            pixel(ctx,cx-x,cy-y,color); pixel(ctx,cx-y,cy-x,color);
            pixel(ctx,cx+y,cy-x,color); pixel(ctx,cx+x,cy-y,color);
            y++; if(err<0) err+=2*y+1; else {x--;err+=2*(y-x)+1;}
        }
    }
    static void pixel(GuiGraphicsExtractor ctx,int x,int y,int color) {ctx.fill(x,y,x+1,y+1,color);}
    static void arrow(GuiGraphicsExtractor ctx,int cx,int cy,int r,int s,double a,int color) {
        double ux=Math.sin(a),uy=-Math.cos(a),vx=-uy,vy=ux;
        double bx=cx+ux*r,by=cy+uy*r;
        // Rasterize a small filled triangle facing outward.
        int bound=s+2;
        for(int x=(int)Math.floor(bx)-bound;x<=(int)Math.ceil(bx)+bound;x++)
            for(int y=(int)Math.floor(by)-bound;y<=(int)Math.ceil(by)+bound;y++) {
                double f=(x-bx)*ux+(y-by)*uy, w=(x-bx)*vx+(y-by)*vy;
                if(f>=-s*0.5 && f<=s && Math.abs(w)<=(s-f)*0.50) pixel(ctx,x,y,color);
            }
    }
}
