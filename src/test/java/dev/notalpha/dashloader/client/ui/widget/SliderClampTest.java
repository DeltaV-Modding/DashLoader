package dev.notalpha.dashloader.client.ui.widget;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SliderClampTest {
	private static double compressionValue(double normalized) {
		return ConfigListWidget.IntSliderConfigEntry.SliderThing.sliderValue(normalized, 0.0, 22.0);
	}

	@Test
	void draggingBeyondTheLeftEdgeClampsToTheMinimum() {
		assertEquals(0.0, compressionValue(-3.5), 1.0E-9);
		assertEquals(0.0, compressionValue(-1.0), 1.0E-9);
	}

	@Test
	void draggingBeyondTheRightEdgeClampsToTheMaximum() {
		assertEquals(22.0, compressionValue(1.5), 1.0E-9);
		assertEquals(22.0, compressionValue(10.0), 1.0E-9);
	}

	@Test
	void valuesInsideTheRangeAreUnchanged() {
		assertEquals(0.0, compressionValue(0.0), 1.0E-9);
		assertEquals(11.0, compressionValue(0.5), 1.0E-9);
		assertEquals(22.0, compressionValue(1.0), 1.0E-9);
	}

	@Test
	void clampNormalizedStaysInsideTheUnitInterval() {
		assertEquals(0.0, ConfigListWidget.IntSliderConfigEntry.SliderThing.clampNormalized(-3.5), 1.0E-9);
		assertEquals(1.0, ConfigListWidget.IntSliderConfigEntry.SliderThing.clampNormalized(1.5), 1.0E-9);
		assertEquals(0.25, ConfigListWidget.IntSliderConfigEntry.SliderThing.clampNormalized(0.25), 1.0E-9);
	}
}
