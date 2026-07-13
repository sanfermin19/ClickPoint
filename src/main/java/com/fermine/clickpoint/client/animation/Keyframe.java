package com.fermine.clickpoint.client.animation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record Keyframe(int tick, int x, int y, float scaleX, float scaleY, float rotation) {

    public static final Codec<Keyframe> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.fieldOf("tick").forGetter(Keyframe::tick),
            Codec.INT.fieldOf("x").forGetter(Keyframe::x),
            Codec.INT.fieldOf("y").forGetter(Keyframe::y),

            Codec.FLOAT.optionalFieldOf("scaleX")
                    .forGetter(e -> Optional.of(e.scaleX())),
            Codec.FLOAT.optionalFieldOf("scaleY")
                    .forGetter(e -> Optional.of(e.scaleY())),
            Codec.FLOAT.optionalFieldOf("scale")
                    .forGetter(e -> e.scaleX() == e.scaleY() ? Optional.of(e.scaleX()) : Optional.empty()),
            Codec.FLOAT.optionalFieldOf("rotation", 0.0f)
                    .forGetter(Keyframe::rotation)
    ).apply(inst, (tick, x, y, sx, sy, s, rotation) -> {

        float finalScaleX = sx.or(() -> s).orElse(1.0f);
        float finalScaleY = sy.or(() -> s).orElse(1.0f);

        return new Keyframe(tick, x, y, finalScaleX, finalScaleY, rotation);
    }));
}