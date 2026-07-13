package com.fermine.clickpoint.client.layout;

import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;

public record ElementPool(List<IClickPointElement> pool) {
    public static final Codec<ElementPool> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            IClickPointElement.codec().listOf().fieldOf("pool").forGetter(ElementPool::pool)
    ).apply(inst, ElementPool::new));

    /**
     * Extracts a random element copy from the template group.
     */
    @SuppressWarnings("unused")
    public IClickPointElement getRandomElement() {
        if (pool.isEmpty()) return null;
        int index = (int) (Math.random() * pool.size());
        return pool.get(index).copy(); // Keeps mutations completely isolated
    }

    /**
     * Extracts a targeted copy based on a sequential looping index tracker.
     */
    @SuppressWarnings("unused")
    public IClickPointElement getElementByIndex(int index) {
        if (pool.isEmpty()) return null;
        return pool.get(index % pool.size()).copy();
    }
}