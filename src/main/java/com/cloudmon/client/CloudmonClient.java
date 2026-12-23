package com.cloudmon.client;

import com.cloudmon.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class CloudmonClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        for (Species s : Species.values()) {
            EntityModelLayer layer = new EntityModelLayer(Identifier.of(CloudmonMod.ID, s.id), "main");
            EntityModelLayerRegistry.registerModelLayer(layer, () -> CloudmonModel.create(s));
            EntityRendererRegistry.register(CloudmonMod.TYPES.get(s),
                ctx -> new CloudmonRenderer(ctx, ctx.getPart(layer)));
        }
    }
}
