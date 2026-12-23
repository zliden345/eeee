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
            case UGOLEK -> ugolek(root);
            case BUL -> bul(root);
            case SNEZHIK -> snezhik(root);
            case KAMNYUK -> kamnyuk(root);
            case BULKON -> bulkon(root);
            case LIGHTBLITZ -> lightblitz(root);
            case ROK -> rok(root);
            case AISPIN -> aispin(root);
            case FAIKOAL -> faikoal(root);
            case AKVARIO -> akvario(root);
            case BIGBUL -> bigbul(root);
            case FIREWOLF -> firewolf(root);
            case FITFOT -> fitfot(root);
            case TURTOL -> turtol(root);
            case NIGHT -> night(root);
            case ELEKTRO -> elektro(root);
        }
        return TexturedModelData.of(data, 128, 160);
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

    private static void ugolek(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-3, 14, -4, 6, 5, 9)
            .uv(64, 0).cuboid(-2, 18, -3, 4, 1.5f, 7)
            .uv(64, 0).cuboid(-1, 13, -2, 2, 1, 2)
            .uv(96, 0).cuboid(-0.75f, 11.5f, -1.5f, 1.5f, 1.5f, 1)
            .uv(64, 0).cuboid(-1, 13, 2, 2, 1, 2)
            .uv(96, 0).cuboid(-0.5f, 12, 2.5f, 1, 1, 1), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-3.5f, 10, -9, 7, 6, 5)
            .uv(64, 0).cuboid(-2.5f, 13.5f, -10, 5, 2.5f, 1)
            .uv(0, 64).cuboid(-0.5f, 13.5f, -10.2f, 1, 1, 0.4f)
            .uv(64, 0).cuboid(-3, 7, -7, 2, 3, 2)
            .uv(64, 0).cuboid(1, 7, -7, 2, 3, 2)
            .uv(96, 0).cuboid(-2.5f, 5.5f, -6.5f, 1, 1.5f, 1)
            .uv(96, 0).cuboid(1.5f, 5.5f, -6.5f, 1, 1.5f, 1)
            .uv(96, 96).cuboid(-3, 11, -9.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(-2.25f, 11.5f, -9.700000000000001f, 1.25f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(-2.4f, 11.7f, -9.9f, 0.6f, 0.6f, 0.3f)
            .uv(96, 96).cuboid(1, 11, -9.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(1.0f, 11.5f, -9.700000000000001f, 1.25f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(1.6f, 11.7f, -9.9f, 0.6f, 0.6f, 0.3f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1.0f, 0, -1.0f, 2, 5, 2), ModelTransform.pivot(-3, 19, -2.5f));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1.0f, 0, -1.0f, 2, 5, 2), ModelTransform.pivot(-3, 19, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1.0f, 0, -1.0f, 2, 5, 2), ModelTransform.pivot(3, 19, -2.5f));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1.0f, 0, -1.0f, 2, 5, 2), ModelTransform.pivot(3, 19, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1, -1, 0, 2, 2, 5)
            .uv(64, 0).cuboid(-2, -4, 4, 4, 4, 3)
            .uv(96, 0).cuboid(-1, -6, 4.5f, 2, 2, 2)
            .uv(96, 0).cuboid(-1, -3, 6.5f, 2, 2, 1), ModelTransform.pivot(0, 16, 5));
    }

    private static void bul(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(64, 128).cuboid(-4.5f, 15, -4, 9, 6, 8)
            .uv(32, 0).cuboid(-3.5f, 17, -4.6f, 7, 4, 1)
            .uv(64, 32).cuboid(-3, 14, 0, 2, 1, 2)
            .uv(64, 32).cuboid(1, 14, 2, 2, 1, 2), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(64, 128).cuboid(-4.5f, 11, -7, 9, 5, 6)
            .uv(64, 128).cuboid(-4, 8, -6, 3.5f, 3, 3)
            .uv(64, 128).cuboid(0.5f, 8, -6, 3.5f, 3, 3)
            .uv(32, 64).cuboid(-3.5f, 14, -7.3f, 7, 0.8f, 0.4f)
            .uv(64, 64).cuboid(-4.3f, 12.8f, -7.2f, 1.5f, 1, 0.4f)
            .uv(64, 64).cuboid(2.8f, 12.8f, -7.2f, 1.5f, 1, 0.4f)
            .uv(96, 96).cuboid(-3.3f, 8.5f, -6.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(-2.55f, 9.0f, -6.7f, 1.25f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(-2.6999999999999997f, 9.2f, -6.9f, 0.6f, 0.6f, 0.3f)
            .uv(96, 96).cuboid(1.3f, 8.5f, -6.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(1.3f, 9.0f, -6.7f, 1.25f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(1.9f, 9.2f, -6.9f, 0.6f, 0.6f, 0.3f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 3, 3), ModelTransform.pivot(-3, 21, -2.5f));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 3, 3), ModelTransform.pivot(-3, 21, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 3, 3), ModelTransform.pivot(3, 21, -2.5f));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 3, 3), ModelTransform.pivot(3, 21, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(64, 128).cuboid(-1, -1, 0, 2, 2, 1), ModelTransform.pivot(0, 18, 4));
    }

    private static void snezhik(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-4, 12, -3, 8, 9, 7)
            .uv(32, 0).cuboid(-3, 13, -3.8f, 6, 8, 1)
            .uv(64, 96).cuboid(-5.5f, 13, -1, 1.5f, 6, 3)
            .uv(64, 96).cuboid(4, 13, -1, 1.5f, 6, 3)
            .uv(0, 0).cuboid(-4.2f, 11.5f, -3.6f, 8.4f, 1.5f, 8)
            .uv(0, 0).cuboid(1, 13, -4.4f, 2, 4, 0.8f), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-4, 4, -5, 8, 8, 7)
            .uv(32, 0).cuboid(-3.5f, 6, -5.6f, 7, 5, 1)
            .uv(64, 0).cuboid(-1.5f, 9, -7.5f, 3, 1.5f, 2)
            .uv(32, 32).cuboid(-1, 1.5f, -2, 2, 3, 2)
            .uv(32, 0).cuboid(-0.5f, 0, -1.5f, 1, 2, 1)
            .uv(64, 64).cuboid(-3.5f, 9.5f, -5.9f, 1.5f, 1, 0.4f)
            .uv(64, 64).cuboid(2, 9.5f, -5.9f, 1.5f, 1, 0.4f)
            .uv(96, 96).cuboid(-2.8f, 6.3f, -5.9f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(-2.05f, 6.8f, -6.2f, 1.25f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(-2.1999999999999997f, 7.0f, -6.4f, 0.6f, 0.6f, 0.3f)
            .uv(96, 96).cuboid(0.8f, 6.3f, -5.9f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(0.8f, 6.8f, -6.2f, 1.25f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(1.4f, 7.0f, -6.4f, 0.6f, 0.6f, 0.3f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(64, 0).cuboid(-1.5f, 0, -1.5f, 3, 2, 3), ModelTransform.pivot(-3, 22, -2.5f));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(64, 0).cuboid(-1.5f, 0, -1.5f, 3, 2, 3), ModelTransform.pivot(-3, 22, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(64, 0).cuboid(-1.5f, 0, -1.5f, 3, 2, 3), ModelTransform.pivot(3, 22, -2.5f));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(64, 0).cuboid(-1.5f, 0, -1.5f, 3, 2, 3), ModelTransform.pivot(3, 22, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-2, -1, 0, 4, 2, 3), ModelTransform.pivot(0, 19, 4));
    }

    private static void kamnyuk(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(0, 128).cuboid(-4.5f, 11, -4, 9, 8, 9)
            .uv(32, 128).cuboid(-3.5f, 8, -3, 7, 3, 7)
            .uv(0, 128).cuboid(-2, 6, -1, 4, 2, 4)
            .uv(96, 32).cuboid(-1, 5.5f, 0, 3, 0.8f, 2)
            .uv(32, 128).cuboid(-5.5f, 12, -1, 1, 4, 4)
            .uv(32, 128).cuboid(4.5f, 13, 0, 1, 4, 3), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(0, 128).cuboid(-3.5f, 10, -9, 7, 6, 5)
            .uv(32, 128).cuboid(-4, 9, -9.5f, 8, 2, 3)
            .uv(96, 64).cuboid(-1, 14, -9.3f, 2, 0.6f, 0.4f)
            .uv(32, 128).cuboid(-1, 7, -7, 2, 2, 2)
            .uv(96, 96).cuboid(-2.8f, 11.3f, -9.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(-2.05f, 11.8f, -9.700000000000001f, 1.25f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(-2.1999999999999997f, 12.0f, -9.9f, 0.6f, 0.6f, 0.3f)
            .uv(96, 96).cuboid(0.8f, 11.3f, -9.4f, 2, 3, 0.6f)
            .uv(0, 64).cuboid(0.8f, 11.8f, -9.700000000000001f, 1.25f, 2.5f, 0.4f)
            .uv(96, 96).cuboid(1.4f, 12.0f, -9.9f, 0.6f, 0.6f, 0.3f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-2.0f, 0, -2.0f, 4, 5, 4), ModelTransform.pivot(-3, 19, -2.5f));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-2.0f, 0, -2.0f, 4, 5, 4), ModelTransform.pivot(-3, 19, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-2.0f, 0, -2.0f, 4, 5, 4), ModelTransform.pivot(3, 19, -2.5f));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-2.0f, 0, -2.0f, 4, 5, 4), ModelTransform.pivot(3, 19, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-1.5f, -1, 0, 3, 3, 3)
            .uv(0, 128).cuboid(-2, -2, 3, 4, 4, 3), ModelTransform.pivot(0, 16, 5));
    }

    private static void bulkon(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-4, 8, -3, 8, 9, 6)
            .uv(32, 0).cuboid(-2.5f, 10, -3.6f, 5, 6, 1)
            .uv(96, 128).cuboid(-4.3f, 14, -3.3f, 8.6f, 2, 6.6f)
            .uv(0, 0).cuboid(-4.4f, 7.5f, -3.4f, 8.8f, 1.5f, 6.8f)
            .uv(0, 0).cuboid(2, 8, 3.4f, 1.5f, 7, 1), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-4.5f, 2, -5, 9, 6, 8)
            .uv(96, 128).cuboid(-4.8f, 2.5f, -5.3f, 9.6f, 2.5f, 4)
            .uv(64, 32).cuboid(-4, 0, -4, 3, 2, 3)
            .uv(64, 32).cuboid(1, 0, -4, 3, 2, 3)
            .uv(32, 64).cuboid(-3, 6.5f, -5.3f, 6, 0.6f, 0.4f)
            .uv(96, 96).cuboid(-3, 3, -5.8f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(-2, 3.4f, -6.1f, 1, 1.6f, 0.4f)
            .uv(96, 32).cuboid(-3.5f, 2, -6.3999999999999995f, 3, 1.2f, 1)
            .uv(96, 96).cuboid(1, 3, -5.8f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(1, 3.4f, -6.1f, 1, 1.6f, 0.4f)
            .uv(96, 32).cuboid(0.5f, 2, -6.3999999999999995f, 3, 1.2f, 1), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(64, 128).cuboid(-2, 5.5f, -3.5f, 4, 1.5f, 5), ModelTransform.pivot(-2.5f, 17, 0));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(64, 128).cuboid(-2, 5.5f, -3.5f, 4, 1.5f, 5), ModelTransform.pivot(2.5f, 17, 0));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1, 0, -1, 2, 7, 2)
            .uv(64, 128).cuboid(-1.25f, 6.5f, -1.25f, 2.5f, 2, 2.5f), ModelTransform.pivot(-5.5f, 9, 0));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-1, 0, -1, 2, 7, 2)
            .uv(64, 128).cuboid(-1.25f, 6.5f, -1.25f, 2.5f, 2, 2.5f), ModelTransform.pivot(5.5f, 9, 0));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(0, 128).cuboid(-0.5f, -7, 0, 1, 9, 1)
            .uv(96, 128).cuboid(-1, 2, -0.5f, 2, 3, 2), ModelTransform.pivot(0, 10, 4));
    }

    private static void lightblitz(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-4, 10, -6, 8, 7, 9)
            .uv(96, 0).cuboid(-3.5f, 10.5f, 3, 7, 6, 3)
            .uv(32, 0).cuboid(-3, 15.5f, -5, 6, 2, 8)
            .uv(96, 128).cuboid(-4.3f, 9.8f, -3, 8.6f, 4, 1)
            .uv(96, 128).cuboid(-4.3f, 9.8f, 0, 8.6f, 4, 1)
            .uv(32, 32).cuboid(-1, 8.5f, -4, 2, 2, 2)
            .uv(32, 32).cuboid(-0.5f, 7, -1, 1, 3, 2), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-4, 4, -11, 8, 7, 6)
            .uv(32, 0).cuboid(-2.5f, 8, -12.5f, 5, 3, 2)
            .uv(64, 64).cuboid(-1, 7.8f, -13, 2, 1, 0.6f)
            .uv(96, 96).cuboid(-2, 10.8f, -12.6f, 0.8f, 1.5f, 0.6f)
            .uv(96, 96).cuboid(1.2f, 10.8f, -12.6f, 0.8f, 1.5f, 0.6f)
            .uv(96, 0).cuboid(-4, 2, -9, 2, 2, 2)
            .uv(96, 0).cuboid(2, 2, -9, 2, 2, 2)
            .uv(96, 128).cuboid(-0.5f, 4, -11.3f, 1, 3, 0.4f)
            .uv(32, 32).cuboid(-5, 8, -9, 1, 3, 3)
            .uv(32, 32).cuboid(4, 8, -9, 1, 3, 3)
            .uv(96, 96).cuboid(-3.2f, 6, -11.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(-2.2f, 6.4f, -11.700000000000001f, 1, 1.6f, 0.4f)
            .uv(0, 64).cuboid(-3.7f, 5, -12.0f, 3, 1.2f, 1)
            .uv(96, 96).cuboid(1.2f, 6, -11.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(1.2f, 6.4f, -11.700000000000001f, 1, 1.6f, 0.4f)
            .uv(0, 64).cuboid(0.7f, 5, -12.0f, 3, 1.2f, 1), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 6.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 6.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 16, -3));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 6.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 6.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 16, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 6.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 6.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 16, -3));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 6.5f, 3)
            .uv(32, 0).cuboid(-1.75f, 6.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 16, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1, -1, 0, 2, 2, 5)
            .uv(96, 128).cuboid(-1.1f, -1.1f, 2, 2.2f, 2.2f, 1)
            .uv(96, 0).cuboid(-1, -7, 4, 2, 7, 2)
            .uv(32, 32).cuboid(-2, -9, 3.5f, 3, 3, 3)
            .uv(32, 32).cuboid(0, -11, 4, 1, 2, 2), ModelTransform.pivot(0, 12, 6));
    }

    private static void rok(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(0, 128).cuboid(-4.5f, 9, -7, 9, 9, 9)
            .uv(0, 128).cuboid(-4, 10, 2, 8, 8, 6)
            .uv(32, 128).cuboid(-3.5f, 6.5f, -5, 7, 3, 6)
            .uv(32, 128).cuboid(-2, 4.5f, -3, 4, 2, 3)
            .uv(32, 128).cuboid(-3, 8, 2, 6, 2, 4)
            .uv(96, 32).cuboid(-2, 6, -2, 3, 0.8f, 2), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(0, 128).cuboid(-4, 9, -13, 8, 8, 7)
            .uv(96, 96).cuboid(-1, 4, -14, 2, 6, 2)
            .uv(96, 96).cuboid(-0.5f, 2.5f, -13.7f, 1, 2, 1)
            .uv(96, 96).cuboid(-0.75f, 7, -11, 1.5f, 2.5f, 1.5f)
            .uv(32, 128).cuboid(-4.5f, 6, -9, 2, 4, 2)
            .uv(32, 128).cuboid(2.5f, 6, -9, 2, 4, 2)
            .uv(0, 64).cuboid(-2, 14, -13.3f, 1, 1, 0.4f)
            .uv(0, 64).cuboid(1, 14, -13.3f, 1, 1, 0.4f)
            .uv(96, 96).cuboid(-3.3f, 11, -13.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(-2.3f, 11.4f, -13.700000000000001f, 1, 1.6f, 0.4f)
            .uv(32, 128).cuboid(-3.8f, 10, -14.0f, 3, 1.2f, 1)
            .uv(96, 96).cuboid(1.3f, 11, -13.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(1.3f, 11.4f, -13.700000000000001f, 1, 1.6f, 0.4f)
            .uv(32, 128).cuboid(0.8f, 10, -14.0f, 3, 1.2f, 1), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-2.0f, 0, -2.0f, 4, 4.5f, 4)
            .uv(0, 128).cuboid(-2.25f, 4.5f, -2.75f, 4.5f, 1.5f, 5), ModelTransform.pivot(-3.5f, 18, -4));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-2.0f, 0, -2.0f, 4, 4.5f, 4)
            .uv(0, 128).cuboid(-2.25f, 4.5f, -2.75f, 4.5f, 1.5f, 5), ModelTransform.pivot(-3.5f, 18, 5));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-2.0f, 0, -2.0f, 4, 4.5f, 4)
            .uv(0, 128).cuboid(-2.25f, 4.5f, -2.75f, 4.5f, 1.5f, 5), ModelTransform.pivot(3.5f, 18, -4));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-2.0f, 0, -2.0f, 4, 4.5f, 4)
            .uv(0, 128).cuboid(-2.25f, 4.5f, -2.75f, 4.5f, 1.5f, 5), ModelTransform.pivot(3.5f, 18, 5));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(32, 128).cuboid(-1, -1, 0, 2, 2, 4)
            .uv(0, 128).cuboid(-1.5f, 0, 3, 3, 3, 3), ModelTransform.pivot(0, 12, 8));
    }

    private static void aispin(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-4.5f, 9, -4, 9, 9, 9)
            .uv(64, 96).cuboid(-4, 17, -3.5f, 8, 5, 8)
            .uv(32, 0).cuboid(-3.5f, 10, -4.8f, 7, 9, 1)
            .uv(32, 0).cuboid(-3, 18, -4.3f, 6, 4, 1)
            .uv(32, 32).cuboid(-4.8f, 8.5f, -4.3f, 9.6f, 1.5f, 9.6f), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-4, 1, -5, 8, 8, 8)
            .uv(32, 0).cuboid(-3.5f, 4, -5.5f, 7, 4, 1)
            .uv(0, 64).cuboid(-2, 6, -9, 4, 2.5f, 4)
            .uv(96, 128).cuboid(-1.5f, 8.3f, -8, 3, 1, 3)
            .uv(96, 0).cuboid(-5, 2.5f, -6.5f, 4, 1.5f, 1.5f)
            .uv(96, 0).cuboid(1, 2.5f, -6.5f, 4, 1.5f, 1.5f)
            .uv(96, 0).cuboid(-6, 0.5f, -5.5f, 2, 2.5f, 1)
            .uv(96, 0).cuboid(4, 0.5f, -5.5f, 2, 2.5f, 1)
            .uv(96, 96).cuboid(-3, 4, -5.9f, 2, 2, 0.5f)
            .uv(96, 96).cuboid(1, 4, -5.9f, 2, 2, 0.5f)
            .uv(0, 64).cuboid(-2.2f, 4.5f, -6.2f, 1, 1.3f, 0.4f)
            .uv(0, 64).cuboid(1.2f, 4.5f, -6.2f, 1, 1.3f, 0.4f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(64, 0).cuboid(-1.5f, 0, -1.5f, 3, 1.5f, 3)
            .uv(64, 0).cuboid(-2, 1.5f, -3.5f, 4, 1.5f, 5), ModelTransform.pivot(-2.5f, 21, 0));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(64, 0).cuboid(-1.5f, 0, -1.5f, 3, 1.5f, 3)
            .uv(64, 0).cuboid(-2, 1.5f, -3.5f, 4, 1.5f, 5), ModelTransform.pivot(2.5f, 21, 0));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-1, 0, -1, 2, 7, 2)
            .uv(64, 0).cuboid(-1.25f, 6.5f, -1.25f, 2.5f, 2, 2.5f), ModelTransform.pivot(-5.5f, 10, 0));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-1, 0, -1, 2, 7, 2)
            .uv(64, 0).cuboid(-1.25f, 6.5f, -1.25f, 2.5f, 2, 2.5f), ModelTransform.pivot(5.5f, 10, 0));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-2.5f, -1, 0, 5, 2, 3), ModelTransform.pivot(0, 20, 4));
    }

    private static void faikoal(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-4, 11, -5, 8, 7, 9)
            .uv(0, 96).cuboid(-3, 10.5f, -3, 6, 1, 5)
            .uv(64, 0).cuboid(-2.5f, 16.5f, -4, 5, 2, 7)
            .uv(64, 0).cuboid(-2, 13, -5.6f, 4, 4, 1)
            .uv(64, 0).cuboid(-4.3f, 13, -1, 1, 3, 1)
            .uv(64, 0).cuboid(3.3f, 13, -1, 1, 3, 1), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-4.5f, 5, -10, 9, 7, 6)
            .uv(64, 0).cuboid(-2.5f, 9, -11, 5, 3, 1)
            .uv(64, 64).cuboid(-0.75f, 8.8f, -11.5f, 1.5f, 1, 0.6f)
            .uv(96, 128).cuboid(-4.5f, 3, -8, 3, 2, 2)
            .uv(96, 128).cuboid(1.5f, 3, -8, 3, 2, 2)
            .uv(64, 0).cuboid(-4, 0, -7.5f, 2, 3, 1.5f)
            .uv(64, 0).cuboid(2, 0, -7.5f, 2, 3, 1.5f)
            .uv(96, 0).cuboid(-3.5f, -2, -7, 1, 2, 1)
            .uv(96, 0).cuboid(2.5f, -2, -7, 1, 2, 1)
            .uv(96, 96).cuboid(-3.3f, 7, -10.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(-2.3f, 7.4f, -10.700000000000001f, 1, 1.6f, 0.4f)
            .uv(0, 96).cuboid(-3.8f, 6, -11.0f, 3, 1.2f, 1)
            .uv(96, 96).cuboid(1.3f, 7, -10.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(1.3f, 7.4f, -10.700000000000001f, 1, 1.6f, 0.4f)
            .uv(0, 96).cuboid(0.8f, 6, -11.0f, 3, 1.2f, 1), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(64, 0).cuboid(-1.75f, 5.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 17, -3));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(64, 0).cuboid(-1.75f, 5.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(-3, 17, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(64, 0).cuboid(-1.75f, 5.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 17, -3));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1.5f, 0, -1.5f, 3, 5.5f, 3)
            .uv(64, 0).cuboid(-1.75f, 5.5f, -2.25f, 3.5f, 1.5f, 4), ModelTransform.pivot(3, 17, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1, -1, 0, 2, 2, 5)
            .uv(96, 128).cuboid(-1, -6, 4, 2, 6, 2)
            .uv(64, 0).cuboid(-2.5f, -10, 3, 5, 5, 4)
            .uv(96, 0).cuboid(-1.5f, -12, 3.5f, 3, 3, 3)
            .uv(96, 0).cuboid(-0.5f, -14, 4.5f, 1, 2, 1), ModelTransform.pivot(0, 13, 4));
    }

    private static void akvario(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-4.5f, 10, -7, 9, 9, 9)
            .uv(64, 96).cuboid(-3, 11, 2, 6, 7, 5)
            .uv(64, 96).cuboid(-2, 12, 7, 4, 5, 3)
            .uv(32, 32).cuboid(-4, 18, -6, 8, 2, 8)
            .uv(0, 32).cuboid(-1, 4, -3, 2, 6, 5)
            .uv(0, 32).cuboid(-1, 7, 2, 2, 4, 3)
            .uv(0, 64).cuboid(-4, 15.5f, -7.4f, 8, 1.5f, 0.6f)
            .uv(32, 64).cuboid(-4.5f, 14.3f, -7.8f, 9, 1.2f, 1)
            .uv(32, 64).cuboid(-4, 17, -7.8f, 8, 1.2f, 1)
            .uv(96, 96).cuboid(-2.5f, 15.4f, -7.9f, 1, 1, 0.4f)
            .uv(96, 96).cuboid(1.5f, 15.4f, -7.9f, 1, 1, 0.4f)
            .uv(96, 128).cuboid(-8, 15, -7, 4, 0.7f, 0.7f)
            .uv(96, 128).cuboid(4, 15, -7, 4, 0.7f, 0.7f)
            .uv(96, 128).cuboid(-8, 15.5f, -7, 0.7f, 4, 0.7f)
            .uv(96, 128).cuboid(7.3f, 15.5f, -7, 0.7f, 4, 0.7f)
            .uv(96, 96).cuboid(-3.5f, 11.5f, -7.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(-2.5f, 11.9f, -7.7f, 1, 1.6f, 0.4f)
            .uv(96, 128).cuboid(-4.0f, 10.5f, -8.0f, 3, 1.2f, 1)
            .uv(96, 96).cuboid(1.5f, 11.5f, -7.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(1.5f, 11.9f, -7.7f, 1, 1.6f, 0.4f)
            .uv(96, 128).cuboid(1.0f, 10.5f, -8.0f, 3, 1.2f, 1), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(0, 32).cuboid(-8, 15, -3, 4, 1, 5), ModelTransform.NONE);
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(0, 32).cuboid(4, 15, -3, 4, 1, 5), ModelTransform.NONE);
        root.addChild("leg2", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("leg3", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("tail", ModelPartBuilder.create()
            .uv(64, 96).cuboid(-1, -2, 0, 2, 4, 3)
            .uv(0, 32).cuboid(-0.5f, -7, 2, 1, 6, 4)
            .uv(0, 32).cuboid(-0.5f, 1, 2, 1, 6, 4), ModelTransform.pivot(0, 14, 10));
    }

    private static void bigbul(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-4.5f, 8, -7, 9, 9, 9)
            .uv(64, 32).cuboid(-4, 9, 2, 8, 8, 6)
            .uv(96, 32).cuboid(-4, 5, -6, 4, 3, 4)
            .uv(64, 32).cuboid(0, 4, -5, 4, 4, 4)
            .uv(96, 32).cuboid(-2, 5.5f, -1, 5, 3, 4)
            .uv(64, 32).cuboid(-4, 6, 2, 4, 3, 4)
            .uv(96, 32).cuboid(0, 7, 4, 4, 2, 4)
            .uv(64, 64).cuboid(-2, 5, -4, 1, 1, 1)
            .uv(96, 0).cuboid(2, 3.5f, -3, 1, 1, 1), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(64, 32).cuboid(-4, 8, -13, 8, 8, 6)
            .uv(96, 64).cuboid(-3, 13, -15, 6, 4, 3)
            .uv(0, 64).cuboid(-2, 14, -15.3f, 1, 1, 0.4f)
            .uv(0, 64).cuboid(1, 14, -15.3f, 1, 1, 0.4f)
            .uv(96, 0).cuboid(-1.5f, 16, -15.6f, 3, 2, 0.6f)
            .uv(96, 96).cuboid(-8, 8, -11, 4, 2, 2)
            .uv(96, 96).cuboid(4, 8, -11, 4, 2, 2)
            .uv(96, 96).cuboid(-8, 4, -11, 2, 4, 2)
            .uv(96, 96).cuboid(6, 4, -11, 2, 4, 2)
            .uv(96, 32).cuboid(-2.5f, 6, -12, 5, 2, 4)
            .uv(96, 96).cuboid(-3.2f, 10, -13.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(-2.2f, 10.4f, -13.700000000000001f, 1, 1.6f, 0.4f)
            .uv(96, 128).cuboid(-3.7f, 9, -14.0f, 3, 1.2f, 1)
            .uv(96, 96).cuboid(1.2f, 10, -13.4f, 2, 2, 0.6f)
            .uv(0, 64).cuboid(1.2f, 10.4f, -13.700000000000001f, 1, 1.6f, 0.4f)
            .uv(96, 128).cuboid(0.7f, 9, -14.0f, 3, 1.2f, 1), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(96, 32).cuboid(-2.0f, 0, -2.0f, 4, 6.5f, 4)
            .uv(96, 128).cuboid(-2.25f, 6.5f, -2.75f, 4.5f, 1.5f, 5), ModelTransform.pivot(-3.5f, 16, -4));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(96, 32).cuboid(-2.0f, 0, -2.0f, 4, 6.5f, 4)
            .uv(96, 128).cuboid(-2.25f, 6.5f, -2.75f, 4.5f, 1.5f, 5), ModelTransform.pivot(-3.5f, 16, 5));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(96, 32).cuboid(-2.0f, 0, -2.0f, 4, 6.5f, 4)
            .uv(96, 128).cuboid(-2.25f, 6.5f, -2.75f, 4.5f, 1.5f, 5), ModelTransform.pivot(3.5f, 16, -4));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(96, 32).cuboid(-2.0f, 0, -2.0f, 4, 6.5f, 4)
            .uv(96, 128).cuboid(-2.25f, 6.5f, -2.75f, 4.5f, 1.5f, 5), ModelTransform.pivot(3.5f, 16, 5));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(96, 32).cuboid(-0.5f, 0, 0, 1, 8, 1)
            .uv(64, 32).cuboid(-2, 7, -1.5f, 4, 4, 4), ModelTransform.pivot(0, 10, 8));
    }

    private static void firewolf(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-4.5f, 7, -8, 9, 9, 9)
            .uv(0, 0).cuboid(-4, 9, 1, 8, 7, 8)
            .uv(32, 0).cuboid(-3.5f, 13, -8.6f, 7, 4, 1)
            .uv(32, 0).cuboid(-3, 15.5f, -6, 6, 1.5f, 9)
            .uv(64, 0).cuboid(-5, 6, -7, 2, 4, 5)
            .uv(64, 0).cuboid(3, 6, -7, 2, 4, 5)
            .uv(64, 0).cuboid(-2, 4, -5, 4, 3, 5)
            .uv(96, 0).cuboid(-1, 1.5f, -4, 2, 3, 3)
            .uv(64, 0).cuboid(-1, 7, 2, 2, 2, 5)
            .uv(96, 0).cuboid(-0.5f, 5.5f, 3, 1, 2, 2), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-4, 3, -14, 8, 7, 7)
            .uv(32, 0).cuboid(-2, 7, -17, 4, 3, 3)
            .uv(0, 64).cuboid(-1, 6.8f, -17.4f, 2, 1.2f, 1)
            .uv(0, 0).cuboid(-4, 0, -10, 2.5f, 3, 2)
            .uv(0, 0).cuboid(1.5f, 0, -10, 2.5f, 3, 2)
            .uv(64, 0).cuboid(-3.8f, -2, -9.7f, 2, 2, 1.5f)
            .uv(64, 0).cuboid(1.8f, -2, -9.7f, 2, 2, 1.5f)
            .uv(96, 64).cuboid(2, 9, -16.5f, 3, 1.5f, 1.5f)
            .uv(32, 96).cuboid(4.8f, 8.2f, -16.8f, 1, 3, 2)
            .uv(64, 0).cuboid(5.8f, 8.6f, -16.5f, 6, 2, 1)
            .uv(96, 0).cuboid(7, 9, -16.8f, 6, 1, 0.5f)
            .uv(96, 0).cuboid(11.5f, 8.8f, -16.4f, 2, 1, 0.8f)
            .uv(96, 96).cuboid(-3.2f, 5, -14.4f, 2, 2.5f, 0.6f)
            .uv(0, 64).cuboid(-2.2f, 5.4f, -14.700000000000001f, 1, 2, 0.4f)
            .uv(0, 96).cuboid(-3.7f, 4, -15.0f, 3, 1.2f, 1)
            .uv(96, 96).cuboid(1.2f, 5, -14.4f, 2, 2.5f, 0.6f)
            .uv(0, 64).cuboid(1.2f, 5.4f, -14.700000000000001f, 1, 2, 0.4f)
            .uv(0, 96).cuboid(0.7f, 4, -15.0f, 3, 1.2f, 1), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.75f, 0, -1.75f, 3.5f, 7.5f, 3.5f)
            .uv(32, 0).cuboid(-2.0f, 7.5f, -2.5f, 4.0f, 1.5f, 4.5f), ModelTransform.pivot(-3.5f, 15, -4));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.75f, 0, -1.75f, 3.5f, 7.5f, 3.5f)
            .uv(32, 0).cuboid(-2.0f, 7.5f, -2.5f, 4.0f, 1.5f, 4.5f), ModelTransform.pivot(-3.5f, 15, 6));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.75f, 0, -1.75f, 3.5f, 7.5f, 3.5f)
            .uv(32, 0).cuboid(-2.0f, 7.5f, -2.5f, 4.0f, 1.5f, 4.5f), ModelTransform.pivot(3.5f, 15, -4));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.75f, 0, -1.75f, 3.5f, 7.5f, 3.5f)
            .uv(32, 0).cuboid(-2.0f, 7.5f, -2.5f, 4.0f, 1.5f, 4.5f), ModelTransform.pivot(3.5f, 15, 6));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-1.5f, -1.5f, 0, 3, 3, 5)
            .uv(64, 0).cuboid(-3, -7, 4, 6, 6, 4)
            .uv(64, 0).cuboid(-2, -10, 5, 4, 3, 3)
            .uv(96, 0).cuboid(-1.5f, -6, 7.5f, 3, 3, 1)
            .uv(96, 0).cuboid(-0.5f, -13, 6, 1, 3, 2), ModelTransform.pivot(0, 11, 9));
    }

    private static void fitfot(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(0, 32).cuboid(-5.5f, 8, -3.5f, 9, 6, 7)
            .uv(0, 32).cuboid(2.5f, 8, -3.5f, 3, 6, 7)
            .uv(32, 32).cuboid(-4.5f, 9, -4.2f, 4, 3.5f, 1)
            .uv(32, 32).cuboid(0.5f, 9, -4.2f, 4, 3.5f, 1)
            .uv(0, 32).cuboid(-3.5f, 14, -3, 7, 6, 6)
            .uv(32, 32).cuboid(-2.5f, 14, -3.5f, 2, 1.5f, 1)
            .uv(32, 32).cuboid(0.5f, 14, -3.5f, 2, 1.5f, 1)
            .uv(32, 32).cuboid(-2.5f, 16, -3.5f, 2, 1.5f, 1)
            .uv(32, 32).cuboid(0.5f, 16, -3.5f, 2, 1.5f, 1)
            .uv(0, 0).cuboid(-3.8f, 18, -3.3f, 7.6f, 2.5f, 6.6f), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(0, 32).cuboid(-3.5f, 1, -4, 7, 7, 6)
            .uv(64, 0).cuboid(-3, 5, -7.5f, 6, 1.5f, 4)
            .uv(32, 96).cuboid(-2.5f, 6.5f, -7, 5, 1, 3)
            .uv(0, 0).cuboid(-3.8f, 2, -4.3f, 7.6f, 1.2f, 6.6f)
            .uv(64, 96).cuboid(-1, -1, -2, 2, 2, 3)
            .uv(96, 96).cuboid(-2.8f, 3, -4.4f, 2, 2.5f, 0.6f)
            .uv(0, 64).cuboid(-1.7999999999999998f, 3.4f, -4.7f, 1, 2, 0.4f)
            .uv(96, 128).cuboid(-3.3f, 2, -5.0f, 3, 1.2f, 1)
            .uv(96, 96).cuboid(0.8f, 3, -4.4f, 2, 2.5f, 0.6f)
            .uv(0, 64).cuboid(0.8f, 3.4f, -4.7f, 1, 2, 0.4f)
            .uv(96, 128).cuboid(0.30000000000000004f, 2, -5.0f, 3, 1.2f, 1), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(64, 0).cuboid(-1.5f, 0, -1.5f, 3, 2.5f, 3)
            .uv(64, 0).cuboid(-2, 2.5f, -3.5f, 4, 1.5f, 5), ModelTransform.pivot(-2.5f, 20, 0));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(64, 0).cuboid(-1.5f, 0, -1.5f, 3, 2.5f, 3)
            .uv(64, 0).cuboid(-2, 2.5f, -3.5f, 4, 1.5f, 5), ModelTransform.pivot(2.5f, 20, 0));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(0, 32).cuboid(-1.75f, 0, -1.75f, 3.5f, 8, 3.5f)
            .uv(32, 32).cuboid(-2.0f, 7.5f, -2.0f, 4.0f, 2.5f, 4.0f), ModelTransform.pivot(-7, 9, 0));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(0, 32).cuboid(-1.75f, 0, -1.75f, 3.5f, 8, 3.5f)
            .uv(32, 32).cuboid(-2.0f, 7.5f, -2.0f, 4.0f, 2.5f, 4.0f), ModelTransform.pivot(7, 9, 0));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(0, 32).cuboid(-2, -2, 0, 4, 3, 3), ModelTransform.pivot(0, 18, 3));
    }

    private static void turtol(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(32, 96).cuboid(-4.5f, 18, -5, 9, 3, 9)
            .uv(64, 32).cuboid(-5, 13, -4.5f, 8, 5, 9)
            .uv(64, 32).cuboid(3, 13, -4.5f, 2, 5, 9)
            .uv(96, 32).cuboid(-4, 11, -3.5f, 8, 2, 7)
            .uv(96, 32).cuboid(-2.5f, 9.5f, -2, 5, 1.5f, 4)
            .uv(64, 128).cuboid(-1.5f, 9, -1, 3, 0.6f, 2)
            .uv(64, 128).cuboid(-3.5f, 10.6f, -3, 2, 0.6f, 2)
            .uv(64, 128).cuboid(1.5f, 10.6f, 1, 2, 0.6f, 2)
            .uv(96, 32).cuboid(-5.3f, 17, -4.8f, 2, 1.5f, 9.6f)
            .uv(96, 32).cuboid(3.3f, 17, -4.8f, 2, 1.5f, 9.6f), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-3, 13, -10, 6, 5, 5)
            .uv(96, 0).cuboid(-2, 16, -6, 4, 3, 2)
            .uv(96, 64).cuboid(-1.5f, 16.5f, -10.2f, 3, 0.5f, 0.4f)
            .uv(64, 64).cuboid(-2.9f, 15.8f, -10.2f, 1.2f, 1, 0.4f)
            .uv(64, 64).cuboid(1.7f, 15.8f, -10.2f, 1.2f, 1, 0.4f)
            .uv(96, 96).cuboid(-2.7f, 13.8f, -10.4f, 2, 2.5f, 0.6f)
            .uv(0, 64).cuboid(-1.7000000000000002f, 14.200000000000001f, -10.700000000000001f, 1, 2, 0.4f)
            .uv(96, 96).cuboid(0.7f, 13.8f, -10.4f, 2, 2.5f, 0.6f)
            .uv(0, 64).cuboid(0.7f, 14.200000000000001f, -10.700000000000001f, 1, 2, 0.4f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.75f, 0, -1.75f, 3.5f, 2.5f, 3.5f)
            .uv(32, 96).cuboid(-2.0f, 2.5f, -2.5f, 4.0f, 1.5f, 4.5f), ModelTransform.pivot(-4.5f, 20, -4));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.75f, 0, -1.75f, 3.5f, 2.5f, 3.5f)
            .uv(32, 96).cuboid(-2.0f, 2.5f, -2.5f, 4.0f, 1.5f, 4.5f), ModelTransform.pivot(-4.5f, 20, 4));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.75f, 0, -1.75f, 3.5f, 2.5f, 3.5f)
            .uv(32, 96).cuboid(-2.0f, 2.5f, -2.5f, 4.0f, 1.5f, 4.5f), ModelTransform.pivot(4.5f, 20, -4));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.75f, 0, -1.75f, 3.5f, 2.5f, 3.5f)
            .uv(32, 96).cuboid(-2.0f, 2.5f, -2.5f, 4.0f, 1.5f, 4.5f), ModelTransform.pivot(4.5f, 20, 4));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1, -1, 0, 2, 2, 3), ModelTransform.pivot(0, 19, 4.5f));
    }

    private static void night(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(0, 64).cuboid(-4.5f, 8, -4.5f, 9, 9, 9)
            .uv(0, 64).cuboid(-3.5f, 6.5f, -3.5f, 7, 1.5f, 7)
            .uv(0, 64).cuboid(-3.5f, 17, -3.5f, 7, 1.5f, 7)
            .uv(96, 128).cuboid(-5.5f, 9.5f, -3, 1, 6, 6)
            .uv(96, 128).cuboid(4.5f, 9.5f, -3, 1, 6, 6)
            .uv(0, 0).cuboid(-3, 10, -5, 2, 1.5f, 0.6f)
            .uv(0, 0).cuboid(1, 10, -5, 2, 1.5f, 0.6f)
            .uv(96, 96).cuboid(-2.5f, 10.2f, -5.3f, 0.7f, 0.7f, 0.4f)
            .uv(96, 96).cuboid(1.5f, 10.2f, -5.3f, 0.7f, 0.7f, 0.4f)
            .uv(0, 96).cuboid(-3.5f, 13, -4.9f, 7, 3, 0.5f)
            .uv(96, 96).cuboid(-4, 12.5f, -5, 1, 1.2f, 0.6f)
            .uv(96, 96).cuboid(3, 12.5f, -5, 1, 1.2f, 0.6f)
            .uv(96, 96).cuboid(-3, 13, -5.2f, 0.8f, 1.4f, 0.4f)
            .uv(96, 96).cuboid(-1.6f, 13, -5.2f, 0.8f, 1.4f, 0.4f)
            .uv(96, 96).cuboid(-0.2f, 13, -5.2f, 0.8f, 1.4f, 0.4f)
            .uv(96, 96).cuboid(1.2f, 13, -5.2f, 0.8f, 1.4f, 0.4f)
            .uv(96, 96).cuboid(2.4f, 13, -5.2f, 0.8f, 1.4f, 0.4f)
            .uv(96, 96).cuboid(-2.3f, 14.8f, -5.2f, 0.8f, 1.2f, 0.4f)
            .uv(96, 96).cuboid(-0.9f, 14.8f, -5.2f, 0.8f, 1.2f, 0.4f)
            .uv(96, 96).cuboid(0.5f, 14.8f, -5.2f, 0.8f, 1.2f, 0.4f)
            .uv(96, 96).cuboid(1.8f, 14.8f, -5.2f, 0.8f, 1.2f, 0.4f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-2, 0, -2, 3, 3, 4)
            .uv(96, 96).cuboid(-2, 3, -2, 0.8f, 2, 0.8f)
            .uv(96, 96).cuboid(-0.8f, 3, -2, 0.8f, 2, 0.8f)
            .uv(96, 96).cuboid(0.4f, 3, -2, 0.8f, 2, 0.8f), ModelTransform.pivot(-8, 13, -2));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1, 0, -2, 3, 3, 4)
            .uv(96, 96).cuboid(-1, 3, -2, 0.8f, 2, 0.8f)
            .uv(96, 96).cuboid(0.2f, 3, -2, 0.8f, 2, 0.8f)
            .uv(96, 96).cuboid(1.4f, 3, -2, 0.8f, 2, 0.8f), ModelTransform.pivot(8, 13, -2));
        root.addChild("leg2", ModelPartBuilder.create(), ModelTransform.pivot(0, 0, 0));
        root.addChild("leg3", ModelPartBuilder.create(), ModelTransform.pivot(0, 0, 0));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(96, 128).cuboid(-1, -1, 0, 2, 2, 3), ModelTransform.pivot(0, 15, 4.5f));
    }

    private static void elektro(ModelPartData root) {
        root.addChild("body", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-3.5f, 11, -3, 7, 8, 6)
            .uv(32, 0).cuboid(-2.5f, 12, -3.7f, 5, 6, 1)
            .uv(32, 32).cuboid(-3.8f, 11, -3.3f, 7.6f, 1.2f, 6.6f)
            .uv(32, 0).cuboid(-4.5f, 10.5f, -2, 2, 3, 4)
            .uv(32, 0).cuboid(2.5f, 10.5f, -2, 2, 3, 4), ModelTransform.NONE);
        root.addChild("head", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-3.5f, 4, -4.5f, 7, 7, 6)
            .uv(32, 0).cuboid(-2, 8, -5.3f, 4, 2.5f, 1)
            .uv(64, 64).cuboid(-0.6f, 7.8f, -5.7f, 1.2f, 0.8f, 0.5f)
            .uv(96, 96).cuboid(-0.8f, 10, -5.5f, 0.7f, 1, 0.3f)
            .uv(96, 96).cuboid(0.1f, 10, -5.5f, 0.7f, 1, 0.3f)
            .uv(96, 0).cuboid(-3, -4, -2, 2, 8, 1.5f)
            .uv(96, 0).cuboid(1, -4, -2, 2, 8, 1.5f)
            .uv(64, 64).cuboid(-2.5f, -3, -2.3f, 1, 6, 0.4f)
            .uv(64, 64).cuboid(1.5f, -3, -2.3f, 1, 6, 0.4f)
            .uv(32, 0).cuboid(-3, -6, -2, 2, 2, 1.5f)
            .uv(32, 0).cuboid(1, -6, -2, 2, 2, 1.5f)
            .uv(96, 96).cuboid(-2.8f, 5.5f, -4.9f, 2, 2.5f, 0.6f)
            .uv(0, 64).cuboid(-1.7999999999999998f, 5.9f, -5.2f, 1, 2, 0.4f)
            .uv(96, 96).cuboid(0.8f, 5.5f, -4.9f, 2, 2.5f, 0.6f)
            .uv(0, 64).cuboid(0.8f, 5.9f, -5.2f, 1, 2, 0.4f), ModelTransform.NONE);
        root.addChild("leg0", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-2, 4.5f, -3.5f, 4, 1.5f, 5), ModelTransform.pivot(-2.5f, 18, 0));
        root.addChild("leg1", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.5f, 0, -1.5f, 3, 4.5f, 3)
            .uv(32, 0).cuboid(-2, 4.5f, -3.5f, 4, 1.5f, 5), ModelTransform.pivot(2.5f, 18, 0));
        root.addChild("leg2", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.0f, 0, -1.0f, 2, 6, 2)
            .uv(32, 0).cuboid(-1.25f, 5.5f, -1.25f, 2.5f, 2.5f, 2.5f), ModelTransform.pivot(-4.5f, 12, 0));
        root.addChild("leg3", ModelPartBuilder.create()
            .uv(96, 0).cuboid(-1.0f, 0, -1.0f, 2, 6, 2)
            .uv(32, 0).cuboid(-1.25f, 5.5f, -1.25f, 2.5f, 2.5f, 2.5f), ModelTransform.pivot(4.5f, 12, 0));
        root.addChild("tail", ModelPartBuilder.create()
            .uv(32, 0).cuboid(-1.5f, -1.5f, 0, 3, 3, 3), ModelTransform.pivot(0, 17, 3));
    }
}
