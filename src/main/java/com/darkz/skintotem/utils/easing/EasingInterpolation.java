package com.darkz.skintotem.utils.easing;

import com.mojang.serialization.Codec;
import java.util.*;
import java.util.function.DoubleUnaryOperator;
import org.slf4j.LoggerFactory;

public record EasingInterpolation(String id, DoubleUnaryOperator function) {
	private static final Map<String, DoubleUnaryOperator> REGISTERED = new HashMap<>();
	public static final EasingInterpolation LINEAR_INTERPOLATION = new EasingInterpolation("linear", x -> x);
	public static final EasingInterpolation NO_INTERPOLATION = new EasingInterpolation("step", x -> 0);
	public static final Codec<EasingInterpolation> CODEC;

	public double getInterpolated(double start, double end, double progress) {
		return start + (end - start) * this.function.applyAsDouble(progress);
	}

	static {
		REGISTERED.put("linear", x -> x);
		for (var method : Easing.class.getDeclaredMethods()) {
			if (method.getReturnType() != double.class || method.getParameterCount() != 1 || method.getParameterTypes()[0] != double.class) continue;
			try {
				var handle = java.lang.invoke.MethodHandles.lookup().unreflect(method);
				REGISTERED.put(method.getName(), x -> {
					try { return (double) handle.invokeExact(x); }
					catch (Throwable e) { throw new IllegalStateException(e); }
				});
			} catch (IllegalAccessException e) {
				LoggerFactory.getLogger(EasingInterpolation.class).warn("Could not register easing {}", method.getName(), e);
			}
		}
		CODEC = Codec.STRING.xmap(id -> {
			DoubleUnaryOperator function = REGISTERED.get(id);
			if (function == null) {
				LoggerFactory.getLogger(EasingInterpolation.class).warn("Unknown animation easing '{}'; using linear interpolation", id);
				return LINEAR_INTERPOLATION;
			}
			return new EasingInterpolation(id, function);
		}, EasingInterpolation::id);
	}
}
