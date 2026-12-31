package net.vsh33.craftableendportal.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record SavedEndLocation(BlockPos pos) {
	public static final Codec<SavedEndLocation> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		BlockPos.CODEC.fieldOf("pos").forGetter(SavedEndLocation::pos)
	).apply(instance, SavedEndLocation::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, SavedEndLocation> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		SavedEndLocation::pos,
		SavedEndLocation::new
	);
}
