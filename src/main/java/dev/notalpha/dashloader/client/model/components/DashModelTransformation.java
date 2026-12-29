package dev.notalpha.dashloader.client.model.components;

import dev.quantumfusion.hyphen.scan.annotations.DataNullable;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.render.model.json.Transformation;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

@DataNullable
public final class DashModelTransformation {
	public final DashTransformation thirdPersonLeftHand;
	public final DashTransformation thirdPersonRightHand;
	public final DashTransformation firstPersonLeftHand;
	public final DashTransformation firstPersonRightHand;
	public final DashTransformation head;
	public final DashTransformation gui;
	public final DashTransformation ground;
	public final DashTransformation fixed;

	public transient int nullTransformations = 0;

	// Hyphen builds the object with this one
	public DashModelTransformation(@Nullable DashTransformation thirdPersonLeftHand, @Nullable DashTransformation thirdPersonRightHand, @Nullable DashTransformation firstPersonLeftHand, @Nullable DashTransformation firstPersonRightHand, @Nullable DashTransformation head, @Nullable DashTransformation gui, @Nullable DashTransformation ground, @Nullable DashTransformation fixed) {
		this.thirdPersonLeftHand = thirdPersonLeftHand;
		this.thirdPersonRightHand = thirdPersonRightHand;
		this.firstPersonLeftHand = firstPersonLeftHand;
		this.firstPersonRightHand = firstPersonRightHand;
		this.head = head;
		this.gui = gui;
		this.ground = ground;
		this.fixed = fixed;
	}

	public DashModelTransformation(ModelTransformation other) {
		this.thirdPersonLeftHand = this.createTransformation(other.thirdPersonLeftHand);
		this.thirdPersonRightHand = this.createTransformation(other.thirdPersonRightHand);
		this.firstPersonLeftHand = this.createTransformation(other.firstPersonLeftHand);
		this.firstPersonRightHand = this.createTransformation(other.firstPersonRightHand);
		this.head = this.createTransformation(other.head);
		this.gui = this.createTransformation(other.gui);
		this.ground = this.createTransformation(other.ground);
		this.fixed = this.createTransformation(other.fixed);
	}

	@Nullable
	public static DashModelTransformation createDashOrReturnNullIfDefault(ModelTransformation other) {
		if (other == ModelTransformation.NONE) {
			return null;
		}

		DashModelTransformation out = new DashModelTransformation(other);

		if (out.nullTransformations == 8) {
			return null;
		}

		return out;
	}

	public static ModelTransformation exportOrDefault(@Nullable DashModelTransformation other) {
		if (other == null) {
			return ModelTransformation.NONE;
		}

		return other.export();
	}

	private DashTransformation createTransformation(Transformation transformation) {
		if (transformation == Transformation.IDENTITY) {
			this.nullTransformations++;
			return null;
		} else {
			return new DashTransformation(transformation);
		}
	}

	public ModelTransformation export() {
		return new ModelTransformation(
				DashTransformation.exportOrIdentity(this.thirdPersonLeftHand),
				DashTransformation.exportOrIdentity(this.thirdPersonRightHand),
				DashTransformation.exportOrIdentity(this.firstPersonLeftHand),
				DashTransformation.exportOrIdentity(this.firstPersonRightHand),
				DashTransformation.exportOrIdentity(this.head),
				DashTransformation.exportOrIdentity(this.gui),
				DashTransformation.exportOrIdentity(this.ground),
				DashTransformation.exportOrIdentity(this.fixed)
		);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;

		DashModelTransformation that = (DashModelTransformation) o;

		if (!Objects.equals(thirdPersonLeftHand, that.thirdPersonLeftHand))
			return false;
		if (!Objects.equals(thirdPersonRightHand, that.thirdPersonRightHand))
			return false;
		if (!Objects.equals(firstPersonLeftHand, that.firstPersonLeftHand))
			return false;
		if (!Objects.equals(firstPersonRightHand, that.firstPersonRightHand))
			return false;
		if (!Objects.equals(head, that.head)) return false;
		if (!Objects.equals(gui, that.gui)) return false;
		if (!Objects.equals(ground, that.ground)) return false;
		return Objects.equals(fixed, that.fixed);
	}

	@Override
	public int hashCode() {
		int result = thirdPersonLeftHand != null ? thirdPersonLeftHand.hashCode() : 0;
		result = 31 * result + (thirdPersonRightHand != null ? thirdPersonRightHand.hashCode() : 0);
		result = 31 * result + (firstPersonLeftHand != null ? firstPersonLeftHand.hashCode() : 0);
		result = 31 * result + (firstPersonRightHand != null ? firstPersonRightHand.hashCode() : 0);
		result = 31 * result + (head != null ? head.hashCode() : 0);
		result = 31 * result + (gui != null ? gui.hashCode() : 0);
		result = 31 * result + (ground != null ? ground.hashCode() : 0);
		result = 31 * result + (fixed != null ? fixed.hashCode() : 0);
		return result;
	}
}
