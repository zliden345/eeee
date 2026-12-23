package com.cloudmon.client;

import com.cloudmon.Species;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;

public class CloudmonModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart tail;

    public CloudmonModel(ModelPart root) {
        super(root);
        tail = root.getChild("tail");
    }

    public static TexturedModelData create(Species species) {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        switch (species) {
            case FIREROD -> firerod(root);
            case AKVAN -> akvan(root);
            case MUSTAFRA -> mustafra(root);
            case BLITZ -> blitz(root);
        }
        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public void setAngles(LivingEntityRenderState state) {
        super.setAngles(state);
        tail.yaw = (float) Math.sin(state.age * 0.15f) * 0.35f;
    }

    private static void firerod(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
                    .uv(0, 0).cuboid(-4, 19, -3, 2, 5, 2)
                    .uv(0, 0).cuboid(-4, 19, 4, 2, 5, 2)
                    .uv(0, 0).cuboid(2, 19, -3, 2, 5, 2)
                    .uv(0, 0).cuboid(2, 19, 4, 2, 5, 2)
                    .uv(0, 0).cuboid(-4, 13, -3, 8, 6, 8)
                    .uv(32, 0).cuboid(-3, 18, -2, 6, 2, 6)
                    .uv(0, 0).cuboid(-4, 7, -8, 8, 7, 6)
                    .uv(32, 0).cuboid(-2, 11, -10, 4, 3, 2)
                    .uv(0, 64).cuboid(-1, 11, -11, 2, 1, 1)
                    .uv(0, 0).cuboid(-4, 4, -6, 2, 3, 2)
                    .uv(0, 0).cuboid(2, 4, -6, 2, 3, 2)
                    .uv(64, 0).cuboid(-4, 2, -6, 2, 2, 2)
                    .uv(64, 0).cuboid(2, 2, -6, 2, 2, 2)
                    .uv(96, 0).cuboid(-4, 1, -5, 1, 1, 1)
                    .uv(96, 0).cuboid(3, 1, -5, 1, 1, 1)
                    .uv(0, 64).cuboid(-3, 9, -9, 1, 2, 1)
                    .uv(0, 64).cuboid(2, 9, -9, 1, 2, 1), ModelTransform.NONE);
        root.addChild("tail", ModelPartBuilder.create()
                    .uv(0, 0).cuboid(-1, -1, 0, 2, 2, 4)
                    .uv(64, 0).cuboid(-2, -4, 3, 4, 5, 3)
                    .uv(96, 0).cuboid(-1, -6, 4, 2, 3, 2), ModelTransform.pivot(0, 15, 5));
    }

    private static void akvan(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
                    .uv(0, 32).cuboid(-4, 10, -6, 8, 8, 8)
                    .uv(0, 32).cuboid(-4, 11, 2, 8, 6, 4)
                    .uv(32, 32).cuboid(-3, 18, -5, 6, 2, 8)
                    .uv(32, 32).cuboid(-1, 6, -3, 2, 4, 6)
                    .uv(32, 32).cuboid(-7, 15, -2, 3, 1, 4)
                    .uv(32, 32).cuboid(4, 15, -2, 3, 1, 4)
                    .uv(32, 0).cuboid(-3, 11, -7, 2, 3, 1)
                    .uv(32, 0).cuboid(1, 11, -7, 2, 3, 1)
                    .uv(0, 64).cuboid(-2, 12, -8, 1, 2, 1)
                    .uv(0, 64).cuboid(1, 12, -8, 1, 2, 1)
                    .uv(32, 64).cuboid(-3, 16, -7, 6, 1, 1)
                    .uv(32, 64).cuboid(-4, 15, -7, 1, 1, 1)
                    .uv(32, 64).cuboid(3, 15, -7, 1, 1, 1)
                    .uv(32, 64).cuboid(-2, 17, -7, 4, 1, 1)
                    .uv(32, 32).cuboid(-2, 20, -2, 4, 4, 2), ModelTransform.NONE);
        root.addChild("tail", ModelPartBuilder.create()
                    .uv(0, 32).cuboid(-1, -2, 0, 2, 4, 3)
                    .uv(32, 32).cuboid(-1, -5, 3, 2, 8, 2), ModelTransform.pivot(0, 14, 6));
    }

    private static void mustafra(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
                    .uv(64, 32).cuboid(-4, 18, -3, 2, 6, 2)
                    .uv(64, 32).cuboid(-4, 18, 4, 2, 6, 2)
                    .uv(64, 32).cuboid(2, 18, -3, 2, 6, 2)
                    .uv(64, 32).cuboid(2, 18, 4, 2, 6, 2)
                    .uv(64, 32).cuboid(-4, 11, -3, 8, 7, 8)
                    .uv(96, 32).cuboid(-4, 10, -3, 8, 1, 8)
                    .uv(64, 32).cuboid(-3, 6, -8, 6, 7, 6)
                    .uv(64, 64).cuboid(-3, 10, -10, 6, 3, 2)
                    .uv(0, 64).cuboid(-2, 11, -11, 1, 1, 1)
                    .uv(0, 64).cuboid(1, 11, -11, 1, 1, 1)
                    .uv(96, 64).cuboid(-3, 4, -5, 1, 2, 1)
                    .uv(96, 64).cuboid(2, 4, -5, 1, 2, 1)
                    .uv(64, 32).cuboid(-6, 7, -5, 3, 2, 1)
                    .uv(64, 32).cuboid(3, 7, -5, 3, 2, 1)
                    .uv(0, 64).cuboid(-2, 8, -9, 1, 2, 1)
                    .uv(0, 64).cuboid(1, 8, -9, 1, 2, 1)
                    .uv(96, 32).cuboid(-3, 8, -2, 1, 2, 1)
                    .uv(96, 32).cuboid(-3, 8, 1, 1, 2, 1)
                    .uv(96, 32).cuboid(-3, 8, 4, 1, 2, 1)
                    .uv(96, 32).cuboid(0, 8, -2, 1, 2, 1)
                    .uv(96, 32).cuboid(0, 8, 1, 1, 2, 1)
                    .uv(96, 32).cuboid(0, 8, 4, 1, 2, 1)
                    .uv(96, 32).cuboid(2, 8, -2, 1, 2, 1)
                    .uv(96, 32).cuboid(2, 8, 1, 1, 2, 1)
                    .uv(96, 32).cuboid(2, 8, 4, 1, 2, 1)
                    .uv(96, 32).cuboid(-1, 4, -6, 1, 2, 1)
                    .uv(96, 32).cuboid(0, 4, -6, 1, 2, 1), ModelTransform.NONE);
        root.addChild("tail", ModelPartBuilder.create()
                    .uv(64, 32).cuboid(-1, 0, 0, 1, 5, 1)
                    .uv(96, 32).cuboid(-2, 4, -1, 3, 3, 3), ModelTransform.pivot(0, 13, 5));
    }

    private static void blitz(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
                    .uv(96, 0).cuboid(-4, 20, -3, 2, 4, 2)
                    .uv(96, 0).cuboid(-4, 20, 4, 2, 4, 2)
                    .uv(96, 0).cuboid(2, 20, -3, 2, 4, 2)
                    .uv(96, 0).cuboid(2, 20, 4, 2, 4, 2)
                    .uv(96, 0).cuboid(-3, 15, -3, 6, 5, 8)
                    .uv(32, 0).cuboid(-2, 19, -2, 4, 1, 5)
                    .uv(96, 0).cuboid(-4, 9, -8, 8, 7, 6)
                    .uv(32, 0).cuboid(-2, 13, -9, 4, 3, 1)
                    .uv(64, 64).cuboid(-1, 13, -10, 2, 1, 1)
                    .uv(96, 0).cuboid(-4, 6, -6, 3, 3, 2)
                    .uv(96, 0).cuboid(1, 6, -6, 3, 3, 2)
                    .uv(64, 64).cuboid(-3, 7, -7, 1, 2, 1)
                    .uv(64, 64).cuboid(2, 7, -7, 1, 2, 1)
                    .uv(0, 64).cuboid(-3, 11, -9, 1, 2, 1)
                    .uv(0, 64).cuboid(2, 11, -9, 1, 2, 1), ModelTransform.NONE);
        root.addChild("tail", ModelPartBuilder.create()
                    .uv(96, 0).cuboid(-1, -1, 0, 2, 2, 4)
                    .uv(96, 0).cuboid(-1, -6, 3, 2, 6, 2)
                    .uv(32, 0).cuboid(-1, -8, 3, 2, 2, 2), ModelTransform.pivot(0, 17, 5));
    }
}
