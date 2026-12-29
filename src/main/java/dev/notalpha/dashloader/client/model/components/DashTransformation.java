package dev.notalpha.dashloader.client.model.components;

import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.util.math.Vec3f;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/** Plain numbers, because Hyphen cannot read the private fields of Vec3f under their names in the finished game. */
public final class DashTransformation {
	public final float[] values;

	public DashTransformation(float[] values) {
		this.values = values;
	}

	public DashTransformation(Transformation transformation) {
		Vec3f[] vectors = {transformation.rotation, transformation.translation, transformation.scale, transformation.rightRotation};
		this.values = new float[vectors.length * 3];
		for (int i = 0; i < vectors.length; i++) {
			this.values[i * 3] = vectors[i].getX();
			this.values[i * 3 + 1] = vectors[i].getY();
			this.values[i * 3 + 2] = vectors[i].getZ();
		}
	}

	public static Transformation exportOrIdentity(@Nullable DashTransformation transformation) {
		return transformation == null ? Transformation.IDENTITY : transformation.export();
	}

	public Transformation export() {
		return new Transformation(vector(0), vector(1), vector(2), vector(3));
	}

	private Vec3f vector(int index) {
		return new Vec3f(this.values[index * 3], this.values[index * 3 + 1], this.values[index * 3 + 2]);
	}

	@Override
	public boolean equals(Object o) {
		return this == o || o instanceof DashTransformation that && Arrays.equals(this.values, that.values);
	}

	@Override
	public int hashCode() {
		return Arrays.hashCode(this.values);
	}
}
