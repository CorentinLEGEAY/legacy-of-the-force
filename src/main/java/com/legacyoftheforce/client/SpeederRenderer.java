package com.legacyoftheforce.client;

import com.legacyoftheforce.speeder.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Renders actual placed modules and cosmetic supports; no client performance calculation. */
public final class SpeederRenderer extends EntityRenderer<SpeederEntity> {
    private final ItemRenderer items;
    // Values never reference the key: removed vehicles/worlds can be collected normally.
    private final Map<SpeederEntity, RenderLayout> layouts = new WeakHashMap<>();
    private record RenderModule(int index, String kind, double x, double y, double z, int rotation,
            ItemStack powered, ItemStack unpowered) {}
    private record RenderLayout(SpeederBlueprint.Plan plan, List<RenderModule> modules,List<SpeederFrameRenderer.Box> frame,
            List<SpeederHullGeometry.Face> hull,double centerX,double floor,double centerZ) {
        private static RenderLayout create(SpeederBlueprint.Plan plan) {
            int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
            int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE, floor = Integer.MAX_VALUE;
            for (var part : plan.modules()) {
                minX = Math.min(minX, part.at().x()); maxX = Math.max(maxX, part.at().x());
                minZ = Math.min(minZ, part.at().z()); maxZ = Math.max(maxZ, part.at().z());
                floor = Math.min(floor, part.at().y());
            }
            double centerX = (minX + maxX) / 2.0, centerZ = (minZ + maxZ) / 2.0;
            var modules = new ArrayList<RenderModule>();
            for (int i = 0; i < plan.modules().size(); i++) {
                var part = plan.modules().get(i);
                int index = SpeederContent.index(part.kind());
                if (index < 0) continue;
                modules.add(new RenderModule(i, part.kind().getPath(), (part.at().x() - centerX) * .5,
                        (part.at().y() - floor) * .5 + .25, (part.at().z() - centerZ) * .5, part.rotation(),
                        SpeederColors.module(index, plan.primary(), plan.secondary(), plan.accent(), plan.lighting(), plan.pattern(), true),
                        SpeederColors.module(index, plan.primary(), plan.secondary(), plan.accent(), plan.lighting(), plan.pattern(), false)));
            }
            var points=modules.stream().map(part->new SpeederFrameRenderer.Point((float)part.x(),(float)part.y()-.135f,(float)part.z())).toList();
            var hull=SpeederHullRenderer.geometry(plan.modules().stream().map(part->new SpeederHullGeometry.Module(part.kind().getPath(),part.at().x(),part.at().y(),part.at().z(),part.rotation())).toList());
            return new RenderLayout(plan,List.copyOf(modules),SpeederFrameRenderer.layout(points),hull,centerX,floor,centerZ);
        }
    }
    public SpeederRenderer(EntityRendererProvider.Context context) { super(context); items = context.getItemRenderer(); shadowRadius = .8f; }
    @Override public ResourceLocation getTextureLocation(SpeederEntity entity) { return TextureAtlas.LOCATION_BLOCKS; }
    @Override public void render(SpeederEntity entity, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffers, int light) {
        var plan = entity.visualPlan();
        if (plan.isPresent() && !plan.get().modules().isEmpty()) {
            var layout = layouts.get(entity);
            if (layout == null || layout.plan() != plan.get()) {
                layout = RenderLayout.create(plan.get());
                layouts.put(entity, layout);
            }
            double detail=VisualQuality.detailDistance();boolean simplified=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(entity.position())>detail*detail;
            poses.pushPose(); poses.mulPose(Axis.YP.rotationDegrees(180 - yaw));
            if(!simplified)SpeederFrameRenderer.render(layout.frame(),poses,buffers,light);
            if(!simplified){
                poses.pushPose();poses.translate(-layout.centerX()*.5,-layout.floor()*.5+.25,-layout.centerZ()*.5);poses.scale(.5f,.5f,.5f);
                SpeederHullRenderer.render(layout.hull(),plan.get().primary(),plan.get().secondary(),plan.get().accent(),plan.get().lighting(),entity.charge()>0,poses,buffers,light);
                poses.popPose();
            }
            for (var part : layout.modules()) {
                int health = entity.moduleHealth(part.index());
                poses.pushPose(); poses.translate(part.x(), part.y(), part.z());
                poses.mulPose(Axis.YP.rotationDegrees(-90 * part.rotation())); poses.scale(.5f, .5f, .5f);
                if(simplified)SpeederLod.render(part.kind(),plan.get().primary(),plan.get().secondary(),health<100,poses,buffers,light);
                else items.renderStatic(entity.charge()>0 && health>0 ? part.powered() : part.unpowered(), ItemDisplayContext.NONE, light,
                        health < 100 ? OverlayTexture.pack(0f, true) : OverlayTexture.NO_OVERLAY, poses, buffers, entity.level(), entity.getId());
                poses.popPose();
            }
            poses.popPose();
        }
        super.render(entity, yaw, partialTick, poses, buffers, light);
    }
}
