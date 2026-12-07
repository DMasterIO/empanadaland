package cl.empanadaland.item;

import cl.empanadaland.Empanadaland;
import cl.empanadaland.block.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModTabs {
	public static final ResourceKey<CreativeModeTab> KEY =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, Empanadaland.id("main"));

	private ModTabs() {}

	public static void initialize() {
		CreativeModeTab tab = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
				.title(Component.translatable("itemGroup.empanadaland.main"))
				.icon(() -> new ItemStack(ModItems.EMPANADA_PINO))
				.displayItems((params, out) -> {
					out.accept(ModItems.HARINA); out.accept(ModItems.HARINA_TOSTADA);
					out.accept(ModItems.MASA_EMPANADA); out.accept(ModItems.MASA_SOPAIPILLA);
					out.accept(ModItems.SOPAIPILLA_COCIDA); out.accept(ModItems.PINO_CARNE);
					out.accept(ModItems.PEBRE); out.accept(ModItems.PASTELERA_CHOCLO);
					out.accept(ModItems.BOTELLA_PISCO); out.accept(ModItems.BOTELLA_VINO_BLANCO);
					out.accept(ModItems.BOTELLA_VINO_TINTO); out.accept(ModItems.MOTE_COCIDO);
					out.accept(ModItems.HUESILLOS_HIDRATADOS);
					out.accept(ModItems.EMPANADA_PINO); out.accept(ModItems.EMPANADA_QUESO);
					out.accept(ModItems.PASTEL_CHOCLO); out.accept(ModItems.ANTICUCHO);
					out.accept(ModItems.SOPAIPILLA_PEBRE);
					out.accept(ModItems.PISCOLA); out.accept(ModItems.TERREMOTO);
					out.accept(ModItems.MOTE_CON_HUESILLO); out.accept(ModItems.CHUPILCA_DEL_DIABLO);
					out.accept(ModItems.CHUPALLA); out.accept(ModItems.MANTA_HUASO); out.accept(ModItems.PANTALON_HUASO); out.accept(ModItems.ESPUELAS);
					out.accept(ModBlocks.BANDERA_CHILE.asItem());
					out.accept(ModBlocks.GUIRNALDA_DIECIOCHERA.asItem());
					out.accept(ModBlocks.PARRILLA.asItem());
					// Temporadas: Navidad, Verano, Invierno, Vendimia
					out.accept(ModItems.ORNAMENTO_NAVIDAD); out.accept(ModItems.PAN_PASCUA);
					out.accept(ModItems.PAPAS_DUQUESAS); out.accept(ModItems.PAVO_NAVIDENO); out.accept(ModItems.COLA_MONO);
					out.accept(ModBlocks.ARBOL_NAVIDAD.asItem()); out.accept(ModBlocks.REGALO_NAVIDAD.asItem());
					out.accept(ModItems.MELVIN); out.accept(ModItems.HUMITAS); out.accept(ModItems.ENSALADA_CHILENA);
					out.accept(ModItems.TRAJE_BANO); out.accept(ModItems.TABLA_SURF); out.accept(ModBlocks.QUITASOL.asItem());
					out.accept(ModItems.SOPAIPILLA_PASADA); out.accept(ModItems.CAZUELA); out.accept(ModItems.PAN_AMASADO);
					out.accept(ModItems.CHOCOLATE_CALIENTE); out.accept(ModBlocks.ESTUFA_PARAFINA.asItem());
					out.accept(ModItems.CALZONES_ROTOS); out.accept(ModItems.MOSTO_UVA);
					out.accept(ModItems.VOLANTIN);
					out.accept(ModItems.COTILLON); out.accept(ModItems.LENTEJAS); out.accept(ModItems.DOCE_UVAS); out.accept(ModItems.CHAMPANA);
					out.accept(ModItems.TOMATE); out.accept(ModItems.CEBOLLA);
					out.accept(ModItems.SEMILLAS_TOMATE); out.accept(ModItems.SEMILLAS_CEBOLLA);
				})
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, KEY, tab);
	}
}
