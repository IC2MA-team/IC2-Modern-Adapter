package com.shipovskijkorp.ic2modernadapter.platform.events;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

@FunctionalInterface
public interface ToolUseHandler { InteractionResult use(UseOnContext context); }
