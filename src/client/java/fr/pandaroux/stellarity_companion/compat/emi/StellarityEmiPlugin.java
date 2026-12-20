package fr.pandaroux.stellarity_companion.compat.emi;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dev.coder2195.stellarity.recipe.AltarOfTheAccursedSimpleRecipe;
import dev.coder2195.stellarity.recipe.AltarOfTheAccursedUpgradeRecipe;
import dev.coder2195.stellarity.recipe.CauldronCraftingPotionConvertRecipe;
import dev.coder2195.stellarity.recipe.CauldronCraftingSimpleRecipe;
import dev.coder2195.stellarity.recipe.ConsecrationRecipe;
import dev.coder2195.stellarity.registry.StellarityItems;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import fr.pandaroux.stellarity_companion.StellarityCompanion;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * Optional EMI recipe plugin, loaded only by EMI (entrypoint "emi").
 * Does nothing when Stellarity is absent. Uses only public APIs of Stellarity and EMI.
 */
public class StellarityEmiPlugin implements EmiPlugin {
	public static final EmiRecipeCategory ALTAR = new EmiRecipeCategory(
		Identifier.fromNamespaceAndPath("stellarity", "altar_of_the_accursed"), EmiStack.of(StellarityItems.ALTAR_OF_THE_ACCURSED));
	public static final EmiRecipeCategory CONSECRATION = new EmiRecipeCategory(
		Identifier.fromNamespaceAndPath("stellarity", "consecration"), EmiStack.of(StellarityItems.HALLOWED_INGOT));
	public static final EmiRecipeCategory CAULDRON = new EmiRecipeCategory(
		Identifier.fromNamespaceAndPath("stellarity", "cauldron_crafting"), EmiStack.of(Items.CAULDRON));

	@Override
	public void register(EmiRegistry registry) {
		if (!StellarityCompanion.hasStellarity()) {
			StellarityCompanion.LOGGER.info("Stellarity is not installed; EMI plugin does nothing.");
			return;
		}

		// Map Stellarity items (and block items) into the EMI item index.
		// EMI already indexes registered items; only add a stack when it is missing.
		java.util.Set<Identifier> presentIds = new java.util.HashSet<>();
		for (EmiStack stack : EmiApi.getIndexStacks()) {
			presentIds.add(stack.getId());
		}
		int items = 0, blocks = 0, present = 0, added = 0;
		for (Item item : BuiltInRegistries.ITEM) {
			Identifier id = BuiltInRegistries.ITEM.getKey(item);
			if (!"stellarity".equals(id.getNamespace())) continue;
			items++;
			if (item instanceof BlockItem) blocks++;
			if (presentIds.contains(id)) {
				present++;
			} else {
				registry.addEmiStack(EmiStack.of(item));
				added++;
			}
		}
		int mappedItems = items;
		int mappedBlocks = blocks;
		int alreadyPresent = present;
		int newlyAdded = added;
		StellarityCompanion.LOGGER.info(
			"Mapped {} Stellarity items ({} block items) into the EMI index: {} already present, {} added.",
			mappedItems, mappedBlocks, alreadyPresent, newlyAdded);

		registry.addCategory(ALTAR);
		registry.addCategory(CONSECRATION);
		registry.addCategory(CAULDRON);
		registry.addWorkstation(ALTAR, EmiStack.of(StellarityItems.ALTAR_OF_THE_ACCURSED));
		registry.addWorkstation(CONSECRATION, EmiStack.of(Items.FIRE_CHARGE));
		registry.addWorkstation(CONSECRATION, EmiStack.of(Items.LAVA_BUCKET));
		registry.addWorkstation(CAULDRON, EmiStack.of(Items.CAULDRON));

		int count = 0;
		for (RecipeHolder<?> holder : registry.getRecipeMap().values()) {
			Recipe<?> recipe = holder.value();
			Identifier id = holder.id().identifier();
			if (recipe instanceof AltarOfTheAccursedSimpleRecipe r) {
				registry.addRecipe(new StellarityEmiRecipe(ALTAR, id, ingredients(r.ingredients()), EmiStack.of(r.result().create())));
				count++;
			} else if (recipe instanceof AltarOfTheAccursedUpgradeRecipe r) {
				List<EmiIngredient> inputs = new ArrayList<>();
				inputs.add(EmiIngredient.of(r.equipment()));
				inputs.addAll(ingredients(r.ingredients()));
				registry.addRecipe(new StellarityEmiRecipe(ALTAR, id, inputs, EmiStack.of(r.result().create())));
				count++;
			} else if (recipe instanceof ConsecrationRecipe r) {
				registry.addRecipe(new StellarityEmiRecipe(CONSECRATION, id,
					List.of(EmiIngredient.of(r.item())), EmiStack.of(r.result().create())));
				count++;
			} else if (recipe instanceof CauldronCraftingSimpleRecipe r) {
				registry.addRecipe(new StellarityEmiRecipe(CAULDRON, id, ingredients(r.ingredients()), EmiStack.of(r.result().create())));
				count++;
			} else if (recipe instanceof CauldronCraftingPotionConvertRecipe r) {
				List<EmiIngredient> inputs = new ArrayList<>();
				inputs.add(EmiIngredient.of(r.potionItem()));
				inputs.addAll(ingredients(r.ingredients()));
				EmiStack output = EmiStack.of(Items.POTION);
				List<EmiStack> potionStacks = EmiIngredient.of(r.potionItem()).getEmiStacks();
				if (!potionStacks.isEmpty()) {
					ItemStack stack = potionStacks.get(0).getItemStack().copy();
					stack.set(DataComponents.POTION_CONTENTS, new PotionContents(r.resultPotion()));
					output = EmiStack.of(stack);
				} else {
					ItemStack stack = new ItemStack(Items.POTION);
					stack.set(DataComponents.POTION_CONTENTS, new PotionContents(r.resultPotion()));
					output = EmiStack.of(stack);
				}
				registry.addRecipe(new StellarityEmiRecipe(CAULDRON, id, inputs, output));
				count++;
			}
		}
		StellarityCompanion.LOGGER.info("Registered {} Stellarity custom recipes in EMI.", count);

		registry.addDeferredRecipes(consumer -> {
			int indexed = 0;
			java.util.Set<Identifier> indexedIds = new java.util.HashSet<>();
			for (EmiStack stack : EmiApi.getIndexStacks()) {
				if ("stellarity".equals(stack.getId().getNamespace())) {
					indexed++;
					indexedIds.add(stack.getId());
				}
			}
			int named = 0;
			for (Item item : BuiltInRegistries.ITEM) {
				if (!"stellarity".equals(BuiltInRegistries.ITEM.getKey(item).getNamespace())) continue;
				String text = new ItemStack(item).getHoverName().getString();
				if (!text.isBlank() && !text.equals(item.getDescriptionId())) named++;
			}
			StellarityCompanion.LOGGER.info(
				"EMI index check: {} Stellarity stacks for {} item ids visible; {} item names translated.",
				indexed, indexedIds.size(), named);
		});
	}

	private static List<EmiIngredient> ingredients(Map<Ingredient, Integer> map) {
		List<EmiIngredient> list = new ArrayList<>();
		for (Map.Entry<Ingredient, Integer> e : map.entrySet()) {
			list.add(EmiIngredient.of(e.getKey(), Math.max(1, e.getValue())));
		}
		return list;
	}
}
