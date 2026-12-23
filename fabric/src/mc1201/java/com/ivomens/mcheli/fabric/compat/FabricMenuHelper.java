package com.ivomens.mcheli.fabric.compat;

import com.ivomens.mcheli.platform.MenuHelper;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Menus with extra data through Fabric's {@link ExtendedScreenHandlerType}. The extra data travels as
 * the raw bytes the server wrote, so the client's {@link MenuFactory} reads exactly what NeoForge would
 * hand it.
 * <p>
 * The version seam of the Fabric glue's menus: 1.20.5+'s Fabric API sends the opening data with a stream codec of
 * the menu type; 1.20.1's lets the opening factory write into the open-screen packet's buffer, which the client
 * factory then reads. This is the 1.20.1 half.
 */
public class FabricMenuHelper implements MenuHelper {

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createMenuType(MenuFactory<T> factory) {
        return new ExtendedScreenHandlerType<>(factory::create);
    }

    @Override
    public void openMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraData) {
        FriendlyByteBuf data = new FriendlyByteBuf(Unpooled.buffer());
        extraData.accept(data);
        player.openMenu(new WithExtraData(provider, data));
    }

    private record WithExtraData(MenuProvider provider, FriendlyByteBuf data) implements ExtendedScreenHandlerFactory {

        @Override
        public void writeScreenOpeningData(ServerPlayer player, FriendlyByteBuf buf) {
            buf.writeBytes(this.data, this.data.readerIndex(), this.data.readableBytes());
        }

        @Override
        public @NotNull Component getDisplayName() {
            return this.provider.getDisplayName();
        }

        @Override
        public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory, @NotNull Player player) {
            return this.provider.createMenu(containerId, inventory, player);
        }
    }
}
