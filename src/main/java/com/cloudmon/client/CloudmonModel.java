package com.cloudmon.client;

import com.cloudmon.Species;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;

public class CloudmonModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart head, tail;
    private final ModelPart[] legs = new ModelPart[4];

    public CloudmonModel(ModelPart root) {
        super(root);
        head = root.getChild("head");
        tail = root.getChild("tail");
        for (int i = 0; i < 4; i++) legs[i] = root.getChild("leg" + i);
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
        tail.yaw = (float) Math.sin(state.age * 0.15f) * 0.4f;
        head.pivotY = (float) Math.sin(state.age * 0.08f) * 0.35f;
        float swing = (float) Math.cos(state.limbFrequency * 0.67f) * 1.2f * state.limbAmplitudeMultiplier;
        // У Аквана вместо ног плавники: у них пустые части, их можно качать так же.
        for (int i = 0; i < 4; i++) legs[i].pitch = (i == 0 || i == 3) ? swing : -swing;
    }

    private static void firerod(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-4, 12, -3, 8, 6, 8)
            .uv(0, 0).cuboid(-3, 11.5f, -2, 6, 1, 6)
            .uv(32, 0).cuboid(-3, 17, -3.5f, 6, 2, 7)
            .uv(32, 0).cuboid(-2.5f, 13, -4, 5, 5, 1)
            .uv(32, 0).cuboid(-1.5f, 12, -4.5f, 3, 4, 1)
            .uv(0, 96).cuboid(-1.5f, 11, -1, 3, 1, 5), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-4, 5, -9, 8, 7, 6)
            .uv(0, 0).cuboid(-3, 4.5f, -8, 6, 1, 4)
            .uv(32, 0).cuboid(-4.5f, 9, -8.5f, 1, 3, 4)
            .uv(32, 0).cuboid(3.5f, 9, -8.5f, 1, 3, 4)
            .uv(32, 0).cuboid(-2, 9, -11, 4, 3, 2)
            .uv(0, 64).cuboid(-1, 8.75f, -11.5f, 2, 1.25f, 1)
            .uv(64, 64).cuboid(-0.75f, 11.5f, -11.2f, 1.5f, 1.2f, 0.4f)
            .uv(0, 0).cuboid(-4.5f, 2, -7, 3, 3, 2)
            .uv(0, 0).cuboid(1.5f, 2, -7, 3, 3, 2)
            .uv(64, 0).cuboid(-4.25f, 0, -6.75f, 2.5f, 2, 1.5f)
            .uv(64, 0).cuboid(1.75f, 0, -6.75f, 2.5f, 2, 1.5f)
            .uv(96, 0).cuboid(-3.75f, -1.5f, -6.5f, 1.5f, 1.5f, 1)
            .uv(96, 0).cuboid(2.25f, -1.5f, -6.5f, 1.5f, 1.5f, 1)
            .uv(64, 0).cuboid(-1, 3, -8, 2, 2, 2)
            .uv(96, 0).cuboid(-0.5f, 2, -7.5f, 1, 1, 1)
            .uv(96, 96).cuboid(-3.25f, 6.5f, -9.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(-2.5f, 7.0f, -9.700000000000001f, 1.5f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(-2.35f, 7.2f, -9.9f, 0.6f, 0.6f, 0.3f)
            .uv(96, 96).cuboid(1.25f, 6.5f, -9.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(1.0f, 7.0f, -9.700000000000001f, 1.5f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(1.35f, 7.2f, -9.9f, 0.6f, 0.6f, 0.3f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 4.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 18, -2.5f));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 4.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 18, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 4.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 18, -2.5f));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 4.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 18, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1, -1, 0, 2, 2, 4)
            .uv(0, 96).cuboid(-1.5f, -2, 3, 3, 3, 2)
            .uv(64, 0).cuboid(-2.5f, -6, 3.5f, 5, 5, 3)
            .uv(64, 0).cuboid(-1.5f, -8, 4, 3, 2, 2)
            .uv(96, 0).cuboid(-1.5f, -5, 6.3f, 3, 3, 1)
            .uv(96, 0).cuboid(-0.5f, -10, 4.5f, 1, 2, 1)
            .uv(96, 0).cuboid(-1, -4.5f, 3, 2, 2, 0.6f), ModelTransform.pivot(0, 14, 5));
    }

    private static void akvan(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(0, 32).cuboid(-4, 9, -6, 8, 9, 8)
            .uv(0, 32).cuboid(-3, 8, -5, 6, 1, 7)
            .uv(0, 32).cuboid(-5, 11, -5, 1, 6, 6)
            .uv(0, 32).cuboid(4, 11, -5, 1, 6, 6)
            .uv(0, 32).cuboid(-3, 10, 2, 6, 7, 3)
            .uv(0, 32).cuboid(-2, 11, 5, 4, 5, 2)
            .uv(32, 32).cuboid(-3, 18, -5, 6, 1.5f, 7)
            .uv(32, 32).cuboid(-3.5f, 15, -6.5f, 7, 4, 1)
            .uv(64, 96).cuboid(-0.75f, 4, -3, 1.5f, 4, 5)
            .uv(64, 96).cuboid(-0.75f, 5.5f, 2, 1.5f, 2.5f, 2)
            .uv(32, 32).cuboid(-1, 19.5f, -2, 2, 3, 3)
            .uv(64, 64).cuboid(-4.5f, 14, -6.2f, 1.5f, 1.5f, 0.5f)
            .uv(64, 64).cuboid(3, 14, -6.2f, 1.5f, 1.5f, 0.5f)
            .uv(0, 64).cuboid(-2.5f, 15.2f, -7, 5, 2, 0.6f)
            .uv(32, 64).cuboid(-4, 14, -7.5f, 1.2f, 1.2f, 1)
            .uv(32, 64).cuboid(2.8f, 14, -7.5f, 1.2f, 1.2f, 1)
            .uv(32, 64).cuboid(-3.2f, 14.8f, -7.6f, 1.4f, 1, 1)
            .uv(32, 64).cuboid(1.8f, 14.8f, -7.6f, 1.4f, 1, 1)
            .uv(32, 64).cuboid(-2, 15.2f, -7.7f, 4, 0.8f, 1)
            .uv(32, 64).cuboid(-2.5f, 17, -7.7f, 5, 1.2f, 1)
            .uv(96, 96).cuboid(-1, 15.9f, -7.3f, 2, 0.6f, 0.4f)
            .uv(96, 96).cuboid(-1.5f, 9.5f, -6.2f, 1, 1, 0.3f)
            .uv(96, 96).cuboid(-3, 10.5f, -6.5f, 2, 3.5f, 0.6f)
            .uv(0, 64).cuboid(-2.25f, 11.0f, -6.8f, 1.5f, 3.0f, 0.4f)
            .uv(96, 96).cuboid(-2.1f, 11.2f, -7.0f, 0.6f, 0.6f, 0.3f)
            .uv(96, 96).cuboid(1, 10.5f, -6.5f, 2, 3.5f, 0.6f)
            .uv(0, 64).cuboid(0.75f, 11.0f, -6.8f, 1.5f, 3.0f, 0.4f)
            .uv(96, 96).cuboid(1.1f, 11.2f, -7.0f, 0.6f, 0.6f, 0.3f), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(32, 32).cuboid(-7, 14, -3, 3, 1, 5)
            .uv(32, 32).cuboid(-8, 13.5f, -2, 1, 1, 4), ModelTransform.NONE);
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(32, 32).cuboid(4, 14, -3, 3, 1, 5)
            .uv(32, 32).cuboid(7, 13.5f, -2, 1, 1, 4), ModelTransform.NONE);
        root.addChild("leg2", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("leg3", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("tail", ModelPartBuilder.create()
            .uv(0, 32).cuboid(-1, -2, 0, 2, 4, 2)
            .uv(64, 96).cuboid(-0.75f, -4, 1.5f, 1.5f, 3, 3)
            .uv(64, 96).cuboid(-0.75f, 1, 1.5f, 1.5f, 3, 3)
            .uv(32, 32).cuboid(-0.5f, -6, 3.5f, 1, 3, 2)
            .uv(32, 32).cuboid(-0.5f, 3, 3.5f, 1, 3, 2), ModelTransform.pivot(0, 13.5f, 7));
    }

    private static void mustafra(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-4, 10, -3, 8, 7, 8)
            .uv(96, 32).cuboid(-4.5f, 9, -3.5f, 9, 2, 8)
            .uv(96, 32).cuboid(-4.6f, 11, -1, 1, 2, 2)
            .uv(96, 32).cuboid(3.6f, 11, 2, 1, 3, 2)
            .uv(96, 32).cuboid(-4.6f, 11, 3, 1, 1.5f, 2)
            .uv(32, 0).cuboid(-2.5f, 16.5f, -2, 5, 1, 5)
            .uv(96, 32).cuboid(-4, 7, -2, 1, 2, 1)
            .uv(96, 32).cuboid(-2, 7.5f, 0, 1, 1.5f, 1)
            .uv(96, 32).cuboid(1, 7, -1, 1, 2, 1)
            .uv(96, 32).cuboid(3, 7.5f, 1, 1, 1.5f, 1)
            .uv(96, 32).cuboid(-3, 7, 3, 1, 2, 1)
            .uv(96, 32).cuboid(0, 8, 2, 1, 1, 1)
            .uv(96, 32).cuboid(2, 7, 4, 1, 2, 1)
            .uv(64, 32).cuboid(-1, 7.5f, 4, 1, 1.5f, 1), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-3.5f, 5, -8, 7, 7, 6)
            .uv(64, 64).cuboid(-3, 9, -10, 6, 3.5f, 2)
            .uv(0, 64).cuboid(-2, 10, -10.3f, 1, 1, 0.4f)
            .uv(0, 64).cuboid(1, 10, -10.3f, 1, 1, 0.4f)
            .uv(96, 64).cuboid(-1, 11.8f, -10.2f, 2, 0.4f, 0.4f)
            .uv(96, 64).cuboid(-3, 2.5f, -5, 1.2f, 2.5f, 1.2f)
            .uv(96, 64).cuboid(1.8f, 2.5f, -5, 1.2f, 2.5f, 1.2f)
            .uv(32, 0).cuboid(-3, 1.5f, -5, 1.2f, 1, 1.2f)
            .uv(32, 0).cuboid(1.8f, 1.5f, -5, 1.2f, 1, 1.2f)
            .uv(64, 32).cuboid(-6.5f, 6.5f, -5, 3, 2, 1.5f)
            .uv(64, 32).cuboid(3.5f, 6.5f, -5, 3, 2, 1.5f)
            .uv(64, 64).cuboid(-6, 7, -5.3f, 2, 1, 0.4f)
            .uv(64, 64).cuboid(4, 7, -5.3f, 2, 1, 0.4f)
            .uv(96, 32).cuboid(-2, 3.5f, -7, 4, 1.5f, 3)
            .uv(64, 64).cuboid(-0.75f, 2, -6.5f, 1.5f, 1.5f, 1.5f)
            .uv(96, 0).cuboid(-0.25f, 1.8f, -6, 0.5f, 0.5f, 0.5f)
            .uv(96, 96).cuboid(-2.9f, 6, -8.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(-2.15f, 6.5f, -8.700000000000001f, 1.5f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(-2.0f, 6.7f, -8.9f, 0.6f, 0.6f, 0.3f)
            .uv(96, 96).cuboid(0.9f, 6, -8.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(0.65f, 6.5f, -8.700000000000001f, 1.5f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(1.0f, 6.7f, -8.9f, 0.6f, 0.6f, 0.3f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(96, 64).cuboid(-1.75f, 5.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 17, -2.5f));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(96, 64).cuboid(-1.75f, 5.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 17, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(96, 64).cuboid(-1.75f, 5.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 17, -2.5f));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(96, 64).cuboid(-1.75f, 5.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 17, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-0.5f, 0, 0, 1, 6, 1)
            .uv(96, 32).cuboid(-1.5f, 5, -1, 3, 3, 3)
            .uv(64, 32).cuboid(-1, 7.5f, -0.5f, 2, 1.5f, 2), ModelTransform.pivot(0, 12, 5));
    }

    private static void blitz(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-3, 13, -3, 6, 5, 8)
            .uv(32, 0).cuboid(-2, 17, -3.3f, 4, 1.5f, 6)
            .uv(32, 0).cuboid(-2, 13.5f, -3.8f, 4, 4, 1)
            .uv(32, 96).cuboid(-3.2f, 12.8f, -1, 6.4f, 1, 1.5f)
            .uv(32, 96).cuboid(-3.2f, 12.8f, 2, 6.4f, 1, 1.5f)
            .uv(0, 32).cuboid(-2.5f, 12, -3.6f, 5, 1.2f, 1)
            .uv(96, 96).cuboid(-0.75f, 13, -4.2f, 1.5f, 1.5f, 0.6f), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-4, 5, -8, 8, 7, 6)
            .uv(96, 0).cuboid(-4.8f, 8, -7, 1, 3, 4)
            .uv(96, 0).cuboid(3.8f, 8, -7, 1, 3, 4)
            .uv(32, 0).cuboid(-2.5f, 9.5f, -9, 5, 2.5f, 1)
            .uv(64, 64).cuboid(-0.75f, 9.3f, -9.5f, 1.5f, 1, 0.6f)
            .uv(96, 64).cuboid(-0.25f, 10.3f, -9.2f, 0.5f, 1, 0.3f)
            .uv(96, 64).cuboid(-1.2f, 11.2f, -9.2f, 2.4f, 0.4f, 0.3f)
            .uv(96, 0).cuboid(-4, 2.5f, -6, 3, 2.5f, 2)
            .uv(96, 0).cuboid(1, 2.5f, -6, 3, 2.5f, 2)
            .uv(96, 0).cuboid(-3.5f, 1, -5.8f, 2, 1.5f, 1.5f)
            .uv(96, 0).cuboid(1.5f, 1, -5.8f, 2, 1.5f, 1.5f)
            .uv(64, 64).cuboid(-3.2f, 2.8f, -6.3f, 1.5f, 2, 0.4f)
            .uv(64, 64).cuboid(1.7f, 2.8f, -6.3f, 1.5f, 2, 0.4f)
            .uv(32, 96).cuboid(-0.5f, 4.8f, -8.2f, 1, 2, 0.3f)
            .uv(32, 96).cuboid(-2, 4.8f, -8.2f, 0.8f, 1.5f, 0.3f)
            .uv(32, 96).cuboid(1.2f, 4.8f, -8.2f, 0.8f, 1.5f, 0.3f)
            .uv(32, 0).cuboid(-5.5f, 10, -8.6f, 2.5f, 0.3f, 0.3f)
            .uv(32, 0).cuboid(-5.5f, 11.2f, -8.6f, 2.5f, 0.3f, 0.3f)
            .uv(32, 0).cuboid(3, 10, -8.6f, 2.5f, 0.3f, 0.3f)
            .uv(32, 0).cuboid(3, 11.2f, -8.6f, 2.5f, 0.3f, 0.3f)
            .uv(96, 96).cuboid(-3.2f, 6.8f, -8.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(-2.45f, 7.3f, -8.700000000000001f, 1.5f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(-2.3000000000000003f, 7.5f, -8.9f, 0.6f, 0.6f, 0.3f)
            .uv(96, 96).cuboid(1.2f, 6.8f, -8.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(0.95f, 7.3f, -8.700000000000001f, 1.5f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(1.3f, 7.5f, -8.9f, 0.6f, 0.6f, 0.3f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 4.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 18, -2.5f));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 4.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 18, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 4.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 18, -2.5f));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 4.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 18, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1, -1, 0, 2, 2, 4)
            .uv(96, 0).cuboid(-1, -6, 3, 2, 6, 2)
            .uv(32, 96).cuboid(-1.1f, -4, 2.9f, 2.2f, 1, 2.2f)
            .uv(96, 0).cuboid(-1, -8, 2, 2, 2, 2)
            .uv(32, 0).cuboid(-1, -9, 0, 2, 2, 3), ModelTransform.pivot(0, 15, 5));
    }
}
