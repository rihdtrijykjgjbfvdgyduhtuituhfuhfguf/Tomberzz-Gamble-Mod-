package com.tomberzz.gamble;

/** One giveaway minigame: which engine runs it and how it looks. a / b are theme words (boss name, unit, sound...). */
public record GameDef(String id, String name, String arch, String blurb, int c1, int c2, String item, String a, String b) {}
