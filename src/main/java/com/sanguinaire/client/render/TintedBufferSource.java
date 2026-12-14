package com.sanguinaire.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Re-routes everything an entity renderer draws into a single translucent, full-bright, solid-colour layer
 * (used to highlight moving creatures in Warden vision). Only entity-format geometry is redirected; anything else
 * (e.g. name-tag text) is discarded, so vertex formats can never be mixed.
 */
public final class TintedBufferSource implements MultiBufferSource {
    private final VertexConsumer tinted;

    public TintedBufferSource(MultiBufferSource base, ResourceLocation whiteTexture, int red, int green, int blue, int alpha) {
        this.tinted = new TintedConsumer(base.getBuffer(RenderType.entityTranslucentEmissive(whiteTexture)), red, green, blue, alpha);
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return type.format() == DefaultVertexFormat.NEW_ENTITY ? tinted : DiscardingConsumer.INSTANCE;
    }

    private static final class TintedConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final int red;
        private final int green;
        private final int blue;
        private final int alpha;

        TintedConsumer(VertexConsumer delegate, int red, int green, int blue, int alpha) {
            this.delegate = delegate;
            this.red = red;
            this.green = green;
            this.blue = blue;
            this.alpha = alpha;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            delegate.setColor(red, green, blue, alpha);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(LightTexture.FULL_BRIGHT & 0xFFFF, LightTexture.FULL_BRIGHT >> 16 & 0xFFFF);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }
    }

    /** Swallows geometry that must not go into the tinted layer. */
    private static final class DiscardingConsumer implements VertexConsumer {
        static final DiscardingConsumer INSTANCE = new DiscardingConsumer();

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }
}
