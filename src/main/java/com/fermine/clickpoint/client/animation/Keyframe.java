package com.fermine.clickpoint.client.animation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record Keyframe(int tick, int x, int y, float scale, float rotation) {
    public static final Codec<Keyframe> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.fieldOf("tick").forGetter(Keyframe::tick),
            Codec.INT.fieldOf("x").forGetter(Keyframe::x),
            Codec.INT.fieldOf("y").forGetter(Keyframe::y),
            Codec.FLOAT.optionalFieldOf("scale", 1.0f).forGetter(Keyframe::scale),
            Codec.FLOAT.optionalFieldOf("rotation", 0.0f).forGetter(Keyframe::rotation)
    ).apply(inst, Keyframe::new));
}