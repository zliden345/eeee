package com.cloudmon.client;

import com.cloudmon.CloudmonEntity;
import com.cloudmon.CloudmonMod;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public class CloudmonRenderer extends MobEntityRenderer<CloudmonEntity, LivingEntityRenderState, CloudmonModel> {
    private static final Identifier TEXTURE = Identifier.of(CloudmonMod.ID, "textures/entity/palette.png");

    public CloudmonRenderer(EntityRendererFactory.Context ctx, ModelPart root) {
        super(ctx, new CloudmonModel(root), 0.4f);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTexture(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
