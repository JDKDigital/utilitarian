package cy.jdkdigital.utilitarian.integration;

import cy.jdkdigital.utilitarian.common.item.RestrainingOrder;
import cy.jdkdigital.utilitarian.module.NoSolicitingModule;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;


public class CuriosIntegration
{
    public static boolean hasRestrainingOrder(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(inventory -> inventory.isEquipped(stack -> stack.is(NoSolicitingModule.RESTRAINING_ORDER) && RestrainingOrder.isEnabledRestrainingOrder(stack)))
                .orElse(false);
    }
}
