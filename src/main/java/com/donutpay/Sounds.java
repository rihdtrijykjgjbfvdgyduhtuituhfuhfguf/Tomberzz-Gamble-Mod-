// 
// Decompiled by Procyon v0.6.0
// 

package com.donutpay;

import java.util.ArrayList;
import java.util.HashMap;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import java.util.Iterator;
import net.minecraft.sounds.SoundEvent;
import java.util.Map;
import java.util.List;

final class Sounds
{
    static final List<Option> OPTIONS;
    private static final Map<String, SoundEvent> CACHE;
    private static final List<Pending> PENDING;
    
    private Sounds() {
    }
    
    static Option byKey(final String key) {
        for (final Option o : Sounds.OPTIONS) {
            if (o.key().equals(key)) {
                return o;
            }
        }
        return Sounds.OPTIONS.get(0);
    }
    
    static Option step(final String key, final int dir) {
        final int i = Sounds.OPTIONS.indexOf(byKey(key));
        return Sounds.OPTIONS.get(Math.floorMod(i + dir, Sounds.OPTIONS.size()));
    }
    
    static void playPopup() {
        final DonutPayConfig c = DonutPayConfig.get();
        final long now = System.currentTimeMillis();
        final String path = byKey(c.soundId).path();
        for (int i = 0; i < Math.max(1, c.soundRepeat); ++i) {
            if (i == 0) {
                raw(path, c.soundPitch, c.soundVolume / 100.0f);
            }
            else {
                Sounds.PENDING.add(new Pending(now + i * 260L, path, c.soundPitch, c.soundVolume / 100.0f));
            }
        }
        final String second = byKey(c.soundId2).path();
        if (!second.isEmpty()) {
            Sounds.PENDING.add(new Pending(now + Math.max(0, c.sound2DelayMs), second, c.soundPitch, c.soundVolume / 100.0f));
        }
    }
    
    static void playConfirm() {
        play(DonutPayConfig.get().confirmSoundId);
    }
    
    static void play(final String key) {
        final DonutPayConfig c = DonutPayConfig.get();
        raw(byKey(key).path(), c.soundPitch, c.soundVolume / 100.0f);
    }
    
    static void play(final String key, final float pitch) {
        raw(byKey(key).path(), pitch, DonutPayConfig.get().soundVolume / 100.0f);
    }
    
    static void raw(final String path, final float pitch, final float volume) {
        if (path == null || path.isEmpty()) {
            return;
        }
        try {
            final SoundEvent ev = Sounds.CACHE.computeIfAbsent(path, k -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("minecraft", k)));
            Minecraft.getInstance().getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI(ev, pitch, volume));
        }
        catch (final RuntimeException ex) {}
    }
    
    static void later(final long delayMs, final String path, final float pitch, final float volume) {
        Sounds.PENDING.add(new Pending(System.currentTimeMillis() + delayMs, path, pitch, volume));
    }
    
    static void tick() {
        if (Sounds.PENDING.isEmpty()) {
            return;
        }
        final long now = System.currentTimeMillis();
        final Iterator<Pending> it = Sounds.PENDING.iterator();
        while (it.hasNext()) {
            final Pending p = it.next();
            if (now >= p.dueMs()) {
                it.remove();
                raw(p.path(), p.pitch(), p.volume());
            }
        }
    }
    
    static {
        OPTIONS = List.of(new Option[] { new Option("levelup", "Level Up", "entity.player.levelup"), new Option("xp", "XP Orb", "entity.experience_orb.pickup"), new Option("bell", "Bell", "block.bell.use"), new Option("chime", "Amethyst Chime", "block.amethyst_block.chime"), new Option("pling", "Pling", "block.note_block.pling"), new Option("bit", "Bit", "block.note_block.bit"), new Option("bell_note", "Note Bell", "block.note_block.bell"), new Option("totem", "Totem", "item.totem.use"), new Option("villager", "Villager Yes", "entity.villager.yes"), new Option("challenge", "Challenge Done", "ui.toast.challenge_complete"), new Option("thunder", "Thunder", "item.trident.thunder"), new Option("twinkle", "Firework Twinkle", "entity.firework_rocket.twinkle"), new Option("ding", "Arrow Ding", "entity.arrow.hit_player"), new Option("beacon", "Beacon", "block.beacon.activate"), new Option("gold", "Gold Clink", "item.armor.equip_gold"), new Option("anvil", "Anvil", "block.anvil.use"), new Option("none", "None", "") });
        CACHE = new HashMap<String, SoundEvent>();
        PENDING = new ArrayList<Pending>();
    }
    
    record Option(String key, String label, String path) {}
    
    record Pending(long dueMs, String path, float pitch, float volume) {}
}
