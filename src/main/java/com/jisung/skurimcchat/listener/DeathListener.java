package com.jisung.skurimcchat.listener;

import com.jisung.skurimcchat.DeathMessageMapper;
import com.jisung.skurimcchat.EntityDeathMessageFormatter;
import com.jisung.skurimcchat.service.ChatService;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DeathListener implements Listener {
    private final ChatService chatService;

    public DeathListener(ChatService chatService) {
        this.chatService = chatService;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerDeath(PlayerDeathEvent event) {
        String rawDeathMessage;

        var deathComp = event.deathMessage();
        if (deathComp != null) {
            rawDeathMessage = PlainTextComponentSerializer.plainText().serialize(deathComp);
        } else {
            rawDeathMessage = event.getEntity().getName() + " died";
        }

        String translated = DeathMessageMapper.translate(rawDeathMessage);
        chatService.sendPlayerSystemMessage(event.getEntity(), translated, "DEATH");
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof EnderDragon) {
            chatService.sendServerSystemMessage(formatEnderDragonDeath(event), "SPECIAL");
            return;
        }

        String msg = EntityDeathMessageFormatter.format(event);
        if (msg != null && !msg.isEmpty()) {
            chatService.sendServerSystemMessage(msg, "SPECIAL");
        }
    }

    private String formatEnderDragonDeath(EntityDeathEvent event) {
        String killerName = extractPlayerKillerName(event);
        if (killerName == null || killerName.isBlank()) {
            return "엔더 드래곤이 처치되었습니다.";
        }
        return "엔더 드래곤이 " + killerName + "에 의해 처치되었습니다.";
    }

    private String extractPlayerKillerName(EntityDeathEvent event) {
        EntityDamageEvent damageCause = event.getEntity().getLastDamageCause();
        if (!(damageCause instanceof EntityDamageByEntityEvent damageByEntity)) {
            return null;
        }

        Entity damager = damageByEntity.getDamager();
        if (damager instanceof Player player) {
            return player.getName();
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player player) {
            return player.getName();
        }

        return null;
    }
}
