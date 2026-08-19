package dev.gigaherz.endinverse;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record EndInverseDimensionSettings(int offset, float scale)
{
    public static final Codec<EndInverseDimensionSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("offset").forGetter(EndInverseDimensionSettings::offset),
            Codec.FLOAT.fieldOf("scale").forGetter(EndInverseDimensionSettings::scale)
    ).apply(instance, EndInverseDimensionSettings::new));


}
