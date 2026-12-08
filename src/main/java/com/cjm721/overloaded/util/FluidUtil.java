package com.cjm721.overloaded.util;

import net.neoforged.neoforge.fluids.FluidStack;

import javax.annotation.Nullable;

public final class FluidUtil {
    public static boolean fluidsAreEqual(@Nullable FluidStack a, @Nullable FluidStack b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return FluidStack.isSameFluidSameComponents(a, b);
    }
}
