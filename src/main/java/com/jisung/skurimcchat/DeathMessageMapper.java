package com.jisung.skurimcchat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DeathMessageMapper {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("%(?:\\d+\\$)?s");
    private static final List<DeathMessagePattern> PATTERNS = createPatterns();

    public static String translate(String raw) {
        if (raw == null || raw.isEmpty()) {
            return raw;
        }

        for (DeathMessagePattern pattern : PATTERNS) {
            String translated = pattern.translate(raw);
            if (translated != null) {
                return translated;
            }
        }

        return raw;
    }

    private static List<DeathMessagePattern> createPatterns() {
        List<DeathMessagePattern> patterns = new ArrayList<>(List.of(
                pattern("%1$s was squashed by a falling anvil", "%1$s이(가) 떨어지는 모루에 짓눌렸습니다"),
                pattern("%1$s was squashed by a falling anvil while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 떨어지는 모루에 짓눌렸습니다"),
                pattern("%1$s was shot by %2$s", "%1$s이(가) %2$s에게 저격당했습니다"),
                pattern("%1$s was shot by %2$s using %3$s", "%1$s이(가) %2$s에게 %3$s(으)로 저격당했습니다"),
                pattern("Intentional Game Design", "의도적 게임 설계"),
                pattern("%1$s was killed by %2$s", "%1$s이(가) %2$s 때문에 죽었습니다"),
                pattern("%1$s was pricked to death", "%1$s이(가) 찔려 죽었습니다"),
                pattern("%1$s walked into a cactus while trying to escape %2$s", "%1$s이(가) %2$s에게서 도망치려다 선인장에 찔렸습니다"),
                pattern("%1$s was squished too much", "%1$s이(가) 으깨져 버렸습니다"),
                pattern("%1$s was squashed by %2$s", "%1$s이(가) %2$s에게 짓눌렸습니다"),
                pattern("%1$s was roasted in dragon's breath", "%1$s이(가) 드래곤의 숨결에 구워졌습니다"),
                pattern("%1$s was roasted in dragon's breath by %2$s", "%1$s이(가) %2$s 때문에 드래곤의 숨결에 구워졌습니다"),
                pattern("%1$s drowned", "%1$s이(가) 익사했습니다"),
                pattern("%1$s drowned while trying to escape %2$s", "%1$s이(가) %2$s에게서 도망치려다 익사했습니다"),
                pattern("%1$s died from dehydration", "%1$s이(가) 탈수로 죽었습니다"),
                pattern("%1$s died from dehydration while trying to escape %2$s", "%1$s이(가) %2$s에게서 도망치려다 탈수로 죽었습니다"),
                pattern("%1$s was killed by even more magic", "%1$s이(가) 더욱 심오한 마법에 당했습니다"),
                pattern("%1$s blew up", "%1$s이(가) 폭파당했습니다"),
                pattern("%1$s was blown up by %2$s", "%1$s이(가) %2$s 때문에 폭사했습니다"),
                pattern("%1$s was blown up by %2$s using %3$s", "%1$s이(가) %3$s을(를) 사용한 %2$s 때문에 폭사했습니다"),
                pattern("%1$s hit the ground too hard", "%1$s이(가) 땅바닥으로 곤두박질쳤습니다"),
                pattern("%1$s hit the ground too hard while trying to escape %2$s", "%1$s이(가) %2$s에게서 도망치려다 땅바닥으로 곤두박질쳤습니다"),
                pattern("%1$s was squashed by a falling block", "%1$s이(가) 떨어지는 블록에 짓눌렸습니다"),
                pattern("%1$s was squashed by a falling block while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 떨어지는 블록에 짓눌렸습니다"),
                pattern("%1$s was skewered by a falling stalactite", "%1$s이(가) 떨어지는 종유석에 찔렸습니다"),
                pattern("%1$s was skewered by a falling stalactite while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 떨어지는 종유석에 찔렸습니다"),
                pattern("%1$s was fireballed by %2$s", "%1$s이(가) %2$s이(가) 던진 화염구에 맞았습니다"),
                pattern("%1$s was fireballed by %2$s using %3$s", "%1$s이(가) %3$s을(를) 사용한 %2$s이(가) 던진 화염구에 맞았습니다"),
                pattern("%1$s went off with a bang", "%1$s이(가) 굉음과 함께 폭사했습니다"),
                pattern("%1$s went off with a bang due to a firework fired from %3$s by %2$s", "%1$s이(가) %2$s이(가) %3$s(으)로 쏜 폭죽 때문에 굉음과 함께 폭사했습니다"),
                pattern("%1$s went off with a bang while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 굉음과 함께 폭사했습니다"),
                pattern("%1$s experienced kinetic energy", "%1$s이(가) 운동 에너지를 경험했습니다"),
                pattern("%1$s experienced kinetic energy while trying to escape %2$s", "%1$s이(가) %2$s에게서 도망치려다 운동 에너지를 경험했습니다"),
                pattern("%1$s froze to death", "%1$s이(가) 얼어 죽었습니다"),
                pattern("%1$s was frozen to death by %2$s", "%1$s이(가) %2$s 때문에 얼어 죽었습니다"),
                pattern("%1$s died", "%1$s이(가) 죽었습니다"),
                pattern("%1$s died because of %2$s", "%1$s이(가) %2$s 때문에 죽었습니다"),
                pattern("%1$s was killed", "%1$s이(가) 죽었습니다"),
                pattern("%1$s was killed while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우는 도중 죽었습니다"),
                pattern("%1$s discovered the floor was lava", "%1$s이(가) 바닥이 용암인 것을 알아챘습니다"),
                pattern("%1$s walked into the danger zone due to %2$s", "%1$s이(가) %2$s 때문에 위험 지대에 빠졌습니다"),
                pattern("%1$s was killed by %2$s using magic", "%1$s이(가) %2$s의 마법에 당했습니다"),
                pattern("%1$s was killed by %2$s using %3$s", "%1$s이(가) %2$s의 %3$s에 당했습니다"),
                pattern("%1$s went up in flames", "%1$s이(가) 화염에 휩싸였습니다"),
                pattern("%1$s walked into fire while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 불에 빠졌습니다"),
                pattern("%1$s suffocated in a wall", "%1$s이(가) 벽 속에서 질식했습니다"),
                pattern("%1$s suffocated in a wall while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 벽 속에서 질식했습니다"),
                pattern("%1$s tried to swim in lava", "%1$s이(가) 용암에 빠졌습니다"),
                pattern("%1$s tried to swim in lava to escape %2$s", "%1$s이(가) %2$s에게서 도망치려다 용암에 빠졌습니다"),
                pattern("%1$s was struck by lightning", "%1$s이(가) 벼락을 맞았습니다"),
                pattern("%1$s was struck by lightning while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 벼락을 맞았습니다"),
                pattern("%1$s was smashed by %2$s", "%1$s이(가) %2$s에게 강타당했습니다"),
                pattern("%1$s was smashed by %2$s with %3$s", "%1$s이(가) %3$s을(를) 사용한 %2$s에게 강타당했습니다"),
                pattern("%1$s was killed by magic", "%1$s이(가) 마법에 당했습니다"),
                pattern("%1$s was killed by magic while trying to escape %2$s", "%1$s이(가) %2$s에게서 도망치려다 마법에 당했습니다"),
                pattern("Actually, the message was too long to deliver fully. Sorry! Here's a stripped version: %s", "완전히 전달하기에는 메시지가 너무 길었습니다. 죄송합니다! 잘라낸 메시지입니다: %s"),
                pattern("%1$s was slain by %2$s", "%1$s이(가) %2$s에게 살해당했습니다"),
                pattern("%1$s was slain by %2$s using %3$s", "%1$s이(가) %2$s에게 %3$s(으)로 살해당했습니다"),
                pattern("%1$s burned to death", "%1$s이(가) 불타 죽었습니다"),
                pattern("%1$s was burned to a crisp while fighting %2$s wielding %3$s", "%1$s이(가) %3$s을(를) 든 %2$s과(와) 싸우다가 바삭하게 구워졌습니다"),
                pattern("%1$s was burned to a crisp while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 바삭하게 구워졌습니다"),
                pattern("%1$s fell out of the world", "%1$s이(가) 세계 밖으로 떨어졌습니다"),
                pattern("%1$s didn't want to live in the same world as %2$s", "%1$s은(는) %2$s과(와)는 도저히 한 하늘을 같이 이고 살 수 없었습니다"),
                pattern("%1$s left the confines of this world", "%1$s이(가) 세계의 한계를 벗어났습니다"),
                pattern("%1$s left the confines of this world while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 세계의 한계를 벗어났습니다"),
                pattern("%1$s was slain by %2$s", "%1$s이(가) %2$s에게 살해당했습니다"),
                pattern("%1$s was slain by %2$s using %3$s", "%1$s이(가) %2$s에게 %3$s(으)로 살해당했습니다"),
                pattern("%1$s was obliterated by a sonically-charged shriek", "%1$s은(는) 강한 음파의 비명에 말살됐습니다"),
                pattern("%1$s was obliterated by a sonically-charged shriek while trying to escape %2$s wielding %3$s", "%1$s이(가) %3$s을(를) 든 %2$s에게서 도망치려다 강한 음파의 비명에 말살됐습니다"),
                pattern("%1$s was obliterated by a sonically-charged shriek while trying to escape %2$s", "%1$s이(가) %2$s에게서 도망치려다 강한 음파의 비명에 말살됐습니다"),
                pattern("%1$s was speared by %2$s", "%1$s이(가) %2$s에게 창으로 찔렸습니다"),
                pattern("%1$s was speared by %2$s using %3$s", "%1$s이(가) %3$s을(를) 사용한 %2$s에게 창으로 찔렸습니다"),
                pattern("%1$s was impaled on a stalagmite", "%1$s이(가) 석순에 찔렸습니다"),
                pattern("%1$s was impaled on a stalagmite while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 석순에 찔렸습니다"),
                pattern("%1$s starved to death", "%1$s이(가) 굶어 죽었습니다"),
                pattern("%1$s starved to death while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 굶어 죽었습니다"),
                pattern("%1$s was stung to death", "%1$s이(가) 쏘여 죽었습니다"),
                pattern("%1$s was stung to death by %2$s using %3$s", "%1$s이(가) %3$s을(를) 사용한 %2$s에게 쏘여 죽었습니다"),
                pattern("%1$s was stung to death by %2$s", "%1$s이(가) %2$s에게 쏘여 죽었습니다"),
                pattern("%1$s was poked to death by a sweet berry bush", "%1$s이(가) 달콤한 열매 덤불에 찔려 죽었습니다"),
                pattern("%1$s was poked to death by a sweet berry bush while trying to escape %2$s", "%1$s이(가) %2$s에게서 도망치려다 달콤한 열매 덤불에 찔려 죽었습니다"),
                pattern("%1$s was killed while trying to hurt %2$s", "%1$s이(가) %2$s을(를) 해치려다 죽었습니다"),
                pattern("%1$s was killed by %3$s while trying to hurt %2$s", "%1$s이(가) %2$s을(를) 해치려다 %3$s 때문에 죽었습니다"),
                pattern("%1$s was pummeled by %2$s", "%1$s이(가) %2$s에게 구타당했습니다"),
                pattern("%1$s was pummeled by %2$s using %3$s", "%1$s이(가) %2$s에게 %3$s(으)로 구타당했습니다"),
                pattern("%1$s was impaled by %2$s", "%1$s이(가) %2$s에게 찔렸습니다"),
                pattern("%1$s was impaled by %2$s with %3$s", "%1$s이(가) %3$s을(를) 사용한 %2$s에게 찔렸습니다"),
                pattern("%1$s withered away", "%1$s이(가) 사그라졌습니다"),
                pattern("%1$s withered away while fighting %2$s", "%1$s이(가) %2$s과(와) 싸우다가 사그라졌습니다"),
                pattern("%1$s was shot by a skull from %2$s", "%1$s이(가) %2$s에게 해골로 저격당했습니다"),
                pattern("%1$s was shot by a skull from %2$s using %3$s", "%1$s이(가) %3$s을(를) 사용한 %2$s에게 해골로 저격당했습니다"),
                pattern("%1$s fell from a high place", "%1$s이(가) 높은 곳에서 떨어졌습니다"),
                pattern("%1$s fell off a ladder", "%1$s이(가) 사다리에서 떨어졌습니다"),
                pattern("%1$s fell while climbing", "%1$s이(가) 무언가를 타고 오르던 중 떨어졌습니다"),
                pattern("%1$s fell off scaffolding", "%1$s이(가) 비계에서 떨어졌습니다"),
                pattern("%1$s fell off some twisting vines", "%1$s이(가) 휘어진 덩굴에서 떨어졌습니다"),
                pattern("%1$s fell off some vines", "%1$s이(가) 덩굴에서 떨어졌습니다"),
                pattern("%1$s fell off some weeping vines", "%1$s이(가) 늘어진 덩굴에서 떨어졌습니다"),
                pattern("%1$s was doomed to fall by %2$s", "%1$s은(는) %2$s 때문에 추락을 피하지 못했습니다"),
                pattern("%1$s was doomed to fall by %2$s using %3$s", "%1$s은(는) %3$s을(를) 사용한 %2$s 때문에 추락을 피하지 못했습니다"),
                pattern("%1$s fell too far and was finished by %2$s", "%1$s이(가) 너무 높은 곳에서 떨어진 후, %2$s에게 최후를 맞이했습니다"),
                pattern("%1$s fell too far and was finished by %2$s using %3$s", "%1$s이(가) 너무 높은 곳에서 떨어진 후, %3$s을(를) 사용한 %2$s에게 최후를 맞이했습니다"),
                pattern("%1$s was doomed to fall", "%1$s은(는) 추락을 피하지 못했습니다")
        ));

        patterns.sort(Comparator.comparingInt(DeathMessagePattern::literalLength)
                .reversed()
                .thenComparing(Comparator.comparingInt(DeathMessagePattern::templateLength).reversed()));
        return List.copyOf(patterns);
    }

    private static DeathMessagePattern pattern(String englishTemplate, String koreanTemplate) {
        return DeathMessagePattern.of(englishTemplate, koreanTemplate);
    }

    private static final class DeathMessagePattern {
        private final Pattern regex;
        private final String koreanTemplate;
        private final List<String> placeholders;
        private final int literalLength;
        private final int templateLength;

        private DeathMessagePattern(
                Pattern regex,
                String koreanTemplate,
                List<String> placeholders,
                int literalLength,
                int templateLength
        ) {
            this.regex = regex;
            this.koreanTemplate = koreanTemplate;
            this.placeholders = placeholders;
            this.literalLength = literalLength;
            this.templateLength = templateLength;
        }

        private static DeathMessagePattern of(String englishTemplate, String koreanTemplate) {
            Matcher matcher = PLACEHOLDER_PATTERN.matcher(englishTemplate);
            List<String> placeholders = new ArrayList<>();
            StringBuilder regex = new StringBuilder("^");
            int lastEnd = 0;
            int placeholderLength = 0;

            while (matcher.find()) {
                regex.append(Pattern.quote(englishTemplate.substring(lastEnd, matcher.start())));
                regex.append("(.+?)");
                placeholders.add(matcher.group());
                placeholderLength += matcher.group().length();
                lastEnd = matcher.end();
            }

            regex.append(Pattern.quote(englishTemplate.substring(lastEnd)));
            regex.append("$");

            return new DeathMessagePattern(
                    Pattern.compile(regex.toString()),
                    koreanTemplate,
                    List.copyOf(placeholders),
                    englishTemplate.length() - placeholderLength,
                    englishTemplate.length()
            );
        }

        private String translate(String raw) {
            Matcher matcher = regex.matcher(raw);
            if (!matcher.matches()) {
                return null;
            }

            String translated = koreanTemplate;
            for (int i = 0; i < placeholders.size(); i++) {
                translated = translated.replace(placeholders.get(i), matcher.group(i + 1));
            }
            return translated;
        }

        private int literalLength() {
            return literalLength;
        }

        private int templateLength() {
            return templateLength;
        }
    }
}
