package fr.phylisiumstudio.soraxPhysic;

import com.sk89q.worldedit.WorldEdit;
import dev.jorel.commandapi.CommandAPI;
import dev.jorel.commandapi.CommandAPIPaperConfig;
import fr.phylisiumstudio.physics.api.PhysicsEngine;
import fr.phylisiumstudio.soraxPhysic.commands.PhysicsCommands;
import fr.phylisiumstudio.soraxPhysic.listeners.PlayerActionListener;
import fr.phylisiumstudio.soraxPhysic.listeners.RigidbodyListener;
import fr.phylisiumstudio.soraxPhysic.listeners.WorldListener;
import fr.phylisiumstudio.soraxPhysic.physics.DisplaySyncTask;
import fr.phylisiumstudio.soraxPhysic.physics.EngineSelector;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ServiceLoader;

public final class SoraxPhysic extends JavaPlugin {

    private static SoraxPhysic instance;
    private PhysicsManager physicsManager;
    private boolean commandApiEnabled;

    public SoraxPhysic() {
        instance = this;
    }

    @Override
    public void onLoad() {
        CommandAPI.onLoad(new CommandAPIPaperConfig(this).verboseOutput(true));

        saveDefaultConfig();
        String engineId = getConfig().getString("engine", "bullet");
        try {
            PhysicsEngine engine = EngineSelector.select(engineId, ServiceLoader.load(PhysicsEngine.class, getClassLoader()));
            getSLF4JLogger().info("Using physics engine '{}'", engine.id());
            physicsManager = new PhysicsManager(engine);
        } catch (IllegalArgumentException e) {
            getSLF4JLogger().error(e.getMessage());
            return;
        }
        setupCommands();
    }

    @Override
    public void onEnable() {
        if (physicsManager == null) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        CommandAPI.onEnable();
        commandApiEnabled = true;

        setupListeners();
        getServer().getScheduler().runTaskTimer(this, new DisplaySyncTask(physicsManager), 1, 1);
        setupBstats();
    }

    @Override
    public void onDisable() {
        if (commandApiEnabled) {
            CommandAPI.onDisable();
        }
        if (physicsManager != null) {
            physicsManager.clear();
            physicsManager.stop();
        }
    }

    private void setupBstats(){
        int pluginId = 23021;
        Metrics metrics = new Metrics(this, pluginId);
        metrics.addCustomChart(new Metrics.SimplePie("used_worldedit_version", WorldEdit::getVersion));
        metrics.addCustomChart(new Metrics.SimplePie("used_physics_version", () -> this.getPluginMeta().getVersion()));
    }

    private void setupCommands(){
        new PhysicsCommands(physicsManager, WorldEdit.getInstance().getSessionManager());
    }

    private void setupListeners() {
        getServer().getPluginManager().registerEvents(new WorldListener(physicsManager), this);
        getServer().getPluginManager().registerEvents(new PlayerActionListener(physicsManager), this);
        getServer().getPluginManager().registerEvents(new RigidbodyListener(physicsManager, getServer()), this);
    }

    public static SoraxPhysic getInstance() {
        return instance;
    }

    /**
     * Get the physics manager
     * @return the physics manager
     */
    public PhysicsManager getPhysicsManager() {
        return physicsManager;
    }
}
