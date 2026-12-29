package dev.notalpha.dashloader.io;

import dev.notalpha.dashloader.config.ConfigHandler;
import dev.notalpha.dashloader.io.def.NativeImageData;
import dev.notalpha.dashloader.io.def.NativeImageDataDef;
import dev.notalpha.dashloader.registry.data.ChunkData;
import dev.notalpha.taski.builtin.StepTask;
import dev.quantumfusion.hyphen.HyphenSerializer;
import dev.quantumfusion.hyphen.SerializerFactory;
import dev.quantumfusion.hyphen.io.ByteBufferIO;
import dev.quantumfusion.hyphen.scan.annotations.DataSubclasses;
import net.minecraft.client.font.UnihexFont;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryUtil;

public class Serializer<O> {
	private final HyphenSerializer<ByteBufferIO, O> serializer;

	public Serializer(Class<O> aClass) {
		var factory = SerializerFactory.createDebug(ByteBufferIO.class, aClass);
		factory.addGlobalAnnotation(ChunkData.class, DataSubclasses.class, new Class[]{ChunkData.class});
		factory.setClassName(getSerializerClassName(aClass));
		factory.addGlobalAnnotation(UnihexFont.BitmapGlyph.class, DataSubclasses.class, new Class[]{
				UnihexFont.FontImage32x16.class,
				UnihexFont.FontImage16x16.class,
				UnihexFont.FontImage8x16.class,
		});
		factory.addDynamicDef(NativeImageData.class, (clazz, serializerHandler) -> new NativeImageDataDef(serializerHandler, clazz));
		this.serializer = factory.build();
	}

	public O get(ByteBufferIO io) {
		return this.serializer.get(io);
	}

	public void put(ByteBufferIO io, O data) {
		this.serializer.put(io, data);
	}

	public long measure(O data) {
		return this.serializer.measure(data);
	}

	public void save(Path path, StepTask task, O data) {
		var measure = (int) this.serializer.measure(data);
		// memAlloc instead of ByteBufferIO.createDirect: that is a plain
		// allocateDirect, which the JDK zeroes on creation and only frees on GC.
		// memFree below hands it back deterministically.
		var buffer = MemoryUtil.memAlloc(measure);
		try {
			var io = ByteBufferIO.wrap(buffer);
			this.serializer.put(io, data);
			io.rewind();
			IOHelper.save(path, task, io, measure, ConfigHandler.INSTANCE.config.compression);
		} catch (IOException e) {
			throw new RuntimeException(e);
		} finally {
			buffer.position(0);
			MemoryUtil.memFree(buffer);
		}
	}

	public O load(Path path) {
		ByteBufferIO io;
		try {
			io = IOHelper.load(path);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		try {
			return this.serializer.get(io);
		} finally {
			IOHelper.release(io);
		}
	}

	@NotNull
	private static <O> String getSerializerClassName(Class<O> holderClass) {
		return holderClass.getSimpleName().toLowerCase() + "-serializer";
	}
}

