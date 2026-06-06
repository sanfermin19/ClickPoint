package com.fermine.clickpoint.client.layout;

import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.LinkedHashMap;
import java.util.Map;

public record UiLayout(Map<String, IClickPointElement> elements) {

    public static final Codec<UiLayout> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.unboundedMap(Codec.STRING, IClickPointElement.codec())
                    .fieldOf("elements").forGetter(UiLayout::elements)
    ).apply(inst, UiLayout::new));

    /**
     * Yields a pristine layout clone housing fully decoupled, unique sub-element class references.
     */
    public Map<String, IClickPointElement> getClonedElements() {
        Map<String, IClickPointElement> freshMap = new LinkedHashMap<>();
        this.elements.forEach((key, element) -> freshMap.put(key, element.copy()));
        return freshMap;
    }
}