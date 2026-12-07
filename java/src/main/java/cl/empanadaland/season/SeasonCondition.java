package cl.empanadaland.season;

import cl.empanadaland.Empanadaland;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.RegistryOps;

/** Condición de carga para recetas: {@code {"condition": "empanadaland:season_active", "season": "navidad"}}. */
public record SeasonCondition(String season) implements ResourceCondition {
	public static final MapCodec<SeasonCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			com.mojang.serialization.Codec.STRING.fieldOf("season").forGetter(SeasonCondition::season)
	).apply(instance, SeasonCondition::new));

	public static final ResourceConditionType<SeasonCondition> TYPE =
			ResourceConditionType.create(Empanadaland.id("season_active"), CODEC);

	@Override
	public ResourceConditionType<?> getType() {
		return TYPE;
	}

	@Override
	public boolean test(RegistryOps.RegistryInfoLookup registryInfo) {
		return Seasons.isAvailable(season);
	}
}
