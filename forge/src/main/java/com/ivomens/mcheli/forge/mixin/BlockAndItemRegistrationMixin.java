package com.ivomens.mcheli.forge.mixin;

import com.ivomens.mcheli.setup.BlockAndItemRegistration;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * MCHeli registers its blocks and items (content-defined ones among them) from the registry event, with vanilla's
 * {@code Registry.register}, which NeoForge 1.21.1 and Fabric allow while the registry is open. Forge 1.20.1 locks
 * the vanilla view of the registries it manages and takes entries through its own registry instead, which is open
 * during the event: the same entries, under the same ids, in the same order.
 */
@Mixin(BlockAndItemRegistration.class)
abstract class BlockAndItemRegistrationMixin {

    @Redirect(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;register(Lnet/minecraft/core/Registry;Lnet/minecraft/resources/ResourceLocation;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object mcheli$register(Registry<Object> registry, ResourceLocation id, Object value) {
        ForgeRegistry<Object> forge = RegistryManager.ACTIVE.getRegistry(registry.key());
        if (forge == null) {
            return Registry.register(registry, id, value);
        }
        forge.register(id, value);
        return value;
    }
}
