package com.jisung.skurimcchat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DeathMessageMapperTest {

    @Test
    void translate_26_1_2_deathMessages() {
        assertEquals(
                "Steve이(가) Skeleton에게 Bow(으)로 저격당했습니다",
                DeathMessageMapper.translate("Steve was shot by Skeleton using Bow")
        );
        assertEquals(
                "Steve이(가) Evoker의 마법에 당했습니다",
                DeathMessageMapper.translate("Steve was killed by Evoker using magic")
        );
        assertEquals(
                "Steve이(가) Evoker의 Wand에 당했습니다",
                DeathMessageMapper.translate("Steve was killed by Evoker using Wand")
        );
        assertEquals(
                "Steve이(가) TNT을(를) 사용한 Creeper 때문에 폭사했습니다",
                DeathMessageMapper.translate("Steve was blown up by Creeper using TNT")
        );
        assertEquals(
                "Steve이(가) Alex이(가) Crossbow(으)로 쏜 폭죽 때문에 굉음과 함께 폭사했습니다",
                DeathMessageMapper.translate("Steve went off with a bang due to a firework fired from Crossbow by Alex")
        );
        assertEquals(
                "Steve이(가) Mace을(를) 사용한 Alex에게 강타당했습니다",
                DeathMessageMapper.translate("Steve was smashed by Alex with Mace")
        );
        assertEquals(
                "Steve이(가) Stinger을(를) 사용한 Bee에게 쏘여 죽었습니다",
                DeathMessageMapper.translate("Steve was stung to death by Bee using Stinger")
        );
        assertEquals(
                "Steve은(는) Stick을(를) 사용한 Alex 때문에 추락을 피하지 못했습니다",
                DeathMessageMapper.translate("Steve was doomed to fall by Alex using Stick")
        );
        assertEquals(
                "의도적 게임 설계",
                DeathMessageMapper.translate("Intentional Game Design")
        );
    }

    @Test
    void translate_unknownOrEmpty_returnsOriginal() {
        assertEquals("Custom death message", DeathMessageMapper.translate("Custom death message"));
        assertEquals("", DeathMessageMapper.translate(""));
        assertNull(DeathMessageMapper.translate(null));
    }
}
