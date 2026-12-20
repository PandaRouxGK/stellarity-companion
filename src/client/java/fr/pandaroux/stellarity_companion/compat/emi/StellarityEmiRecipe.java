package fr.pandaroux.stellarity_companion.compat.emi;

import java.util.List;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.Identifier;

/** EMI display for one Stellarity custom recipe (altar, consecration, cauldron). */
public class StellarityEmiRecipe extends BasicEmiRecipe {
	public StellarityEmiRecipe(EmiRecipeCategory category, Identifier id, List<EmiIngredient> inputs, EmiStack output) {
		super(category, id, 134, 62);
		this.inputs.addAll(inputs);
		this.outputs.add(output);
	}

	@Override
	public boolean supportsRecipeTree() {
		return false;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		int rows = Math.max(1, (inputs.size() + 3) / 4);
		for (int i = 0; i < inputs.size(); i++) {
			widgets.addSlot(inputs.get(i), 4 + (i % 4) * 18, 4 + (i / 4) * 18);
		}
		int midY = 4 + (rows * 18) / 2 - 8;
		widgets.addFillingArrow(92, midY, 1000);
		widgets.addSlot(outputs.get(0), 113, midY).recipeContext(this);
		if (this.height < rows * 18 + 14) {
			this.height = rows * 18 + 14;
		}
	}
}
