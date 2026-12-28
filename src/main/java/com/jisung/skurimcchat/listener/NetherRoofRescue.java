package com.jisung.skurimcchat.listener;

import com.jisung.skurimcchat.restriction.FrozenPlayerManager;
import com.jisung.skurimcchat.whitelist.PlayerVerificationService;
import com.jisung.skurimcchat.whitelist.WhitelistManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class NetherRoofRescue implements CommandExecutor, Listener {
    private static final int REMINDER_TICKS = 5 * 20;
    private static final String NOTICE = "[알림] 네더 천장에 갇히셨나요? /resque 명령어를 통해 오버월드로 복귀하세요.";
    private final PlayerVerificationService verification;
    private final WhitelistManager whitelist;
    private final FrozenPlayerManager frozen;
    private final Map<UUID, Integer> lastNotice = new HashMap<>();

    public NetherRoofRescue(PlayerVerificationService verification, WhitelistManager whitelist, FrozenPlayerManager frozen) {
        this.verification = verification;
        this.whitelist = whitelist;
        this.frozen = frozen;
    }

    private boolean canRescue(Player player) {
        return verification.isBedrockPlayer(player.getName())
                && player.getWorld().getEnvironment() == World.Environment.NETHER
                && player.getY() >= 128
                && !player.isDead()
                && !frozen.isFrozen(player.getUniqueId())
                && whitelist.hasBedrockAccount(player.getName());
    }

    public void checkPlayers(Server server) {
        int tick = server.getCurrentTick();
        for (Player player : server.getOnlinePlayers()) {
            UUID id = player.getUniqueId();
            if (!canRescue(player)) {
                lastNotice.remove(id);
                continue;
            }
            Integer previous = lastNotice.get(id);
            if (previous == null || tick - previous >= REMINDER_TICKS) {
                player.sendMessage(NOTICE);
                lastNotice.put(id, tick);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastNotice.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player) || !canRescue(player)) {
            sender.sendMessage("[알림] 네더 천장에 있는 인증된 BE 플레이어만 사용할 수 있어요.");
            return true;
        }
        World overworld = player.getServer().getWorld(NamespacedKey.minecraft("overworld"));
        Location target = overworld == null ? null : findSpawn(overworld.getSpawnLocation());
        if (target == null || !player.teleport(target)) {
            player.sendMessage("[알림] 스폰으로 이동할 수 없어요. 관리자에게 문의해 주세요.");
        } else {
            lastNotice.remove(player.getUniqueId());
            player.setFallDistance(0);
        }
        return true;
    }

    static Location findSpawn(Location spawn) {
        Location center = spawn.toCenterLocation().subtract(0, 0.5, 0);
        if (isSafe(center)) {
            return center;
        }
        Location nearest = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                for (int y = -3; y <= 3; y++) {
                    int distance = x * x + y * y + z * z;
                    if (distance == 0 || distance >= bestDistance) {
                        continue;
                    }
                    Location candidate = center.clone().add(x, y, z);
                    if (isSafe(candidate)) {
                        nearest = candidate;
                        bestDistance = distance;
                    }
                }
            }
        }
        return nearest;
    }

    private static boolean isSafe(Location location) {
        World world = location.getWorld();
        if (location.getY() <= world.getMinHeight() || location.getY() + 1 >= world.getMaxHeight()
                || !world.getWorldBorder().isInside(location)) {
            return false;
        }
        Block feet = location.getBlock();
        Block floor = feet.getRelative(0, -1, 0);
        return floor.isSolid() && floor.getType() != Material.MAGMA_BLOCK
                && floor.getType() != Material.CAMPFIRE && floor.getType() != Material.SOUL_CAMPFIRE
                && feet.isEmpty() && feet.getRelative(0, 1, 0).isEmpty();
    }
}
