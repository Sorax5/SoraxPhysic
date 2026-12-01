package fr.phylisiumstudio.soraxPhysic.listeners;

import fr.phylisiumstudio.soraxPhysic.PhysicsManager;
import fr.phylisiumstudio.soraxPhysic.event.LeftClickRigidblockEvent;
import fr.phylisiumstudio.soraxPhysic.event.RightClickRigidblockEvent;
import fr.phylisiumstudio.soraxPhysic.models.RigidBlock;
import fr.phylisiumstudio.soraxPhysic.physics.WorldPhysics;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;


public class RigidbodyListener implements Listener {
    private final PhysicsManager physicsManager;
    private final Server server;

    public RigidbodyListener(PhysicsManager physicsManager, Server server) {
        this.physicsManager = physicsManager;
        this.server = server;
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractAtEntityEvent event){
        if(!(event.getRightClicked() instanceof Interaction hitbox)){
            return;
        }

        World bukkitWorld = event.getPlayer().getWorld();
        RigidBlock rigidBlock = findByHitbox(physicsManager.getWorldPhysics(bukkitWorld.getUID()), hitbox);
        if (rigidBlock == null) {
            return;
        }
        Location clickedLocation = event.getClickedPosition().toLocation(bukkitWorld);

        RightClickRigidblockEvent rightClickRigidbodyEvent = new RightClickRigidblockEvent(event.getPlayer(), rigidBlock, clickedLocation);
        this.server.getPluginManager().callEvent(rightClickRigidbodyEvent);
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event){
        if(!(event.getEntity() instanceof Interaction hitbox)){
            return;
        }

        if (!(event.getDamager() instanceof Player player)) {
            return;
        }

        RigidBlock rigidBlock = findByHitbox(physicsManager.getWorldPhysics(player.getWorld().getUID()), hitbox);
        if (rigidBlock == null) {
            return;
        }
        Location clickedLocation = event.getEntity().getLocation();

        LeftClickRigidblockEvent rightClickRigidbodyEvent = new LeftClickRigidblockEvent(player, rigidBlock, clickedLocation);
        this.server.getPluginManager().callEvent(rightClickRigidbodyEvent);
    }

    private static RigidBlock findByHitbox(WorldPhysics world, Interaction hitbox) {
        if (world == null) {
            return null;
        }
        return world.getBlocks().stream()
                .filter(block -> block.getInteraction().equals(hitbox))
                .findFirst()
                .orElse(null);
    }
}
