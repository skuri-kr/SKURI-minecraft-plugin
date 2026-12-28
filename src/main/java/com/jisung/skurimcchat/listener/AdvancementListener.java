package com.jisung.skurimcchat.listener;

import com.jisung.skurimcchat.restriction.FrozenPlayerManager;
import com.jisung.skurimcchat.service.ChatService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public final class AdvancementListener implements Listener {
    private final ChatService chatService;
    private final FrozenPlayerManager frozen;
    private final Properties titles = new Properties();

    public AdvancementListener(ChatService chatService, FrozenPlayerManager frozen) {
        this.chatService = chatService;
        this.frozen = frozen;
        try (var reader = new InputStreamReader(
                getClass().getResourceAsStream("/advancements-ko.properties"), StandardCharsets.UTF_8)) {
            titles.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("발전 과제 제목을 불러오지 못했습니다.", e);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        var player = event.getPlayer();
        var display = event.getAdvancement().getDisplay();
        if (display == null || !display.doesAnnounceToChat() || event.message() == null || frozen.isFrozen(player.getUniqueId())) {
            return;
        }
        Component title = display.title();
        String name = title instanceof TranslatableComponent translated
                ? titles.getProperty(translated.key(), translated.fallback())
                : PlainTextComponentSerializer.plainText().serialize(title);
        if (name == null || name.isBlank()) {
            name = event.getAdvancement().getKey().getKey();
        }
        chatService.sendPlayerSystemMessage(player, player.getName() + "님이 [" + name + "] 발전 과제를 달성했어요.", "SPECIAL");
    }
}
