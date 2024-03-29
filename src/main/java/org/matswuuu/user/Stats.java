package org.matswuuu.user;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public enum Stats {
    MOB_RESPAWN_TIME("Время возрождения мобов", 1.0), // vicious bee
    LOOT_LUCK("Удача", 0.0),

    BOND_TREATS("Опыта за лакомство", 1.0),
    BOND_BATTLE("Опыта за убийство моба", 1.0),
    BEE_ABILITY_RATE("Скорость производства токенов", 0.0),

    CRITICAL_CHANCE("Критический шанс", 0.0),
    CRITICAL_POWER("Критическая сила", 0.0),
    SUPER_CRITICAL_CHANCE("Супер-критический шанс", 0.0),
    SUPER_CRITICAL_POWER("Супер-критическая сила", 0.0),

    CONVERT_RATE("Конвертация", 1.0),
    HONEY_TOKENS("Мёда за медовый токен", 1.0),
    HONEY_PER_POLLEN("Мёда за единицу пыльцы", 1.0),

    POLLEN("Пыльца", 1.0),
    WHITE_POLLEN("Белая пыльца", 1.0),
    RED_POLLEN("Красная пыльца", 1.0),
    BLUE_POLLEN("Синяя пыльца", 1.0),

    BOMB_POLLEN("Пыльца с бомб", 1.0),
    BEE_POLLEN("Пыльца с пчёл", 1.0),
    TOOL_POLLEN("Пыльца с инструментов", 1.0),

    INSTANT_CONVERSION("Моментальная конвертация", 0.0),
    INSTANT_WHITE_CONVERSION("Моментальная конвертация белой пыльцы", 0.0),
    INSTANT_RED_CONVERSION("Моментальная конвертация красной пыльцы", 0.0),
    INSTANT_BLUE_CONVERSION("Моментальная конвертация синей пыльцы", 0.0),
    INSTANT_BOMB_CONVERSION("Моментальная конвертация пыльцы с бомб", 0.0),

    GOO("Липкая слизь", 1.0),
    GOO_CONVERSION("Ковертация липской слизи", 0.0),

    MOVE_SPEED("Скорость", 0.0),
    JUMP_POWER("Прыгучесть", 0.0),
    DEFENSE("Защита", 0.0),

    BEE_ATTACK("Урон пчёл", 1.0),
    BEE_COLORLESS_ATTACK("Урон бесцветных пчёл", 1.0),
    BEE_RED_ATTACK("Урон красных пчёл", 1.0),
    BEE_BLUE_ATTACK("Урон синих пчёл", 1.0),

    CAPACITY_MULTIPLIER("Ёмкость", 0.0),
    WHITE_FIELD_CAPACITY("Ёмкость белого поля", 1.0),
    RED_FIELD_CAPACITY("Ёмкость красного поля", 1.0),
    BLUE_FIELD_CAPACITY("Ёмкость синего поля", 1.0);

    public static final Stats[] VALUES = values();

    String name;
    double defaultValue;

    public int getIndex() {
        return List.of(VALUES).indexOf(this);
    }
}
