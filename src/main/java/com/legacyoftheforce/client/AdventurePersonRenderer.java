package com.legacyoftheforce.client;
import com.legacyoftheforce.quests.AdventurePersonEntity;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
/** Original locally authored costumes on Minecraft's standard articulated humanoid. */
public final class AdventurePersonRenderer extends HumanoidMobRenderer<AdventurePersonEntity,AdventurePersonModel> {
    public AdventurePersonRenderer(EntityRendererProvider.Context context,com.legacyoftheforce.quests.AdventureRole role){super(context,new AdventurePersonModel(role),.35f);}
    @Override public boolean shouldRender(AdventurePersonEntity person,net.minecraft.client.renderer.culling.Frustum frustum,double x,double y,double z){
        return super.shouldRender(person,frustum,x,y,z)||person.distanceToSqr(x,y,z)<=4096&&frustum.isVisible(person.getBoundingBox().inflate(.35,.25,.35));
    }
    @Override public ResourceLocation getTextureLocation(AdventurePersonEntity person){return ResourceLocation.fromNamespaceAndPath("legacyoftheforce","textures/entity/people/"+person.role().key()+".png");}
}
