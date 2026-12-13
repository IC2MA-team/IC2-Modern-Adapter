package com.shipovskijkorp.ic2modernadapter.recipe;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/** Operators can inspect imported definitions and detect datapack omissions. */
public final class RecipeDiagnostics {
    private RecipeDiagnostics(){}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(Commands.literal("ic2ma").requires(s->s.hasPermission(2))
                .then(Commands.literal("recipes_log").executes(c->show(c.getSource(),false))
                        .then(Commands.literal("details").executes(c->show(c.getSource(),true)))));
    }
    private static int show(CommandSourceStack source,boolean details){
        for(String line:RecipeLoadTracker.report(details))source.sendSuccess(()->Component.literal(line),false);
        int count=RecipeDiagnosticsVersion.activeRecipes(source.getServer().getRecipeManager());
        source.sendSuccess(()->Component.literal("Active original crafting/smelting recipes: "+count+" / "+LegacyRecipeCompiler.EXPECTED_TOTAL),false);
        return 1;
    }
}
