package com.jisung.skurimcchat.listener;

import com.jisung.skurimcchat.restriction.FrozenPlayerManager;
import com.jisung.skurimcchat.service.ChatService;
import com.jisung.skurimcchat.whitelist.PlayerVerificationService;
import com.jisung.skurimcchat.whitelist.WhitelistManager;
import io.papermc.paper.advancement.AdvancementDisplay;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.advancement.Advancement;
import org.bukkit.block.Block;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PluginNotificationTest {
    private final Player player = mock(Player.class);
    private final Server server = mock(Server.class);
    private final World nether = mock(World.class);
    private final FrozenPlayerManager frozen = mock(FrozenPlayerManager.class);
    private final WhitelistManager whitelist = mock(WhitelistManager.class);
    private final PlayerVerificationService verification = mock(PlayerVerificationService.class);
    private final NetherRoofRescue rescue = new NetherRoofRescue(verification, whitelist, frozen);

    private void prepareRoof() {
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn("[BE]Alex");
        when(player.getWorld()).thenReturn(nether);
        when(nether.getEnvironment()).thenReturn(World.Environment.NETHER);
        when(player.getY()).thenReturn(128.0);
        when(verification.isBedrockPlayer("[BE]Alex")).thenReturn(true);
        when(whitelist.hasBedrockAccount("[BE]Alex")).thenReturn(true);
        doReturn(List.of(player)).when(server).getOnlinePlayers();
    }

    @Test
    void remindsImmediatelyEveryFiveSecondsAndOnReentry() {
        prepareRoof();
        when(server.getCurrentTick()).thenReturn(0, 99, 100, 101, 102);
        rescue.checkPlayers(server);
        rescue.checkPlayers(server);
        verify(player).sendMessage(contains("/resque"));
        rescue.checkPlayers(server);
        verify(player, times(2)).sendMessage(contains("/resque"));
        when(player.getY()).thenReturn(127.99, 128.0);
        rescue.checkPlayers(server);
        rescue.checkPlayers(server);
        verify(player, times(3)).sendMessage(contains("/resque"));
    }

    @Test
    void rejectsJavaFrozenAndOffRoofPlayers() {
        prepareRoof();
        when(verification.isBedrockPlayer("[BE]Alex")).thenReturn(false, true, true);
        when(frozen.isFrozen(player.getUniqueId())).thenReturn(true, false);
        rescue.onCommand(player, null, "resque", new String[0]);
        rescue.onCommand(player, null, "resque", new String[0]);
        when(nether.getEnvironment()).thenReturn(World.Environment.NORMAL);
        rescue.onCommand(player, null, "resque", new String[0]);
        verify(player, never()).teleport(any(Location.class));
    }

    @Test
    void teleportsToOverworldSpawnBlockCenter() {
        prepareRoof();
        World world = mock(World.class);
        WorldBorder border = mock(WorldBorder.class);
        when(player.getServer()).thenReturn(server);
        when(server.getWorld(org.bukkit.NamespacedKey.minecraft("overworld"))).thenReturn(world);
        when(world.getSpawnLocation()).thenReturn(new Location(world, -10, 70, 13));
        when(world.getMaxHeight()).thenReturn(320);
        when(world.getWorldBorder()).thenReturn(border);
        when(border.isInside(any())).thenReturn(true);
        Block feet = mock(Block.class);
        Block floor = mock(Block.class);
        when(world.getBlockAt(any(Location.class))).thenReturn(feet);
        when(feet.getRelative(0, -1, 0)).thenReturn(floor);
        when(feet.getRelative(0, 1, 0)).thenReturn(feet);
        when(feet.isEmpty()).thenReturn(true);
        when(floor.isSolid()).thenReturn(true);
        Location target = new Location(world, -9.5, 70, 13.5);
        when(player.teleport(target)).thenReturn(true);
        rescue.onCommand(player, null, "resque", new String[0]);
        verify(player).teleport(target);
        verify(player).setFallDistance(0);
        when(feet.isEmpty()).thenReturn(false);
        assertNull(NetherRoofRescue.findSpawn(world.getSpawnLocation()));
    }

    @Test
    void sendsDragonAdvancementInKoreanOnlyWhenAnnounced() {
        ChatService chat = mock(ChatService.class);
        var listener = new AdvancementListener(chat, frozen);
        var event = mock(PlayerAdvancementDoneEvent.class);
        var advancement = mock(Advancement.class);
        var display = mock(AdvancementDisplay.class);
        when(event.getPlayer()).thenReturn(player);
        when(player.getName()).thenReturn("Alex");
        when(event.getAdvancement()).thenReturn(advancement);
        when(advancement.getDisplay()).thenReturn(display);
        when(display.doesAnnounceToChat()).thenReturn(true);
        when(display.title()).thenReturn(Component.translatable("advancements.end.kill_dragon.title"));
        when(event.message()).thenReturn(null, Component.text("announcement"));
        listener.onAdvancement(event);
        verifyNoInteractions(chat);
        var death = mock(EntityDeathEvent.class);
        when(death.getEntity()).thenReturn(mock(EnderDragon.class));
        new DeathListener(chat).onEntityDeath(death);
        verify(chat).sendServerSystemMessage("엔더 드래곤이 처치되었습니다.", "SPECIAL");
        listener.onAdvancement(event);
        verify(chat).sendPlayerSystemMessage(player, "Alex님이 [엔드 해방] 발전 과제를 달성했어요.", "SPECIAL");
    }
}
